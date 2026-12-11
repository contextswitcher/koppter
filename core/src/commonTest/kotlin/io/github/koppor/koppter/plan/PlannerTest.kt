package io.github.koppor.koppter.plan

import io.github.koppor.koppter.todotxt.Task
import io.github.koppor.koppter.todotxt.TodoFile
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class PlannerTest {
    // A Thursday.
    private val today = LocalDate(2026, 11, 12)
    private val friday = LocalDate(2026, 11, 13)
    private val saturday = LocalDate(2026, 11, 14)
    private val monday = LocalDate(2026, 11, 16)

    private val maps = TimeMaps(
        listOf(
            "General" to "Mon-Fri 08:00-12:00 13:00-18:00",
            "Morning-Focus" to "General 07:00-11:00",
            "Evenings" to "Mon-Thu 19:00-21:00, Sat 10:00-12:00",
        ),
    )

    private fun span(from: String, to: String) = Span(minutes(from), minutes(to))

    private fun minutes(time: String) = time.substringBefore(':').toInt() * 60 + time.substringAfter(':').toInt()

    // [utest->dsn~android-widget~1]
    @Test
    fun theBlocksAheadLeaveOutWhatHasEndedAndFollowTheTime() {
        val blocks = CalendarTxt.blocks(
            "2026-11-11 w46 Wed  09:00-10:00 Yesterday\n" +
                "2026-11-13 w46 Fri  08:00-09:00 Tomorrow\n" +
                "2026-11-12 w46 Thu  08:00-09:00 Done. 14:00-15:00 Later. 09:30-11:00 Running\n",
        )
        assertEquals(listOf("Running", "Later", "Tomorrow"), CalendarTxt.ahead(blocks, today, minutes("10:00")).map { it.text })
    }

    // [utest->dsn~android-block-notification~3]
    @Test
    fun theCurrentBlockRunsNowAndTheNextOneStartsLater() {
        val blocks = CalendarTxt.blocks(
            "2026-11-12 w46 Thu  08:00-09:00 Done. 09:30-11:00 Running. 14:00-15:00 Later\n" +
                "2026-11-13 w46 Fri  08:00-09:00 Tomorrow\n",
        )
        assertEquals("Running", CalendarTxt.current(blocks, today, minutes("09:30"))?.text)
        assertEquals("Later", CalendarTxt.next(blocks, today, minutes("09:30"))?.text)
        // Between two blocks, and at the minute at which a block ends.
        assertEquals(null, CalendarTxt.current(blocks, today, minutes("11:00")))
        assertEquals("Tomorrow", CalendarTxt.next(blocks, today, minutes("14:00"))?.text)
        assertEquals(null, CalendarTxt.next(blocks, LocalDate(2026, 11, 13), minutes("08:00")))
    }

    // [utest->dsn~time-maps~1]
    @Test
    fun aTimeMapNamesTheTimesOfTheWeekAndIsRestrictedToTheMapItNames() {
        assertEquals(listOf(span("08:00", "12:00"), span("13:00", "18:00")), maps.spans("General", today))
        assertEquals(emptyList(), maps.spans("General", saturday))
        // The focus time starts at seven, but the general map starts at eight.
        assertEquals(listOf(span("08:00", "11:00")), maps.spans("Morning-Focus", today))
        assertEquals(listOf(span("19:00", "21:00")), maps.spans("Evenings", today))
        assertEquals(emptyList(), maps.spans("Evenings", friday))
        assertEquals(listOf(span("10:00", "12:00")), maps.spans("Evenings", saturday))
        // A task without map and a map that does not exist use the first map.
        assertEquals(maps.spans("General", today), maps.spans(null, today))
        assertEquals(maps.spans("General", today), maps.spans("Gone", today))
        assertEquals(emptyList(), maps.problems)
    }

    // [utest->dsn~time-maps-on-dates~1]
    @Test
    fun aMapOnDatesReplacesItsDefinitionOnTheseDates() {
        val dated = TimeMaps(
            listOf(
                "General" to "Mon-Fri 08:00-18:00",
                "Focus" to "General 07:00-10:00",
                "General 2026-11-13..2026-11-20" to "10:00-12:00",
                "General 2026-11-16" to "none",
                "Trip 2026-11-14" to "Sat 09:00-11:00",
                "Typo 2026-13-01" to "Mon",
            ),
        )
        assertEquals(listOf(span("08:00", "18:00")), dated.spans("General", today))
        assertEquals(listOf(span("10:00", "12:00")), dated.spans("General", friday))
        assertEquals(listOf(span("10:00", "12:00")), dated.spans("General", saturday))
        // The later entry wins, and a map restricted to General follows it.
        assertEquals(emptyList(), dated.spans("General", monday))
        assertEquals(emptyList(), dated.spans("Focus", monday))
        assertEquals(emptyList(), dated.spans("Focus", friday))
        assertEquals(listOf(span("08:00", "10:00")), dated.spans("Focus", today))
        // A map with dates only has no time on the other dates.
        assertEquals(listOf(span("09:00", "11:00")), dated.spans("Trip", saturday))
        assertEquals(emptyList(), dated.spans("Trip", today))
        assertEquals(true, "Trip" in dated)
        assertEquals(listOf("Typo 2026-13-01: \"2026-13-01\" is not a date"), dated.problems)
    }

    // [utest->dsn~time-maps~1]
    @Test
    fun withoutMapsTheTimesAreOfficeHoursAndWhatIsNotUnderstoodIsReported() {
        val none = TimeMaps(emptyList())
        assertEquals(listOf(span("09:00", "17:00")), none.spans(null, today))
        assertEquals(emptyList(), none.spans(null, saturday))

        val odd = TimeMaps(listOf("Weekend" to "Sat-Sun", "Odd" to "Mon 8-12 Funday", "Night" to "Fri-Mon 22:00-24:00"))
        assertEquals(listOf(Span(0, 24 * 60)), odd.spans("Weekend", saturday))
        assertEquals(listOf("Odd: \"8-12\" is neither days nor times", "Odd: \"Funday\" is neither days nor times"), odd.problems)
        // A range of days may run over the end of the week.
        assertEquals(listOf(span("22:00", "24:00")), odd.spans("Night", saturday))
        assertEquals(emptyList(), odd.spans("Night", today))
    }

    // [utest->dsn~time-map-colors~1]
    @Test
    fun theColorsOfATimeMapAreTakenUpToTheWorstOneAndBlackTimesAreForTheirMapOnly() {
        val painted = TimeMaps(
            listOf(
                "Work" to "Mon-Fri 08:00-17:00, Mon-Fri 07:00-08:00 16:00-17:00 yellow, Fri 13:00-17:00 Red",
                "Calls" to "Mon-Fri 11:00-12:00 black",
                "Late" to "Work 12:00-18:00",
            ),
        )
        // The later rules paint over the green times; the hour of the calls is theirs alone.
        assertEquals(listOf(span("08:00", "11:00"), span("12:00", "16:00")), painted.spans("Work", today))
        assertEquals(listOf(span("07:00", "11:00"), span("12:00", "17:00")), painted.spans("Work", today, Paint.YELLOW))
        assertEquals(listOf(span("08:00", "11:00"), span("12:00", "13:00")), painted.spans("Work", friday))
        assertEquals(listOf(span("07:00", "11:00"), span("12:00", "17:00")), painted.spans("Work", friday, Paint.RED))
        assertEquals(listOf(span("11:00", "12:00")), painted.spans("Calls", today))
        // A map restricted to another one takes the times of that map in all its colors.
        assertEquals(listOf(span("12:00", "17:00")), painted.spans("Late", today))
        assertEquals(emptyList(), painted.problems)
    }

    // [utest->dsn~time-map-editor~1]
    @Test
    fun theCellsOfATimeMapGiveItsDefinitionBack() {
        val painted = TimeMaps(listOf("Work" to "Mon-Fri 08:00-12:00, Mon-Wed Fri 07:00-08:00 yellow, Sun 20:00-24:00 black", "Late" to "Work 13:00-17:00"))
        val cells = painted.cells("Work")
        assertEquals(7 * TimeMaps.CELLS_PER_DAY, cells.size)
        assertEquals(Paint.YELLOW, cells[7 * 4])
        assertEquals(null, cells[3 * TimeMaps.CELLS_PER_DAY + 7 * 4])
        assertEquals("Mon-Fri 08:00-12:00, Mon-Wed Fri 07:00-08:00 yellow, Sun 20:00-24:00 black", TimeMaps.definition(null, cells))
        assertEquals("Work 13:00-17:00", TimeMaps.definition(painted.parentOf("Late"), painted.cells("Late")))
        // A map without times has no definition; with the name of another map, it has all of its times.
        assertEquals(null, TimeMaps.definition(null, List(7 * TimeMaps.CELLS_PER_DAY) { null }))
        assertEquals("Work", TimeMaps.definition("Work", List(7 * TimeMaps.CELLS_PER_DAY) { null }))
    }

    // [utest->dsn~time-map-colors~1]
    @Test
    fun aTaskTakesTheYellowTimesOnlyIfItWouldEndAfterItsDueDateInTheGreenOnes() {
        val config = PlanConfig(TimeMaps(listOf("Work" to "Thu-Fri 08:00-10:00, Thu-Fri 18:00-20:00 yellow")))
        val plan = plan(
            """
            (A) Write the report dur:3h
            (B) Send the invoice dur:3h due:2026-11-12
            """,
            config,
        )
        assertEquals(
            listOf(
                // In front of the report, the invoice still does not fit into the green times of today; it takes the yellow ones of today, the report does not.
                "2026-11-12 8:00 120 Send the invoice",
                "2026-11-12 18:00 60 Send the invoice",
                "2026-11-13 8:00 120 Write the report",
                "2026-11-19 8:00 60 Write the report",
            ),
            plan.lines(),
        )
    }

    private fun plan(todo: String, config: PlanConfig = PlanConfig(maps), busy: Map<LocalDate, List<Span>> = emptyMap(), now: String = "07:00") =
        plan(TodoFile.parse(todo.trimIndent()).entries, config, busy, today, minutes(now))

    private fun Plan.lines() = blocks.map { "${it.date} ${it.span.start / 60}:${(it.span.start % 60).toString().padStart(2, '0')} ${it.span.length} ${if (it.travel) "Travel: " else ""}${it.entry.task.description}" }

    // [utest->dsn~planner~1]
    @Test
    fun tasksGetTheEarliestFreeTimesInTheOrderOfTheirPriority() {
        val plan = plan(
            """
            Write the report dur:2h
            (A) Call the landlord dur:30m
            x Done dur:1h
            Answer the mail
            Review the paper dur:1h t:2026-11-16
            """,
            now = "09:10",
        )
        assertEquals(
            listOf(
                // Not before the time of today that has passed, and on the quarter of an hour; priority A first, then the order of the file.
                "2026-11-12 9:15 30 Call the landlord",
                "2026-11-12 9:45 120 Write the report",
                // A task without duration takes half an hour; the 15 minutes before noon are too short for it.
                "2026-11-12 13:00 30 Answer the mail",
                // Not before its threshold date.
                "2026-11-16 8:00 60 Review the paper",
            ),
            plan.lines(),
        )
        assertEquals(emptyList(), plan.unplaced)
    }

    // [utest->dsn~not-before-time~1]
    @Test
    fun aTaskWithATimeAfterIsPlannedFromThatTimeOnItsThresholdDateOnly() {
        val plan = plan(
            """
            (A) Call the landlord t:2026-11-12 after:10:00
            (A) Write the report dur:1h t:2026-11-11 after:10:00
            """,
            now = "08:00",
        )
        // The time of a threshold date that has passed has no effect.
        assertEquals(setOf("2026-11-12 8:00 60 Write the report", "2026-11-12 10:00 30 Call the landlord"), plan.lines().toSet())
        // The next occurrence does not keep the time of a day that has passed.
        assertEquals("Water the plants rec:1d t:2026-11-13", Task.parse("Water the plants rec:1d t:2026-11-12 after:10:00").nextOccurrence(today)!!.toLine())
    }

    // [utest->dsn~deadline-first~1]
    @Test
    fun aTaskThatWouldEndAfterItsDueDateIsPlannedBeforeTasksWithAHigherPriority() {
        val plan = plan(
            """
            (A) Write the book dur:18h
            (C) Fill the form dur:1h due:2026-11-13
            (C) Pay the bill dur:30m due:2026-11-12
            (D) Tidy the desk dur:1h due:2026-11-30
            """,
        )
        assertEquals(
            listOf(
                // Behind the book, both would be done on Monday: the one due first goes first.
                "2026-11-12 8:00 30 Pay the bill",
                "2026-11-12 8:30 60 Fill the form",
                "2026-11-12 9:30 150 Write the book",
                "2026-11-12 13:00 300 Write the book",
                "2026-11-13 8:00 240 Write the book",
                "2026-11-13 13:00 300 Write the book",
                "2026-11-16 8:00 90 Write the book",
                // Done by its due date in the order of the priorities, so it stays behind the book.
                "2026-11-16 9:30 60 Tidy the desk",
            ),
            plan.lines(),
        )
    }

    // [utest->dsn~planner~1]
    @Test
    fun aTaskIsPlannedInTheMapOfItsContextAroundTakenTimesAndCutIfNeeded() {
        val config = PlanConfig(maps, contextMaps = mapOf("research" to "Morning-Focus", "home" to "Evenings"))
        val plan = plan(
            """
            Read the survey @research>reading dur:4h
            Water the plants @home dur:30m
            Sort the mail dur:1h
            """,
            config,
            busy = mapOf(today to listOf(span("09:00", "10:00"))),
        )
        assertEquals(
            listOf(
                // The context below research has its map; a meeting takes an hour, and the rest of the task moves to the next mornings.
                "2026-11-12 8:00 60 Read the survey",
                "2026-11-12 10:00 60 Read the survey",
                // The first free time of the general map; the focus time is taken.
                "2026-11-12 11:00 60 Sort the mail",
                "2026-11-12 19:00 30 Water the plants",
                "2026-11-13 8:00 120 Read the survey",
            ),
            plan.lines(),
        )
    }

    // [utest->dsn~task-time-map~1]
    @Test
    fun aTaskIsPlannedInTheMapItNamesBeforeThatOfItsContext() {
        val config = PlanConfig(maps, contextMaps = mapOf("research" to "Morning-Focus"))
        val plan = plan(
            """
            Read the survey @research map:Evenings dur:1h
            Read the paper @research map:Nowhere dur:1h
            """,
            config,
        )
        // A name that is no time map leaves the task in the map of its context.
        assertEquals(listOf("2026-11-12 8:00 60 Read the paper", "2026-11-12 19:00 60 Read the survey"), plan.lines())
    }

    // [utest->dsn~planner~1]
    // [utest->dsn~plan-configuration~1]
    @Test
    fun aTaskThatDoesNotFitBeforeItsBarrierIsNotPlanned() {
        val config = PlanConfig(
            maps,
            barriers = listOf("default" to "year", "+Thesis" to "2026-11-13", "@errands" to "week", "+Odd" to "soon"),
        )
        val plan = plan(
            """
            Write the chapter +Thesis dur:20h
            Outline the talk +Thesis dur:1h
            Buy paint @errands>city dur:1h
            """,
            config,
        )
        // Two days hold 18 hours of the general map: the chapter does not fit and leaves the time to the others.
        assertEquals(listOf("Write the chapter"), plan.unplaced.map { it.task.description })
        assertEquals(listOf("2026-11-12 8:00 60 Outline the talk", "2026-11-12 9:00 60 Buy paint"), plan.lines())

        assertEquals(LocalDate(2026, 11, 13), config.barrierOf(Task.parse("Write +Thesis @errands"), today))
        assertEquals(LocalDate(2026, 11, 15), config.barrierOf(Task.parse("Buy paint @errands>city"), today))
        // [utest->dsn~project-hierarchy~1]
        assertEquals(LocalDate(2026, 11, 13), config.barrierOf(Task.parse("Write the introduction +Thesis>chapter1"), today))
        assertEquals(LocalDate(2026, 12, 31), config.barrierOf(Task.parse("Anything"), today))
        // Without a default, the barrier is the end of the quarter.
        assertEquals(LocalDate(2026, 12, 31), PlanConfig().barrierOf(Task.parse("Anything"), today))
        assertEquals(LocalDate(2026, 3, 31), PlanConfig().barrierOf(Task.parse("Anything"), LocalDate(2026, 2, 1)))
        assertEquals(LocalDate(2026, 11, 30), PlanConfig.barrierDate("month", today))
        assertEquals(listOf("+Odd: \"soon\" is no barrier"), config.problems)
        assertEquals(listOf("@home: there is no time map \"Gone\""), PlanConfig(maps, mapOf("home" to "Gone")).problems)
    }

    // [utest->dsn~plan-limits~1]
    @Test
    fun aTaskIsNotCutIntoPartsShorterThanTheBlockOfItsProjectOrContext() {
        val config = PlanConfig(maps, limits = listOf("default" to "block 2h", "@chores" to "block 30m", "+Thesis" to "block 3h", "@odd" to "block soon, max 1h, 2h"))
        val plan = plan(
            """
            (A) Write the chapter +Thesis dur:7h
            (B) Sort the mail dur:3h
            (C) Tidy the desk @chores>office dur:1h
            (D) Think dur:3h
            """,
            config,
            // Free today: 08:00-09:30, 10:00-12:00 and the afternoon.
            busy = mapOf(today to listOf(span("09:30", "10:00"))),
        )
        assertEquals(
            listOf(
                "2026-11-12 8:00 60 Tidy the desk",
                // Three hours at a stretch are free in the afternoon only; four of the five hours, so that a block of three is left.
                "2026-11-12 13:00 240 Write the chapter",
                "2026-11-13 8:00 180 Write the chapter",
                // Without a block of its own, the default one of two hours: three hours are not cut into two and one.
                "2026-11-13 13:00 180 Sort the mail",
                "2026-11-16 8:00 180 Think",
            ),
            plan.lines(),
        )
        assertEquals(60, PlanConfig().blockOf(Task.parse("Anything")))
        // Of several blocks, the longest counts.
        assertEquals(180, config.blockOf(Task.parse("Write +Thesis @chores")))
        assertEquals(listOf("@odd: \"block soon\" is no limit", "@odd: \"max 1h\" is no limit", "@odd: \"2h\" is no limit"), config.problems)
    }

    // [utest->dsn~planner~1]
    @Test
    fun afterAMeetingABlockStartsOnTheQuarterOfAnHourAndAfterABlockAtOnce() {
        val plan = plan(
            """
            (A) Call the landlord dur:50m
            (B) Answer the mail dur:20m
            """,
            busy = mapOf(today to listOf(span("08:00", "09:55"))),
        )
        assertEquals(listOf("2026-11-12 10:00 50 Call the landlord", "2026-11-12 10:50 20 Answer the mail"), plan.lines())
    }

    // [utest->dsn~plan-limits~1]
    @Test
    fun notMoreThanTheBudgetOfADayAndAWeekIsPlanned() {
        val config = PlanConfig(maps, limits = listOf("@chores" to "max 90m/day, max 2h/week", "default" to "max 4h/day"))
        val plan = plan(
            """
            (A) Clean the bike @chores dur:3h
            (B) Sort the mail @chores>office dur:2h
            (C) Write the report dur:6h
            """,
            config,
        )
        assertEquals(
            listOf(
                // An hour and a half of chores a day.
                "2026-11-12 8:00 90 Clean the bike",
                // Four hours a day in all.
                "2026-11-12 9:30 150 Write the report",
                // Two hours of chores a week: the half hour that is left of them on Friday is shorter than a block.
                "2026-11-13 8:00 210 Write the report",
                "2026-11-16 8:00 90 Clean the bike",
                // The context below counts as well, so the mail waits for the week after; an hour each day, as half an hour would be left otherwise.
                "2026-11-23 8:00 60 Sort the mail",
                "2026-11-24 8:00 60 Sort the mail",
            ),
            plan.lines(),
        )
    }

    // [utest->dsn~plan-limits~1]
    @Test
    fun theMinimumOfAWeekIsPlannedBeforeTasksWithAHigherPriority() {
        val todo = """
            (A) Write the report dur:20h
            (B) Prepare the course dur:20h
            Outline the paper @paper>first dur:3h
        """
        // Without a minimum, the paper waits until the others are planned: 18 hours fit into the first week.
        assertEquals("2026-11-18", plan(todo, PlanConfig(maps, barriers = listOf("default" to "year"))).blocks.first { it.entry.task.description == "Outline the paper" }.date.toString())

        val plan = plan(todo, PlanConfig(maps, barriers = listOf("default" to "year"), limits = listOf("@paper" to "min 1h/week")))
        assertEquals(
            // An hour in each week, up to the week in which the paper would have been done anyway; there, it is done.
            listOf("2026-11-12 8:00 60 Outline the paper", "2026-11-16 8:00 60 Outline the paper", "2026-11-18 15:00 60 Outline the paper"),
            plan.lines().filter { it.endsWith("Outline the paper") },
        )
        assertEquals(emptyList(), plan.unplaced)
    }

    // [utest->dsn~plan-limits~1]
    @Test
    fun aBudgetAndAMinimumHoldForAMonthAndAQuarter() {
        val year = listOf("default" to "2027-12-31")
        fun paper(todo: String, rule: String) =
            plan(todo, PlanConfig(maps, barriers = year, limits = listOf("@paper" to rule))).lines().filter { it.endsWith("Outline the paper") }

        val alone = "Outline the paper @paper dur:3h"
        // The months and the quarters start with their first working day.
        assertEquals(
            listOf("2026-11-12 8:00 60 Outline the paper", "2026-12-01 8:00 60 Outline the paper", "2027-01-01 8:00 60 Outline the paper"),
            paper(alone, "max 1h/month"),
        )
        assertEquals(
            listOf("2026-11-12 8:00 60 Outline the paper", "2027-01-01 8:00 60 Outline the paper", "2027-04-01 8:00 60 Outline the paper"),
            paper(alone, "max 1h/quarter"),
        )

        // More than the rest of November holds: without a minimum, the paper waits until December.
        val behind = "(A) Write the report dur:120h\nOutline the paper @paper dur:3h"
        assertEquals("2026-12-01", paper(behind, "block 1h").first().substringBefore(' '))
        assertEquals("2026-11-12 8:00 60 Outline the paper", paper(behind, "min 1h/month")[0])
        assertEquals("2026-12-01 8:00 60 Outline the paper", paper(behind, "min 1h/month")[1])
        assertEquals("2026-11-12 8:00 120 Outline the paper", paper(behind, "min 2h/quarter")[0])
        // The hours of the weeks count for those of the month.
        assertEquals(paper(behind, "min 1h/week"), paper(behind, "min 2h/month, min 1h/week"))

        assertEquals(listOf("@paper: \"min 1h/day\" is no limit", "@paper: \"max 1h/year\" is no limit"), PlanConfig(limits = listOf("@paper" to "min 1h/day, max 1h/year")).problems)
    }

    // [utest->dsn~fixed-time~1]
    @Test
    fun aTaskWithATimeTakesThatTimeAlsoOnTheLaterDaysOfItsScheduleAndTheOthersArePlannedAroundIt() {
        val todo = """
            (A) Write the report dur:5h
            Lunch at:13:00 dur:45m
            Gym @sport at:19:00 dur:1h30m due:2026-11-13
            Take the parcel to the post office at:6:30 dur:20m
            x Breakfast at:8:00
            """
        val upcoming = listOf(
            friday to Task.parse("Lunch at:13:00 dur:45m"),
            // In the list already for that day.
            friday to Task.parse("Gym @sport at:19:00 dur:1h30m"),
            monday to Task.parse("Plan the week"),
            monday to Task.parse("Lunch at:13:00 dur:45m"),
        )
        val plan = plan(TodoFile.parse(todo.trimIndent()).entries, PlanConfig(maps), emptyMap(), today, minutes("07:00"), upcoming)
        assertEquals(
            listOf(
                "2026-11-12 8:00 240 Write the report",
                // Not moved to a free time of the map, and the report goes on at its end.
                "2026-11-12 13:00 45 Lunch",
                "2026-11-12 13:45 60 Write the report",
                "2026-11-13 13:00 45 Lunch",
                // Outside the time map.
                "2026-11-13 19:00 90 Gym",
                "2026-11-16 13:00 45 Lunch",
            ),
            plan.lines(),
        )
        // A time that is over is not planned, and the task is not reported as one that does not fit.
        assertEquals(emptyList(), plan.unplaced)
        assertEquals(null, Task.parse("Lunch at:25:00").at)
        assertEquals(null, Task.parse("Lunch at:noon").at)
    }

    // [utest->dsn~end-of-day-time~1]
    @Test
    fun aTaskAtTheEndTakesTheLastFreeGreenTimeOfItsDayBeforeTheOthersArePlanned() {
        val plan = plan(
            """
            (A) Write the report dur:10h
            Prepare the next day at:end dur:15m
            Prepare the next day at:end dur:15m due:2026-11-13
            Plan the weekend @home at:end due:2026-11-14
            """,
            busy = mapOf(friday to listOf(span("17:00", "18:00"))),
        )
        assertEquals(
            listOf(
                "2026-11-12 8:00 240 Write the report",
                "2026-11-12 13:00 285 Write the report",
                "2026-11-12 17:45 15 Prepare the next day",
                "2026-11-13 8:00 75 Write the report",
                // Before the meeting that takes the end of the day.
                "2026-11-13 16:45 15 Prepare the next day",
            ),
            plan.lines(),
        )
        // The map has no time on Saturday: the task is left out, and not reported as one that does not fit.
        assertEquals(emptyList(), plan.unplaced)
        // Once the times of today are over, the task is not planned any more.
        assertEquals(emptyList(), plan("Prepare the next day at:end dur:15m", now = "18:00").blocks)
        // Without room in the green times, it takes the end of the yellow ones, and then of the red ones.
        val colored = PlanConfig(TimeMaps(listOf("General" to "Mon-Fri 08:00-18:00, Mon-Fri 18:00-19:00 yellow, Mon-Fri 07:00-08:00 red")))
        val meetings = mapOf(today to listOf(span("08:00", "18:00")), friday to listOf(span("08:00", "19:00")))
        assertEquals(
            listOf("2026-11-12 18:45 15 Prepare the next day", "2026-11-13 7:45 15 Prepare the next day"),
            plan("Prepare the next day at:end dur:15m\nPrepare the next day at:end dur:15m due:2026-11-13", colored, meetings).lines(),
        )
    }

    // [utest->dsn~travel-time~1]
    @Test
    fun theWayThereAndTheWayBackCanTakeTimesOfTheirOwn() {
        val plan = plan(
            """
            (A) Workshop at site dur:2h tt:1h/0
            Seminar at site at:15:00 dur:1h tt:0/1h30m
            """,
        )
        assertEquals(
            listOf(
                "2026-11-12 8:00 60 Travel: Workshop at site",
                "2026-11-12 9:00 120 Workshop at site",
                "2026-11-12 15:00 60 Seminar at site",
                "2026-11-12 16:00 90 Travel: Seminar at site",
            ),
            plan.lines(),
        )
        assertEquals(null, Task.parse("Seminar tt:0/0").travel)
        assertEquals(null, Task.parse("Seminar tt:1h/1h/1h").travel)
        assertEquals(null, Task.parse("Seminar tt:1h/soon").travel)
    }

    // [utest->dsn~travel-time~1]
    @Test
    fun theWayToATaskAndBackIsKeptFreeBeforeAndAfterItAndTheTaskIsNotCut() {
        val plan = plan(
            """
            (A) Fetch the parcel @errands dur:30m tt:20m
            (B) Write the report dur:4h
            Dentist at:15:00 dur:1h tt:30m
            Visit the archive dur:5h tt:1h
            """,
        )
        assertEquals(
            listOf(
                "2026-11-12 8:00 20 Travel: Fetch the parcel",
                "2026-11-12 8:20 30 Fetch the parcel",
                "2026-11-12 8:50 20 Travel: Fetch the parcel",
                "2026-11-12 9:10 170 Write the report",
                // The report ends before the way to the dentist.
                "2026-11-12 13:00 70 Write the report",
                "2026-11-12 14:30 30 Travel: Dentist",
                "2026-11-12 15:00 60 Dentist",
                "2026-11-12 16:00 30 Travel: Dentist",
            ),
            plan.lines(),
        )
        // Seven hours in one piece are free on no day.
        assertEquals(listOf("Visit the archive"), plan.unplaced.map { it.task.description })
        assertEquals(
            "2026-11-12 w46 Thu  08:00-08:20 Travel: Fetch the parcel @errands. 08:20-08:50 Fetch the parcel @errands. 08:50-09:10 Travel: Fetch the parcel @errands. 09:10-12:00 Write the report",
            CalendarTxt.write("", plan.blocks, today).substringBefore(". 13:00"),
        )
    }

    // [utest->dsn~dependencies~1]
    @Test
    fun aTaskIsPlannedAfterTheTasksItWaitsFor() {
        val plan = plan(
            """
            (A) Send the paper id:1 dur:30m
            Write the paper p:1 dur:2h id:2
            Collect the data p:2 dur:1h
            x Find the venue p:1
            (B) Call the landlord dur:1h
            Odd id:7 p:8
            Odder id:8 p:7
            """,
        )
        assertEquals(
            listOf(
                // The tasks that the first one waits for come with it, in the order of their dependencies; a completed one is not waited for.
                "2026-11-12 8:00 60 Collect the data",
                "2026-11-12 9:00 120 Write the paper",
                "2026-11-12 11:00 30 Send the paper",
                // Tasks that wait for each other are planned all the same; the half hour before noon is too short for the call.
                "2026-11-12 11:30 30 Odder",
                "2026-11-12 13:00 60 Call the landlord",
                "2026-11-12 14:00 30 Odd",
            ),
            plan.lines(),
        )
        assertEquals(listOf("\"Odder\" and \"Odd\" wait for each other"), plan.problems)
    }

    // [utest->dsn~planner~1]
    @Test
    fun aTaskWhoseThresholdLiesBehindItsBarrierIsLeftOutWithTheTasksThatWaitForIt() {
        val plan = plan(
            """
            Learn to sail t:2027-06-01 p:1
            Buy a boat id:1
            Call the landlord t:2026-11-16
            """,
        )
        assertEquals(listOf("2026-11-16 8:00 30 Call the landlord"), plan.lines())
        assertEquals(emptyList(), plan.unplaced)
    }

    // [utest->dsn~dependencies~1]
    @Test
    fun aTaskThatWaitsForATaskThatDoesNotFitIsNotPlannedEither() {
        val plan = plan(
            """
            Send the thesis id:1 dur:30m
            Write the thesis p:1 dur:200h +Thesis
            Review the thesis p:1 dur:1h t:2026-11-16
            """,
            PlanConfig(maps, barriers = listOf("+Thesis" to "2026-11-20")),
        )
        assertEquals(listOf("Write the thesis", "Send the thesis"), plan.unplaced.map { it.task.description })
        assertEquals(listOf("2026-11-16 8:00 60 Review the thesis"), plan.lines())
    }

    // [utest->dsn~calendar-txt~1]
    @Test
    fun thePlanIsWrittenAsOneLinePerDayAndThePastStays() {
        val plan = plan(
            """
            (A) Call the landlord @phone dur:30m due:2026-11-12
            Read the survey. Twice +Reading @research>reading dur:1h due:2026-11-20
            Review the paper dur:1h t:2026-11-16
            """,
        )
        val existing = "2026  The year of the thesis\n2026-11-11 w46 Wed  09:00-10:00 Old block\n2026-11-12 w46 Thu  08:00-09:00 Replaced\n2026-11-20 w47 Fri  08:00-09:00 Replaced too\n"
        val calendar = CalendarTxt.write(existing, plan.blocks, today)
        assertEquals(
            """
            2026  The year of the thesis
            2026-11-11 w46 Wed  09:00-10:00 Old block
            2026-11-12 w46 Thu  08:00-08:30 Call the landlord @phone. 08:30-09:30 Read the survey. Twice +Reading @research>reading
            2026-11-13 w46 Fri
            2026-11-14 w46 Sat
            2026-11-15 w46 Sun
            2026-11-16 w47 Mon  08:00-09:00 Review the paper
            """.trimIndent() + "\n",
            calendar,
        )
        // Writing the same plan again changes nothing.
        assertEquals(calendar, CalendarTxt.write(calendar, plan.blocks, today))

        val planned = CalendarTxt.planned(calendar, today)
        assertEquals(setOf("Call the landlord @phone", "Read the survey. Twice +Reading @research>reading", "Review the paper"), planned.keys)
        assertEquals(Planned(monday, 8 * 60, monday, 9 * 60), planned["Review the paper"])
        assertEquals("Mon 2026-11-16 08:00", CalendarTxt.startText(planned.getValue("Review the paper")))

        // The blocks of all days, for the views of the plan.
        assertEquals(
            listOf("2026-11-11 09:00-10:00 Old block", "2026-11-12 08:00-08:30 Call the landlord @phone"),
            CalendarTxt.blocks(calendar).take(2).map { "${it.date} ${CalendarTxt.timesText(it.span)} ${it.text}" },
        )
        assertEquals("Mon 2026-11-16", CalendarTxt.dayText(monday))

        val landlord = Task.parse("(A) Call the landlord @phone dur:30m due:2026-11-12")
        assertEquals(PlanState.TIGHT, CalendarTxt.state(landlord, planned[CalendarTxt.text(landlord)]))
        assertEquals(PlanState.FITS, CalendarTxt.state(Task.parse("Review the paper"), planned["Review the paper"]))
        assertEquals(PlanState.LATE, CalendarTxt.state(Task.parse("Review the paper due:2026-11-13"), planned["Review the paper"]))
        assertEquals(PlanState.LATE, CalendarTxt.state(Task.parse("New task"), planned["New task"]))
        // [utest->dsn~due-time~1]
        // The call is planned from 08:00 to 08:30: in time for 08:30, too late for 08:15.
        assertEquals(PlanState.TIGHT, CalendarTxt.state(Task.parse("Call the landlord @phone due:2026-11-12 dueby:8:30"), planned[CalendarTxt.text(landlord)]))
        assertEquals(PlanState.LATE, CalendarTxt.state(Task.parse("Call the landlord @phone due:2026-11-12 dueby:08:15"), planned[CalendarTxt.text(landlord)]))
        assertEquals(PlanState.FITS, CalendarTxt.state(Task.parse("Call the landlord @phone due:2026-11-13 dueby:08:15"), planned[CalendarTxt.text(landlord)]))

        assertEquals(53, CalendarTxt.week(LocalDate(2027, 1, 1)))
        assertEquals(1, CalendarTxt.week(LocalDate(2024, 12, 30)))
    }

    // [utest->dsn~ics-export~1]
    @Test
    fun thePlanIsExportedAsTentativeEventsWithLocalTimes() {
        val blocks = plan("Read the survey; twice, with a title that is long enough to need a second line in the file @research dur:1h").blocks
        val ics = Ics.write(blocks, today)

        assertEquals(
            listOf(
                "BEGIN:VCALENDAR",
                "VERSION:2.0",
                "PRODID:-//koppter//plan//EN",
                "BEGIN:VEVENT",
                "UID:20261112-480-${"Read the survey; twice, with a title that is long enough to need a second line in the file @research".hashCode().toUInt().toString(16)}@koppter",
                "DTSTAMP:20261112T000000Z",
                "DTSTART:20261112T080000",
                "DTEND:20261112T090000",
                "SUMMARY:Read the survey\\; twice\\, with a title that is long ",
                " enough to need a second line in the file @research",
                "STATUS:TENTATIVE",
                "X-MICROSOFT-CDO-BUSYSTATUS:TENTATIVE",
                "END:VEVENT",
                "END:VCALENDAR",
                "",
            ),
            ics.split("\r\n"),
        )
        // The same plan gives the same file.
        assertEquals(ics, Ics.write(blocks, today))
    }

    // [utest->dsn~deadline~1]
    @Test
    fun aPlanThatEndsBetweenDueDateAndDeadlineIsTight() {
        val friday = LocalDate(2026, 11, 13)
        val planned = Planned(friday, 8 * 60, friday, 9 * 60)
        fun state(tags: String) = CalendarTxt.state(Task.parse("File the tax return $tags"), planned)
        assertEquals(PlanState.FITS, state("due:2026-11-16 deadline:2026-11-20"))
        assertEquals(PlanState.TIGHT, state("due:2026-11-12 deadline:2026-11-20"))
        assertEquals(PlanState.TIGHT, state("due:2026-11-12 deadline:2026-11-13"))
        assertEquals(PlanState.LATE, state("due:2026-11-11 deadline:2026-11-12"))
        // The deadline has passed, wherever the due date was moved to.
        assertEquals(PlanState.LATE, state("due:2026-11-20 deadline:2026-11-10"))
        // Without a due date, the deadline is the due date.
        assertEquals(PlanState.TIGHT, state("deadline:2026-11-13"))
        assertEquals(PlanState.LATE, state("deadline:2026-11-12"))
        // The plan ends at 9:00 on the day of the deadline.
        assertEquals(PlanState.TIGHT, state("deadline:2026-11-13T09:00"))
        assertEquals(PlanState.LATE, state("deadline:2026-11-13T08:30"))
        assertEquals(PlanState.LATE, state("due:2026-11-12 deadline:2026-11-13T08:30"))
        assertEquals(PlanState.TIGHT, state("due:2026-11-12 deadline:2026-11-13T12:00"))
    }

    // [utest->dsn~plan-names~1]
    @Test
    fun tasksWithTheSameTextAreToldApartInThePlan() {
        val todo = """
            Prepare the lecture +Course @home due:2026-11-16 rec:+1w dur:1h
            Prepare the lecture +Course @home due:2026-11-20 rec:+1w dur:1h
            Water the plants @home
            Water the plants @home
            Review the paper
        """.trimIndent()
        val entries = TodoFile.parse(todo).entries
        val names = CalendarTxt.names(entries)
        assertEquals(
            listOf(
                "Prepare the lecture +Course @home (due 2026-11-16)",
                "Prepare the lecture +Course @home (due 2026-11-20)",
                "Water the plants @home",
                "Water the plants @home (2)",
                "Review the paper",
            ),
            entries.map { names[it] },
        )

        // Each of the five tasks has its own blocks in the file, and so its own state.
        val plan = plan(todo)
        val planned = CalendarTxt.planned(CalendarTxt.write("", plan.blocks, today), today)
        assertEquals(names.values.toSet(), planned.keys)
        // A task that stands alone is called by its text.
        assertEquals(null, plan.blocks.single { it.entry.task.description == "Review the paper" }.name)

        // The lecture of Monday is completed and has its next occurrence: the one of Friday is still found by the name it was planned with.
        val later = TodoFile.parse(todo.replace("due:2026-11-16", "due:2026-11-23")).entries
        assertEquals("Prepare the lecture +Course @home (due 2026-11-20)", CalendarTxt.names(later)[later[1]])
        // Completed tasks have no name in a plan and do not count as the same.
        val done = TodoFile.parse("x Water the plants @home\nWater the plants @home\n").entries
        assertEquals(mapOf(done[1] to "Water the plants @home"), CalendarTxt.names(done))
    }

    // [utest->dsn~time-spent~1]
    @Test
    fun aTaskGetsWhatIsLeftOfItsDurationAfterTheTimeSpentOnIt() {
        val plan = plan(
            """
            (A) Write the report dur:4h spent:2h30m
            (B) Review the paper dur:1h spent:1h15m
            (C) Answer the mail spent:10m
            (D) Call the landlord dur:45m
            """,
        )
        assertEquals(
            listOf(
                "2026-11-12 8:00 90 Write the report",
                // The time is used up and the task is open: it gets the half hour of a task without duration.
                "2026-11-12 9:30 30 Review the paper",
                "2026-11-12 10:00 20 Answer the mail",
                "2026-11-12 10:20 45 Call the landlord",
            ),
            plan.lines(),
        )
    }
}
