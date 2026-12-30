package io.github.koppor.koppter.ui

import io.github.koppor.koppter.todotxt.ContextSwitcherCategory
import io.github.koppor.koppter.todotxt.ContextSwitcherTask
import io.github.koppor.koppter.todotxt.ContextSwitcherTasks
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.click
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.rightClick
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import io.github.koppor.koppter.outlook.OutlookBlock
import io.github.koppor.koppter.outlook.Outlook
import io.github.koppor.koppter.caldav.CalDavBridge
import io.github.koppor.koppter.caldav.CalDavBlock
import io.github.koppor.koppter.caldav.CalDavCalendar
import io.github.koppor.koppter.caldav.CalDavSetup
import io.github.koppor.koppter.outlook.OutlookBridge
import io.github.koppor.koppter.outlook.OutlookBusy
import io.github.koppor.koppter.outlook.OutlookCalendar
import io.github.koppor.koppter.outlook.OutlookItem
import io.github.koppor.koppter.storage.Appearance
import io.github.koppor.koppter.storage.CompanionFiles
import io.github.koppor.koppter.storage.ColorTheme
import io.github.koppor.koppter.storage.Settings
import io.github.koppor.koppter.storage.TodoStorage
import io.github.koppor.koppter.storage.SharedLists
import io.github.koppor.koppter.storage.SyncState
import io.github.koppor.koppter.storage.SyncStatus
import io.github.koppor.koppter.storage.SyncingStorage
import io.github.koppor.koppter.sync.TaskDates
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import java.io.File
import javax.imageio.ImageIO
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Renders the screens to `build/screenshots`, for a look at layout changes and for the documentation:
 * `docs/screenshots` holds copies, see `CLAUDE.md`.
 *
 * The tasks are invented; the storage stands in for a git repository so that the screens show synchronization and dates.
 */
@OptIn(ExperimentalTestApi::class)
class ScreenshotTest {
    private val storage = object : SyncingStorage, CompanionFiles {
        /** Whether writes are kept, for the screens that show what an action wrote; the other screens start from the same file. */
        var keepsWrites = false

        /** Lines that one screen adds to the file, so that the other screens and the images of the README stay as they are. */
        var extra = ""
        val companions = mutableMapOf(
            "koppter.yml" to """
                board-columns:
                  Now: due:<=today -@waiting
                  Waiting: "@waiting"
                  This week: due:<1w
                  Important: (>C)
                time-maps:
                  General: Mon-Fri 08:00-12:00 13:00-17:00
                  Focus: General 08:00-10:00
                  Evenings: Mon-Thu 19:00-21:00, Sat 10:00-12:00
                context-time-maps:
                  "@computer": Focus
                  "@home": Evenings
                barriers:
                  default: quarter
                  "+Vacation": 2026-11-30
                limits:
                  "@errands": max 2h/week
                  "+Work": min 1h/week, block 90m
                context-projects:
                  computer:
                    - Work
                    - Vacation
                  phone:
                    - Work
            """.trimIndent(),
            // As "Save and plan" writes it on the day of the screenshots at noon; the bike and the present were added afterwards.
            "calendar.txt" to """
                2026-11-12 w46 Thu  13:00-13:30 Call the landlord about the heating @phone. 13:30-14:00 Schedule Goodwill pickup +GarageSale @phone. 14:00-14:30 Post signs around the neighborhood +GarageSale @errands. 14:30-15:00 Renew the library card @errands>city. 19:00-19:30 Water the plants @home
                2026-11-13 w46 Fri  08:00-08:30 Submit the travel expense report +Work @computer. 08:30-10:00 Prepare the slides for the team meeting +Work @computer
                2026-11-14 w46 Sat
                2026-11-15 w46 Sun
                2026-11-16 w47 Mon  08:00-08:30 Prepare the slides for the team meeting +Work @computer. 08:30-09:00 Book the train to Hamburg +Vacation @computer @waiting. 09:00-09:30 Back up the photos @computer>backup
            """.trimIndent() + "\n",
            // No entry occurs on the day of the screenshots, so the list stays as the file has it.
            "ice_recur.txt" to """
                # Work
                weekly ; day Monday - (B) Plan the week +Work
                monthly ; day_of_month -1 - Send the time sheet +Work @computer

                # Household
                @2026-11-05 weekly 2 ; day Thursday - Put out the paper bin @home
                monthly ; day_of_week Saturday => 1 - Clean the bike @home
                @2026-04-15 yearly - (A) Renew the insurance #money
            """.trimIndent() + "\n",
            "notes/k3f.md" to "## Agenda\n\n- Results of the survey\n- Plan for December\n\nAsk for the room with the **projector**.",
        )

        override var onStatus: (SyncStatus) -> Unit = {}
        override fun sync() = Unit
        override fun dates() = mapOf(
            "(B) Prepare the slides for the team meeting +Work @computer #meeting due:2026-11-17 dur:2h cs:work/team-meeting note:k3f.md" to TaskDates(added = LocalDate(2026, 11, 5)),
        )

        override fun readCompanion(path: String) = companions[path]
        override fun writeCompanion(path: String, text: String) {
            if (keepsWrites) companions[path] = text
        }
        override fun readCompanionBytes(path: String): ByteArray? = null
        override fun writeCompanionBytes(path: String, bytes: ByteArray) = Unit
        override fun deleteCompanion(path: String) = Unit

        private var text = """
            (A) Call the landlord about the heating @phone due:2026-11-12
            (A) Submit the travel expense report +Work @computer #money due:2026-11-10 onenote:https://d.docs.live.net/0123456789ABCDEF/Documents/Work.one#Travel%20expenses&section-id={8D0158A8-979F-4ABA-9DC2-77F6F43A00C8}&page-id={666AC41B-1C96-448D-AF38-3DEF10279206}&end
            (B) Schedule Goodwill pickup +GarageSale @phone due:2026-11-14
            (B) Prepare the slides for the team meeting +Work @computer #meeting due:2026-11-17 dur:2h cs:work/team-meeting note:k3f.md
            (C) Post signs around the neighborhood +GarageSale @errands
            (C) Renew the library card @errands>city #someday due:2026-11-20 deadline:2026-11-27
            Water the plants @home due:2026-11-12 rec:1w
            Book the train to Hamburg +Vacation @computer @waiting
            Compare prices for a new bike, see [Bike test 2026](https://example.org/bikes) +Vacation #money #someday
            Find a present for Dad +Family due:2026-11-12
            Back up the photos @computer>backup due:2026-12-01 rec:+1m
            x Thank Mom for the meatballs +Family @phone
        """.trimIndent() + "\n"

        override fun read() = text + extra
        override fun write(text: String, change: String) {
            if (keepsWrites) this.text = text
        }
        override fun version(): Any? = null
    }

