package io.github.koppor.koppter.plan

import io.github.koppor.koppter.todotxt.Entry
import io.github.koppor.koppter.todotxt.Task
import io.github.koppor.koppter.todotxt.isWithin
import io.github.koppor.koppter.todotxt.listOrder
import io.github.koppor.koppter.todotxt.withAncestors
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

/**
 * What the user set for the time that is planned for the tasks of a project or a context, or for all tasks with the key `default`.
 * The times are minutes.
 *
 * @param block a task is not cut into parts shorter than this
 * @param max not more than this is planned in a period
 * @param min this much is planned in a period before the tasks get their times in the order of their priority
 */
class Limit(val key: String, val block: Int? = null, val max: Map<Period, Int> = emptyMap(), val min: Map<Period, Int> = emptyMap()) {
    fun names(task: Task): Boolean = key == PlanConfig.DEFAULT || key.names(task)
}

/** The calendar periods that a limit counts in, from short to long; a week starts on Monday. */
enum class Period(private val length: DatePeriod) {
    DAY(DatePeriod(days = 1)), WEEK(DatePeriod(days = 7)), MONTH(DatePeriod(months = 1)), QUARTER(DatePeriod(months = 3));

    /** The first day of the period that the date is in. */
    fun start(date: LocalDate): LocalDate = when (this) {
        DAY -> date
        WEEK -> date.minus(DatePeriod(days = date.dayOfWeek.isoDayNumber - 1))
        MONTH -> LocalDate(date.year, date.month.ordinal + 1, 1)
        QUARTER -> LocalDate(date.year, date.month.ordinal / 3 * 3 + 1, 1)
    }

    /** The first day of the period after the one that the date is in. */
    fun next(date: LocalDate): LocalDate = start(date).plus(length)

    /** The last day of the period that the date is in. */
    fun end(date: LocalDate): LocalDate = next(date).minus(DatePeriod(days = 1))
}

/** Whether the key, `+project` or `@context`, names a project or a context that one of the task is within. */
private fun String.names(task: Task): Boolean = when {
    // [impl->dsn~project-hierarchy~1]
    startsWith("+") -> task.projects.any { it.isWithin(substring(1)) }
    startsWith("@") -> task.contexts.any { it.isWithin(substring(1)) }
    else -> false
}

/**
 * What the user configured for planning.
 *
 * @param contextMaps the time map of a context, which holds for the contexts below it unless they name their own
 * @param barriers the date behind which no task falls: `default`, `+project` or `@context` to `week`, `month`, `quarter`, `year` or a date
 * @param limits `default`, `+project` or `@context` to rules separated by commas: `block 1h`, `max 2h/day`, `min 1h/week`; a period is `day` (only with `max`), `week`, `month` or `quarter`
 */
