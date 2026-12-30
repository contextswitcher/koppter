package io.github.koppor.koppter.ui

import io.github.koppor.koppter.todotxt.ContextSwitcherTasks
import io.github.koppor.koppter.todotxt.ContextSwitcherTask
import io.github.koppor.koppter.todotxt.ContextSwitcherCategory
import androidx.compose.ui.test.assert
import io.github.koppor.koppter.todotxt.webAddresses
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.unit.width
import androidx.compose.ui.test.withKeysDown
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performFirstLinkClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.onChild
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.click
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.rightClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.geometry.Offset
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import io.github.koppor.koppter.storage.ConfigFile
import io.github.koppor.koppter.storage.Appearance
import io.github.koppor.koppter.storage.ColorTheme
import io.github.koppor.koppter.storage.CompanionFiles
import io.github.koppor.koppter.storage.Settings
import io.github.koppor.koppter.storage.SharedLists
import io.github.koppor.koppter.storage.SyncState
import io.github.koppor.koppter.storage.SyncStatus
import io.github.koppor.koppter.storage.SyncingStorage
import io.github.koppor.koppter.sync.TaskDates
import io.github.koppor.koppter.storage.TodoStorage
import io.github.koppor.koppter.todotxt.Filter
import io.github.koppor.koppter.todotxt.Completion
import io.github.koppor.koppter.todotxt.GroupKey
import io.github.koppor.koppter.outlook.Outlook
import io.github.koppor.koppter.outlook.OutlookItem
import io.github.koppor.koppter.outlook.BusyStatus
import io.github.koppor.koppter.outlook.OutlookBlock
import io.github.koppor.koppter.caldav.CalDavBlock
import io.github.koppor.koppter.caldav.CalDavBridge
import io.github.koppor.koppter.caldav.CalDavCalendar
import io.github.koppor.koppter.caldav.CalDavSetup
import io.github.koppor.koppter.outlook.OutlookBridge
import io.github.koppor.koppter.outlook.OutlookBusy
import io.github.koppor.koppter.outlook.OutlookCalendar
import io.github.koppor.koppter.plan.CalendarTxt
import io.github.koppor.koppter.plan.SidelinedEvents
import kotlinx.datetime.LocalDateTime
import io.github.koppor.koppter.todotxt.Task
import io.github.koppor.koppter.todotxt.parseTemplates
import io.github.koppor.koppter.todotxt.dueChoices
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import androidx.compose.ui.unit.dp
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class MemoryStorage(var text: String) : TodoStorage, CompanionFiles {
    val companions = mutableMapOf<String, String>()
    val images = mutableMapOf<String, ByteArray>()
    val changes = mutableListOf<String>()
    override fun readCompanionBytes(path: String) = images[path]
    override fun writeCompanionBytes(path: String, bytes: ByteArray) {
        images[path] = bytes
    }
    override fun readCompanion(path: String) = companions[path]
    override fun writeCompanion(path: String, text: String) {
        companions[path] = text
    }
    override fun deleteCompanion(path: String) {
        companions -= path
        images -= path
    }

    override fun read() = text
    override fun write(text: String, change: String) {
        this.text = text
        changes += change
    }
    override fun version(): Any? = text
}

/** Outlook as AnchorHub would show it, with what was asked of it. */
/** A CalDAV server with two calendars, of which one has a busy fortnight. */
private class FakeCalDav(var fails: Boolean = false) : CalDavBridge {
    var synced: Triple<String, ClosedRange<LocalDateTime>, List<CalDavBlock>>? = null
    var cleared = 0
    override fun calendars(setup: CalDavSetup) =
        if (fails) error("cloud.example.org does not accept the username and the password") else listOf(CalDavCalendar("https://cloud.example.org/work/", "Work"), CalDavCalendar("https://cloud.example.org/plan/", "Plan"))
    override fun events(setup: CalDavSetup, url: String, from: LocalDate) =
        if (fails) error("no answer") else "BEGIN:VCALENDAR\nBEGIN:VEVENT\nUID:trip\nDTSTART:20261112T000000\nDTEND:20261126T000000\nSUMMARY:Trip\nEND:VEVENT\nEND:VCALENDAR"
    override fun syncBlocks(setup: CalDavSetup, url: String, window: ClosedRange<LocalDateTime>, blocks: List<CalDavBlock>): String {
        if (fails) error("no answer")
        synced = Triple(url, window, blocks)
        return "${blocks.size} blocks written, 0 removed"
    }
    override fun countBlocks(setup: CalDavSetup, url: String) = 3
    override fun clearBlocks(setup: CalDavSetup, url: String) = 3.also { cleared++ }
}

private class FakeOutlook(
    val items: List<OutlookItem> = emptyList(),
    val appointments: List<OutlookBusy> = emptyList(),
    var blocks: Int = 0,
    /** The appointments of further accounts by their name; [appointments] are those of any other account. */
    val accounts: Map<String, List<OutlookBusy>> = emptyMap(),
) : OutlookBridge {
    val opened = mutableListOf<String>()
    val completed = mutableListOf<String>()
    var synced: Pair<ClosedRange<LocalDateTime>, List<OutlookBlock>>? = null
    var cleared = 0
    override fun items() = items
    override fun open(entryId: String) {
        opened += entryId
    }
    override fun complete(entryId: String) {
        completed += entryId
    }
    override fun syncBlocks(calendar: String?, window: ClosedRange<LocalDateTime>, blocks: List<OutlookBlock>): String {
        synced = window to blocks
        return "${blocks.size} blocks added, 0 deleted, 0 kept"
    }
    override fun countBlocks(calendar: String?) = blocks
    override fun clearBlocks(calendar: String?): Int {
        cleared++
        return blocks.also { blocks = 0 }
    }
    override fun busy(calendar: String?, from: LocalDate, to: LocalDate) = (accounts[calendar] ?: appointments).also {
        shown += from to to
        read += calendar
    }
    val read = mutableListOf<String?>()
    val shown = mutableListOf<Pair<LocalDate, LocalDate>>()
    val sidelined = mutableListOf<Pair<String, Boolean>>()
    override fun sideline(entryId: String, on: Boolean) {
        sidelined += entryId to on
    }
}

@OptIn(ExperimentalTestApi::class)
class AppTest {
    private val storage = MemoryStorage(
        """
        (B) Schedule pickup +GarageSale @phone
        Post signs +GarageSale
        (A) Thank Mom @phone due:2026-11-20
        x Call Mom +Family @phone
        """.trimIndent() + "\n",
        // A new task starts empty, so that a test states all that its task has.
    ).apply { companions["koppter.yml"] = "new-task:\n" }

    /** Adds a task in its dialog, which the button for a new task opens. */
    private fun ComposeUiTest.addTask(description: String) {
        onNodeWithTag("new-task").performClick()
        onNodeWithTag("edit-description").performTextInput(description)
        onNodeWithTag("edit-save").performClick()
    }

    private fun ComposeUiTest.start(settings: Settings = Settings()) {
        val controller = TodoController(settings, { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }
    }

    private fun ComposeUiTest.openTask(description: String) {
        // On the description itself: the middle of the card may be a label, which has a click of its own.
        onNodeWithText(description, useUnmergedTree = true).performClick()
        onNodeWithTag("edit-dialog").assertExists()
    }

    // [utest->dsn~visible-tasks~2]
    // [utest->dsn~task-card~1]
    @Test
    fun showsOpenTasksWithDescriptionAndLabels() = runComposeUiTest {
        start()
        onAllNodesWithTag("task").assertCountEquals(3)
        onNodeWithText("Thank Mom").assertExists()
        onNodeWithText("Call Mom").assertDoesNotExist()
        // The description carries no metadata; the metadata is in the labels.
        onNodeWithText("Schedule pickup").assertExists()
        // A card merges the semantics of its content; the labels are found in the unmerged tree only.
        onAllNodes(hasText("+GarageSale") and hasAnyAncestor(hasTestTag("task-labels")), useUnmergedTree = true).assertCountEquals(2)
        onNode(hasText("2026-11-20") and hasAnyAncestor(hasTestTag("task-labels")), useUnmergedTree = true).assertExists()
        onNodeWithTag("overdue-separator", useUnmergedTree = true).assertDoesNotExist()
    }

    // [utest->dsn~visible-tasks~2]
    // [utest->dsn~filter-future-count~1]
    // [utest->dsn~filter-hidden-matches~3]
    @Test
    fun theOptionForTasksBeforeTheirStartDateCountsWhatItHidesAlsoWhileSearching() = runDesktopComposeUiTest(width = 1280, height = 720) {
        storage.text = "JavaLand talk +Talks due:2027-09-01 t:2027-07-01\nBook the hotel +Talks\nx 2026-11-01 Submit the abstract +Talks\n"
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }
        onNodeWithTag("filter-future").assertTextEquals("Show tasks before their start date (+1)")
        // A filter for a project counts only the tasks of the project.
        runOnUiThread { controller.filter = controller.filter.copy(projects = setOf("Talks")) }
        onNodeWithTag("filter-future").assertTextEquals("Show tasks before their start date (+1)")
        onNodeWithText("JavaLand talk").assertDoesNotExist()
        // The end of the list offers to show it, and keeps the project.
        onNodeWithTag("list-show-future").assertTextEquals("Show 1 task before its start date").performClick()
        onNodeWithText("JavaLand talk").assertExists()
        assertEquals(setOf("Talks"), controller.filter.projects)
        onNodeWithTag("list-show-future").assertDoesNotExist()
        runOnUiThread { controller.filter = controller.filter.copy(hideFuture = true) }
        // A search does not show the task by itself: the option decides, and the line below the field names what it hides.
        runOnUiThread { controller.filter = controller.filter.copy(projects = emptySet()) }
        onNodeWithTag("filter-text").performTextInput("talks")
        onNodeWithText("JavaLand talk").assertDoesNotExist()
        onNodeWithTag("filter-future").assertTextEquals("Show tasks before their start date (+1)")
        onNodeWithTag("filter-hidden").assertTextEquals("1 shown here, 1 before its start date, 3 matches in the file")
        onNodeWithTag("filter-future").performClick()
        onNodeWithText("JavaLand talk").assertExists()
        onNodeWithTag("filter-future").assertTextEquals("Show tasks before their start date")
        onNodeWithTag("filter-hidden").assertTextEquals("2 shown here, 3 matches in the file")
        controller.view = View.INBOX
        onNodeWithText("JavaLand talk").assertExists()
        // A search that the option hides nothing of has no number.
        onNodeWithTag("filter-future").performClick()
        onNodeWithTag("filter-text").performTextClearance()
        onNodeWithTag("filter-text").performTextInput("hotel")
        onNodeWithTag("filter-future").assertTextEquals("Show tasks before their start date")
    }

    // [utest->dsn~overdue-separator~1]
    // [utest->dsn~list-groups~1]
    // [utest->dsn~list-step~1]
    @Test
    fun overdueTasksStandFirstAboveABorderThatNoStepCrosses() = runComposeUiTest {
        storage.text = "(A) Write the report +Work\n(C) Return the books +Work due:2026-11-10\nx Sharpen the pencils +Work\n"
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }
        fun bounds(text: String) = onNodeWithText(text).fetchSemanticsNode().boundsInRoot

        // Within a group, a line is the border.
        controller.listGroupKey = GroupKey.PROJECT
        val line = onNodeWithTag("overdue-separator", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        assertTrue(bounds("Return the books").bottom <= line.top)
        assertTrue(line.bottom <= bounds("Write the report").top)
        onNodeWithTag("overdue-separator", useUnmergedTree = true).performMouseInput { moveTo(center) }
        waitUntil { onAllNodesWithText("Overdue tasks above, the others below").fetchSemanticsNodes().isNotEmpty() }

        // Without groups, the two kinds stand below a heading each, and the completed tasks below a third one.
        controller.listGroupKey = null
        onNodeWithTag("overdue-separator", useUnmergedTree = true).assertDoesNotExist()
        assertTrue(bounds("Overdue (1)").bottom <= bounds("Return the books").top)
        assertTrue(bounds("Return the books").bottom <= bounds("Later (1)").top)
        assertTrue(bounds("Later (1)").bottom <= bounds("Write the report").top)
        onNodeWithText("Done (1)").assertDoesNotExist()
        onNodeWithTag("filter-done").performClick()
        assertTrue(bounds("Write the report").bottom <= bounds("Done (1)").top)
        assertTrue(bounds("Done (1)").bottom <= bounds("Sharpen the pencils").top)
        // The due date decides on which side of the line a task stands, not its priority.
        onAllNodesWithTag("task-down")[0].assertIsNotEnabled()
        onAllNodesWithTag("task-up")[1].assertIsNotEnabled()
    }