    private val git = object : GitSetupActions {
        override fun publicKey() = "ecdsa-sha2-nistp256 AAAAE2VjZHNhLXNoYTItbmlzdHAyNTYAAAAIbmlzdHAyNTYAAABBBExampleKeyOfTheDemo= koppter"
        override suspend fun clone(url: String) = "todo.txt"
        override suspend fun publicKeyOf(url: String) = publicKey()
        override suspend fun cloneShared(url: String) = error("$url: ERROR: Repository not found.")
        override suspend fun check(url: String) = Unit
    }

    /** A list of a member of a family, with what its `calendar.txt` says of the day. */
    private class Member(private val text: String, private val calendar: String) : TodoStorage, CompanionFiles {
        override fun read() = text.trimIndent() + "\n"
        override fun write(text: String, change: String) = Unit
        override fun version(): Any? = null
        override fun readCompanion(path: String) = "2026-11-12 w46 Thu  $calendar\n".takeIf { path == "calendar.txt" }
        override fun writeCompanion(path: String, text: String) = Unit
        override fun readCompanionBytes(path: String): ByteArray? = null
        override fun writeCompanionBytes(path: String, bytes: ByteArray) = Unit
        override fun deleteCompanion(path: String) = Unit
    }

    private val family = listOf(
        "Anna" to Member(
            """
            Feed the cat due:2026-11-12 rec:1d
            Tidy the room stars:2 due:2026-11-11
            Practice the piano stars:2
            Choir due:2026-11-12 at:18:30 dur:90m
            x 2026-11-12 Empty the dishwasher
            x 2026-11-10 Do the homework stars:2
            """,
            "08:00-13:00 School. 15:00-16:00 Planned: Tidy the room. 16:00-16:30 Planned: Feed the cat",
        ),
        "Ben" to Member(
            """
            Take out the trash due:2026-11-12
            Mow the lawn stars:3
            Football due:2026-11-12 at:16:00 dur:2h
            x 2026-11-11 Wash the car stars:5
            x 2026-11-12 Water the plants
            """,
            "08:00-13:00 Absent. 14:30-15:30 Absent: Dentist",
        ),
        "Carl" to Member(
            """
            Buy the groceries stars:2 due:2026-11-12
            Parents' evening due:2026-11-12 at:19:30 dur:1h
            x 2026-11-09 Repair the bike stars:3
            """,
            "09:00-12:00 Absent. 13:00-15:00 Busy. 15:00-16:00 Busy: Buy the groceries",
        ),
    )

    /** A calendar with busy times whose events overlap each other and the blocks of the plan. */
    private val LECTURES = listOf(
        "20261112T100000" to "20261112T113000" to "Programming",
        "20261112T103000" to "20261112T120000" to "Office hour",
        "20261112T140000" to "20261112T153000" to "Seminar",
        "20261113T090000" to "20261113T110000" to "Software engineering",
        "20261110T130000" to "20261110T140000" to "Lab",
    ).joinToString("", "BEGIN:VCALENDAR\nX-WR-CALNAME:Lectures\n", "END:VCALENDAR\n") { (times, title) ->
        "BEGIN:VEVENT\nUID:${title.replace(' ', '-')}@calendar.example.org\nDTSTART:${times.first}\nDTEND:${times.second}\nSUMMARY:$title\nEND:VEVENT\n"
    }

    /** Outlook without items and appointments, so that the settings show its fields. */
    private val outlook = object : OutlookBridge {
        override fun items() = emptyList<OutlookItem>()
        override fun open(entryId: String) = Unit
        override fun complete(entryId: String) = Unit
        override fun syncBlocks(calendar: String?, window: ClosedRange<LocalDateTime>, blocks: List<OutlookBlock>) = ""
        override fun countBlocks(calendar: String?) = 0
        override fun clearBlocks(calendar: String?) = 0
        override fun busy(calendar: String?, from: LocalDate, to: LocalDate) = emptyList<OutlookBusy>()
        override fun sideline(entryId: String, on: Boolean) = Unit
    }

    /** A CalDAV server that is not asked: the settings name its calendars. */
    private val calDav = object : CalDavBridge {
        override fun calendars(setup: CalDavSetup) = setup.calendars
        override fun events(setup: CalDavSetup, url: String, from: LocalDate) = ""
        override fun syncBlocks(setup: CalDavSetup, url: String, window: ClosedRange<LocalDateTime>, blocks: List<CalDavBlock>) = ""
        override fun countBlocks(setup: CalDavSetup, url: String) = 0
        override fun clearBlocks(setup: CalDavSetup, url: String) = 0
    }