// [impl->dsn~plan-configuration~1]
class PlanConfig(
    val maps: TimeMaps = TimeMaps(emptyList()),
    private val contextMaps: Map<String, String> = emptyMap(),
    private val barriers: List<Pair<String, String>> = emptyList(),
    limits: List<Pair<String, String>> = emptyList(),
) {
    private val limitProblems = mutableListOf<String>()

    // [impl->dsn~plan-limits~1]
    private val limits: List<Limit> = limits.map { (key, text) ->
        var block: Int? = null
        val max = mutableMapOf<Period, Int>()
        val min = mutableMapOf<Period, Int>()
        for (rule in text.split(',').map(String::trim).filter(String::isNotEmpty)) {
            val (kind, time, per) = RULE.matchEntire(rule.lowercase())?.groupValues?.drop(1) ?: listOf("", "", "")
            val period = Period.entries.firstOrNull { it.name.lowercase() == per }
            val minutes = Task.parseDuration(time)?.inWholeMinutes?.toInt()
            when {
                minutes == null -> limitProblems += "$key: \"$rule\" is no limit"
                kind == "block" && period == null -> block = minutes
                kind == "max" && period != null -> max[period] = minutes
                kind == "min" && period != null && period != Period.DAY -> min[period] = minutes
                else -> limitProblems += "$key: \"$rule\" is no limit"
            }
        }
        Limit(key, block, max, min)
    }

    /** What was not understood, as texts for the user. */
    val problems: List<String>
        get() = maps.problems +
            contextMaps.filterValues { it !in maps }.map { (context, map) -> "@${context.removePrefix("@")}: there is no time map \"$map\"" } +
            barriers.filter { (_, spec) -> barrierDate(spec, LocalDate(2000, 1, 1)) == null }.map { (key, spec) -> "$key: \"$spec\" is no barrier" } +
            limitProblems

    /** The time map that the task names with `map:`, else that of its first context that has one, the nearest context above it included. */
    // [impl->dsn~task-time-map~1]
    // A name that is no time map, such as one mistyped, falls back to the context, which is closer to what was meant than the default map.
    fun mapOf(task: Task): String? = task.tag(Task.MAP)?.takeIf { it in maps } ?: task.contexts.firstNotNullOfOrNull { context ->
        context.withAncestors().reversed().firstNotNullOfOrNull { contextMaps[it] ?: contextMaps["@$it"] }
    }

    /** The last day on which the task may be planned: the earliest barrier of its projects and contexts, else the default one. */
    fun barrierOf(task: Task, today: LocalDate): LocalDate {
        val own = barriers.filter { (key, _) -> key.names(task) }.mapNotNull { (_, spec) -> barrierDate(spec, today) }
        return own.minOrNull() ?: barrierDate(barriers.firstOrNull { it.first == DEFAULT }?.second ?: "quarter", today) ?: barrierDate("quarter", today)!!
    }

    /** The shortest part the task is cut into: the longest that its projects and contexts state, else the default one, else an hour. */
    // [impl->dsn~plan-limits~1]
    fun blockOf(task: Task): Int = limits.filter { it.key != DEFAULT && it.names(task) }.mapNotNull { it.block }.maxOrNull()
        ?: limits.firstOrNull { it.key == DEFAULT }?.block ?: DEFAULT_BLOCK

    /** The limits that count the time of the task. */
    fun limitsOf(task: Task): List<Limit> = limits.filter { it.names(task) }

    /** The limits that state a time to plan in each week, month or quarter. */
    val minimums: List<Limit> get() = limits.filter { it.min.isNotEmpty() }

    companion object {
        const val DEFAULT = "default"

        /** A task is not cut into parts shorter than this many minutes; a task that is shorter is not cut. */
        const val DEFAULT_BLOCK = 60

        private val RULE = Regex("^(block|max|min)\\s+([^/\\s]+)(?:\\s*/\\s*(day|week|month|quarter))?$")

        /** The date a barrier names on the given day; `null` if the text names none. */
        fun barrierDate(spec: String, today: LocalDate): LocalDate? = when (spec.trim().lowercase()) {
            "week" -> Period.WEEK.end(today)
            "month" -> Period.MONTH.end(today)
            "quarter" -> Period.QUARTER.end(today)
            "year" -> LocalDate(today.year, 12, 31)
            else -> Task.parseDate(spec.trim())
        }
    }
}

/** What stands before the text of a block for the way to a task or back from it. */
internal const val TRAVEL = "Travel: "

/**
 * A time in which a task is to be worked on.
 *
 * @param travel whether the time is the way to the task or back from it
 * @param name what the plan calls the task, if another open task has the same text; see [CalendarTxt.names]
 */
data class Block(val date: LocalDate, val span: Span, val entry: Entry, val travel: Boolean = false, val name: String? = null) {
    /** What the plan shows for the block. */
    val text: String get() = (if (travel) TRAVEL else "") + (name ?: CalendarTxt.text(entry.task))
}

/**
 * @param unplaced the tasks that do not fit before their barrier
 * @param problems what was not understood of the tasks, as texts for the user
 */
data class Plan(val blocks: List<Block>, val unplaced: List<Entry>, val problems: List<String> = emptyList())

/** The duration of a task that states none. */
// ponytail: a constant; a setting when half an hour does not fit the tasks without duration.
val DEFAULT_DURATION = 30.minutes

/**
 * The minutes that the plan gives a task: its duration without the time spent on it.
 * A task that took its duration and is still open is not done, so that it gets the default duration again.
 */
// [impl->dsn~time-spent~1]
internal fun minutesLeft(task: Task): Int {
    val left = (task.duration ?: DEFAULT_DURATION) - (task.spent ?: Duration.ZERO)
    return (if (left.inWholeMinutes > 0) left else DEFAULT_DURATION).inWholeMinutes.toInt()
}

