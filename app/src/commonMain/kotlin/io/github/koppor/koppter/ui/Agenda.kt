package io.github.koppor.koppter.ui

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.round
import androidx.compose.foundation.ScrollState
import androidx.compose.ui.text.style.TextDecoration
import kotlin.math.abs
import androidx.compose.ui.graphics.luminance
import androidx.compose.runtime.key
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import io.github.koppor.koppter.plan.Span
import io.github.koppor.koppter.plan.lanes
import io.github.koppor.koppter.plan.sidelined
import androidx.compose.material3.Checkbox
import io.github.koppor.koppter.outlook.OutlookCalendar
import io.github.koppor.koppter.outlook.OutlookBusy
import kotlin.time.Duration.Companion.minutes
import io.github.koppor.koppter.todotxt.Task
import androidx.compose.runtime.mutableStateListOf
import io.github.koppor.koppter.todotxt.LEVEL_SEPARATOR
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalDensity
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ArrowDropDown
import io.github.koppor.koppter.storage.Settings
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.layout.layout
import kotlinx.coroutines.launch
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.koppor.koppter.plan.CalendarTxt
import io.github.koppor.koppter.plan.TextBlock
import io.github.koppor.koppter.todotxt.Entry
import io.github.koppor.koppter.todotxt.Group
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus

private const val NO_PLAN = "Nothing is planned yet. Plan gives the open tasks their times."

/**
 * What is up today and on the six days after it: the blocks of the plan by day, each with its task,
 * today and the two days after it also without blocks,
 * and for today the tasks that are due but have no block today.
 */
// [impl->dsn~agenda~1]
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Agenda(
    blocks: List<TextBlock>?,
    dueUnplanned: List<Entry>,
    entryOf: (TextBlock) -> Entry?,
    today: LocalDate,
    onToggle: (Entry) -> Unit,
    onOpen: (Entry) -> Unit,
    onWorked: (Entry, Int) -> Unit,
    days: Int = 7,
    running: Entry? = null,
    onClock: (Entry) -> Unit = {},
    groupsOf: (List<Entry>) -> List<Group>? = { null },
    /** Whether a block names its times; `Today` leaves them to its calendar and keeps only their order. */
    times: Boolean = true,
    /** Plans again with the saved configuration; `null` if the storage keeps no configuration. */
    onPlanAgain: (() -> Unit)? = null,
    /** What the last [onPlanAgain] did not understand or could not read. */
    planProblems: List<String> = emptyList(),
) {
    // A block is counted once, also when the button is hit twice.
    val counted = remember { mutableStateListOf<TextBlock>() }
    BoxWithConstraints {
        val narrow = maxWidth < 500.dp
        // A fixed width keeps the cards of today flush, whatever the length of a block, once it is counted, and for a task without a block.
        val todayActions = @Composable { content: @Composable () -> Unit ->
            if (narrow) {
                Column(Modifier.width(88.dp), horizontalAlignment = Alignment.CenterHorizontally) { content() }
            } else {
                Row(Modifier.width(184.dp), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) { content() }
            }
        }
        // The space below lets the last task scroll clear of the floating buttons.
        Column(Modifier.verticalScroll(rememberScrollState()).padding(start = 8.dp, top = 8.dp, end = 8.dp, bottom = LocalFloatingButtonsRoom.current + LocalMessageRoom.current).testTag("agenda"), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (blocks == null) Text(NO_PLAN, Modifier.padding(8.dp))
            // [impl->dsn~stale-blocks~1]
            val lastDay = today.plus(DatePeriod(days = days - 1))
            val stale = blocks.orEmpty().count { it.date >= today && it.date <= lastDay && entryOf(it) == null }
            if (stale > 0) {
                Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth().testTag("agenda-stale")) {
                    Row(Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (stale == 1) "1 block changed since planning" else "$stale blocks changed since planning",
                            modifier = Modifier.weight(1f).padding(vertical = 8.dp),
                        )
                        onPlanAgain?.let { TextButton(onClick = it, modifier = Modifier.testTag("agenda-plan-again")) { Text("Plan again", softWrap = false) } }
                    }
                }
            }
            planProblems.forEach { Text(it, Modifier.padding(horizontal = 4.dp).testTag("agenda-plan-problem"), color = MaterialTheme.colorScheme.error) }
            for (offset in 0 until days) {
                val day = today.plus(DatePeriod(days = offset))
                val ofDay = blocks.orEmpty().filter { it.date == day }
                if (ofDay.isEmpty() && offset > 2) continue
                Text(
                    listOfNotNull("Today".takeIf { offset == 0 }, "Tomorrow".takeIf { offset == 1 }, CalendarTxt.dayText(day)).joinToString(" · "),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp, start = 4.dp).testTag("agenda-day-$day"),
                )
                if (ofDay.isEmpty()) Text("No block", Modifier.padding(start = 4.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                val blockRow = @Composable { block: TextBlock ->
                    val entry = entryOf(block)
                    val time = @Composable {
                        Text(CalendarTxt.timesText(block.span), fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelLarge, modifier = Modifier.width(96.dp))
                    }
                    val card = @Composable {
                        if (entry != null) {
                            TaskCard(entry, today, onToggle = { onToggle(entry) }, onOpen = { onOpen(entry) })
                        } else {
                            // [impl->dsn~stale-blocks~1]
                            // The task was completed, deleted or edited after it was planned.
                            // An outline, not the filled card of a task: it holds a time of the plan, yet has nothing to tick off.
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                color = Color.Transparent,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("${block.text} · changed since planning", Modifier.padding(12.dp).testTag("agenda-stale-block"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    val actions = @Composable {
                        // [impl->dsn~time-spent~1]
                        if (entry != null && offset == 0 && block !in counted) {
                            val length = Task.durationText(block.span.length.minutes)
                            TooltipBox(
                                positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Below),
                                tooltip = { PlainTooltip { Text("Add $length to the time spent on this task") } },
                                state = rememberTooltipState(),
                            ) {
                                TextButton(
                                    onClick = {
                                        counted += block
                                        onWorked(entry, block.span.length)
                                    },
                                    modifier = Modifier.testTag("agenda-worked"),
                                ) { Text("+$length${if (narrow) "\n" else " "}spent", textAlign = TextAlign.Center) }
                            }
                        }
                        if (entry != null && offset == 0) ClockButton(entry, running, onClock)
                    }
                    if (narrow) {
                        // On a phone, the time and the buttons stand in two lines beside the card, so that a block takes one row and more of the day is in view.
                        Row(Modifier.testTag("agenda-block"), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (times) Text(CalendarTxt.timesText(block.span).replace("-", "\n"), fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelLarge)
                            Box(Modifier.weight(1f)) { card() }
                            if (offset == 0) todayActions(actions)
                        }
                    } else {
                        Row(Modifier.testTag("agenda-block"), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (times) time()
                            Box(Modifier.weight(1f)) { card() }
                            if (offset == 0) todayActions(actions)
                        }
                    }
                }
                // [impl->dsn~today-groups~1]
                // Within a group, the blocks keep the order of the day; a task in two groups shows in both, as in the list.
                val groups = if (offset == 0) groupsOf(ofDay.mapNotNull(entryOf).distinct()) else null
                if (groups == null) {
                    ofDay.forEach { blockRow(it) }
                } else {
                    for (group in groups) {
                        Text(group.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp, start = 4.dp).testTag("agenda-group"))
                        ofDay.filter { entryOf(it) in group.entries }.forEach { blockRow(it) }
                    }
                    // A block whose task has changed since planning belongs to no group.
                    ofDay.filter { entryOf(it) == null }.forEach { blockRow(it) }
                }
                if (offset == 0 && dueUnplanned.isNotEmpty()) {
                    Text(
                        "Due and without a block today",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 8.dp, start = 4.dp).testTag("agenda-due"),
                    )
                    for (entry in dueUnplanned) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(if (narrow) 4.dp else 8.dp)) {
                            Box(Modifier.weight(1f)) { TaskCard(entry, today, onToggle = { onToggle(entry) }, onOpen = { onOpen(entry) }) }
                            todayActions { ClockButton(entry, running, onClock) }
                        }
                    }
                }
            }
        }
    }
}