    private fun DesktopComposeUiTest.start(settings: Settings = Settings(), homeScreen: Boolean? = null, browser: Boolean = false, members: Boolean = false, update: (() -> Unit)? = null, updateLabel: String = "Restart to update", updateNews: List<Pair<String, String>> = emptyList(), withOutlook: Boolean = false, link: String? = null, contextSwitcherTasks: ContextSwitcherTasks? = null) {
        val shown = if (members) SharedLists(storage, family) else storage
        // With members, the settings have the field for their calendars, which a platform that reads calendars shows.
        val controller = TodoController(settings, { shown }, today = { LocalDate(2026, 11, 12) }, minuteOfDay = { 14 * 60 + 10 }, fetch = if (members) ({ "" }) else if (settings.calendars.isNotBlank()) ({ LECTURES }) else ({ error("HTTP 404") }), outlook = outlook.takeIf { withOutlook }, host = "OFFICE-PC".takeIf { withOutlook }, contextSwitcherTasks = contextSwitcherTasks, calDav = calDav.takeIf { settings.calDav.server.isNotEmpty() })
        // As many as a device has, so that the list is cut, and a name that is too long for its place.
        val apps = (
            "Books Calculator Calendar Camera Chrome Clock Contacts Drive evcc Files Gallery Gmail Health Hue Keep Maps Messages Music News Notes Phone Photos Podcasts Radio " +
                "Recorder Settings Sheets Signal Spotify Translate Wallet Weather YouTube"
            ).split(" ").plus(listOf("Home Assistant Companion for Android", "Play Store", "Smart Life", "Voice Access")).map { name ->
                // A disk in a color of its own stands for the icon.
                val icon = ImageBitmap(64, 64).also { Canvas(it).drawCircle(Offset(32f, 32f), 30f, Paint().apply { color = Color.hsv((name.hashCode() and 0xffff) % 360f, 0.5f, 0.8f) }) }
                DeviceApp(name, name, icon) {}
            }
        // A link that a screen follows, such as the page for a deploy key, would open in the browser of the machine that renders.
        val links = object : UriHandler {
            override fun openUri(uri: String) = Unit
        }
        setContent {
            CompositionLocalProvider(LocalUriHandler provides links) {
                if (browser) App(
                    controller,
                    "todo.txt",
                    chooseFile = { null },
                    chooseFileNote = BROWSER_FILE_NOTE,
                    downloads = listOf("Download todo.txt" to {}, "Download all as ZIP" to {}, "Download for TaskFlow" to {}),
                )
                else App(controller, "todo.txt", git = git, homeScreen = homeScreen, apps = { apps }, update = update, updateLabel = updateLabel, updateNews = updateNews)
            }
        }
        link?.let { runOnUiThread { controller.openLink(it) } }
    }

    @Test
    fun rendersListAndDialogs() = runDesktopComposeUiTest(width = 1100, height = 1060) {
        start()
        save("list.png")
        onNodeWithTag("filter-project-GarageSale").performClick()
        onNodeWithTag("filter-project-Work").performClick()
        onNodeWithTag("filter-context-phone").performClick()
        save("filter.png")
        onNodeWithTag("filter-clear").performClick()
        onNodeWithText("Prepare the slides for the team meeting").performClick()
        save("edit.png")
        onNodeWithTag("edit-cancel").performClick()
        onNodeWithTag("open-settings").performClick()
        save("settings.png")
    }

    @Test
    fun rendersOverview() = runDesktopComposeUiTest(width = 1100, height = 620) {
        start()
        onNodeWithTag("overview-switch").performClick()
        save("overview.png")
        onNodeWithTag("overview-computer").performClick()
        save("overview-context.png")
    }

    @Test
    fun rendersPlan() = runDesktopComposeUiTest(width = 1100, height = 1060) {
        start()
        onNodeWithTag("open-plan").performClick()
        onNodeWithTag("plan-update").performClick()
        save("plan.png")
        onNodeWithTag("plan-map-General").performScrollTo().performClick()
        // Early mornings and late afternoons only if needed, Friday afternoon as the last resort.
        onNodeWithTag("time-map-paint-yellow").performClick()
        for (day in 0..4) {
            onNodeWithTag("time-map-grid").performTouchInput { swipe(Offset(width * (2 * day + 1) / 14f, height * 28.5f / 96), Offset(width * (2 * day + 1) / 14f, height * 31.5f / 96)) }
            onNodeWithTag("time-map-grid").performTouchInput { swipe(Offset(width * (2 * day + 1) / 14f, height * 68.5f / 96), Offset(width * (2 * day + 1) / 14f, height * 71.5f / 96)) }
        }
        onNodeWithTag("time-map-paint-red").performClick()
        onNodeWithTag("time-map-grid").performTouchInput { swipe(Offset(width * 9 / 14f, height * 52.5f / 96), Offset(width * 9 / 14f, height * 67.5f / 96)) }
        save("time-map.png")
    }

    @Test
    fun rendersAgendaWeekAndInbox() = runDesktopComposeUiTest(width = 1100, height = 860) {
        start()
        onNodeWithTag("agenda-switch").performClick()
        save("agenda.png")
        onNodeWithTag("week-switch").performClick()
        save("week.png")
        onNodeWithTag("today-switch").performClick()
        save("today.png")
        onNodeWithTag("inbox-switch").performClick()
        save("inbox.png")
    }

    @Test
    fun rendersSchedule() = runDesktopComposeUiTest(width = 1100, height = 1060) {
        start()
        onNodeWithTag("open-schedule").performClick()
        save("schedule.png")
    }

    @Test
    fun rendersBoard() = runDesktopComposeUiTest(width = 1400, height = 620) {
        start()
        onNodeWithTag("board-switch").performClick()
        // A card on its way from column B to column A.
        onNodeWithText("Schedule Goodwill pickup").performMouseInput {
            moveTo(center)
            press()
            moveBy(Offset(-30f, 0f))
            moveBy(Offset(-200f, 60f))
        }
        save("board-priority.png")
        // Back to its column, so that the task stays as it is for the other boards.
        onNodeWithTag("board").performMouseInput {
            moveBy(Offset(230f, -60f))
            release()
        }
        onNodeWithTag("group-PROJECT").performClick()
        save("board-project.png")
        onNodeWithTag("group-FILTER").performClick()
        save("board-filter.png")
        onNodeWithTag("group-MATRIX").performClick()
        save("board-matrix.png")
    }

    @Test
    fun rendersNordDark() = runDesktopComposeUiTest(width = 1100, height = 620) {
        start(Settings(appearance = Appearance.DARK))
        save("nord-dark.png")
    }

    @Test
    fun rendersListInGroups() = runDesktopComposeUiTest(width = 1100, height = 860) {
        start()
        onNodeWithTag("group-PROJECT").performClick()
        save("list-project.png")
    }

    @Test
    fun rendersPickers() = runDesktopComposeUiTest(width = 1100, height = 760) {
        start()
        onNodeWithTag("task-list").performScrollToNode(hasText("Prepare the slides for the team meeting", substring = true))
        onNodeWithText("Prepare the slides for the team meeting").performClick()
        onNodeWithContentDescription("Choose Due time").performClick()
        save("time-picker.png")
        onNodeWithText("OK").performClick()
        onNodeWithContentDescription("Choose Duration").performClick()
        save("duration-picker.png")
        onNodeWithText("OK").performClick()
        onNodeWithContentDescription("Choose Recurrence").performClick()
        save("recurrence-picker.png")
    }

