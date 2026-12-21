package io.github.koppor.koppter.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.areAnyPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import io.github.koppor.koppter.todotxt.Entry
import io.github.koppor.koppter.todotxt.Task
import io.github.koppor.koppter.todotxt.checklist
import io.github.koppor.koppter.todotxt.toggleItem
import kotlinx.coroutines.delay

/** Reads the note of a task and writes a changed note of an entry. */
class NoteAccess(val read: (Task) -> String?, val write: (Entry, String) -> Unit)

/** How a card reaches the note of its task; `null` where the note is not shown on hover. */
val LocalNoteAccess = staticCompositionLocalOf<NoteAccess?> { null }

/** Shows the note of the card around it until it is dismissed, as a touch cannot rest on the card; `null` outside such a card. */
val LocalShowNote = compositionLocalOf<(() -> Unit)?> { null }

// Long enough that a mouse passing over the list opens nothing, short enough that resting on a card feels like an answer.
private const val OPEN_DELAY_MILLIS = 600L
// Lets the mouse cross the gap between the card and the popup.
private const val CLOSE_DELAY_MILLIS = 300L

/**
 * A box around a card that, while the mouse rests on the card, shows the note of its task rendered below the mouse.
 * The mouse can move into the note to follow a link or tick off an item of its checklist, which is saved at once.
 * [LocalShowNote] opens the same note for a label of the card, where it stays until a click beside it.
 */
// [impl->dsn~note-preview~1]
@Composable
fun NotePreviewBox(entry: Entry, content: @Composable BoxScope.() -> Unit) {
    val access = LocalNoteAccess.current
    if (access == null || entry.task.tag(Task.NOTE) == null) {
        Box(Modifier.fillMaxWidth(), content = content)
        return
    }
    val current by rememberUpdatedState(entry)
    var at by remember { mutableStateOf(IntOffset.Zero) }
    var onCard by remember { mutableStateOf(false) }
    var onNote by remember { mutableStateOf(false) }
    /** The text of the note while it is shown. */
    var shown by remember { mutableStateOf<String?>(null) }
    /** Opened by a label: a finger that is lifted leaves the note as a mouse does, and must not close it. */
    var pinned by remember { mutableStateOf(false) }
    var byFinger by remember { mutableStateOf(false) }
    LaunchedEffect(onCard, onNote, pinned) {
        if (pinned) {
            return@LaunchedEffect
        } else if (onCard && shown == null) {
            delay(OPEN_DELAY_MILLIS)
            shown = access.read(current.task)?.takeIf { it.isNotBlank() }
        } else if (!onCard && !onNote) {
            delay(CLOSE_DELAY_MILLIS)
            shown = null
        }
    }
    Box(
        Modifier.fillMaxWidth().pointerInput(Unit) {
            awaitPointerEventScope {
                // Lasts until the mouse leaves the card: the button is released while the menu that it opened is shown, which the note would cover.
                var pressed = false
                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.first()
                    // The note stays where it opened, so that the mouse can reach it; a finger opens it at the label it touches.
                    if (shown == null) {
                        at = change.position.round()
                        byFinger = change.type == PointerType.Touch
                    }
                    // A touch has no hover, and a pressed button is a click or the drag of a card.
                    if (change.type != PointerType.Mouse) continue
                    if (event.buttons.areAnyPressed) {
                        pressed = true
                    } else if (event.type == PointerEventType.Enter || event.type == PointerEventType.Exit) {
                        pressed = false
                    }
                    onCard = event.type != PointerEventType.Exit && !pressed
                }
            }
        },
    ) {
        CompositionLocalProvider(
            LocalShowNote provides {
                shown = access.read(current.task)?.takeIf { it.isNotBlank() }
                pinned = shown != null
            },
        ) { content() }
        shown?.let { text ->
            val gap = with(LocalDensity.current) { 12.dp.roundToPx() }
            Popup(
                popupPositionProvider = remember(at, gap) { BelowPointer(at, gap) },
                onDismissRequest = {
                    shown = null
                    pinned = false
                },
                // With the focus, Esc and back on Android close a note that no mouse closes by leaving it.
                properties = PopupProperties(focusable = pinned),
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    tonalElevation = 6.dp,
                    shadowElevation = 6.dp,
                    modifier = Modifier.widthIn(max = 480.dp).heightIn(max = 420.dp).testTag("note-preview").pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) onNote = awaitPointerEvent().type != PointerEventType.Exit
                        }
                    },
                ) {
                    Box(Modifier.verticalScroll(rememberScrollState()).padding(12.dp)) {
                        // A finger covers two lines of text: the links and the items stand apart so far that it hits the one it means.
                        NoteView(text, if (byFinger) 14.dp else 2.dp) { line ->
                            val changed = toggleItem(text, line)
                            shown = changed
                            access.write(current, changed)
                        }
                    }
                }
            }
        }
    }
}

/** Below the point [at] of the anchor, or above it where the window ends; never beyond its edges. */
private class BelowPointer(private val at: IntOffset, private val gap: Int) : PopupPositionProvider {
    override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize): IntOffset {
        // A label stands at the right end of its card: the note opened there keeps the distance to the edge that it has to the label.
        val x = (anchorBounds.left + at.x).coerceAtMost(windowSize.width - popupContentSize.width - gap).coerceAtLeast(0)
        val below = anchorBounds.top + at.y + gap
        val y = if (below + popupContentSize.height <= windowSize.height) below else (anchorBounds.top + at.y - gap - popupContentSize.height).coerceAtLeast(0)
        return IntOffset(x, y)
    }
}

private val HEADING = Regex("^#{1,6}\\s+(.*)$")
private val BULLET = Regex("^\\s*[-*+]\\s+(.*)$")

/**
 * The Markdown of a note, line by line: headings in bold, list items with a bullet, links that can be followed,
 * and the items of a checklist with check boxes; [onToggle] gets the line of an item that is clicked.
 * Other Markdown, such as emphasis, stays as it is written.
 */
// [impl->dsn~note-preview~1]
@Composable
fun NoteView(note: String, spacing: Dp, onToggle: (Int) -> Unit) {
    val items = checklist(note).associateBy { it.line }
    Column(verticalArrangement = Arrangement.spacedBy(spacing)) {
        note.trimEnd().lines().forEachIndexed { i, line ->
            val indent = ((line.length - line.trimStart().length) * 6).dp
            val item = items[i]
            when {
                item != null -> Row(
                    Modifier.padding(start = indent).toggleable(item.checked, role = Role.Checkbox) { onToggle(i) }.testTag("note-preview-item-$i"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(item.checked, onCheckedChange = null)
                    LinkedText(
                        item.text,
                        Modifier.padding(start = 8.dp),
                        textDecoration = if (item.checked) TextDecoration.LineThrough else null,
                        color = if (item.checked) MaterialTheme.colorScheme.onSurfaceVariant else Color.Unspecified,
                    )
                }
                line.isBlank() -> Spacer(Modifier.height(6.dp))
                HEADING.matches(line) -> Text(HEADING.matchEntire(line)!!.groupValues[1], fontWeight = FontWeight.Bold)
                BULLET.matches(line) -> Row(Modifier.padding(start = indent)) {
                    Text("•  ")
                    LinkedText(BULLET.matchEntire(line)!!.groupValues[1])
                }
                else -> LinkedText(line)
            }
        }
    }
}