/** The calendar of `Today` still shows the start of the text of a block. */
private val MIN_CALENDAR_WIDTH = 260.dp

/** A block of half an hour still shows the start of its text; a whole day fits on a phone that is held upright. */
internal val MIN_HOUR_HEIGHT = 20.dp

private const val MAX_ZOOM = 6f

/** Shrinks and grows the hours of a calendar; [zoom] 1 fits the day into the height, as a full day then leaves too little room for the text of short blocks. */
// [impl->dsn~today-zoom~1]
@Composable
internal fun ZoomButtons(zoom: Float, onZoom: (Float) -> Unit, tag: String) {
    TextButton(onClick = { onZoom(maxOf(1f, zoom / 1.5f)) }, enabled = zoom > 1f, modifier = Modifier.testTag("$tag-zoom-out")) { Text("Zoom out", softWrap = false) }
    TextButton(onClick = { onZoom(minOf(MAX_ZOOM, zoom * 1.5f)) }, enabled = zoom < MAX_ZOOM, modifier = Modifier.testTag("$tag-zoom-in")) { Text("Zoom in", softWrap = false) }
}

/**
 * The appointments of Outlook and the events of the calendars with busy times that the calendar views show next to the blocks of the plan, and what the user does with one.
 *
 * @param all the appointments of Outlook, without those of a hidden calendar
 * @param onShow reads the appointments and events of the days from the first to before the second, which the view shows
 * @param sidelined whether the time of the appointment counts as free for planning
 * @param events the events of the calendars with busy times that are shown
 * @param calendars the calendars that the view shows or hides
 * @param onShowCalendar shows the calendar or hides it, by its key
 * @param sidelineWords the words of the sideline, by which every event and appointment with one in its title counts as free for planning
 * @param sidelinedEvents the UIDs of the events that the user put on the sideline one by one
 * @param onEventSideline puts the event, for a repeating one all its occurrences, on the sideline or takes it off
 * @param onTitleSideline adds the title to the words of the sideline, or removes the words that it contains
 * @param showsPlan whether the calendar views show the blocks of the plan as well, or the appointments and events only
 */
// [impl->dsn~outlook-appointments~1]
// [impl->dsn~calendar-events~1]
class CalendarAppointments(
    val all: List<OutlookBusy>,
    val onShow: suspend (LocalDate, LocalDate) -> Unit,
    val sidelined: (OutlookBusy) -> Boolean,
    val onOpen: (OutlookBusy) -> Unit,
    val onSideline: (OutlookBusy, Boolean) -> Unit,
    val events: List<CalendarEvent> = emptyList(),
    val calendars: List<ViewCalendar> = emptyList(),
    val onShowCalendar: (String, Boolean) -> Unit = { _, _ -> },
    val sidelineWords: List<String> = emptyList(),
    val sidelinedEvents: Set<String> = emptySet(),
    val onEventSideline: (CalendarEvent, Boolean) -> Unit = { _, _ -> },
    val onTitleSideline: (String, Boolean) -> Unit = { _, _ -> },
    val showsPlan: Boolean = true,
) {
    fun onDay(day: LocalDate): List<Pair<OutlookBusy, Span>> = OutlookCalendar.onDay(all, day)

    fun eventsOn(day: LocalDate): List<CalendarEvent> = events.filter { it.block.date == day }.sortedBy { it.block.span.start }

    /** The spans of all that is shown on the day, so that the view chooses its hours. */
    fun spansOn(day: LocalDate): List<Span> = onDay(day).map { it.second } + eventsOn(day).map { it.block.span }
}

