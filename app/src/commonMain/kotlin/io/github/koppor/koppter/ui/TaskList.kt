package io.github.koppor.koppter.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.input.pointer.PointerEventTimeoutCancellationException
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.isShiftPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.LocalPinnableContainer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.round
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalUriHandler
import kotlin.math.roundToInt
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.focusable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import kotlin.math.max
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.koppor.koppter.outlook.Outlook
import io.github.koppor.koppter.todotxt.Entry
import io.github.koppor.koppter.todotxt.dueChoices
import io.github.koppor.koppter.todotxt.Group
import io.github.koppor.koppter.todotxt.Task
import io.github.koppor.koppter.todotxt.nearDue
import io.github.koppor.koppter.todotxt.taskLink
import io.github.koppor.koppter.todotxt.urgency
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

/**
 * The tasks as a list, in the groups they are given in: one after the other, each below its title.
 * A task is moved by a step or by dragging within its group.
 */
// [impl->dsn~list-groups~1]
@Composable
fun TaskList(
    groups: List<Group>,
    today: LocalDate,
    onToggle: (Entry) -> Unit,
    onOpen: (Entry) -> Unit,
    onStep: (entry: Entry, neighbor: Entry, up: Boolean) -> Unit,
    onDrop: (entry: Entry, target: Entry, before: Boolean) -> Unit,
    empty: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    priorities: Boolean = false,
    filter: Any? = null,
    /** Shown below the last task. */
    footer: (@Composable () -> Unit)? = null,
) {
    if (groups.all { it.entries.isEmpty() }) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            empty()
        }
        return
    }
    // A task with two projects stands in two groups, so a card is told apart by its group and its task.
    // [impl->dsn~list-drag~1]
    val drag = remember { CardDrag<Pair<String, Entry>>() }
    fun target(): Pair<Pair<String, Entry>, Boolean>? = drag.dragged?.let { (group, entry) ->
        drag.target { it.first == group }?.takeIf { (target) -> entry.task.canStepOver(target.second.task, today) }
    }
    val list = rememberLazyListState()
    // The list keeps the task it shows first, which after the filter is cleared stands somewhere in the middle of the whole list.
    LaunchedEffect(filter) { list.scrollToItem(0) }
    var area by remember { mutableStateOf<Rect?>(null) }
    DragScroll(drag, list) { area }
    // [impl->dsn~multi-select~1]
    val order by rememberUpdatedState(groups.flatMap { group -> group.entries.map { group.title to it } })
    var anchor by remember { mutableStateOf<Pair<String, Entry>?>(null) }
    var picked by remember { mutableStateOf(listOf<Entry>()) }
    // A change of the tasks ends the selection: the tasks it holds were changed, or others now stand between them.
    LaunchedEffect(groups) {
        picked = emptyList()
        anchor = null
    }
    val selection = picked.filter { entry -> order.any { it.second == entry } }
    Box(
        modifier.fillMaxSize().onPreviewKeyEvent {
            (it.key == Key.Escape && picked.isNotEmpty()).also { clear -> if (clear) picked = emptyList() }
        }.cancelDrag(drag).onGloballyPositioned {
            drag.origin = it.positionInRoot()
            area = it.boundsInRoot()
        }.selectsRange(drag, { order }, { anchor }, { from, to ->
            anchor = from
            picked = to
        }),
    ) {
        LazyColumn(
            state = list,
            modifier = Modifier.fillMaxSize().testTag("task-list"),
            // No padding at the top: tasks would show in it above a heading that stays there.
            contentPadding = PaddingValues(start = 8.dp, end = 8.dp, bottom = LocalFloatingButtonsRoom.current + LocalMessageRoom.current),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for (group in groups) {
                val entries = group.entries
                // The heading stays at the top while the tasks of its group pass, so that a long group still tells what it is.
                stickyHeader(key = "group/${group.title}") {
                    GroupHeading(
                        group, priorities, LocalArchive.current?.takeIf { entries.all { it.task.completed } },
                        // The tasks pass behind the heading: the space above it and its round corners cover them as well.
                        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).padding(top = 10.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small)
                            .padding(horizontal = 12.dp, vertical = 6.dp).testTag("list-group"),
                    )
                }
                // The overdue tasks are the first ones of a group: see listOrder.
                val firstNotOverdue = entries.indexOfFirst { !it.task.isOverdue(today) }
                itemsIndexed(entries, key = { _, entry -> "task/${group.title}/${entry.index}" }) { position, entry ->
                    // [impl->dsn~list-step~1]
                    fun step(up: Boolean): (() -> Unit)? =
                        entries.getOrNull(if (up) position - 1 else position + 1)?.takeIf { entry.task.canStepOver(it.task, today) && !Outlook.isItem(entry) && !Outlook.isItem(it) }?.let { { onStep(entry, it, up) } }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        // [impl->dsn~overdue-separator~1]
                        if (position == firstNotOverdue && position > 0) {
                            // The line alone is too thin to rest the pointer on; the box around it holds the tooltip.
                            WithTooltip("Overdue tasks above, the others below") {
                                Box(Modifier.fillMaxWidth().height(12.dp).testTag("overdue-separator"), contentAlignment = Alignment.Center) {
                                    HorizontalDivider(thickness = 2.dp)
                                }
                            }
                        }
                        Box(Modifier.cardDrag(drag, group.title to entry) { target()?.let { (target, before) -> onDrop(entry, target.second, before) } }) {
                            TaskCard(entry, today, onToggle = { onToggle(entry) }, onOpen = { onOpen(entry) }, selection = selection, onMenu = {
                                // As in the lists of Windows: otherwise the marked tasks were not those that the menu acts on.
                                if (entry !in selection) {
                                    picked = emptyList()
                                    anchor = null
                                }
                            }) {
                                Column {
                                    StepButton(Icons.Default.KeyboardArrowUp, "Move up", "task-up", step(up = true))
                                    StepButton(Icons.Default.KeyboardArrowDown, "Move down", "task-down", step(up = false))
                                }
                            }
                        }
                    }
                }
            }
            // [impl->dsn~filter-empty~1]
            footer?.let { item(key = "footer") { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { it() } } }
        }
        DragMarks(drag, drag.dragged?.second?.task?.description, target()?.let { (target, before) -> drag.cards[target]?.let { it to before } })
    }
}