/** A block does not start between these minutes after a time that is taken by something else than a task. */
private const val GRID = 15

private fun List<Span>.aligned(): List<Span> = map { Span((it.start + GRID - 1) / GRID * GRID, it.end) }.filter { it.length > 0 }

/** The days for which the tasks of schedules are shown in the plan when no task is planned behind them. */
private const val UPCOMING_DAYS = 27

/**
 * The blocks of the tasks that state a time: on the due date, else on the threshold date, else today.
 * A block whose time is over is left out.
 */
// [impl->dsn~fixed-time~1]
private fun fixedBlocks(
    open: List<Entry>,
    upcoming: List<Pair<LocalDate, Task>>,
    today: LocalDate,
    now: Int,
    config: PlanConfig,
    busy: Map<LocalDate, List<Span>>,
): List<Block> {
    // What a schedule adds gets an index that no line of the file has.
    val days = open.map { (it.task.due ?: it.task.threshold ?: today) to it } + upcoming.mapIndexed { index, (date, task) -> date to Entry(-1 - index, task) }
    fun Block.ahead() = date > today || (date == today && span.end > now)
    val timed = days.flatMap { (date, entry) ->
        val start = entry.task.at ?: return@flatMap emptyList()
        val end = minOf(start + (entry.task.duration ?: DEFAULT_DURATION).inWholeMinutes.toInt(), 24 * 60)
        Block(date, Span(start, end), entry).takeIf { it.ahead() }?.let(::withTravel).orEmpty()
    }
    // [impl->dsn~end-of-day-time~1]
    // These are placed after the tasks with a time, so that lunch at the end of the green times pushes the task before it.
    val taken = timed.groupBy({ it.date }) { it.span }.toMutableMap()
    val ending = days.filter { it.second.task.atEnd }.flatMap { (date, entry) ->
        val length = (entry.task.duration ?: DEFAULT_DURATION).inWholeMinutes.toInt()
        // As the other tasks, it takes the yellow times only if the green ones leave no room for it, and then the red ones.
        val last = listOf(Paint.GREEN, Paint.YELLOW, Paint.RED).firstNotNullOfOrNull { paint ->
            config.maps.spans(config.mapOf(entry.task), date, paint).without(busy[date].orEmpty() + taken[date].orEmpty()).lastOrNull { it.length >= length }
        } ?: return@flatMap emptyList()
        val block = Block(date, Span(last.end - length, last.end), entry).takeIf { it.ahead() } ?: return@flatMap emptyList()
        taken[date] = taken[date].orEmpty() + block.span
        listOf(block)
    }
    // A task that is in the list already for a later day is not planned a second time for its schedule.
    return (timed + ending).distinctBy { Triple(it.date, it.span, it.text) }
}

/** The block of a task with the times before and after it that the way there and the way back take. */
// [impl->dsn~travel-time~1]
private fun withTravel(block: Block): List<Block> {
    val travel = block.entry.task.travel ?: return listOf(block)
    return listOf(
        block.copy(span = Span(maxOf(block.span.start - travel.there.inWholeMinutes.toInt(), 0), block.span.start), travel = true),
        block,
        block.copy(span = Span(block.span.end, minOf(block.span.end + travel.back.inWholeMinutes.toInt(), 24 * 60)), travel = true),
    ).filter { it.span.length > 0 }
}

private val MOMENTS = compareBy<Pair<LocalDate, Int>>({ it.first }, { it.second })

/**
 * The order in which the tasks get their times: that of the task list, but a task after the tasks it waits for.
 * As topydo writes it, a task with the tag `id:` waits for the tasks whose tag `p:` has the same value.
 */
// [impl->dsn~dependencies~1]
private class Dependencies(open: List<Entry>, today: LocalDate, promoted: List<Entry> = emptyList()) {
    val problems = mutableListOf<String>()

    /** The open tasks a task waits for. */
    val of = mutableMapOf<Entry, List<Entry>>()
    val order: List<Entry>