/** The calendars with a switch each, so that the user hides one whose events are not wanted in the view; planning keeps their times free all the same. */
// [impl->dsn~calendar-events~1]
@Composable
private fun CalendarsButton(appointments: CalendarAppointments) {
    var menu by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { menu = true }, modifier = Modifier.testTag("week-calendars")) {
            Text("Calendars", softWrap = false)
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(menu, onDismissRequest = { menu = false }, modifier = Modifier.testTag("week-calendars-menu")) {
            Text(
                "Shown in Week and Today",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            )
            // [impl->dsn~calendar-plan-switch~1]
            DropdownMenuItem(
                text = { Text("Planned tasks") },
                leadingIcon = { Checkbox(appointments.showsPlan, onCheckedChange = null) },
                trailingIcon = { Box(Modifier.size(12.dp).background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.extraSmall)) },
                onClick = { appointments.onShowCalendar(Settings.PLAN_SOURCE, !appointments.showsPlan) },
                modifier = Modifier.testTag("week-calendar-plan"),
            )
            for (calendar in appointments.calendars) {
                DropdownMenuItem(
                    text = { Text(calendar.name) },
                    leadingIcon = { Checkbox(calendar.shown, onCheckedChange = null) },
                    // The color by which the view tells its entries apart.
                    trailingIcon = {
                        val color = if (calendar.key == Settings.OUTLOOK_SOURCE) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.tertiary
                        Box(Modifier.size(12.dp).background(color, MaterialTheme.shapes.extraSmall))
                    },
                    // The menu stays open, so that several calendars are switched at once.
                    onClick = { appointments.onShowCalendar(calendar.key, !calendar.shown) },
                    modifier = Modifier.testTag("week-calendar"),
                )
            }
        }
    }
}

/** The week and the scroll positions of [Week], kept by `App` while another view is shown. */
class WeekState {
    var monday by mutableStateOf<LocalDate?>(null)
    // Created in the first composition, when the width of a day is known; null scrolls to today again.
    var horizontal: ScrollState? = null
    val vertical = ScrollState(0)
    var zoom by mutableStateOf(1f)
}

/** The blocks of the plan of one week as a calendar: one column per day, the time running down; with [appointments], those of Outlook next to them. */
// [impl->dsn~agenda~1]
@Composable
fun Week(
    blocks: List<TextBlock>?,
    entryOf: (TextBlock) -> Entry?,
    suffixOf: (Entry) -> String,
    today: LocalDate,
    onOpen: (Entry) -> Unit,
    appointments: CalendarAppointments? = null,
    matches: (TextBlock) -> Boolean = { true },
    state: WeekState = remember { WeekState() },
) {
    val thisWeek = today.minus(DatePeriod(days = today.dayOfWeek.isoDayNumber - 1))
    val monday = state.monday ?: thisWeek
    val days = (0..6).map { monday.plus(DatePeriod(days = it)) }
    // [impl->dsn~outlook-appointments~1]
    LaunchedEffect(monday, appointments != null) { appointments?.onShow(monday, monday.plus(DatePeriod(days = 7))) }
    val ofWeek = blocks.orEmpty().filter { it.date in days }
    val spans = ofWeek.map { it.span } + days.flatMap { day -> appointments?.spansOn(day).orEmpty() }
    // Office hours at least, so that an empty week has a grid as well.
    val firstHour = minOf(8, spans.minOfOrNull { it.start / 60 } ?: 8)
    val lastHour = maxOf(18, spans.maxOfOrNull { (it.end + 59) / 60 } ?: 18)

    Column(Modifier.padding(8.dp).testTag("week")) {
        // On a phone, the buttons after the title wrap to a second row rather than squeeze it.
        FlowRow(itemVerticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { state.monday = monday.minus(DatePeriod(days = 7)) }, modifier = Modifier.testTag("week-previous")) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous week")
            }
            IconButton(onClick = { state.monday = monday.plus(DatePeriod(days = 7)) }, modifier = Modifier.testTag("week-next")) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next week")
            }
            // On a phone, the title takes a second line, not the buttons beside it.
            Text("Week ${CalendarTxt.week(monday)} · $monday to ${days.last()}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.testTag("week-title"))
            if (monday != thisWeek) TextButton(onClick = { state.monday = null; state.horizontal = null }, modifier = Modifier.testTag("week-today")) { Text("This week", softWrap = false) }
            if (!appointments?.calendars.isNullOrEmpty()) CalendarsButton(appointments)
            // [impl->dsn~week-zoom~1]
            ZoomButtons(state.zoom, { state.zoom = it }, "week")
        }
        if (blocks == null) Text(NO_PLAN, Modifier.padding(8.dp))
        // The hours in view stay in view: the scroll grows and shrinks with them, once the zoomed week is laid out.
        var laidOutZoom by remember { mutableStateOf(state.zoom) }
        LaunchedEffect(state.zoom) {
            withFrameNanos {}
            state.vertical.scrollTo((state.vertical.value * state.zoom / laidOutZoom).roundToInt())
            laidOutZoom = state.zoom
        }
        BoxWithConstraints(Modifier.fillMaxSize()) {
            // On a phone, the days keep a readable width and the week scrolls sideways.
            val dayWidth = maxOf(110.dp, (maxWidth - 44.dp) / 7)
            // The hours share the height that is left, so that the week is seen at once; only in a very low window the week scrolls.
            val hourHeight = maxOf(MIN_HOUR_HEIGHT, (maxHeight - 28.dp - LocalFloatingButtonsRoom.current) / (lastHour - firstHour)) * state.zoom
            // Today stands second, after yesterday, or first where two days do not fit; the scroll state clamps it to the end of the week.
            val horizontal = state.horizontal ?: with(LocalDensity.current) {
                val index = today.dayOfWeek.isoDayNumber - 1
                val first = if (maxWidth - 44.dp >= dayWidth * 2) maxOf(0, index - 1) else index
                ScrollState((dayWidth * first).roundToPx())
            }.also { state.horizontal = it }
            // The hours stay in view while the days scroll sideways.
            Row(Modifier.verticalScroll(state.vertical).padding(bottom = LocalFloatingButtonsRoom.current)) {
                Column(Modifier.width(44.dp).padding(top = 28.dp).testTag("week-hours")) {
                    for (hour in firstHour until lastHour) {
                        Text("${hour.toString().padStart(2, '0')}:00", Modifier.height(hourHeight), style = MaterialTheme.typography.labelSmall)
                    }
                }
                Row(Modifier.horizontalScroll(horizontal)) {
                    for (day in days) {
                        Column(Modifier.width(dayWidth)) {
                            Text(
                                CalendarTxt.dayText(day).replace("${day.year}-", ""),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (day == today) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.height(28.dp).padding(start = 4.dp),
                            )
                            DayColumn(ofWeek.filter { it.date == day }, firstHour, lastHour, hourHeight, entryOf, suffixOf, onOpen, highlight = day == today, appointments = appointments, day = day, scroll = state.vertical, top = 28.dp, matches = matches)
                        }
                    }
                }
            }
        }
    }
}