/**
 * A task card that is dragged, the pointer and the cards that are shown.
 * Positions are in the coordinates of the window, in which the cards report their bounds.
 */
private class CardDrag<K : Any> {
    var dragged by mutableStateOf<K?>(null)
    var pointer by mutableStateOf(Offset.Zero)
    var origin by mutableStateOf(Offset.Zero)
    val cards = mutableStateMapOf<K, Rect>()
    val focus = FocusRequester()

    /**
     * The card to drop on, and whether the pointer is in its upper half, where the dragged card comes before it.
     * It is the card nearest to the pointer among those above and below it, so that the gaps between the cards and the space below the last one count as well.
     */
    fun target(among: (K) -> Boolean): Pair<K, Boolean>? =
        cards.entries.filter { (key, bounds) -> key != dragged && among(key) && pointer.x in bounds.left..bounds.right }
            .minByOrNull { (_, bounds) -> maxOf(bounds.top - pointer.y, pointer.y - bounds.bottom, 0f) }
            ?.let { it.key to (pointer.y < it.value.center.y) }
}

/**
 * Makes the element a card that is dragged with the mouse, or with the finger after a long press, as a plain drag with the finger scrolls.
 * [onDrop] is called while the state still holds the dragged card.
 */
@Composable
private fun <K : Any> Modifier.cardDrag(state: CardDrag<K>, key: K, onDrop: () -> Unit): Modifier {
    var coordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val drop by rememberUpdatedState(onDrop)
    DisposableEffect(key) { onDispose { state.cards.remove(key) } }
    // A lazy list drops the items that leave the window, and with the item its gesture: the dragged card is kept while the list scrolls.
    val container = LocalPinnableContainer.current
    val held = state.dragged == key
    DisposableEffect(held, container) {
        val pin = if (held) container?.pin() else null
        onDispose { pin?.release() }
    }
    return onGloballyPositioned {
        coordinates = it
        val bounds = it.boundsInRoot()
        if (state.cards[key] != bounds) state.cards[key] = bounds
    }.pointerInput(key) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val start = if (down.type == PointerType.Mouse) {
                awaitTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
            } else {
                // The long press opens the menu of the card; only a move after it picks the card up.
                awaitLongPressOrCancellation(down.id)?.let { pressed -> awaitTouchSlopOrCancellation(pressed.id) { change, _ -> change.consume() } }
            } ?: return@awaitEachGesture
            state.pointer = coordinates?.localToRoot(start.position) ?: return@awaitEachGesture
            state.dragged = key
            state.focus.requestFocus()
            val dropped = drag(start.id) { change ->
                state.pointer += change.positionChange()
                change.consume()
            }
            // Esc cleared the card while the button stayed pressed: the release then drops nothing.
            if (dropped && state.dragged == key) drop()
            if (state.dragged == key) state.dragged = null
        }
    }
}