    init {
        val sorted = promoted + open.filter { it !in promoted }.sortedWith(listOrder(today))
        val parts = sorted.flatMap { entry -> entry.task.tags.filter { it.first == Task.PARENT }.map { it.second to entry } }.groupBy({ it.first }, { it.second })
        val result = LinkedHashSet<Entry>()
        val visiting = mutableSetOf<Entry>()

        fun visit(entry: Entry) {
            if (entry in result) return
            visiting += entry
            val waitsFor = entry.task.tags.filter { it.first == Task.ID }.flatMap { parts[it.second].orEmpty() }.distinct().filter { it != entry }.filter { other ->
                // Tasks that wait for each other are planned as if the one that closes the circle did not wait.
                (other !in visiting).also { fine ->
                    if (!fine) problems += "\"${entry.task.description}\" and \"${other.task.description}\" wait for each other"
                }
            }
            of[entry] = waitsFor
            waitsFor.forEach(::visit)
            visiting -= entry
            result += entry
        }
        sorted.forEach(::visit)
        order = result.toList()
    }
}

/** One run of the planner: the times that are taken, and what is left of the tasks. */
private class Planning(
    private val config: PlanConfig,
    busy: Map<LocalDate, List<Span>>,
    private val today: LocalDate,
    now: Int,
    private val dependencies: Dependencies,
    fixed: List<Block>,
    /** The worst color of the time map that a task may take, for the tasks that take more than green. */
    private val paints: Map<Entry, Paint> = emptyMap(),
) {
    private val busy = busy + (today to busy[today].orEmpty() + Span(0, now))
    private val taken = mutableMapOf<LocalDate, MutableList<Span>>()
    private val blocks = mutableMapOf<Entry, MutableList<Block>>()
    private val left = dependencies.order.associateWithTo(mutableMapOf()) { minutesLeft(it.task) }
    private val unplaced = mutableListOf<Entry>()

    /** The tasks that are not to be planned yet: their threshold date lies behind their barrier, or they wait for such a task. */
    private val later = mutableSetOf<Entry>()

    /** The minutes planned for the tasks of a limit in the period that starts on the day. */
    private val used = mutableMapOf<Triple<String, Period, LocalDate>, Int>()

    private fun used(limit: Limit, period: Period, date: LocalDate) = used[Triple(limit.key, period, period.start(date))] ?: 0

    /** The blocks of what a schedule adds on a later day: no task of the list stands behind them yet. */
    private val upcoming = fixed.filter { it.entry !in left }

    // [impl->dsn~fixed-time~1]
    init {
        for (block in fixed) {
            taken.getOrPut(block.date) { mutableListOf() } += block.span
            // The way to a task is no time of its project or context.
            if (!block.travel) use(block, 1)
            if (block.entry in left) blocks.getOrPut(block.entry) { mutableListOf() } += block
        }
        // A task with a time is not moved: nothing of it is left for a free time, also when its time is over.
        dependencies.order.filter { it.task.at != null || it.task.atEnd }.forEach { left[it] = 0 }
    }

    private fun use(block: Block, sign: Int) {
        for (limit in config.limitsOf(block.entry.task)) {
            for (period in Period.entries) {
                used[Triple(limit.key, period, period.start(block.date))] = used(limit, period, block.date) + sign * block.span.length
            }
        }
    }

    private fun count(block: Block, sign: Int) {
        use(block, sign)
        left[block.entry] = left.getValue(block.entry) - sign * block.span.length
    }

    /** The first moment at which the task may be worked on; `null` while a task it waits for is not planned completely. */
    private fun start(entry: Entry): Pair<LocalDate, Int>? {
        val threshold = entry.task.threshold
        // [impl->dsn~not-before-time~1]
        var start = if (threshold != null && threshold >= today) threshold to (entry.task.after ?: 0) else today to 0
        for (other in dependencies.of[entry].orEmpty()) {
            if (left.getValue(other) > 0 || other in unplaced) return null
            val end = blocks[other].orEmpty().map { it.date to it.span.end }.maxWithOrNull(MOMENTS) ?: continue
            if (MOMENTS.compare(end, start) > 0) start = end
        }
        return start
    }

    /** Gives the task the earliest free times from the moment on up to the day, up to the wanted minutes. */
    private fun put(entry: Entry, wanted: Int, from: Pair<LocalDate, Int>, until: LocalDate) {
        val task = entry.task
        val limits = config.limitsOf(task)
        val block = config.blockOf(task)
        val map = config.mapOf(task)
        val there = task.travel?.there?.inWholeMinutes?.toInt() ?: 0
        val back = task.travel?.back?.inWholeMinutes?.toInt() ?: 0
        var missing = wanted
        var date = from.first
        while (missing > 0 && left.getValue(entry) > 0 && date <= until) {
            // After a meeting, a block starts on the grid; after another block, it starts at once.
            for (free in config.maps.spans(map, date, paints[entry] ?: Paint.GREEN).without(busy[date].orEmpty()).aligned().without(taken[date].orEmpty())) {
                val rest = left.getValue(entry)
                if (missing <= 0 || rest == 0) break
                val start = if (date == from.first) maxOf(free.start, from.second) else free.start
                val allowed = limits.flatMap { limit -> limit.max.map { (period, minutes) -> minutes - used(limit, period, date) } }.minOrNull() ?: Int.MAX_VALUE
                // A task with a way to it is not cut: each part would need the way.
                val shortest = if (there + back > 0) rest else minOf(block, rest)
                var length = minOf(free.end - start - there - back, maxOf(missing, shortest), rest, allowed)
                // What stays of the task for later is a whole block as well.
                if (rest - length in 1 until block) length = rest - block
                if (length < shortest) continue
                val part = Block(date, Span(start + there, start + there + length), entry)
                for (placed in withTravel(part)) {
                    blocks.getOrPut(entry) { mutableListOf() } += placed
                    taken.getOrPut(date) { mutableListOf() } += placed.span
                }
                count(part, 1)
                missing -= length
            }
            date = date.plus(DatePeriod(days = 1))
        }
    }

    /**
     * @param reserveUntil for the key of a limit with a time to plan in each period, the last day up to which that time is planned first
     */
    fun run(reserveUntil: Map<String, LocalDate>): Plan {
        // [impl->dsn~plan-limits~1]
        // The weeks before the months: what is planned for the minimum of a week counts for that of its month as well.
        val reservations = config.minimums.flatMap { limit ->
            val until = reserveUntil[limit.key] ?: return@flatMap emptyList()
            limit.min.keys.flatMap { period -> generateSequence(period.start(today), period::next).takeWhile { it <= until }.map { Triple(limit, period, it) } }
        }.sortedWith(compareBy({ it.second }, { it.third }))
        for ((limit, period, first) in reservations) {
            for (entry in dependencies.order) {
                val missing = limit.min.getValue(period) - used(limit, period, first)
                if (missing <= 0) break
                if (!limit.names(entry.task) || left.getValue(entry) == 0) continue
                val start = start(entry) ?: continue
                val until = minOf(period.end(first), reserveUntil.getValue(limit.key), config.barrierOf(entry.task, today))
                put(entry, missing, if (start.first < first) first to 0 else start, until)
            }
        }
        for (entry in dependencies.order) {
            val barrier = config.barrierOf(entry.task, today)
            if (entry.task.threshold.let { it != null && it > barrier } || dependencies.of[entry].orEmpty().any { it in later }) {
                later += entry
                continue
            }
            start(entry)?.let { put(entry, left.getValue(entry), it, barrier) }
            if (left.getValue(entry) > 0) {
                // ponytail: the times that a task got for the minimum of a week stay free if the task does not fit as a whole;
                // plan again without the task if that leaves too much free.
                blocks.remove(entry).orEmpty().forEach {
                    taken.getValue(it.date) -= it.span
                    if (!it.travel) count(it, -1)
                }
                unplaced += entry
            }
        }
        val planned = blocks.values.flatten()
        // What a schedule adds is shown as far as the tasks are planned, and for four weeks at least.
        val end = maxOf(planned.maxOfOrNull { it.date } ?: today, today.plus(DatePeriod(days = UPCOMING_DAYS)))
        return Plan((planned + upcoming.filter { it.date <= end }).sortedWith(compareBy<Block> { it.date }.thenBy { it.span.start }), unplaced, dependencies.problems)
    }
}

