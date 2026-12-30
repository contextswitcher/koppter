package io.github.koppor.koppter.ui

import io.github.koppor.koppter.outlook.OutlookCalendar
import io.github.koppor.koppter.plan.Family
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.foundation.focusable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.LinearEasing
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.VerticalDivider
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import kotlin.math.roundToInt
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.gestures.draggable
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.koppor.koppter.storage.ConfigFile
import io.github.koppor.koppter.storage.Appearance
import io.github.koppor.koppter.storage.SyncState
import io.github.koppor.koppter.storage.SyncStatus
import io.github.koppor.koppter.todotxt.Entry
import io.github.koppor.koppter.todotxt.GroupKey
import io.github.koppor.koppter.todotxt.LOWEST_IMPORTANT
import io.github.koppor.koppter.todotxt.NEAR_DUE_DAYS
import io.github.koppor.koppter.todotxt.Task
import io.github.koppor.koppter.todotxt.OVERVIEW_KEYS
import io.github.koppor.koppter.todotxt.overviewStates
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.minutes
import io.github.koppor.koppter.storage.Settings
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime

/** Width from which the filter panel stands beside the list instead of sliding over it. */
private val WIDE = 840.dp

/** The width from which the switches of the views share their line with the buttons of the top bar. */
private val ONE_LINE = 940.dp

/** The filter panel keeps the width of its search fields beside the titles of the criteria. */
private val MIN_FILTER_WIDTH = 260.dp

/** The room below the end of a view, so that the buttons that float at the bottom cover nothing that is scrolled to its end; none where nothing floats. */
internal val FLOATING_BUTTONS_ROOM = 88.dp
internal val LocalFloatingButtonsRoom = compositionLocalOf { FLOATING_BUTTONS_ROOM }

/** The room below a list of tasks while a message stays above its end; apart from the other one, from which the grids of hours take their height. */
internal val LocalMessageRoom = compositionLocalOf { 0.dp }

private const val RELOAD_INTERVAL_MILLIS = 2_000L

/** Short enough that a device left open sees the changes of others before the user edits the same task. */
private val SYNC_INTERVAL = 5.minutes

/** What the settings say about a chosen file where the application runs in a browser. */
// [impl->dsn~web-files~1]
const val BROWSER_FILE_NOTE = "A todo.txt file, a ZIP archive or an export of TaskFlow. A copy is added as a list of its own and shown; the tasks that are here stay."

/**
 * @param chooseFile lets the user pick the todo.txt file with the file dialog of the platform and returns its location,
 *   or `null` if the user canceled.
 * @param git offered in the settings on platforms where the application has to bring its own git access
 * @param keyboard whether the device has a keyboard, see [LocalKeyboard]
 * @param backHandler takes what the back gesture of the platform does; a platform without such a gesture takes nothing
 * @param leave leaves the application, after a second back gesture that has nothing left to close
 * @param chooseFolder lets the user pick a folder and returns the location that stands for its todo.txt file, which need not exist yet
 * @param chooseFileNote what the user has to know about a file chosen with [chooseFile], shown below its button
 * @param shareLog passes the log to another application, offered in the settings on platforms where the user does not reach the log file
 */
@Composable
fun App(
    controller: TodoController,
    defaultTodoFile: String,
    chooseFile: (suspend () -> String?)? = null,
    chooseFolder: (suspend () -> String?)? = null,
    git: GitSetupActions? = null,
    keyboard: Boolean = true,
    shareLog: (() -> Unit)? = null,
    /** The version and commit of the build, shown at the bottom of the settings; `null` where the platform does not tell it. */
    version: String? = null,
    chooseFileNote: String? = null,
    /** Save copies of the files outside the application, by the words of their buttons; none on a platform where the user reaches the files themselves. */
    downloads: List<Pair<String, () -> Unit>> = emptyList(),
    /** Lets the user choose images for a note and gives their bytes, scaled down, none if none was chosen; `null` on a platform without that. */
    pickImage: (suspend () -> List<ByteArray>)? = null,
    /** As [pickImage], with the camera of the device. */
    takePhoto: (suspend () -> List<ByteArray>)? = null,
    /** Ends the application so that a newer version of it starts; `null` unless there is one and something starts it. */
    update: (() -> Unit)? = null,
    /** The words of the button of [update]. */
    updateLabel: String = "Restart to update",
    /** The `(heading, bullet)` pairs of the changelog that [update] brings; the button shows them before it restarts. */
    updateNews: List<Pair<String, String>> = emptyList(),
    /** Gives the parts of the window that the platform draws, such as the title bar on Windows, the dark or the light variant. */
    windowVariant: (dark: Boolean) -> Unit = {},
    backHandler: @Composable (onBack: () -> Unit) -> Unit = {},
    leave: () -> Unit = {},
    /** Whether the system offers the application as its home screen; `null` on a platform without a home screen to replace. */
    homeScreen: Boolean? = null,
    /** Offers the application as the home screen of the device or stops offering it. */
    onHomeScreen: (Boolean) -> Unit = {},
    /** Reads the other applications of the device, which the user starts from here while this one is the home screen; `null` on a platform without [homeScreen]. */
    apps: (suspend () -> List<DeviceApp>)? = null,
) {
    val dark = controller.settings.theme.dark ?: when (controller.settings.appearance) {
        Appearance.SYSTEM -> isSystemInDarkTheme()
        Appearance.LIGHT -> false
        Appearance.DARK -> true
    }
    // [impl->dsn~title-bar-theme~1]
    LaunchedEffect(dark) { windowVariant(dark) }
    // A link without a program that handles it, such as one of ContextSwitcher on a device without it, is reported.
    val platform = LocalUriHandler.current
    val uriHandler = remember(platform) {
        object : UriHandler {
            override fun openUri(uri: String) = try {
                // [impl->dsn~outlook-tag~1]
                if (controller.openOutlook(uri)) Unit
                // [impl->dsn~latex-open~1]
                else if (uri.startsWith(LATEX_LINK)) controller.openLatex(uri.removePrefix(LATEX_LINK))
                // [impl->dsn~folder-links~1]
                else if (uri.startsWith(FOLDER_LINK)) controller.openFolder(uri.removePrefix(FOLDER_LINK))
                else platform.openUri(uri)
            } catch (e: Exception) {
                controller.error = "Not opened: $uri"
            }
        }
    }
    // [impl->dsn~outlook-items~1]
    if (controller.readsOutlook) {
        LaunchedEffect(controller) {
            while (true) {
                controller.refreshOutlook()
                // [impl->dsn~outlook-appointments~1]
                controller.refreshAppointments()
                delay(OUTLOOK_REFRESH)
            }
        }
    }
    // [impl->dsn~calendar-events~1]
    LaunchedEffect(controller, controller.calendars) {
        while (!controller.calendars.isNullOrBlank()) {
            delay(CALENDAR_REFRESH)
            controller.refreshCalendarEvents(reload = true)
        }
    }
    // [impl->dsn~absences~1]
    // Whatever view is shown: the device of a member that knows the calendars keeps the absences current for the others.
    // [impl->dsn~member-plan~1]
    val memberPlanKey = controller.memberPlanKey
    LaunchedEffect(controller, memberPlanKey) { controller.updateMemberPlans() }
    LaunchedEffect(controller, controller.memberCalendars, controller.planMember) {
        while (controller.writesAbsences) {
            controller.updateAbsences()
            delay(ABSENCE_REFRESH)
        }
    }
    val projectEditor = remember(controller) {
        object : ProjectEditor {
            override fun properties(project: String) = controller.projectProperties(project)
            override fun save(project: String, properties: ConfigFile.ProjectProperties) = controller.updateProjectProperties(project, properties)
        }
    }
    // [impl->dsn~latex-todos~1]
    // Again at once when a project gets another document.
    if (controller.readsLatex) {
        LaunchedEffect(controller, controller.latexDocuments) {
            while (true) {
                controller.refreshLatex()
                delay(LATEX_REFRESH)
            }
        }
    }
    MaterialTheme(colorScheme = colorScheme(controller.settings.theme, dark), typography = compactTypography) {
        CompositionLocalProvider(
            LocalUriHandler provides uriHandler,
            LocalShowContext provides { controller.filter = controller.filter.copy(contexts = setOf(it)) },
            LocalShowProject provides { controller.filter = controller.filter.copy(projects = setOf(it)) },
            LocalFineColor provides fineColor(controller.settings.theme, dark),
            LocalPlanOf provides controller::planOf,
            LocalChecklistOf provides controller::checklistOf,
            LocalNoteAccess provides remember(controller) { NoteAccess(controller::noteOf) { entry, note -> controller.replace(entry, entry.task, note) } },
            LocalKeyboard provides keyboard,
            LocalPriorityNames provides controller.priorityNames,
            LocalLabelLinks provides controller.labelLinks,
            LocalProjectEditor provides projectEditor,
            LocalSetDue provides controller::setDue,
            LocalSkip provides { entry -> if (controller.skippable(entry)) ({ controller.skip(entry) }) else null },
            LocalPeriods provides controller.periods,
            LocalOpensOutlook provides controller.readsOutlook,
            LocalArchive provides (controller::archiveTasks).takeIf { controller.archives },
        ) {
            MainScreen(controller, defaultTodoFile, chooseFile, chooseFolder, chooseFileNote, downloads, git, shareLog, version, pickImage, takePhoto, update, updateLabel, updateNews, backHandler, leave, homeScreen, onHomeScreen, apps)
        }
    }
}