/**
 * Lets Esc cancel a drag.
 * Keys only reach a focused element, and the focus may be outside the list, so a drag moves it here.
 */
// [impl->dsn~drag-cancel~1]
private fun Modifier.cancelDrag(state: CardDrag<*>): Modifier =
    focusRequester(state.focus).onPreviewKeyEvent {
        (it.key == Key.Escape && state.dragged != null).also { cancel -> if (cancel) state.dragged = null }
    }.focusable()

/**
 * Scrolls the list while a card is held near its upper or lower edge, or beyond it: the nearer to the edge, the faster.
 * With [sideways], these are the left and the right edge.
 *
 * @param area the bounds of the list in the coordinates of the window
 */
// [impl->dsn~drag-scroll~1]
@Composable
private fun DragScroll(state: CardDrag<*>, list: ScrollableState, sideways: Boolean = false, area: () -> Rect?) {
    val zone = with(LocalDensity.current) { 56.dp.toPx() }
    val step = with(LocalDensity.current) { 14.dp.toPx() }
    if (state.dragged == null) return
    LaunchedEffect(list) {
        while (true) {
            delay(16)
            val bounds = area() ?: continue
            val (along, across) = state.pointer.let { if (sideways) it.x to it.y else it.y to it.x }
            val (start, end) = if (sideways) bounds.left to bounds.right else bounds.top to bounds.bottom
            if (across !in (if (sideways) bounds.top..bounds.bottom else bounds.left..bounds.right)) continue
            val pull = ((along - end + zone) / zone).coerceIn(0f, 1f) - ((start + zone - along) / zone).coerceIn(0f, 1f)
            if (pull != 0f) list.scrollBy(pull * step)
        }
    }
}

/** What a drag shows: the description of the dragged task at the pointer, and a line where the task would be put. */
@Composable
private fun DragMarks(state: CardDrag<*>, description: String?, line: Pair<Rect, Boolean>?) {
    line?.let { (bounds, before) ->
        val gap = with(LocalDensity.current) { 3.dp.toPx() }
        Box(
            Modifier
                .offset { IntOffset((bounds.left - state.origin.x).roundToInt(), ((if (before) bounds.top - gap else bounds.bottom + gap) - state.origin.y - gap / 2).roundToInt()) }
                .width(with(LocalDensity.current) { bounds.width.toDp() }).height(3.dp)
                .background(MaterialTheme.colorScheme.primary, MaterialTheme.shapes.small)
                .testTag("drop-line"),
        )
    }
    description?.let {
        Surface(
            shape = MaterialTheme.shapes.small,
            shadowElevation = 6.dp,
            modifier = Modifier
                .offset { IntOffset((state.pointer.x - state.origin.x).roundToInt() + 12, (state.pointer.y - state.origin.y).roundToInt() + 12) }
                .testTag("task-dragged"),
        ) {
            Text(it, maxLines = 1, modifier = Modifier.padding(8.dp))
        }
    }
}