/**
 * Plans the open tasks: each gets the earliest free times of its time map, in the order of the task list,
 * so that a task with a higher priority is planned before the others. A task is planned after the tasks it waits for.
 * A task that would end after its due date in that order is planned first, the one due first before the others.
 * A task is planned in the green times of its time map; one that still ends late or does not fit takes the yellow times as well, and then the red ones.
 *
 * A task is not planned before its threshold date, and not behind its barrier: if its duration does not fit before, it is not planned at all.
 * A task whose threshold date lies behind its barrier is not due for planning: it is left out without being returned as not planned.
 * A task is cut into parts if a free time is too short for it or a limit of its project or context allows no more on a day or in a week, a month or a quarter.
 * A limit with a time for each week, month or quarter gets that time first, in the periods up to the day on which its tasks would be done without it.
 *
 * A task with a travel time gets that time before and after its block, and is not cut into parts.
 * A task with a time of the day is not moved: it takes that time, whatever the time maps and the calendars say, and the other tasks are planned around it.
 *
 * @param busy the times that are taken, by day
 * @param now the minutes of today that have passed
 * @param upcoming the tasks that schedules add on later days; those with a time of the day take that time
 */
// [impl->dsn~planner~1]
fun plan(
    entries: List<Entry>,
    config: PlanConfig,
    busy: Map<LocalDate, List<Span>>,
    today: LocalDate,
    now: Int,
    upcoming: List<Pair<LocalDate, Task>> = emptyList(),
): Plan {
    val open = entries.filterNot { it.task.completed }
    // [impl->dsn~deadline-first~1]
    var promoted = emptyList<Entry>()
    // [impl->dsn~time-map-colors~1]
    val paints = mutableMapOf<Entry, Paint>()
    while (true) {
        val plan = planInOrder(Dependencies(open, today, promoted), config, busy, today, now, upcoming, paints)
        val ending = open.filter { endsLate(it, plan) }
        val late = ending.filter { it.task.due != null && it !in promoted }
        // A task that ends late although it comes first takes the yellow times as well, and then the red ones.
        // ponytail: it then takes the earliest of all these times, not only as many worse ones as it needs; take them one day after another if that is too eager.
        val widened = (ending - late.toSet()).filter { (paints[it] ?: Paint.GREEN) != Paint.RED }
        if (late.isEmpty() && widened.isEmpty()) return named(plan, entries)
        widened.forEach { paints[it] = if (paints[it] == Paint.YELLOW) Paint.RED else Paint.YELLOW }
        // Of the tasks that would end after their due date, the one due first gets the first times: earliest deadline first.
        // ponytail: a promoted task gets the earliest times, not the latest that still keep its due date; plan backwards from the due date if that moves too much.
        promoted = (promoted + late).sortedWith(compareBy<Entry>({ it.task.due }, { it.task.by ?: (24 * 60) }).then(listOrder(today)))
    }
}