/** Starts the clock of the task, or stops it if it runs. */
// [impl->dsn~time-tracking~1]
@Composable
private fun ClockButton(entry: Entry, running: Entry?, onClock: (Entry) -> Unit) {
    if (entry == running) {
        // Stays a word: the running task is the exception in the list, and core Material icons have no stop symbol.
        TextButton(onClick = { onClock(entry) }, modifier = Modifier.testTag("clock-stop")) { Text("Stop") }
    } else {
        IconButton(onClick = { onClock(entry) }, modifier = Modifier.testTag("clock-start")) {
            Icon(Icons.Default.PlayArrow, contentDescription = "Start")
        }
    }
}

/** The task whose clock runs, with the time since its start; shown above every view. */
// [impl->dsn~time-tracking~1]
@Composable
fun RunningClock(entry: Entry, now: kotlinx.datetime.LocalDateTime, onOpen: () -> Unit, onStop: () -> Unit, onAway: (() -> Unit)?) {
    val started = entry.task.started ?: return
    val elapsed = entry.task.runningFor(now)
    Surface(color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.fillMaxWidth().testTag("running-clock")) {
        BoxWithConstraints {
            val title = @Composable { modifier: Modifier ->
                Text(
                    entry.task.description,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = modifier.clickable(onClick = onOpen),
                )
            }
            val controls = @Composable {
                Text(
                    "since ${started.time.toString().take(5)} · ${Task.durationText(elapsed).ifEmpty { "0m" }}",
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 8.dp).testTag("running-clock-time"),
                )
                onAway?.let { TextButton(onClick = it, modifier = Modifier.testTag("go-away")) { Text("Away") } }
                TextButton(onClick = onStop, modifier = Modifier.testTag("running-clock-stop")) { Text("Stop") }
            }
            if (maxWidth < 600.dp) {
                // On a phone, the task gets a line of its own, so that its name is read in full.
                Column(Modifier.padding(start = 12.dp, top = 6.dp, end = 4.dp)) {
                    title(Modifier)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f))
                        controls()
                    }
                }
            } else {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    title(Modifier.weight(1f))
                    controls()
                }
            }
        }
    }
}

/** Since when the user is away, with the time since then; *Back* ends it. */
// [impl->dsn~time-log~1]
@Composable
fun AwayBar(since: kotlinx.datetime.LocalDateTime, now: kotlinx.datetime.LocalDateTime, onBack: () -> Unit) {
    val elapsed = Task.between(since, now)
    Surface(color = MaterialTheme.colorScheme.tertiaryContainer, modifier = Modifier.fillMaxWidth().testTag("away-bar")) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Away", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            Text(
                "since ${since.time.toString().take(5)} · ${Task.durationText(elapsed).ifEmpty { "0m" }}",
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            TextButton(onClick = onBack, modifier = Modifier.testTag("away-back")) { Text("Back") }
        }
    }
}