/**
 * Selects the cards from the one pressed with Shift to the one under the pointer while the button is held, as in the lists of Windows.
 * A Shift click with a selection extends it from the card where it started; a click without Shift ends it.
 * The events of such a press are taken before the cards see them, so that the card neither opens nor is dragged.
 */
// [impl->dsn~multi-select~1]
private fun Modifier.selectsRange(
    state: CardDrag<Pair<String, Entry>>,
    order: () -> List<Pair<String, Entry>>,
    anchor: () -> Pair<String, Entry>?,
    select: (anchor: Pair<String, Entry>?, List<Entry>) -> Unit,
): Modifier = pointerInput(Unit) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        if (down.type != PointerType.Mouse || !currentEvent.buttons.isPrimaryPressed) return@awaitEachGesture
        if (!currentEvent.keyboardModifiers.isShiftPressed) {
            select(null, emptyList())
            return@awaitEachGesture
        }
        fun cardAt(position: Offset) = state.cards.entries.firstOrNull { it.value.contains(position + state.origin) }?.key
        val start = anchor()?.takeIf { it in order() } ?: cardAt(down.position) ?: return@awaitEachGesture
        state.focus.requestFocus()
        var change = down
        while (true) {
            change.consume()
            cardAt(change.position)?.let { end ->
                val (from, to) = listOf(order().indexOf(start), order().indexOf(end)).sorted()
                if (from >= 0) select(start, order().subList(from, to + 1).map { it.second }.distinct())
            }
            change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id }?.takeIf { it.pressed } ?: break
        }
    }
}

/**
 * Calls [open] with the position of a secondary click, or of a long press on a touch screen, which has no secondary button.
 * A click that an element inside took for its own menu does not count.
 */
private fun Modifier.opensMenu(haptics: HapticFeedback, open: (IntOffset) -> Unit): Modifier = pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent()
            if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed && event.changes.none { it.isConsumed }) {
                open(event.changes.first().position.round())
            }
        }
    }
}.pointerInput(Unit) {
    // The menu opens when the finger is lifted, as an open menu would take the rest of the touch, and a finger that moves instead drags the card.
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        if (down.type == PointerType.Mouse) return@awaitEachGesture
        try {
            withTimeout(viewConfiguration.longPressTimeoutMillis) { waitForUpOrCancellation(PointerEventPass.Initial) }
        } catch (_: PointerEventTimeoutCancellationException) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            while (true) {
                val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id } ?: break
                if (!change.pressed) {
                    // Taken, so that lifting the finger does not open the task.
                    change.consume()
                    open(down.position.round())
                    break
                }
                if ((change.position - down.position).getDistance() > viewConfiguration.touchSlop) break
            }
        }
    }
}

/**
 * One task: the labels in a row at the top right, the description below them,
 * so that the description always starts at the same position.
 */