/** The link of the label *LaTeX*, which the application handles itself, as it handles the links of Outlook. */
internal const val LATEX_LINK = "koppter-latex:"

/** The link of a path in a text, which opens the folder or file in the program of the system. */
internal const val FOLDER_LINK = "koppter-folder:"

/** The height of the message with *Undo* with a text of two lines: the last tasks scroll clear of it, so that the next one can be ticked off. */
private val UNDO_ROOM = 76.dp

/** The characters of a task that the message with *Undo* shows: two lines on a phone. */
private const val UNDO_TITLE = 60

internal const val LEAVE_WARNING = "Back again leaves koppter."

/** How often the To-Do list of Outlook is read again: each reading starts a process that asks Outlook. */
private val OUTLOOK_REFRESH = 2.minutes

/** How often the calendars with busy times are read again while a calendar view shows them; a published calendar is updated by its service only every few hours. */
private val CALENDAR_REFRESH = 30.minutes

/** How often the LaTeX documents are read again, so that a TODO written in the editor shows up while koppter is open. */
private val LATEX_REFRESH = 1.minutes

/** What the list is without groups. */
internal const val NO_GROUPS = "no groups: overdue and next 3 days first"
internal const val NO_GROUPS_TODAY = "no groups: by time"

/** The task whose edit dialog is open; `entry` is null for a task that is not in the file yet. */
/**
 * Whether the device has a keyboard. With one, the field that is typed into next gets the focus when it appears;
 * without one, that would only cover the screen with the keyboard of the touch screen.
 */
val LocalKeyboard = staticCompositionLocalOf { true }

/** The task whose dialog is open; without one, a new task, which starts with the [context] if there is one. */
private data class Editing(val entry: Entry?, val context: String? = null)

/** The longer side of an image of a note in pixels: enough to read a photographed page, and a file of some hundred kilobytes for the repository. */
const val NOTE_IMAGE_SIZE = 1600

/** Ctrl with the n-th of these keys shows the n-th view. */
/** How often the calendars of the members are read: a calendar changes a few times a day, and each change is a commit. */
private const val ABSENCE_REFRESH = 30 * 60_000L

private val VIEW_KEYS = listOf(Key.One, Key.Two, Key.Three, Key.Four, Key.Five, Key.Six, Key.Seven, Key.Eight)