/** The blocks of one day at their times, the hours from [firstHour] to [lastHour] running down; [nowMinute] draws a line at that time. */
@Composable
internal fun DayColumn(
    blocks: List<TextBlock>,
    firstHour: Int,
    lastHour: Int,
    hourHeight: androidx.compose.ui.unit.Dp,
    entryOf: (TextBlock) -> Entry?,
    suffixOf: (Entry) -> String,
    onOpen: (Entry) -> Unit,
    highlight: Boolean,
    nowMinute: Int? = null,
    appointments: CalendarAppointments? = null,
    day: LocalDate? = null,
    /** Whether a block names its end as well, where the grid is too coarse to read it from. */
    ends: Boolean = false,
    /** Whether a block names its title before its times, in a column too narrow for both on one line: a short block then still shows what it is. */
    titleFirst: Boolean = false,
    /** What scrolls the column from its top on: the text of a block then stays in view while the start of the block is scrolled out of it. */
    scroll: ScrollState? = null,
    /** Where the column starts within what [scroll] moves, below the name of the day in the week. */
    top: androidx.compose.ui.unit.Dp = 0.dp,
    /** Whether a block matches the filter; one that does not is kept in gray, so that the day still shows its time as taken. */
    matches: (TextBlock) -> Boolean = { true },
) {
    // [impl->dsn~calendar-plan-switch~1]
    val blocks = if (appointments?.showsPlan == false) emptyList() else blocks
    val ofDay = day?.let { appointments?.onDay(it) }.orEmpty()
    val events = day?.let { appointments?.eventsOn(it) }.orEmpty()
    // [impl->dsn~calendar-lanes~1]
    // Entries that take the same time stand side by side, appointments and events before the blocks of the plan.
    val lanes = lanes(ofDay.map { it.second } + events.map { it.block.span } + blocks.map { it.span })
    BoxWithConstraints(
        Modifier.fillMaxWidth().height(hourHeight * (lastHour - firstHour))
            .background(if (highlight) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent),
    ) {
        val width = maxWidth
        fun place(index: Int, span: Span): Modifier {
            val lane = lanes[index]
            return Modifier.offset(x = width * lane.index / lane.count, y = hourHeight * (span.start - firstHour * 60) / 60)
                .width(width / lane.count).height(hourHeight * span.length / 60)
        }
        for (hour in 0 until lastHour - firstHour) HorizontalDivider(Modifier.offset(y = hourHeight * hour))
        val now = nowMinute?.takeIf { it in firstHour * 60 until lastHour * 60 }?.let { hourHeight * (it - firstHour * 60) / 60 }
        // [impl->dsn~today~1]
        // Behind the blocks: over them, the line looked like a stroke through the text of a block.
        now?.let { HorizontalDivider(Modifier.offset(y = it).testTag("today-now"), thickness = 2.dp, color = MaterialTheme.colorScheme.primary) }
        // [impl->dsn~outlook-appointments~1]
        if (appointments != null) {
            ofDay.forEachIndexed { index, (appointment, span) ->
                key(appointment.entryId, appointment.start) {
                    AppointmentBox(appointment, span, appointments, place(index, span))
                }
            }
            // [impl->dsn~calendar-events~1]
            events.forEachIndexed { index, event ->
                EventBox(event, appointments, place(ofDay.size + index, event.block.span))
            }
        }
        blocks.forEachIndexed { index, block ->
            val entry = entryOf(block)
            val matching = matches(block)
            Surface(
                color = if (!matching) MaterialTheme.colorScheme.surface else if (entry != null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (entry != null && matching) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                border = if (matching) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = MaterialTheme.shapes.extraSmall,
                modifier = place(ofDay.size + events.size + index, block.span).padding(horizontal = 2.dp)
                    // A block that follows another one at once is told apart from it.
                    .padding(bottom = 1.dp)
                    .clickable(enabled = entry != null) { entry?.let(onOpen) }
                    .testTag(if (matching) "week-block" else "week-block-unmatched"),
            ) {
                Text(
                    CalendarTxt.timesText(block.span).let { if (ends) it else it.substringBefore('-') }.let { times ->
                        val title = entry?.let { it.task.description + suffixOf(it) } ?: block.text
                        if (titleFirst) "$title\n$times" else "$times $title"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp).then(
                        if (scroll == null) Modifier else Modifier.offset {
                            val blockTop = (hourHeight * (block.span.start - firstHour * 60) / 60).roundToPx()
                            val room = (hourHeight * block.span.length / 60 - MIN_HOUR_HEIGHT).roundToPx()
                            IntOffset(0, (scroll.value - top.roundToPx() - blockTop).coerceIn(0, maxOf(0, room)))
                        },
                    ),
                )
            }
        }
        // In front of the blocks and half beyond their left edge, clear of the text, so that the minute is seen also within a block.
        now?.let { Box(Modifier.offset(x = (-5).dp, y = it - 3.dp).size(8.dp).background(MaterialTheme.colorScheme.primary, CircleShape).testTag("today-now-dot")) }
        // [impl->dsn~calendar-hidden~1]
        if (scroll != null) HiddenHints(ofDay.map { it.second } + events.map { it.block.span } + blocks.map { it.span }, firstHour, hourHeight, scroll, top)
    }
}

/**
 * Over the edges of a scrolled day, the number of its entries that lie beyond them; a tap scrolls to the nearest one.
 * An entry counts as hidden when it reaches beyond the edge and not a line of it is in view; on a phone, the lower hint stands above the floating buttons, while an entry behind them is seen.
 */
@Composable
private fun HiddenHints(spans: List<Span>, firstHour: Int, hourHeight: androidx.compose.ui.unit.Dp, scroll: ScrollState, top: androidx.compose.ui.unit.Dp) {
    val density = LocalDensity.current
    val buttons = LocalFloatingButtonsRoom.current
    val scope = rememberCoroutineScope()
    fun px(minute: Int) = with(density) { (hourHeight * (minute - firstHour * 60) / 60).roundToPx() }
    // Within the column; read in a derived state, so that a scroll recomposes only when the hidden entries change.
    fun shown() = with(density) {
        val from = scroll.value - top.roundToPx()
        from..from + scroll.viewportSize
    }
    val line = with(density) { MIN_HOUR_HEIGHT.roundToPx() }
    val above by remember(spans, hourHeight) { derivedStateOf { shown().first.let { edge -> spans.filter { px(it.start) < edge && px(it.end) < edge + line } } } }
    val below by remember(spans, hourHeight) { derivedStateOf { shown().last.let { edge -> spans.filter { px(it.end) > edge && px(it.start) > edge - line } } } }
    @Composable
    fun hint(hidden: List<Span>, edge: Boolean, target: () -> Int) {
        if (hidden.isEmpty()) return
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            shape = MaterialTheme.shapes.small,
            // At the end, small: the text of a block that runs across the edge stays in view beside it.
            modifier = Modifier.padding(horizontal = 4.dp)
                .layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)
                    layout(constraints.maxWidth, placeable.height) {
                        val range = shown()
                        placeable.place(constraints.maxWidth - placeable.width, if (edge) range.first else range.last - buttons.roundToPx() - placeable.height)
                    }
                }
                .clickable { scope.launch { scroll.animateScrollTo(target()) } }
                .testTag(if (edge) "calendar-hidden-above" else "calendar-hidden-below"),
        ) {
            Text("${hidden.size} hidden ${if (edge) "↑" else "↓"}", style = MaterialTheme.typography.labelSmall, softWrap = false, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
        }
    }
    val topPx = with(density) { top.roundToPx() }
    // The nearest hidden entry comes in view with an hour before it, or at the top when it lies below.
    hint(above, true) { maxOf(0, topPx + px(above.maxOf { it.start } - 60)) }
    hint(below, false) { topPx + px(below.minOf { it.start }) }
}

/**
 * An event of a calendar with busy times in a calendar view; one on the sideline is pale.
 * A click, also a secondary one, offers to put the event or every event with its title on the sideline, or to take it off.
 */