// [impl->dsn~task-card~1]
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskCard(
    entry: Entry,
    today: LocalDate,
    onToggle: () -> Unit,
    onOpen: () -> Unit,
    /** The selected tasks of the list: the menu of a selected card acts on all of them. */
    selection: List<Entry> = emptyList(),
    /** Called when a secondary click or a long press opens the menu. */
    onMenu: () -> Unit = {},
    trailing: @Composable () -> Unit = {},
) {
    val task = entry.task
    val menuEntries = if (entry in selection) selection else listOf(entry)
    var dueMenu by remember { mutableStateOf(false) }
    // The open menu marks its card, as it covers the cards below and does not name the task.
    val selected = entry in selection || dueMenu
    val menuOpened by rememberUpdatedState(onMenu)
    val haptics = LocalHapticFeedback.current
    // Where the secondary click was, in the coordinates of the card; `null` while the menu belongs to the label of the due date.
    var menuAt by remember { mutableStateOf<IntOffset?>(null) }
    // [impl->dsn~due-menu~1]
    val secondaryClick = Modifier.opensMenu(haptics) {
        menuOpened()
        menuAt = it
        dueMenu = true
    }
    NotePreviewBox(entry) {
        menuAt?.let { at -> Box(Modifier.offset { at }) { DueMenu(dueMenu, menuEntries, today, onOpen) { dueMenu = false } } }
        // [impl->dsn~near-due-accent~1]
        // The border grows stronger as the due date comes nearer, so that a task of a low priority is not overlooked.
        val nearDue = task.nearDue(today)
        val accent = nearDue?.let { BorderStroke(2.dp, MaterialTheme.colorScheme.error.copy(alpha = 1f - it * 0.2f)) }
        val accentState = if (nearDue == null) Modifier else Modifier.semantics { stateDescription = task.urgency(today)!!.text }
        // [impl->dsn~multi-select~1]
        val selectedState = if (selected) Modifier.semantics { this.selected = true } else Modifier
        Card(
            onClick = onOpen,
            modifier = Modifier.fillMaxWidth().then(secondaryClick).then(accentState).then(selectedState).testTag("task"),
            // The border of the selection replaces that of a near due date for as long as it lasts: a tint alone is too faint next to that border.
            border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else accent,
            colors = if (selected) CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer) else CardDefaults.cardColors(),
        ) {
            Row(Modifier.padding(end = 10.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                DoneBox(task, onToggle)
                // [impl->dsn~task-card~1]
                // In one line where the description and the labels fit next to each other, so that the description stands
                // at the height of the checkbox; otherwise the labels above the description, each with the whole width.
                Layout(
                    content = {
                        FlowRow(
                            modifier = Modifier.testTag("task-labels"),
                            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            TaskLabels(task, today, onDue = {
                                menuAt = null
                                dueMenu = true
                            })
                        }
                        // Without a size at the right end below the labels, so that the menu opens below the label of the due date.
                        Box { if (menuAt == null) DueMenu(dueMenu, menuEntries, today, onOpen) { dueMenu = false } }
                        LinkedText(
                            task.description,
                            modifier = Modifier.padding(vertical = 3.dp).testTag("task-description"),
                            style = MaterialTheme.typography.bodyLarge,
                            textDecoration = if (task.completed) TextDecoration.LineThrough else null,
                            color = if (task.completed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        )
                    },
                    modifier = Modifier.weight(1f),
                ) { (labels, menu, description), constraints ->
                    val width = constraints.maxWidth
                    val loose = constraints.copy(minWidth = 0, minHeight = 0)
                    val gap = 8.dp.roundToPx()
                    val placedLabels = labels.measure(loose)
                    val oneLine = placedLabels.width + gap + description.maxIntrinsicWidth(Constraints.Infinity) <= width
                    val placedDescription = description.measure(if (oneLine) loose.copy(maxWidth = width - placedLabels.width - gap) else loose)
                    val placedMenu = menu.measure(loose)
                    val height = if (oneLine) max(placedLabels.height, placedDescription.height) else placedLabels.height + placedDescription.height
                    layout(width, height) {
                        val labelsTop = if (oneLine) (height - placedLabels.height) / 2 else 0
                        placedLabels.placeRelative(width - placedLabels.width, labelsTop)
                        placedMenu.placeRelative(width, labelsTop + placedLabels.height)
                        placedDescription.placeRelative(0, if (oneLine) (height - placedDescription.height) / 2 else placedLabels.height)
                    }
                }
                trailing()
            }
        }
    }
}

/**
 * The title of a group and the number of its tasks.
 * A priority is drawn as at the tasks: its name may be a number, which next to the count reads as a second count.
 *
 * @param priorities whether the groups are those of the priorities
 */
// [impl->dsn~list-groups~1]
@Composable
private fun GroupHeading(group: Group, priorities: Boolean, archive: ((List<Entry>) -> Unit)?, modifier: Modifier) {
    val priority = group.value?.singleOrNull()?.takeIf { priorities }
    // [impl->dsn~archive-menu~1]
    var menuAt by remember { mutableStateOf<IntOffset?>(null) }
    val haptics = LocalHapticFeedback.current
    Box(if (archive == null) Modifier else Modifier.opensMenu(haptics) { menuAt = it }) {
        if (priority == null) {
            Text("${group.title} (${group.entries.size})", style = MaterialTheme.typography.titleSmall, modifier = modifier)
        } else {
            Row(modifier.semantics(mergeDescendants = true) {}, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                PriorityLabel(priority)
                Text("(${group.entries.size})", style = MaterialTheme.typography.titleSmall)
            }
        }
        if (archive != null) menuAt?.let { at ->
            Box(Modifier.offset { at }) {
                DropdownMenu(true, onDismissRequest = { menuAt = null }, modifier = Modifier.testTag("group-menu")) {
                    DropdownMenuItem(
                        text = { Text(if (group.entries.size == 1) "Archive the task to done.txt" else "Archive ${group.entries.size} tasks to done.txt") },
                        onClick = {
                            menuAt = null
                            archive(group.entries)
                        },
                        modifier = Modifier.testTag("menu-archive-group"),
                    )
                }
            }
        }
    }
}

/**
 * The menu that moves the due date of a task, or of the selected tasks.
 *
 * @param onEdit opens the edit dialog of the task whose card has the menu; not offered for several tasks
 */
// [impl->dsn~due-menu~1]
// [impl->dsn~multi-select~1]
@Composable
private fun DueMenu(expanded: Boolean, entries: List<Entry>, today: LocalDate, onEdit: () -> Unit, onDismiss: () -> Unit) {
    val setDue = LocalSetDue.current
    val entry = entries.singleOrNull()
    val skip = entry?.let { LocalSkip.current(it) }
    val periods = LocalPeriods.current
    val archive = LocalArchive.current
    // Read outside the menu: its popup gets the handler of the platform, not the one of the application.
    val uriHandler = LocalUriHandler.current
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    // Outside the menu, which is gone once the calendar opens.
    var picking by remember { mutableStateOf(false) }
    // The calendar covers the card, so its title names the task.
    if (picking) {
        DateChooser(
            if (entry == null) "Due date of ${entries.size} tasks" else "Due date: ${entry.task.description}",
            entries.map { it.task.due }.distinct().singleOrNull(),
            onChange = { setDue(entries, Task.parseDate(it)) },
        ) { picking = false }
    }
    DropdownMenu(expanded, onDismissRequest = onDismiss, modifier = Modifier.testTag("due-menu")) {
        if (entry == null) {
            DropdownMenuItem(text = { Text("${entries.size} selected tasks") }, onClick = {}, enabled = false, modifier = Modifier.testTag("menu-selection"))
            HorizontalDivider()
        }
        for ((title, date) in dueChoices(today)) {
            DropdownMenuItem(
                text = { Text("Due $title") },
                trailingIcon = { Text(date.toString(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                onClick = {
                    onDismiss()
                    setDue(entries, date)
                },
                modifier = Modifier.testTag("due-$date"),
            )
        }
        DropdownMenuItem(
            text = { Text("Edit date…") },
            onClick = {
                onDismiss()
                picking = true
            },
            modifier = Modifier.testTag("due-edit"),
        )
        // [impl->dsn~outlook-tag~1]
        entry?.task?.tag(Task.OUTLOOK)?.let(Outlook::entryId)?.takeIf { LocalOpensOutlook.current }?.let { entryId ->
            DropdownMenuItem(
                text = { Text("Focus in Outlook") },
                onClick = {
                    onDismiss()
                    uriHandler.openUri(Outlook.anchor(entryId))
                },
                modifier = Modifier.testTag("menu-outlook"),
            )
        }
        // A task that is due on its deadline has no due date to take away.
        if (entries.any { it.task.tag(Task.DUE) != null }) {
            DropdownMenuItem(
                text = { Text("No due date") },
                onClick = {
                    onDismiss()
                    setDue(entries, null)
                },
                modifier = Modifier.testTag("due-none"),
            )
        }
        if (entry != null) {
            HorizontalDivider()
            DropdownMenuItem(
                text = { Text("Edit…") },
                onClick = {
                    onDismiss()
                    onEdit()
                },
                modifier = Modifier.testTag("menu-edit"),
            )
        }
        // [impl->dsn~task-link-text~1]
        entry?.task?.let(::taskLink)?.let { link ->
            DropdownMenuItem(
                text = { Text("Copy link") },
                onClick = {
                    onDismiss()
                    scope.launch { clipboard.setClipEntry(plainText(link)) }
                },
                modifier = Modifier.testTag("menu-copy-link"),
            )
        }
        // [impl->dsn~archive-menu~1]
        if (entries.all { it.task.completed } && archive != null) {
            HorizontalDivider()
            DropdownMenuItem(
                text = { Text(if (entry == null) "Archive ${entries.size} tasks to done.txt" else "Archive to done.txt") },
                onClick = {
                    onDismiss()
                    archive(entries)
                },
                modifier = Modifier.testTag("menu-archive"),
            )
        }
        // [impl->dsn~skip-occurrence~1]
        if (skip != null) {
            // Apart from the days, so that a slip from *No due date* does not skip the task.
            HorizontalDivider()
            DropdownMenuItem(
                text = { Text("Skip this time") },
                // The day on which a task with `rec:` comes back; one of the schedule comes back on its next day of the schedule.
                trailingIcon = {
                    entry?.task?.nextOccurrence(today, periods)?.let { it.due ?: it.threshold }?.let { date ->
                        Text("next $date", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                onClick = {
                    onDismiss()
                    skip()
                },
                modifier = Modifier.testTag("menu-skip"),
            )
        }
    }
}

/** A button of half the usual height, so that two of them fit a card; without an action, it is disabled. */
@Composable
private fun StepButton(icon: ImageVector, description: String, tag: String, onClick: (() -> Unit)?) {
    IconButton(onClick = onClick ?: {}, enabled = onClick != null, modifier = Modifier.padding(start = 4.dp).size(width = 40.dp, height = 26.dp).testTag(tag)) {
        Icon(icon, contentDescription = description)
    }
}

/**
 * The tasks as a board: one column per group, side by side, each a list of task cards.
 * The board scrolls horizontally, each column vertically.
 *
 * A card is dragged to another column with the mouse, or with the finger after a long press,
 * as a plain drag with the finger scrolls. While a card is dragged, its description follows the pointer
 * and the column under the pointer is marked.
 *
 * @param moved the task of a card as it is after a move to another column; `null` if the column does not take it
 * @param onMove called when a card is dropped on a column that takes it, or next to a card of its own column
 * @param matrix whether the groups are the quadrants of the Eisenhower matrix, which stand two by two
 */
// [impl->dsn~board~1]
// [impl->dsn~board-drag~1]
@Composable
fun Board(
    groups: List<Group>,
    today: LocalDate,
    onToggle: (Entry) -> Unit,
    onOpen: (Entry) -> Unit,
    moved: (Entry, from: Group, to: Group) -> Task?,
    onMove: (Entry, from: Group, to: Group, at: Entry?, before: Boolean) -> Unit,
    empty: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    priorities: Boolean = false,
    matrix: Boolean = false,
) {
    if (groups.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            empty()
        }
        return
    }
    val currentGroups by rememberUpdatedState(groups)
    // A card is known by its column and its task, as a task with two projects has a card in two columns.
    val drag = remember { CardDrag<Pair<Int, Entry>>() }
    val columnBounds = remember { mutableStateMapOf<Int, Rect>() }
    fun columnUnderPointer(): Int? = currentGroups.indices.firstOrNull { columnBounds[it]?.contains(drag.pointer) == true }

    /**
     * Where the dragged card would be dropped: the column, if the card can change to it, and the card it is put next to, if any.
     * Within its column, the card takes the priority of the card it is put next to.
     * In another column, it keeps the priority that the column gives it, so that it has a place only next to cards of that priority.
     */
    // [impl->dsn~board-drag-position~1]
    fun drop(): Triple<Group, Pair<Int, Entry>?, Boolean>? {
        val (from, entry) = drag.dragged ?: return null
        val to = columnUnderPointer() ?: return null
        val task = if (from == to) entry.task else moved(entry, currentGroups[from], currentGroups[to])
        val card = task?.let { drag.target { it.first == to } }?.takeIf { (card) ->
            val other = card.second.task
            task.canStepOver(other, today) && (from == to || task.priority == other.priority)
        }
        return if (from == to && card == null || task == null) null else Triple(currentGroups[to], card?.first, card?.second ?: false)
    }
    val drop = drop()
    val target = drop?.first?.takeIf { it != drag.dragged?.let { (from) -> groups.getOrNull(from) } }

    val columns = rememberScrollState()
    var area by remember { mutableStateOf<Rect?>(null) }
    DragScroll(drag, columns, sideways = true) { area }
    Box(
        modifier.fillMaxSize().cancelDrag(drag).onGloballyPositioned {
            drag.origin = it.positionInRoot()
            area = it.boundsInRoot()
        },
    ) {
        // A column of another title is another column: it starts at its top instead of where its predecessor was scrolled to.
        val column: @Composable (Int, Modifier, Dp) -> Unit = { index, size, below ->
            val group = groups[index]
            key(group.title) {
                Column(
                    size
                        .onGloballyPositioned { columnBounds[index] = it.boundsInRoot() }
                        .background(
                            if (group == target) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent,
                            MaterialTheme.shapes.medium,
                        )
                        .testTag("board-column"),
                ) {
                    val archive = LocalArchive.current?.takeIf { group.entries.isNotEmpty() && group.entries.all { it.task.completed } }
                    GroupHeading(group, priorities, archive, Modifier.padding(horizontal = 4.dp, vertical = 6.dp).testTag("board-column-title"))
                    val list = rememberLazyListState()
                    DragScroll(drag, list) { columnBounds[index] }
                    LazyColumn(
                        state = list,
                        contentPadding = PaddingValues(bottom = below),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(group.entries, key = { it.index }) { entry ->
                            val source = Modifier.cardDrag(drag, index to entry) {
                                drop()?.let { (to, card, before) -> onMove(entry, group, to, card?.second, before) }
                            }
                            Box(source) {
                                TaskCard(entry, today, onToggle = { onToggle(entry) }, onOpen = { onOpen(entry) })
                            }
                        }
                    }
                }
            }
        }
        val room = LocalFloatingButtonsRoom.current + LocalMessageRoom.current
        if (matrix) {
            // [impl->dsn~board-matrix~1]
            BoxWithConstraints(Modifier.fillMaxSize()) {
                // Half of a phone is too narrow for a card, so the matrix scrolls sideways there and keeps its two rows.
                val width = maxOf(320.dp, (maxWidth - 24.dp) / 2)
                Column(
                    Modifier.fillMaxSize().horizontalScroll(columns).padding(horizontal = 8.dp).testTag("board"),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    groups.indices.chunked(2).forEachIndexed { row, indices ->
                        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (index in indices) {
                                val frame = Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
                                column(index, Modifier.width(width).fillMaxHeight().then(frame).padding(horizontal = 6.dp), if (row == 0) 6.dp else room)
                            }
                        }
                    }
                }
            }
        } else {
            Row(
                Modifier.fillMaxSize().horizontalScroll(columns).padding(horizontal = 8.dp).testTag("board"),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (index in groups.indices) column(index, Modifier.width(320.dp).fillMaxHeight(), room)
            }
        }
        DragMarks(drag, drag.dragged?.second?.task?.description, drop?.second?.let { card -> drag.cards[card]?.let { it to drop.third } })
    }
}