/** Whether the plan does not plan the task although it is due for planning, or ends it after its due date. */
private fun endsLate(entry: Entry, plan: Plan): Boolean {
    if (entry.task.at != null || entry.task.atEnd) return false
    if (entry in plan.unplaced) return true
    val due = entry.task.due ?: return false
    val last = plan.blocks.filter { it.entry == entry && !it.travel }.maxWithOrNull(compareBy({ it.date }, { it.span.end })) ?: return false
    return MOMENTS.compare(last.date to last.span.end, due to (entry.task.by ?: (24 * 60))) > 0
}

private fun planInOrder(
    dependencies: Dependencies,
    config: PlanConfig,
    busy: Map<LocalDate, List<Span>>,
    today: LocalDate,
    now: Int,
    upcoming: List<Pair<LocalDate, Task>>,
    paints: Map<Entry, Paint>,
): Plan {
    val fixed = fixedBlocks(dependencies.order, upcoming, today, now, config, busy)
    val plain = Planning(config, busy, today, now, dependencies, fixed, paints).run(emptyMap())
    val reserveUntil = config.minimums.mapNotNull { limit ->
        val days = plain.blocks.filter { limit.names(it.entry.task) }.map { it.date } +
            plain.unplaced.filter { limit.names(it.task) }.map { config.barrierOf(it.task, today) }
        days.maxOrNull()?.let { limit.key to it }
    }.toMap()
    return if (reserveUntil.isEmpty()) plain else Planning(config, busy, today, now, dependencies, fixed, paints).run(reserveUntil)
}

private fun named(plan: Plan, entries: List<Entry>): Plan {
    // [impl->dsn~plan-names~1]
    val names = CalendarTxt.names(entries)
    return plan.copy(blocks = plan.blocks.map { block -> names[block.entry]?.takeIf { it != CalendarTxt.text(block.entry.task) }?.let { block.copy(name = it) } ?: block })
}