// [impl->dsn~calendar-events~1]
// [impl->dsn~event-sideline~1]
// [impl->dsn~title-sideline~1]
@Composable
private fun EventBox(event: CalendarEvent, actions: CalendarAppointments, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    var menu by remember { mutableStateOf(false) }
    var menuAt by remember { mutableStateOf(Offset.Zero) }
    val byId = event.uid.isNotEmpty() && event.uid in actions.sidelinedEvents
    val byWord = sidelined(event.block.text, actions.sidelineWords)
    val sidelined = byId || byWord
    Box(modifier) {
        Surface(
            color = if (sidelined) colors.tertiaryContainer.copy(alpha = 0.3f) else colors.tertiaryContainer,
            contentColor = if (sidelined) colors.onSurface else colors.onTertiaryContainer,
            shape = MaterialTheme.shapes.extraSmall,
            border = if (sidelined) BorderStroke(1.dp, colors.outline) else null,
            modifier = Modifier.padding(horizontal = 2.dp).padding(bottom = 1.dp).fillMaxSize().opensMenu({ menuAt = it }) { menu = true }
                .testTag(if (sidelined) "calendar-event-sideline" else "calendar-event"),
        ) {
            // A bar on the left, as Outlook marks the entries of a calendar, tells an event from a block of the plan.
            Row {
                Box(Modifier.width(3.dp).fillMaxHeight().background(colors.tertiary))
                Text(
                    "${CalendarTxt.timesText(event.block.span).substringBefore('-')} ${event.block.text.ifEmpty { "(no title)" }}",
                    style = MaterialTheme.typography.labelSmall,
                    textDecoration = if (sidelined) TextDecoration.LineThrough else null,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                )
            }
        }
        // A menu opens below its anchor: one of no size at the click puts it under the pointer, not below the whole event.
        Box(Modifier.offset { menuAt.round() }) {
            DropdownMenu(menu, onDismissRequest = { menu = false }, modifier = Modifier.testTag("event-menu")) {
                // A word sidelines the event already: putting it on the sideline by its UID as well would change nothing that shows.
                if (event.uid.isNotEmpty() && (byId || !byWord)) {
                    DropdownMenuItem(
                        text = { Text((if (byId) "Take this event off the sideline" else "Sideline this event: its time counts as free") + if (event.recurring) ", all its occurrences" else "") },
                        onClick = {
                            menu = false
                            actions.onEventSideline(event, !byId)
                        },
                        modifier = Modifier.testTag("event-sideline"),
                    )
                }
                TitleSidelineItem(event.block.text, actions) { menu = false }
            }
        }
    }
}

/** Opens a menu on a click and on a secondary click, which a user of a mouse expects for a menu; [at] learns where the pointer pressed. */
private fun Modifier.opensMenu(at: (Offset) -> Unit, open: () -> Unit): Modifier =
    clickable(onClick = open).pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent()
                if (event.type != PointerEventType.Press) continue
                event.changes.firstOrNull()?.let { at(it.position) }
                if (event.buttons.isSecondaryPressed) open()
            }
        }
    }

/**
 * The item of a menu that puts every event and appointment with the title on the sideline by a word, or takes the words off that put it there.
 * An entry without title has none, as an empty word would match everything.
 */
// [impl->dsn~title-sideline~1]
@Composable
private fun TitleSidelineItem(title: String, actions: CalendarAppointments, close: () -> Unit) {
    if (title.isBlank()) return
    val words = actions.sidelineWords.filter { sidelined(title, listOf(it)) }
    DropdownMenuItem(
        text = {
            Text(
                if (words.isEmpty()) "Sideline everything titled \"${shortTitle(title)}\"" else "Remove from the sideline words: ${words.joinToString(", ") { "\"${shortTitle(it)}\"" }}",
            )
        },
        onClick = {
            close()
            actions.onTitleSideline(title, words.isEmpty())
        },
        modifier = Modifier.testTag("title-sideline"),
    )
}

/** A title as a menu names it: a long one is cut, so that the menu stays narrower than a phone. */
private fun shortTitle(title: String): String = if (title.length <= 40) title else title.take(39).trimEnd() + "…"

/**
 * An appointment of Outlook in a calendar view, in the color of its category in Outlook, so that it is recognized; one on the sideline is pale.
 * A click offers to open it in Outlook and to put it on the sideline or take it off.
 */
// [impl->dsn~outlook-appointments~1]
// [impl->dsn~outlook-sideline~1]
@Composable
private fun AppointmentBox(appointment: OutlookBusy, span: Span, actions: CalendarAppointments, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    var menu by remember { mutableStateOf(false) }
    var menuAt by remember { mutableStateOf(Offset.Zero) }
    val sidelined = actions.sidelined(appointment)
    // The color is data that Outlook gives, not a color of the application: it is what the user knows the appointment by.
    val own = OutlookCalendar.rgb(appointment.color)?.let { (red, green, blue) -> Color(red, green, blue) }
    val container = (own ?: colors.secondaryContainer).let { if (sidelined) it.copy(alpha = 0.3f) else it }
    // Of the two text colors of the theme, the one that stands out more from the background.
    val content = when {
        sidelined || own == null -> if (own == null) colors.onSecondaryContainer else colors.onSurface
        abs(colors.onSurface.luminance() - own.luminance()) >= abs(colors.inverseOnSurface.luminance() - own.luminance()) -> colors.onSurface
        else -> colors.inverseOnSurface
    }
    Box(modifier) {
        Surface(
            color = container,
            contentColor = content,
            shape = MaterialTheme.shapes.extraSmall,
            border = if (sidelined) BorderStroke(1.dp, own ?: colors.outline) else null,
            // [impl->dsn~outlook-mirror~1]
            // One of a mirror or of an iCalendar file has no EntryID: Outlook cannot open or sideline it.
            modifier = Modifier.padding(horizontal = 2.dp).fillMaxSize().then(if (appointment.entryId.isEmpty()) Modifier else Modifier.opensMenu({ menuAt = it }) { menu = true })
                .testTag(if (sidelined) "calendar-appointment-sideline" else "calendar-appointment"),
        ) {
            Text(
                "${CalendarTxt.timesText(span).substringBefore('-')} ${appointment.subject.ifEmpty { "(no subject)" }}",
                style = MaterialTheme.typography.labelSmall,
                textDecoration = if (sidelined) TextDecoration.LineThrough else null,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
            )
        }
        Box(Modifier.offset { menuAt.round() }) {
            DropdownMenu(menu, onDismissRequest = { menu = false }, modifier = Modifier.testTag("appointment-menu")) {
                DropdownMenuItem(
                    text = { Text("Open in Outlook") },
                    onClick = {
                        menu = false
                        actions.onOpen(appointment)
                    },
                    modifier = Modifier.testTag("appointment-open"),
                )
                if (appointment.sideline || !sidelined) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                (if (appointment.sideline) "Take off the sideline" else "Sideline: its time counts as free") +
                                    if (appointment.recurring) ", the whole series" else "",
                            )
                        },
                        onClick = {
                            menu = false
                            actions.onSideline(appointment, !appointment.sideline)
                        },
                        modifier = Modifier.testTag("appointment-sideline"),
                    )
                }
                // [impl->dsn~title-sideline~1]
                TitleSidelineItem(appointment.subject, actions) { menu = false }
            }
        }
    }
}