// [impl->dsn~main-screen~1]
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScreen(
    controller: TodoController,
    defaultTodoFile: String,
    chooseFile: (suspend () -> String?)?,
    chooseFolder: (suspend () -> String?)?,
    chooseFileNote: String?,
    downloads: List<Pair<String, () -> Unit>>,
    git: GitSetupActions?,
    shareLog: (() -> Unit)?,
    version: String?,
    pickImage: (suspend () -> List<ByteArray>)?,
    takePhoto: (suspend () -> List<ByteArray>)?,
    update: (() -> Unit)?,
    updateLabel: String,
    updateNews: List<Pair<String, String>>,
    backHandler: @Composable (onBack: () -> Unit) -> Unit,
    leave: () -> Unit,
    homeScreen: Boolean?,
    onHomeScreen: (Boolean) -> Unit,
    apps: (suspend () -> List<DeviceApp>)?,
) {
    var showApps by remember { mutableStateOf(false) }
    var showNews by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Editing?>(null) }
    // Kept while another view is shown, so that the week comes back as it was left.
    val weekState = remember { WeekState() }
    // [impl->dsn~main-screen~1]
    // The floating buttons would cover the row at the bottom edge; they give way while the user scrolls down.
    // A scroll that moves nothing is at the end or the start of a list, or in one too short to scroll: it brings them back.
    var floatingShown by remember { mutableStateOf(true) }
    val floatingScroll = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (consumed.y != 0f || available.y != 0f) floatingShown = consumed.y >= 0f
                return Offset.Zero
            }
        }
    }
    LaunchedEffect(controller.view) { floatingShown = true }
    var draft by remember { mutableStateOf<Draft?>(null) }
    var showSettings by remember { mutableStateOf(false) }
    var schedule by remember { mutableStateOf<String?>(null) }
    var templates by remember { mutableStateOf<List<io.github.koppor.koppter.todotxt.Template>?>(null) }
    var planning by remember { mutableStateOf<PlanSettings?>(null) }
    /** The member whose time map is edited. */
    var timesOf by remember { mutableStateOf<String?>(null) }
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val rootFocus = remember { FocusRequester() }
    val filterFocus = remember { FocusRequester() }
    // Keys reach the shortcuts only through a focused element, so the screen takes the focus whenever none of its elements has it:
    // at the start, after the element with the focus went away with its view, after a dialog closed, and after a touch took the focus away.
    var focused by remember { mutableStateOf(false) }
    // Set by the layout: below its width, the field for the text of the filter lies in the drawer, which has to open first.
    var wide by remember { mutableStateOf(true) }
    fun focusSearch() {
        if (wide) filterFocus.requestFocus() else scope.launch {
            drawer.open()
            filterFocus.requestFocus()
        }
    }
    // [impl->dsn~app-links~1]
    LaunchedEffect(controller.newTaskRequested) {
        if (controller.newTaskRequested) {
            editing = Editing(null)
            controller.newTaskRequested = false
        }
    }
    // [impl->dsn~task-link~1]
    LaunchedEffect(controller.taskRequested) {
        controller.taskRequested?.let {
            editing = Editing(it)
            controller.taskRequested = null
        }
    }
    val dialog = editing != null || showSettings || schedule != null || planning != null || templates != null
    LaunchedEffect(focused, dialog) { if (!focused && !dialog) rootFocus.requestFocus() }

    // [impl->dsn~keyboard-shortcuts~1]
    fun shortcut(event: KeyEvent): Boolean {
        if (event.type != KeyEventType.KeyDown || !(event.isCtrlPressed || event.isMetaPressed) || event.isAltPressed) return false
        val view = VIEW_KEYS.indexOf(event.key)
        fun search(all: Boolean) {
            if (all) controller.showAll()
            focusSearch()
        }
        when {
            !event.isShiftPressed && event.key == Key.N -> editing = Editing(null)
            // The key of OneNote for its search.
            !event.isShiftPressed && event.key == Key.E -> search(all = true)
            // The key of browsers and editors for their search; with Shift, it is the key of SkedPal.
            event.key == Key.F -> search(all = false)
            !event.isShiftPressed && view >= 0 -> View.entries[view].takeIf { it in controller.views }?.let { controller.view = it }
            !event.isShiftPressed -> return false
            // The keys of SkedPal for a new task and for its outline, today list, calendar and plan.
            event.key == Key.A -> editing = Editing(null)
            event.key == Key.O -> controller.view = View.LIST
            event.key == Key.Y -> controller.view = View.AGENDA
            event.key == Key.C -> controller.view = View.WEEK
            event.key == Key.L && controller.canSchedule -> planning = controller.planSettings
            else -> return false
        }
        return true
    }

    LaunchedEffect(controller) {
        while (true) {
            delay(RELOAD_INTERVAL_MILLIS)
            controller.reloadIfChanged()
        }
    }
    // [impl->dsn~periodic-sync~1]
    LaunchedEffect(controller) {
        while (true) {
            delay(SYNC_INTERVAL)
            controller.sync()
            // A storage that synchronizes sends the links when its synchronization has ended, below.
            if (controller.syncStatus == null) controller.syncBacklinks()
        }
    }
    // [impl->dsn~onenote-backlinks~1]
    // At the start and after each synchronization that succeeded, which follows every change of the file as well.
    LaunchedEffect(controller, controller.lastSynchronized) { controller.syncBacklinks() }
    LaunchedEffect(controller.error) {
        controller.error?.let {
            snackbar.showSnackbar(it)
            controller.error = null
        }
    }

    // [impl->dsn~filter-panel~2]
    val searchField: @Composable (Modifier) -> Unit = { modifier ->
        SearchField(
            controller.filter.text,
controller::search,
            "Search text", "filter-text", modifier.focusRequester(filterFocus),
        )
    }
    // [impl->dsn~filter-hidden-matches~3]
    // Only while the view hides some of the matches: a count that the list already shows explains nothing.
    val hiddenMatches = controller.textMatches?.takeIf { it.shown < it.all }
    val hiddenLine: @Composable (Modifier, () -> Unit) -> Unit = { modifier, afterShow ->
        hiddenMatches?.let { (all, shown, future) ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
                Text(
                    listOfNotNull(
                        "$shown shown here",
                        // Separately, as the option of the filter panel shows them without the completed ones that Show all adds.
                        (if (future == 1) "1 before its start date" else "$future before their start date").takeIf { future > 0 },
                        "${if (all == 1) "1 match" else "$all matches"} in the file",
                    ).joinToString(", "),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f, fill = false).testTag("filter-hidden"),
                )
                TextButton(onClick = { controller.showAll(controller.filter.text); afterShow() }, modifier = Modifier.testTag("filter-show-all")) {
                    Text(if (controller.view == View.LIST) "Show all" else "Show in List")
                }
            }
        }
    }
    val filterPanel: @Composable (Modifier, (() -> Unit)?) -> Unit = { modifier, onClose ->
        FilterPanel(
            filter = controller.filter,
            onChange = { controller.filter = it },
            onClear = controller::clearFilter,
            clearable = controller.filterActive,
            onRename = controller::rename,
            priorities = controller.priorities,
            projects = controller.projects,
            contexts = controller.contexts,
            hashtags = controller.hashtags,
            futureCount = controller.futureCount,
            topCount = controller.settings.topCount,
            topOnly = controller.topOnly,
            onTopOnly = { controller.topOnly = it },
            nextOnly = controller.nextOnly,
            onNextOnly = { controller.nextOnly = it },
            modifier = modifier,
            onClose = onClose,
            search = if (onClose != null) ({
                searchField(Modifier.padding(bottom = 8.dp))
                // [impl->dsn~filter-matches~1]
                // The drawer covers the list, and the strip beside it that closes the drawer is narrow.
                if (hiddenMatches != null) hiddenLine(Modifier.padding(bottom = 8.dp), onClose)
                else if (controller.filter.text.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
                        val count = controller.visible.size
                        Text(
                            if (count == 1) "1 match" else "$count matches",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f).testTag("filter-matches"),
                        )
                        TextButton(onClick = onClose, modifier = Modifier.testTag("filter-show-results")) { Text("Go to results") }
                    }
                }
            }) else null,
        )
    }

    // [impl->dsn~back~1]
    // Back first closes the filter panel and then returns to the list; from the list, it warns, and leaves the application while the warning is shown.
    var leaving by remember { mutableStateOf(false) }
    backHandler {
        when {
            drawer.isOpen -> scope.launch { drawer.close() }
            controller.view != View.LIST -> controller.view = View.LIST
            leaving -> {
                leaving = false
                leave()
            }
            else -> leaving = true
        }
    }
    LaunchedEffect(leaving) {
        if (leaving) {
            snackbar.showSnackbar(LEAVE_WARNING)
            leaving = false
        }
    }
    // [impl->dsn~undo-completion~1]
    // Snackbars queue: a failure and the warning before leaving do not wait for this one, which comes back after them.
    val completion = controller.completion.takeIf { controller.error == null && !leaving }
    LaunchedEffect(completion) {
        if (completion == null) return@LaunchedEffect
        val title = completion.description.let { if (it.length > UNDO_TITLE) it.take(UNDO_TITLE).trimEnd() + "…" else it }
        val result = snackbar.showSnackbar("Done: $title", actionLabel = "Undo", duration = SnackbarDuration.Long)
        if (result == SnackbarResult.ActionPerformed) {
            controller.undo(completion)
            val settings = controller.planSettings
            // In the scope of the screen: this effect ends with the completion.
            if (completion.planned && settings != null) scope.launch { controller.planWithCalendars(settings, controller.calendars) }
        } else {
            controller.completion = null
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize().focusRequester(rootFocus).onFocusChanged { focused = it.hasFocus }.focusable().onPreviewKeyEvent(::shortcut).testTag("main-screen")) {
        val wideNow = maxWidth >= WIDE
        val windowWidth = maxWidth
        SideEffect { wide = wideNow }
        // [impl->dsn~filter-panel~2]
        // An open drawer keeps the mouse from the screen, and in a wide window it shows nothing and no click closes it.
        // In a window that narrows, the drawer gets its content back and would open by itself.
        LaunchedEffect(wideNow) { drawer.snapTo(DrawerValue.Closed) }
        ModalNavigationDrawer(
            drawerState = drawer,
            gesturesEnabled = !wideNow,
            drawerContent = { if (!wideNow) ModalDrawerSheet { filterPanel(Modifier) { scope.launch { drawer.close() } } } },
        ) {
            // [impl->dsn~android-apps~1]
            // Only as the home screen: elsewhere, the home screen of the system lists the applications.
            val startsApps = homeScreen == true && apps != null
            // A wide window has no top bar: the title of the window names the application, and its buttons end the row of the views.
            val barActions: @Composable RowScope.() -> Unit = {
                // [impl->dsn~main-screen~1]
                // A wide window has room in the row, and a button there covers no task.
                if (wideNow && controller.view != View.FAMILY) {
                    BarButton(Icons.Default.Add, "New task", "new-task") { editing = Editing(null) }
                    // [impl->dsn~templates~1]
                    if (controller.canSchedule) BarButton(TemplateIcon, TEMPLATE_BUTTON, "new-from-template") { templates = controller.templates() }
                }
                // [impl->dsn~restart-to-update~1]
                // Words, as no icon tells that the application ends and comes back.
                // [impl->dsn~android-update~1]
                // [impl->dsn~whats-new~1]
                update?.let { TextButton(onClick = { if (updateNews.isEmpty()) it() else showNews = true }, modifier = Modifier.testTag("restart-to-update")) {
                    // The count says before the click whether the update brings anything to read.
                    Text(if (updateNews.isEmpty()) updateLabel else "$updateLabel (${updateNews.size})")
                } }
                controller.syncStatus?.let { SyncIndicator(it, controller.lastSynchronized, onSync = controller::sync) }
                if (controller.canSchedule) {
                    // [impl->dsn~plan-dialog~1]
                    // A word: the play icon starts the clock of a task.
                    TextButton(onClick = { planning = controller.planSettings }, modifier = Modifier.testTag("open-plan")) { Text("Plan") }
                    BarButton(Icons.Default.DateRange, "Scheduled tasks", "open-schedule") { schedule = controller.schedule() }
                }
                if (startsApps) TextButton(onClick = { showApps = true }, modifier = Modifier.testTag("open-apps")) { Text("Apps") }
                BarButton(Icons.Default.Settings, "Settings", "open-settings") { showSettings = true }
            }
            Scaffold(
                topBar = {
                    if (!wideNow) TopAppBar(
                        // A phone has no room for the name beside the button Apps or the one of an update; as the home screen, the application needs no name.
                        title = { if (!startsApps && update == null) Text("koppter") },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawer.open() } }, modifier = Modifier.testTag("open-filter")) {
                                Icon(Icons.Default.Menu, contentDescription = "Filter")
                            }
                        },
                        actions = barActions,
                    )
                },
                floatingActionButton = {
                    // [impl->dsn~family-view~1]
                    // The family view has a button for a new task per member and nothing to search; buttons that float would cover its calendar.
                    if (controller.view != View.FAMILY && !wideNow) AnimatedVisibility(floatingShown, enter = slideInVertically { it } + fadeIn(), exit = slideOutVertically { it } + fadeOut()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            // [impl->dsn~filter-active~1]
                            // The drawer hides the criteria, so the button that opens it tells that they narrow the list.
                            val filterActive = controller.filterActive
                            SmallFloatingActionButton(
                                onClick = { focusSearch() },
                                containerColor = if (filterActive) MaterialTheme.colorScheme.primary else FloatingActionButtonDefaults.containerColor,
                                modifier = Modifier.testTag("open-search"),
                            ) {
                                Icon(Icons.Default.Search, contentDescription = if (filterActive) "Search, a filter is active" else "Search")
                            }
                            SmallFloatingActionButton(onClick = { editing = Editing(null) }, modifier = Modifier.testTag("new-task")) {
                                Icon(Icons.Default.Add, contentDescription = "New task")
                            }
                            // [impl->dsn~templates~1]
                            if (controller.canSchedule) SmallFloatingActionButton(onClick = { templates = controller.templates() }, modifier = Modifier.testTag("new-from-template")) {
                                Icon(TemplateIcon, contentDescription = TEMPLATE_BUTTON)
                            }
                        }
                    }
                },
                snackbarHost = { SnackbarHost(snackbar) },
            ) { padding ->
                CompositionLocalProvider(
                    LocalFloatingButtonsRoom provides if (wideNow) 0.dp else FLOATING_BUTTONS_ROOM,
                    LocalMessageRoom provides if (completion != null) UNDO_ROOM else 0.dp,
                ) {
                    Row(Modifier.padding(padding).fillMaxSize().nestedScroll(floatingScroll)) {
                        // [impl->dsn~family-view~1]
                        // The family view shows the day of everybody, which no filter narrows, and its columns take the width.
                        val filtered = controller.view != View.FAMILY
                        if (wideNow && filtered) {
                            // [impl->dsn~filter-resize~1]
                            // The list keeps at least half of the window, also when the window has narrowed since the width was chosen.
                            val maxPanel = maxOf(MIN_FILTER_WIDTH, windowWidth / 2)
                            val density = androidx.compose.ui.platform.LocalDensity.current
                            var panelWidth by remember(controller.settings.filterWidth) { mutableStateOf(controller.settings.filterWidth.dp) }
                            filterPanel(Modifier.width(panelWidth.coerceIn(MIN_FILTER_WIDTH, maxPanel)).fillMaxHeight(), null)
                            Box(
                                Modifier.fillMaxHeight().width(14.dp).testTag("filter-resize")
                                    .pointerHoverIcon(androidx.compose.ui.input.pointer.PointerIcon.Hand)
                                    .draggable(
                                        rememberDraggableState { delta -> panelWidth = (panelWidth.coerceIn(MIN_FILTER_WIDTH, maxPanel) + with(density) { delta.toDp() }).coerceIn(MIN_FILTER_WIDTH, maxPanel) },
                                        Orientation.Horizontal,
                                        onDragStopped = { controller.updateSettings(controller.settings.copy(filterWidth = panelWidth.value.roundToInt())) },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                VerticalDivider()
                                Box(Modifier.size(4.dp, 48.dp).background(MaterialTheme.colorScheme.outlineVariant, CircleShape))
                            }
                        }
                        Column(Modifier.weight(1f)) {
                            // The line of the current time and the clock of the running task move on once a minute.
                            val minute by androidx.compose.runtime.produceState(controller.minuteOfDay()) {
                                while (true) {
                                    delay(60_000)
                                    value = controller.minuteOfDay()
                                }
                            }
                            val running = controller.running
                            val clock: (Entry) -> Unit = { if (it == running) controller.stop(it) else controller.start(it) }
                            // [impl->dsn~replan-on-completion~1]
                            val toggleBy: (Entry, String?) -> Unit = { entry, by ->
                                val replan = controller.plannedToday(entry)
                                controller.toggle(entry, by)
                                val settings = controller.planSettings
                                if (replan && settings != null) scope.launch { controller.planWithCalendars(settings, controller.calendars) }
                            }
                            val toggle: (Entry) -> Unit = { toggleBy(it, null) }
                            // [impl->dsn~stale-blocks~1]
                            var planProblems by remember(controller.view) { mutableStateOf(emptyList<String>()) }
                            val planAgain = controller.planSettings?.let { settings ->
                                { scope.launch { planProblems = controller.planWithCalendars(settings, controller.calendars)?.problems.orEmpty() }; Unit }
                            }
                            // [impl->dsn~outlook-appointments~1]
                            val appointmentScope = rememberCoroutineScope()
                            val sidelineWords = controller.sidelineWords
                            // [impl->dsn~calendar-events~1]
                            // [impl->dsn~outlook-mirror~1]
                            val viewCalendars = controller.viewCalendars
                            val appointments = if (viewCalendars.isEmpty()) null else CalendarAppointments(
                                controller.appointments.takeIf { controller.showsCalendar(Settings.OUTLOOK_SOURCE) }.orEmpty(),
                                onShow = controller::showAppointments,
                                sidelined = { OutlookCalendar.isSidelined(it, sidelineWords) },
                                onOpen = controller::openAppointment,
                                onSideline = { appointment, on -> appointmentScope.launch { controller.setSideline(appointment, on) } },
                                events = controller.calendarEvents,
                                calendars = viewCalendars,
                                onShowCalendar = { key, shown -> appointmentScope.launch { controller.setCalendarShown(key, shown) } },
                                sidelineWords = sidelineWords,
                                sidelinedEvents = controller.sidelinedEvents,
                                onEventSideline = controller::setEventSideline,
                                onTitleSideline = controller::setTitleSideline,
                                showsPlan = controller.showsCalendar(Settings.PLAN_SOURCE),
                            )
                            val now = kotlinx.datetime.LocalDateTime(controller.today(), kotlinx.datetime.LocalTime(minute / 60, minute % 60))
                            // [impl->dsn~time-log~1]
                            val away = controller::goAway.takeIf { controller.canSchedule && controller.awaySince == null }
                            running?.let { RunningClock(it, now, onOpen = { editing = Editing(it) }, onStop = { controller.stop(it) }, onAway = away) }
                            controller.awaySince?.let { AwayBar(it, now, onBack = controller::back) }
                            ViewOptions(controller, if (wideNow) barActions else null)
                            // A narrow screen gives the field no room above the list: there, it lies in the drawer, opened by the search button.
                            if (wideNow && filtered) {
                                searchField(Modifier.padding(8.dp))
                                hiddenLine(Modifier.padding(start = 8.dp, end = 8.dp)) {}
                            }
                            // [impl->dsn~filter-empty~1]
                            val filterButtons: @Composable () -> Unit = {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    // [impl->dsn~filter-future-count~1]
                                    // First: it keeps the criteria that the user chose, which Clear filter would throw away.
                                    val future = controller.futureCount
                                    if (future > 0) {
                                        TextButton(onClick = { controller.filter = controller.filter.copy(hideFuture = false) }, modifier = Modifier.testTag("list-show-future")) {
                                            Text(if (future == 1) "Show 1 task before its start date" else "Show $future tasks before their start date")
                                        }
                                    }
                                    if (controller.filterActive) {
                                        TextButton(onClick = controller::clearFilter, modifier = Modifier.testTag("list-clear-filter")) { Text("Clear filter") }
                                    }
                                    // A wide window shows the criteria beside the list.
                                    if (!wideNow) {
                                        TextButton(onClick = { scope.launch { drawer.open() } }, modifier = Modifier.testTag("list-edit-filter")) { Text("Edit filter") }
                                    }
                                }
                            }
                            val empty: @Composable () -> Unit = {
                                if (controller.file.entries.isEmpty()) {
                                    Text("No tasks", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                } else {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            if (controller.futureCount > 0) "Only tasks before their start date match the filter" else "No task matches the filter",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        filterButtons()
                                    }
                                }
                            }
                            val open: (Entry) -> Unit = { editing = Editing(it) }
                            if (controller.view == View.OVERVIEW) {
                                // An opened tile belongs to the attribute that was chosen: another one starts with the tiles.
                                androidx.compose.runtime.key(controller.overviewKey) {
                                    Overview(overviewStates(controller.visible, controller.today(), controller.overviewKey, controller.file.entries), controller.today(), toggle, open, empty)
                                }
                            } else if (controller.view == View.AGENDA) {
                                Agenda(controller.shownBlocks, controller.dueUnplanned, controller::entryOf, controller.today(), toggle, open, controller::worked, running = running, onClock = clock, onPlanAgain = planAgain, planProblems = planProblems)
                            } else if (controller.view == View.TODAY) {
                                Today(controller.planBlocks, controller.dueUnplanned, controller::entryOf, controller::planSuffix, controller.today(), minute, toggle, open, controller::worked, running, clock,
                                    onAway = away,
                                    calendarWidth = controller.settings.todayCalendarWidth,
                                    onCalendarWidth = { controller.updateSettings(controller.settings.copy(todayCalendarWidth = it)) },
                                    appointments = appointments,
                                    groupsOf = controller::listGroupsOf,
                                    matches = controller::blockMatches,
                                    onPlanAgain = planAgain,
                                    planProblems = planProblems,
                                )
                            } else if (controller.view == View.WEEK) {
                                Week(controller.planBlocks, controller::entryOf, controller::planSuffix, controller.today(), open, appointments, controller::blockMatches, weekState)
                            } else if (controller.view == View.FAMILY) {
                                FamilyCalendar(
                                    controller.file.entries, controller.members, controller::blocksOf, controller.today(), minute,
                                    controller.rankingPeriod, { controller.rankingPeriod = it }, toggleBy, open,
                                    onAdd = { editing = Editing(null, context = it) },
                                    onTimes = { timesOf = it },
                                    problems = controller.absenceProblems,
                                )
                            } else if (controller.view == View.INBOX) {
                                Inbox(controller.inbox, controller.contexts, controller::assignContext, toggle, open)
                            } else if (controller.board) {
                                Board(
                                    controller.groups, controller.today(), toggle, onOpen = { editing = Editing(it) },
                                    moved = controller::moved,
                                    onMove = controller::move,
                                    empty = empty,
                                    priorities = controller.groupKey == GroupKey.PRIORITY,
                                    matrix = controller.groupKey == GroupKey.MATRIX,
                                )
                            } else {
                                TaskList(
                                    controller.listGroups, controller.today(),
                                    toggle, { editing = Editing(it) }, controller::step, controller::drop, empty,
                                    priorities = controller.listGroupKey == GroupKey.PRIORITY,
                                    filter = Triple(controller.filter, controller.topOnly, controller.nextOnly),
                                    footer = filterButtons.takeIf { controller.filterActive },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    editing?.let { (entry, context) ->
        EditDialog(
            // [impl->dsn~family-view~1]
            original = entry?.task ?: remember { controller.newTask().let { task -> if (context == null) task else task.edit(contexts = task.contexts + context) } },
            isNew = entry == null,
            dates = remember(entry) { entry?.let { controller.datesOf(it.task) } },
            originalNote = remember(entry) { controller.noteOf(entry?.task ?: Task(body = "")) },
            newNoteName = remember(entry) { controller.newNoteName() },
            knownProjects = controller.projects,
            knownContexts = controller.contexts,
            knownHashtags = controller.hashtags,
            nameUses = remember(entry) { controller.nameUses },
            contextsOf = controller::contextsOf,
            today = controller.today(),
            width = controller.settings.editWidth,
            onWidth = { controller.updateSettings(controller.settings.copy(editWidth = it)) },
            pickImage = pickImage,
            takePhoto = takePhoto,
            imageOf = controller::imageOf,
            linkTitle = controller.linkTitle,
            failure = controller.error,
            contextSwitcherTasks = controller.contextSwitcherTasks,
            others = remember(entry, controller.file) { controller.file.entries.filter { it != entry } },
            onSave = { task, note, images, changed ->
                if (entry == null) {
                    controller.add(task, note, images, changed)
                    draft = null
                } else {
                    controller.replace(entry, task, note, images, changed)
                }
                editing = null
                // [impl->dsn~link-titles~1]
                scope.launch { controller.addLinkTitles(task.body) }
            },
            onDelete = {
                entry?.let(controller::delete)
                editing = null
            },
            onDismiss = { editing = null },
            // A new task of a member starts with the context of the member, not with what was entered for another task.
            draft = draft.takeIf { entry == null && context == null },
            onDraft = { draft = it },
        )
    }
    if (showNews && update != null) WhatsNewDialog(updateNews, onRestart = update, onDismiss = { showNews = false })
    if (showApps && apps != null) {
        AppsDialog(
            apps, controller.settings.appStarts,
            onStarted = { controller.updateSettings(controller.settings.copy(appStarts = withStart(controller.settings.appStarts, it))) },
            onDismiss = { showApps = false },
        )
    }
    planning?.let {
        PlanDialog(settings = it, calendars = controller.calendars, onPlan = controller::planWithCalendars, onSaveTimeMaps = controller::saveTimeMaps, onDismiss = { planning = null }, today = controller.today(), outlookNote = controller.planOutlookNote, unplaced = controller.unplaced, onOpen = { entry -> editing = Editing(entry) })
    }
    // [impl->dsn~member-plan~1]
    timesOf?.let { member ->
        val maps = controller.timeMapsOf(member)
        TimeMapEditor(
            Family.TIME_MAP.takeIf { name -> maps.any { it.first == name } },
            maps,
            // The map stands first, as the first map is the one of tasks that name no other.
            onSave = { _, definition ->
                controller.setTimeMaps(member, listOf(Family.TIME_MAP to definition) + maps.filter { it.first != Family.TIME_MAP })
                timesOf = null
            },
            onDelete = {
                controller.setTimeMaps(member, maps.filter { it.first != Family.TIME_MAP })
                timesOf = null
            },
            onDismiss = { timesOf = null },
            title = "Times for the tasks of $member",
            fixedName = Family.TIME_MAP,
        )
    }
    templates?.let {
        TemplateDialog(it, controller.today(), onAdd = { template, due, by ->
            controller.addTemplate(template, due, by)
            templates = null
        }, onDismiss = { templates = null }, onCreate = if (controller.createsTemplates) ({
            controller.createTemplates(NEW_TEMPLATES)
            // The user goes on in the other program, and the templates are read again when the dialog is opened next;
            // without one, the dialog lists the example at once.
            templates = if (controller.editsTemplates) null else controller.templates()
        }) else null, creates = if (controller.editsTemplates) "Create task-templates.md and edit it" else "Add example")
    }
    schedule?.let {
        ScheduleDialog(
            schedule = it,
            suggestion = remember { controller.scheduleSuggestion() },
            today = controller.today(),
            onSave = { text ->
                controller.updateSchedule(text)
                schedule = null
            },
            onDismiss = { schedule = null },
        )
    }
    if (showSettings) {
        SettingsDialog(
            settings = controller.settingsWithOutlook,
            host = controller.host,
            defaultTodoFile = defaultTodoFile,
            chooseFile = chooseFile,
            chooseFolder = chooseFolder,
            chooseFileNote = chooseFileNote,
            downloads = downloads,
            git = git,
            shareLog = shareLog,
            version = version,
            boardColumns = controller.boardColumnsText,
            shareActions = controller.shareActionsText,
            priorityNames = controller.priorityNamesText,
            labelLinks = controller.labelLinksText,
            projectContexts = controller.projectContextsText,
            memberCalendars = controller.memberCalendars,
            members = controller.members,
            planMember = controller.planMember,
            // [impl->dsn~config-completion~1]
            knownProjects = controller.projects,
            knownContexts = controller.contexts,
            // [impl->dsn~failure-log~1]
            onGitFailed = controller::report,
            newTask = controller.newTaskText,
            // [impl->dsn~color-themes~1]
            onColors = { theme, appearance -> controller.updateSettings(controller.settings.copy(theme = theme, appearance = appearance)) },
            // [impl->dsn~settings-open-file~1]
            // [impl->dsn~git-setup-dialog~1]
            // The user wants the tasks of the file or repository; nothing of the dialog is written to it.
            onOpenFile = {
                controller.updateSettings(controller.settings.copy(todoFile = it))
                showSettings = false
            },
            onSave = { settings, boardColumns, shareActions, priorityNames, labelLinks, projectContexts, newTask ->
                // The columns, share actions, names and links belong to the file that is open, not to one whose path was typed into the field.
                boardColumns?.let(controller::updateBoardColumns)
                shareActions?.let(controller::updateShareActions)
                priorityNames?.let(controller::updatePriorityNames)
                labelLinks?.let(controller::updateLabelLinks)
                projectContexts?.let(controller::updateProjectContexts)
                newTask?.let(controller::updateNewTask)
                controller.updateOutlookAccounts(settings.outlookCalendar, settings.outlookBusyCalendars)
                controller.updateSettings(settings)
                showSettings = false
            },
            // [impl->dsn~outlook-clear~1]
            opensLatex = controller.opensLatex,
            syncsContextSwitcher = controller.syncsContextSwitcher,
            homeScreen = homeScreen,
            onHomeScreen = onHomeScreen,
            outlookBlocks = if (!controller.readsOutlook) null else object : OutlookBlockActions {
                override suspend fun count(calendar: String) = controller.countOutlookBlocks(calendar)
                override suspend fun clear(calendar: String) = controller.clearOutlookBlocks(calendar)
            },
            calDav = controller.calDav,
            onDismiss = { showSettings = false },
        )
    }
}

/**
 * The switches above the tasks: one row for the view, of which one is always shown,
 * and below it what forms the groups of the list or the columns of the board.
 */
// [impl->dsn~view-options~1]
@Composable
private fun ViewOptions(controller: TodoController, actions: (@Composable RowScope.() -> Unit)?) {
    Column(Modifier.padding(horizontal = 8.dp)) {
        val switches: @Composable (Modifier) -> Unit = { modifier ->
            // Each row is one line that scrolls sideways: in a narrow window, wrapped rows would take the place of the tasks.
            Row(modifier.sidewaysScroll(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (view in controller.views) {
                    // The overview shows tiles and the family view the days of the members, which are no tasks to count.
                    val count = if (view == View.OVERVIEW || view == View.FAMILY) null else controller.count(view).takeIf { it > 0 || !controller.filter.isDefault }
                    FilterChip(
                        colors = selectedChipColors(),
                        selected = controller.view == view,
                        onClick = { controller.view = view },
                        label = { Text(if (count != null) "${view.title} ($count)" else view.title) },
                        modifier = Modifier.testTag("${view.name.lowercase()}-switch"),
                    )
                }
            }
        }
        // The buttons of the top bar, in a wide window, go to a line of their own where the switches need the width.
        // The width of the window decides, not that of the switches: their counts change with each key typed in a search, and the field would jump.
        BoxWithConstraints {
            if (actions != null && maxWidth >= ONE_LINE) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    switches(Modifier.weight(1f))
                    actions()
                }
            } else {
                Column(Modifier.fillMaxWidth()) {
                    switches(Modifier)
                    if (actions != null) Row(verticalAlignment = Alignment.CenterVertically, content = actions)
                }
            }
        }
        // [impl->dsn~sync-status~1]
        // On a line of its own: among the buttons, the words take their room, so that a phone loses the last buttons and a wide window moves them to the next line until the next success.
        // In a wide window, the line ends below the button.
        SyncFailure(controller.syncStatus, Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(bottom = 4.dp), if (actions != null) TextAlign.End else TextAlign.Start)
        // [impl->dsn~today-groups~1]
        // Today shares the groups of the list: one choice divides both.
        val list = controller.view == View.LIST || controller.view == View.TODAY
        val overview = controller.view == View.OVERVIEW
        if (!list && !overview && !controller.board) return
        Row(
            Modifier.sidewaysScroll(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            for (key in if (overview) OVERVIEW_KEYS else GroupKey.entries - GroupKey.MATRIX) {
                FilterChip(
                    colors = selectedChipColors(),
                    selected = when {
                        list -> controller.listGroupKey
                        overview -> controller.overviewKey
                        else -> controller.groupKey
                    } == key,
                    // The board always has columns and the overview always has tiles; the list is divided or not.
                    onClick = {
                        when {
                            list -> controller.listGroupKey = key.takeIf { it != controller.listGroupKey }
                            overview -> controller.overviewKey = key
                            else -> controller.groupKey = key
                        }
                    },
                    label = { Text("by ${key.label.lowercase()}") },
                    modifier = Modifier.testTag("group-${key.name}"),
                )
            }
            if (list && controller.listGroupKey == null) {
                // No switch is selected then, which alone does not tell how the tasks are ordered.
                Text(
                    if (controller.view == View.TODAY) NO_GROUPS_TODAY else NO_GROUPS,
                    Modifier.testTag("group-none"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (controller.board && controller.boardColumns.isNotEmpty()) {
                FilterChip(
                    colors = selectedChipColors(),
                    selected = controller.groupKey == null,
                    onClick = { controller.groupKey = null },
                    label = { Text("by filter") },
                    modifier = Modifier.testTag("group-FILTER"),
                )
            }
            // [impl->dsn~board-matrix~1]
            if (controller.board) {
                FilterChip(
                    colors = selectedChipColors(),
                    selected = controller.groupKey == GroupKey.MATRIX,
                    onClick = { controller.groupKey = GroupKey.MATRIX },
                    label = { Text(GroupKey.MATRIX.label) },
                    modifier = Modifier.testTag("group-MATRIX"),
                )
            }
        }
        if (controller.board && controller.groupKey == GroupKey.MATRIX) {
            // The titles of the quadrants do not tell what puts a task there; at the end of the row, a laptop would cut this line.
            Text(
                "Important: priority ${controller.priorityNames.name('A')} to ${controller.priorityNames.name(LOWEST_IMPORTANT)}. Urgent: due within $NEAR_DUE_DAYS days.",
                Modifier.padding(horizontal = 4.dp).padding(bottom = 4.dp).testTag("matrix-rule"),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Scrolls sideways and fades the edge behind which more switches lie: on a phone, a switch cut at the edge
 * does not tell that the row goes on.
 */
@Composable
private fun Modifier.sidewaysScroll(): Modifier {
    val state = rememberScrollState()
    val background = MaterialTheme.colorScheme.background
    return drawWithContent {
        drawContent()
        val fade = 48.dp.toPx()
        if (state.canScrollBackward) drawRect(Brush.horizontalGradient(listOf(background, background.copy(alpha = 0f)), 0f, fade), size = Size(fade, size.height))
        if (state.canScrollForward) drawRect(Brush.horizontalGradient(listOf(background.copy(alpha = 0f), background), size.width - fade, size.width), Offset(size.width - fade, 0f), Size(fade, size.height))
    }.horizontalScroll(state)
}

/**
 * The icon of the templates beside the one of a new task: a plus on a stack of pages, as a template adds several tasks.
 * It is Material's "library_add", which the core set of icons lacks.
 */
private val TemplateIcon: ImageVector = ImageVector.Builder("LibraryAdd", 24.dp, 24.dp, 24f, 24f)
    .addPath(
        addPathNodes("M4 6H2v14c0 1.1.9 2 2 2h14v-2H4V6zm16-4H8c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zm-1 9h-4v4h-2v-4H9V9h4V5h2v4h4v2z"),
        fill = SolidColor(Color.Black),
    ).build()

private const val TEMPLATE_BUTTON = "New tasks from a template"

/** A button of the top bar. Its description is its tooltip as well, as an icon alone does not tell what it does. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BarButton(icon: ImageVector, description: String, tag: String, enabled: Boolean = true, tint: Color? = null, iconModifier: Modifier = Modifier, onClick: () -> Unit) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Below),
        tooltip = { PlainTooltip { Text(description) } },
        state = rememberTooltipState(),
    ) {
        // The color of the content is read inside the button, which fades it while it is disabled.
        IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.testTag(tag)) { Icon(icon, contentDescription = description, modifier = iconModifier, tint = tint ?: LocalContentColor.current) }
    }
}

/** Shows whether the file is synchronized, and since when; a click synchronizes now. */
// [impl->dsn~sync-status~1]
@Composable
private fun SyncIndicator(status: SyncStatus, last: LocalDateTime?, onSync: () -> Unit) {
    when (status.state) {
        SyncState.IDLE -> BarButton(Synchronized, "Synchronized${last?.let { " at ${it.date} ${it.time}" }.orEmpty()}. Synchronize now", "sync-now", onClick = onSync)
        SyncState.RUNNING -> {
            // Against the clock, as the arrows of the icon point.
            val angle by rememberInfiniteTransition().animateFloat(0f, -360f, infiniteRepeatable(tween(1500, easing = LinearEasing)))
            // In the color of the other buttons: faded as a disabled button is, the arrows are hardly seen, and their turning tells that a click does nothing now.
            BarButton(Synchronizing, "Synchronizing", "sync-now", enabled = false, tint = LocalContentColor.current, iconModifier = Modifier.rotate(angle), onClick = onSync)
        }
        // With the cause, as the words beside the button are cut where the bar is narrow.
        SyncState.FAILED -> BarButton(
            NotSynchronized,
            "Synchronize now. Not synchronized: ${status.message}${last?.let { ". Last synchronized at ${it.date} ${it.time}" }.orEmpty()}",
            "sync-now",
            tint = MaterialTheme.colorScheme.error,
            onClick = onSync,
        )
    }
}

/**
 * Why the file is not synchronized, and nothing while it is.
 * Words only for a failure, which has a cause to tell: beside a status in words, a phone has no room for the name of the application.
 */
@Composable
private fun SyncFailure(status: SyncStatus?, modifier: Modifier, textAlign: TextAlign) {
    if (status?.state == SyncState.FAILED) Text(
        "Not synchronized: ${status.message}",
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.labelMedium,
        textAlign = textAlign,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.testTag("sync-status"),
    )
}

// The icons published_with_changes, sync and sync_problem of the Material icons (Apache License 2.0), which the core set of the icons does not have.
// All three are the arrows of a synchronization, so that the button reads as the one that synchronizes in every status.
private fun syncIcon(name: String, path: String) = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).addPath(addPathNodes(path), fill = SolidColor(Color.Black)).build()
private val Synchronized = syncIcon("Synchronized", "M17.66 9.53l-7.07 7.07-4.24-4.24 1.41-1.41 2.83 2.83 5.66-5.66 1.41 1.41zM4 12c0-2.33 1.02-4.42 2.62-5.88L9 8.5v-6H3l2.2 2.2C3.24 6.52 2 9.11 2 12c0 5.19 3.95 9.45 9 9.95v-2.02c-3.94-.49-7-3.86-7-7.93zm18 0c0-5.19-3.95-9.45-9-9.95v2.02c3.94.49 7 3.86 7 7.93 0 2.33-1.02 4.42-2.62 5.88L15 15.5v6h6l-2.2-2.2c1.96-1.82 3.2-4.41 3.2-7.3z")
private val Synchronizing = syncIcon("Synchronizing", "M12 4V1L8 5l4 4V6c3.31 0 6 2.69 6 6 0 1.01-.25 1.97-.7 2.8l1.46 1.46C19.54 15.03 20 13.57 20 12c0-4.42-3.58-8-8-8zm0 14c-3.31 0-6-2.69-6-6 0-1.01.25-1.97.7-2.8L5.24 7.74C4.46 8.97 4 10.43 4 12c0 4.42 3.58 8 8 8v3l4-4-4-4v3z")
private val NotSynchronized = syncIcon("NotSynchronized", "M3 12c0 2.21.91 4.2 2.36 5.64L3 20h6v-6l-2.24 2.24C5.68 15.15 5 13.66 5 12c0-2.61 1.67-4.83 4-5.65V4.26C5.55 5.15 3 8.27 3 12zm8 5h2v-2h-2v2zM21 4h-6v6l2.24-2.24C18.32 8.85 19 10.34 19 12c0 2.61-1.67 4.83-4 5.65v2.09c3.45-.89 6-4.01 6-7.74 0-2.21-.91-4.2-2.36-5.64L21 4zm-10 9h2V7h-2v6z")