    @Test
    fun rendersDueMenu() = runDesktopComposeUiTest(width = 1100, height = 520) {
        start()
        onAllNodesWithTag("task-description", useUnmergedTree = true)[0].performMouseInput { rightClick() }
        save("due-menu.png")
    }

    @Test
    fun rendersNarrowWindow() = runDesktopComposeUiTest(width = 412, height = 760) {
        start()
        save("narrow.png")
    }

    // The screens of the README are rendered taller than a window in use, which hides what falls out of view.
    // These two sizes are the ones a change of the user interface is reviewed at (`.claude/skills/ux-review`); the README does not show them.
    @Test
    fun rendersPhoneForReview() = reviewScreens("phone", width = 412, height = 760)

    @Test
    fun rendersLaptopForReview() = reviewScreens("laptop", width = 1280, height = 720)

    // The one screen that differs in a window wider than high and still as narrow as a phone.
    @Test
    fun rendersFamilyOnAPhoneHeldAcrossForReview() = runDesktopComposeUiTest(width = 760, height = 412) {
        start(members = true)
        onNodeWithTag("family-switch").performScrollTo().performClick()
        save("review/across-family.png")
    }

    private fun reviewScreens(size: String, width: Int, height: Int) {
        // Each dialog in an application of its own: a dialog taller than the window is not closed reliably by a click in a test.
        fun screen(name: String, homeScreen: Boolean? = null, browser: Boolean = false, members: Boolean = false, settings: Settings = Settings(), updateLabel: String? = null, updateNews: List<Pair<String, String>> = emptyList(), extra: String = "", withOutlook: Boolean = false, link: String? = null, plan: String? = null, contextSwitcherTasks: ContextSwitcherTasks? = null, open: DesktopComposeUiTest.() -> Unit) = runDesktopComposeUiTest(width = width, height = height) {
            storage.extra = extra
            val shared = storage.companions.getValue("calendar.txt")
            plan?.let { storage.companions["calendar.txt"] = it }
            start(settings, homeScreen = homeScreen, browser = browser, members = members, update = updateLabel?.let { {} }, updateLabel = updateLabel.orEmpty(), updateNews = updateNews, withOutlook = withOutlook, link = link, contextSwitcherTasks = contextSwitcherTasks)
            open()
            save("review/$size-$name.png")
            storage.companions["calendar.txt"] = shared
        }
        screen("list") {}
        // [utest->dsn~undo-completion~1]
        screen("list-undo") {
            onNodeWithTag("list-switch").performClick()
            onAllNodesWithTag("task-done")[0].performClick()
            onNodeWithText("Undo").assertExists()
        }
        screen("overview-context") {
            onNodeWithTag("overview-switch").performScrollTo().performClick()
            onNodeWithTag("overview-computer").performClick()
        }
        // [utest->dsn~templates~1]
        screen("templates") {
            storage.companions["task-templates.md"] = "# Swimming course\nPack the swimming bag +Sport @home\n  - [ ] towel\n  - [ ] goggles\nBuy a ten-visit card +Sport\n\n# Business trip\nBook the train +Travel\nSubmit the travel request +Travel\nAsk Dana to cover the Friday meeting @office\n"
            onNodeWithTag("list-switch").performClick()
            onNodeWithTag("new-from-template").performClick()
            onNodeWithTag("template-0").performClick()
        }
        // [utest->dsn~checklist-label~1]
        // Before the start, which reads the checklists with the file.
        storage.companions["notes/swm.md"] = "- [x] towel\n- [ ] goggles\n- [ ] shampoo\n"
        screen("list-checklist", extra = "Pack the swimming bag +Sport @home note:swm.md\n") {
            onNodeWithTag("list-switch").performClick()
            onNodeWithTag("task-list").performScrollToNode(hasText("Pack the swimming bag", substring = true))
        }
        // [utest->dsn~note-checklist~1]
        screen("edit-checklist", extra = "Pack the swimming bag +Sport @home note:swm.md\n") {
            storage.companions["notes/swm.md"] = "- [x] towel\n- [ ] goggles\n- [ ] shampoo\n\nThe locker needs a coin.\n"
            onNodeWithTag("list-switch").performClick()
            onNodeWithTag("task-list").performScrollToNode(hasText("Pack the swimming bag", substring = true))
            onNodeWithText("Pack the swimming bag", substring = true, useUnmergedTree = true).performClick()
            onNodeWithTag("edit-dialog").assertExists()
        }
        screen("note-preview", extra = "Pack the swimming bag +Sport @home note:swm.md\n") {
            storage.companions["notes/swm.md"] = "# Swimming course\n\n- [x] towel\n- [ ] goggles\n- [ ] shampoo\n\nTimes: [pool schedule](https://pool.example.org/schedule)\n- the locker needs a coin\n"
            onNodeWithTag("list-switch").performClick()
            onNodeWithTag("task-list").performScrollToNode(hasText("Pack the swimming bag", substring = true))
            onNodeWithText("Pack the swimming bag", substring = true, useUnmergedTree = true).performMouseInput { moveTo(center) }
            mainClock.advanceTimeBy(1_000)
            onNodeWithTag("note-preview").assertExists()
        }
        // The note as a finger opens it: by the label of the card.
        screen("note-label", extra = "Buy a present for Mia +Family note:prs.md\n") {
            storage.companions["notes/prs.md"] = "Ideas:\n- [wooden train](https://toys.example.org/train)\n- https://books.example.org/picture-books\n"
            onNodeWithTag("list-switch").performClick()
            onNodeWithTag("task-list").performScrollToNode(hasText("Buy a present for Mia", substring = true))
            // The example tasks have a note as well; the task of this screen is the last one.
            onAllNodesWithTag("label-note", useUnmergedTree = true).onLast().performTouchInput { click() }
            onNodeWithTag("note-preview").assertExists()
        }
        // [utest->dsn~edit-note-links~1]
        val linkedNote = "- anchor://outlook/message/00000000AB12CD34EF56AB12CD34EF56?x-store=0000FF&title=Seating%20plan&v=1\n- contextswitcher://task/k3f9x2\n"
        screen("note-app-links", extra = "Comment on the seating plan +Family note:sea.md\n") {
            storage.companions["notes/sea.md"] = linkedNote
            onNodeWithTag("list-switch").performClick()
            onNodeWithTag("task-list").performScrollToNode(hasText("Comment on the seating plan", substring = true))
            onAllNodesWithTag("label-note", useUnmergedTree = true).onLast().performTouchInput { click() }
            onNodeWithTag("note-preview").assertExists()
        }
        screen("edit-note-links", extra = "Comment on the seating plan +Family note:sea.md\n") {
            storage.companions["notes/sea.md"] = linkedNote
            onNodeWithTag("list-switch").performClick()
            onNodeWithTag("task-list").performScrollToNode(hasText("Comment on the seating plan", substring = true))
            onNodeWithText("Comment on the seating plan", substring = true, useUnmergedTree = true).performClick()
            onNodeWithTag("edit-note-links").performScrollTo()
        }
        // [utest->dsn~latex-todos~1]
        screen("latex-todo", extra = "Cite the survey on remote work +Paper #latex tex:1x2y3z\n") {
            onNodeWithTag("list-switch").performClick()
            onNodeWithTag("task-list").performScrollToNode(hasText("Cite the survey", substring = true))
        }
        screen("latex-hint", extra = "Cite the survey on remote work +Paper #latex tex:1x2y3z\n") {
            onNodeWithTag("list-switch").performClick()
            onNodeWithTag("task-list").performScrollToNode(hasText("Cite the survey", substring = true))
            onNodeWithTag("task-done-latex", useUnmergedTree = true).performClick()
            mainClock.advanceTimeBy(1_000)
        }
        // [utest->dsn~outlook-busy~1]
        screen("settings-outlook", withOutlook = true, settings = Settings(outlookBusyCalendars = "me@uni.example")) {
            onNodeWithTag("open-settings").performClick()
            onNodeWithTag("settings-tab-integrations").performClick()
            onNodeWithTag("settings-outlook-mirror").performScrollTo()
        }
        // [utest->dsn~caldav-setup~1]
        val account = CalDavSetup("https://cloud.example.org", "robin", "secret")
        screen("settings-caldav", settings = Settings(calDav = account)) {
            onNodeWithTag("open-settings").performClick()
            onNodeWithTag("settings-tab-integrations").performClick()
        }
        val calendars = listOf(
            CalDavCalendar("https://cloud.example.org/personal/", "Personal", busy = true),
            CalDavCalendar("https://cloud.example.org/work/", "Lectures and office hours", busy = true),
            CalDavCalendar("https://cloud.example.org/plan/", "Plan", plan = true),
        )
        screen("settings-caldav-calendars", settings = Settings(calDav = account.copy(calendars = calendars))) {
            onNodeWithTag("open-settings").performClick()
            onNodeWithTag("settings-tab-integrations").performClick()
            onNodeWithTag("settings-caldav-clear").performScrollTo()
        }
        // [utest->dsn~skip-occurrence~1]
        screen("skip-menu") {
            onNodeWithTag("list-switch").performClick()
            onNodeWithTag("task-list").performScrollToNode(hasText("Water the plants", substring = true))
            onNodeWithText("Water the plants", substring = true, useUnmergedTree = true).performMouseInput { rightClick() }
        }
        screen("multi-select-menu") {
            onNodeWithTag("list-switch").performClick()
            val tasks = onAllNodesWithTag("task")
            val (from, to) = tasks[0].getBoundsInRoot() to tasks[2].getBoundsInRoot()
            onNodeWithTag("task-list").performKeyInput { keyDown(Key.ShiftLeft) }
            tasks[0].performMouseInput {
                moveTo(center)
                press()
                moveBy(Offset(0f, (to.top - from.top).toPx()))
                release()
            }
            onNodeWithTag("task-list").performKeyInput { keyUp(Key.ShiftLeft) }
            tasks[1].performMouseInput { rightClick() }
        }
        screen("due-menu") {
            onNodeWithTag("list-switch").performClick()
            onAllNodesWithTag("task-description", useUnmergedTree = true)[0].performMouseInput { rightClick() }
        }
        screen("due-edit") {
            onNodeWithTag("list-switch").performClick()
            onNodeWithTag("task-list").performScrollToNode(hasText("Water the plants", substring = true))
            onNodeWithText("Water the plants", substring = true, useUnmergedTree = true).performMouseInput { rightClick() }
            onNodeWithTag("due-edit").performClick()
        }
        screen("overdue-tooltip") {
            onNodeWithTag("list-switch").performClick()
            onNodeWithTag("group-PRIORITY").performScrollTo().performClick()
            onNodeWithTag("overdue-separator", useUnmergedTree = true).performMouseInput { moveTo(center) }
            mainClock.advanceTimeBy(1_000)
        }
        // [utest->dsn~link-titles~1]
        screen("link-title") {
            onNodeWithTag("list-switch").performClick()
            onNodeWithTag("task-list").performScrollToNode(hasText("Bike test 2026", substring = true))
        }
        screen("synchronizing") { storage.onStatus(SyncStatus(SyncState.RUNNING)) }
        screen("not-synchronized") { storage.onStatus(SyncStatus(SyncState.FAILED, "git@example.org:family/tasks.git: connection refused")) }
        screen("week") { onNodeWithTag("week-switch").performClick() }
        screen("board-matrix", settings = Settings(view = "BOARD", boardGroup = "MATRIX")) {}
        val lectures = Settings(calendars = "# Lectures\nhttps://calendar.example.org/lectures.ics")
        screen("week-calendars", settings = lectures) { onNodeWithTag("week-switch").performClick() }
        screen("week-calendars-menu", settings = lectures) {
            onNodeWithTag("week-switch").performClick()
            onNodeWithTag("week-calendars").performClick()
        }
        // [utest->dsn~event-sideline~1]
        screen("week-event-menu", settings = lectures) {
            onNodeWithTag("week-switch").performClick()
            waitUntil { onAllNodesWithTag("calendar-event", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
            onNodeWithText("13:00 Lab", substring = true).performClick()
        }
        screen("today") { onNodeWithTag("today-switch").performClick() }
        // A plan from before the drill was returned and the landlord's call got a project.
        screen(
            "today-stale",
            plan = storage.companions.getValue("calendar.txt")
                .replace("13:00-13:30 Call the landlord about the heating @phone", "13:00-13:30 Call the landlord @phone")
                .replace("19:00-19:30 Water the plants @home", "19:00-19:30 Return the drill to the neighbor @home. 19:30-20:00 Water the plants @home"),
        ) { onNodeWithTag("today-switch").performClick() }
        // A phone without Outlook, with the appointments that the desktop copied; only these screens have them.
        val mirror = "2026-11-12 w46 Thu  09:00-10:30 Faculty board. 13:00-14:00 Interview with a candidate\n2026-11-13 w46 Fri  10:00-11:00 Review of the project\n"
        screen("week-mirror") {
            storage.companions[OutlookCalendar.MIRROR] = mirror
            onNodeWithTag("week-switch").performClick()
            waitUntil { onAllNodesWithTag("calendar-appointment", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        }
        screen("today-mirror") {
            onNodeWithTag("today-switch").performClick()
            waitUntil { onAllNodesWithTag("calendar-appointment", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() || size == "phone" }
        }
        screen("today-mirror-day") {
            onNodeWithTag("today-switch").performClick()
            if (size == "phone") onNodeWithTag("today-calendar").performClick()
            waitUntil { onAllNodesWithTag("calendar-appointment", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        }
        screen("week-zoomed") {
            onNodeWithTag("week-switch").performClick()
            repeat(2) { onNodeWithTag("week-zoom-in").performClick() }
        }
        screen("today-zoomed") {
            onNodeWithTag("today-switch").performClick()
            if (size == "phone") onNodeWithTag("today-calendar").performClick()
            repeat(2) { onNodeWithTag("today-zoom-in").performClick() }
        }
        screen("today-calendars-menu") {
            onNodeWithTag("today-switch").performClick()
            if (size == "phone") onNodeWithTag("today-calendar").performClick()
            waitUntil { onAllNodesWithTag("calendar-appointment", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
            onNodeWithTag("week-calendars").performClick()
        }
        screen("today-appointments-only", settings = Settings(hiddenCalendars = Settings.PLAN_SOURCE)) {
            onNodeWithTag("today-switch").performClick()
            if (size == "phone") onNodeWithTag("today-calendar").performClick()
            waitUntil { onAllNodesWithTag("calendar-appointment", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
            storage.companions -= OutlookCalendar.MIRROR
        }
        screen("today-hidden-matches") {
            onNodeWithTag("today-switch").performClick()
            if (width < 840) onNodeWithTag("open-search").performClick()
            onNodeWithTag("filter-text").performTextInput("photos")
        }
        screen("week-filtered") {
            onNodeWithTag("week-switch").performClick()
            if (width < 840) onNodeWithTag("open-search").performClick()
            onNodeWithTag("filter-text").performTextInput("photos")
        }
        screen("list-filtered") {
            if (width < 840) onNodeWithTag("open-search").performClick()
            onNodeWithTag("filter-text").performTextInput("photos")
            if (width < 840) onNodeWithTag("filter-close").performClick()
        }
        // [utest->dsn~filter-empty~1]
        screen("list-empty") {
            if (width < 840) onNodeWithTag("open-search").performClick()
            onNodeWithTag("filter-text").performTextInput("no such task")
            if (width < 840) onNodeWithTag("filter-close").performClick()
            onNodeWithTag("list-clear-filter").assertExists()
        }
        // [utest->dsn~filter-future-count~1]
        screen("filter-start-date-count", extra = "Get the flu shot +Health t:2027-03-01\n", link = "koppter://filter?project=Health") {
            if (width < 840) onNodeWithTag("open-search").performClick()
            onNodeWithTag("filter-future").assertTextEquals("Show tasks before their start date (+1)")
        }
        screen("list-hidden-start-date", extra = "Get the flu shot +Health t:2027-03-01\n") {
            if (width < 840) onNodeWithTag("open-search").performClick()
            onNodeWithTag("filter-text").performTextInput("flu")
        }
        screen("filter-search") {
            if (width < 840) onNodeWithTag("open-search").performClick()
            onNodeWithTag("filter-contexts-search").performScrollTo().performTextInput("o")
        }
        screen("today-groups", settings = Settings(listGroup = "PROJECT")) { onNodeWithTag("today-switch").performClick() }
        screen("list-due", settings = Settings(listGroup = "DUE")) {}
        screen("edit") {
            // First a click that changes nothing: a dialog opened by a touch as the first input is missing in the image.
            onNodeWithTag("list-switch").performClick()
            onNodeWithTag("task-list").performScrollToNode(hasText("Prepare the slides for the team meeting", substring = true))
            // The description itself: on a phone, the middle of this card is a label that opens a link.
            onNodeWithText("Prepare the slides for the team meeting", useUnmergedTree = true).performClick()
            onNodeWithTag("edit-dialog").assertExists()
        }
        // [utest->dsn~task-link~1]
        screen("task-link", link = "koppter://task?onenote=666AC41B-1C96-448D-AF38-3DEF10279206&text=Submit%20the%20travel%20expense%20report") {
            onNodeWithTag("edit-dialog").assertExists()
        }
        screen("task-link-missing", link = "koppter://task?onenote=00000000-0000-0000-0000-000000000000&text=Call%20the%20dentist") {
            waitUntil { onAllNodesWithText("No task refers", substring = true).fetchSemanticsNodes().isNotEmpty() }
        }
        // [utest->dsn~edit-line-links~1]
        screen("edit-line-links", withOutlook = true, extra = "Answer the invitation #outlook due:2026-11-12 cs:admin/rooms ol:${Outlook.tag("00000000A1B2C3D4E5F60718293A4B5C6D7E8F900700F1E2D3C4B5A69788A1B2C3D4E5F60718293A4B5C6D7E8F900700F1E2D3C4B5A69788")}\n") {
            onNodeWithTag("list-switch").performClick()
            onNodeWithTag("task-list").performScrollToNode(hasText("Answer the invitation", substring = true))
            onNodeWithText("Answer the invitation", substring = true, useUnmergedTree = true).performClick()
            onNodeWithTag("edit-delete").performScrollTo()
            // As with the mouse on the last row of the line, which holds the tag; a phone has none.
            // The height comes from the node, as for the grid of the time map below.
            val line = onNodeWithTag("edit-line").fetchSemanticsNode().size
            if (size == "laptop") onNodeWithTag("edit-line").performMouseInput { moveTo(Offset(40f, line.height - 8f)) }
            mainClock.advanceTimeBy(1_000)
            if (size == "laptop") onNodeWithTag("edit-line-tooltip").assertExists()
        }
        screen("edit-more") {
            onNodeWithTag("list-switch").performClick()
            onNodeWithTag("task-list").performScrollToNode(hasText("Prepare the slides for the team meeting", substring = true))
            onNodeWithText("Prepare the slides for the team meeting", useUnmergedTree = true).performClick()
            onNodeWithTag("edit-dialog").assertExists()
            onNodeWithTag("edit-context-more").performScrollTo().performClick()
            onNodeWithTag("edit-context-more").performScrollTo()
        }
        // [utest->dsn~add-link-titles~1]
        for (failed in listOf(false, true)) {
            screen(if (failed) "edit-link-titles-failed" else "edit-link-titles", extra = "Read https://example.org/post\n") {
                onNodeWithTag("list-switch").performClick()
                onNodeWithTag("task-list").performScrollToNode(hasText("example.org/post", substring = true))
                onNodeWithText("example.org/post", substring = true, useUnmergedTree = true).performTouchInput { click(Offset(5f, 5f)) }
                onNodeWithTag("edit-link-titles").performScrollTo()
                if (failed) {
                    onNodeWithTag("edit-link-titles").performClick()
                    waitUntil { onAllNodesWithTag("edit-link-titles-message").fetchSemanticsNodes().isNotEmpty() }
                }
            }
        }
        // Only on the desktop: Android has no ContextSwitcher.
        // [utest->dsn~context-switcher-create~1]
        if (size == "laptop") {
            for (state in listOf("", "-menu", "-failed")) {
                val tasks = object : ContextSwitcherTasks {
                    override fun categories() = listOf("admin", "household", "lecture", "papers", "team", "website").map { ContextSwitcherCategory(it, project = if (it == "team") "Work" else null) }
                    override fun create(category: ContextSwitcherCategory, task: ContextSwitcherTask): String = error("ContextSwitcher no longer has the category \"team\"")
                }
                screen("edit-cs-create$state", contextSwitcherTasks = tasks) {
                    onNodeWithTag("list-switch").performClick()
                    onNodeWithTag("task-list").performScrollToNode(hasText("Submit the travel expense report", substring = true))
                    onNodeWithText("Submit the travel expense report", substring = true, useUnmergedTree = true).performClick()
                    onNodeWithTag("edit-cs-create").performScrollTo()
                    if (state.isNotEmpty()) {
                        onNodeWithTag("edit-cs-create").performClick()
                        waitUntil { onAllNodesWithTag("edit-cs-category-team").fetchSemanticsNodes().isNotEmpty() }
                    }
                    if (state == "-failed") {
                        onNodeWithTag("edit-cs-category-team").performClick()
                        waitUntil { onAllNodesWithTag("edit-cs-message").fetchSemanticsNodes().isNotEmpty() }
                        onNodeWithTag("edit-cs-message").performScrollTo()
                    }
                }
            }
        }
        screen("edit-alarm") {
            onNodeWithTag("list-switch").performClick()
            onNodeWithTag("task-list").performScrollToNode(hasText("Prepare the slides for the team meeting", substring = true))
            onNodeWithText("Prepare the slides for the team meeting", useUnmergedTree = true).performClick()
            onNodeWithTag("edit-at").performScrollTo().performTextInput("14:00")
            onNodeWithTag("edit-alarm").performScrollTo().performClick()
        }
        screen("edit-deadline-menu") {
            onNodeWithTag("list-switch").performClick()
            onNodeWithTag("task-list").performScrollToNode(hasText("Prepare the slides for the team meeting", substring = true))
            onNodeWithText("Prepare the slides for the team meeting", useUnmergedTree = true).performClick()
            onNodeWithTag("edit-deadline").performScrollTo().performMouseInput { rightClick() }
        }
        screen("edit-start-menu") {
            onNodeWithTag("list-switch").performClick()
            onNodeWithTag("task-list").performScrollToNode(hasText("Prepare the slides for the team meeting", substring = true))
            onNodeWithText("Prepare the slides for the team meeting", useUnmergedTree = true).performClick()
            onNodeWithTag("edit-threshold").performScrollTo().performTextReplacement("1w")
            onNodeWithTag("edit-threshold").performMouseInput { rightClick() }
        }
        screen("edit-start-calendar") {
            onNodeWithTag("list-switch").performClick()
            onNodeWithTag("task-list").performScrollToNode(hasText("Prepare the slides for the team meeting", substring = true))
            onNodeWithText("Prepare the slides for the team meeting", useUnmergedTree = true).performClick()
            onNodeWithContentDescription("Choose Start date").performScrollTo().performClick()
        }
        screen("edit-names") {
            onNodeWithTag("list-switch").performClick()
            onNodeWithTag("task-list").performScrollToNode(hasText("Prepare the slides for the team meeting", substring = true))
            onNodeWithText("Prepare the slides for the team meeting", useUnmergedTree = true).performClick()
            onNodeWithTag("edit-dialog").assertExists()
            onNodeWithTag("edit-before-add").performScrollTo()
        }
        screen("edit-project-contexts", extra = "x 2026-11-02 Get the flu shot +Vaccination @health\nBook the booster +Vaccination @health\n") {
            onNodeWithTag("list-switch").performClick()
            onNodeWithTag("task-list").performScrollToNode(hasText("Prepare the slides for the team meeting", substring = true))
            onNodeWithText("Prepare the slides for the team meeting", useUnmergedTree = true).performClick()
            onNodeWithTag("edit-project-add").performScrollTo().performTextInput("Vacc")
            onNodeWithTag("edit-project-suggest-Vaccination").performClick()
            onNodeWithTag("edit-before-add").performScrollTo()
        }
        // [utest->dsn~new-name-chip~1]
        // [utest->dsn~search-all-names~1]
        screen("edit-new-name") {
            onNodeWithTag("list-switch").performClick()
            onNodeWithTag("task-list").performScrollToNode(hasText("Prepare the slides for the team meeting", substring = true))
            onNodeWithText("Prepare the slides for the team meeting", useUnmergedTree = true).performClick()
            onNodeWithTag("edit-context-add").performScrollTo().performTextInput("o")
            onNodeWithTag("edit-before-add").performScrollTo()
        }
        // On a phone, the switch lies outside of the row of the switches until it is scrolled there.
        screen("family", members = true, extra = "Tidy the hallway @Anna @Ben stars:2 due:2026-11-12") { onNodeWithTag("family-switch").performScrollTo().performClick() }
        screen("family-times", members = true) {
            onNodeWithTag("family-switch").performScrollTo().performClick()
            onNodeWithTag("family-times-Anna").performScrollTo().performClick()
        }
        screen("settings-members", members = true) {
            onNodeWithTag("open-settings").performClick()
            onNodeWithTag("settings-member-calendar-Carl").performScrollTo()
        }
        screen("settings-plan-member", members = true, settings = Settings(planMember = "Carl", memberCalendars = "Ben = https://calendar.example.org/club.ics titles\nCarl = https://calendar.example.org/work.ics")) {
            onNodeWithTag("open-settings").performClick()
            onNodeWithTag("settings-plan-member-nobody").performScrollTo()
        }
        screen("plan") { onNodeWithTag("open-plan").performClick() }
        // [utest->dsn~plan-unplaced~1]
        screen("plan-unplaced", extra = "Write the second chapter +Thesis @research dur:2000h\nSort the photos of the summer +Family @home dur:2000h\nPrepare the tax return @home dur:2000h\n") {
            onNodeWithTag("open-plan").performClick()
            onNodeWithTag("plan-update").performClick()
            onNodeWithTag("plan-close").performClick()
            onNodeWithTag("open-plan").performClick()
            onNodeWithTag("plan-unplaced-help").assertExists()
        }
        // Without a configuration, the empty fields show their examples.
        storage.companions.remove("koppter.yml").let { config ->
            screen("plan-empty") {
                onNodeWithTag("open-plan").performClick()
                onNodeWithTag("plan-limits").performScrollTo()
            }
            config?.let { storage.companions["koppter.yml"] = it }
        }
        // [utest->dsn~plan-outlook-note~1]
        storage.companions["koppter.yml"].let { config ->
            storage.companions["koppter.yml"] = config.orEmpty() + "\noutlook-calendar:\n  \"OFFICE-PC\": \"me@company.example\"\n"
            screen("plan-outlook-note") {
                onNodeWithTag("open-plan").performClick()
            }
            if (config == null) storage.companions.remove("koppter.yml") else storage.companions["koppter.yml"] = config
        }
        screen("time-map") {
            onNodeWithTag("open-plan").performClick()
            onNodeWithTag("plan-add-map").performScrollTo().performClick()
        }
        screen("time-map-block") {
            onNodeWithTag("open-plan").performClick()
            onNodeWithTag("plan-map-General").performScrollTo().performClick()
            // The width and height of the mouse input are not those of the grid in this window: its own size places the pointer.
            val grid = onNodeWithTag("time-map-grid").fetchSemanticsNode().size
            onNodeWithTag("time-map-grid").performMouseInput { moveTo(Offset(grid.width * 9 / 14f, grid.height * 40.5f / 96)) }
            onNodeWithTag("time-map-block").assertExists()
        }
        screen("settings") { onNodeWithTag("open-settings").performClick() }
        // [utest->dsn~share-actions~1]
        screen("settings-share-actions") {
            onNodeWithTag("open-settings").performClick()
            onNodeWithTag("settings-tab-tasks").performClick()
            onNodeWithTag("settings-share-actions").performScrollTo().performTextReplacement("inbox = {}\nreading = {} (D) @research>reading due:2w dur:1h")
            onNodeWithTag("settings-share-actions").performScrollTo()
        }
        // [utest->dsn~key-per-repository~1]
        screen("settings-shared-key") {
            onNodeWithTag("open-settings").performClick()
            onNodeWithTag("settings-shared-address").performScrollTo().performTextInput("https://github.com/demo-user/household")
            onNodeWithTag("settings-shared-key").performScrollTo().performClick()
            onNodeWithTag("settings-clone-shared").performClick()
            waitUntil { onAllNodesWithText("Not cloned", substring = true).fetchSemanticsNodes().isNotEmpty() }
            onNodeWithText("Then choose Clone here.", substring = true).performScrollTo()
        }
        screen("list-taskflow", settings = Settings(theme = ColorTheme.TASKFLOW)) {}
        // [utest->dsn~web-files~1]
        screen("settings-web", browser = true) { onNodeWithTag("open-settings").performClick() }
        screen("list-matrix", settings = Settings(theme = ColorTheme.MATRIX)) {}
        screen("settings-colors", settings = Settings(theme = ColorTheme.DAWN)) {
            onNodeWithTag("open-settings").performClick()
            onNodeWithTag("settings-tab-colors").performClick()
        }
        // The tab that Android alone has.
        screen("settings-device", homeScreen = false) {
            onNodeWithTag("open-settings").performClick()
            onNodeWithTag("settings-tab-device").performClick()
        }
        // What a device shows whose home screen is the application.
        screen("home", homeScreen = true) {}
        // [utest->dsn~android-update~1]
        screen("update", updateLabel = "Update") {}
        // [utest->dsn~whats-new~1]
        screen(
            "whats-new", updateLabel = "Restart to update",
            updateNews = List(12) { "Added" to "A feature number ${it + 1} of the release, described in one sentence that is long enough to wrap on a phone." } + ("Fixed" to "A fix."),
        ) { onNodeWithTag("restart-to-update").performClick() }
        screen("apps", homeScreen = true, settings = Settings(appStarts = "Hue=31\nevcc=12\nChrome=5\nSettings=2\nCamera=2\nClock=1")) { onNodeWithTag("open-apps").performClick() }
        // The last ones: the clock that runs and the time away stay in the file.
        storage.keepsWrites = true
        screen("clock") {
            onNodeWithTag("today-switch").performClick()
            onAllNodesWithTag("clock-start")[0].performClick()
        }
        screen("away") { onNodeWithTag("go-away").performClick() }
    }

    private fun DesktopComposeUiTest.save(name: String) {
        waitForIdle()
        val file = File("build/screenshots/$name")
        file.parentFile.mkdirs()
        ImageIO.write(captureToImage().toAwtImage(), "png", file)
        assertTrue(file.length() > 0)
    }
}