/**
 * Today on one screen: the tasks of the agenda of today on the left and the day as a calendar on the right,
 * with a line at the current time. A narrow screen shows one of the two, chosen by a switch.
 */
// [impl->dsn~today~1]
@Composable
fun Today(
    blocks: List<TextBlock>?,
    dueUnplanned: List<Entry>,
    entryOf: (TextBlock) -> Entry?,
    suffixOf: (Entry) -> String,
    today: LocalDate,
    nowMinute: Int,
    onToggle: (Entry) -> Unit,
    onOpen: (Entry) -> Unit,
    onWorked: (Entry, Int) -> Unit,
    running: Entry? = null,
    onClock: (Entry) -> Unit = {},
    onAway: (() -> Unit)? = null,
    calendarWidth: Int = 400,
    onCalendarWidth: (Int) -> Unit = {},
    appointments: CalendarAppointments? = null,
    groupsOf: (List<Entry>) -> List<Group>? = { null },
    matches: (TextBlock) -> Boolean = { true },
    onPlanAgain: (() -> Unit)? = null,
    planProblems: List<String> = emptyList(),
) {
    // [impl->dsn~outlook-appointments~1]
    LaunchedEffect(today, appointments != null) { appointments?.onShow(today, today.plus(DatePeriod(days = 1))) }
    val appointmentSpans = appointments?.spansOn(today).orEmpty()
    val density = LocalDensity.current
    var shownWidth by remember(calendarWidth) { mutableStateOf(calendarWidth.dp) }
    val ofDay = blocks.orEmpty().filter { it.date == today }
    val planned = ofDay.filter { entryOf(it) != null && matches(it) }.sumOf { it.span.length }
    // [impl->dsn~today-phone-day~1]
    // On a phone, the tasks and the calendar take turns; the tasks come first, as they are what is ticked off.
    var showsDay by rememberSaveable { mutableStateOf(false) }
    var zoom by rememberSaveable { mutableStateOf(1f) }
    val zoomButtons = @Composable { ZoomButtons(zoom, { zoom = it }, "today") }
    Column(Modifier.padding(8.dp).testTag("today")) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            // The cards of the agenda need about 500 dp to keep their labels on one line beside the text.
            val wide = maxWidth >= 760.dp
            // The agenda keeps 400 dp for its cards with times and buttons, also when the window has narrowed since the width was chosen;
            // with 600 dp, the calendar of a laptop window could not grow beyond its default.
            val maxCalendar = maxOf(MIN_CALENDAR_WIDTH, maxWidth - 400.dp)
            Column(Modifier.fillMaxSize()) {
                // The agenda below names the day; the sum of the planned time is what the day adds to it.
                Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    // [impl->dsn~time-log~1]
                    // While a clock runs, its bar has the button.
                    if (running == null) onAway?.let { TextButton(onClick = it, modifier = Modifier.testTag("go-away")) { Text("Away") } }
                    if (!wide) {
                        SingleChoiceSegmentedButtonRow(Modifier.testTag("today-mode")) {
                            SegmentedButton(!showsDay, onClick = { showsDay = false }, shape = SegmentedButtonDefaults.itemShape(0, 2), modifier = Modifier.testTag("today-tasks"), icon = {}) { Text("Tasks") }
                            SegmentedButton(showsDay, onClick = { showsDay = true }, shape = SegmentedButtonDefaults.itemShape(1, 2), modifier = Modifier.testTag("today-calendar"), icon = {}) { Text("Calendar") }
                        }
                    }
                    Box(Modifier.weight(1f))
                    if (wide) zoomButtons()
                    if ((wide || showsDay) && !appointments?.calendars.isNullOrEmpty()) CalendarsButton(appointments)
                    // On a phone, the sum belongs to the tasks; beside the day, *Calendars* takes its room.
                    if (wide || !showsDay) {
                        Text(
                            "${Task.durationText(planned.minutes).ifEmpty { "0m" }} planned",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            softWrap = false,
                            modifier = Modifier.testTag("today-planned"),
                        )
                    }
                }
                BoxWithConstraints(Modifier.fillMaxSize()) {
                    val day = @Composable { modifier: Modifier ->
                        // Its own height: on a phone, the name of the day above it takes a row of what the view has.
                        BoxWithConstraints(modifier) {
                            // The hours stay those of the blocks also while they are hidden, so that the switch does not change the scale.
                            val spans = ofDay.map { it.span } + appointmentSpans
                            val firstHour = minOf(8, spans.minOfOrNull { it.start / 60 } ?: 8, nowMinute / 60)
                            val lastHour = maxOf(18, spans.maxOfOrNull { (it.end + 59) / 60 } ?: 18, nowMinute / 60 + 1)
                            val hourHeight = maxOf(MIN_HOUR_HEIGHT, (maxHeight - 8.dp - LocalFloatingButtonsRoom.current) / (lastHour - firstHour)) * zoom
                            // After a zoom, the hour before now comes into view, as the top of the day would push it out.
                            val scroll = rememberScrollState()
                            LaunchedEffect(hourHeight) { scroll.scrollTo(with(density) { (hourHeight * (nowMinute / 60 - 1 - firstHour).coerceAtLeast(0)).roundToPx() }) }
                            Row(Modifier.padding(top = 8.dp).verticalScroll(scroll).padding(bottom = LocalFloatingButtonsRoom.current).testTag("today-day")) {
                                Column(Modifier.width(44.dp)) {
                                    for (hour in firstHour until lastHour) {
                                        Text("${hour.toString().padStart(2, '0')}:00", Modifier.height(hourHeight), style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                DayColumn(ofDay, firstHour, lastHour, hourHeight, entryOf, suffixOf, onOpen, highlight = true, nowMinute = nowMinute, appointments = appointments, day = today, scroll = scroll, matches = matches)
                            }
                        }
                    }
                    // [impl->dsn~today-without-times~1]
                    val agenda = @Composable { Agenda(blocks?.filter(matches), dueUnplanned, entryOf, today, onToggle, onOpen, onWorked, days = 1, running = running, onClock = onClock, groupsOf = groupsOf, times = false, onPlanAgain = onPlanAgain, planProblems = planProblems) }
                    if (!wide) {
                        if (showsDay) {
                            Column {
                                // The agenda names the day in its heading; the calendar alone would not.
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(listOf("Today", CalendarTxt.dayText(today)).joinToString(" · "), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f).padding(start = 4.dp))
                                    zoomButtons()
                                }
                                day(Modifier.fillMaxWidth())
                            }
                        } else {
                            agenda()
                        }
                    } else {
                        Row(Modifier.fillMaxSize()) {
                            Box(Modifier.weight(1f)) { agenda() }
                            val shown = shownWidth.coerceIn(MIN_CALENDAR_WIDTH, maxCalendar)
                            // [impl->dsn~today-resize~1]
                            Box(
                                Modifier.fillMaxHeight().padding(horizontal = 8.dp).width(24.dp).testTag("today-resize")
                                    .pointerHoverIcon(PointerIcon.Hand)
                                    .draggable(
                                        rememberDraggableState { delta -> shownWidth = (shownWidth.coerceIn(MIN_CALENDAR_WIDTH, maxCalendar) - with(density) { delta.toDp() }).coerceIn(MIN_CALENDAR_WIDTH, maxCalendar) },
                                        Orientation.Horizontal,
                                        onDragStopped = { onCalendarWidth(shownWidth.value.roundToInt()) },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                VerticalDivider()
                                Box(Modifier.size(4.dp, 48.dp).background(MaterialTheme.colorScheme.outlineVariant, CircleShape))
                            }
                            day(Modifier.width(shown))
                        }
                    }
                }
            }
        }
    }
}