    // [utest->dsn~near-due-accent~1]
    @Test
    fun aTaskWhoseDueDateIsNearIsMarkedWhateverItsPriority() = runComposeUiTest {
        storage.text += "(C) Apply for the position due:2026-11-14\n"
        start()
        fun card(description: String) = onNode(hasTestTag("task") and hasText(description, substring = true))
        card("Apply for the position").assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Due in 2 days"))
        card("Thank Mom").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.StateDescription))
    }

    // [utest->dsn~due-menu~1]
    @Test
    fun theMenuOfATaskMovesItsDueDate() = runComposeUiTest {
        start()
        onNodeWithTag("due-menu").assertDoesNotExist()
        onNodeWithText("Post signs").performMouseInput { rightClick() }
        onNodeWithTag("due-2026-11-13").performClick()
        assertEquals("Post signs +GarageSale due:2026-11-13", storage.text.lines()[1])
        onNodeWithTag("due-menu").assertDoesNotExist()
        // The label of the due date opens the menu as well: the task due on 2026-11-13 is due soon, so the second label is the one of 2026-11-20.
        onAllNodesWithTag("label-due", useUnmergedTree = true)[1].performClick()
        // This weekend ends on Sunday.
        onNodeWithTag("due-2026-11-15").performClick()
        assertEquals("(A) Thank Mom @phone due:2026-11-15", storage.text.lines()[2])
        // The due date is removed with the menu as well; a task without one is not offered that.
        onAllNodesWithTag("label-due", useUnmergedTree = true)[0].performClick()
        onNodeWithTag("due-none").performClick()
        assertEquals("(A) Thank Mom @phone", storage.text.lines()[2])
        onNodeWithText("Thank Mom").performMouseInput { rightClick() }
        onNodeWithTag("due-2026-12-12").assertExists()
        onNodeWithTag("due-none").assertDoesNotExist()
        // A task without an item of Outlook is not offered to show one.
        onNodeWithTag("menu-outlook").assertDoesNotExist()
        // *Edit date…* opens the calendar of the edit dialog on the due date; OK without a change leaves the task as it is, *No date* removes the date.
        onNodeWithTag("due-edit").performClick()
        onNodeWithTag("due-menu").assertDoesNotExist()
        onNodeWithTag("date-picker-title").assertTextEquals("Due date: Thank Mom")
        onNodeWithText("OK").performClick()
        assertEquals("(A) Thank Mom @phone", storage.text.lines()[2])
        onNodeWithText("Post signs").performMouseInput { rightClick() }
        onNodeWithTag("due-edit").performClick()
        onNodeWithText("OK").performClick()
        assertEquals("Post signs +GarageSale due:2026-11-13", storage.text.lines()[1])
        onNodeWithText("Post signs").performMouseInput { rightClick() }
        onNodeWithTag("due-edit").performClick()
        onNodeWithText("No date").performClick()
        assertEquals("Post signs +GarageSale", storage.text.lines()[1])
        // *Edit…* opens the edit dialog, as a click on the task does.
        onNodeWithText("Post signs").performMouseInput { rightClick() }
        onNodeWithTag("menu-edit").performClick()
        onNodeWithTag("due-menu").assertDoesNotExist()
        onNodeWithTag("edit-heading").assertTextEquals("Edit task")
        onNodeWithTag("edit-description").assertTextContains("Post signs", substring = true)
    }

    // [utest->dsn~multi-select~1]
    @Test
    fun aDragWithShiftSelectsTasksWhoseMenuMovesThemAll() = runComposeUiTest {
        start()
        fun card(description: String) = onNode(hasTestTag("task") and hasText(description, substring = true))
        // The list shows: Thank Mom (A, due), Schedule pickup (B), Post signs.
        val from = card("Thank Mom").getBoundsInRoot()
        val to = card("Post signs").getBoundsInRoot()
        onNodeWithTag("task-list").performKeyInput { keyDown(Key.ShiftLeft) }
        card("Thank Mom").performMouseInput {
            moveTo(center)
            press()
            moveBy(Offset(0f, (to.top - from.top).toPx()))
            release()
        }
        onNodeWithTag("task-list").performKeyInput { keyUp(Key.ShiftLeft) }
        // The press with Shift neither opens nor moves the task.
        onNodeWithTag("edit-dialog").assertDoesNotExist()
        card("Schedule pickup").assertIsSelected()
        card("Post signs").assertIsSelected()
        card("Thank Mom").assertIsSelected()
        assertEquals(4, storage.text.lines().count { it.isNotEmpty() })
        card("Post signs").performMouseInput { rightClick() }
        onNodeWithTag("menu-selection").assertTextEquals("3 selected tasks")
        onNodeWithTag("menu-outlook").assertDoesNotExist()
        onNodeWithTag("due-2026-11-15").performClick()
        assertEquals(
            listOf("(B) Schedule pickup +GarageSale @phone due:2026-11-15", "Post signs +GarageSale due:2026-11-15", "(A) Thank Mom @phone due:2026-11-15"),
            storage.text.lines().take(3),
        )
        assertEquals("Set the due date of 3 tasks", storage.changes.last())
        // The change ends the selection; the menu of a task acts on that task alone again.
        card("Post signs").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Selected))
        card("Post signs").performMouseInput { rightClick() }
        onNodeWithTag("menu-selection").assertDoesNotExist()
        onNodeWithTag("due-2026-11-13").performClick()
        assertEquals("Post signs +GarageSale due:2026-11-13", storage.text.lines()[1])
        // A Shift click selects one task; Esc ends the selection.
        onNodeWithTag("task-list").performKeyInput { keyDown(Key.ShiftLeft) }
        card("Post signs").performMouseInput { click(center) }
        onNodeWithTag("task-list").performKeyInput { keyUp(Key.ShiftLeft) }
        card("Post signs").assertIsSelected()
        onNodeWithTag("task-list").performKeyInput { pressKey(Key.Escape) }
        card("Post signs").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Selected))
    }

    // [utest->dsn~due-menu~1]
    // [utest->dsn~multi-select~1]
    @Test
    fun theOpenMenuMarksTheTasksItActsOn() = runComposeUiTest {
        start()
        fun card(description: String) = onNode(hasTestTag("task") and hasText(description, substring = true))
        fun assertNotSelected(description: String) = card(description).assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Selected))
        card("Post signs").performMouseInput { rightClick() }
        card("Post signs").assertIsSelected()
        assertNotSelected("Thank Mom")
        onNodeWithTag("main-screen").performMouseInput { click(Offset(2f, 2f)) }
        onNodeWithTag("due-menu").assertDoesNotExist()
        assertNotSelected("Post signs")
        // The menu of a selected task keeps the selection, also after it is closed.
        onNodeWithTag("task-list").performKeyInput { keyDown(Key.ShiftLeft) }
        card("Thank Mom").performMouseInput { click(center) }
        card("Schedule pickup").performMouseInput { click(center) }
        onNodeWithTag("task-list").performKeyInput { keyUp(Key.ShiftLeft) }
        card("Thank Mom").performMouseInput { rightClick() }
        onNodeWithTag("menu-selection").assertTextEquals("2 selected tasks")
        onNodeWithTag("main-screen").performMouseInput { click(Offset(2f, 2f)) }
        onNodeWithTag("due-menu").assertDoesNotExist()
        card("Thank Mom").assertIsSelected()
        card("Schedule pickup").assertIsSelected()
        // The menu of another task ends it.
        card("Post signs").performMouseInput { rightClick() }
        onNodeWithTag("menu-selection").assertDoesNotExist()
        card("Post signs").assertIsSelected()
        assertNotSelected("Thank Mom")
        assertNotSelected("Schedule pickup")
    }

    // [utest->dsn~skip-occurrence~1]
    @Test
    fun skippingARecurringTaskLeavesItsNextOccurrenceWithoutCompletingIt() = runComposeUiTest {
        storage.text += "Water the plants rec:1w due:2026-11-12\nFeed the cat @home\n"
        storage.companions["ice_recur.txt"] = "daily - Feed the cat @home\n"
        start()
        // A task with rec: is replaced in its place by the next occurrence, not completed.
        onNodeWithText("Water the plants").performMouseInput { rightClick() }
        onNodeWithText("next 2026-11-19").assertExists()
        onNodeWithTag("menu-skip").performClick()
        assertEquals("Water the plants rec:1w due:2026-11-19", storage.text.lines()[4])
        assertTrue(storage.text.lines().none { it.startsWith("x Water") })
        // A task of the schedule is removed: the schedule adds it again on its next day.
        onNodeWithText("Feed the cat").performMouseInput { rightClick() }
        onNodeWithTag("menu-skip").performClick()
        assertTrue(storage.text.lines().none { "Feed the cat" in it })
        assertEquals("Skip task: Feed the cat", storage.changes.last())
        // A task that does not come back is not offered to be skipped.
        onNodeWithText("Post signs").performMouseInput { rightClick() }
        onNodeWithTag("due-menu").assertExists()
        onNodeWithTag("menu-skip").assertDoesNotExist()
    }

    // [utest->dsn~deadline-menu~1]
    @Test
    fun theContextMenuOfTheDeadlineSetsAQuarter() = runComposeUiTest {
        storage.text += "File the tax return @home\n"
        start()
        openTask("File the tax return")
        onNodeWithTag("edit-deadline").performMouseInput { rightClick() }
        // Today is in the fourth quarter of 2026: the menu starts with the second quarter of 2027.
        onNodeWithText("in 2 weeks").assertExists()
        onNodeWithText("Q2 2027").performClick()
        onNodeWithTag("edit-deadline").assertTextContains("2027-06-30")
        onNodeWithTag("edit-save").performClick()
        assertEquals("File the tax return @home deadline:2027-06-30", storage.text.lines()[4])
    }

    // [utest->dsn~start-before-due~1]
    @Test
    fun theStartDateIsGivenAsADistanceBeforeTheDueDate() = runComposeUiTest {
        storage.text += "File the tax return @home\n"
        start()
        openTask("File the tax return")
        // Without a due date, a distance has nothing to count from.
        onNodeWithTag("edit-threshold").performTextReplacement("7d")
        onNodeWithText("Needs a due date").assertExists()
        onNodeWithTag("edit-save").assertIsNotEnabled()
        onNodeWithTag("edit-due").performTextReplacement("2026-11-30")
        onNodeWithText("Starts 2026-11-23").assertExists()
        // The distance follows the due date.
        onNodeWithTag("edit-due").performTextReplacement("2026-12-10")
        onNodeWithText("Starts 2026-12-03").assertExists()
        // For a date, the note gives the distance.
        onNodeWithTag("edit-threshold").performTextReplacement("2026-12-03")
        onNodeWithText("7 days before due").assertExists()
        // The context menu offers the distances.
        onNodeWithTag("edit-threshold").performMouseInput { rightClick() }
        onNodeWithText("3 days before").performClick()
        onNodeWithTag("edit-threshold").assertTextContains("3d")
        onNodeWithTag("edit-save").performClick()
        // The file gets the date.
        assertEquals("File the tax return @home due:2026-12-10 t:2026-12-07", storage.text.lines()[4])
    }

    // [utest->dsn~deadline~1]
    @Test
    fun aDeadlineStandsNextToTheDueDateAndIsNotMoved() = runComposeUiTest {
        storage.text += "File the tax return @home deadline:2026-11-30\n"
        start()
        onNodeWithText("deadline:", substring = true, useUnmergedTree = true).assertExists()
        // The task is due on its deadline and has no due date that the menu could take away.
        onNodeWithText("File the tax return").performMouseInput { rightClick() }
        onNodeWithTag("due-none").assertDoesNotExist()
        onNodeWithTag("due-2026-11-13").performClick()
        assertEquals("File the tax return @home deadline:2026-11-30 due:2026-11-13", storage.text.lines()[4])

        openTask("File the tax return")
        onNodeWithTag("edit-deadline").assertTextContains("2026-11-30")
        onNodeWithTag("edit-deadline").performTextReplacement("soon")
        onNodeWithTag("edit-save").assertIsNotEnabled()
        // The deadline may state a time.
        onNodeWithTag("edit-deadline").performTextReplacement("2026-12-04T12:00")
        onNodeWithTag("edit-save").performClick()
        assertEquals("File the tax return @home deadline:2026-12-04T12:00 due:2026-11-13", storage.text.lines()[4])
        onNodeWithText("2026-12-04T12:00", substring = true, useUnmergedTree = true).assertExists()

        // A deadline with an offset from UTC is shown as it counts on this device: that is another text than the one written.
        openTask("File the tax return")
        onNodeWithTag("edit-deadline").performTextReplacement("2026-12-04T12:00Z")
        onNodeWithTag("edit-save").performClick()
        assertEquals("File the tax return @home deadline:2026-12-04T12:00Z due:2026-11-13", storage.text.lines()[4])
        onNodeWithText(Task.localDeadline("2026-12-04T12:00Z")!!, substring = true, useUnmergedTree = true).assertExists()
        onNodeWithText("2026-12-04T12:00Z", substring = true, useUnmergedTree = true).assertDoesNotExist()
    }

    // [utest->dsn~due-chips~1]
    @Test
    fun theEditDialogOffersTheDaysOfTheMenuForTheDueDate() = runComposeUiTest {
        start()
        openTask("Post signs")
        onNodeWithTag("edit-due-2026-11-22").performScrollTo().performClick()
        onNodeWithTag("edit-due").assertTextContains("2026-11-22")
        onNodeWithTag("edit-due-2026-11-22").assertIsSelected()
        onNodeWithTag("edit-line").assertTextEquals("Post signs +GarageSale due:2026-11-22")
        // A second click on the chosen day takes the due date away again.
        onNodeWithTag("edit-due-2026-11-22").performClick()
        onNodeWithTag("edit-line").assertTextEquals("Post signs +GarageSale")
        onNodeWithTag("edit-due-2026-11-26").performClick()
        onNodeWithTag("edit-save").performClick()
        assertEquals("Post signs +GarageSale due:2026-11-26", storage.text.lines()[1])
    }

    // [utest->dsn~due-menu~1]
    @Test
    fun theMenuOffersEachDayOnce() {
        // 2026-11-12 is a Thursday.
        assertEquals(
            listOf("2026-11-12", "2026-11-13", "2026-11-15", "2026-11-22", "2026-11-26", "2026-12-12"),
            dueChoices(LocalDate(2026, 11, 12)).map { it.second.toString() },
        )
        // On that Thursday, three days from now are this weekend.
        assertEquals(listOf("today", "tomorrow", "this weekend", "next weekend", "in two weeks", "in a month"), dueChoices(LocalDate(2026, 11, 12)).map { it.first })
        // On a Sunday, this weekend is today, and on a Saturday, it is tomorrow.
        assertEquals(listOf("today", "tomorrow", "in three days", "next weekend", "in two weeks", "in a month"), dueChoices(LocalDate(2026, 11, 15)).map { it.first })
        assertEquals(listOf("today", "tomorrow", "in three days", "next weekend", "in two weeks", "in a month"), dueChoices(LocalDate(2026, 11, 14)).map { it.first })
        // The choices stand in the order of their days: on a Friday, the weekend comes before the third day, on a Monday after it.
        assertEquals(listOf("today", "tomorrow", "this weekend", "in three days"), dueChoices(LocalDate(2026, 11, 13)).map { it.first }.take(4))
        assertEquals(listOf("today", "tomorrow", "in three days", "this weekend"), dueChoices(LocalDate(2026, 11, 16)).map { it.first }.take(4))
        // The end of January has no day a month later.
        assertEquals(LocalDate(2027, 2, 28), dueChoices(LocalDate(2027, 1, 31)).last().second)
    }

    // [utest->dsn~list-step~1]
    @Test
    fun theArrowsOfATaskMoveItsLineAndGiveItThePriorityOfTheTaskItMeets() = runComposeUiTest {
        start()
        // The list shows: Thank Mom (A, due), Schedule pickup (B), Post signs.
        onAllNodesWithTag("task-up")[0].assertIsNotEnabled()
        onAllNodesWithTag("task-down")[2].assertIsNotEnabled()
        // At the border, the task takes the priority and stays below the task it met.
        onAllNodesWithTag("task-up")[2].performClick()
        assertEquals(listOf("(B) Schedule pickup +GarageSale @phone", "(B) Post signs +GarageSale", "(A) Thank Mom @phone due:2026-11-20"), storage.text.lines().take(3))
        // Within the priority, the lines change places.
        onAllNodesWithTag("task-up")[2].performClick()
        assertEquals(listOf("(B) Post signs +GarageSale", "(B) Schedule pickup +GarageSale @phone"), storage.text.lines().take(2))
        assertEquals("Move task up: Post signs", storage.changes.last())
        // In the next priority, the due date orders the tasks, so the one without due date cannot pass.
        onAllNodesWithTag("task-up")[1].performClick()
        assertEquals("(A) Post signs +GarageSale", storage.text.lines()[0])
        onAllNodesWithTag("task-up")[1].assertIsNotEnabled()
        onAllNodesWithTag("task-down")[1].performClick()
        assertEquals("(B) Post signs +GarageSale", storage.text.lines()[0])
    }

    /** Drags the task with the mouse to the upper or lower part of the card of another task, and holds it there. */
    private fun ComposeUiTest.dragTo(description: String, target: String, before: Boolean) {
        val from = onNodeWithText(description).fetchSemanticsNode().boundsInRoot
        val to = onNodeWithText(target).fetchSemanticsNode().boundsInRoot
        onNodeWithText(description).performMouseInput {
            moveTo(center)
            press()
            moveBy(Offset(-10f, 0f))
            moveBy(Offset(to.center.x - from.center.x, (if (before) to.top + 5 else to.bottom - 5) - from.center.y))
        }
        onNodeWithTag("task-dragged").assertExists()
    }

    // [utest->dsn~list-drag~1]
    @Test
    fun draggingATaskInTheListPutsItNextToAnotherOneWithThePriorityOfThatOne() = runComposeUiTest {
        storage.text += "Paint the fence\n"
        start()
        // The list shows: Thank Mom (A, due), Schedule pickup (B), Post signs, Paint the fence.
        dragTo("Paint the fence", "Schedule pickup", before = true)
        onNodeWithTag("drop-line").assertExists()
        onNodeWithTag("task-list").performMouseInput { release() }
        assertEquals(listOf("(B) Paint the fence", "(B) Schedule pickup +GarageSale @phone", "Post signs +GarageSale"), storage.text.lines().take(3))
        assertEquals("Move task: Paint the fence", storage.changes.last())
        onNodeWithTag("task-dragged").assertDoesNotExist()

        // Behind a task of the same priority: only the line moves, as it is.
        dragTo("Paint the fence", "Schedule pickup", before = false)
        onNodeWithTag("task-list").performMouseInput { release() }
        assertEquals(listOf("(B) Schedule pickup +GarageSale @phone", "(B) Paint the fence", "Post signs +GarageSale"), storage.text.lines().take(3))

        // A task that is due on another day cannot be passed within its priority: there is no place to drop.
        storage.text = "(A) Thank Mom @phone due:2026-11-20\n(A) Paint the fence\n"
        mainClock.advanceTimeBy(5_000)
        dragTo("Paint the fence", "Thank Mom", before = true)
        onNodeWithTag("drop-line").assertDoesNotExist()
        onNodeWithTag("task-list").performMouseInput { release() }
        assertEquals("(A) Thank Mom @phone due:2026-11-20\n(A) Paint the fence\n", storage.text)
    }

    // [utest->dsn~drag-cancel~1]
    @Test
    fun escCancelsADrag() = runComposeUiTest {
        storage.text += "Paint the fence\n"
        start()
        val before = storage.text
        dragTo("Paint the fence", "Schedule pickup", before = true)
        onNodeWithTag("main-screen").performKeyInput { pressKey(Key.Escape) }
        onNodeWithTag("task-dragged").assertDoesNotExist()
        onNodeWithTag("drop-line").assertDoesNotExist()
        onNodeWithTag("task-list").performMouseInput { release() }
        assertEquals(before, storage.text)
    }

    // [utest->dsn~drag-scroll~1]
    @Test
    fun theListScrollsWhileATaskIsHeldAtItsEdge() = runComposeUiTest {
        storage.text = (1..40).joinToString("") { "Task $it\n" }
        start()
        onNodeWithText("Task 40").assertDoesNotExist()
        val list = onNodeWithTag("task-list").fetchSemanticsNode().boundsInRoot
        val card = onNodeWithText("Task 1").fetchSemanticsNode().boundsInRoot
        onNodeWithText("Task 1").performMouseInput {
            moveTo(center)
            press()
            moveBy(Offset(-10f, 0f))
            moveBy(Offset(0f, list.bottom - 5 - card.center.y))
        }
        // Held at the lower edge, the list scrolls to its end; the dragged task has left the window and is dropped all the same.
        mainClock.advanceTimeBy(6_000)
        onNodeWithText("Task 40").assertExists()
        onNodeWithTag("task-list").performMouseInput { release() }
        assertEquals(listOf("Task 39", "Task 40", "Task 1"), storage.text.trim().lines().takeLast(3))

    }

    // [utest->dsn~drag-scroll~1]
    @Test
    fun theListScrollsAlsoWhileATaskIsHeldWithTheFinger() = runComposeUiTest {
        storage.text = (1..40).joinToString("") { "Task $it\n" }
        start()
        val list = onNodeWithTag("task-list").fetchSemanticsNode().boundsInRoot
        val card = onNodeWithText("Task 1").fetchSemanticsNode().boundsInRoot
        // The finger takes the task after a long press.
        onNodeWithText("Task 1").performTouchInput {
            down(center)
            advanceEventTime(1_000)
            moveBy(Offset(0f, 20f))
            moveBy(Offset(0f, list.bottom - 5 - card.center.y - 20))
        }
        onNodeWithTag("task-dragged").assertExists()
        mainClock.advanceTimeBy(6_000)
        onNodeWithText("Task 40").assertExists()
        onNodeWithTag("task-list").performTouchInput { up() }
        assertEquals(listOf("Task 39", "Task 40", "Task 1"), storage.text.trim().lines().takeLast(3))
    }

    // [utest->dsn~main-screen~1]
    @Test
    fun theFloatingButtonsGiveWayWhileTheListScrollsDown() = runDesktopComposeUiTest(width = 412, height = 760) {
        storage.text = (1..40).joinToString("") { "Task $it\n" }
        start()
        onNodeWithTag("task-list").performTouchInput { swipeUp() }
        onNodeWithTag("new-task").assertDoesNotExist()
        onNodeWithTag("task-list").performTouchInput { swipeDown() }
        onNodeWithTag("new-task").assertExists()
    }

    // [utest->dsn~drag-scroll~1]
    @Test
    fun theBoardScrollsSidewaysWhileACardIsHeldAtItsEdge() = runComposeUiTest {
        storage.text = "(A) Alpha\n(B) Beta\n(C) Gamma\n(D) Delta\n(E) Epsilon\n(F) Zeta\nEta\n"
        start()
        onNodeWithTag("board-switch").performClick()
        val board = onNodeWithTag("board").fetchSemanticsNode().boundsInRoot
        val card = onNodeWithText("Alpha").fetchSemanticsNode().boundsInRoot
        onNodeWithText("Alpha").performMouseInput {
            moveTo(center)
            press()
            moveBy(Offset(10f, 0f))
            moveBy(Offset(board.right - 30 - card.center.x, 0f))
        }
        // Held at the right edge, the board scrolls to its last column, which takes the card.
        mainClock.advanceTimeBy(8_000)
        onNodeWithTag("board").performMouseInput { release() }
        assertEquals(listOf("Eta", "Alpha"), storage.text.trim().lines().takeLast(2))
        assertEquals("Move task to No priority: Alpha", storage.changes.last())
    }

    // [utest->dsn~board-drag-position~1]
    @Test
    fun draggingACardOntoAnotherCardOfTheBoardPutsItThere() = runComposeUiTest {
        storage.text += "(B) Paint the fence\n(A) Mow the lawn\n"
        start()
        onNodeWithTag("board-switch").performClick()
        // Column A holds Thank Mom and Mow the lawn, column B Schedule pickup and Paint the fence.
        dragTo("Paint the fence", "Schedule pickup", before = true)
        onNodeWithTag("drop-line").assertExists()
        onNodeWithTag("board").performMouseInput { release() }
        assertEquals(listOf("(B) Paint the fence", "(B) Schedule pickup +GarageSale @phone"), storage.text.lines().take(2))
        assertEquals("Move task: Paint the fence", storage.changes.last())

        // To a place in another column, which gives the task its priority.
        dragTo("Mow the lawn", "Paint the fence", before = false)
        onNodeWithTag("drop-line").assertExists()
        onNodeWithTag("board").performMouseInput { release() }
        assertEquals(listOf("(B) Paint the fence", "(B) Mow the lawn", "(B) Schedule pickup +GarageSale @phone"), storage.text.lines().take(3))
        assertEquals("Move task to B: Mow the lawn", storage.changes.last())

        // In a board by project, a card that changes its column keeps its priority: it has no place next to a card of another priority.
        onNodeWithTag("group-PROJECT").performClick()
        dragTo("Thank Mom", "Schedule pickup", before = true)
        onNodeWithTag("drop-line").assertDoesNotExist()
        onNodeWithTag("board").performMouseInput { release() }
        assertEquals("(A) Thank Mom +GarageSale @phone due:2026-11-20", storage.text.lines()[4])
    }

    // [utest->dsn~task-operations~1]
    @Test
    fun completingWritesNoDateByDefault() = runComposeUiTest {
        start()
        onAllNodesWithTag("task-done")[0].performClick()
        assertEquals("x Thank Mom @phone due:2026-11-20 pri:A", storage.text.lines()[2])
        onAllNodesWithTag("task").assertCountEquals(2)
    }

    // [utest->dsn~undo-completion~1]
    @Test
    fun undoTakesTheCompletionBackAndLeavesTheFileAsItWas() = runComposeUiTest {
        // The order of the second line is not the one that the application writes.
        val text = "Post signs\n(A) due:2026-11-10 Water plants rec:1w @home\n"
        storage.text = text
        start()
        onAllNodesWithTag("task-done")[0].performClick()
        assertEquals(3, storage.text.trim().lines().size)
        onNodeWithText("Undo").performClick()
        assertEquals(text, storage.text)
        onNodeWithText("Undo").assertDoesNotExist()
    }

    // [utest->dsn~undo-completion~1]
    @Test
    fun undoIsOfferedForSomeSecondsAndForTheLastCompletionOnly() = runComposeUiTest {
        storage.text = "(A) Thank Mom\n(B) Post signs\n"
        start()
        onAllNodesWithTag("task-done")[0].performClick()
        onNodeWithText("Done: Thank Mom").assertExists()
        onAllNodesWithTag("task-done")[0].performClick()
        onNodeWithText("Done: Thank Mom").assertDoesNotExist()
        onNodeWithText("Done: Post signs").assertExists()
        mainClock.advanceTimeBy(11_000)
        onNodeWithText("Undo").assertDoesNotExist()
    }

    // [utest->dsn~undo-completion~1]
    @Test
    fun undoKeepsWhatAnotherProgramChangedSince() {
        storage.text = "Thank Mom\nPost signs\n"
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        controller.load()
        controller.toggle(controller.file.entries[0])
        val first = controller.completion!!
        storage.text = "Buy milk\nx Thank Mom\nPost signs\n"
        controller.load()
        controller.undo(first)
        assertEquals("Buy milk\nThank Mom\nPost signs\n", storage.text)

        controller.undo(first)
        assertEquals("The task was changed since. Nothing was undone.", controller.error)
        assertEquals("Buy milk\nThank Mom\nPost signs\n", storage.text)
    }

    // [utest->dsn~undo-completion~1]
    @Test
    fun undoLetsTheClockRunOnUnlessAnotherOneWasStarted() {
        val running = "Thank Mom started:2026-11-12T09:00\nPost signs\n"
        storage.text = running
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { 9 * 60 + 20 })
        controller.load()
        controller.toggle(controller.file.entries[0])
        assertEquals("2026-11-12 09:00-09:20 Thank Mom\n", storage.companions["timelog.txt"])
        controller.undo(controller.completion!!)
        assertEquals(running, storage.text)
        assertEquals("", storage.companions["timelog.txt"])

        controller.toggle(controller.file.entries[0])
        val completion = controller.completion!!
        controller.start(controller.file.entries[1])
        controller.undo(completion)
        assertEquals("Thank Mom spent:20m\nPost signs started:2026-11-12T09:20\n", storage.text)
        assertEquals("2026-11-12 09:00-09:20 Thank Mom\n", storage.companions["timelog.txt"])
    }

    // [utest->dsn~task-operations~1]
    @Test
    fun addingAndCompletingWriteDatesWhenSwitchedOn() = runComposeUiTest {
        start(Settings(writeDates = true))
        addTask("Buy milk")
        assertEquals("2026-11-12 Buy milk", storage.text.trim().lines().last())
        onAllNodesWithTag("task-done")[0].performClick()
        assertEquals("x 2026-11-12 Thank Mom @phone due:2026-11-20 pri:A", storage.text.lines()[2])
    }

    // [utest->dsn~edit-dialog~1]
    @Test
    fun theDialogShowsTheDescriptionWithoutMetadataAndTheResultingLine() = runComposeUiTest {
        start()
        openTask("Thank Mom")
        onNodeWithTag("edit-description").assertTextEquals("Description", "Thank Mom")
        onNodeWithTag("edit-line").assertTextEquals("(A) Thank Mom @phone due:2026-11-20")

        onNodeWithTag("edit-description").performTextReplacement("Thank Mom for the meatballs")
        onNodeWithTag("edit-priority-B").performClick()
        onNodeWithTag("edit-project-suggest-Family").performClick()
        onNodeWithTag("edit-line").assertTextEquals("(B) Thank Mom for the meatballs +Family @phone due:2026-11-20")

        onNodeWithTag("edit-save").performClick()
        assertEquals("(B) Thank Mom for the meatballs +Family @phone due:2026-11-20", storage.text.lines()[2])
        onNodeWithTag("edit-dialog").assertDoesNotExist()
    }

    // [utest->dsn~edit-dialog~1]
    @Test
    fun savingWithoutChangeLeavesTheFileUntouched() = runComposeUiTest {
        storage.text = "Call  +Family Mom   @phone\n"
        start()
        openTask("Call Mom")
        onNodeWithTag("edit-save").performClick()
        assertEquals("Call  +Family Mom   @phone\n", storage.text)
    }

    // [utest->dsn~edit-dialog~1]
    @Test
    fun anInvalidDateBlocksSaving() = runComposeUiTest {
        start()
        openTask("Post signs")
        onNodeWithTag("edit-due").performTextInput("tomorrow")
        onNodeWithTag("edit-save").assertIsNotEnabled()
        onNodeWithTag("edit-due").performTextReplacement("2026-11-30")
        onNodeWithTag("edit-save").performClick()
        assertEquals("Post signs +GarageSale due:2026-11-30", storage.text.lines()[1])
    }

    // [utest->dsn~duration~1]
    @Test
    fun theDialogSetsTheDurationAndRejectsWhatIsNone() = runComposeUiTest {
        start()
        openTask("Post signs")
        onNodeWithTag("edit-duration").performTextInput("long")
        onNodeWithTag("edit-save").assertIsNotEnabled()
        onNodeWithTag("edit-duration").performTextReplacement("1h30m")
        onNodeWithTag("edit-save").performClick()
        assertEquals("Post signs +GarageSale dur:1h30m", storage.text.lines()[1])
    }

    // [utest->dsn~edit-line~1]
    @Test
    fun theLineOfTheDialogIsEditedAsTextAndTheFieldsFollow() = runComposeUiTest {
        start()
        openTask("Post signs")
        onNodeWithTag("edit-line").performScrollTo().performTextReplacement("(B) Post the signs at the corner +GarageSale @errands due:2026-11-20 dur:45m custom:kept")
        onNodeWithTag("edit-description").assertTextContains("Post the signs at the corner")
        onNodeWithTag("edit-due").assertTextContains("2026-11-20")
        onNodeWithTag("edit-duration").assertTextContains("45m")
        onNodeWithTag("edit-context-errands").assertExists()
        // A field that is edited afterwards changes the line that was typed.
        onNodeWithTag("edit-duration").performTextReplacement("1h")
        onNodeWithTag("edit-line").assertTextEquals("(B) Post the signs at the corner +GarageSale @errands due:2026-11-20 dur:1h custom:kept")
        // What is no date keeps the task from being saved, as in the field.
        onNodeWithTag("edit-line").performTextReplacement("Post signs due:soon")
        onNodeWithTag("edit-save").assertIsNotEnabled()
        onNodeWithTag("edit-line").performTextReplacement("(B) Post the signs +GarageSale custom:kept")
        onNodeWithTag("edit-save").performClick()
        assertEquals("(B) Post the signs +GarageSale custom:kept", storage.text.lines()[1])
    }

    // [utest->dsn~edit-line-links~1]
    @Test
    fun theTagOfOutlookInTheLineOfTheDialogOpensTheItem() = runComposeUiTest {
        storage.text = "ol:${Outlook.tag("00000000A1B2C3D4")} Answer the invitation\n"
        val before = storage.text
        val outlook = FakeOutlook()
        var failing = false
        val bridge = object : OutlookBridge by outlook {
            override fun open(entryId: String) = if (failing) error("ankd is missing") else outlook.open(entryId)
        }
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) }, outlook = bridge)
        setContent { App(controller, "todo.txt") }
        openTask("Answer the invitation")
        val line = onNodeWithTag("edit-line").performScrollTo()
        val onTag = Offset(40f, 8f)

        onNodeWithTag("edit-line-tooltip").assertDoesNotExist()
        line.performMouseInput { moveTo(onTag) }
        waitForIdle()
        onNodeWithTag("edit-line-tooltip").assertExists()
        line.performMouseInput { click(onTag) }
        assertEquals(listOf("00000000A1B2C3D4"), outlook.opened)
        // The dialog stays open, and nothing is written.
        onNodeWithTag("edit-dialog").assertExists()
        assertEquals(before, storage.text)

        // Beside the tag, a click only places the cursor; dragging selects; the right button and a finger open nothing.
        line.performMouseInput { click(Offset(width - 4f, 8f)) }
        line.performMouseInput {
            moveTo(onTag)
            press()
            moveBy(Offset(60f, 0f))
            release()
        }
        line.performMouseInput { rightClick(onTag) }
        line.performMouseInput { exit() }
        line.performTouchInput { click(onTag) }
        assertEquals(1, outlook.opened.size)

        failing = true
        onNodeWithTag("edit-line-message").assertDoesNotExist()
        line.performMouseInput { click(onTag) }
        onNodeWithTag("edit-line-message").assertTextContains("ankd is missing", substring = true)

        // The line is still edited as text.
        line.performTextReplacement("Answer the letter")
        onNodeWithTag("edit-description").assertTextContains("Answer the letter")
    }

    // [utest->dsn~edit-line-links~1]
    @Test
    fun theSecondRowOfALongTagOfOutlookOpensTheItemAsWell() = runDesktopComposeUiTest(width = 1280, height = 720) {
        val entryId = "00000000A1B2C3D4E5F60718293A4B5C6D7E8F900700F1E2D3C4B5A69788A1B2C3D4E5F60718293A4B5C6D7E8F900700F1E2D3C4B5A69788"
        storage.text = "Answer the invitation #outlook due:2026-11-12 ol:${Outlook.tag(entryId)}\n"
        val outlook = FakeOutlook()
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) }, outlook = outlook)
        setContent { App(controller, "todo.txt") }
        openTask("Answer the invitation")
        onNodeWithTag("edit-delete").performScrollTo()
        onNodeWithTag("edit-line").performMouseInput { moveTo(Offset(40f, height - 8f)) }
        waitForIdle()
        onNodeWithTag("edit-line-tooltip").assertExists()
        onNodeWithTag("edit-line").performMouseInput { click(Offset(40f, height - 8f)) }
        assertEquals(listOf(entryId), outlook.opened)
    }

    // [utest->dsn~edit-line-links~1]
    @Test
    fun theOtherLinksInTheLineOfTheDialogOpenAsWell() = runDesktopComposeUiTest(width = 1280, height = 720) {
        val opened = mutableListOf<String>()
        val links = object : UriHandler {
            override fun openUri(uri: String) {
                opened += uri
            }
        }
        storage.text = "Call\n"
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { CompositionLocalProvider(LocalUriHandler provides links) { App(controller, "todo.txt") } }
        openTask("Call")
        val page = "onenote:https://d.docs.live.net/01/Work.one#Review&page-id={666AC41B-1C96-448D-AF38-3DEF10279206}&end"
        for ((link, uri, hint) in listOf(
            Triple(page, page, "Open the page in OneNote"),
            Triple("cs:jabref/fix-npe", "contextswitcher://switch/jabref/fix-npe", "Switch to the task in ContextSwitcher"),
            Triple("https://example.org/a", "https://example.org/a", "Open the page in the browser"),
            Triple("[Post](https://example.org/b)", "https://example.org/b", "Open the page in the browser"),
            Triple("anchor://file/1", "anchor://file/1", "Open the link"),
        )) {
            // At the start of the line, where its place is known.
            onNodeWithTag("edit-line").performScrollTo().performTextReplacement("$link Call")
            onNodeWithTag("edit-line").performMouseInput { moveTo(Offset(40f, 8f)) }
            waitForIdle()
            onNodeWithText(hint).assertExists()
            onNodeWithTag("edit-line").performMouseInput { click(Offset(40f, 8f)) }
            assertEquals(uri, opened.last())
            onNodeWithTag("edit-line").performMouseInput { moveTo(Offset(700f, 8f)) }
        }
        assertEquals(5, opened.size)
        // Without a program that opens it, the tag of Outlook is text.
        onNodeWithTag("edit-line").performTextReplacement("ol:${Outlook.tag("00000000A1B2C3D4")} Call")
        onNodeWithTag("edit-line").performMouseInput { click(Offset(40f, 8f)) }
        onNodeWithTag("edit-line-tooltip").assertDoesNotExist()
        assertEquals(5, opened.size)
        // The path and the TODO of LaTeX are handled by the application, which cannot open them here.
        onNodeWithTag("edit-line").performTextReplacement("/home/me/notes Call")
        onNodeWithTag("edit-line").performMouseInput { click(Offset(40f, 8f)) }
        onNodeWithTag("edit-line-message").assertTextEquals("Not opened: /home/me/notes")
        onNodeWithTag("edit-line").performTextReplacement("tex:0123456789 Call")
        onNodeWithTag("edit-line").performMouseInput { moveTo(Offset(40f, 8f)) }
        waitForIdle()
        onNodeWithText("Open the TODO in its document").assertExists()
        assertEquals(5, opened.size)
    }

    // [utest->dsn~travel-time~1]
    @Test
    fun theDialogSetsTheTravelTime() = runComposeUiTest {
        start()
        openTask("Post signs")
        onNodeWithTag("edit-travel").performScrollTo().performTextInput("far")
        onNodeWithTag("edit-save").assertIsNotEnabled()
        onNodeWithTag("edit-travel").performScrollTo().performTextReplacement("30m")
        onNodeWithTag("edit-save").performClick()
        assertEquals("Post signs +GarageSale tt:30m", storage.text.lines()[1])
    }

    // [utest->dsn~time-spent~1]
    @Test
    fun theDialogSetsTheTimeSpent() = runComposeUiTest {
        start()
        openTask("Post signs")
        onNodeWithTag("edit-spent").performScrollTo().performTextInput("long")
        onNodeWithTag("edit-save").assertIsNotEnabled()
        onNodeWithTag("edit-spent").performScrollTo().performTextReplacement("1h30m")
        onNodeWithTag("edit-save").performClick()
        assertEquals("Post signs +GarageSale spent:1h30m", storage.text.lines()[1])
    }

    // [utest->dsn~watch-agenda~1]
    @Test
    fun theAgendaNamesTheOpenTasksByWhichTheyAreCompleted() {
        storage.companions["calendar.txt"] = """
            2026-11-12 w46 Thu  08:00-09:00 Post signs +GarageSale. 09:00-09:45 Schedule pickup +GarageSale @phone. 12:00-12:30 A task that is gone
            2026-11-13 w46 Fri  09:00-10:00 Thank Mom @phone
        """.trimIndent() + "\n"
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { 9 * 60 + 30 })
        assertEquals(
            listOf(
                AgendaLine(day = LocalDate(2026, 11, 12)),
                AgendaLine(text = "Schedule pickup", times = "09:00-09:45", name = "Schedule pickup +GarageSale @phone"),
                AgendaLine(text = "A task that is gone", times = "12:00-12:30"),
                AgendaLine(day = LocalDate(2026, 11, 13)),
                AgendaLine(text = "Thank Mom", times = "09:00-10:00", name = "Thank Mom @phone"),
            ),
            controller.agenda,
        )
        controller.entryNamed("Schedule pickup +GarageSale @phone")?.let(controller::toggle)
        assertEquals(true, storage.text.lines().first().let { it.startsWith("x ") && "Schedule pickup" in it })
        // A second request for the same task finds none, so that it does not reopen the task.
        assertEquals(null, controller.entryNamed("Schedule pickup +GarageSale @phone"))
        // Without a block ahead, the agenda is the list of the open tasks.
        storage.companions.remove("calendar.txt")
        val unplanned = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        assertEquals(listOf("Thank Mom" to "Thank Mom @phone", "Post signs" to "Post signs +GarageSale"), unplanned.agenda.map { it.text to it.name })
    }

    // [utest->dsn~time-spent~1]
    @Test
    fun aBlockOfTodayAddsItsLengthToTheTimeSpentOnItsTask() = runComposeUiTest {
        storage.companions["calendar.txt"] = """
            2026-11-12 w46 Thu  09:00-09:45 Schedule pickup +GarageSale @phone. 10:00-11:30 Post signs +GarageSale. 12:00-12:30 A task that is gone
            2026-11-13 w46 Fri  09:00-10:00 Thank Mom @phone
        """.trimIndent() + "\n"
        start()
        onNodeWithTag("agenda-switch").performClick()
        // Only the blocks of today whose task is there offer it.
        onAllNodesWithTag("agenda-worked").assertCountEquals(2)
        onAllNodesWithTag("agenda-worked")[0].assertTextEquals("+45m spent")
        onAllNodesWithTag("agenda-worked")[1].assertTextEquals("+1h30m spent").performClick()
        assertEquals("Post signs +GarageSale spent:1h30m", storage.text.lines()[1])
        // A block is counted once.
        onAllNodesWithTag("agenda-worked").assertCountEquals(1)
        onNodeWithTag("agenda-worked").performClick()
        assertEquals(true, storage.text.lines().any { "Schedule pickup" in it && it.endsWith("spent:45m") })
        onAllNodesWithTag("agenda-worked").assertCountEquals(0)
    }

    // [utest->dsn~due-time~1]
    @Test
    fun theDialogSetsTheTimeByWhichATaskIsDue() = runComposeUiTest {
        start()
        openTask("Post signs")
        onNodeWithTag("edit-due").performTextInput("2026-11-16")
        onNodeWithTag("edit-by").performTextInput("2 pm")
        onNodeWithTag("edit-save").assertIsNotEnabled()
        onNodeWithTag("edit-by").performScrollTo().performTextReplacement("14:00")
        onNodeWithTag("edit-save").performClick()
        assertEquals("Post signs +GarageSale due:2026-11-16 dueby:14:00", storage.text.lines()[1])
    }

    // [utest->dsn~edit-dialog~1]
    @Test
    fun deletesATaskFromTheDialog() = runComposeUiTest {
        start()
        openTask("Post signs")
        onNodeWithTag("edit-delete").performScrollTo().performClick()
        assertEquals(3, storage.text.trim().lines().size)
        onNodeWithText("Post signs").assertDoesNotExist()
    }

    // [utest->dsn~edit-dialog~1]
    @Test
    fun theNewTaskButtonOpensAnEmptyDialog() = runComposeUiTest {
        start()
        onNodeWithTag("new-task").performClick()
        onNodeWithTag("edit-save").assertIsNotEnabled()
        onNodeWithTag("edit-description").performTextInput("Water plants")
        onNodeWithTag("edit-context-add").performTextInput("home ")
        onNodeWithTag("edit-save").performClick()
        assertEquals("Water plants @home", storage.text.trim().lines().last())
    }

    // [utest->dsn~view-remembered~1]
    // [utest->dsn~settings-file~1]
    @Test
    fun theViewAndItsGroupsAreThereAgainAfterARestart() = runComposeUiTest {
        var saved = Settings(view = "BOARD", boardGroup = "PROJECT", listGroup = "CONTEXT")
        val controller = TodoController(saved, { storage }, saveSettings = { saved = it }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }
        onNodeWithTag("board-switch").assertIsSelected()
        onNodeWithTag("group-PROJECT").assertIsSelected()

        onNodeWithTag("list-switch").performClick()
        onNodeWithTag("group-CONTEXT").assertIsSelected().performClick()
        onNodeWithTag("overview-switch").performClick()
        onNodeWithTag("group-HASHTAG").performClick()
        assertEquals(Settings(view = "OVERVIEW", boardGroup = "PROJECT", listGroup = "", overviewGroup = "HASHTAG"), saved)
        assertEquals(saved, Settings.fromProperties(saved.toProperties()))
        // A settings file of an earlier version, or one with a name that this version does not know, gives the list.
        assertEquals(Settings(), Settings.fromProperties(emptyMap()))
        assertEquals(View.LIST, TodoController(Settings(view = "TIMELINE"), { storage }, today = { LocalDate(2026, 11, 12) }).view)
    }

    // [utest->dsn~view-options~1]
    @Test
    fun aListWithoutGroupsSaysHowItIsOrdered() = runComposeUiTest {
        start()
        onNodeWithTag("group-none").assertTextEquals(NO_GROUPS)
        onNodeWithTag("group-PROJECT").performClick()
        onNodeWithTag("group-none").assertDoesNotExist()
        onNodeWithTag("group-PROJECT").performClick()
        onNodeWithTag("group-none").assertExists()
        // The board always has columns.
        onNodeWithTag("board-switch").performClick()
        onNodeWithTag("group-none").assertDoesNotExist()
    }

    // [utest->dsn~edit-dialog~1]
    @Test
    fun theCalendarOfADateStartsItsWeeksOnMonday() = runComposeUiTest {
        // The weeks of the United States start on Sunday.
        val locale = java.util.Locale.getDefault()
        java.util.Locale.setDefault(java.util.Locale.US)
        try {
            start()
            onNodeWithTag("new-task").performClick()
            onNodeWithContentDescription("Choose Due date").performClick()
            val monday = onNodeWithContentDescription("Monday", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.left
            val sunday = onNodeWithContentDescription("Sunday", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.left
            assertTrue(monday < sunday)
        } finally {
            java.util.Locale.setDefault(locale)
        }
    }

    // [utest->dsn~task-alarm~1]
    @Test
    fun theAlarmOfATaskIsOfferedNextToItsFixedTimeAndWrittenAsATag() = runComposeUiTest {
        storage.text = "Dentist due:2026-11-13\n"
        start()
        openTask("Dentist")
        onNodeWithTag("edit-alarm").assertDoesNotExist()
        onNodeWithTag("edit-at").performTextInput("14:00")
        onNodeWithTag("edit-alarm").assertIsOff().performClick()
        onNodeWithTag("edit-save").performClick()
        assertEquals("Dentist due:2026-11-13 at:14:00 alarm:on", storage.text.lines()[0])

        // Without a time, the box stays as long as it is checked.
        openTask("Dentist")
        onNodeWithTag("edit-at").performTextClearance()
        onNodeWithTag("edit-alarm").assertIsOn().performClick()
        onNodeWithTag("edit-alarm").assertDoesNotExist()
        onNodeWithTag("edit-save").performClick()
        assertEquals("Dentist due:2026-11-13", storage.text.lines()[0])
    }

    // [utest->dsn~edit-pickers~1]
    @Test
    fun aTimeAndADurationOfTheDialogAreChosenInADialogOfTheirOwn() = runComposeUiTest {
        start()
        onNodeWithTag("new-task").performClick()

        // The clock face starts at noon and is left with the time it shows.
        onNodeWithContentDescription("Choose Due time").performClick()
        onNodeWithText("OK").performClick()
        onNodeWithTag("edit-by").assertTextContains("12:00")
        onNodeWithTag("edit-at").performTextInput("9:30")
        onNodeWithContentDescription("Choose Fixed time").performClick()
        onNodeWithText("OK").performClick()
        onNodeWithTag("edit-at").assertTextContains("09:30")
        onNodeWithContentDescription("Choose Fixed time").performClick()
        onNodeWithText("No time").performClick()
        onNodeWithTag("edit-at").assertTextEquals("Fixed time", "")

        // The wheels start at half an hour, as planning does for a task without duration, or at the duration of the field.
        onNodeWithContentDescription("Choose Duration").performClick()
        onNodeWithTag("duration-picker").assertExists()
        onNodeWithText("OK").performClick()
        onNodeWithTag("edit-duration").assertTextContains("30m")
        onNodeWithTag("edit-travel").performTextInput("1h17m")
        onNodeWithContentDescription("Choose Travel time").performClick()
        onNodeWithText("OK").performClick()
        // The wheels have steps of five minutes.
        onNodeWithTag("edit-travel").assertTextContains("1h15m")
        // One notch of a mouse wheel moves a wheel by one item.
        onNodeWithContentDescription("Choose Travel time").performClick()
        onNodeWithTag("duration-hours").performMouseInput { moveTo(center); scroll(1f) }
        onNodeWithTag("duration-minutes").performMouseInput { moveTo(center); scroll(-1f) }
        onNodeWithText("OK").performClick()
        onNodeWithTag("edit-travel").assertTextContains("2h10m")
        onNodeWithContentDescription("Choose Travel time").performClick()
        onNodeWithText("No duration").performClick()
        onNodeWithTag("edit-travel").assertTextEquals("Travel time", "")

        // The wheels of the recurrence start at one week, or at the recurrence of the field.
        onNodeWithContentDescription("Choose Recurrence").performClick()
        onNodeWithTag("recurrence-picker").assertExists()
        onNodeWithTag("recurrence-from-the completion").assertIsSelected()
        onNodeWithText("OK").performClick()
        onNodeWithTag("edit-recurrence").assertTextContains("1w")
        onNodeWithTag("edit-recurrence").performTextReplacement("2m")
        onNodeWithContentDescription("Choose Recurrence").performClick()
        onNodeWithText("months").assertExists()
        onNodeWithTag("recurrence-from-the due date").performClick()
        onNodeWithText("OK").performClick()
        onNodeWithTag("edit-recurrence").assertTextContains("+2m")
        onNodeWithContentDescription("Choose Recurrence").performClick()
        onNodeWithTag("recurrence-from-the due date").assertIsSelected()
        onNodeWithTag("recurrence-amount").performMouseInput { moveTo(center); scroll(1f) }
        onNodeWithText("OK").performClick()
        onNodeWithTag("edit-recurrence").assertTextContains("+3m")
        onNodeWithContentDescription("Choose Recurrence").performClick()
        onNodeWithText("No recurrence").performClick()
        onNodeWithTag("edit-recurrence").assertTextEquals("Recurrence", "")

        // The calendar of the deadline takes the due date with one click, once the task has one.
        onNodeWithContentDescription("Choose Deadline").performClick()
        onNodeWithText("Use due date").assertDoesNotExist()
        onNodeWithText("No date").performClick()
        onNodeWithTag("edit-due").performTextInput("2026-11-20")
        onNodeWithContentDescription("Choose Deadline").performClick()
        onNodeWithText("Use due date").performClick()
        onNodeWithTag("edit-deadline").assertTextContains("2026-11-20")
    }

    // [utest->dsn~edit-dialog~1]
    // [utest->dsn~edit-resize~1]
    @Test
    fun theDialogHasAHeadingAllKnownNamesAndAWidthThatIsDraggedAndKept() = runComposeUiTest {
        storage.text += (1..12).joinToString("") { "Sort the box +Box$it\n" }
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }

        onNodeWithTag("new-task").performClick()
        onNodeWithTag("edit-heading").assertTextEquals("New task")
        // More names than a row or two hold: the others are behind More.
        onNodeWithTag("edit-project-suggest-Box12").assertDoesNotExist()
        onNodeWithTag("edit-project-more").performScrollTo().performClick()
        onNodeWithTag("edit-project-suggest-Box12").assertExists()

        fun width() = onNodeWithTag("edit-dialog").fetchSemanticsNode().size.width
        val wide = width()
        onNodeWithTag("edit-resize").performMouseInput {
            moveTo(center)
            press()
            moveBy(Offset(-100f, 0f))
            release()
        }
        // The dialog stays in the middle, so it loses the way of the pointer on both sides.
        val narrow = width()
        assertTrue(narrow < wide - 100, "$narrow < $wide - 100")
        assertEquals(true, controller.settings.editWidth < 760)
        onNodeWithTag("edit-cancel").performClick()

        openTask("Post signs")
        onNodeWithTag("edit-heading").assertTextEquals("Edit task")
        assertEquals(narrow, width())
    }

    // [utest->dsn~restart-to-update~1]
    @Test
    fun anUpdateThatWaitsIsOfferedInTheTopBar() = runComposeUiTest {
        var update by mutableStateOf<(() -> Unit)?>(null)
        var restarted = false
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt", update = update) }
        onNodeWithTag("restart-to-update").assertDoesNotExist()

        update = { restarted = true }
        onNodeWithTag("restart-to-update").assertTextEquals("Restart to update").performClick()
        assertEquals(true, restarted)
    }

    // [utest->dsn~whats-new~1]
    @Test
    fun theButtonOfAnUpdateShowsWhatIsNewBeforeItRestarts() = runComposeUiTest {
        var restarted = false
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 25) })
        setContent { App(controller, "todo.txt", update = { restarted = true }, updateNews = listOf("Added" to "A *new* feature.")) }
        onNodeWithTag("restart-to-update").assertTextEquals("Restart to update (1)").performClick()
        onNodeWithTag("whats-new-title").assertTextEquals("What's new: 1 change")
        onNodeWithText("• A new feature.").assertExists()
        onNodeWithTag("whats-new-later").performClick()
        onNodeWithTag("whats-new-dialog").assertDoesNotExist()
        assertEquals(false, restarted)

        onNodeWithTag("restart-to-update").performClick()
        onNodeWithTag("whats-new-restart").performClick()
        assertEquals(true, restarted)
    }

    // [utest->dsn~android-update~1]
    @Test
    fun theButtonOfAnUpdateSaysWhatItDoes() = runComposeUiTest {
        var label by mutableStateOf("Update")
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 22) })
        setContent { App(controller, "todo.txt", update = {}, updateLabel = label) }
        onNodeWithTag("restart-to-update").assertTextEquals("Update")
        label = "Downloading update"
        onNodeWithTag("restart-to-update").assertTextEquals("Downloading update")
    }

    // [utest->dsn~templates~1]
    @Test
    fun theTasksOfATemplateAreAddedTogetherWithTheirDueDateAndNotes() = runComposeUiTest {
        storage.text = ""
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }

        // Without task-templates.md, the dialog says where the templates are kept, and Cancel adds nothing.
        onNodeWithTag("new-from-template").performClick()
        onNodeWithTag("template-empty").assertExists()
        onNodeWithTag("template-add").assertIsNotEnabled()
        onNodeWithTag("template-cancel").performClick()
        onNodeWithTag("template-dialog").assertDoesNotExist()

        storage.companions["task-templates.md"] = "# Swimming\nPack the bag +swim\n  - [ ] towel\nBuy a ticket +swim due:2026-01-01\n# Trip\nBook the train\n"
        onNodeWithTag("new-from-template").performClick()
        onNodeWithTag("template-add").assertIsNotEnabled()
        onNodeWithTag("template-0").performClick()
        onNodeWithTag("template-due").performTextInput("2026-11-20")
        onNodeWithTag("template-by").performTextInput("9:30")
        onNodeWithTag("template-add").performClick()
        onNodeWithTag("template-dialog").assertDoesNotExist()

        val note = Regex("Pack the bag \\+swim due:2026-11-20 dueby:9:30 note:(\\w+\\.md)").find(storage.text)!!.groupValues[1]
        assertTrue("Buy a ticket +swim due:2026-11-20 dueby:9:30" in storage.text, storage.text)
        assertFalse("Book the train" in storage.text)
        assertEquals("- [ ] towel\n", storage.companions["notes/$note"])
        assertEquals("Add template: Swimming", storage.changes.last())
    }

    // [utest->dsn~templates-file~1]
    @Test
    fun theDialogOfTheTemplatesCreatesTemplatesTxtAndOpensItWhereThePlatformCan() = runComposeUiTest {
        storage.text = ""
        val opened = mutableListOf<String>()
        val controller = TodoController(
            Settings(), { storage }, today = { LocalDate(2026, 11, 12) },
            openFile = { template, path, _ -> opened += "$template|$path" },
            companionPath = { _, name -> "/home/ada/$name" },
        )
        setContent { App(controller, "todo.txt") }

        onNodeWithTag("new-from-template").performClick()
        onNodeWithTag("template-create").performClick()
        onNodeWithTag("template-dialog").assertDoesNotExist()
        assertEquals(listOf("|/home/ada/task-templates.md"), opened)
        assertEquals(listOf("Swimming", "Business trip"), parseTemplates(storage.companions.getValue("task-templates.md")).map { it.name })

        // A file that exists is opened as it is.
        storage.companions["task-templates.md"] = "# Mine\n"
        controller.createTemplates("# Other\n")
        assertEquals("# Mine\n", storage.companions["task-templates.md"])
        assertEquals(2, opened.size)
    }

    // [utest->dsn~templates-file~1]
    @Test
    fun withoutAProgramForFilesTheDialogOfTheTemplatesAddsTheExampleAndListsIt() = runComposeUiTest {
        storage.text = ""
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }
        onNodeWithTag("new-from-template").performClick()
        onNodeWithTag("template-create").assertTextEquals("Add example").performClick()
        onNodeWithTag("template-dialog").assertExists()
        onNodeWithTag("template-empty").assertDoesNotExist()
        onNodeWithTag("template-1").assertExists()
        assertEquals(listOf("Swimming", "Business trip"), parseTemplates(storage.companions.getValue("task-templates.md")).map { it.name })
    }

    // [utest->dsn~note-checklist~1]
    @Test
    fun anItemOfTheChecklistOfANoteIsTickedOffInTheDialog() = runComposeUiTest {
        storage.text = "Pack the bag note:abc.md\n"
        storage.companions["notes/abc.md"] = "- [ ] towel\n- [x] goggles\n"
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }

        onNode(hasTestTag("label-checklist") and hasAnyDescendant(hasText("1/2")), useUnmergedTree = true).assertExists()
        openTask("Pack the bag")
        onNodeWithText("Checklist (1/2)").assertExists()
        onNodeWithTag("edit-checklist-0").performClick()
        onNodeWithTag("edit-note").assertTextContains("- [x] towel\n- [x] goggles\n")
        onNodeWithTag("edit-checklist-1").performClick()
        onNodeWithTag("edit-save").performClick()
        assertEquals("- [x] towel\n- [ ] goggles\n", storage.companions["notes/abc.md"])

        // [utest->dsn~checklist-label~1]
        openTask("Pack the bag")
        onNodeWithTag("edit-checklist-1").performClick()
        onNodeWithTag("edit-save").performClick()
        onNode(hasTestTag("label-checklist") and hasAnyDescendant(hasText("2/2")), useUnmergedTree = true).assertExists()
    }

    // [utest->dsn~note-preview~1]
    @Test
    fun restingTheMouseOnATaskShowsItsNoteAndTicksOffAnItem() = runComposeUiTest {
        storage.text = "Pack the bag note:abc.md\n"
        storage.companions["notes/abc.md"] = "# Beach\n- [ ] towel\nsee [list](https://example.org)\n"
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }

        onNodeWithText("Pack the bag").performMouseInput { moveTo(center) }
        mainClock.advanceTimeBy(1_000)
        onNodeWithTag("note-preview").assertExists()
        onNodeWithText("Beach").assertExists()
        onNodeWithText("see list").assertExists()
        onNodeWithTag("note-preview-item-1").performClick()
        assertEquals("# Beach\n- [x] towel\nsee [list](https://example.org)\n", storage.companions["notes/abc.md"])
        onNode(hasTestTag("label-checklist") and hasAnyDescendant(hasText("1/1")), useUnmergedTree = true).assertExists()
    }

    // [utest->dsn~app-addresses~1]
    // [utest->dsn~edit-note-links~1]
    @Test
    fun theLinksOfANoteToOtherProgramsAreFollowedFromThePopupAndTheDialog() = runComposeUiTest {
        storage.text = "Comment on the thesis note:abc.md\n"
        storage.companions["notes/abc.md"] = "- anchor://outlook/message/00AB?x-store=00FF&title=Final%20Report&v=1\n- contextswitcher://task/k3f\n"
        val opened = mutableListOf<String>()
        val links = object : UriHandler {
            override fun openUri(uri: String) {
                if (opened.isNotEmpty()) error("no handler")
                opened += uri
            }
        }
        val outlook = FakeOutlook()
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) }, outlook = outlook)
        setContent { CompositionLocalProvider(LocalUriHandler provides links) { App(controller, "todo.txt") } }

        onNodeWithTag("label-note", useUnmergedTree = true).performClick()
        onNodeWithText("Final Report").performFirstLinkClick()
        onNodeWithText("contextswitcher://task/k3f").performFirstLinkClick()
        assertEquals(listOf("00AB"), outlook.opened)
        assertEquals(listOf("contextswitcher://task/k3f"), opened)
        onNodeWithText("Comment on the thesis").performTouchInput { click() }

        openTask("Comment on the thesis")
        onNodeWithText("Final Report").performScrollTo().performFirstLinkClick()
        assertEquals(listOf("00AB", "00AB"), outlook.opened)
        onNodeWithTag("edit-note-links-message").assertDoesNotExist()
        onNodeWithText("contextswitcher://task/k3f").performFirstLinkClick()
        onNodeWithTag("edit-note-links-message").assertTextEquals("Not opened: contextswitcher://task/k3f")
        onNodeWithTag("edit-note").performTextReplacement("no link")
        onNodeWithTag("edit-note-links").assertDoesNotExist()
    }

    // [utest->dsn~note-preview~1]
    @Test
    fun theMenuOfATaskKeepsItsNoteClosed() = runComposeUiTest {
        storage.text = "Pack the bag @home note:abc.md\n"
        storage.companions["notes/abc.md"] = "towel\n"
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }

        // The click comes before the note, on the card and on a label with a menu of its own.
        val label = onNode(hasText("@home") and hasAnyAncestor(hasTestTag("task")), useUnmergedTree = true)
        for ((target, menu) in listOf(onNodeWithText("Pack the bag") to "due-menu", label to "link-menu")) {
            target.performMouseInput { rightClick() }
            mainClock.advanceTimeBy(2_000)
            onNodeWithTag(menu).assertExists()
            onNodeWithTag("note-preview").assertDoesNotExist()
            onNodeWithTag("filter-heading").performMouseInput { click() }
            onNodeWithTag(menu).assertDoesNotExist()
        }

        // Resting the mouse on the card shows the note again, and the click closes it.
        onNodeWithText("Pack the bag").performMouseInput { moveTo(center) }
        mainClock.advanceTimeBy(1_000)
        onNodeWithTag("note-preview").assertExists()
        onNodeWithText("Pack the bag").performMouseInput { rightClick() }
        mainClock.advanceTimeBy(2_000)
        onNodeWithTag("due-menu").assertExists()
        onNodeWithTag("note-preview").assertDoesNotExist()
    }

    // [utest->dsn~note-preview~1]
    @Test
    fun aTapOnTheLabelOfANoteShowsItUntilATapBesideIt() = runComposeUiTest {
        storage.text = "Buy a present note:abc.md\nPack the bag note:def.md\n"
        storage.companions["notes/abc.md"] = "https://example.org/shop\n"
        storage.companions["notes/def.md"] = "- [ ] towel\n- [ ] goggles\n"
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }

        // The label names the note, not its file.
        onNodeWithText("abc.md", substring = true, useUnmergedTree = true).assertDoesNotExist()
        onNodeWithTag("label-note", useUnmergedTree = true).performTouchInput { click() }
        onNodeWithTag("note-preview").assertExists()
        onNodeWithText("https://example.org/shop").assertExists()
        // The tap on the label does not open the task, and the note stays without a mouse on it.
        mainClock.advanceTimeBy(1_000)
        onNodeWithTag("note-preview").assertExists()
        onNodeWithTag("edit-dialog").assertDoesNotExist()
        // The tap beside the note closes it and nothing else.
        onNodeWithText("Buy a present").performTouchInput { click() }
        onNodeWithTag("note-preview").assertDoesNotExist()
        onNodeWithTag("edit-dialog").assertDoesNotExist()

        // A finger that ticks off an item leaves the note open for the next item.
        onNodeWithTag("label-checklist", useUnmergedTree = true).performTouchInput { click() }
        onNodeWithTag("note-preview-item-0").performTouchInput { click() }
        mainClock.advanceTimeBy(1_000)
        onNodeWithTag("note-preview-item-1").performTouchInput { click() }
        assertEquals("- [x] towel\n- [x] goggles\n", storage.companions["notes/def.md"])
    }

    // [utest->dsn~note-images~1]
    @Test
    fun anImageIsAttachedToTheNoteOfATaskAndShownInItsDialog() = runComposeUiTest {
        // One transparent pixel.
        val png = java.util.Base64.getDecoder().decode("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==")
        storage.text = "Post signs +GarageSale note:abc.md\nSchedule pickup\n"
        storage.companions["notes/abc.md"] = "Bring tape\n"
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        var picked: () -> List<ByteArray> = { listOf(png) }
        setContent { App(controller, "todo.txt", pickImage = { picked() }) }

        openTask("Post signs")
        // Without a camera, as on the desktop.
        onNodeWithTag("edit-take-photo").assertDoesNotExist()
        onNodeWithTag("edit-add-image").performScrollTo().performClick()
        onNodeWithTag("edit-image-abc-1.jpg").assertExists()
        onNodeWithTag("edit-note").assertTextContains("Bring tape\n\n![](abc-1.jpg)\n")
        // The cursor stands behind the image, in the focused note.
        onNodeWithTag("edit-note").assertIsFocused().assert(SemanticsMatcher.expectValue(SemanticsProperties.TextSelectionRange, TextRange("Bring tape\n\n![](abc-1.jpg)\n".length)))
        // A chooser that is left without an image, and one that fails.
        picked = { emptyList() }
        onNodeWithTag("edit-add-image").performScrollTo().performClick()
        picked = { error("the file is no image") }
        onNodeWithTag("edit-add-image").performScrollTo().performClick()
        onNodeWithTag("edit-image-message").assertTextEquals("Not attached: the file is no image")
        // Several images chosen at once.
        picked = { listOf(png, png) }
        onNodeWithTag("edit-add-image").performScrollTo().performClick()
        onNodeWithTag("edit-image-message").assertDoesNotExist()
        onNodeWithTag("edit-image-abc-3.jpg").assertExists()
        picked = { listOf(png) }
        onNodeWithTag("edit-save").performClick()
        assertEquals(setOf("notes/abc-1.jpg", "notes/abc-2.jpg", "notes/abc-3.jpg"), storage.images.keys)
        assertEquals(png.toList(), storage.images.getValue("notes/abc-1.jpg").toList())
        assertEquals("Bring tape\n\n![](abc-1.jpg)\n\n![](abc-2.jpg)\n\n![](abc-3.jpg)\n", storage.companions["notes/abc.md"])

        // The dialog shows the images that the storage has, and names one that it has not.
        openTask("Post signs")
        onNodeWithTag("edit-image-abc-2.jpg").assertExists()
        onNodeWithTag("edit-note").performTextReplacement("![](abc-1.jpg) ![](gone.jpg)")
        onNodeWithTag("edit-image-abc-2.jpg").assertDoesNotExist()
        onNodeWithTag("edit-image-missing-gone.jpg").assertTextEquals("gone.jpg is not shown")
        onNodeWithTag("edit-cancel").performClick()

        // An image whose line was removed from the note again is not written; a task without a note gets one for its image.
        openTask("Schedule pickup")
        onNodeWithTag("edit-add-image").performScrollTo().performClick()
        onNodeWithTag("edit-note").performTextReplacement("Ask for a box")
        onNodeWithTag("edit-add-image").performScrollTo().performClick()
        onNodeWithTag("edit-save").performClick()
        val note = Regex("Schedule pickup note:(\\w+)\\.md").find(storage.text)!!.groupValues[1]
        assertEquals("Ask for a box\n\n![]($note-2.jpg)\n", storage.companions["notes/$note.md"])
        assertEquals(setOf("notes/abc-1.jpg", "notes/abc-2.jpg", "notes/abc-3.jpg", "notes/$note-2.jpg"), storage.images.keys)

        // Images that are shared become a task of their own.
        assertEquals("Added (inbox): Image", runOnUiThread { controller.share("", null, listOf(png, png)) })
        val shared = Regex("Image note:(\\w+)\\.md").find(storage.text)!!.groupValues[1]
        assertEquals("![]($shared-1.jpg)\n\n![]($shared-2.jpg)\n", storage.companions["notes/$shared.md"])
        assertEquals(png.toList(), storage.images.getValue("notes/$shared-2.jpg").toList())
    }

    // [utest->dsn~new-task-defaults~1]
    // [utest->dsn~config-defaults~1]
    @Test
    fun aNewTaskStartsWithThePriorityAndTheDueDateOfTheSettings() = runComposeUiTest {
        storage.companions.remove("koppter.yml")
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }

        // Without the key, a middle priority and the Sunday of the next week, which alone are no task yet.
        onNodeWithTag("new-task").performClick()
        onNodeWithTag("edit-line").performScrollTo().assertTextEquals("(C) due:2026-11-22")
        onNodeWithTag("edit-save").assertIsNotEnabled()
        onNodeWithTag("edit-description").performTextInput("Buy milk")
        onNodeWithTag("edit-save").performClick()
        assertEquals("(C) Buy milk due:2026-11-22", storage.text.trim().lines().last())

        // A priority is given by its name.
        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-tab-tasks").performClick()
        onNodeWithTag("settings-new-task").performScrollTo().assertTextContains("priority = C\ndue = next weekend")
        onNodeWithTag("settings-new-task").performTextReplacement("priority = 5\ndue = tomorrow")
        onNodeWithTag("settings-priorities").performScrollTo().performTextReplacement("A = 1\nB = 2\nC = 3\nD = 5")
        onNodeWithTag("settings-save").performClick()
        addTask("Call the plumber")
        assertEquals("(D) Call the plumber due:2026-11-13", storage.text.trim().lines().last())

        // Without lines, a new task starts empty, and the default does not come back.
        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-tab-tasks").performClick()
        onNodeWithTag("settings-new-task").performScrollTo().performTextReplacement("")
        onNodeWithTag("settings-save").performClick()
        assertEquals(true, storage.companions.getValue("koppter.yml").contains("new-task:"))
        addTask("Sweep the yard")
        assertEquals("Sweep the yard", storage.text.trim().lines().last())
    }

    // [utest->dsn~project-contexts~2]
    @Test
    fun aProjectThatIsAddedInTheDialogBringsTheContextsOfTheSettings() = runComposeUiTest {
        storage.text += "Order the tables +Fair\n"
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }

        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-tab-tasks").performClick()
        onNodeWithTag("settings-project-contexts").performScrollTo().performTextReplacement("@errands = +Fair")
        onNodeWithTag("settings-save").performClick()
        assertEquals(true, storage.companions.getValue("koppter.yml").contains("context-projects:\n  errands:\n    - Fair"))

        onNodeWithTag("new-task").performClick()
        onNodeWithTag("edit-context-errands").assertDoesNotExist()
        onNodeWithTag("edit-project-suggest-Fair").performScrollTo().performClick()
        onNodeWithTag("edit-context-errands").assertExists()
        // A context that is removed stays removed, and comes back with the project.
        onNodeWithTag("edit-context-errands").performClick()
        onNodeWithTag("edit-context-errands").assertDoesNotExist()
        onNodeWithTag("edit-project-Fair").performClick()
        onNodeWithTag("edit-project-suggest-Fair").performClick()
        onNodeWithTag("edit-description").performTextInput("Rent a van")
        onNodeWithTag("edit-save").performClick()
        assertEquals(true, storage.text.contains("Rent a van +Fair @errands"))

        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-tab-tasks").performClick()
        onNodeWithTag("settings-project-contexts").performScrollTo().assertTextContains("@errands = +Fair")
    }

    // [utest->dsn~config-completion~1]
    @Test
    fun aProjectTypedInTheSettingsIsCompletedFromTheFile() = runComposeUiTest {
        storage.text += "Order the tables +Fair @errands\n"
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }

        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-tab-tasks").performClick()
        onNodeWithTag("settings-project-contexts").performScrollTo().performTextInput("@err")
        onNodeWithTag("settings-project-contexts-suggest-Fair").assertDoesNotExist()
        onNodeWithTag("settings-project-contexts-suggest-errands").performScrollTo().performClick()
        onNodeWithTag("settings-project-contexts").performTextInput(" = +fa")
        onNodeWithTag("settings-project-contexts-suggest-Fair").performScrollTo().performClick()
        onNodeWithTag("settings-project-contexts").assertTextContains("@errands = +Fair")
    }

    // [utest->dsn~dialog-header~1]
    @Test
    fun theButtonsOfTheDialogsStandInTheirHeadings() = runComposeUiTest {
        start()
        openTask("Post signs")
        // Above the first field, so that no scrolling of the fields takes them out of view.
        assertTrue(onNodeWithTag("edit-save").getBoundsInRoot().bottom <= onNodeWithTag("edit-description").getBoundsInRoot().top)
        assertTrue(onNodeWithTag("edit-cancel").getBoundsInRoot().bottom <= onNodeWithTag("edit-description").getBoundsInRoot().top)
        onNodeWithTag("edit-cancel").performClick()
        onNodeWithTag("open-settings").performClick()
        assertTrue(onNodeWithTag("settings-save").getBoundsInRoot().bottom <= onNodeWithTag("settings-tab-file").getBoundsInRoot().top)
        onNodeWithTag("settings-cancel").performClick()
        onNodeWithTag("open-plan").performClick()
        assertTrue(onNodeWithTag("plan-update").getBoundsInRoot().bottom <= onNodeWithTag("plan-time-maps").getBoundsInRoot().top)
    }

    // [utest->dsn~dialog-frame~1]
    @Test
    fun theDialogsShareTheirWidthAndStandAtTheTop() = runComposeUiTest {
        start()
        openTask("Post signs")
        val edit = onNodeWithTag("edit-dialog").getBoundsInRoot()
        val editSave = onNodeWithTag("edit-save").getBoundsInRoot()
        onNodeWithTag("edit-cancel").performClick()
        onNodeWithTag("open-settings").performClick()
        val settings = onNodeWithTag("settings-dialog").getBoundsInRoot()
        // The edit dialog lays out its heading itself.
        assertEquals(listOf(editSave.top, editSave.right), onNodeWithTag("settings-save").getBoundsInRoot().run { listOf(top, right) })
        onNodeWithTag("settings-cancel").performClick()
        onNodeWithTag("open-plan").performClick()
        val plan = onNodeWithTag("plan-dialog").getBoundsInRoot()
        assertEquals(listOf(edit.left, edit.top, edit.right), listOf(settings.left, settings.top, settings.right))
        assertEquals(listOf(edit.left, edit.top, edit.right), listOf(plan.left, plan.top, plan.right))
        assertEquals(16.dp, edit.top)
    }

    // [utest->dsn~date-picker-context~1]
    @Test
    fun theCalendarOfTheStartDateNamesTheDueDateAndOffersDistances() = runComposeUiTest {
        start()
        openTask("Thank Mom")
        onNodeWithContentDescription("Choose Start date").performScrollTo().performClick()
        onNodeWithTag("date-picker-title").assertTextEquals("Start date \u00b7 \u25cb due 2026-11-20")
        // The ring of the due date goes through the left edge of its day, and of no other one.
        fun ringed(day: String): Boolean {
            val pixels = onNode(hasText(day, substring = true) and hasClickAction() and hasAnyAncestor(isDialog())).captureToImage().toPixelMap()
            return (0 until pixels.width / 4).any { pixels[it, pixels.height / 2] == colorScheme(ColorTheme.NORD, dark = false).tertiary }
        }
        assertTrue(ringed("November 20, 2026"))
        assertFalse(ringed("November 19, 2026"))
        assertFalse(ringed("November 27, 2026"))
        onNodeWithTag("date-shortcut-1w").performClick()
        onNodeWithTag("edit-threshold").assertTextContains("1w")

        onNodeWithContentDescription("Choose Start date").performScrollTo().performClick()
        onNodeWithText("Use due date").performClick()
        onNodeWithTag("edit-threshold").assertTextContains("0d")
        onNodeWithText("Starts 2026-11-20").assertExists()
    }

    // [utest->dsn~edit-help~1]
    @Test
    fun aFieldOfTheDialogShowsItsHelpWhileThePointerRestsOnIt() = runComposeUiTest {
        start()
        // With the mouse, which rests on the button while the dialog opens.
        onNodeWithTag("new-task").performMouseInput { click() }
        onNodeWithTag("edit-threshold").assertTextContains("Start date")
        onNodeWithText("The task is hidden and not planned before this day (t:): a date, or a distance before the due date such as 7d or 1w.").assertDoesNotExist()
        onNodeWithTag("edit-threshold").performMouseInput { moveTo(center) }
        // Not at once: the pointer may be on its way to another field.
        onNodeWithText("The task is hidden and not planned before this day (t:): a date, or a distance before the due date such as 7d or 1w.").assertDoesNotExist()
        mainClock.advanceTimeBy(1_000)
        onNodeWithText("The task is hidden and not planned before this day (t:): a date, or a distance before the due date such as 7d or 1w.").assertExists()
        onNodeWithTag("edit-duration").performMouseInput { moveTo(center) }
        mainClock.advanceTimeBy(1_000)
        onNodeWithText("The task is hidden and not planned before this day (t:): a date, or a distance before the due date such as 7d or 1w.").assertDoesNotExist()
        onNodeWithText("How long the task takes, such as 30m or 2h (dur:).").assertExists()
    }

    // [utest->dsn~edit-dates~1]
    @Test
    fun theDescriptionOfTheDialogReadsDatesInWordsOnceItIsChanged() = runComposeUiTest {
        storage.text += "Plan next week\n"
        start()
        onNodeWithTag("new-task").performClick()
        onNodeWithTag("edit-description").performTextInput("Water plants tomorrow")
        onNodeWithTag("edit-dates-hint", useUnmergedTree = true).assertExists()
        onNodeWithTag("edit-line").performScrollTo().assertTextEquals("Water plants due:2026-11-13")
        // A date of the fields stays.
        onNodeWithTag("edit-due-2026-11-12").performScrollTo().performClick()
        onNodeWithTag("edit-line").performScrollTo().assertTextEquals("Water plants due:2026-11-12")
        onNodeWithTag("edit-save").performClick()
        assertEquals("Water plants due:2026-11-12", storage.text.trim().lines().last())

        // The words of a task that exists stay until its description is typed in, which starts at its end.
        openTask("Plan next week")
        onNodeWithTag("edit-dates-hint", useUnmergedTree = true).assertDoesNotExist()
        onNodeWithTag("edit-line").performScrollTo().assertTextEquals("Plan next week")
        onNodeWithTag("edit-description").performTextInput(" by Fri")
        onNodeWithTag("edit-line").performScrollTo().assertTextEquals("Plan next week due:2026-11-13")
    }

    // [utest->dsn~edit-dates~1]
    @Test
    fun aDayInWordsReplacesTheDefaultDueDateOfANewTaskButNotAChosenOne() = runComposeUiTest {
        storage.companions.remove("koppter.yml")
        start()
        onNodeWithTag("new-task").performClick()
        fun typed(text: String, line: String) {
            onNodeWithTag("edit-description").performScrollTo().performTextReplacement(text)
            onNodeWithTag("edit-line").performScrollTo().assertTextEquals(line)
        }
        typed("Water plants tomorrow @home", "(C) Water plants @home due:2026-11-13")
        onNodeWithTag("edit-due-2026-11-13").performScrollTo().assertIsSelected()
        typed("Water plants in 4 days", "(C) Water plants t:2026-11-16")
        // A time names no day, and without words the default is back.
        typed("Water plants at 3pm", "(C) Water plants due:2026-11-22 at:15:00")
        typed("Water plants", "(C) Water plants due:2026-11-22")
        typed("Water plants tomorrow", "(C) Water plants due:2026-11-13")
        // The day of the default counts as well once it is chosen.
        onNodeWithTag("edit-due-2026-11-22").performScrollTo().performClick()
        onNodeWithTag("edit-line").performScrollTo().assertTextEquals("(C) Water plants due:2026-11-22")
    }

    @Test
    fun aFieldOfOneLineKeepsItsHeightWhenTextIsTyped() = runComposeUiTest {
        start()
        val empty = onNodeWithTag("filter-text").fetchSemanticsNode().size.height
        onNodeWithTag("filter-text").performTextInput("mom")
        assertEquals(empty, onNodeWithTag("filter-text").fetchSemanticsNode().size.height)
    }

    // [utest->dsn~filter-label-search~3]
    @Test
    fun theSearchForLabelsNarrowsWhatTheFilterPanelOffers() = runComposeUiTest {
        val labelled = MemoryStorage("Read the survey +papers>survey @research>reading #someday\nBuy paint +House @errands #money\n")
        val controller = TodoController(Settings(), { labelled }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }

        onNodeWithTag("filter-projects-search-clear").assertDoesNotExist()
        // A found project keeps the project above it; the case of the letters does not count.
        onNodeWithTag("filter-projects-search").performScrollTo().performTextInput("SURV")
        onNodeWithTag("filter-project-papers").assertExists()
        onNodeWithTag("filter-project-papers>survey").assertExists()
        onNodeWithTag("filter-project-House").assertDoesNotExist()
        // The other kinds are searched for the same text.
        onNodeWithTag("filter-contexts-search").assertTextEquals("SURV")
        onNodeWithTag("filter-contexts-search-count").assertTextEquals("0 of 3 match")
        onNodeWithTag("filter-context-errands").assertDoesNotExist()
        onNodeWithTag("filter-hashtag-money").assertDoesNotExist()
        // The tasks stay as they are.
        onAllNodesWithTag("task").assertCountEquals(2)

        // The sign of the kind is ignored.
        onNodeWithTag("filter-contexts-search").performScrollTo().performTextReplacement("@e")
        onNodeWithTag("filter-context-errands").assertExists()
        onNodeWithTag("filter-context-research").assertExists()
        onNodeWithTag("filter-context-research>reading").assertExists()

        // A selected label stays whatever is searched.
        onNodeWithTag("filter-context-errands").performClick()
        onNodeWithTag("filter-contexts-search").performTextReplacement("read")
        onNodeWithTag("filter-context-errands").assertIsOn()
        onNodeWithTag("filter-context-research>reading").assertExists()

        onNodeWithTag("filter-hashtags-search").performScrollTo().performTextReplacement("some")
        onNodeWithTag("filter-hashtag-someday").assertExists()
        onNodeWithTag("filter-hashtag-money").assertDoesNotExist()

        // Typed in the field of another kind, the text finds a project; the button of any field empties all of them.
        onNodeWithTag("filter-contexts-search").performScrollTo().performTextReplacement("hou")
        onNodeWithTag("filter-contexts-search").assertIsFocused()
        onNodeWithTag("filter-project-House").assertExists()
        onNodeWithTag("filter-projects-search-clear").performScrollTo().performClick()
        onNodeWithTag("filter-contexts-search").assertTextEquals("Search…", "")
        onNodeWithTag("filter-hashtag-money").assertExists()
        onNodeWithTag("filter-project-House").assertExists()
    }

    // [utest->dsn~filter-panel~2]
    @Test
    fun theTextOfTheFilterOfANarrowWindowLiesInTheDrawerThatTheSearchButtonOpens() = runDesktopComposeUiTest(width = 412, height = 760) {
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }
        // The panel with the other criteria and the field are closed.
        onNodeWithTag("filter-heading").assertIsNotDisplayed()
        onNodeWithTag("filter-text").assertIsNotDisplayed()
        controller.view = View.WEEK
        onNodeWithTag("week").assertExists()
        onNodeWithTag("open-search").performClick()
        onNodeWithTag("filter-heading").assertIsDisplayed()
        onNodeWithTag("filter-text").assertIsDisplayed().assertIsFocused().performTextInput("mom")
        // The filter applies to the week as well, so the week stays.
        onNodeWithTag("week").assertExists()
    }

    // [utest->dsn~agenda~1]
    @Test
    fun theWeekOfAPhoneShowsTodaySecondAndComesBackAsItWasLeft() = runDesktopComposeUiTest(width = 412, height = 760) {
        // A Thursday: Wednesday stands before it, Monday is scrolled out of view.
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }
        controller.view = View.WEEK
        onNodeWithText("Wed 11-11").assertIsDisplayed()
        onNodeWithText("Thu 11-12").assertIsDisplayed()
        onNodeWithText("Mon 11-09").assertIsNotDisplayed()
        onNodeWithText("08:00").assertIsDisplayed()
        onNodeWithTag("week-next").performClick()
        onNodeWithText("Wed 11-18").assertIsDisplayed()
        controller.view = View.LIST
        onNodeWithTag("week").assertDoesNotExist()
        controller.view = View.WEEK
        onNodeWithText("Wed 11-18").assertIsDisplayed()
        onNodeWithText("Mon 11-16").assertIsNotDisplayed()
        onNodeWithTag("week-today").performClick()
        onNodeWithText("Thu 11-12").assertIsDisplayed()
    }

    // [utest->dsn~main-screen~1]
    @Test
    fun theButtonForANewTaskOfAWideWindowStandsBesideTheSettings() = runDesktopComposeUiTest(width = 1280, height = 720) {
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }
        val add = onNodeWithTag("new-task").fetchSemanticsNode().boundsInRoot
        val settings = onNodeWithTag("open-settings").fetchSemanticsNode().boundsInRoot
        assertEquals(settings.center.y, add.center.y)
        assertTrue(add.right <= settings.left)
        onNodeWithTag("new-task").performClick()
        onNodeWithTag("edit-dialog").assertExists()
    }

    // [utest->dsn~filter-panel~2]
    @Test
    fun theFilterPanelRestrictsTheList() = runComposeUiTest {
        start()
        onNodeWithTag("filter-heading").assertTextEquals("Filter")
        onNodeWithTag("filter-project-GarageSale").assertIsOff().performClick()
        onAllNodesWithTag("task").assertCountEquals(2)
        onNodeWithTag("filter-project-GarageSale").assertIsOn()
        onNodeWithTag("filter-priority-B").performClick()
        onAllNodesWithTag("task").assertCountEquals(1)
        // A click on a selected label takes it out of the filter again.
        onNodeWithTag("filter-priority-B").performClick()
        onAllNodesWithTag("task").assertCountEquals(2)
        onNodeWithTag("filter-clear").performClick()
        onAllNodesWithTag("task").assertCountEquals(3)
        // Open and done are two switches; switching off the only selected one selects the other.
        onNodeWithTag("filter-done").performClick()
        onAllNodesWithTag("task").assertCountEquals(4)
        onNodeWithTag("filter-open").performClick()
        onAllNodesWithTag("task").assertCountEquals(1)
        onNodeWithText("Call Mom").assertExists()
        onNodeWithTag("filter-done").performClick()
        onNodeWithTag("filter-open").assertIsSelected()
        onAllNodesWithTag("task").assertCountEquals(3)
    }

    // [utest->dsn~reload-on-external-change~1]
    @Test
    fun aChangeByAnotherProgramIsPickedUp() = runComposeUiTest {
        start()
        storage.text += "Added elsewhere\n"
        mainClock.advanceTimeBy(2_500)
        onNodeWithText("Added elsewhere").assertExists()
    }

    // [utest->dsn~reload-on-external-change~1]
    @Test
    fun aStaleReadAfterADeletionDoesNotBringTheTaskBack() = runComposeUiTest {
        start()
        val before = storage.text
        openTask("Post signs")
        onNodeWithTag("edit-delete").performScrollTo().performClick()
        storage.text = before
        mainClock.advanceTimeBy(2_500)
        onNodeWithText("Post signs").assertDoesNotExist()
    }

    // [utest->dsn~settings-dialog~1]
    @Test
    fun theSettingsDialogSwitchesTheWritingOfDatesOn() = runComposeUiTest {
        start()
        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-tab-tasks").performClick()
        onNodeWithTag("settings-write-dates").performClick()
        onNodeWithTag("settings-save").performClick()
        onAllNodesWithTag("task-done")[0].performClick()
        assertEquals("x 2026-11-12 Thank Mom @phone due:2026-11-20 pri:A", storage.text.lines()[2])
    }

    // [utest->dsn~outlook-appointments~1]
    // [utest->dsn~outlook-sideline~1]
    @Test
    fun theWeekShowsTheAppointmentsOfOutlookWhichOpenAndGoOnTheSideline() = runComposeUiTest {
        val meeting = OutlookBusy(LocalDateTime(2026, 11, 12, 10, 0), LocalDateTime(2026, 11, 12, 11, 0), false, BusyStatus.BUSY, "Faculty board", "00000000AA", recurring = true, color = "#9DB7E8")
        val lunch = OutlookBusy(LocalDateTime(2026, 11, 13, 12, 0), LocalDateTime(2026, 11, 13, 13, 0), false, BusyStatus.BUSY, "Lunch with Ada", "00000000BB")
        val outlook = FakeOutlook(appointments = listOf(meeting, lunch))
        val controller = TodoController(Settings(view = "WEEK"), { storage }, today = { LocalDate(2026, 11, 12) }, outlook = outlook)
        setContent { App(controller, "todo.txt") }
        waitUntil { onAllNodesWithTag("calendar-appointment", useUnmergedTree = true).fetchSemanticsNodes().size == 2 }
        // The week from Monday on.
        assertEquals(LocalDate(2026, 11, 9) to LocalDate(2026, 11, 16), outlook.shown.last())

        onAllNodesWithTag("calendar-appointment", useUnmergedTree = true)[0].performClick()
        onNodeWithText("Sideline: its time counts as free, the whole series").assertExists()
        onNodeWithTag("appointment-open").performClick()
        assertEquals(listOf("00000000AA"), outlook.opened)

        onAllNodesWithTag("calendar-appointment", useUnmergedTree = true)[0].performClick()
        onNodeWithTag("appointment-sideline").performClick()
        waitUntil { outlook.sidelined.isNotEmpty() }
        assertEquals(listOf("00000000AA" to true), outlook.sidelined)
        waitUntil { onAllNodesWithTag("calendar-appointment-sideline", useUnmergedTree = true).fetchSemanticsNodes().size == 1 }
        onAllNodesWithTag("calendar-appointment", useUnmergedTree = true).assertCountEquals(1)
    }

    // [utest->dsn~calendar-events~1]
    // [utest->dsn~calendar-lanes~1]
    @Test
    fun theWeekShowsTheEventsOfTheCalendarsBesideTheAppointmentsAndHidesACalendar() = runComposeUiTest {
        val meeting = OutlookBusy(LocalDateTime(2026, 11, 12, 10, 0), LocalDateTime(2026, 11, 12, 11, 0), false, BusyStatus.BUSY, "Faculty board", "00000000AA")
        val outlook = FakeOutlook(appointments = listOf(meeting))
        val ics = "BEGIN:VCALENDAR\nX-WR-CALNAME:Lectures\nBEGIN:VEVENT\nDTSTART:20261112T100000\nDTEND:20261112T113000\nSUMMARY:Programming\nEND:VEVENT\n" +
            "BEGIN:VEVENT\nDTSTART:20261113T140000\nDTEND:20261113T150000\nSUMMARY:Seminar\nEND:VEVENT\nEND:VCALENDAR\n"
        var reads = 0
        var settings = Settings(view = "WEEK", calendars = "# Family\nhttps://family.example.org/secret.ics\nhttps://calendar.example.org/secret.ics")
        val controller = TodoController(
            settings, { storage }, saveSettings = { settings = it }, today = { LocalDate(2026, 11, 12) }, outlook = outlook,
            fetch = { address -> reads++; if ("family" in address) "BEGIN:VCALENDAR\nEND:VCALENDAR\n" else ics },
        )
        setContent { App(controller, "todo.txt") }
        waitUntil { onAllNodesWithTag("calendar-event", useUnmergedTree = true).fetchSemanticsNodes().size == 2 }
        waitUntil { onAllNodesWithTag("calendar-appointment", useUnmergedTree = true).fetchSemanticsNodes().size == 1 }
        // The appointment and the lecture take the same time: they share the width of the day, the longer lecture to the left.
        val appointment = onNodeWithTag("calendar-appointment", useUnmergedTree = true).getBoundsInRoot()
        val lecture = onAllNodesWithTag("calendar-event", useUnmergedTree = true)[0].getBoundsInRoot()
        val seminar = onAllNodesWithTag("calendar-event", useUnmergedTree = true)[1].getBoundsInRoot()
        assertTrue(lecture.right <= appointment.left, "$appointment $lecture")
        assertTrue(seminar.width > lecture.width * 1.5f, "$seminar $lecture")

        onNodeWithTag("week-calendars").performClick()
        // Named by the comment above the address, by the name in the file.
        onAllNodesWithTag("week-calendar").assertCountEquals(3)
        for ((index, name) in listOf("Outlook", "Family", "Lectures").withIndex()) onAllNodesWithTag("week-calendar")[index].assertTextContains(name)
        onAllNodesWithTag("week-calendar")[2].performClick()
        waitUntil { onAllNodesWithTag("calendar-event", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() }
        assertEquals("https://calendar.example.org/secret.ics", settings.hiddenCalendars)
        // Alone now, the appointment takes the whole width.
        assertTrue(onNodeWithTag("calendar-appointment", useUnmergedTree = true).getBoundsInRoot().width > appointment.width * 1.5f)

        onAllNodesWithTag("week-calendar")[0].performClick()
        waitUntil { onAllNodesWithTag("calendar-appointment", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() }
        onAllNodesWithTag("week-calendar")[2].performClick()
        waitUntil { onAllNodesWithTag("calendar-event", useUnmergedTree = true).fetchSemanticsNodes().size == 2 }
        // Showing it again does not read the calendar again.
        assertEquals(2, reads)
        assertEquals("outlook", settings.hiddenCalendars)
    }

    // [utest->dsn~event-sideline~1]
    // [utest->dsn~title-sideline~1]
    @Test
    fun anEventOfACalendarGoesOnTheSidelineByItselfOrByItsTitle() = runComposeUiTest {
        val ics = "BEGIN:VCALENDAR\nBEGIN:VEVENT\nUID:lecture-1\nDTSTART:20261112T100000\nDTEND:20261112T113000\nSUMMARY:Programming\nRRULE:FREQ=DAILY;COUNT=2\nEND:VEVENT\n" +
            "BEGIN:VEVENT\nUID:seminar-2\nDTSTART:20261112T140000\nDTEND:20261112T150000\nSUMMARY:Seminar\nEND:VEVENT\nEND:VCALENDAR\n"
        val controller = TodoController(
            Settings(view = "WEEK", calendars = "https://calendar.example.org/secret.ics"), { storage }, today = { LocalDate(2026, 11, 12) }, fetch = { ics },
        )
        setContent { App(controller, "todo.txt") }
        waitUntil { onAllNodesWithTag("calendar-event", useUnmergedTree = true).fetchSemanticsNodes().size == 3 }

        // A secondary click opens the menu, as a click does.
        onAllNodesWithTag("calendar-event", useUnmergedTree = true)[0].performMouseInput { rightClick() }
        onNodeWithText("Sideline this event: its time counts as free, all its occurrences").assertExists()
        onNodeWithTag("event-sideline").performClick()
        waitUntil { onAllNodesWithTag("calendar-event-sideline", useUnmergedTree = true).fetchSemanticsNodes().size == 2 }
        assertEquals(setOf("lecture-1"), SidelinedEvents.ids(storage.companions.getValue(SidelinedEvents.NAME)))

        onAllNodesWithTag("calendar-event-sideline", useUnmergedTree = true)[0].performClick()
        onNodeWithTag("event-sideline").assertTextContains("Take this event off the sideline", substring = true).performClick()
        waitUntil { onAllNodesWithTag("calendar-event", useUnmergedTree = true).fetchSemanticsNodes().size == 3 }
        assertEquals(emptySet(), SidelinedEvents.ids(storage.companions.getValue(SidelinedEvents.NAME)))

        onNodeWithText("Seminar", substring = true).performClick()
        onNodeWithTag("title-sideline").assertTextEquals("Sideline everything titled \"Seminar\"").performClick()
        waitUntil { onAllNodesWithTag("calendar-event-sideline", useUnmergedTree = true).fetchSemanticsNodes().size == 1 }
        assertEquals(listOf("Seminar"), controller.sidelineWords)

        // A word sidelines it already: the menu offers to remove the word, not to sideline the event by itself.
        onNodeWithTag("calendar-event-sideline", useUnmergedTree = true).performClick()
        onNodeWithTag("event-sideline").assertDoesNotExist()
        onNodeWithTag("title-sideline").assertTextEquals("Remove from the sideline words: \"Seminar\"").performClick()
        waitUntil { onAllNodesWithTag("calendar-event", useUnmergedTree = true).fetchSemanticsNodes().size == 3 }
        assertEquals(emptyList(), controller.sidelineWords)
    }

    // [utest->dsn~calendar-events~1]
    @Test
    fun aCalendarIsNamedByTheCommentAfterItsAddressOrOnTheLineAbove() {
        assertEquals(
            listOf("https://a.example.org/a.ics" to "Alina", "https://b.example.org/b.ics#x" to "Club", "https://c.example.org/c.ics" to null),
            calendarAddresses("# Alina\nhttps://a.example.org/a.ics\nhttps://b.example.org/b.ics#x # Club\n\n# \nhttps://c.example.org/c.ics"),
        )
    }

    // [utest->dsn~outlook-items~1]
    // [utest->dsn~outlook-tag~1]
    // [utest->dsn~outlook-complete~1]
    // [utest->dsn~due-menu~1]
    @Test
    fun theItemsOfOutlookAreShownAndBecomeALineWhenOneGetsAContext() = runComposeUiTest {
        val mail = "00000000A1B2C3D4"
        val task = "00000000E5F60718"
        val outlook = FakeOutlook(listOf(OutlookItem(mail, "Answer the invitation", LocalDate(2026, 11, 12)), OutlookItem(task, "Book the hotel", null)))
        val opened = outlook.opened
        val completed = outlook.completed
        val before = storage.text
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) }, outlook = outlook)
        setContent { App(controller, "todo.txt") }
        waitUntil { onAllNodesWithText("Book the hotel", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        onNodeWithText("Answer the invitation", useUnmergedTree = true).assertExists()
        assertEquals(before, storage.text)
        // The agenda lists the item that is due as well.
        assertTrue(controller.dueUnplanned.any { it.task.description == "Answer the invitation" })

        // The label opens the item in Outlook, not the task.
        onAllNodesWithTag("label-outlook", useUnmergedTree = true)[0].performClick()
        assertEquals(1, opened.size)
        assertTrue(opened.single() in setOf(mail, task))
        onNodeWithTag("edit-dialog").assertDoesNotExist()
        // So does the menu of the card.
        onNodeWithText("Book the hotel", useUnmergedTree = true).performMouseInput { rightClick() }
        onNodeWithTag("menu-outlook").assertTextEquals("Focus in Outlook").performClick()
        assertEquals(task, opened.last())
        onNodeWithTag("due-menu").assertDoesNotExist()

        // In the inbox, the item shows where it comes from, and the contexts below it are choices.
        controller.view = View.INBOX
        onAllNodesWithTag("inbox-hashtag-outlook", useUnmergedTree = true).assertCountEquals(2)
        onAllNodesWithTag("label-outlook", useUnmergedTree = true).assertCountEquals(2)[0].performClick()
        assertEquals(3, opened.size)
        onNodeWithTag("edit-dialog").assertDoesNotExist()
        // The task "Post signs" of the file has no context either.
        onAllNodesWithText("Give it:", useUnmergedTree = true).assertCountEquals(3)
        controller.view = View.LIST

        // A context writes the item as a line, which then stands for it.
        runOnIdle { controller.assignContext(controller.inbox.first { it.task.description == "Answer the invitation" }, "phone") }
        assertEquals("Answer the invitation @phone #outlook due:2026-11-12 ol:${Outlook.tag(mail)}", storage.text.trim().lines().last())
        assertEquals(listOf(false), controller.visible.filter { it.task.description == "Answer the invitation" }.map(Outlook::isItem))

        // Completing an item or a line that names one marks it done in Outlook.
        runOnIdle { controller.toggle(controller.visible.first { it.task.description == "Book the hotel" }) }
        assertEquals(listOf(task), completed)
        assertTrue(controller.visible.none { it.task.description == "Book the hotel" })
        runOnIdle { controller.toggle(controller.visible.first { it.task.description == "Answer the invitation" }) }
        assertEquals(listOf(task, mail), completed)
        assertTrue(storage.text.trim().lines().last().startsWith("x "))
    }

    // [utest->dsn~latex-todos~1]
    // [utest->dsn~project-properties~1]
    @Test
    fun aProjectGetsALatexDocumentWhoseTodosAreShownUntilALineStandsForThem() = runComposeUiTest {
        val documents = mutableMapOf("/papers/fair/main.tex" to "Text\\todo{Cite the study}\\input{intro}", "/papers/fair/intro.tex" to "\\TODO{Add the outline}")
        val opened = mutableListOf<Triple<String, String, Int>>()
        val controller = TodoController(
            Settings(latexEditor = "edit {file}:{line}"), { storage }, today = { LocalDate(2026, 11, 12) },
            readFile = documents::get, openFile = { template, path, line -> opened += Triple(template, path, line) },
        )
        setContent { App(controller, "todo.txt") }
        onAllNodesWithTag("label-project-GarageSale", useUnmergedTree = true)[0].performMouseInput { rightClick() }
        onNodeWithTag("edit-project").assertTextEquals("Edit\u2026").performClick()
        onNodeWithTag("project-latex").performTextInput("/papers/fair/main.tex")
        onNodeWithTag("project-ok").performClick()
        assertEquals("/papers/fair/main.tex", ConfigFile.projectProperties(storage.companions[ConfigFile.NAME]!!, "GarageSale").latex)

        val before = storage.text
        waitUntil { onAllNodesWithText("Add the outline", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        onNodeWithText("Cite the study", useUnmergedTree = true).assertExists()
        assertEquals(before, storage.text)

        // A TODO is done when it is removed from the document: the mark of a document stands for its checkbox,
        // a tap on it says so, and toggling it changes nothing.
        val latexMark = hasTestTag("task-done-latex") and hasAnyAncestor(hasTestTag("task") and hasAnyDescendant(hasText("Cite the study")))
        onAllNodes(hasTestTag("task-done") and hasAnyAncestor(hasTestTag("task") and hasAnyDescendant(hasText("Cite the study"))), useUnmergedTree = true)
            .assertCountEquals(0)
        onAllNodes(latexMark, useUnmergedTree = true).onFirst().performClick()
        waitUntil { onAllNodesWithText(LATEX_DONE_HINT).fetchSemanticsNodes().isNotEmpty() }
        runOnIdle { controller.toggle(controller.visible.first { it.task.description.startsWith("Cite the study") }) }
        assertEquals(before, storage.text)
        assertEquals(1, controller.visible.count { it.task.description.startsWith("Cite the study") })
        assertEquals(1, controller.visible.count { it.task.description.startsWith("Add the outline") })

        // [utest->dsn~latex-rematch~1]
        // A TODO with a priority, whose text then changes a little in the document: its line follows it.
        runOnIdle { controller.visible.first { it.task.description.startsWith("Add the outline") }.let { controller.replace(it, it.task.edit(priority = 'B')) } }
        documents["/papers/fair/intro.tex"] = "\n\\TODO{Add the outline of the method}"
        runBlocking { controller.refreshLatex() }
        assertTrue(storage.text.trim().lines().last().matches(Regex("\\(B\\) (\\S+ )?Add the outline of the method \\+GarageSale #latex tex:\\w+")), storage.text)
        assertEquals(1, controller.visible.count { it.task.description.startsWith("Add the outline") })

        // [utest->dsn~latex-open~1]
        controller.filter = controller.filter.copy(text = "outline")
        onNodeWithTag("label-latex", useUnmergedTree = true).performClick()
        assertEquals(listOf(Triple("edit {file}:{line}", "/papers/fair/intro.tex", 2)), opened)
    }

    // [utest->dsn~caldav-busy~1]
    // [utest->dsn~caldav-blocks~1]
    @Test
    fun planningAvoidsTheBusyCalendarOfCalDavAndWritesTheBlocksToTheOneThatTakesThePlan() {
        val server = FakeCalDav()
        val setup = CalDavSetup("https://cloud.example.org", "me", "secret", listOf(CalDavCalendar("https://cloud.example.org/work/", "Work", busy = true), CalDavCalendar("https://cloud.example.org/plan/", "Plan", plan = true)))
        val logged = mutableListOf<String>()
        val controller = TodoController(Settings(calDav = setup), { storage }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { 8 * 60 }, calDav = server, log = { message, _ -> logged += message })
        val result = runBlocking { controller.planWithCalendars(controller.planSettings!!, null) }!!
        val (url, window, blocks) = server.synced!!
        assertEquals("https://cloud.example.org/plan/", url)
        assertEquals(LocalDateTime(2026, 11, 12, 8, 0)..LocalDateTime(2026, 12, 3, 0, 0), window)
        assertTrue(blocks.isNotEmpty() && blocks.all { it.start >= LocalDateTime(2026, 11, 26, 0, 0) && it.uid.endsWith("@koppter") }, blocks.toString())
        assertTrue(result.summary.endsWith("Plan: ${blocks.size} blocks written, 0 removed."), result.summary)
        assertEquals(listOf("Work"), controller.viewCalendars.map { it.name })

        // Without the server, the plan is made all the same, and the user learns what is missing.
        server.fails = true
        val offline = runBlocking { controller.planWithCalendars(controller.planSettings!!, null) }!!
        assertEquals(2, offline.problems.count { "no answer" in it }, offline.problems.toString())
        assertTrue(logged.none { "secret" in it || "/plan/" in it }, logged.toString())
    }

    // [utest->dsn~caldav-setup~1]
    // [utest->dsn~caldav-clear~1]
    @Test
    fun theCalendarsOfACalDavServerAreFoundAndChosenInTheSettings() = runComposeUiTest {
        val server = FakeCalDav(fails = true)
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) }, calDav = server)
        setContent { App(controller, "todo.txt") }
        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-tab-integrations").performClick()
        onNodeWithTag("settings-caldav-find").assertIsNotEnabled()
        onNodeWithTag("settings-caldav-server").performScrollTo().performTextInput(" https://cloud.example.org ")
        onNodeWithTag("settings-caldav-user").performScrollTo().performTextInput("me")
        onNodeWithTag("settings-caldav-password").performScrollTo().performTextInput("secret")
        onNodeWithText("••••••").assertExists()
        onNodeWithTag("settings-caldav-find").performScrollTo().performClick()
        waitUntil { onAllNodesWithText("does not accept the username", substring = true).fetchSemanticsNodes().isNotEmpty() }

        server.fails = false
        onNodeWithTag("settings-caldav-find").performScrollTo().performClick()
        waitUntil { onAllNodesWithTag("settings-caldav-plan-1").fetchSemanticsNodes().isNotEmpty() }
        onNodeWithTag("settings-caldav-busy-0").performScrollTo().performClick()
        // One calendar takes the plan: the second choice replaces the first.
        onNodeWithTag("settings-caldav-plan-0").performScrollTo().performClick()
        onNodeWithTag("settings-caldav-plan-1").performScrollTo().performClick()
        onNodeWithTag("settings-caldav-clear").performScrollTo().performClick()
        waitUntil { onAllNodesWithTag("settings-caldav-clear-confirm").fetchSemanticsNodes().isNotEmpty() }
        assertEquals(0, server.cleared)
        onNodeWithTag("settings-caldav-clear-confirm").performClick()
        waitUntil { server.cleared == 1 }
        onNodeWithTag("settings-save").performClick()
        val saved = controller.settings.calDav
        assertEquals("https://cloud.example.org", saved.server)
        assertEquals(listOf(true to false, false to true), saved.calendars.map { it.busy to it.plan })

        // Another server gets neither the calendars nor, through them, the password of the first.
        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-tab-integrations").performClick()
        onNodeWithTag("settings-caldav-server").performScrollTo().performTextInput("x")
        onAllNodesWithTag("settings-caldav-plan-1").assertCountEquals(0)
    }

    // [utest->dsn~outlook-blocks~1]
    // [utest->dsn~outlook-busy~1]
    @Test
    fun planningAvoidsTheAppointmentsOfOutlookAndWritesTheBlocksOfTheWeeksToIt() {
        val meeting = OutlookBusy(LocalDateTime(2026, 11, 12, 0, 0), LocalDateTime(2026, 11, 26, 0, 0), false, BusyStatus.BUSY)
        val outlook = FakeOutlook(appointments = listOf(meeting))
        val controller = TodoController(Settings(outlookWeeks = 4), { storage }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { 8 * 60 }, outlook = outlook)
        val result = runBlocking { controller.planWithCalendars(controller.planSettings!!, null) }!!
        val (window, blocks) = outlook.synced!!
        assertEquals(LocalDateTime(2026, 11, 12, 8, 0)..LocalDateTime(2026, 12, 10, 0, 0), window)
        assertTrue(blocks.isNotEmpty(), result.summary)
        assertTrue(blocks.all { it.subject.endsWith(" [koppter]") && it.start >= window.start && it.start < window.endInclusive })
        // The busy weeks of Outlook stay free of blocks.
        assertTrue(blocks.all { it.start >= meeting.end }, blocks.toString())
        assertTrue(result.summary.endsWith("Outlook: ${blocks.size} blocks added, 0 deleted, 0 kept."), result.summary)

        // With 0 weeks, nothing is written.
        outlook.synced = null
        controller.updateSettings(controller.settings.copy(outlookWeeks = 0))
        runBlocking { controller.planWithCalendars(controller.planSettings!!, null) }
        assertNull(outlook.synced)
    }

    // [utest->dsn~outlook-busy~1]
    @Test
    fun theCalendarsOfFurtherAccountsCountAsBusyButTakeNoBlocks() {
        val lecture = OutlookBusy(LocalDateTime(2026, 11, 12, 0, 0), LocalDateTime(2026, 11, 26, 0, 0), false, BusyStatus.BUSY)
        val outlook = FakeOutlook(accounts = mapOf("me@uni.example" to listOf(lecture)))
        val settings = Settings(outlookWeeks = 4, outlookBusyCalendars = "me@uni.example, ME@uni.example")
        val controller = TodoController(settings, { storage }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { 8 * 60 }, outlook = outlook)
        runBlocking { controller.planWithCalendars(controller.planSettings!!, null) }
        // The default account and the further one, each once.
        assertEquals(listOf(null, "me@uni.example"), outlook.read)
        val (_, blocks) = outlook.synced!!
        assertTrue(blocks.isNotEmpty())
        assertTrue(blocks.all { it.start >= lecture.end }, blocks.toString())
    }

    // [utest->dsn~outlook-accounts-per-host~1]
    // [utest->dsn~plan-outlook-note~1]
    @Test
    fun eachComputerKeepsItsAccountsOfOutlookInTheConfigurationAndThePhoneTellsWhereTheyAreRead() {
        val phone = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        assertNull(phone.planOutlookNote)

        val outlook = FakeOutlook()
        // The device setting counts until the configuration names the computer.
        val office = TodoController(Settings(outlookWeeks = 0, outlookBusyCalendars = "old@company.example"), { storage }, today = { LocalDate(2026, 11, 12) }, outlook = outlook, host = "OFFICE")
        office.updateOutlookAccounts("me@company.example", "boss@company.example")
        val home = TodoController(Settings(outlookWeeks = 0, outlookBusyCalendars = "old@company.example"), { storage }, today = { LocalDate(2026, 11, 12) }, outlook = outlook, host = "HOME")
        home.updateOutlookAccounts("", "")

        assertEquals("me@company.example", office.settingsWithOutlook.outlookCalendar)
        runBlocking { home.planWithCalendars(home.planSettings!!, null) }
        assertEquals(listOf<String?>(null), outlook.read)
        assertEquals("busy, as read from Outlook.", home.planOutlookNote)
        val note = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) }).planOutlookNote!!
        assertTrue(note.startsWith("not counted here. They count once OFFICE or HOME has"), note)
    }

    // [utest->dsn~outlook-mirror-per-host~1]
    // [utest->dsn~outlook-plan-contexts~1]
    // [utest->dsn~outlook-context~1]
    @Test
    fun eachComputerCopiesItsAppointmentsForTheOtherAndWritesTheBlocksOfItsContexts() {
        storage.companions[ConfigFile.NAME] = """
            outlook-plan-contexts:
              "HOME": "@home"
            outlook-context:
              "OFFICE": "@office"
        """.trimIndent() + "\n"
        storage.text += "Feed the cat @home\nCall the landlord @phone\n"
        val conference = OutlookBusy(LocalDateTime(2026, 11, 12, 0, 0), LocalDateTime(2026, 11, 26, 0, 0), false, BusyStatus.BUSY, "Conference")
        val office = TodoController(
            Settings(outlookWeeks = 0, outlookMirror = true), { storage }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { 8 * 60 },
            outlook = FakeOutlook(items = listOf(OutlookItem("00AB", "Answer the mail", null)), appointments = listOf(conference)), host = "OFFICE",
        )
        runBlocking { office.planWithCalendars(office.planSettings!!, null) }
        assertNotNull(storage.companions["calendar-outlook-OFFICE.txt"])
        assertNull(storage.companions[OutlookCalendar.MIRROR])
        runBlocking { office.refreshOutlook() }
        assertEquals(listOf("office"), office.visible.single { Outlook.isItem(it) }.task.contexts)

        val outlook = FakeOutlook()
        val home = TodoController(Settings(outlookWeeks = 4), { storage }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { 8 * 60 }, outlook = outlook, host = "HOME")
        runBlocking { home.planWithCalendars(home.planSettings!!, null) }
        val (_, blocks) = outlook.synced!!
        // The conference of the office is busy at home as well, and only the blocks of @home go to the Outlook at home.
        assertTrue(blocks.isNotEmpty())
        assertTrue(blocks.all { it.start >= conference.end }, blocks.toString())
        assertTrue(blocks.all { "@home" in it.subject }, blocks.toString())
    }

    // [utest->dsn~outlook-mirror~1]
    @Test
    fun theDesktopCopiesTheAppointmentsOfOutlookAndThePhonePlansAroundThem() {
        val meeting = OutlookBusy(LocalDateTime(2026, 11, 12, 0, 0), LocalDateTime(2026, 11, 26, 0, 0), false, BusyStatus.BUSY, "Conference")
        val desktop = TodoController(Settings(outlookWeeks = 0), { storage }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { 8 * 60 }, outlook = FakeOutlook(appointments = listOf(meeting)))
        runBlocking { desktop.planWithCalendars(desktop.planSettings!!, null) }
        // Off by default, as the subjects go into the repository.
        assertNull(storage.companions[OutlookCalendar.MIRROR])
        desktop.updateSettings(desktop.settings.copy(outlookMirror = true))
        runBlocking { desktop.planWithCalendars(desktop.planSettings!!, null) }
        assertEquals("2026-11-12 w46 Thu  00:00-24:00 Conference", storage.companions[OutlookCalendar.MIRROR]!!.lines().first())

        val phone = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { 8 * 60 })
        runBlocking { phone.planWithCalendars(phone.planSettings!!, null) }
        val blocks = CalendarTxt.blocks(storage.companions[CalendarTxt.NAME]!!)
        assertTrue(blocks.isNotEmpty())
        assertTrue(blocks.all { it.date >= LocalDate(2026, 11, 26) }, blocks.toString())
    }

    // [utest->dsn~outlook-mirror~1]
    @Test
    fun withoutOutlookTheWeekShowsTheMirroredAppointmentsReadOnly() = runComposeUiTest {
        storage.companions[OutlookCalendar.MIRROR] = "2026-11-12 w46 Thu  10:00-11:00 Faculty board\n"
        val controller = TodoController(Settings(view = "WEEK"), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }
        waitUntil { onAllNodesWithTag("calendar-appointment", useUnmergedTree = true).fetchSemanticsNodes().size == 1 }
        onNodeWithText("10:00 Faculty board", useUnmergedTree = true).assertExists()
        // Nothing opens it on this device.
        onNodeWithTag("calendar-appointment", useUnmergedTree = true).assertHasNoClickAction()
    }

    // [utest->dsn~settings-dialog~1]
    @Test
    fun theSettingsKeepTheirSizeWhenAnotherTabIsShown() = runDesktopComposeUiTest(width = 1280, height = 720) {
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) }, outlook = FakeOutlook(blocks = 7))
        setContent { App(controller, "todo.txt") }
        onNodeWithTag("open-settings").performClick()
        val file = onNodeWithTag("settings-dialog").getBoundsInRoot()
        for (tab in listOf("tasks", "colors", "integrations")) {
            onNodeWithTag("settings-tab-$tab").performClick()
            assertEquals(file, onNodeWithTag("settings-dialog").getBoundsInRoot(), tab)
        }
    }

    // [utest->dsn~outlook-clear~1]
    @Test
    fun theBlocksOfKoppterAreRemovedFromOutlookAfterTheUserConfirmedTheirNumber() = runComposeUiTest {
        val outlook = FakeOutlook(blocks = 7)
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) }, outlook = outlook)
        setContent { App(controller, "todo.txt") }
        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-tab-integrations").performClick()
        onNodeWithTag("settings-outlook-clear").performScrollTo().performClick()
        waitUntil { onAllNodesWithTag("settings-outlook-clear-confirm").fetchSemanticsNodes().isNotEmpty() }
        onNodeWithText("Remove 7 blocks?").assertExists()
        assertEquals(0, outlook.cleared)
        onNodeWithTag("settings-outlook-clear-confirm").performClick()
        waitUntil { onAllNodesWithTag("settings-outlook-clear-message").fetchSemanticsNodes().isNotEmpty() }
        assertEquals(1, outlook.cleared)
        onNodeWithTag("settings-outlook-clear-message").assertTextEquals("Removed 7 blocks from the calendar of the default account.")

        // Without blocks, there is nothing to confirm.
        onNodeWithTag("settings-outlook-clear").performScrollTo().performClick()
        waitUntil { onAllNodesWithText("There are no blocks of koppter in the calendar of the default account.").fetchSemanticsNodes().isNotEmpty() }
        assertEquals(1, outlook.cleared)
    }

    // [utest->dsn~onenote-tag~1]
    @Test
    fun aPastedLinkOfOneNoteBecomesALabelThatOpensThePage() = runComposeUiTest {
        val opened = mutableListOf<String>()
        val links = object : UriHandler {
            override fun openUri(uri: String) {
                opened += uri
            }
        }
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { CompositionLocalProvider(LocalUriHandler provides links) { App(controller, "todo.txt") } }
        val link = "onenote:https://d.docs.live.net/0123456789ABCDEF/Documents/Work.one#Review&section-id={8D0158A8-979F-4ABA-9DC2-77F6F43A00C8}&page-id={666AC41B-1C96-448D-AF38-3DEF10279206}&end"

        // OneNote copies an address for the browser next to its own link.
        addTask("Read the review https://onedrive.live.com/view.aspx?resid=0123456789ABCDEF%21514904&wd=target%28Work.one%29&end $link")
        assertEquals("Read the review $link", storage.text.trim().lines().last())

        onNodeWithTag("label-onenote", useUnmergedTree = true).performClick()
        assertEquals(listOf(link), opened)
        onNodeWithTag("edit-dialog").assertDoesNotExist()
    }

    // [utest->dsn~context-switcher-tag~1]    @Test
    fun theLabelOfAContextSwitcherTaskSwitchesToItAndAPastedLinkBecomesTheTag() = runComposeUiTest {
        val opened = mutableListOf<String>()
        val links = object : UriHandler {
            override fun openUri(uri: String) {
                if ("missing" in uri) error("no handler")
                opened += uri
            }
        }
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { CompositionLocalProvider(LocalUriHandler provides links) { App(controller, "todo.txt") } }

        // A link in the description of a new task becomes the tag.
        addTask("Review the comments contextswitcher://task/jabref/fix-npe")
        assertEquals("Review the comments cs:jabref/fix-npe", storage.text.trim().lines().last())

        onNodeWithTag("label-cs", useUnmergedTree = true).performClick()
        assertEquals(listOf("contextswitcher://switch/jabref/fix-npe"), opened)
        // The click on the label does not open the task.
        onNodeWithTag("edit-dialog").assertDoesNotExist()

        // The edit dialog has a field for the task; it takes the id or a link and removes the tag when emptied.
        openTask("Review the comments")
        onNodeWithTag("edit-cs").assertTextContains("jabref/fix-npe")
        onNodeWithTag("edit-cs").performTextReplacement("contextswitcher://task/jabref/review")
        onNodeWithTag("edit-save").performClick()
        assertEquals("Review the comments cs:jabref/review", storage.text.trim().lines().last())
        openTask("Review the comments")
        onNodeWithTag("edit-cs").performTextReplacement("")
        onNodeWithTag("edit-save").performClick()
        assertEquals("Review the comments", storage.text.trim().lines().last())
        openTask("Review the comments")
        onNodeWithTag("edit-cs").performTextReplacement("jabref/fix-npe")
        onNodeWithTag("edit-save").performClick()

        controller.add(Task.parse("Call cs:missing"))
        onAllNodesWithTag("label-cs", useUnmergedTree = true)[1].performClick()
        onNodeWithText("Not opened: contextswitcher://switch/missing").assertExists()
    }

    // [utest->dsn~context-switcher-create~1]
    @Test
    fun createAsksForTheCategoryAndMovesTheLinksOfTheTaskToContextSwitcher() = runComposeUiTest {
        val created = mutableListOf<String>()
        var failure: String? = null
        val tasks = object : ContextSwitcherTasks {
            override fun categories() = listOf(ContextSwitcherCategory("admin"), ContextSwitcherCategory("papers", project = "Paper"))
            override fun create(category: ContextSwitcherCategory, task: ContextSwitcherTask): String {
                failure?.let { error(it) }
                created += task.text(category)
                return "${category.name}/${task.name}"
            }
        }
        storage.text = "Read the review https://example.org/r +Paper>Survey\n"
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) }, contextSwitcherTasks = tasks)
        setContent { App(controller, "todo.txt") }
        runOnUiThread { controller.load() }
        fun choose(category: String) {
            onNodeWithTag("edit-cs-create").performScrollTo().performClick()
            waitUntil { onAllNodesWithTag("edit-cs-category-$category").fetchSemanticsNodes().isNotEmpty() }
            // The category of the project above that of the task stands before the others.
            assertTrue(onNodeWithTag("edit-cs-category-papers").getBoundsInRoot().top < onNodeWithTag("edit-cs-category-admin").getBoundsInRoot().top)
            onNodeWithTag("edit-cs-category-$category").performClick()
        }
        onNodeWithText("Read the review", substring = true, useUnmergedTree = true).performTouchInput { click(Offset(5f, 5f)) }

        // A failure leaves the dialog open and the task as it is.
        failure = "the disk is full"
        choose("papers")
        waitUntil { onAllNodesWithTag("edit-cs-message").fetchSemanticsNodes().isNotEmpty() }
        onNodeWithTag("edit-cs-message").assertTextEquals("Not created: the disk is full")
        assertEquals("Read the review https://example.org/r +Paper>Survey", storage.text.trim())

        failure = null
        choose("papers")
        waitUntil { onAllNodesWithTag("edit-dialog").fetchSemanticsNodes().isEmpty() }
        assertEquals("Read the review +Paper>Survey cs:papers/2026-11-12-read-the-review", storage.text.trim())
        assertTrue("https://example.org/r" in created.single())

        // A task that names one already gets no second one.
        openTask("Read the review")
        onNodeWithTag("edit-cs-create").assertIsNotEnabled()
    }

    // [utest->dsn~label-links~1]
    @Test
    fun theMenuOfALabelOpensTheLinkThatTheSettingsGiveIt() = runComposeUiTest {
        val opened = mutableListOf<String>()
        val links = object : UriHandler {
            override fun openUri(uri: String) {
                opened += uri
            }
        }
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { CompositionLocalProvider(LocalUriHandler provides links) { App(controller, "todo.txt") } }

        // Without a link, the menu does not offer to open one.
        onAllNodesWithTag("label-project-GarageSale", useUnmergedTree = true)[0].performMouseInput { rightClick() }
        onNodeWithTag("copy-link").assertExists()
        onNodeWithTag("open-link").assertDoesNotExist()
        onNodeWithTag("copy-link").performClick()

        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-tab-tasks").performClick()
        onNodeWithTag("settings-links").performScrollTo().performTextReplacement("+GarageSale = contextswitcher://switch-category/garage-sale\n@phone = https://example.org/numbers")
        onNodeWithTag("settings-save").performClick()
        assertEquals(true, storage.companions.getValue("koppter.yml").contains("links:\n  \"+GarageSale\": \"contextswitcher://switch-category/garage-sale\""))

        // In the filter panel and at a task.
        onNodeWithTag("filter-project-GarageSale").performMouseInput { rightClick() }
        onNodeWithTag("open-link").assertTextEquals("Open link").performClick()
        onNodeWithTag("link-menu").assertDoesNotExist()
        onAllNodesWithTag("label-context-phone", useUnmergedTree = true)[0].performMouseInput { rightClick() }
        onNodeWithTag("open-link").performClick()
        assertEquals(listOf("contextswitcher://switch-category/garage-sale", "https://example.org/numbers"), opened)
        // Opening the link selects nothing.
        onNodeWithTag("filter-clear").assertIsNotEnabled()

        // The settings show what was entered.
        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-tab-tasks").performClick()
        onNodeWithTag("settings-links").performScrollTo().assertTextContains("+GarageSale = contextswitcher://switch-category/garage-sale\n@phone = https://example.org/numbers")
    }

    // [utest->dsn~links~1]
    @Test
    fun anAddressOfTheWebInATaskOpensInTheBrowser() = runComposeUiTest {
        val opened = mutableListOf<String>()
        val links = object : UriHandler {
            override fun openUri(uri: String) {
                opened += uri
            }
        }
        storage.text += "Read https://example.org/adr/issues/95. +Work\n"
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { CompositionLocalProvider(LocalUriHandler provides links) { App(controller, "todo.txt") } }

        onNode(hasTestTag("task-description") and hasText("Read https://example.org/adr/issues/95."), useUnmergedTree = true).performFirstLinkClick()
        // The full stop ends the sentence, not the address.
        assertEquals(listOf("https://example.org/adr/issues/95"), opened)
        // The click on the address does not open the task.
        onNodeWithTag("edit-dialog").assertDoesNotExist()
    }

    // [utest->dsn~folder-links~1]
    @Test
    fun aPathInATaskOpensTheFolder() = runComposeUiTest {
        val opened = mutableListOf<String>()
        storage.text += "Review C:\\Users\\ada\\theses. +Work\n"
        val controller = TodoController(
            Settings(), { storage }, today = { LocalDate(2026, 11, 12) },
            openFile = { template, path, _ -> opened += "$template|$path" },
        )
        setContent { App(controller, "todo.txt") }

        onNode(hasTestTag("task-description") and hasText("Review C:\\Users\\ada\\theses."), useUnmergedTree = true).performFirstLinkClick()
        assertEquals(listOf("|C:\\Users\\ada\\theses"), opened)
        onNodeWithTag("edit-dialog").assertDoesNotExist()
    }

    // [utest->dsn~links~1]
    @Test
    fun aLongAddressIsCutAndShownAsAWholeWhenThePointerRestsOnIt() = runComposeUiTest {
        val opened = mutableListOf<String>()
        val links = object : UriHandler {
            override fun openUri(uri: String) {
                opened += uri
            }
        }
        val address = "https://example.org/structure/java/blob/master/docs/decisions/0001-use-records.md"
        val cut = "https://example.org/structure/java/blob/master/do\u2026"
        storage.text += "$address\n"
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { CompositionLocalProvider(LocalUriHandler provides links) { App(controller, "todo.txt") } }

        onNodeWithText(cut).assertExists()
        onNodeWithText(address).assertDoesNotExist()
        onNodeWithText(cut).performMouseInput { moveTo(center) }
        mainClock.advanceTimeBy(2_000)
        onNodeWithText(address).assertExists()
        // The pointer beside the address shows nothing.
        onNodeWithText(cut).performMouseInput { moveTo(Offset(width + 40f, centerY)) }
        mainClock.advanceTimeBy(2_000)
        onNodeWithText(address).assertDoesNotExist()
        // The link leads to the whole address, and the file keeps it.
        onNodeWithText(cut).performFirstLinkClick()
        assertEquals(listOf(address), opened)
        assertEquals(address, storage.text.trim().lines().last())

        assertEquals("https://example.org/a", shortened("https://example.org/a"))
    }

    // [utest->dsn~link-titles~1]
    @Test
    fun aSavedAddressShowsTheTitleOfItsPage() = runComposeUiTest {
        val opened = mutableListOf<String>()
        val links = object : UriHandler {
            override fun openUri(uri: String) {
                opened += uri
            }
        }
        val controller = TodoController(
            Settings(), { storage }, today = { LocalDate(2026, 11, 12) },
            fetch = { address -> if ("gone" in address) error("HTTP 404") else "<html><head><title>A [good] read @home</title></head></html>" },
        )
        setContent { CompositionLocalProvider(LocalUriHandler provides links) { App(controller, "todo.txt") } }

        addTask("Read https://example.org/post and https://example.org/gone")
        waitUntil { "[A (good) read home]" in storage.text }
        assertEquals("Read [A (good) read home](https://example.org/post) and https://example.org/gone", storage.text.trim().lines().last())
        onNodeWithText("A (good) read home", substring = true).performFirstLinkClick()
        assertEquals(listOf("https://example.org/post"), opened)
    }

    // [utest->dsn~add-link-titles~1]
    @Test
    fun theEditDialogAddsTheTitlesOfLinks() = runComposeUiTest {
        val body = "Read https://example.org/post https://example.org/gone call tomorrow"
        storage.text += "$body\n"
        val controller = TodoController(
            Settings(), { storage }, today = { LocalDate(2026, 11, 12) },
            fetch = { address -> if ("gone" in address) error("HTTP 404") else "<title>A good read</title>" },
        )
        setContent { App(controller, "todo.txt") }
        openTask("Thank Mom")
        onNodeWithTag("edit-link-titles").assertDoesNotExist()
        onNodeWithTag("edit-cancel").performClick()

        // On the first word: the middle of the description is a link.
        onNodeWithText("call tomorrow", substring = true, useUnmergedTree = true).performTouchInput { click(Offset(5f, 5f)) }
        onNodeWithTag("edit-link-titles").performScrollTo().assertTextEquals("Add titles to links").performClick()
        waitUntil { onAllNodesWithTag("edit-link-titles-message").fetchSemanticsNodes().isNotEmpty() }
        onNodeWithTag("edit-link-titles-message").assertTextEquals("No title for https://example.org/gone: the page cannot be read (HTTP 404)")
        waitForIdle()
        onNodeWithTag("edit-link-titles").assertIsDisplayed()
        // "tomorrow" was not typed now, so it stays a word.
        onNodeWithTag("edit-line").assertTextEquals("Read [A good read](https://example.org/post) https://example.org/gone call tomorrow")
        onNodeWithTag("edit-link-titles").assertTextEquals("Add title to link").assertIsEnabled()
        // The file changes with Save only.
        assertEquals(body, storage.text.trim().lines().last())

        onNodeWithTag("edit-description").performScrollTo().performTextReplacement("https://example.org/post")
        onNodeWithTag("edit-link-titles").performScrollTo().performClick()
        waitUntil { onAllNodesWithTag("edit-link-titles-message").fetchSemanticsNodes().isEmpty() }
        onNodeWithTag("edit-link-titles").assertIsNotEnabled()
        onNodeWithTag("edit-save").performClick()
        assertEquals("[A good read](https://example.org/post)", storage.text.trim().lines().last())
    }

    // [utest->dsn~links~1]
    @Test
    fun anAddressEndsBeforeTheMarkThatFollowsIt() {
        fun addresses(text: String) = webAddresses(text).map { text.substring(it) }
        assertEquals(listOf("https://example.org/a?b=1#c", "http://example.org"), addresses("See https://example.org/a?b=1#c, then (http://example.org)."))
        assertEquals(emptyList(), addresses("Call Mom at 10:00 about ftp://example.org"))
    }

    // [utest->dsn~edit-dialog~1]
    @Test
    fun aKnownNameIsSuggestedByAnyPartOfIt() = runComposeUiTest {
        storage.text += "Read the survey @research>reading\n"
        start()
        openTask("Thank Mom")
        onNodeWithTag("edit-context-add").performScrollTo().performTextInput("rea")
        onNodeWithTag("edit-context-suggest-research>reading").performClick()
        onNodeWithTag("edit-line").assertTextEquals("(A) Thank Mom @phone @research>reading due:2026-11-20")
    }

    // [utest->dsn~new-name-chip~1]
    @Test
    fun typedTextIsANewNameToAddByClickOrEnter() = runComposeUiTest {
        storage.text += "Read the survey @research>reading\n"
        start()
        openTask("Thank Mom")
        onNodeWithTag("edit-context-add").performScrollTo().performTextInput("rea")
        onNodeWithTag("edit-context-new").assertTextEquals("@rea")
        onNodeWithTag("edit-context-new").performClick()
        onNodeWithTag("edit-line").assertTextEquals("(A) Thank Mom @phone @rea due:2026-11-20")
        onNodeWithTag("edit-context-add").performTextInput("UHH")
        onNodeWithTag("edit-context-add").performKeyInput { pressKey(Key.Enter) }
        onNodeWithTag("edit-line").assertTextEquals("(A) Thank Mom @phone @rea @UHH due:2026-11-20")
    }

    // [utest->dsn~search-all-names~1]
    @Test
    fun theTextOfOneFieldFindsNamesOfAllThreeKindsAndOffersANewOneOnlyInItsOwn() = runComposeUiTest {
        storage.text += "Read the survey +research @reading #rest\n"
        start()
        openTask("Thank Mom")
        onNodeWithTag("edit-hashtag-add").performScrollTo().performTextInput("re")
        onNodeWithTag("edit-project-suggest-research").assertExists()
        onNodeWithTag("edit-context-suggest-reading").assertExists()
        onNodeWithTag("edit-hashtag-suggest-rest").assertExists()
        onNodeWithTag("edit-hashtag-new").assertExists()
        onNodeWithTag("edit-project-new").assertDoesNotExist()
        onNodeWithTag("edit-context-new").assertDoesNotExist()
        onNodeWithTag("edit-context-suggest-reading").performScrollTo().performClick()
        onNodeWithTag("edit-line").assertTextEquals("(A) Thank Mom @phone @reading due:2026-11-20")
        onNodeWithTag("edit-hashtag-new").assertDoesNotExist()
    }

    // [utest->dsn~new-name-chip~1]
    @Test
    fun theChipOfOneOfTwoSpellingsAddsThatSpelling() = runComposeUiTest {
        storage.text += "Read the survey @Research\nRead the paper @research\n"
        start()
        openTask("Thank Mom")
        onNodeWithTag("edit-context-add").performScrollTo().performTextInput("res")
        onNodeWithTag("edit-context-suggest-research").performClick()
        onNodeWithTag("edit-line").assertTextEquals("(A) Thank Mom @phone @research due:2026-11-20")
    }

    // [utest->dsn~new-name-chip~1]
    @Test
    fun aNameInAnotherCaseIsTheKnownOne() = runComposeUiTest {
        storage.text += "Read the survey @Research\n"
        start()
        openTask("Thank Mom")
        onNodeWithTag("edit-context-add").performScrollTo().performTextInput("research")
        onNodeWithTag("edit-context-new").assertDoesNotExist()
        onNodeWithTag("edit-context-add").performKeyInput { pressKey(Key.Enter) }
        onNodeWithTag("edit-line").assertTextEquals("(A) Thank Mom @phone @Research due:2026-11-20")
    }

    // [utest->dsn~new-name-chip~1]
    @Test
    fun shiftTabFromTheFieldReachesTheNewNameThenTheFoundOnes() = runComposeUiTest {
        storage.text += "Read the survey @research>reading\n"
        start()
        openTask("Thank Mom")
        onNodeWithTag("edit-context-add").performScrollTo().performClick().performTextInput("rea")
        onNodeWithTag("edit-context-add").performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Tab) } }
        onNodeWithTag("edit-context-new").assertIsFocused()
        onNodeWithTag("edit-context-new").performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Tab) } }
        onNodeWithTag("edit-context-suggest-research>reading").assertIsFocused()
        onNodeWithTag("edit-context-suggest-research>reading").performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag("edit-context-new").assertIsFocused().performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag("edit-context-add").assertIsFocused()
        onNodeWithTag("edit-context-add").performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Tab) } }
        onNodeWithTag("edit-context-new").performKeyInput { pressKey(Key.Enter) }
        onNodeWithTag("edit-line").assertTextEquals("(A) Thank Mom @phone @rea due:2026-11-20")
    }

    // [utest->dsn~edit-dialog~1]
    @Test
    fun onlyTheMostUsedNamesAreChipsAndTheOthersAreBehindMore() = runComposeUiTest {
        storage.text += "A @zz\nB @zz\nC @zz\nD @yy\nE @yy\nF @xx\nG @ww\nH @ww\nI @ww\nJ @ww\n"
        start()
        openTask("Thank Mom")
        onNodeWithTag("edit-context-suggest-ww").assertExists()
        onNodeWithTag("edit-context-suggest-zz").assertExists()
        onNodeWithTag("edit-context-suggest-yy").assertExists()
        onNodeWithTag("edit-context-suggest-xx").assertDoesNotExist()
        onNodeWithTag("edit-context-more").performScrollTo().performClick()
        onNodeWithTag("edit-context-suggest-xx").performScrollTo().performClick()
        onNodeWithTag("edit-line").assertTextEquals("(A) Thank Mom @phone @xx due:2026-11-20")
    }

    // [utest->dsn~edit-related-names~2]
    @Test
    fun theNamesThatBelongToANameOfTheTaskAreMarkedAndOpenTheirList() = runComposeUiTest {
        storage.companions["koppter.yml"] = "project-contexts:\n  \"+Fair\": \"@phone @errands\"\n"
        // Used more often than +Fair and @errands, which are so behind More; the priority keeps the task of +Fair in view of the list.
        storage.text += "A +P1 @c1\nB +P1 @c1\nC +P2 @c2\nD +P2 @c2\nE +P3 @c3\nF +P3 @c3\nG +P3 @phone\n(A) Order the tables +Fair\nBuy tape @errands\n"
        start()
        val related = SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Related")
        val plain = SemanticsMatcher.keyNotDefined(SemanticsProperties.StateDescription)

        // The task has @phone: its project is marked, and the list is open as it would hide it.
        openTask("Thank Mom")
        onNodeWithTag("edit-project-suggest-Fair").assert(related)
        onNodeWithTag("edit-project-suggest-P1").assert(plain)
        onNodeWithTag("edit-project-more").assertTextEquals("Less")
        // No project yet, so no context is marked and the others stay behind More.
        onNodeWithTag("edit-context-suggest-errands").assertDoesNotExist()
        // Less wins over the marked name.
        onNodeWithTag("edit-project-more").performScrollTo().performClick()
        onNodeWithTag("edit-project-suggest-Fair").assertDoesNotExist()
        onNodeWithTag("edit-cancel").performClick()

        // The task has +Fair: its contexts are marked, the one behind More as well.
        openTask("Order the tables")
        onNodeWithTag("edit-context-suggest-errands").assert(related)
        onNodeWithTag("edit-context-suggest-phone").assert(related)
        onNodeWithTag("edit-context-suggest-c1").assert(plain)
        onNodeWithTag("edit-context-more").assertTextEquals("Less")
        onNodeWithTag("edit-project-more").assertTextEquals("More (2)…")
    }

    // [utest->dsn~edit-related-names~2]
    @Test
    fun theContextOfTheEarlierTasksOfAProjectIsMarkedWhenTheProjectIsAdded() = runComposeUiTest {
        storage.text += "x 2026-11-02 Get the flu shot +Vaccination @health\nBook the booster +Vaccination @health\nA @c1\nB @c1\nC @c2\nD @c2\nE @c3\nF @c3\n"
        start()
        val related = SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Related")
        openTask("Thank Mom")
        onNodeWithTag("edit-context-suggest-health").assertDoesNotExist()
        onNodeWithTag("edit-project-suggest-Vaccination").performScrollTo().performClick()
        // Marked, and so in view although less used than the others; not added to the task.
        onNodeWithTag("edit-context-suggest-health").assert(related)
        onNodeWithTag("edit-line").assertTextEquals("(A) Thank Mom +Vaccination @phone due:2026-11-20")
    }

    // [utest->dsn~context-hierarchy~1]
    @Test
    fun aContextBelowAnotherShowsItsLastLevelAndFiltersByAClick() = runComposeUiTest {
        storage.text += "Read the survey @research>reading\nReview a paper @research\n"
        start()
        onAllNodesWithTag("task").assertCountEquals(5)
        // The label shows the last level; the path appears when the pointer rests on it.
        onNode(hasText("@reading") and hasAnyAncestor(hasTestTag("task-labels")), useUnmergedTree = true).assertExists()
        onNodeWithText("@research>reading").assertDoesNotExist()
        onNodeWithTag("label-context-research>reading", useUnmergedTree = true).performMouseInput { moveTo(center) }
        mainClock.advanceTimeBy(2_000)
        onNodeWithText("@research>reading").assertExists()

        // The filter panel shows the contexts as a tree; the upper context includes the lower one.
        onNodeWithTag("filter-context-research").performClick()
        onAllNodesWithTag("task").assertCountEquals(2)
        onNodeWithTag("filter-clear").performScrollTo().performClick()

        // A click on the label of a task shows the tasks of its context and does not open the task.
        onNodeWithTag("label-context-research>reading", useUnmergedTree = true).performClick()
        onNodeWithTag("edit-dialog").assertDoesNotExist()
        onAllNodesWithTag("task").assertCountEquals(1)
        onNodeWithTag("filter-context-research>reading").assertIsOn()
    }

    // [utest->dsn~project-hierarchy~1]
    @Test
    fun aProjectBelowAnotherShowsItsLastLevelAndTheFilterPanelShowsATree() = runComposeUiTest {
        storage.text += "Outline the related work +papers>survey\nPick a venue +papers\n"
        start()
        onAllNodesWithTag("task").assertCountEquals(5)
        // The label shows the last level.
        onNodeWithTag("label-project-papers>survey", useUnmergedTree = true).assertExists()
        onAllNodesWithText("+survey").assertCountEquals(2)
        // The upper project includes the lower one; selected, a project shows its path.
        onNodeWithTag("filter-project-papers").performClick()
        onAllNodesWithTag("task").assertCountEquals(2)
        onNodeWithTag("filter-project-papers").performClick()
        onNodeWithTag("filter-project-papers>survey").performClick()
        onAllNodesWithTag("task").assertCountEquals(1)
        onNodeWithText("+papers>survey \u00d7").assertExists()
        onNodeWithTag("filter-clear").performScrollTo().performClick()

        // A click on the label of a task shows the tasks of its project and does not open the task.
        onNodeWithTag("label-project-papers", useUnmergedTree = true).performClick()
        onNodeWithTag("edit-dialog").assertDoesNotExist()
        onAllNodesWithTag("task").assertCountEquals(2)
        onNodeWithTag("filter-project-papers").assertIsOn()
    }

    // [utest->dsn~priority-names~1]
    @Test
    fun prioritiesAreShownAndTypedWithTheNamesFromTheSettingsAndTheFileKeepsTheLetters() = runComposeUiTest {
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }
        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-tab-tasks").performClick()
        onNodeWithTag("settings-board-columns").performScrollTo().performTextReplacement("High = (>3)\nTop = (A)")
        // The third scale offered: the first steps of the Fibonacci sequence.
        onNodeWithTag("settings-priorities-preset-2").performScrollTo().performClick()
        onNodeWithTag("settings-priorities").assertTextContains("A = 1\nB = 2\nC = 3\nD = 5\nE = 8")
        onNodeWithTag("settings-save").performClick()
        // A filter names a priority by its name or by its letter; the settings keep what was typed.
        assertEquals("High = (>3)\nTop = (A)", controller.boardColumnsText)
        controller.groupKey = null
        assertEquals(
            listOf("High" to listOf("Thank Mom", "Schedule pickup"), "Top" to listOf("Thank Mom")),
            controller.groups.map { group -> group.title to group.entries.map { it.task.description } },
        )
        assertEquals(true, storage.companions.getValue("koppter.yml").contains("priorities:\n  \"A\": \"1\""))

        controller.add(Task.parse("(D) Buy milk @shop"))
        onNode(hasText("5") and hasAnyAncestor(hasTestTag("task-labels")), useUnmergedTree = true).assertExists()

        openTask("Buy milk")
        onNodeWithTag("edit-priority-D").assertTextEquals("5")
        onNodeWithTag("edit-priority-F").assertDoesNotExist()
        onNodeWithTag("edit-priority-E").performClick()
        onNodeWithTag("edit-save").performClick()
        assertEquals("(E) Buy milk @shop", storage.text.trim().lines().last())
    }

    // [utest->dsn~share-actions~1]
    @Test
    fun aShareActionFromTheSettingsMakesATaskOfSharedText() = runComposeUiTest {
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }
        // [utest->dsn~config-defaults~1]
        // Without actions in the configuration, the default ones are there, and the settings show them.
        // The first one takes the shared text as it is, and the other one is there to choose.
        assertEquals("Added (inbox): An article", controller.share("An article"))
        assertEquals("(D) An article", storage.text.trim().lines().last())
        assertEquals("Added (reading): A paper", controller.share("A paper", "reading"))
        assertEquals("(D) A paper @research>reading due:2026-11-26 dur:1h", storage.text.trim().lines().last())
        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-tab-tasks").performClick()
        onNodeWithTag("settings-share-actions").performScrollTo().assertTextContains("inbox = {}\nreading = {} @research>reading due:2w dur:1h")
        // With the field cleared, there is no action, and the shared text is the task.
        onNodeWithTag("settings-share-actions").performTextReplacement("")
        onNodeWithTag("settings-save").performClick()
        assertEquals("Added: A book", controller.share("A book"))
        assertEquals("(D) A book", storage.text.trim().lines().last())

        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-tab-tasks").performClick()
        onNodeWithTag("settings-share-actions").performScrollTo().performTextInput("inbox = @inbox\nreading = {} @research>reading due:2w dur:1h")
        onNodeWithTag("settings-save").performClick()
        assertEquals(true, storage.companions.getValue("koppter.yml").contains("share-actions:"))

        assertEquals("Added (reading): https://example.org/article", controller.share("https://example.org/article", "reading"))
        assertEquals("(D) https://example.org/article @research>reading due:2026-11-26 dur:1h", storage.text.trim().lines().last())
        // A title that no action has, and no title, apply the first action.
        assertEquals("Added (inbox): Milk", controller.share("Milk", "gone"))
        assertEquals("(D) Milk @inbox", storage.text.trim().lines().last())

        // A priority behind the shared text would be text of the task: the field tells it, and saving stays possible.
        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-tab-tasks").performClick()
        onNodeWithTag("settings-share-actions-problem", useUnmergedTree = true).assertDoesNotExist()
        onNodeWithTag("settings-share-actions").performScrollTo().performTextReplacement("reading = {} (D) @reading")
        onNodeWithTag("settings-share-actions-problem", useUnmergedTree = true)
            .assertTextEquals("(D) becomes text of the task, as it is not at the start. Write: reading = (D) {} @reading")
        onNodeWithTag("settings-save").assertIsEnabled()
        onNodeWithTag("settings-share-actions").performTextReplacement("reading = (D) {} @reading")
        onNodeWithTag("settings-share-actions-problem", useUnmergedTree = true).assertDoesNotExist()
    }

    // [utest->dsn~overview~1]
    @Test
    fun theOverviewShowsTheStateOfEachContextAndItsTasksByUrgency() = runComposeUiTest {
        storage.text += "Sweep the floor @home due:2026-11-07\nWater the plants @home\n"
        start()
        onNodeWithTag("overview-switch").performClick()
        onNodeWithTag("overview-home").assertExists()
        onNodeWithTag("overview-phone").assertExists()
        onNodeWithTag("overview-none").assertExists()
        onNodeWithText("1 overdue").assertExists()

        onNodeWithTag("overview-home").performClick()
        onAllNodesWithTag("overview-task").assertCountEquals(2)
        onNodeWithText("5 days overdue").assertExists()
        // A click on a task opens it.
        onNodeWithText("Sweep the floor").performClick()
        onNodeWithTag("edit-dialog").assertExists()
        onNodeWithTag("edit-cancel").performClick()
        // A task is completed where it is shown.
        onAllNodesWithTag("task-done")[1].performClick()
        assertEquals(true, storage.text.lines().any { it.startsWith("x ") && "Water the plants" in it })
        onAllNodesWithTag("overview-task").assertCountEquals(1)
        onNodeWithTag("overview-back").performClick()
        onNodeWithTag("overview-phone").assertExists()

        // The tiles stand for contexts, projects or hashtags, and one of the three is always chosen.
        onNodeWithTag("group-CONTEXT").assertIsSelected()
        onNodeWithTag("group-PRIORITY").assertDoesNotExist()
        onNodeWithTag("overview-home").performClick()
        onNodeWithTag("group-PROJECT").performClick()
        // The tiles again, not the tasks of the tile that was open.
        onNodeWithTag("overview-GarageSale").assertExists()
        onNodeWithTag("overview-home").assertDoesNotExist()
        onNodeWithText("No project").assertExists()
        onNodeWithTag("group-PROJECT").performClick()
        onNodeWithTag("group-PROJECT").assertIsSelected()
        onNodeWithTag("group-HASHTAG").performClick()
        onNodeWithText("No hashtag").assertExists()
    }

    // [utest->dsn~plan-dialog~1]
    @Test
    fun thePlanDialogShowsWhatTheConfigurationHoldsAndWhatWasSaved() = runComposeUiTest {
        storage.companions["koppter.yml"] = """
            time-maps:
              "General": "Mon-Fri 08:00-12:00 13:00-17:00"
            context-time-maps:
              "@home": "General"
            barriers:
              "default": "year"
            limits:
              "+GarageSale": "block 45m"
        """.trimIndent() + "\n"
        start()
        onNodeWithTag("open-plan").performClick()
        onNodeWithTag("plan-map-General").assertTextContains("Mon-Fri 08:00-12:00 13:00-17:00")
        for (heading in listOf("Time maps", "Time maps of contexts", "Barriers", "Limits", "Sideline")) onNodeWithText(heading).assertExists()
        // An empty field shows an example without the focus.
        onNodeWithText("Birthday").assertExists()
        onNodeWithText("@hobby = max 5h/week", substring = true).assertDoesNotExist()
        onNodeWithTag("plan-context-maps").assertTextContains("@home = General")
        onNodeWithTag("plan-barriers").assertTextContains("default = year")
        onNodeWithTag("plan-limits").assertTextContains("+GarageSale = block 45m")

        // What is saved is there when the dialog is opened again.
        onNodeWithTag("plan-barriers").performScrollTo().performTextReplacement("default = month")
        onNodeWithTag("plan-update").performClick()
        onNodeWithTag("plan-close").performClick()
        onNodeWithTag("open-plan").performClick()
        onNodeWithTag("plan-barriers").assertTextContains("default = month")
        onNodeWithTag("plan-map-General").assertTextContains("Mon-Fri 08:00-12:00 13:00-17:00")
    }

    // [utest->dsn~time-map-editor~1]
    @Test
    fun aTimeMapIsPaintedOnTheDaysOfAWeek() = runComposeUiTest {
        start()
        onNodeWithTag("open-plan").performClick()
        addTimeMap("General", "Mon-Fri 08:00-12:00 13:00-17:00")
        addTimeMap("Evenings", "Mon-Thu 19:00-21:00")
        onNodeWithTag("plan-map-General").performClick()
        onNodeWithTag("time-map-paint-yellow").performClick()
        // The grid scrolls below the heading of the dialog: the drag starts once it rests.
        onNodeWithTag("time-map-grid").performScrollTo()
        waitForIdle()
        // Down on Monday from eight o'clock to a quarter to ten: the quarters of an hour that the drag touches.
        onNodeWithTag("time-map-grid").performTouchInput {
            swipe(Offset(width / 14f, height * 32.5f / 96), Offset(width / 14f, height * 39.5f / 96))
        }
        onNodeWithTag("time-map-definition").performScrollTo().assertTextContains("Mon 10:00-12:00 13:00-17:00, Tue-Fri 08:00-12:00 13:00-17:00, Mon 08:00-10:00 yellow")
        // The mouse over a block shows when it begins and ends.
        onNodeWithTag("time-map-grid").performMouseInput { moveTo(Offset(width / 14f, height * 34.5f / 96)) }
        onNodeWithTag("time-map-block").onChild().assertTextEquals("Mon 08:00-10:00")
        onNodeWithTag("time-map-grid").performMouseInput { moveTo(Offset(width * 3 / 14f, height * 34.5f / 96)) }
        onNodeWithTag("time-map-block").onChild().assertTextEquals("Tue 08:00-12:00")
        // An empty cell has no block.
        onNodeWithTag("time-map-grid").performMouseInput { moveTo(Offset(width * 3 / 14f, height * 2.5f / 96)) }
        onNodeWithTag("time-map-block").assertDoesNotExist()
        // The test input takes touches again only once the mouse has left.
        onNodeWithTag("time-map-grid").performMouseInput { exit() }
        onNodeWithTag("time-map-revert").performScrollTo().performClick()
        onNodeWithTag("time-map-definition").performScrollTo().assertTextContains("Mon-Fri 08:00-12:00 13:00-17:00")
        onNodeWithTag("time-map-paint-black").performScrollTo().performClick()
        onNodeWithTag("time-map-grid").performTouchInput { click(Offset(width * 13f / 14, height * 80.5f / 96)) }
        // A second click with the same color takes it away again; the brush covers half an hour.
        onNodeWithTag("time-map-grid").performTouchInput { click(Offset(width * 13f / 14, height * 81.5f / 96)) }
        assertEquals("Mon-Fri 08:00-12:00 13:00-17:00", onNodeWithTag("time-map-definition").fetchSemanticsNode().config[SemanticsProperties.EditableText].text)
        onNodeWithTag("time-map-grid").performTouchInput { click(Offset(width * 13f / 14, height * 80.5f / 96)) }
        onNodeWithTag("time-map-save").performClick()
        onNodeWithTag("time-map-editor").assertDoesNotExist()
        // The other map stays as it was typed.
        onNodeWithTag("plan-map-General").assertTextContains("Mon-Fri 08:00-12:00 13:00-17:00, Sun 20:00-20:30 black")
        onNodeWithTag("plan-map-Evenings").assertTextContains("Mon-Thu 19:00-21:00")

        // A typed definition shows on the grid.
        onNodeWithTag("plan-map-Evenings").performClick()
        onNodeWithTag("time-map-definition").performScrollTo().performTextReplacement("Sun 20:00-20:15 black")
        onNodeWithTag("time-map-paint-erase").performScrollTo().performClick()
        onNodeWithTag("time-map-grid").performTouchInput { click(Offset(width * 13f / 14, height * 80.5f / 96)) }
        onNodeWithTag("time-map-save").assertIsNotEnabled()
        onNodeWithTag("time-map-definition").performScrollTo().assertTextContains("A map needs times.")
        onNodeWithTag("time-map-cancel").performClick()
    }

    // [utest->dsn~time-map-editor~1]
    @Test
    fun aTimeMapOnDatesIsAddedRenamedAndDeleted() = runComposeUiTest {
        start()
        onNodeWithTag("open-plan").performClick()
        addTimeMap("General", "Mon-Fri 08:00-17:00")
        // The same name twice is one map.
        onNodeWithTag("plan-add-map").performClick()
        onNodeWithTag("time-map-name").performTextInput("General")
        onNodeWithTag("time-map-definition").performScrollTo().performTextInput("Mon 08:00-09:00")
        onNodeWithTag("time-map-save").assertIsNotEnabled()
        // On dates, no times are none.
        onNodeWithTag("time-map-definition").performScrollTo().performTextClearance()
        onNodeWithTag("time-map-dates").performTextInput("2026-12-25")
        onNodeWithTag("time-map-save").performClick()
        onNodeWithTag("plan-map-General 2026-12-25").assertTextContains("none")
        onNodeWithTag("plan-map-General 2026-12-25").performClick()
        onNodeWithTag("time-map-dates").performTextReplacement("2026-12-24..2026-12-26")
        onNodeWithTag("time-map-save").performClick()
        onNodeWithTag("plan-map-General 2026-12-25").assertDoesNotExist()
        onNodeWithTag("plan-map-General 2026-12-24..2026-12-26").performClick()
        // A chosen date goes in at the cursor, at the end after a replacement.
        onNodeWithTag("time-map-dates").performTextReplacement("2026-12-24 ")
        onNodeWithTag("time-map-pick-date").performClick()
        onAllNodesWithText(" 15, ", substring = true, useUnmergedTree = true).onFirst().performClick()
        onNodeWithTag("time-map-date-ok").performClick()
        val picked = onNodeWithTag("time-map-dates").fetchSemanticsNode().config[SemanticsProperties.EditableText].text
        assertTrue(Regex("2026-12-24 \\d{4}-\\d{2}-15").matches(picked), picked)
        onNodeWithTag("time-map-cancel").performClick()
        onNodeWithTag("plan-map-General 2026-12-24..2026-12-26").performClick()
        onNodeWithTag("time-map-delete").performScrollTo().performClick()
        onNodeWithTag("plan-map-General 2026-12-24..2026-12-26").assertDoesNotExist()
        onNodeWithTag("plan-map-General").assertTextContains("Mon-Fri 08:00-17:00")
    }

    // [utest->dsn~time-map-editor~1]
    @Test
    fun aSavedTimeMapStaysAfterCloseWithoutPlanning() = runComposeUiTest {
        start()
        onNodeWithTag("open-plan").performClick()
        addTimeMap("General", "Mon-Fri 08:00-17:00")
        onNodeWithTag("plan-close").performClick()
        onNodeWithTag("discard-dialog").assertDoesNotExist()
        assertTrue("Mon-Fri 08:00-17:00" in storage.companions.getValue("koppter.yml"))
        onNodeWithTag("open-plan").performClick()
        onNodeWithTag("plan-map-General").assertTextContains("Mon-Fri 08:00-17:00")
    }

    private fun ComposeUiTest.addTimeMap(name: String, definition: String) {
        onNodeWithTag("plan-add-map").performScrollTo().performClick()
        onNodeWithTag("time-map-name").performTextInput(name)
        onNodeWithTag("time-map-definition").performScrollTo().performTextInput(definition)
        onNodeWithTag("time-map-save").performClick()
    }

    // [utest->dsn~holidays~1]
    @Test
    fun theHolidaysOfAStateAreAddedToTheFirstMap() = runComposeUiTest {
        start()
        onNodeWithTag("open-plan").performClick()
        addTimeMap("General", "Mon-Fri 08:00-17:00")
        onNodeWithTag("plan-add-holidays").performClick()
        onNodeWithTag("plan-holidays-BY").performClick()
        onNodeWithTag(
            "plan-map-General 2026-12-25 2026-12-26 2027-01-01 2027-01-06 2027-03-26 2027-03-29 2027-05-01 2027-05-06 " +
                "2027-05-17 2027-05-27 2027-10-03 2027-11-01 2027-12-25 2027-12-26",
        ).assertTextContains("none")
    }

    // [utest->dsn~plan-dialog~1]
    // [utest->dsn~plan-names~1]
    @Test
    fun twoTasksWithTheSameTextHaveTheirOwnBlocksAndStates() = runComposeUiTest {
        // The second lecture is due tomorrow and is planned in time; the first one was due yesterday.
        storage.text = "Prepare the lecture @home dur:1h due:2026-11-11\nPrepare the lecture @home dur:1h due:2026-11-13\n"
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { 9 * 60 + 5 })
        setContent { App(controller, "todo.txt") }
        onNodeWithTag("open-plan").performClick()
        addTimeMap("General", "Mon-Fri 08:00-12:00 13:00-17:00")
        onNodeWithTag("plan-update").performClick()
        onNodeWithTag("plan-summary").performScrollTo().assertTextEquals("Planned 2 tasks until 2026-11-12.")
        assertEquals(
            "2026-11-12 w46 Thu  09:15-10:15 Prepare the lecture @home (due 2026-11-11). 10:15-11:15 Prepare the lecture @home (due 2026-11-13)\n",
            storage.companions.getValue("calendar.txt"),
        )
        // What tells the tasks apart is in the plan only.
        assertEquals("Prepare the lecture @home dur:1h due:2026-11-11\nPrepare the lecture @home dur:1h due:2026-11-13\n", storage.text)
        onNodeWithTag("plan-close").performClick()
        onAllNodesWithTag("plan-LATE", useUnmergedTree = true).assertCountEquals(1)
        onAllNodesWithTag("plan-FITS", useUnmergedTree = true).assertCountEquals(1)

        // The week names the blocks as the plan does, and each block opens its own task.
        onNodeWithTag("week-switch").performClick()
        onNodeWithText("09:15 Prepare the lecture (due 2026-11-11)").assertExists()
        onNodeWithText("10:15 Prepare the lecture (due 2026-11-13)").performClick()
        onNodeWithTag("edit-due").assertTextContains("2026-11-13")
    }

    // [utest->dsn~plan-unplaced~1]
    @Test
    fun thePlanDialogKeepsTheTasksThatDoNotFitAndOpensThem() = runComposeUiTest {
        storage.text = "Thank Mom @phone dur:1h\nPaint the fence @home dur:2000h\nBuild a boat dur:2000h\n"
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { 9 * 60 })
        setContent { App(controller, "todo.txt") }
        onNodeWithTag("open-plan").performClick()
        onNodeWithTag("plan-unplaced-help").assertDoesNotExist()
        onNodeWithTag("plan-update").performClick()
        onAllNodesWithTag("plan-unplaced").assertCountEquals(2)

        onNodeWithTag("plan-close").performClick()
        onNodeWithTag("open-plan").performClick()
        onNodeWithTag("plan-unplaced-help").assertIsDisplayed()
        onAllNodesWithTag("plan-unplaced").assertCountEquals(2)

        // The task opens above the dialog, which keeps what was typed and not saved.
        onNodeWithTag("plan-barriers").performScrollTo().performTextInput("default = year")
        onAllNodesWithTag("plan-unplaced")[0].assertTextContains("Paint the fence", substring = true).performScrollTo().performClick()
        onNodeWithTag("edit-dialog").assertIsDisplayed()
        onNodeWithTag("edit-cancel").performClick()
        onNodeWithTag("plan-barriers").assertTextContains("default = year")

        // A task that was completed since is no longer listed.
        runOnIdle { controller.toggle(controller.file.entries.first { it.task.description == "Paint the fence" }) }
        onNodeWithTag("plan-unplaced").assertTextEquals("Build a boat (barrier\u00A02026-12-31)")
    }

    // [utest->dsn~plan-state~1]
    @Test
    fun planningWritesTheCalendarAndMarksTheTasksWithTheStateOfTheirPlan() = runComposeUiTest {
        storage.text = "(A) Thank Mom @phone dur:1h due:2026-11-12\nPost signs +GarageSale dur:2h\nPaint the fence @home dur:200h\nLearn to sail t:2027-06-01\n"
        // A Thursday, at 09:05.
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { 9 * 60 + 5 })
        setContent { App(controller, "todo.txt") }
        // Nothing was planned yet: no task carries a mark.
        onAllNodesWithTag("plan-LATE", useUnmergedTree = true).assertCountEquals(0)

        onNodeWithTag("open-plan").performClick()
        addTimeMap("General", "Mon-Fri 08:00-12:00 13:00-17:00")
        addTimeMap("Evenings", "General 15:00-17:00 Noday")
        onNodeWithTag("plan-context-maps").performTextInput("@home = Evenings")
        onNodeWithTag("plan-barriers").performScrollTo().performTextInput("default = year\n@home = week")
        onNodeWithTag("plan-limits").performScrollTo().performTextInput("+GarageSale = block 45m, max 1h/day")
        onNodeWithTag("plan-update").performClick()

        onNodeWithTag("plan-summary").performScrollTo().assertTextEquals("Planned 2 tasks until 2026-11-13.")
        onNodeWithTag("plan-problem").assertTextEquals("Evenings: \"Noday\" is neither days nor times")
        onNodeWithTag("plan-unplaced").assertTextEquals("Paint the fence @home (barrier\u00A02026-11-15)")
        assertEquals(
            // An hour of the garage sale a day.
            "2026-11-12 w46 Thu  09:15-10:15 Thank Mom @phone. 10:15-11:15 Post signs +GarageSale\n" +
                "2026-11-13 w46 Fri  08:00-09:00 Post signs +GarageSale\n",
            storage.companions.getValue("calendar.txt"),
        )
        assertEquals("Update the plan", storage.changes.last())
        assertEquals(true, storage.companions.getValue("koppter.yml").contains("time-maps:\n  \"General\": \"Mon-Fri 08:00-12:00 13:00-17:00\""))
        assertEquals(true, storage.companions.getValue("koppter.yml").contains("limits:\n  \"+GarageSale\": \"block 45m, max 1h/day\""))
        // The todo.txt file is not changed by planning.
        assertEquals(4, storage.text.trim().lines().size)
        onNodeWithTag("plan-close").performClick()
        // A task whose threshold date lies behind its barrier is neither planned nor reported, and carries no mark.
        onNodeWithTag("filter-future").performClick()
        onNodeWithText("Learn to sail").assertExists()
        onAllNodesWithTag("plan-LATE", useUnmergedTree = true).assertCountEquals(1)

        // Due today and planned for today: tight. Without due date: fits. Not planned: late.
        onNodeWithTag("plan-TIGHT", useUnmergedTree = true).assertExists()
        onNodeWithTag("plan-FITS", useUnmergedTree = true).assertExists()
        onNodeWithTag("plan-LATE", useUnmergedTree = true).assertExists()
        // The dialog shows the saved settings again.
        onNodeWithTag("open-plan").performClick()
        onNodeWithTag("plan-context-maps").assertTextContains("@home = Evenings")
    }

    // [utest->dsn~due-unplanned-today-first~1]
    @Test
    fun theTasksDueTodayComeBeforeTheOverdueOnesInTheAgenda() {
        storage.text = "(A) Pay the bill due:2026-11-10\nTake out the trash due:2026-11-12\n(B) Call Mom due:2026-11-11\n"
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        assertEquals(listOf("Take out the trash", "Pay the bill", "Call Mom"), controller.dueUnplanned.map { it.task.description })
    }

    // [utest->dsn~replan-on-completion~1]
    @Test
    fun completingATaskWithABlockTodayGivesItsTimeToATaskThatIsDueWithoutOne() = runComposeUiTest {
        storage.text = "(A) Thank Mom @phone dur:1h due:2026-11-12\n(B) Post signs dur:1h due:2026-11-12\n"
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { 9 * 60 })
        setContent { App(controller, "todo.txt") }
        controller.plan(PlanSettings("General = Mon-Fri 09:00-10:00", "", ""))
        onNodeWithTag("today-switch").performClick()
        onNodeWithTag("agenda-due").assertExists()

        onAllNodesWithTag("task-done")[0].performClick()
        waitUntil { !storage.companions.getValue("calendar.txt").contains("Thank Mom") }
        assertEquals("2026-11-12 w46 Thu  09:00-10:00 Post signs\n", storage.companions.getValue("calendar.txt"))
        onNodeWithTag("agenda-due").assertDoesNotExist()

        // [utest->dsn~undo-completion~1]
        onNodeWithText("Undo").performClick()
        waitUntil { storage.companions.getValue("calendar.txt").contains("Thank Mom") }
        assertEquals("2026-11-12 w46 Thu  09:00-10:00 Thank Mom @phone\n2026-11-13 w46 Fri  09:00-10:00 Post signs\n", storage.companions.getValue("calendar.txt"))
    }

    // [utest->dsn~stale-blocks~1]
    @Test
    fun aBlockWhoseTaskChangedSincePlanningIsMarkedAndPlanAgainGivesItItsTask() = runComposeUiTest {
        storage.text = "(A) Thank Mom dur:1h\n"
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { 9 * 60 })
        controller.load()
        controller.plan(PlanSettings("General = Mon-Fri 09:00-10:00", "", ""))
        // Edited elsewhere after planning: the plan still names the old text.
        storage.text = "(A) Thank Mom @phone dur:1h\n"
        controller.load()
        setContent { App(controller, "todo.txt") }
        onNodeWithTag("today-switch").performClick()
        onNodeWithTag("agenda-stale").assertExists()
        onNodeWithText("1 block changed since planning").assertExists()
        onNodeWithTag("agenda-stale-block").assertTextEquals("Thank Mom · changed since planning")
        onNodeWithTag("agenda-worked").assertDoesNotExist()

        onNodeWithTag("agenda-plan-again").performClick()
        waitUntil { storage.companions.getValue("calendar.txt").contains("Thank Mom @phone") }
        onNodeWithTag("agenda-stale").assertDoesNotExist()
        onNodeWithTag("agenda-stale-block").assertDoesNotExist()
        onNodeWithTag("agenda-plan-problem").assertDoesNotExist()
        onNodeWithTag("agenda-worked").assertExists()
        assertEquals("(A) Thank Mom @phone dur:1h\n", storage.text)
    }

    // [utest->dsn~android-block-notification~3]
    @Test
    fun postponingKeepsTheTaskBehindItsBlockInTheNextPlansAndNotTodayLeavesItForTomorrow() {
        storage.text = "(A) Thank Mom dur:1h\n(B) Post signs dur:1h\n"
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { 9 * 60 })
        controller.load()
        controller.plan(PlanSettings("General = Mon-Fri 09:00-12:00", "", ""))

        runBlocking { controller.postpone(controller.entryNamed("Thank Mom")!!, 10 * 60) }
        assertEquals("(A) Thank Mom dur:1h t:2026-11-12 after:10:00\n(B) Post signs dur:1h\n", storage.text)
        assertEquals("2026-11-12 w46 Thu  09:00-10:00 Post signs. 10:00-11:00 Thank Mom\n", storage.companions.getValue("calendar.txt"))
        // A plan from now on keeps the postponement.
        runBlocking { controller.planWithCalendars(controller.planSettings!!, null) }
        assertEquals("2026-11-12 w46 Thu  09:00-10:00 Post signs. 10:00-11:00 Thank Mom\n", storage.companions.getValue("calendar.txt"))

        runBlocking { controller.notToday(controller.entryNamed("Thank Mom")!!) }
        assertEquals("(A) Thank Mom dur:1h t:2026-11-13\n(B) Post signs dur:1h\n", storage.text)
        assertEquals(
            "2026-11-12 w46 Thu  09:00-10:00 Post signs\n2026-11-13 w46 Fri  09:00-10:00 Thank Mom\n",
            storage.companions.getValue("calendar.txt"),
        )
    }

    // [utest->dsn~agenda~1]
    @Test
    fun theAgendaShowsTheBlocksOfTheNextDaysAndWhatIsDueWithoutABlock()= runComposeUiTest {
        storage.text += "Sweep the floor due:2026-11-12\n"
        storage.companions["calendar.txt"] = """
            2026-11-11 w46 Wed  09:00-09:30 Yesterday
            2026-11-12 w46 Thu  09:00-09:30 Schedule pickup +GarageSale @phone. 10:00-10:30 A task that is gone
            2026-11-13 w46 Fri  09:00-10:00 Thank Mom @phone
            2026-11-25 w48 Wed  09:00-10:00 Post signs +GarageSale
        """.trimIndent() + "\n"
        start()
        onNodeWithTag("agenda-switch").performClick()

        onNodeWithTag("agenda-day-2026-11-12").assertTextEquals("Today · Thu 2026-11-12")
        onNodeWithTag("agenda-day-2026-11-13").assertTextEquals("Tomorrow · Fri 2026-11-13")
        // The day after tomorrow is shown without a block; a later day without a block is left out, as are the days after the week.
        onNodeWithTag("agenda-day-2026-11-14").assertExists()
        onNodeWithTag("agenda-day-2026-11-15").assertDoesNotExist()
        onAllNodesWithTag("agenda-block").assertCountEquals(3)
        // A block whose task is gone still tells what was planned.
        onNodeWithText("A task that is gone · changed since planning").assertExists()
        // Due today, but planned for no time of today.
        onNodeWithTag("agenda-due").assertExists()
        onNodeWithText("Sweep the floor").assertExists()

        // The tasks are completed where they are shown.
        onAllNodesWithTag("task-done")[0].performClick()
        assertEquals(true, storage.text.lines().any { it.startsWith("x ") && "Schedule pickup" in it })
    }

    // [utest->dsn~time-tracking~1]
    @Test
    fun theClockOfATaskRunsUntilItIsStoppedOrAnotherOneStarts() = runComposeUiTest {
        storage.companions["calendar.txt"] = """
            2026-11-12 w46 Thu  09:00-09:30 Schedule pickup +GarageSale @phone
            2026-11-12 w46 Thu  09:30-10:00 Post signs +GarageSale
        """.trimIndent() + "\n"
        var minute = 9 * 60
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { minute })
        setContent { App(controller, "todo.txt") }
        onNodeWithTag("agenda-switch").performClick()

        onAllNodesWithTag("clock-start")[0].performClick()
        assertTrue(storage.text.lines().any { "Schedule pickup" in it && "started:2026-11-12T09:00" in it })
        onNodeWithTag("running-clock").assertExists()
        // Starting another task stops the first one, which gets its time.
        minute = 9 * 60 + 25
        onAllNodesWithTag("clock-start")[0].performClick()
        assertTrue(storage.text.lines().any { "Schedule pickup" in it && "spent:25m" in it && "started:" !in it })
        assertEquals(1, storage.text.lines().count { "started:2026-11-12T09:25" in it })
        minute = 10 * 60
        onNodeWithTag("running-clock-stop").performClick()
        assertTrue("started:" !in storage.text)
        assertTrue(storage.text.lines().any { "spent:35m" in it })
        onNodeWithTag("running-clock").assertDoesNotExist()
    }

    // [utest->dsn~time-log~1]
    @Test
    fun theTimesWorkedAndAwayGoIntoTheTimeLog() = runComposeUiTest {
        storage.companions["calendar.txt"] = """
            2026-11-12 w46 Thu  09:00-09:30 Schedule pickup +GarageSale @phone
        """.trimIndent() + "\n"
        var minute = 9 * 60
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { minute })
        setContent { App(controller, "todo.txt") }
        onNodeWithTag("agenda-switch").performClick()

        onAllNodesWithTag("clock-start")[0].performClick()
        // Away stops the clock that runs.
        minute = 9 * 60 + 20
        onNodeWithTag("go-away").performClick()
        onNodeWithTag("running-clock").assertDoesNotExist()
        onNodeWithTag("away-bar").assertExists()
        onNodeWithTag("go-away").assertDoesNotExist()
        assertEquals("2026-11-12 09:00-09:20 Schedule pickup +GarageSale @phone\n2026-11-12 09:20- Away\n", storage.companions["timelog.txt"])
        // Starting a task ends the time away.
        minute = 9 * 60 + 50
        onAllNodesWithTag("clock-start")[0].performClick()
        onNodeWithTag("away-bar").assertDoesNotExist()
        minute = 10 * 60
        onNodeWithTag("go-away").performClick()
        minute = 10 * 60 + 5
        onNodeWithTag("away-back").performClick()
        assertEquals(
            """
            2026-11-12 09:00-09:20 Schedule pickup +GarageSale @phone
            2026-11-12 09:20-09:50 Away
            2026-11-12 09:50-10:00 Schedule pickup +GarageSale @phone
            2026-11-12 10:00-10:05 Away
            """.trimIndent() + "\n",
            storage.companions["timelog.txt"],
        )
    }

    // [utest->dsn~today~1]
    @Test
    fun todayShowsTheAgendaBesideTheDay() = runDesktopComposeUiTest(width = 1100, height = 860) {
        storage.companions["calendar.txt"] = """
            2026-11-12 w46 Thu  09:00-09:30 Schedule pickup +GarageSale @phone
            2026-11-12 w46 Thu  10:00-11:00 Thank Mom @phone
            2026-11-13 w46 Fri  09:00-10:00 Post signs +GarageSale
        """.trimIndent() + "\n"
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { 9 * 60 + 15 })
        setContent { App(controller, "todo.txt") }
        onNodeWithTag("today-switch").performClick()

        onAllNodesWithTag("agenda-block").assertCountEquals(2)
        onAllNodesWithTag("week-block").assertCountEquals(2)
        onNodeWithTag("today-planned").assertTextEquals("1h30m planned")
        onNodeWithTag("today-now").assertExists()
        onNodeWithTag("today-now-dot").assertExists()
        onNodeWithText("10:00 Thank Mom").performClick()
        onNodeWithTag("edit-dialog").assertExists()
    }

    // [utest->dsn~today-without-times~1]
    @Test
    fun theTasksOfTodayStandInTheOrderOfTheirBlocksWithoutTheirTimes() = runDesktopComposeUiTest(width = 1100, height = 860) {
        storage.companions["calendar.txt"] = """
            2026-11-12 w46 Thu  09:00-09:30 Schedule pickup +GarageSale @phone
            2026-11-12 w46 Thu  10:00-11:00 Thank Mom @phone
        """.trimIndent() + "\n"
        val controller = TodoController(Settings(view = "TODAY"), { storage }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { 9 * 60 })
        setContent { App(controller, "todo.txt") }

        onAllNodesWithText("09:00-09:30").assertCountEquals(0)
        val tops = onAllNodesWithTag("agenda-block").fetchSemanticsNodes().map { it.boundsInRoot.top }
        assertEquals(tops.sorted(), tops)
        onAllNodesWithTag("agenda-block")[0].assert(hasAnyDescendant(hasText("Schedule pickup", substring = true)))
    }

    // [utest->dsn~due-menu~1]
    @Test
    fun aLongPressOnATaskOfTodayOpensTheMenuOfItsDueDate() = runDesktopComposeUiTest(width = 412, height = 760) {
        storage.companions["calendar.txt"] = "2026-11-12 w46 Thu  10:00-11:00 Thank Mom @phone\n"
        val controller = TodoController(Settings(view = "TODAY"), { storage }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { 9 * 60 })
        setContent { App(controller, "todo.txt") }

        onAllNodesWithTag("task")[0].performTouchInput { longClick() }
        onNodeWithTag("due-menu").assertExists()
        // Lifting the finger does not open the task.
        onNodeWithTag("edit-dialog").assertDoesNotExist()
    }

    // [utest->dsn~due-menu~1]
    @Test
    fun aLongPressOnATaskOfTheListOpensTheMenuWithoutOutlookWhereOutlookIsNotReachable() = runComposeUiTest {
        storage.text = "Book the hotel ol:${Outlook.tag("00000000E5F60718")}\n"
        start()

        onNodeWithText("Book the hotel").performTouchInput { longClick() }
        onNodeWithTag("due-menu").assertExists()
        onNodeWithTag("menu-outlook").assertDoesNotExist()
        onNodeWithTag("edit-dialog").assertDoesNotExist()
    }

    // [utest->dsn~today-phone-day~1]
    @Test
    fun onAPhoneTodayShowsTheDayAsACalendarByItsSwitch() = runDesktopComposeUiTest(width = 412, height = 760) {
        storage.companions["calendar.txt"] = "2026-11-12 w46 Thu  10:00-11:00 Thank Mom @phone\n"
        val controller = TodoController(Settings(view = "TODAY"), { storage }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { 9 * 60 })
        setContent { App(controller, "todo.txt") }

        onNodeWithTag("today-day").assertDoesNotExist()
        onNodeWithTag("today-calendar").performClick()
        onNodeWithTag("today-day").assertExists()
        onNodeWithTag("agenda").assertDoesNotExist()
        onNodeWithText("10:00 Thank Mom").assertExists()
        onNodeWithTag("today-tasks").performClick()
        onNodeWithTag("agenda").assertExists()
    }

    // [utest->dsn~today-zoom~1]
    @Test
    fun theCalendarOfTodayZoomsInAndOut() = runDesktopComposeUiTest(width = 412, height = 760) {
        storage.companions["calendar.txt"] = "2026-11-12 w46 Thu  10:00-11:00 Thank Mom @phone\n"
        val controller = TodoController(Settings(view = "TODAY"), { storage }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { 9 * 60 })
        setContent { App(controller, "todo.txt") }
        onNodeWithTag("today-calendar").performClick()
        val height = { onNodeWithText("10:00 Thank Mom").fetchSemanticsNode().size.height }
        val fit = height()

        onNodeWithTag("today-zoom-out").assertIsNotEnabled()
        onNodeWithTag("today-zoom-in").performClick()
        assertTrue(height() > fit)
        onNodeWithTag("today-zoom-out").performClick()
        assertEquals(fit, height())
    }

    // [utest->dsn~week-zoom~1]
    @Test
    fun theWeekZoomsInAndOut() = runDesktopComposeUiTest(width = 1280, height = 720) {
        storage.companions["calendar.txt"] = "2026-11-12 w46 Thu  10:00-10:30 Thank Mom @phone\n"
        val controller = TodoController(Settings(view = "WEEK"), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }
        val height = { onNodeWithTag("week-block").fetchSemanticsNode().size.height }
        val fit = height()

        onNodeWithTag("week-zoom-out").assertIsNotEnabled()
        onNodeWithTag("week-zoom-in").performClick()
        assertTrue(height() > fit)
        onNodeWithTag("week-zoom-out").performClick()
        assertEquals(fit, height())
    }

    // [utest->dsn~calendar-hidden~1]
    @Test
    fun aZoomedDayNamesItsEntriesBeyondItsEdges() = runDesktopComposeUiTest(width = 412, height = 760) {
        storage.companions["calendar.txt"] = """
            2026-11-12 w46 Thu  06:00-06:30 Thank Mom @phone
            2026-11-12 w46 Thu  12:00-12:30 Schedule pickup +GarageSale @phone
            2026-11-12 w46 Thu  21:00-21:30 Water the plants @home
            2026-11-12 w46 Thu  22:00-22:30 Renew the library card @city
        """.trimIndent() + "\n"
        val controller = TodoController(Settings(view = "TODAY"), { storage }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { 12 * 60 })
        setContent { App(controller, "todo.txt") }
        onNodeWithTag("today-calendar").performClick()
        onNodeWithTag("calendar-hidden-above").assertDoesNotExist()
        onNodeWithTag("calendar-hidden-below").assertDoesNotExist()

        repeat(3) { onNodeWithTag("today-zoom-in").performClick() }
        waitForIdle()
        onNodeWithText("1 hidden ↑").assertExists()
        onNodeWithText("2 hidden ↓").performClick()
        waitForIdle()
        onNodeWithText("2 hidden ↑").assertExists()
        onNodeWithTag("calendar-hidden-below").assertDoesNotExist()
    }

    // [utest->dsn~calendar-plan-switch~1]
    @Test
    fun theCalendarsShowTheAppointmentsAloneWhenThePlannedTasksAreSwitchedOff() = runComposeUiTest {
        storage.companions[OutlookCalendar.MIRROR] = "2026-11-12 w46 Thu  10:00-11:00 Faculty board\n"
        storage.companions["calendar.txt"] = "2026-11-12 w46 Thu  12:00-13:00 Thank Mom @phone\n"
        val controller = TodoController(Settings(view = "WEEK"), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }
        waitUntil { onAllNodesWithTag("calendar-appointment", useUnmergedTree = true).fetchSemanticsNodes().size == 1 }
        onAllNodesWithTag("week-block").assertCountEquals(1)

        onNodeWithTag("week-calendars").performClick()
        onNodeWithTag("week-calendar-plan").performClick()
        waitUntil { onAllNodesWithTag("week-block").fetchSemanticsNodes().isEmpty() }
        onAllNodesWithTag("calendar-appointment", useUnmergedTree = true).assertCountEquals(1)
        assertEquals(false, controller.showsCalendar(Settings.PLAN_SOURCE))
    }

    // [utest->dsn~today-groups~1]
    @Test
    fun todayIsDividedAsTheList() = runDesktopComposeUiTest(width = 1100, height = 860) {
        storage.companions["calendar.txt"] = """
            2026-11-12 w46 Thu  09:00-09:30 Schedule pickup +GarageSale @phone
            2026-11-12 w46 Thu  10:00-11:00 Thank Mom @phone
        """.trimIndent() + "\n"
        val controller = TodoController(Settings(view = "TODAY"), { storage }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { 9 * 60 + 15 })
        setContent { App(controller, "todo.txt") }
        onNodeWithTag("group-none").assertTextEquals(NO_GROUPS_TODAY)
        onAllNodesWithTag("agenda-group").assertCountEquals(0)

        onNodeWithTag("group-PROJECT").performClick()
        onAllNodesWithTag("agenda-group").assertCountEquals(2)
        onAllNodesWithTag("agenda-group")[0].assertTextEquals("+GarageSale")
        onAllNodesWithTag("agenda-group")[1].assertTextEquals("No project")
        onAllNodesWithTag("agenda-block").assertCountEquals(2)
        // The choice is the one of the list.
        assertEquals(GroupKey.PROJECT, controller.listGroupKey)
    }

    // [utest->dsn~plan-filter~1]
    @Test
    fun theFilterAppliesToThePlan() = runDesktopComposeUiTest(width = 1100, height = 860) {
        storage.companions["calendar.txt"] = """
            2026-11-12 w46 Thu  09:00-09:30 Schedule pickup +GarageSale @phone
            2026-11-12 w46 Thu  10:00-11:00 Thank Mom @phone
        """.trimIndent() + "\n"
        val controller = TodoController(Settings(view = "TODAY"), { storage }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { 9 * 60 + 15 })
        setContent { App(controller, "todo.txt") }
        onAllNodesWithTag("agenda-block").assertCountEquals(2)

        onNodeWithTag("filter-project-GarageSale").performClick()
        onNodeWithTag("today").assertExists()
        onAllNodesWithTag("agenda-block").assertCountEquals(1)
        onAllNodesWithTag("week-block").assertCountEquals(1)
        // The calendar keeps the other block in gray: its time is still taken.
        onAllNodesWithTag("week-block-unmatched").assertCountEquals(1)
        onNodeWithTag("today-planned").assertTextEquals("30m planned")
    }

    // [utest->dsn~view-options~1]
    @Test
    fun theSwitchesOfTheViewsShowHowManyTasksTheFilterFinds() = runDesktopComposeUiTest(width = 1280, height = 720) {
        storage.text = "Call Mom +Home +Family\nFix the bike +Home due:2026-11-12\nMow the lawn +Home t:2027-04-01\nWrite the report @office\n"
        storage.companions["calendar.txt"] = "2026-11-12 w46 Thu  09:00-09:30 Call Mom +Home +Family\n2026-11-12 w46 Thu  11:00-11:30 Call Mom +Home +Family\n2026-11-13 w46 Fri  09:00-10:00 Write the report @office\n"
        val controller = TodoController(Settings(boardGroup = "PROJECT"), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }
        fun assertSwitches(vararg texts: String) {
            for (text in texts) onNodeWithTag("${text.substringBefore(" ").lowercase()}-switch").assertTextEquals(text)
        }
        // Two blocks, or two columns of the board, of one task count once.
        assertSwitches("Today (2)", "List (3)", "Agenda (3)", "Week (2)", "Board (3)", "Inbox (2)", "Overview")
        // Each view counts with its own rule, whichever is selected; a search does not show the tasks before their start date.
        for (view in listOf(View.LIST, View.BOARD)) {
            runOnUiThread {
                controller.view = view
                controller.search("the")
            }
            assertSwitches("Today (1)", "List (2)", "Agenda (2)", "Week (1)", "Board (2)", "Inbox (1)", "Overview")
        }
        runOnUiThread { controller.search("report") }
        assertSwitches("Today (0)", "List (1)", "Agenda (1)", "Week (1)", "Board (1)", "Inbox (0)", "Overview")
        // The counts change the width of the switches, which moves nothing below them.
        fun top() = onNodeWithTag("filter-text").fetchSemanticsNode().boundsInRoot.top
        val top = top()
        runOnUiThread {
            storage.text = (1..200).joinToString("") { "Sort box $it due:2026-11-12\n" }
            controller.load()
            controller.search("")
        }
        assertSwitches("Today (200)", "Week", "Inbox (200)")
        assertEquals(top, top())
    }

    // [utest->dsn~filter-resize~1]
    @Test
    fun theFilterPanelIsResizedByItsHandle() = runDesktopComposeUiTest(width = 1600, height = 860) {
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }
        fun width() = onNodeWithTag("filter-panel").fetchSemanticsNode().size.width

        val before = width()
        onNodeWithTag("filter-resize").performTouchInput { swipeRight(centerX, centerX + 100f) }
        assertTrue(width() > before)
        assertTrue(controller.settings.filterWidth > 280)
    }

    // [utest->dsn~today-resize~1]
    @Test
    fun theCalendarOfTodayIsResizedByItsHandle() = runDesktopComposeUiTest(width = 1600, height = 860) {
        val controller = TodoController(Settings(view = "TODAY"), { storage }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { 9 * 60 + 15 })
        setContent { App(controller, "todo.txt") }
        fun width() = onNodeWithTag("today-day").fetchSemanticsNode().size.width

        val before = width()
        onNodeWithTag("today-resize").performTouchInput { swipeLeft(centerX, centerX - 100f) }
        assertTrue(width() > before)
        assertTrue(controller.settings.todayCalendarWidth > 400)
    }

    // [utest->dsn~agenda~1]
    @Test
    fun theWeekShowsTheBlocksAsACalendar() = runComposeUiTest {
        storage.companions["calendar.txt"] = """
            2026-11-11 w46 Wed  09:00-09:30 Yesterday
            2026-11-12 w46 Thu  09:00-09:30 Schedule pickup +GarageSale @phone
            2026-11-13 w46 Fri  09:00-10:00 Thank Mom @phone
            2026-11-25 w48 Wed  09:00-10:00 Post signs +GarageSale
        """.trimIndent() + "\n"
        start()
        onNodeWithTag("week-switch").performClick()

        onNodeWithTag("week-title").assertTextEquals("Week 46 · 2026-11-09 to 2026-11-15")
        onAllNodesWithTag("week-block").assertCountEquals(3)
        // The hours share the height of the window; a wide window has no buttons that float and would cover the blocks of the evening.
        val window = onNodeWithTag("main-screen").fetchSemanticsNode().boundsInRoot.bottom
        val hours = onNodeWithTag("week-hours").fetchSemanticsNode().boundsInRoot.bottom
        assertTrue(hours > window - 24f)
        onNodeWithTag("week-next").performClick()
        onAllNodesWithTag("week-block").assertCountEquals(0)
        onNodeWithTag("week-next").performClick()
        onNodeWithTag("week-title").assertTextEquals("Week 48 · 2026-11-23 to 2026-11-29")
        onAllNodesWithTag("week-block").assertCountEquals(1)
        onNodeWithTag("week-today").performClick()

        // A click on a block opens its task.
        onNodeWithText("09:00 Thank Mom").performClick()
        onNodeWithTag("edit-dialog").assertExists()
    }

    // [utest->dsn~inbox~1]
    @Test
    fun theInboxGivesATaskItsContextWithOneClickOrByTyping() = runComposeUiTest {
        storage.text += "Sweep the floor\nMow the lawn\nRead the survey @research>reading\n"
        start()
        onNodeWithTag("inbox-switch").assertTextEquals("Inbox (3)").performClick()
        onAllNodesWithTag("inbox-task").assertCountEquals(2)
        onNodeWithTag("inbox-marked").assertExists()

        // With the pointer: a click on a context of a task.
        onAllNodesWithTag("inbox-context-phone")[0].performClick()
        assertEquals(1, storage.text.lines().count { it.endsWith(" @phone") && "Mom" !in it && "pickup" !in it })
        assertEquals(true, storage.changes.last().startsWith("Edit task: "))
        onNodeWithTag("inbox-switch").assertTextEquals("Inbox (2)")

        // With the keyboard: the field has the focus, typing narrows the contexts of the marked task, Enter gives the first.
        onNodeWithTag("inbox-typed").assertIsFocused().performTextInput("rea")
        onAllNodesWithTag("inbox-context-research").assertCountEquals(1)
        onNodeWithTag("inbox-typed").performKeyInput { pressKey(Key.Enter) }
        assertEquals(2, storage.text.lines().count { it.endsWith(" @research>reading") })
        onNodeWithTag("inbox-typed").assertTextContains("")

        // Without a context that matches, the typed text is the new context; the arrow keys do not leave the list.
        onNodeWithTag("inbox-typed").performTextInput("@garden")
        onNodeWithTag("inbox-typed").performKeyInput {
            pressKey(Key.DirectionDown)
            pressKey(Key.Enter)
        }
        assertEquals(1, storage.text.lines().count { it.endsWith(" @garden") })
        onNodeWithText("Every task has a context.").assertExists()
    }

    // [utest->dsn~inbox~1]
    @Test
    fun theInboxCompletesATask() = runComposeUiTest {
        storage.text += "Sweep the floor\n"
        start()
        onNodeWithTag("inbox-switch").assertTextEquals("Inbox (2)").performClick()
        val done = storage.text.lines().count { it.startsWith("x ") }
        onAllNodesWithTag("task-done")[0].performClick()
        assertEquals(done + 1, storage.text.lines().count { it.startsWith("x ") })
        onNodeWithTag("inbox-switch").assertTextEquals("Inbox (1)")
    }

    // [utest->dsn~new-task-draft~1]
    @Test
    fun cancelKeepsANewTaskAsDraft() = runComposeUiTest {
        start()
        fun esc() = onNodeWithTag("edit-description").performKeyInput { pressKey(Key.Escape) }

        onNodeWithTag("new-task").performClick()
        onNodeWithTag("edit-description").performTextInput("Order chalk")
        onNodeWithTag("edit-cancel").performClick()
        onNodeWithTag("edit-dialog").assertDoesNotExist()

        // The task that is edited in between starts with its own text and leaves the draft alone.
        openTask("Post signs")
        onNodeWithTag("edit-description").assertTextContains("Post signs")
        onNodeWithTag("edit-cancel").performClick()

        onNodeWithTag("new-task").performClick()
        onNodeWithTag("edit-heading").assertTextEquals("New task (draft)")
        onNodeWithTag("edit-description").assertTextContains("Order chalk")

        // Discarding is the way to get rid of the draft.
        esc()
        onNodeWithTag("discard-confirm").performClick()
        onNodeWithTag("new-task").performClick()
        onNodeWithTag("edit-heading").assertTextEquals("New task")
        // Nothing entered is no draft: the dialog closes without the question.
        onNodeWithTag("edit-cancel").performClick()
        onNodeWithTag("new-task").performClick()
        esc()
        onNodeWithTag("edit-dialog").assertDoesNotExist()

        // A saved draft is gone as well.
        onNodeWithTag("new-task").performClick()
        onNodeWithTag("edit-description").performTextInput("Order chalk")
        onNodeWithTag("edit-cancel").performClick()
        onNodeWithTag("new-task").performClick()
        onNodeWithTag("edit-save").performClick()
        assertEquals(true, "Order chalk" in storage.text)
        onNodeWithTag("new-task").performClick()
        onNodeWithTag("edit-heading").assertTextEquals("New task")
    }

    // [utest->dsn~unsaved-changes~1]
    @Test
    fun escAsksBeforeChangesAreLost() = runComposeUiTest {
        start()
        fun esc(tag: String) = onNodeWithTag(tag).performKeyInput { pressKey(Key.Escape) }

        // Without a change, the dialog closes.
        openTask("Post signs")
        esc("edit-description")
        onNodeWithTag("edit-dialog").assertDoesNotExist()

        // With a change, the user may go back to the dialog, which still holds the change.
        openTask("Post signs")
        onNodeWithTag("edit-description").performTextInput(" not wanted")
        esc("edit-description")
        onNodeWithTag("discard-dialog").assertExists()
        onNodeWithTag("discard-keep").performClick()
        onNodeWithTag("edit-description").assertTextContains("Post signs not wanted")

        esc("edit-description")
        onNodeWithTag("discard-confirm").performClick()
        onNodeWithTag("edit-dialog").assertDoesNotExist()
        assertEquals(false, "Not wanted" in storage.text)

        // The other dialogs ask as well; what was planned is saved and does not count as a change.
        onNodeWithTag("open-plan").performClick()
        onNodeWithTag("plan-barriers").performScrollTo().performTextInput("default = year")
        esc("plan-barriers")
        onNodeWithTag("discard-keep").performClick()
        onNodeWithTag("plan-update").performClick()
        waitForIdle()
        esc("plan-barriers")
        onNodeWithTag("plan-dialog").assertDoesNotExist()
    }

    // [utest->dsn~keyboard-shortcuts~1]
    @Test
    fun keysOpenANewTaskShowTheViewsAndSaveTheDialog() = runComposeUiTest {
        start()
        fun ctrl(key: Key, shift: Boolean = false) = onNodeWithTag("main-screen").performKeyInput {
            withKeysDown(listOfNotNull(Key.CtrlLeft, Key.ShiftLeft.takeIf { shift })) { pressKey(key) }
        }

        ctrl(Key.Three)
        onNodeWithTag("agenda").assertExists()
        ctrl(Key.C, shift = true)
        onNodeWithTag("week").assertExists()
        ctrl(Key.Six)
        onNodeWithTag("inbox").assertExists()
        ctrl(Key.Two)
        onNodeWithTag("inbox").assertDoesNotExist()

        ctrl(Key.F, shift = true)
        onNodeWithTag("filter-text").assertIsFocused()
        // The key of SkedPal for a new task.
        ctrl(Key.A, shift = true)
        onNodeWithTag("edit-dialog").assertExists()
        onNodeWithTag("edit-cancel").performClick()
        // The key of browsers and editors for their search; the field offers to empty it once it has a text.
        ctrl(Key.F)
        onNodeWithTag("filter-text-clear").assertDoesNotExist()
        val all = onAllNodesWithTag("task").fetchSemanticsNodes().size
        onNodeWithTag("filter-text").assertIsFocused().performTextInput("mom")
        onAllNodesWithTag("task").assertCountEquals(1)
        onNodeWithTag("filter-text-clear").performClick()
        onAllNodesWithTag("task").assertCountEquals(all)
        onNodeWithTag("filter-text-clear").assertDoesNotExist()
        ctrl(Key.L, shift = true)
        onNodeWithTag("plan-dialog").assertExists()
        onNodeWithTag("plan-close").performClick()

        // The filter text keeps the other filters.
        onNodeWithTag("filter-context-phone").performClick()
        ctrl(Key.Two)
        ctrl(Key.F, shift = true)
        onNodeWithTag("week").assertDoesNotExist()
        onNodeWithTag("filter-text").assertIsFocused().performTextInput("mom")
        onAllNodesWithTag("task").assertCountEquals(1)

        // The search looks through every task: the other filters are reset, and completed tasks are found.
        onNodeWithTag("top").performClick()
        ctrl(Key.Four)
        ctrl(Key.E)
        onNodeWithTag("filter-text").assertIsFocused().performTextInput("mom")
        onAllNodesWithTag("task").assertCountEquals(2)
        onNodeWithTag("filter-clear").performClick()

        // A new task without the pointer: the description has the focus, Ctrl+Enter saves.
        ctrl(Key.N)
        onNodeWithTag("edit-description").assertIsFocused().performTextInput("Buy milk")
        onNodeWithTag("edit-description").performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.Enter) } }
        onNodeWithTag("edit-dialog").assertDoesNotExist()
        assertEquals(true, "Buy milk" in storage.text)
    }

    // [utest->dsn~fixed-time~1]
    @Test
    fun aTaskWithATimeIsPlannedAtThatTimeAndOnTheLaterDaysOfItsSchedule() = runComposeUiTest {
        storage.text = "Post signs dur:4h\nCall the dentist\n"
        storage.companions["ice_recur.txt"] = "weekly ; day Thursday, Friday - Lunch at:12:15 dur:45m\n"
        // A Thursday, at 09:00.
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { 9 * 60 })
        setContent { App(controller, "todo.txt") }
        mainClock.advanceTimeBy(2_500)
        assertEquals("Lunch at:12:15 dur:45m", storage.text.trim().lines().last())

        openTask("Call the dentist")
        onNodeWithTag("edit-at").performScrollTo().performTextInput("noon")
        onNodeWithTag("edit-save").assertIsNotEnabled()
        onNodeWithTag("edit-at").performScrollTo().performTextReplacement("10:00")
        onNodeWithTag("edit-save").performClick()
        assertEquals("Call the dentist at:10:00", storage.text.lines()[1])

        onNodeWithTag("open-plan").performClick()
        onNodeWithTag("plan-update").performClick()
        waitForIdle()
        onNodeWithTag("plan-summary").performScrollTo().assertTextEquals("Planned 3 tasks until 2026-12-04.")
        val calendar = storage.companions.getValue("calendar.txt").trim().lines()
        // The signs are posted around the call and the lunch of today.
        assertEquals("2026-11-12 w46 Thu  09:00-10:00 Post signs. 10:00-10:30 Call the dentist. 10:30-12:15 Post signs. 12:15-13:00 Lunch. 13:00-14:15 Post signs", calendar[0])
        // The lunch of the next days is in no task yet: the schedule tells it, for four weeks.
        assertEquals("2026-11-13 w46 Fri  12:15-13:00 Lunch", calendar[1])
        assertEquals("2026-12-04 w49 Fri  12:15-13:00 Lunch", calendar.last())
        assertEquals(8, calendar.count { "Lunch" in it })
    }

    // [utest->dsn~busy-times~1]
    @Test
    fun nothingIsPlannedIntoTheBusyTimesOfACalendar() = runComposeUiTest {
        storage.text = "Post signs dur:1h\n"
        val ics = "BEGIN:VCALENDAR\nBEGIN:VEVENT\nDTSTART:20261112T090000\nDTEND:20261112T103000\nEND:VEVENT\nEND:VCALENDAR\n"
        var settings = Settings()
        val controller = TodoController(
            settings, { storage }, saveSettings = { settings = it }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { 9 * 60 },
            fetch = { address -> if ("gone" in address) error("no such calendar") else ics },
        )
        setContent { App(controller, "todo.txt") }

        onNodeWithTag("open-plan").performClick()
        onNodeWithTag("plan-calendars").performScrollTo().performTextInput("https://calendar.example.org/secret/calendar.ics\nhttps://gone.example.org/secret.ics")
        onNodeWithTag("plan-update").performClick()
        // Planning runs in a coroutine, as reading the calendars takes time.
        waitForIdle()

        // Office hours without time maps; the meeting takes the time from nine to half past ten.
        assertEquals("2026-11-12 w46 Thu  10:30-11:30 Post signs\n", storage.companions.getValue("calendar.txt"))
        onNodeWithTag("plan-problem").performScrollTo().assertTextEquals("Calendar of gone.example.org was not read: no such calendar")
        // The addresses are a setting of the device and not written next to the todo.txt file.
        assertEquals(true, settings.calendars.startsWith("https://calendar.example.org/secret/calendar.ics"))
        assertEquals(false, storage.companions.values.any { "example.org" in it })
    }

    // [utest->dsn~color-themes~1]
    @Test
    fun theSettingsDialogChoosesThePaletteAndItsVariant() = runComposeUiTest {
        var saved = Settings()
        val controller = TodoController(Settings(), { storage }, saveSettings = { saved = it }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }
        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-tab-colors").performClick()
        onNodeWithTag("settings-theme-Nord").assertIsSelected()
        onNodeWithTag("settings-theme-Everforest").performScrollTo().performClick()
        onNodeWithTag("settings-appearance-Dark").performScrollTo().performClick()

        // The colors apply at once, without the button that saves the rest.
        assertEquals(ColorTheme.EVERFOREST to Appearance.DARK, saved.theme to saved.appearance)
        onNodeWithTag("settings-theme-Everforest").assertIsSelected()
        assertEquals(saved, Settings.fromProperties(saved.toProperties()))

        // A palette with only one variant has no choice of the variant.
        onNodeWithTag("settings-theme-Dawn (light)").performScrollTo().performClick()
        assertEquals(ColorTheme.DAWN, saved.theme)
        onNodeWithTag("settings-appearance-Dark").assertDoesNotExist()
    }

    // [utest->dsn~share-log~1]
    @Test
    fun theSettingsShareTheLogWhereThePlatformOffersIt() = runComposeUiTest {
        var shared = 0
        var offered by mutableStateOf(false)
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt", shareLog = if (offered) ({ shared++ }) else null) }
        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-share-log").assertDoesNotExist()
        offered = true
        onNodeWithTag("settings-share-log").performClick()
        assertEquals(1, shared)
        // The dialog stays open: sharing changes no setting.
        onNodeWithTag("settings-dialog").assertExists()
    }

    // [utest->dsn~android-apps~1]
    @Test
    fun asTheHomeScreenTheApplicationStartsTheOtherApplicationsOfTheDevice() = runComposeUiTest {
        val started = mutableListOf<String>()
        var homeScreen by mutableStateOf<Boolean?>(false)
        val apps = listOf(DeviceApp("io.evcc", "evcc") { started += "evcc" }, DeviceApp("camera", "Camera") { error("no camera") }, DeviceApp("hue", "Hue") { started += "Hue" })
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt", homeScreen = homeScreen, apps = { apps }) }
        // Elsewhere, the home screen of the system lists the applications.
        onNodeWithTag("open-apps").assertDoesNotExist()
        homeScreen = true
        onNodeWithTag("open-apps").performClick()
        // By name, whatever the case.
        onAllNodesWithTag("app").assertCountEquals(3)
        onAllNodesWithTag("app")[1].assertTextEquals("evcc")
        // Cancel starts nothing.
        onNodeWithTag("apps-cancel").performClick()
        onNodeWithTag("apps-dialog").assertDoesNotExist()
        assertEquals(emptyList(), started)
        // One that does not start says so and leaves the list open.
        onNodeWithTag("open-apps").performClick()
        onNodeWithText("Camera").performClick()
        onNodeWithTag("apps-failure").assertTextEquals("Camera was not started: no camera")
        // Nothing was started from here so far.
        onNodeWithTag("app-most").assertDoesNotExist()
        onNodeWithText("Hue").performClick()
        assertEquals(listOf("Hue"), started)
        onNodeWithTag("apps-dialog").assertDoesNotExist()
        assertEquals("hue=1", controller.settings.appStarts)

        // What was started most often stands first, and in the list of all as before; one that did not start does not count.
        onNodeWithTag("open-apps").performClick()
        onNodeWithTag("app-most").assertTextEquals("Hue")
        onAllNodesWithTag("app").assertCountEquals(3)
        onAllNodesWithTag("app")[1].performClick()
        onNodeWithTag("open-apps").performClick()
        onAllNodesWithTag("app")[1].performClick()
        assertEquals("hue=1\nio.evcc=2", controller.settings.appStarts)
        onNodeWithTag("open-apps").performClick()
        onAllNodesWithTag("app-most").assertCountEquals(2)
        onAllNodesWithTag("app-most")[0].assertTextEquals("evcc")
        onAllNodesWithTag("app-most")[1].assertTextEquals("Hue")
    }

    // [utest->dsn~android-home-screen~1]
    @Test
    fun theSettingsOfferTheHomeScreenWhereThePlatformHasOneAndPassTheChoiceAtSave() = runComposeUiTest {
        val choices = mutableListOf<Boolean>()
        var homeScreen by mutableStateOf<Boolean?>(null)
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt", homeScreen = homeScreen, onHomeScreen = { choices += it; homeScreen = it }) }
        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-tab-device").assertDoesNotExist()
        onNodeWithTag("settings-save").performClick()
        homeScreen = false
        // Cancel leaves no trace.
        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-tab-device").performClick()
        onNodeWithTag("settings-home-screen").assertIsOff().performClick()
        onNodeWithText("Cancel").performClick()
        assertEquals(emptyList(), choices)
        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-tab-device").performClick()
        onNodeWithTag("settings-home-screen").assertIsOff().performClick()
        onNodeWithTag("settings-save").performClick()
        assertEquals(listOf(true), choices)
        // A Save that leaves the choice alone passes nothing.
        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-tab-device").performClick()
        onNodeWithTag("settings-home-screen").assertIsOn()
        onNodeWithTag("settings-save").performClick()
        assertEquals(listOf(true), choices)
    }

    // [utest->dsn~build-version~1]
    @Test
    fun theSettingsShowTheVersionWhereThePlatformTellsIt() = runComposeUiTest {
        var version by mutableStateOf<String?>(null)
        var copied: String? = null
        val clipboard = clipboard { copied = it }
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { CompositionLocalProvider(LocalClipboard provides clipboard) { App(controller, "todo.txt", version = version) } }
        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-version").assertDoesNotExist()
        version = "2026-11-18 · 1234abc (2026-11-18 09:30)"
        onNodeWithTag("settings-version").assertTextEquals("2026-11-18 · 1234abc (2026-11-18 09:30)")
        onNodeWithTag("settings-version").performTouchInput { longClick() }
        waitUntil { copied == "1234abc" }
        onNodeWithTag("settings-version").assertTextEquals("2026-11-18 · 1234abc (2026-11-18 09:30) · Copied 1234abc")
    }

    // [utest->dsn~failure-log~1]
    @Test
    fun whatFailsIsShownAndPassedToTheLog() {
        val logged = mutableListOf<Pair<String, Throwable?>>()
        val failing = object : SyncingStorage, CompanionFiles by storage {
            override var onStatus: (SyncStatus) -> Unit = {}
            override fun read() = storage.read()
            override fun version(): Any? = storage.version()
            override fun write(text: String, change: String) = error("The disk is full")
            override fun sync() {}
            override fun dates() = emptyMap<String, TaskDates>()
        }
        val controller = TodoController(
            Settings(), { failing }, today = { LocalDate(2026, 11, 12) },
            fetch = { error("No such calendar at https://example.org/secret") },
            log = { message, cause -> logged += message to cause },
        )
        controller.add(Task.parse("Buy milk"))
        assertEquals("The disk is full", controller.error)
        assertEquals("The disk is full", logged.single().first)
        assertEquals("The disk is full", logged.single().second?.message)

        val cause = IllegalStateException("no network")
        failing.onStatus(SyncStatus(SyncState.FAILED, "no network", cause))
        assertEquals("Synchronization failed: no network" to cause, logged.last())
        failing.onStatus(SyncStatus(SyncState.IDLE))
        assertEquals(2, logged.size)

        // The address of a calendar is a secret: the log names its host and the kind of failure only.
        runBlocking { controller.planWithCalendars(controller.planSettings!!, "# calendar of Alina\nhttps://example.org/secret # calendar of Bob") }
        assertEquals(false, logged.any { "Alina" in it.first || "Bob" in it.first })
        assertEquals(true, ("Calendar of example.org was not read: IllegalStateException" to null) in logged)
        assertEquals(false, logged.any { "secret" in it.first })
    }

    // [utest->dsn~sync-status~1]
    // [utest->dsn~dates-in-dialog~1]
    @Test
    fun aSynchronizingStorageShowsItsStatusAndTheDatesOfATask() = runComposeUiTest {
        val syncing = object : SyncingStorage, TodoStorage by storage {
            override var onStatus: (SyncStatus) -> Unit = {}
            var synchronizations = 0
            override fun sync() {
                synchronizations++
            }
            override fun dates() = mapOf("Post signs +GarageSale" to TaskDates(added = LocalDate(2026, 11, 1)))
        }
        val controller = TodoController(Settings(), { syncing }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { 14 * 60 + 2 })
        setContent { App(controller, "todo.txt") }

        onNodeWithTag("sync-now").assertContentDescriptionEquals("Synchronized. Synchronize now")
        onNodeWithTag("sync-status").assertDoesNotExist()
        assertEquals(1, syncing.synchronizations)
        onNodeWithTag("sync-now").performClick()
        assertEquals(2, syncing.synchronizations)

        syncing.onStatus(SyncStatus(SyncState.RUNNING))
        onNodeWithTag("sync-now").assertContentDescriptionEquals("Synchronizing").assertIsNotEnabled()

        syncing.onStatus(SyncStatus(SyncState.FAILED, "no network"))
        onNodeWithTag("sync-status").assertTextEquals("Not synchronized: no network")
        onNodeWithTag("sync-now").assertContentDescriptionEquals("Synchronize now. Not synchronized: no network").performClick()
        assertEquals(3, syncing.synchronizations)

        syncing.onStatus(SyncStatus(SyncState.IDLE))
        onNodeWithTag("sync-now").assertContentDescriptionEquals("Synchronized at 2026-11-12 14:02. Synchronize now")
        syncing.onStatus(SyncStatus(SyncState.FAILED, "no network"))
        onNodeWithTag("sync-now").assertContentDescriptionEquals("Synchronize now. Not synchronized: no network. Last synchronized at 2026-11-12 14:02")

        openTask("Post signs")
        onNodeWithTag("edit-dates").assertTextEquals("Added 2026-11-01 (from the git history)")
    }

    // [utest->dsn~periodic-sync~1]
    @Test
    fun aSynchronizingStorageIsSynchronizedEveryFiveMinutes() = runComposeUiTest {
        val syncing = object : SyncingStorage, TodoStorage by storage {
            override var onStatus: (SyncStatus) -> Unit = {}
            var synchronizations = 0
            override fun sync() {
                synchronizations++
            }
            override fun dates() = emptyMap<String, TaskDates>()
        }
        setContent { App(TodoController(Settings(), { syncing }, today = { LocalDate(2026, 11, 12) }), "todo.txt") }
        assertEquals(1, syncing.synchronizations)
        mainClock.advanceTimeBy(5 * 60_000L + 100)
        assertEquals(2, syncing.synchronizations)
    }

    // [utest->dsn~sync-status~1]
    @Test
    fun aPlainFileHasNoSynchronizationStatus() = runComposeUiTest {
        start()
        onNodeWithTag("sync-now").assertDoesNotExist()
    }

    // [utest->dsn~committer~1]
    @Test
    fun theCommitterIsSavedAndOpensTheStorageAgain() = runComposeUiTest {
        val git = object : GitSetupActions {
            override fun publicKey(): String? = null
            override suspend fun clone(url: String) = url
            override suspend fun cloneShared(url: String) = error("not cloned in this test")
            override suspend fun check(url: String) = Unit
        }
        val opened = mutableListOf<Settings>()
        val controller = TodoController(Settings(), { opened += it; storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt", git = git) }

        onNodeWithTag("open-settings").performClick()
        // The default stands in the empty field in gray, whether or not it has the focus.
        onNodeWithTag("settings-committer-name").performScrollTo().assertTextEquals("koppter", "Empty: that of the git configuration, otherwise the value in gray.", "")
        onNodeWithTag("settings-committer-name").performTextInput("Ada ")
        onNodeWithTag("settings-committer-email").performScrollTo().performTextInput("ada@example.org")
        onNodeWithTag("settings-save").performClick()
        assertEquals("Ada" to "ada@example.org", controller.settings.committerName to controller.settings.committerEmail)
        // The storage commits in the new name from now on.
        assertEquals(2, opened.size)
        assertEquals("Ada", opened.last().committerName)
    }

    // [utest->dsn~shared-list-clone~1]
    // [utest->dsn~shared-lists-setting~1]
    @Test
    fun aClonedSharedListIsAddedAsARowWithItsContextAndSavedByItsAddress() = runComposeUiTest {
        val checked = mutableListOf<String>()
        val git = object : GitSetupActions {
            override fun publicKey(): String? = null
            override suspend fun clone(url: String) = error("not cloned in this test")
            override suspend fun cloneShared(url: String) = if (url == "git@example.org:household.git") "/data/shared/household/todo.txt" else error("no such repository")
            override suspend fun check(url: String) {
                checked += url
            }
        }
        val controller = TodoController(Settings(sharedLists = "/home/me/flat/todo.txt"), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt", git = git) }

        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-shared-list-0").performScrollTo()
        onNode(hasText("@flat") and hasAnyAncestor(hasTestTag("settings-shared-list-0"))).assertExists()
        onNode(hasText("/home/me/flat/todo.txt") and hasAnyAncestor(hasTestTag("settings-shared-list-0"))).assertExists()
        // A file has no address whose connection could be checked.
        onAllNodesWithTag("settings-shared-check-0").assertCountEquals(0)
        onNodeWithTag("settings-clone-shared").performScrollTo().assertIsNotEnabled()
        onNodeWithTag("settings-shared-address").performTextInput("git@example.org:other.git")
        onNodeWithTag("settings-clone-shared").performClick()
        waitUntil { onAllNodesWithText("Not cloned: no such repository").fetchSemanticsNodes().isNotEmpty() }

        onNodeWithTag("settings-shared-address").performTextClearance()
        onNodeWithTag("settings-shared-address").performTextInput("git@example.org:household.git")
        onNodeWithTag("settings-clone-shared").performClick()
        waitUntil { onAllNodesWithText("Cloned. After Save, its tasks show with the context @household.").fetchSemanticsNodes().isNotEmpty() }
        onNodeWithTag("settings-shared-list-1").performScrollTo()
        onNode(hasText("@household") and hasAnyAncestor(hasTestTag("settings-shared-list-1"))).assertExists()
        onNodeWithTag("settings-shared-check-1").performClick()
        waitUntil { onAllNodesWithText("Connected").fetchSemanticsNodes().isNotEmpty() }
        assertEquals(listOf("git@example.org:household.git"), checked)

        onNodeWithTag("settings-shared-remove-0").performScrollTo().performClick()
        onNodeWithTag("settings-save").performClick()
        assertEquals("git@example.org:household.git", controller.settings.sharedLists)
    }

    // [utest->dsn~key-per-repository~1]
    @Test
    fun aSharedRepositoryHasAKeyOfItsOwnThatAButtonCopiesAndAFailureAsksFor() = runComposeUiTest {
        var copied: String? = null
        val clipboard = clipboard { copied = it }
        val asked = mutableListOf<String>()
        val git = object : GitSetupActions {
            override fun publicKey() = "ecdsa-sha2-nistp256 AAAA koppter"
            override suspend fun publicKeyOf(url: String) = "ecdsa-sha2-nistp256 BBBB koppter".also { asked += url }
            override suspend fun clone(url: String) = error("not cloned in this test")
            override suspend fun cloneShared(url: String) = error("ERROR: Repository not found.")
            override suspend fun check(url: String) = error("ERROR: Repository not found.")
        }
        val controller = TodoController(Settings(sharedLists = "git@example.org:us/flat.git"), { storage }, today = { LocalDate(2026, 11, 12) })
        val opened = mutableListOf<String>()
        val links = object : UriHandler {
            override fun openUri(uri: String) {
                opened += uri
            }
        }
        setContent {
            CompositionLocalProvider(LocalClipboard provides clipboard, LocalUriHandler provides links) { App(controller, "todo.txt", git = git) }
        }

        onNodeWithTag("open-settings").performClick()
        // Without an address to clone and without a failure, no repository needs a key.
        onNodeWithTag("settings-shared-key").assertDoesNotExist()
        onNodeWithTag("settings-shared-key-0").assertDoesNotExist()

        // An address alone creates no key: it may still be typed.
        onNodeWithTag("settings-shared-address").performScrollTo().performTextInput("https://github.com/demo-user/household")
        onNodeWithTag("settings-shared-key").performScrollTo().assertTextEquals("Copy the key and open GitHub to add it")
        assertEquals(emptyList(), asked)
        onNodeWithTag("settings-shared-key").performClick()
        waitUntil { copied == "ecdsa-sha2-nistp256 BBBB koppter" }
        assertEquals(listOf("git@github.com:demo-user/household.git"), asked)
        assertEquals(listOf("https://github.com/demo-user/household/settings/keys/new"), opened)
        onNodeWithTag("settings-shared-key-result").assertTextEquals("The key is copied to the clipboard.")
        onNodeWithText("Then choose Clone here.", substring = true).assertExists()

        onNodeWithTag("settings-clone-shared").performScrollTo().performClick()
        waitUntil {
            onAllNodesWithText("Not cloned: ERROR: Repository not found.\nIs the key that this device has for this repository registered with the server?").fetchSemanticsNodes().isNotEmpty()
        }

        // A list of the settings whose connection fails offers its key; a server that is none of the known ones has no page to open.
        onNodeWithTag("settings-shared-check-0").performScrollTo().performClick()
        waitUntil { onAllNodesWithTag("settings-shared-key-0").fetchSemanticsNodes().isNotEmpty() }
        onNodeWithTag("settings-shared-key-0").performScrollTo().assertTextEquals("Copy the key of this repository").performClick()
        waitUntil { asked.last() == "git@example.org:us/flat.git" }
        onNodeWithText("Then choose Check here.", substring = true).assertExists()
        assertEquals(1, opened.size)
    }

    // [utest->dsn~git-setup-dialog~1]
    @Test
    fun theSettingsShowThePublicKeyAndCloneARepository() = runComposeUiTest {
        // The configuration is compared as a whole.
        storage.companions.remove("koppter.yml")
        val git = object : GitSetupActions {
            override fun publicKey() = "ecdsa-sha2-nistp256 AAAA koppter"
            override suspend fun clone(url: String) = if (url == "git@example.org:todo.git") {
                "/data/repository/todo.txt"
            } else {
                // As a library reports it: the same message twice, and the reason below them.
                throw IllegalStateException("remote hung up unexpectedly", IllegalStateException("remote hung up unexpectedly", NoSuchMethodError("no such repository")))
            }

            override suspend fun cloneShared(url: String) = error("not cloned in this test")

            override suspend fun check(url: String) {
                clone(url)
            }
        }
        val logged = mutableListOf<String>()
        val cloned = MemoryStorage("Read the paper\n").apply { companions["koppter.yml"] = "board-columns:\n  Phone: \"@phone\"\n" }
        val controller = TodoController(
            Settings(), { if (it.todoFile == "git@example.org:todo.git") cloned else storage }, today = { LocalDate(2026, 11, 12) },
            log = { message, cause -> logged += "$message: ${cause?.message}" },
        )
        setContent { App(controller, "todo.txt", git = git) }

        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-public-key").assertTextEquals("ecdsa-sha2-nistp256 AAAA koppter")
        // Without an address, there is no connection to check.
        onNodeWithTag("settings-check-connection").assertIsNotEnabled()
        onNodeWithTag("settings-file").performTextInput("git@example.org:todo.git")
        onNodeWithTag("settings-check-connection").performClick()
        onNodeWithTag("settings-file-message").assertTextEquals("Connected")
        // Nothing is cloned or opened by the check.
        onNodeWithText("Read the paper").assertDoesNotExist()
        onNodeWithTag("settings-file").performTextReplacement("git@example.org:other.git")
        onNodeWithTag("settings-check-connection").performClick()
        onNodeWithTag("settings-file-message").assertTextEquals(
            "Not connected: remote hung up unexpectedly\nCause: NoSuchMethodError: no such repository\n" +
                "Is the public SSH key of this device, shown below, registered with the server?",
        )
        // An address is cloned, not saved as a file.
        onNodeWithTag("settings-save").assertIsNotEnabled()
        onNodeWithTag("settings-clone").performScrollTo().performClick()
        // The reason, with what most often is the cause on a device with a key of its own.
        onNodeWithTag("settings-file-message").assertIsDisplayed()
            .assertTextEquals(
                "Not cloned: remote hung up unexpectedly\nCause: NoSuchMethodError: no such repository\n" +
                    "Is the public SSH key of this device, shown below, registered with the server?",
            )
        // [utest->dsn~failure-log~1]
        assertEquals(listOf("Connection check failed: remote hung up unexpectedly", "Clone failed: remote hung up unexpectedly"), logged)
        assertEquals("", controller.settings.todoFile)

        // The clone shows its tasks at once: the dialog is left, and what stood in it is written nowhere.
        onNodeWithTag("settings-tab-tasks").performClick()
        onNodeWithTag("settings-board-columns").performScrollTo().performTextReplacement("Home = @home")
        // What was typed in another tab stays when the tab changes.
        onNodeWithTag("settings-tab-file").performClick()
        onNodeWithTag("settings-file").performScrollTo().performTextReplacement("git@example.org:todo.git")
        onNodeWithTag("settings-clone").performClick()
        onNodeWithTag("settings-dialog").assertDoesNotExist()
        onNodeWithText("Read the paper").assertExists()
        // [utest->dsn~clone-by-address~1]
        // The settings keep the address, from which a clone that is gone is cloned again.
        assertEquals("git@example.org:todo.git", controller.settings.todoFile)
        assertEquals("board-columns:\n  Phone: \"@phone\"\n", cloned.companions["koppter.yml"])
        assertNull(storage.companions["koppter.yml"])

        // The settings then show the configuration that the repository brings along.
        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-file").assertTextContains("git@example.org:todo.git")
        onNodeWithTag("settings-tab-tasks").performClick()
        onNodeWithTag("settings-board-columns").assertTextContains("Phone = @phone")
        // The address of the open repository is no new one to clone: the other settings are saved.
        onNodeWithTag("settings-save").assertIsEnabled()
    }

    // [utest->dsn~settings-open-file~1]
    @Test
    fun aChosenFileIsOpenedAndTheSettingsAreLeftWithoutWritingThem() = runComposeUiTest {
        val chosen = MemoryStorage("Read the paper\n").apply { companions["koppter.yml"] = "share-actions:\n  later: \"{} due:1w\"\n" }
        val controller = TodoController(Settings(), { if (it.todoFile == "/data/other/todo.txt") chosen else storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt", chooseFile = { "/data/other/todo.txt" }) }
        val before = storage.companions["koppter.yml"]

        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-tab-tasks").performClick()
        onNodeWithTag("settings-share-actions").performScrollTo().performTextReplacement("typed = {} due:1d")
        // What was typed in another tab stays when the tab changes.
        onNodeWithTag("settings-tab-file").performClick()
        onNodeWithTag("settings-choose-file").performScrollTo().performClick()
        onNodeWithTag("settings-dialog").assertDoesNotExist()
        assertEquals("/data/other/todo.txt", controller.settings.todoFile)
        onNodeWithText("Read the paper").assertExists()
        assertEquals(before, storage.companions["koppter.yml"])
        assertEquals("share-actions:\n  later: \"{} due:1w\"\n", chosen.companions["koppter.yml"])
        // The settings show the configuration that the file brings along.
        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-tab-tasks").performClick()
        onNodeWithTag("settings-share-actions").performScrollTo().assertTextContains("later = {} due:1w")
    }

    // [utest->dsn~settings-open-file~1]
    @Test
    fun aChosenFolderIsOpenedAndAChooserThatFailsIsReported() = runComposeUiTest {
        val chosen = MemoryStorage("Read the paper\n")
        val controller = TodoController(Settings(), { if (it.todoFile == "content://documents/tree/todo") chosen else storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt", chooseFile = { error("No program shows the dialog") }, chooseFolder = { "content://documents/tree/todo" }) }

        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-choose-file").performScrollTo().performClick()
        onNodeWithTag("settings-file-message").assertTextEquals("Not chosen: No program shows the dialog")
        assertEquals("", controller.settings.todoFile)

        onNodeWithTag("settings-choose-folder").performScrollTo().performClick()
        onNodeWithTag("settings-dialog").assertDoesNotExist()
        assertEquals("content://documents/tree/todo", controller.settings.todoFile)
        onNodeWithText("Read the paper").assertExists()
    }

    // [utest->dsn~git-setup-dialog~1]
    @Test
    fun aClickOnThePublicKeyCopiesItAndAPastedPageOfGitHubBecomesTheAddressForSsh() = runComposeUiTest {
        var copied: String? = null
        val clipboard = clipboard { copied = it }
        val git = object : GitSetupActions {
            override fun publicKey() = "ecdsa-sha2-nistp256 AAAA koppter"
            override suspend fun clone(url: String) = error("not cloned in this test")
            override suspend fun cloneShared(url: String) = error("not cloned in this test")
            override suspend fun check(url: String) = error("not checked in this test")
        }
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        val opened = mutableListOf<String>()
        val links = object : UriHandler {
            override fun openUri(uri: String) {
                opened += uri
            }
        }
        setContent {
            CompositionLocalProvider(LocalClipboard provides clipboard, LocalUriHandler provides links) { App(controller, "todo.txt", git = git) }
        }

        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-public-key").performScrollTo().performClick()
        waitUntil { copied == "ecdsa-sha2-nistp256 AAAA koppter" }
        onNodeWithTag("settings-public-key-help").assertTextContains("Copied to the clipboard.", substring = true)
        // Without the address of a repository of GitHub, there is no page to open.
        onNodeWithTag("settings-add-key").assertDoesNotExist()

        // Pasted text arrives at once.
        onNodeWithTag("settings-file").performScrollTo().performTextInput("https://github.com/demo-user/todo/tree/main")
        onNodeWithTag("settings-file").assertTextContains("git@github.com:demo-user/todo.git")
        onNodeWithTag("settings-clone").assertIsEnabled()

        // The page for a deploy key of that repository, with the key in the clipboard.
        copied = null
        onNodeWithTag("settings-add-key").performScrollTo().performClick()
        waitUntil { copied == "ecdsa-sha2-nistp256 AAAA koppter" }
        assertEquals(listOf("https://github.com/demo-user/todo/settings/keys/new"), opened)
        assertEquals("https://github.com/demo-user/my.todo/settings/keys/new", deployKeyPage(" ssh://git@github.com/demo-user/my.todo.git ")?.second)
        assertEquals("https://codeberg.org/demo-user/todo/settings/keys", deployKeyPage("git@codeberg.org:demo-user/todo.git")?.second)
        assertEquals("https://gitlab.com/group/sub/todo/-/settings/repository#js-deploy-keys-settings", deployKeyPage("git@gitlab.com:group/sub/todo.git")?.second)
        assertEquals("GitLab", deployKeyPage("https://gitlab.com/group/todo")?.first?.name)
        for (other in listOf("git@example.org:demo-user/todo.git", "/home/user/todo.txt", "")) assertEquals(null, deployKeyPage(other))

        assertEquals("git@github.com:demo-user/todo.git", sshAddress("https://github.com/demo-user/todo"))
        assertEquals("git@github.com:demo-user/todo.git", sshAddress("https://github.com/demo-user/todo.git"))
        assertEquals("git@github.com:demo-user/my.todo.git", sshAddress("http://www.github.com/demo-user/my.todo/pull/10?diff=split"))
        assertEquals("git@codeberg.org:demo-user/todo.git", sshAddress("https://codeberg.org/demo-user/todo/src/branch/main"))
        assertEquals("git@gitlab.com:group/sub/todo.git", sshAddress("https://gitlab.com/group/sub/todo/-/tree/main"))
        assertEquals("git@gitlab.com:group/todo.git", sshAddress("https://gitlab.com/group/todo.git"))
        // Another server may offer no SSH, and an address for SSH stays as it is.
        for (other in listOf("https://example.org/demo-user/todo.git", "git@github.com:demo-user/todo.git", "https://github.com/demo-user", "https://gitlab.com/group", "/home/user/todo.txt")) assertEquals(other, sshAddress(other))
    }

    // [utest->dsn~settings-dialog~1]
    @Test
    fun theSettingsTellThatTheFilesNextToTheFileBelongToItAndWhatThePlatformSaysAboutAChosenFile() = runComposeUiTest {
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt", chooseFile = { null }, chooseFileNote = "A chosen file is opened alone.") }

        onNodeWithTag("open-settings").performClick()
        onNodeWithText("The files next to the todo.txt file belong to it", substring = true).assertExists()
        onNodeWithTag("settings-choose-file-note").assertTextEquals("A chosen file is opened alone.")
        onNodeWithTag("settings-download-0").assertDoesNotExist()
    }

    // [utest->dsn~web-files~1]
    @Test
    fun aPlatformThatKeepsTheFileToItselfOffersACopyAndSaysNothingAboutGit() = runComposeUiTest {
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        val copies = mutableListOf<String>()
        setContent { App(controller, "todo.txt", chooseFile = { null }, downloads = listOf("One" to { copies += "one" }, "All" to { copies += "all" })) }

        onNodeWithTag("open-settings").performClick()
        onNodeWithText("git repository", substring = true).assertDoesNotExist()
        onNodeWithText("Shared lists").assertDoesNotExist()
        onNodeWithTag("settings-browser-warning").assertExists()
        onNodeWithTag("settings-download-0").performScrollTo().performClick()
        onNodeWithTag("settings-download-1").performScrollTo().assertTextEquals("All").performClick()
        assertEquals(listOf("one", "all"), copies)
    }

    // [utest->dsn~keyboard-shortcuts~1]
    @Test
    fun withoutAKeyboardTheDialogOfANewTaskHasTheFocusInItsDescription() = runComposeUiTest {
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt", keyboard = false) }

        onNodeWithTag("new-task").performClick()
        onNodeWithTag("edit-description").assertIsFocused()
        onNodeWithTag("edit-cancel").performClick()
        // An existing task is read first: the keyboard of the screen would hide half of it.
        openTask("Post signs")
        onNodeWithTag("edit-description").assertIsNotFocused()
    }

    // [utest->dsn~filter-active~1]
    @Test
    fun theSearchButtonTellsThatAFilterNarrowsTheList() = runDesktopComposeUiTest(width = 412, height = 760) {
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }

        onNodeWithTag("open-search").assertContentDescriptionEquals("Search")
        controller.filter = Filter(text = "garage")
        onNodeWithTag("open-search").assertContentDescriptionEquals("Search, a filter is active")
        controller.filter = Filter()
        onNodeWithTag("open-search").assertContentDescriptionEquals("Search")
        controller.topOnly = true
        onNodeWithTag("open-search").assertContentDescriptionEquals("Search, a filter is active")
    }

    // [utest->dsn~filter-empty~1]
    @Test
    fun aListThatTheFilterEmptiedOffersToClearAndToEditTheFilter() = runDesktopComposeUiTest(width = 412, height = 760) {
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }

        onNodeWithTag("list-clear-filter").assertDoesNotExist()
        controller.filter = Filter(text = "no such task")
        controller.topOnly = true
        onNodeWithTag("list-edit-filter").performClick()
        onNodeWithTag("filter-close").assertIsDisplayed().performClick()
        assertEquals("no such task", controller.filter.text)

        onNodeWithTag("list-clear-filter").performClick()
        assertEquals(Filter(), controller.filter)
        assertEquals(false, controller.topOnly)
        onNodeWithText("Post signs").assertIsDisplayed()

        for (view in listOf(View.BOARD, View.OVERVIEW)) {
            controller.view = view
            controller.filter = Filter(text = "no such task")
            onNodeWithTag("list-clear-filter").performClick()
            assertEquals(Filter(), controller.filter)
        }
    }

    // [utest->dsn~filter-empty~1]
    @Test
    fun aFilteredListEndsWithTheButtonsOfTheFilter() = runDesktopComposeUiTest(width = 412, height = 760) {
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }

        onNodeWithTag("task-list").performScrollToNode(hasText("Post signs", substring = true))
        onNodeWithTag("list-edit-filter").assertDoesNotExist()
        controller.filter = Filter(text = "garage")
        onNodeWithText("Post signs").assertIsDisplayed()
        onNodeWithTag("task-list").performScrollToNode(hasTestTag("list-edit-filter"))
        onNodeWithTag("list-edit-filter").performClick()
        onNodeWithTag("filter-close").assertIsDisplayed().performClick()
        onNodeWithTag("list-clear-filter").performClick()
        assertEquals(Filter(), controller.filter)
        onNodeWithTag("list-clear-filter").assertDoesNotExist()
    }

    // [utest->dsn~filter-empty~1]
    @Test
    fun aWideWindowOffersOnlyToClearTheFilter() = runDesktopComposeUiTest(width = 1280, height = 720) {
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }

        controller.filter = Filter(text = "no such task")
        onNodeWithTag("list-clear-filter").assertIsDisplayed()
        onNodeWithTag("list-edit-filter").assertDoesNotExist()
    }

    // [utest->dsn~filter-panel~2]
    @Test
    fun aWindowThatWidensClosesTheDrawerSoThatItsButtonsTakeClicks() = runDesktopComposeUiTest(width = 1280, height = 720) {
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        var width by mutableStateOf(412.dp)
        setContent { Box(Modifier.width(width)) { App(controller, "todo.txt") } }

        onNodeWithTag("open-filter").performClick()
        onNodeWithTag("filter-close").assertIsDisplayed()
        width = 1280.dp
        onNodeWithTag("new-task").performClick()
        onNodeWithTag("edit-dialog").assertIsDisplayed()
    }

    // [utest->dsn~filter-panel~2]
    @Test
    fun aWindowThatNarrowsShowsTheListAndNotTheDrawer() = runDesktopComposeUiTest(width = 1280, height = 720) {
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        var width by mutableStateOf(1280.dp)
        setContent { Box(Modifier.width(width)) { App(controller, "todo.txt") } }

        waitForIdle()
        width = 412.dp
        onNodeWithTag("open-filter").assertIsDisplayed()
        onNodeWithTag("filter-close").assertIsNotDisplayed()

        // Also after the drawer was open when the window widened.
        onNodeWithTag("open-filter").performClick()
        onNodeWithTag("filter-close").assertIsDisplayed()
        width = 1280.dp
        waitForIdle()
        width = 412.dp
        onNodeWithTag("filter-close").assertIsNotDisplayed()
    }

    // [utest->dsn~filter-matches~1]
    @Test
    fun theDrawerCountsTheMatchesOfTheTextAndGoesToThem() = runDesktopComposeUiTest(width = 412, height = 760) {
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }

        onNodeWithTag("open-filter").performClick()
        onNodeWithTag("filter-matches").assertDoesNotExist()
        onNodeWithTag("filter-text").performTextInput("garage")
        onNodeWithTag("filter-matches").assertTextEquals("2 matches")
        onNodeWithTag("filter-show-results").performClick()
        onNodeWithTag("filter-close").assertIsNotDisplayed()
        onNodeWithText("Post signs").assertIsDisplayed()
    }

    // [utest->dsn~filter-hidden-matches~3]
    @Test
    fun aViewThatHidesMatchesSaysSoAndShowsThemInTheList() = runDesktopComposeUiTest(width = 1280, height = 720) {
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }

        onNodeWithTag("filter-text").performTextInput("garage")
        onNodeWithTag("filter-hidden").assertDoesNotExist()
        controller.view = View.TODAY
        onNodeWithTag("filter-hidden").assertTextEquals("0 shown here, 2 matches in the file")
        onNodeWithTag("filter-show-all").assertTextEquals("Show in List").performClick()
        assertEquals(View.LIST, controller.view)
        assertEquals("garage", controller.filter.text)
        assertEquals(Completion.ALL, controller.filter.completion)
        onNodeWithTag("filter-hidden").assertDoesNotExist()
        onNodeWithText("Post signs").assertIsDisplayed()
        // Clearing the text ends the search for completed tasks as well.
        onNodeWithTag("filter-text").performTextClearance()
        assertEquals(Filter(), controller.filter)
    }

    // [utest->dsn~back~1]
    // [utest->dsn~filter-panel~2]
    @Test
    fun backClosesTheFilterPanelThenReturnsToTheListAndWarnsBeforeItLeaves() = runDesktopComposeUiTest(width = 412, height = 760) {
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        // What the platform calls for its back gesture.
        var back: (() -> Unit)? = null
        var left = 0
        setContent { App(controller, "todo.txt", backHandler = { back = it }, leave = { left++ }) }

        // The panel above the list has a button that closes it.
        onNodeWithTag("open-filter").performClick()
        onNodeWithTag("filter-close").assertIsDisplayed().performClick()
        onNodeWithTag("filter-close").assertIsNotDisplayed()

        onNodeWithTag("open-filter").performClick()
        onNodeWithTag("filter-close").assertIsDisplayed()
        back!!()
        onNodeWithTag("filter-close").assertIsNotDisplayed()
        onNodeWithText(LEAVE_WARNING).assertDoesNotExist()

        controller.view = View.WEEK
        onNodeWithTag("week").assertExists()
        back!!()
        assertEquals(View.LIST, controller.view)
        onNodeWithTag("week").assertDoesNotExist()
        onNodeWithText(LEAVE_WARNING).assertDoesNotExist()

        // From the list with nothing above it, back warns, and leaves when it follows while the warning is shown.
        mainClock.autoAdvance = false
        back!!()
        mainClock.advanceTimeBy(500)
        onNodeWithText(LEAVE_WARNING).assertExists()
        assertEquals(0, left)
        back!!()
        assertEquals(1, left)
        mainClock.advanceTimeBy(500)
        onNodeWithText(LEAVE_WARNING).assertDoesNotExist()

        // A warning that went away counts no longer.
        back!!()
        mainClock.advanceTimeBy(60_000)
        onNodeWithText(LEAVE_WARNING).assertDoesNotExist()
        back!!()
        assertEquals(1, left)
    }

    // [utest->dsn~agenda~1]
    @Test
    fun theWeekShowsAWholeDayWithoutScrollingInAWindowOfAPhone() = runDesktopComposeUiTest(width = 412, height = 760) {
        storage.companions["calendar.txt"] = """
            2026-11-12 w46 Thu  06:00-06:30 Schedule pickup +GarageSale @phone
            2026-11-12 w46 Thu  22:00-23:00 Thank Mom @phone
        """.trimIndent() + "\n"
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt", keyboard = false) }
        controller.view = View.WEEK

        onNodeWithText("06:00").assertExists()
        val window = onNodeWithTag("main-screen").fetchSemanticsNode().boundsInRoot.bottom
        assertTrue(onNodeWithTag("week-hours").fetchSemanticsNode().boundsInRoot.bottom <= window)
    }

    // [utest->dsn~git-setup-dialog~1]
    @Test
    fun onlyAnAddressOfARepositoryIsCloned() {
        for (address in listOf("git@github.com:user/todo.git", "ssh://git@example.org/todo.git", "https://example.org/todo.git")) assertTrue(isGitAddress(address), address)
        for (file in listOf("", "todo.txt", "/home/user/todo.txt", "C:\\Users\\user\\todo.txt", "content://documents/todo.txt")) assertFalse(isGitAddress(file), file)
    }

    // [utest->dsn~recurrence-on-completion~1]
    @Test
    fun completingARecurringTaskAddsItsNextOccurrence() = runComposeUiTest {
        storage.text = "Water plants due:2026-11-10 rec:1w\n"
        start()
        onNodeWithTag("task-done").performClick()
        assertEquals("x Water plants due:2026-11-10 rec:1w\nWater plants due:2026-11-19 rec:1w\n", storage.text)
        onAllNodesWithTag("task").assertCountEquals(1)
    }

    // [utest->dsn~recurrence-except~1]
    @Test
    fun completingARecurringTaskLeavesOutThePeriodsOfTheConfiguration() = runComposeUiTest {
        storage.text = "Prepare the lecture due:2026-11-12 rec:+1w except:lecture-free\n"
        storage.companions["koppter.yml"] = "periods:\n  \"lecture-free\": \"2026-11-16..2026-11-22\"\n"
        start()
        onNodeWithTag("task-done").performClick()
        assertEquals("Prepare the lecture due:2026-11-26 rec:+1w except:lecture-free", storage.text.lines()[1])
    }

    // [utest->dsn~next-actions~1]
    @Test
    fun theListShowsTheNextActionOfEachProjectAndTheOverviewTheProjectsWithoutOne() = runComposeUiTest {
        storage.text = "Book the stand +Fair @phone\nPrint the flyers +Fair\nAsk for an offer +Fair @waiting\nOutline the survey +papers>survey #someday\nFix the bike @home\n"
        start()
        onAllNodesWithTag("task").assertCountEquals(5)
        onNodeWithTag("next-actions").assertTextEquals("Only the next action of each project").performClick()
        onAllNodesWithTag("task").assertCountEquals(2)
        onNodeWithText("Book the stand").assertExists()
        onNodeWithText("Fix the bike").assertExists()
        // It is a criterion of the filter panel and is cleared with the others.
        onNodeWithTag("filter-clear").performClick()
        onNodeWithTag("next-actions").assertIsOff()
        onAllNodesWithTag("task").assertCountEquals(5)

        onNodeWithTag("overview-switch").performClick()
        onAllNodesWithTag("overview-stuck", useUnmergedTree = true).assertCountEquals(0)
        onNodeWithTag("group-PROJECT").performClick()
        onAllNodesWithTag("overview-stuck", useUnmergedTree = true).assertCountEquals(1)
        onNodeWithText("No next action: survey", useUnmergedTree = true).assertExists()
    }

    // [utest->dsn~contextswitcher-sync~1]
    @Test
    fun theFilterReachesContextSwitcherAndComesBackWithoutAnEcho() {
        val sent = mutableListOf<String>()
        val controller = TodoController(
            Settings(contextSwitcherSync = true, filter = "koppter://filter?hashtag=quick"), { storage },
            today = { LocalDate(2026, 11, 12) }, openContextSwitcher = { sent += it },
        )
        assertTrue(controller.syncsContextSwitcher)

        // A change of the projects or contexts is sent, one of the text is not.
        controller.filter = controller.filter.copy(projects = setOf("GarageSale"))
        controller.filter = controller.filter.copy(text = "signs")
        assertEquals(listOf("contextswitcher://filter?project=GarageSale"), sent)

        // What ContextSwitcher sends changes projects and contexts only, and is not sent back.
        assertTrue(controller.applySync("koppter://sync?context=phone"))
        assertEquals(Filter(text = "signs", contexts = setOf("phone"), hashtags = setOf("quick")), controller.filter)
        assertEquals(1, sent.size)
        assertFalse(controller.applySync("koppter://filter?project=Family"))

        controller.filter = controller.filter.copy(contexts = emptySet())
        assertEquals("contextswitcher://filter", sent.last())
    }

    // [utest->dsn~contextswitcher-sync~1]
    @Test
    fun withoutTheSettingNothingIsSentOrTaken() {
        val sent = mutableListOf<String>()
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) }, openContextSwitcher = { sent += it })
        controller.filter = controller.filter.copy(projects = setOf("GarageSale"))
        assertTrue(controller.applySync("koppter://sync?context=phone"))
        assertEquals(setOf("GarageSale"), controller.filter.projects)
        assertEquals(emptySet(), controller.filter.contexts)
        assertEquals(emptyList(), sent)
    }

    // [utest->dsn~app-links~1]
    @Test
    fun aLinkShowsTheTasksItNamesInTheList() = runComposeUiTest {
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }
        onNodeWithTag("board-switch").performClick()
        onNodeWithTag("filter-context-phone").performClick()
        onNodeWithTag("next-actions").performClick()

        // The link replaces what was filtered and shows the list.
        runOnUiThread { controller.openLink("koppter://filter?project=GarageSale") }
        onNodeWithTag("board").assertDoesNotExist()
        onAllNodesWithTag("task").assertCountEquals(2)
        onNodeWithText("Post signs").assertExists()
        onNodeWithTag("next-actions").assertIsOff()

        // A text that is no link of the application changes nothing.
        runOnUiThread { controller.openLink("https://example.org/?project=Family") }
        onAllNodesWithTag("task").assertCountEquals(2)

        runOnUiThread { controller.openLink("koppter://new") }
        onNodeWithTag("edit-heading").assertTextEquals("New task")
    }

    // [utest->dsn~task-link~1]
    @Test
    fun aLinkToATaskOpensItsDialogOrListsTheTasksOfThePage() = runComposeUiTest {
        val page = "https://d.docs.live.net/1/Work.one#Plan&section-id={8D0158A8-979F-4ABA-9DC2-77F6F43A00C8}&page-id={666AC41B-1C96-448D-AF38-3DEF10279206}&end"
        storage.text = "Call the dentist onenote:$page\nBook the hotel onenote:$page\nPost signs +GarageSale\n"
        storage.companions["done.txt"] = "x 2026-10-01 Write the review onenote:https://example.org/Numbers.one\n"
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }

        runOnUiThread { controller.openLink("koppter://task?onenote=666AC41B-1C96-448D-AF38-3DEF10279206&text=Book%20the%20hotel") }
        onNodeWithTag("edit-description").assertTextContains("Book the hotel", substring = true)
        onNodeWithTag("edit-cancel").performClick()
        onNodeWithTag("edit-dialog").assertDoesNotExist()

        // The text was edited since the link was made: of the two tasks of the page, neither is meant more than the other.
        runOnUiThread { controller.openLink("koppter://task?onenote=666AC41B-1C96-448D-AF38-3DEF10279206&text=Call%20the%20doctor") }
        onNodeWithTag("edit-dialog").assertDoesNotExist()
        onAllNodesWithTag("task").assertCountEquals(2)
        assertEquals("666AC41B-1C96-448D-AF38-3DEF10279206", controller.filter.text)

        runOnUiThread { controller.openLink("koppter://task?onenote=https%3A%2F%2Fexample.org%2FNumbers.one&text=Write%20the%20review") }
        onNodeWithTag("edit-dialog").assertDoesNotExist()
    }

    // [utest->dsn~task-link-url~1]
    @Test
    fun aLinkByAddressOpensTheTaskWhoseNoteHoldsIt() = runComposeUiTest {
        storage.text = "Read the paper note:a1.md\nPost signs +GarageSale\n"
        storage.companions["notes/a1.md"] = "See https://example.org/paper"
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }

        runOnUiThread { controller.openLink("koppter://task?url=https%3A%2F%2Fexample.org%2Fpaper%2F") }
        onNodeWithTag("edit-description").assertTextContains("Read the paper", substring = true)
        onNodeWithTag("edit-cancel").performClick()

        runOnUiThread { controller.openLink("koppter://task?url=https%3A%2F%2Fexample.org%2Fother") }
        assertEquals("No task refers to this page any more: https://example.org/other", controller.error)
    }

    // [utest->dsn~task-link~1]
    @Test
    fun aLinkToAnArchivedOrMissingTaskSaysWhy() {
        storage.companions["done.txt"] = "x 2026-10-01 Write the review onenote:https://example.org/Numbers.one\n"
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        controller.openLink("koppter://task?onenote=https%3A%2F%2Fexample.org%2FNumbers.one&text=Write%20the%20review")
        assertEquals("The task is completed and archived in done.txt: Write the review", controller.error)
        controller.openLink("koppter://task?onenote=00000000-0000-0000-0000-000000000000&text=Gone")
        assertEquals("No task refers to this page of OneNote any more, so its link goes at the next synchronization: Gone", controller.error)
    }

    // [utest->dsn~onenote-backlinks~1]
    @Test
    fun theLinksToTheTasksAreSentWhenTheyChanged() {
        storage.text = "Call the dentist onenote:https://example.org/Health.one\nPost signs +GarageSale\n"
        storage.companions["done.txt"] = "x 2026-10-01 Write the review onenote:https://example.org/Numbers.one\n"
        val sent = mutableListOf<List<io.github.koppor.koppter.todotxt.Backlink>>()
        var succeeds = false
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) }, oneNoteBacklinks = { sent += it; succeeds })
        runBlocking { controller.syncBacklinks() }
        assertEquals(listOf("Call the dentist" to false, "Write the review" to true), sent.single().map { it.label to it.done })
        // Not sent successfully: again at the next synchronization.
        runBlocking { controller.syncBacklinks() }
        assertEquals(2, sent.size)
        succeeds = true
        runBlocking { controller.syncBacklinks() }
        runBlocking { controller.syncBacklinks() }
        assertEquals(3, sent.size)
        // A deleted task drops out of the complete set.
        controller.delete(controller.file.entries.first { it.task.description == "Call the dentist" })
        runBlocking { controller.syncBacklinks() }
        assertEquals(listOf("Write the review"), sent.last().map { it.label })
    }

    // [utest->dsn~task-link-text~1]
    @Test
    fun theMenuOfATaskCopiesTheLinkThatOpensIt() = runComposeUiTest {
        storage.text = "Post signs +GarageSale\nBuy milk\n"
        storage.companions["done.txt"] = "x 2026-10-01 Write the review\n"
        var copied: String? = null
        val clipboard = clipboard { copied = it }
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { CompositionLocalProvider(LocalClipboard provides clipboard) { App(controller, "todo.txt") } }

        onNodeWithText("Post signs").performMouseInput { rightClick() }
        onNodeWithTag("menu-copy-link").performClick()
        waitUntil { copied == "koppter://task?text=Post%20signs" }
        onNodeWithTag("due-menu").assertDoesNotExist()

        runOnUiThread { controller.openLink(copied!!) }
        onNodeWithTag("edit-description").assertTextContains("Post signs", substring = true)
        onNodeWithTag("edit-cancel").performClick()

        runOnUiThread { controller.openLink("koppter://task?text=Write%20the%20review") }
        assertEquals("The task is completed and archived in done.txt: Write the review", controller.error)
        runOnUiThread { controller.openLink("koppter://task?text=Gone") }
        assertEquals("No task has this description any more: Gone", controller.error)
    }

    // [utest->dsn~app-link-copy~1]
    @Test
    @Suppress("DEPRECATION")
    fun theMenuOfALabelCopiesTheLinkToItsTasks() = runComposeUiTest {
        storage.text = "Post signs +GarageSale @errands>city #quick\n"
        var copied: String? = null
        val clipboard = clipboard { copied = it }
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { CompositionLocalProvider(LocalClipboard provides clipboard) { App(controller, "todo.txt") } }

        // A label of the task: the menu of the label opens, not that of the card.
        onNodeWithTag("label-project-GarageSale", useUnmergedTree = true).performMouseInput { rightClick() }
        onNodeWithTag("due-menu").assertDoesNotExist()
        onNodeWithTag("copy-link").assertTextEquals("Copy link").performClick()
        waitUntil { copied == "koppter://filter?project=GarageSale" }
        onNodeWithTag("link-menu").assertDoesNotExist()
        onNodeWithTag("label-hashtag-quick", useUnmergedTree = true).performMouseInput { rightClick() }
        onNodeWithTag("copy-link").performClick()
        waitUntil { copied == "koppter://filter?hashtag=quick" }

        // A label of the filter panel has a menu without the link and is not selected by that click.
        onNodeWithTag("filter-context-errands>city").performMouseInput { rightClick() }
        onNodeWithTag("copy-link").assertDoesNotExist()
        onNodeWithTag("rename-label").performClick()
        onNodeWithTag("rename-cancel").performClick()
        onNodeWithTag("filter-clear").assertIsNotEnabled()
        // The card still has its menu.
        onNodeWithText("Post signs").performMouseInput { rightClick() }
        onNodeWithTag("due-menu").assertExists()
    }

    // [utest->dsn~app-link-copy~1]
    @Test
    fun aLongPressOnALabelOfTheFilterPanelOpensItsMenuOnATouchScreen() = runComposeUiTest {
        storage.text = "Post signs +GarageSale @errands>city #quick\nCall Mom @phone\n"
        start()

        // The long press on a label of the filter panel opens the menu and does not select the label.
        onNodeWithTag("filter-context-phone").performTouchInput { longClick() }
        onNodeWithTag("exclude-label").assertExists()
        onNodeWithTag("rename-label").performClick()
        onNodeWithTag("rename-cancel").performClick()
        onAllNodesWithTag("task").assertCountEquals(2)

        // A short touch selects the label as before.
        onNodeWithTag("filter-context-phone").performTouchInput { click() }
        onNodeWithTag("link-menu").assertDoesNotExist()
        onAllNodesWithTag("task").assertCountEquals(1)

        // The label of a task has no menu for a finger: a long press there picks up the card.
        onNodeWithTag("label-context-phone", useUnmergedTree = true).performTouchInput { longClick() }
        onNodeWithTag("link-menu").assertDoesNotExist()
    }

    // [utest->dsn~label-rename~1]
    @Test
    fun aLabelOfTheFilterPanelIsRenamedInAllTasks() = runComposeUiTest {
        storage.text = "Read the survey +papers>survey @desk\nx Write the paper +papers\nSort the shelf +papers2\n"
        storage.companions["ice_recur.txt"] = "weekly ; day Friday - Review the notes +papers\n"
        storage.companions["koppter.yml"] = "project-contexts:\n  \"+papers\": \"@desk\"\n"
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }

        onNodeWithTag("filter-project-papers").performClick()
        onNodeWithTag("filter-project-papers").performMouseInput { rightClick() }
        onNodeWithTag("rename-label").assertTextEquals("Rename\u2026").performClick()
        // The same name, two words and nothing are no new name.
        onNodeWithTag("rename-ok").assertIsNotEnabled()
        onNodeWithTag("rename-name").performTextReplacement("two words")
        onNodeWithTag("rename-ok").assertIsNotEnabled()
        onNodeWithTag("rename-name").performTextReplacement("articles")
        onNodeWithTag("rename-ok").performClick()

        // The project below it follows, and so do the completed task, the scheduled tasks and the filter.
        assertEquals("Read the survey +articles>survey @desk\nx Write the paper +articles\nSort the shelf +papers2\n", storage.text)
        assertEquals("weekly ; day Friday - Review the notes +articles\n", storage.companions["ice_recur.txt"])
        assertEquals("Rename +papers to +articles", storage.changes.last())
        // The contexts of the project are those of its new name.
        assertEquals(listOf("desk"), controller.contextsOf("articles"))
        assertEquals(emptyList(), controller.contextsOf("papers"))
        assertEquals(setOf("articles"), controller.filter.projects)
        onNodeWithTag("filter-project-articles").assertIsOn()
        onNodeWithTag("filter-project-papers").assertDoesNotExist()

        // A hashtag does not start with a digit.
        storage.text += "Buy paint #home\n"
        runOnUiThread { controller.load() }
        onNodeWithTag("filter-hashtag-home").performScrollTo().performMouseInput { rightClick() }
        onNodeWithTag("rename-label").performClick()
        onNodeWithTag("rename-name").performTextReplacement("2026")
        onNodeWithTag("rename-ok").assertIsNotEnabled()
        onNodeWithTag("rename-name").performTextReplacement("house")
        onNodeWithTag("rename-ok").performClick()
        assertEquals("Buy paint #house", storage.text.trim().lines().last())
    }

    // [utest->dsn~filter-exclusion~1]
    @Test
    fun theMenuOfALabelOfTheFilterPanelHidesItsTasks() = runComposeUiTest {
        storage.text = "Book the stand +Fair @phone #import\nPrint the flyers +Fair #import\nFix the bike @home\nCall Mom\n"
        start()
        onAllNodesWithTag("task").assertCountEquals(4)
        onNodeWithTag("filter-hashtag-import").performMouseInput { rightClick() }
        onNodeWithTag("exclude-label").assertTextEquals("Hide these tasks").performClick()
        onAllNodesWithTag("task").assertCountEquals(2)
        onNodeWithText("Fix the bike").assertExists()
        // The hashtag stands beside the title as excluded and is not offered below it.
        onNodeWithTag("filter-hashtag-import").assertDoesNotExist()
        onNodeWithTag("filter-hashtag-import-excluded").assertExists()
        // The inbox and the overview follow the filter.
        onNodeWithText("Inbox (1)").assertExists()

        // A click on the excluded label shows its tasks again.
        onNodeWithTag("filter-hashtag-import-excluded").performClick()
        onAllNodesWithTag("task").assertCountEquals(4)
        onNodeWithTag("filter-hashtag-import").assertExists()

        // Excluding a selected label ends its selection, and the exclusion is cleared with the other filters.
        onNodeWithTag("filter-project-Fair").performClick()
        onAllNodesWithTag("task").assertCountEquals(2)
        onNodeWithTag("filter-project-Fair").performTouchInput { longClick() }
        onNodeWithTag("exclude-label").performClick()
        onAllNodesWithTag("task").assertCountEquals(2)
        onNodeWithText("Call Mom").assertExists()
        onNodeWithTag("filter-clear").performClick()
        onAllNodesWithTag("task").assertCountEquals(4)
    }

    // [utest->dsn~filter-remembered~1]
    @Test
    fun theFilterIsThereAgainAfterARestart() = runComposeUiTest {
        var saved = Settings()
        val controller = TodoController(Settings(), { storage }, saveSettings = { saved = it }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }
        onNodeWithTag("filter-context-phone").performMouseInput { rightClick() }
        onNodeWithTag("exclude-label").performClick()
        onAllNodesWithTag("task").assertCountEquals(1)
        assertEquals("koppter://filter?not-context=phone", saved.filter)

        // The application starts again with the settings it saved.
        val restarted = TodoController(saved, { storage }, today = { LocalDate(2026, 11, 12) })
        assertEquals(listOf("Post signs"), restarted.visible.map { it.task.description })

        // The filter that restricts nothing is not kept, and another file starts without the filter of this one.
        onNodeWithTag("filter-clear").performClick()
        assertEquals("", saved.filter)
        onNodeWithTag("filter-project-GarageSale").performClick()
        runOnUiThread { controller.updateSettings(controller.settings.copy(todoFile = "other.txt")) }
        assertEquals("", saved.filter)
        assertEquals(true, controller.filter.isDefault)
    }

    // [utest->dsn~top-tasks~1]
    @Test
    fun theTopViewShowsTheFirstTasksOnly() = runComposeUiTest {
        start(Settings(topCount = 2))
        onNodeWithTag("top").assertTextEquals("Only the first 2 tasks").performClick()
        onAllNodesWithTag("task").assertCountEquals(2)
        onNodeWithText("Thank Mom").assertExists()
        onNodeWithText("Schedule pickup").assertExists()
        // It is a criterion of the filter panel and is cleared with the others.
        onNodeWithTag("filter-clear").performClick()
        onNodeWithTag("top").assertIsOff()
        onAllNodesWithTag("task").assertCountEquals(3)
    }

    // [utest->dsn~view-options~1]
    @Test
    fun oneViewIsAlwaysSelected() = runComposeUiTest {
        start()
        onNodeWithTag("list-switch").assertIsSelected()
        onNodeWithTag("overview-switch").performClick()
        onNodeWithTag("overview-switch").assertIsSelected()
        // A click on the selected view leaves it selected.
        onNodeWithTag("overview-switch").performClick()
        onNodeWithTag("overview-switch").assertIsSelected()
        // The overview has tiles for contexts, projects or hashtags; the agenda has nothing to choose.
        onNodeWithTag("group-PROJECT").assertExists()
        onNodeWithTag("group-DUE").assertDoesNotExist()
        onNodeWithTag("agenda-switch").performClick()
        onNodeWithTag("group-PROJECT").assertDoesNotExist()
        onNodeWithTag("list-switch").performClick()
        onAllNodesWithTag("task").assertCountEquals(3)
    }

    // [utest->dsn~list-groups~1]
    @Test
    fun theHeadingOfAGroupStaysWhileItsTasksAreScrolled() = runComposeUiTest {
        storage.text = (1..40).joinToString("") { "Sort box $it\n" }
        start()
        val top = onNodeWithTag("list-group").fetchSemanticsNode().boundsInRoot.top
        onNodeWithTag("task-list").performScrollToIndex(30)
        onNodeWithText("Sort box 1").assertDoesNotExist()
        onNodeWithTag("list-group").assertIsDisplayed().assertTextEquals("Later (40)")
        assertEquals(top, onNodeWithTag("list-group").fetchSemanticsNode().boundsInRoot.top)
    }

    // [utest->dsn~list-groups~1]
    @Test
    fun aChangeOfTheFilterScrollsTheListToItsTop() = runComposeUiTest {
        storage.text = (1..40).joinToString("") { "Sort box $it\n" }
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }
        onNodeWithTag("task-list").performScrollToIndex(30)
        controller.filter = controller.filter.copy(text = "box 3")
        onNodeWithText("Sort box 1").assertDoesNotExist()
        controller.filter = controller.filter.copy(text = "")
        onNodeWithText("Sort box 1").assertIsDisplayed()
    }

    // [utest->dsn~list-groups~1]
    // [utest->dsn~view-options~1]
    @Test
    fun theListIsDividedIntoGroupsWithHeadings() = runComposeUiTest {
        storage.text += "Order the cake +Family +GarageSale\n"
        start()
        // Without groups, the open tasks that are not overdue are the only part.
        onNodeWithTag("list-group").assertTextEquals("Later (4)")
        onNodeWithTag("group-PROJECT").performClick()
        onAllNodesWithTag("list-group").assertCountEquals(3)
        onNodeWithText("+Family (1)").assertExists()
        onNodeWithText("+GarageSale (3)").assertExists()
        onNodeWithText("No project (1)").assertExists()
        // A task with two projects stands in both groups.
        onAllNodesWithText("Order the cake").assertCountEquals(2)
        // A step stays within the group: the last task of a group has no way down.
        onAllNodesWithTag("task-down")[0].assertIsNotEnabled()
        // A second click on the attribute shows the list without groups again.
        onNodeWithTag("group-PROJECT").performClick()
        onNodeWithTag("list-group").assertTextEquals("Later (4)")
        onAllNodesWithTag("task").assertCountEquals(4)
    }

    // [utest->dsn~board~1]
    // [utest->dsn~view-options~1]
    @Test
    fun theBoardShowsOneColumnPerGroup() = runComposeUiTest {
        start()
        onNodeWithTag("board-switch").performClick()
        onAllNodesWithTag("board-column").assertCountEquals(3)
        // A priority is drawn as at the tasks, next to the number of its tasks.
        onAllNodesWithTag("board-column-title")[0].assertTextEquals("A", "(1)")
        onNodeWithText("No priority (1)").assertExists()

        onNodeWithTag("group-PROJECT").performClick()
        onAllNodesWithTag("board-column").assertCountEquals(2)
        onNodeWithText("+GarageSale (2)").assertExists()
        onNodeWithText("No project (1)").assertExists()

        // A task on the board is completed and edited like a task in the list.
        onNodeWithText("Thank Mom").performClick()
        onNodeWithTag("edit-dialog").assertExists()
    }

    // [utest->dsn~onenote-links~1]
    @Test
    fun aLinkOfOneNotePastedIntoTheNoteBecomesTwoMarkdownLinks() = runComposeUiTest {
        start()
        openTask("Post signs")
        onNodeWithTag("edit-note").performScrollTo().performTextInput("https://example.org/view?page=7\nonenote:https://example.org/Notes.one#Signs&end")
        // The cursor stands behind the links.
        onNodeWithTag("edit-note").performTextInput("\nAsk there")
        val links = "- [OneNote Desktop](onenote:https://example.org/Notes.one#Signs&end)\n- [OneNote Web](https://example.org/view?page=7)\nAsk there"
        onNodeWithTag("edit-note").assertTextEquals("Note (Markdown)", links)
        onNodeWithTag("edit-save").performClick()
        assertEquals(links, storage.companions.entries.single { it.key.startsWith("notes/") }.value)
    }

    // [utest->dsn~notes~1]
    @Test
    fun aNoteIsKeptInAFileNamedByATag() = runComposeUiTest {
        storage.text += "Water the plants note:abc.txt\n"
        storage.companions["notes/abc.txt"] = "Not the cactus"
        start()
        openTask("Post signs")
        onNodeWithTag("edit-note").performScrollTo().performTextInput("Ask the neighbors first")
        onNodeWithTag("edit-save").performClick()

        val line = storage.text.lines()[1]
        val name = Regex("^Post signs \\+GarageSale note:([0-9a-z]{3}\\.md)$").matchEntire(line)!!.groupValues[1]
        assertEquals("Ask the neighbors first", storage.companions["notes/$name"])

        openTask("Post signs")
        onNodeWithTag("edit-note").assertTextEquals("Note (Markdown)", "Ask the neighbors first")
        onNodeWithTag("edit-note").performScrollTo().performTextReplacement("Ask the neighbors first, then the school")
        onNodeWithTag("edit-save").performClick()
        assertEquals(line, storage.text.lines()[1])
        assertEquals("Ask the neighbors first, then the school", storage.companions["notes/$name"])
        assertEquals("Edit note: Post signs", storage.changes.last())

        // A note of the add-on keeps its file with the extension it has.
        openTask("Water the plants")
        onNodeWithTag("edit-note").performScrollTo().performTextReplacement("Not the cactus, twice the fern")
        onNodeWithTag("edit-save").performClick()
        assertEquals(true, "Water the plants note:abc.txt" in storage.text)
        assertEquals("Not the cactus, twice the fern", storage.companions["notes/abc.txt"])
    }

    // [utest->dsn~ice-recur-run~1]
    @Test
    fun scheduledTasksAreAddedOncePerDay() = runComposeUiTest {
        storage.companions["ice_recur.txt"] = "daily - (A) Check mail\nweekly ; day Friday - Take out trash\n"
        start()
        mainClock.advanceTimeBy(2_500)
        assertEquals("(A) Check mail", storage.text.trim().lines().last())
        assertEquals("Add recurring tasks", storage.changes.last())

        onNodeWithText("Check mail").assertExists()
        onAllNodesWithTag("task-done")[0].performClick()
        mainClock.advanceTimeBy(2_500)
        assertEquals(1, storage.text.lines().count { "Check mail" in it })
    }

    // [utest->dsn~expiry~1]
    @Test
    fun anOpenTaskIsRemovedAfterItsLastDay() = runComposeUiTest {
        storage.text = "Put out the bins exp:2026-11-11\nWater the plants exp:2026-11-12\nx 2026-11-10 Buy milk exp:2026-11-10\n"
        start()
        mainClock.advanceTimeBy(2_500)
        assertEquals("Water the plants exp:2026-11-12\nx 2026-11-10 Buy milk exp:2026-11-10\n", storage.text)
        assertEquals("Remove expired task: Put out the bins", storage.changes.last())
        onNodeWithText("Put out the bins").assertDoesNotExist()
    }

    // [utest->dsn~expired-occurrence~1]
    @Test
    fun anExpiredRecurringTaskMovesOnToItsNextOccurrence() = runComposeUiTest {
        storage.text = "Put out the bins exp:2026-11-11\nPrepare the lecture due:2026-11-11 exp:2026-11-11 rec:+1w\n"
        start()
        mainClock.advanceTimeBy(2_500)
        assertEquals("Prepare the lecture due:2026-11-18 exp:2026-11-18 rec:+1w\n", storage.text)
        assertEquals("Remove expired task: Put out the bins; Skip expired task: Prepare the lecture", storage.changes.last())
    }

    // [utest->dsn~archive~2]
    @Test
    fun tasksCompletedMoreThanTheDaysOfTheConfigurationAgoAreMovedToDoneTxt() = runComposeUiTest {
        storage.text = "x 2026-10-12 Call Mom\nx 2026-10-13 Buy milk\nWater the plants\n"
        storage.companions["done.txt"] = "x 2026-08-01 Pay the rent\n"
        storage.companions["koppter.yml"] = "archive:\n  days: 30\n"
        start()
        mainClock.advanceTimeBy(2_500)
        assertEquals("x 2026-10-13 Buy milk\nWater the plants\n", storage.text)
        assertEquals("x 2026-08-01 Pay the rent\nx 2026-10-12 Call Mom\n", storage.companions["done.txt"])
        assertEquals("Archive completed tasks", storage.changes.last())
    }

    // [utest->dsn~archive-menu~1]
    @Test
    fun theMenusOfATaskAndOfTheGroupDoneArchiveCompletedTasks() = runComposeUiTest {
        storage.text = "Water the plants\nx 2026-11-10 Call Mom\nx 2026-11-11 Buy milk\nx 2026-11-11 Pay the rent\n"
        start()
        onNodeWithTag("filter-done").performClick()
        onNodeWithText("Call Mom").performMouseInput { rightClick() }
        onNodeWithTag("menu-archive").performClick()
        assertEquals("Water the plants\nx 2026-11-11 Buy milk\nx 2026-11-11 Pay the rent\n", storage.text)
        assertEquals("x 2026-11-10 Call Mom\n", storage.companions["done.txt"])
        assertEquals("Archive task: Call Mom", storage.changes.last())

        onNodeWithText("Done (2)").performMouseInput { rightClick() }
        onNodeWithTag("menu-archive-group").performClick()
        assertEquals("Water the plants\n", storage.text)
        assertEquals("x 2026-11-10 Call Mom\nx 2026-11-11 Buy milk\nx 2026-11-11 Pay the rent\n", storage.companions["done.txt"])
        onNodeWithText("Buy milk").assertDoesNotExist()
        // An open task is not offered that.
        onNodeWithText("Water the plants").performMouseInput { rightClick() }
        onNodeWithTag("menu-archive").assertDoesNotExist()
    }

    // [utest->dsn~ice-recur-suggestion~1]
    @Test
    fun withoutAScheduleFileTheEditorSuggestsTheWeeklyReview() = runComposeUiTest {
        // A Friday.
        val controller = TodoController(Settings(), { storage }, today = { LocalDate(2026, 11, 13) })
        setContent { App(controller, "todo.txt") }
        mainClock.advanceTimeBy(2_500)
        // Nothing is scheduled without a file.
        assertEquals(0, storage.text.lines().count { "Weekly review" in it })

        onNodeWithTag("open-schedule").performClick()
        onNodeWithTag("schedule-text").assertTextContains("weekly ; day Friday - Weekly review @review dur:1h", substring = true)
        onNodeWithTag("schedule-suggestion").assertExists()
        assertEquals(null, storage.companions["ice_recur.txt"])
        // Saving writes the entry to the file, and from then on it is a schedule like any other.
        onNodeWithTag("schedule-save").performClick()
        assertEquals("weekly ; day Friday - Weekly review @review dur:1h\n", storage.companions["ice_recur.txt"])
        assertEquals("Weekly review @review dur:1h", storage.text.trim().lines().last())

        onNodeWithTag("open-schedule").performClick()
        onNodeWithTag("schedule-suggestion").assertDoesNotExist()
    }

    // [utest->dsn~ice-recur-suggestion~1]
    @Test
    fun anEmptyScheduleFileGetsNoSuggestion() = runComposeUiTest {
        storage.companions["ice_recur.txt"] = ""
        start()
        onNodeWithTag("open-schedule").performClick()
        onNodeWithTag("schedule-suggestion").assertDoesNotExist()
        onNodeWithTag("schedule-text").assertTextContains("")
    }

    // [utest->dsn~ice-recur-run~1]
    @Test
    fun scheduledTasksOfDaysWithoutARunAreAdded() = runComposeUiTest {
        // Today is Thursday; the last run was on Sunday.
        storage.companions["ice_recur.txt"] = "weekly ; day Monday - Plan the week\nweekly ; day Saturday - Clean the kitchen\n"
        start(Settings(iceRecurLastRun = "2026-11-08", writeDates = true))
        mainClock.advanceTimeBy(2_500)

        assertEquals("2026-11-09 Plan the week", storage.text.trim().lines().last())
        assertEquals(0, storage.text.lines().count { "kitchen" in it })
    }

    // [utest->dsn~ice-recur-editor~1]
    @Test
    fun theScheduleIsEditedAndANewEntryAddsItsTaskOfToday() = runComposeUiTest {
        storage.companions["ice_recur.txt"] = "weekly ; day Thursday - Put out the bin\n"
        start(Settings(iceRecurLastRun = "2026-11-12"))
        onNodeWithTag("open-schedule").performClick()
        onNodeWithTag("schedule-line-1").assertTextEquals("Line 1: next on Thu 2026-11-12")

        onNodeWithTag("schedule-text").performTextReplacement("weekly ; day Thursday - Put out the bin\ndaily - Check the mail\nsometimes - Dream\nweekly ; day Monday - Plan the week")
        onNodeWithTag("schedule-line-3").assertTextEquals("Line 3 is not understood")
        onNodeWithTag("schedule-line-4").assertTextEquals("Line 4: next on Mon 2026-11-16")
        onNodeWithTag("schedule-save").performClick()

        assertEquals("weekly ; day Thursday - Put out the bin\ndaily - Check the mail\nsometimes - Dream\nweekly ; day Monday - Plan the week\n", storage.companions["ice_recur.txt"])
        assertEquals("Edit scheduled tasks", storage.changes.last())
        // Only the new entry that occurs today adds its task; the entry that was there ran already.
        assertEquals("Check the mail", storage.text.trim().lines().last())
        assertEquals(0, storage.text.lines().count { "bin" in it || "Plan" in it })
        onNodeWithText("Check the mail").assertExists()
    }

    // [utest->dsn~board-drag~1]
    @Test
    fun draggingACardToAnotherColumnChangesTheTask() = runComposeUiTest {
        start()
        onNodeWithTag("board-switch").performClick()
        // The columns are A, B and "No priority", 328 pixels apart; the card of column B goes to column A.
        onNodeWithText("Schedule pickup").performMouseInput {
            moveTo(center)
            press()
            moveBy(Offset(-30f, 0f))
            moveBy(Offset(-300f, 0f))
        }
        onNodeWithTag("task-dragged").assertExists()
        // The description now exists twice, in the card and at the pointer, so the board takes the release.
        onNodeWithTag("board").performMouseInput { release() }

        assertEquals("(A) Schedule pickup +GarageSale @phone", storage.text.lines()[0])
        assertEquals("Move task to A: Schedule pickup", storage.changes.last())
        onAllNodesWithTag("board-column-title")[0].assertTextEquals("A", "(2)")
        onNodeWithTag("task-dragged").assertDoesNotExist()
        onNodeWithTag("edit-dialog").assertDoesNotExist()
    }

    // [utest->dsn~board-drag~1]
    @Test
    fun aCardIsDraggedWithTheFingerAfterALongPress() = runComposeUiTest {
        start()
        onNodeWithTag("board-switch").performClick()
        onNodeWithText("Schedule pickup").performTouchInput {
            down(center)
            advanceEventTime(1000)
            moveBy(Offset(-330f, 0f))
            up()
        }

        assertEquals("(A) Schedule pickup +GarageSale @phone", storage.text.lines()[0])
        // The move dragged the card instead of opening its menu.
        onNodeWithTag("due-menu").assertDoesNotExist()
        onNodeWithTag("edit-dialog").assertDoesNotExist()
    }

    // [utest->dsn~board-matrix~1]
    @Test
    fun draggingACardToAnotherQuadrantOfTheMatrixChangesTheTask() = runComposeUiTest {
        start()
        // The list has no such groups.
        onNodeWithTag("group-MATRIX").assertDoesNotExist()
        onNodeWithTag("board-switch").performClick()
        onNodeWithTag("group-MATRIX").performClick()
        onAllNodesWithTag("board-column").assertCountEquals(4)
        onNodeWithTag("matrix-rule").assertTextEquals("Important: priority A to B. Urgent: due within 3 days.")
        val quadrants = onAllNodesWithTag("board-column").fetchSemanticsNodes().map { it.boundsInRoot }
        // Two by two: the second beside the first, the third below it.
        assertEquals(quadrants[0].top, quadrants[1].top)
        assertEquals(quadrants[0].left, quadrants[2].left)

        val card = onNodeWithText("Schedule pickup").fetchSemanticsNode().boundsInRoot
        val way = quadrants[3].center - card.center
        onNodeWithText("Schedule pickup").performMouseInput {
            moveTo(center)
            press()
            moveBy(way * 0.1f)
            moveBy(way * 0.9f)
        }
        onNodeWithTag("board").performMouseInput { release() }
        assertEquals("(C) Schedule pickup +GarageSale @phone", storage.text.lines()[0])
        assertEquals("Move task to Neither: Schedule pickup", storage.changes.last())
    }

    // [utest->dsn~board-defined-columns~1]
    // [utest->dsn~settings-dialog~1]
    @Test
    fun columnsDefinedInTheSettingsFormTheBoard() = runComposeUiTest {
        // The configuration is compared as a whole.
        storage.companions.remove("koppter.yml")
        start()
        onNodeWithTag("board-switch").performClick()
        // [utest->dsn~config-defaults~1]
        // Without columns in the configuration, the default ones are there, and the settings show them.
        onNodeWithTag("group-FILTER").performClick()
        onNodeWithText("Today (0)").assertExists()
        onNodeWithText("Next (3)").assertExists()
        onNodeWithText("Waiting (0)").assertExists()
        onNodeWithText("Someday (0)").assertExists()

        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-tab-tasks").performClick()
        onNodeWithTag("settings-board-columns").assertTextContains("Today = due:<=today -@waiting\nNext = -@waiting -#someday\nWaiting = @waiting\nSomeday = #someday")
        onNodeWithTag("settings-board-columns").performTextReplacement("Phone = @phone\nSoon = due:<2w\nNothing = +Nowhere")
        onNodeWithTag("settings-save").performClick()
        assertEquals(
            "# Configuration of koppter for the todo.txt file in this directory\n" +
                "board-columns:\n  \"Phone\": \"@phone\"\n  \"Soon\": \"due:<2w\"\n  \"Nothing\": \"+Nowhere\"\n",
            storage.companions["koppter.yml"],
        )
        assertEquals("Edit board columns", storage.changes.last())

        onNodeWithText("Phone (2)").assertExists()
        onNodeWithText("Soon (1)").assertExists()
        onNodeWithText("Nothing (0)").assertExists()
        onNodeWithText("A (1)").assertDoesNotExist()
    }

    // [utest->dsn~board-defined-columns~1]
    @Test
    fun columnsThatAnotherDeviceDefinedAppear() = runComposeUiTest {
        start()
        onNodeWithTag("board-switch").performClick()
        storage.companions["koppter.yml"] = "board-columns:\n  Phone: \"@phone\"\n"
        mainClock.advanceTimeBy(5_000)

        onNodeWithTag("group-FILTER").performClick()
        onNodeWithText("Phone (2)").assertExists()
    }

    // [utest->dsn~board-move-to-filter~1]
    @Test
    fun draggingACardToAColumnDefinedByAFilterMakesTheTaskMatchTheFilter() = runComposeUiTest {
        storage.companions["koppter.yml"] = "board-columns:\n  Phone: \"@phone\"\n  Garage: +GarageSale\n"
        start()
        onNodeWithTag("board-switch").performClick()
        onNodeWithTag("group-FILTER").performClick()
        onNodeWithText("Garage (2)").assertExists()

        onNodeWithText("Thank Mom").performMouseInput {
            moveTo(center)
            press()
            moveBy(Offset(30f, 0f))
            moveBy(Offset(300f, 0f))
        }
        onNodeWithTag("board").performMouseInput { release() }

        assertEquals("(A) Thank Mom +GarageSale @phone due:2026-11-20", storage.text.lines()[2])
        assertEquals("Move task to Garage: Thank Mom", storage.changes.last())
        onNodeWithText("Garage (3)").assertExists()
        // The task matches the filter of its former column as before.
        onNodeWithText("Phone (2)").assertExists()
    }

    // [utest->dsn~hashtags-in-ui~1]
    @Test
    fun hashtagsAreLabelsFilterCriteriaAndEditableInTheDialog() = runComposeUiTest {
        start()
        onNodeWithTag("filter-hashtag-urgent").assertDoesNotExist()

        openTask("Post signs")
        onNodeWithTag("edit-hashtag-add").performTextInput("123 ")
        onNodeWithTag("edit-hashtag-add").performTextInput("#urgent ")
        // A name is taken with or without its sign, and a currency sign starts a name as a letter does.
        onNodeWithTag("edit-hashtag-add").performTextInput("$$$ ")
        onNodeWithTag("edit-line").assertTextEquals("Post signs +GarageSale #urgent #$$$")
        // The dialog is higher than the window of the test.
        onNodeWithTag("edit-save").performClick()

        assertEquals("Post signs +GarageSale #urgent #$$$", storage.text.lines()[1])
        // On the card and in the filter panel.
        onAllNodesWithText("#urgent", useUnmergedTree = true).assertCountEquals(2)
        onNodeWithTag("filter-hashtag-urgent").performClick()
        onAllNodesWithTag("task").assertCountEquals(1)

        onNodeWithTag("board-switch").performClick()
        onNodeWithTag("group-HASHTAG").performClick()
        onNodeWithText("#urgent (1)").assertExists()
    }

    // [utest->dsn~edit-dependencies~1]
    @Test
    fun aTaskChosenInTheDialogIsWaitedFor() = runComposeUiTest {
        start()
        openTask("Post signs")
        onNodeWithTag("edit-waits-add").performScrollTo().performTextInput("pickup")
        onNodeWithTag("edit-waits-suggest-0").performClick()
        onNodeWithTag("edit-line").assertTextEquals("Post signs +GarageSale id:1")
        onNodeWithTag("edit-save").performClick()

        assertEquals(listOf("(B) Schedule pickup +GarageSale @phone p:1", "Post signs +GarageSale id:1"), storage.text.lines().take(2))
        openTask("Post signs")
        onNodeWithTag("edit-waits-0").assertExists()
    }

    // [utest->dsn~family-view~1]
    // [utest->dsn~family-day~1]
    // [utest->dsn~stars~1]
    @Test
    fun theFamilyViewShowsTheDayOfEachMemberAndGivesStarsForCompletedTasks() = runComposeUiTest {
        val anna = MemoryStorage("Feed the cat\nMow the lawn stars:3\nChoir due:2026-11-12 at:19:00 dur:1h\nPack the bag due:2026-11-13\n")
            .apply { companions["calendar.txt"] = "2026-11-12 w46 Thu  08:00-13:00 Absent\n" }
        // Completed on the Tuesday of the week of today.
        val ben = MemoryStorage("x 2026-11-10 Wash the car stars:2\n")
        val lists = SharedLists(storage, listOf("anna" to anna, "ben" to ben))
        val controller = TodoController(Settings(), { lists }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }
        onNodeWithTag("family-switch").performClick()

        onNodeWithTag("family-day").assertTextEquals("Today, Thu 2026-11-12")
        onNodeWithTag("family-rank-ben").assertTextEquals("1. ben 2")
        onNodeWithTag("family-rank-anna").assertTextEquals("2. anna 0")
        // The calendar of the list and the task with a time, which is no task to tick off.
        onNodeWithText("08:00-13:00 Absent").assertExists()
        onNodeWithText("19:00-20:00 Choir").assertExists()
        // The floating button for a new task would cover the calendar; each member has a button.
        onNodeWithTag("new-task").assertDoesNotExist()
        onAllNodesWithTag("family-task").assertCountEquals(2)
        onNodeWithText("Pack the bag").assertDoesNotExist()

        // Completing a task writes its day, which the ranking needs, also where the settings write no dates.
        onAllNodesWithTag("family-toggle")[1].performClick()
        assertEquals("x 2026-11-12 Mow the lawn stars:3", anna.text.lines()[1])
        onNodeWithTag("family-rank-anna").assertTextEquals("1. anna 3")
        onNodeWithTag("family-rank-ben").assertTextEquals("2. ben 2")
        onNodeWithTag("ranking-day").performClick()
        onNodeWithTag("family-rank-ben").assertTextEquals("2. ben 0")
        assertEquals("DAY", controller.settings.rankingPeriod)
        // Reopened, the task gives no star.
        onAllNodesWithTag("family-toggle")[1].performClick()
        assertEquals("Mow the lawn stars:3", anna.text.lines()[1])
        onNodeWithTag("family-rank-anna").assertTextEquals("1. anna 0")

        onNodeWithTag("family-next").performClick()
        onNodeWithTag("family-day").assertTextEquals("Fri 2026-11-13")
        onNodeWithText("Pack the bag").assertExists()
        onNodeWithText("Feed the cat").assertDoesNotExist()
        onNodeWithText("19:00-20:00 Choir").assertDoesNotExist()
        onNodeWithTag("family-today").performClick()
        onNodeWithText("Feed the cat").assertExists()

        // A new task of a member goes to the list of the member.
        onNodeWithTag("family-add-ben").performClick()
        onNodeWithTag("edit-description").performTextInput("Do the homework")
        onNodeWithTag("edit-save").performClick()
        assertEquals("Do the homework", ben.text.lines()[1])
        onNodeWithText("Do the homework").assertExists()
    }

    // [utest->dsn~tasks-of-several-members~1]
    @Test
    fun aTaskOfSeveralMembersStandsInTheColumnOfEachAndGivesItsStarsToTheOneInWhoseColumnItIsTickedOff() = runComposeUiTest {
        storage.text = "Tidy the hallway @anna @ben stars:2\n"
        val controller = TodoController(Settings(view = "FAMILY"), { SharedLists(storage, listOf("anna" to MemoryStorage(""), "ben" to MemoryStorage(""))) }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }

        onAllNodesWithText("Tidy the hallway").assertCountEquals(2)
        onNode(hasTestTag("family-with") and hasAnyAncestor(hasTestTag("family-tasks-ben")), useUnmergedTree = true).assertTextEquals("With anna")
        onNode(hasTestTag("family-toggle") and hasAnyAncestor(hasTestTag("family-tasks-ben"))).performClick()
        assertEquals("x 2026-11-12 Tidy the hallway @anna @ben stars:2 doneby:ben\n", storage.text)
        onNodeWithTag("family-rank-ben").assertTextEquals("1. ben 2")
        onNodeWithTag("family-rank-anna").assertTextEquals("2. anna 0")
        // The one line is done for both, and either of them reopens it.
        onNode(hasTestTag("family-toggle") and hasAnyAncestor(hasTestTag("family-tasks-anna"))).assertIsOn().performClick()
        assertEquals("Tidy the hallway @anna @ben stars:2\n", storage.text)
    }

    private fun ComposeUiTest.startFamily() {
        val anna = MemoryStorage("Feed the cat\n").apply { companions["calendar.txt"] = "2026-11-12 w46 Thu  08:00-13:00 Absent\n" }
        val controller = TodoController(Settings(view = "FAMILY"), { SharedLists(storage, listOf("anna" to anna, "ben" to MemoryStorage("Mow the lawn\n"))) }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }
    }

    // [utest->dsn~family-view~1]
    @Test
    fun theFamilyViewShowsTheTasksBelowTheCalendarInAHighWindow() = runDesktopComposeUiTest(width = 412, height = 760) {
        startFamily()
        val calendar = onNodeWithTag("family-calendar-ben").fetchSemanticsNode().boundsInRoot
        val anna = onNodeWithTag("family-tasks-anna").fetchSemanticsNode().boundsInRoot
        val ben = onNodeWithTag("family-tasks-ben").fetchSemanticsNode().boundsInRoot
        assertTrue(anna.top >= calendar.bottom, "the tasks $anna stand below the calendar $calendar")
        assertTrue(ben.top >= anna.bottom, "a phone has no room for the tasks of two members $anna and $ben beside each other")
    }

    // [utest->dsn~family-view~1]
    @Test
    fun theFamilyViewShowsTheTasksBesideTheCalendarInAWindowWiderThanHigh() = runDesktopComposeUiTest(width = 760, height = 412) {
        startFamily()
        val calendar = onNodeWithTag("family-calendar-ben").fetchSemanticsNode().boundsInRoot
        val anna = onNodeWithTag("family-tasks-anna").fetchSemanticsNode().boundsInRoot
        val ben = onNodeWithTag("family-tasks-ben").fetchSemanticsNode().boundsInRoot
        assertTrue(anna.left >= calendar.right, "the tasks $anna stand beside the calendar $calendar")
        assertTrue(ben.top >= anna.bottom && ben.left == anna.left, "the tasks of the members $anna and $ben stand below each other")
    }

    // [utest->dsn~family-view~1]
    @Test
    fun theFamilyViewSaysThatTasksFollowBelowThoseInView() = runDesktopComposeUiTest(width = 760, height = 412) {
        val anna = MemoryStorage((1..8).joinToString("") { "Task $it\n" })
        val controller = TodoController(Settings(view = "FAMILY"), { SharedLists(storage, listOf("anna" to anna, "ben" to MemoryStorage("Mow the lawn\n"))) }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }
        onNodeWithTag("family-more").assertTextEquals("More tasks below")
        onNodeWithText("Mow the lawn").performScrollTo()
        onNodeWithTag("family-more").assertDoesNotExist()
    }

    // [utest->dsn~family-view~1]
    @Test
    fun withoutMembersThereIsNoFamilyView() = runComposeUiTest {
        start(Settings(view = "FAMILY"))
        onNodeWithTag("family-switch").assertDoesNotExist()
        onNodeWithTag("family").assertDoesNotExist()
        onAllNodesWithTag("task").assertCountEquals(3)
    }

    // [utest->dsn~absences~1]
    @Test
    fun theCalendarsOfAMemberBecomeAbsencesInTheCalendarOfTheList() = runComposeUiTest {
        val anna = MemoryStorage("Feed the cat\n").apply { companions["calendar.txt"] = "2026-11-12 w46 Thu  07:00-07:30 Absent. 16:00-17:00 Swimming\n" }
        val ben = MemoryStorage("Mow the lawn\n").apply { companions["calendar.txt"] = "2026-11-12 w46 Thu  10:00-11:00 Absent\n" }
        val lists = SharedLists(storage, listOf("anna" to anna, "ben" to ben))
        val event = "BEGIN:VCALENDAR\r\nBEGIN:VEVENT\r\nSUMMARY:Salary talk\r\nDTSTART:20261112T090000\r\nDTEND:20261112T123000\r\nEND:VEVENT\r\nEND:VCALENDAR\r\n"
        val settings = Settings(view = "FAMILY", memberCalendars = "Anna = https://calendar.example.org/secret/anna.ics\nben = https://calendar.example.org/secret/ben.ics\ncarl = https://calendar.example.org/carl.ics")
        val controller = TodoController(
            settings, { lists }, today = { LocalDate(2026, 11, 12) },
            fetch = { address -> if ("anna" in address) event else error("HTTP 404") },
        )
        setContent { App(controller, "todo.txt") }
        waitUntil { controller.absenceProblems.isNotEmpty() }

        // The times of the event, without what it is; the absence that was there is gone, and the other block stays.
        assertEquals("2026-11-12 w46 Thu  09:00-12:30 Absent. 16:00-17:00 Swimming\n", anna.companions["calendar.txt"])
        assertEquals(listOf("Update the absences of @anna"), anna.changes)
        onNodeWithText("09:00-12:30 Absent").assertExists()
        onNodeWithText("Salary talk", substring = true).assertDoesNotExist()
        // A calendar that cannot be read leaves the absences as they are, and the view says so without the address.
        assertEquals("2026-11-12 w46 Thu  10:00-11:00 Absent\n", ben.companions["calendar.txt"])
        assertEquals(
            listOf("Calendar of ben at calendar.example.org was not read: HTTP 404", "Calendar of carl: there is no list of that name"),
            controller.absenceProblems,
        )
        onAllNodesWithTag("family-problem").assertCountEquals(2)

        // The settings have a field per member, and keep the line of a member that is no list at present.
        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-member-calendar-anna").performScrollTo().assertTextContains("https://calendar.example.org/secret/anna.ics")
        onNodeWithTag("settings-member-calendar-ben").performScrollTo().performTextReplacement("https://example.org/b.ics  https://example.org/school.ics")
        onNodeWithTag("settings-save").performClick()
        assertEquals(
            "carl = https://calendar.example.org/carl.ics\nanna = https://calendar.example.org/secret/anna.ics\nben = https://example.org/b.ics\nben = https://example.org/school.ics",
            controller.settings.memberCalendars,
        )
    }

    // [utest->dsn~busy-plan~1]
    @Test
    fun thePlanOfTheDeviceOfAMemberBecomesBusyTimesInTheCalendarOfTheList() = runComposeUiTest {
        val main = MemoryStorage("File the tax return\n").apply {
            companions["calendar.txt"] = "2026-11-12 w46 Thu  09:00-10:00 File the tax return. 10:00-10:30 Feed the cat @anna. 11:00-12:00 Mow the lawn @ben\n"
        }
        val anna = MemoryStorage("Feed the cat\n").apply { companions["calendar.txt"] = "2026-11-12 w46 Thu  07:00-07:30 Absent. 08:00-09:00 Busy\n" }
        val ben = MemoryStorage("Mow the lawn\n")
        val lists = SharedLists(main, listOf("anna" to anna, "ben" to ben))
        val controller = TodoController(Settings(view = "FAMILY", planMember = "Anna"), { lists }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }
        waitUntil { anna.changes.isNotEmpty() }

        // The task of the main file is a time only, that of the list of the member is named, and that of another member is not hers.
        assertEquals("2026-11-12 w46 Thu  07:00-07:30 Absent. 09:00-10:00 Busy. 10:00-10:30 Busy: Feed the cat\n", anna.companions["calendar.txt"])
        assertEquals(null, ben.companions["calendar.txt"])
        onNodeWithText("10:00-10:30 Feed the cat").assertExists()
        onNodeWithText("09:00-10:00 Busy").assertExists()
        onNodeWithText("File the tax return", substring = true).assertDoesNotExist()

        // The settings name the member by the list; nobody takes the busy times back and leaves the absence.
        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-plan-member-anna").performScrollTo().assertIsSelected()
        onNodeWithTag("settings-plan-member-nobody").performClick()
        onNodeWithTag("settings-save").performClick()
        assertEquals("", controller.settings.planMember)
        waitUntil { anna.companions["calendar.txt"] == "2026-11-12 w46 Thu  07:00-07:30 Absent\n" }
        onNodeWithText("09:00-10:00 Busy").assertDoesNotExist()
    }

    // [utest->dsn~plan-of-a-member~1]
    @Test
    fun theDeviceOfAMemberPlansTheirTasksAndThoseOfTheMainFileButNotThoseOfTheOthers() {
        fun planned(planMember: String): String {
            val main = MemoryStorage("File the tax return\nTidy the hallway @anna @ben\n")
            val lists = SharedLists(main, listOf("anna" to MemoryStorage("Feed the cat\n"), "ben" to MemoryStorage("Mow the lawn\n")))
            val controller = TodoController(Settings(planMember = planMember), { lists }, today = { LocalDate(2026, 11, 12) })
            controller.plan(PlanSettings("Always = Mon-Sun 08:00-20:00", "", ""))
            return main.companions.getValue("calendar.txt")
        }
        val own = planned("Anna")
        listOf("File the tax return", "Feed the cat", "Tidy the hallway").forEach { assertTrue(it in own, it) }
        assertFalse("Mow the lawn" in own)
        // A device of nobody, such as the tablet in the hallway, plans all tasks, as before.
        assertTrue("Mow the lawn" in planned(""))
    }

    // [utest->dsn~absence-titles~1]
    @Test
    fun aCalendarOfAMemberThatIsMarkedSoTellsWhatItsEventsAre() = runComposeUiTest {
        val anna = MemoryStorage("Feed the cat\n")
        val lists = SharedLists(storage, listOf("anna" to anna))
        val event = "BEGIN:VCALENDAR\r\nBEGIN:VEVENT\r\nSUMMARY:Training\r\nDTSTART:20261112T160000\r\nDTEND:20261112T173000\r\nEND:VEVENT\r\nEND:VCALENDAR\r\n"
        val controller = TodoController(
            Settings(view = "FAMILY", memberCalendars = "anna = https://calendar.example.org/club.ics titles"), { lists }, today = { LocalDate(2026, 11, 12) },
            fetch = { event },
        )
        setContent { App(controller, "todo.txt") }
        waitUntil { anna.changes.isNotEmpty() }
        assertEquals("2026-11-12 w46 Thu  16:00-17:30 Absent: Training\n", anna.companions["calendar.txt"])
        onNodeWithText("16:00-17:30 Training").assertExists()

        // Without the mark, the event is a time again.
        onNodeWithTag("open-settings").performClick()
        onNodeWithTag("settings-member-titles-anna").performScrollTo().assertIsOn().performClick()
        onNodeWithTag("settings-save").performClick()
        assertEquals("anna = https://calendar.example.org/club.ics", controller.settings.memberCalendars)
        waitUntil { anna.companions["calendar.txt"] == "2026-11-12 w46 Thu  16:00-17:30 Absent\n" }
    }

    // [utest->dsn~member-plan~1]
    @Test
    fun theTasksOfAMemberWithATimeMapArePlannedIntoTheCalendarOfTheList() = runComposeUiTest {
        val anna = MemoryStorage("Feed the cat\n").apply {
            companions["koppter.yml"] = "time-maps:\n  Tasks: 15:00-18:00\n"
            companions["calendar.txt"] = "2026-11-12 w46 Thu  15:00-15:30 Absent\n"
        }
        val ben = MemoryStorage("Mow the lawn\n")
        val lists = SharedLists(storage, listOf("anna" to anna, "ben" to ben))
        val controller = TodoController(Settings(view = "FAMILY"), { lists }, today = { LocalDate(2026, 11, 12) })
        setContent { App(controller, "todo.txt") }
        waitUntil { anna.changes.isNotEmpty() }
        assertEquals("2026-11-12 w46 Thu  15:00-15:30 Absent. 15:30-16:00 Planned: Feed the cat\n", anna.companions["calendar.txt"])
        assertEquals(listOf("Plan the tasks of @anna"), anna.changes)
        onNodeWithText("15:30-16:00 Feed the cat").assertExists()
        // A member without a time map is not planned.
        assertEquals(null, ben.companions["calendar.txt"])

        // The times of a member are painted or typed in the family view, and the tasks are planned at once.
        onNodeWithTag("family-times-ben").performScrollTo().performClick()
        onNodeWithText("Times for the tasks of ben").assertExists()
        onNodeWithTag("time-map-name").assertDoesNotExist()
        onNodeWithTag("time-map-definition").performScrollTo().performTextReplacement("16:00-17:00")
        onNodeWithTag("time-map-save").performClick()
        waitUntil { ben.companions["calendar.txt"] != null }
        assertEquals("2026-11-12 w46 Thu  16:00-16:30 Planned: Mow the lawn\n", ben.companions["calendar.txt"])
        assertEquals(listOf("Tasks" to "16:00-17:00"), controller.timeMapsOf("ben"))

        // A task that is done has no time any more.
        onAllNodesWithTag("family-toggle")[0].performClick()
        waitUntil { anna.companions["calendar.txt"] == "2026-11-12 w46 Thu  15:00-15:30 Absent\n" }
    }
}

/** A clipboard that hands what is copied to [copy] as text. */
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
private fun clipboard(copy: (String) -> Unit) = object : Clipboard {
    override suspend fun getClipEntry(): ClipEntry? = null
    override suspend fun setClipEntry(clipEntry: ClipEntry?) {
        copy((clipEntry!!.nativeClipEntry as java.awt.datatransfer.Transferable).getTransferData(java.awt.datatransfer.DataFlavor.stringFlavor) as String)
    }
}