/** The contexts that the typed text asks for: first those of which a level starts with it, then those that contain it. */
internal fun matchingContexts(contexts: List<String>, typed: String): List<String> {
    val wanted = typed.trimStart('@').lowercase()
    val (starting, containing) = contexts.filter { wanted in it.lowercase() }
        .partition { context -> context.lowercase().split(LEVEL_SEPARATOR).any { it.startsWith(wanted) } }
    return starting + containing
}

/**
 * The tasks without context, to be sorted. One task is marked; typing narrows the contexts, and Enter gives the first of them
 * to the marked task, or the typed text as a new context if none is left. With the pointer, a click on a context gives it to its task.
 */
// [impl->dsn~inbox~1]
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Inbox(entries: List<Entry>, contexts: List<String>, onAssign: (Entry, String) -> Unit, onToggle: (Entry) -> Unit, onOpen: (Entry) -> Unit) {
    var typed by remember { mutableStateOf("") }
    var mark by remember { mutableStateOf(0) }
    // A task that got its context leaves the list, so the mark is then on the next one.
    val marked = mark.coerceIn(0, maxOf(0, entries.lastIndex))
    val matching = matchingContexts(contexts, typed)
    val focus = remember { FocusRequester() }
    val keyboard = LocalKeyboard.current
    LaunchedEffect(Unit) { if (keyboard) focus.requestFocus() }

    Column(Modifier.verticalScroll(rememberScrollState()).padding(start = 8.dp, top = 8.dp, end = 8.dp, bottom = LocalFloatingButtonsRoom.current + LocalMessageRoom.current).testTag("inbox"), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (entries.isEmpty()) {
            Text("Every task has a context.", Modifier.padding(4.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            OutlinedTextField(
                value = typed,
                onValueChange = { typed = it.filterNot(Char::isWhitespace) },
                label = { Text("Context for the marked task") },
                supportingText = { Text("Enter gives the first context shown, or the typed one if none is left. The arrow keys mark another task.") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().focusRequester(focus).testTag("inbox-typed").onPreviewKeyEvent {
                    if (it.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (it.key) {
                        Key.Enter -> (matching.firstOrNull() ?: typed.trimStart('@')).takeIf { typed.isNotEmpty() && it.isNotEmpty() }?.let { context ->
                            onAssign(entries[marked], context)
                            typed = ""
                        }
                        Key.DirectionDown -> mark = marked + 1
                        Key.DirectionUp -> mark = marked - 1
                        else -> return@onPreviewKeyEvent false
                    }
                    true
                },
            )
        }
        for ((index, entry) in entries.withIndex()) {
            Card(
                onClick = { onOpen(entry) },
                border = if (index == marked) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                modifier = Modifier.fillMaxWidth().testTag(if (index == marked) "inbox-marked" else "inbox-task"),
            ) {
                Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    // The hashtags tell where a task comes from, such as #outlook; the task has no context and no project to show here.
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.Center, itemVerticalAlignment = Alignment.CenterVertically) {
                        // A task that is done needs no context.
                        DoneBox(entry.task, { onToggle(entry) })
                        Text(entry.task.description, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(end = 4.dp))
                        entry.task.hashtags.forEach { HashtagLabel(it, Modifier.testTag("inbox-hashtag-$it")) }
                        // [impl->dsn~outlook-tag~1]
                        entry.task.tag(Task.OUTLOOK)?.let { OutlookLabel(it) }
                    }
                    // The contexts below are choices, not contexts of the task: a click gives the task that context.
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.Center) {
                        Text("Give it:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 5.dp))
                        for (context in if (index == marked) matching else contexts) {
                            // The area that reacts to a click is larger than the label, which is too small for a finger.
                            ContextLabel(
                                context,
                                Modifier.clip(CircleShape).clickable {
                                    onAssign(entry, context)
                                    // Back to the field, so that typing goes on after a click; the field is gone with the last task.
                                    if (keyboard && entries.size > 1) focus.requestFocus()
                                }.testTag("inbox-context-$context").padding(vertical = 5.dp),
                                path = true,
                            )
                        }
                    }
                }
            }
        }
    }
}
