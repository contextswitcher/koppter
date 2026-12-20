package io.github.koppor.koppter.todotxt

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.UtcOffset
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

/**
 * One task line of a todo.txt file.
 *
 * [body] is everything after the completion marker, priority and dates, kept verbatim.
 * Description, projects, contexts, hashtags and tags are views on it, so that a change of the
 * header (completing, setting the priority) leaves the user's wording untouched.
 */
// [impl->dsn~task-model~1]
data class Task(
    val completed: Boolean = false,
    val priority: Char? = null,
    val completionDate: LocalDate? = null,
    val creationDate: LocalDate? = null,
    val body: String,
) {
    private val tokens: List<String> get() = body.split(' ').filter { it.isNotEmpty() }

    /** Project names without the leading `+`, in order of appearance. */
    val projects: List<String> get() = tokens.filter(::isProject).map { it.substring(1) }.distinct()

    /** Context names without the leading `@`, in order of appearance. */
    val contexts: List<String> get() = tokens.filter(::isContext).map { it.substring(1) }.distinct()

    /**
     * Hashtag names without the leading `#`, in order of appearance.
     * A hashtag starts with a letter or a currency sign, so that a number such as `#123` stays a word of the description.
     */
    // [impl->dsn~hashtags~1]
    val hashtags: List<String> get() = tokens.filter(::isHashtag).map { it.substring(1) }.distinct()

    /** The `key:value` tags in order of appearance; a key may occur more than once. */
    val tags: List<Pair<String, String>>
        get() = tokens.filter(::isTag).map { it.substringBefore(':') to it.substringAfter(':') }

    /** The body without projects, contexts, hashtags and tags. */
    val description: String get() = tokens.filterNot(::isMetadata).joinToString(" ")

    /** The value of the first tag with the given key. */
    fun tag(key: String): String? = tags.firstOrNull { it.first == key }?.second

    /** Whether the task is open and its deadline has passed, or its due date if it has no deadline: the days between the two are a buffer. */
    // [impl->dsn~deadline~1]
    fun isOverdue(today: LocalDate): Boolean = !completed && (deadline ?: due).let { it != null && it < today }

    /**
     * Whether this task can step over the other one, its neighbor in the list.
     * Within a priority, the due date orders the tasks, so only a task with the same due date and time can be passed.
     * The overdue tasks stand before the others whatever their priority is, so no step leads across that border.
     */
    fun canStepOver(other: Task, today: LocalDate): Boolean = !completed && !other.completed && isOverdue(today) == other.isOverdue(today) &&
        (priority != other.priority || (due == other.due && by == other.by))

    /** The task with a date typed as words at the end of its text, such as `next week` or `by Wed`, replaced by tags: see [DatePhrase]. */
    fun withDates(today: LocalDate): Task = DatePhrase.apply(this, today)

    /** Replaces links that were copied from ContextSwitcher by `cs:` tags behind the other metadata. */
    // [impl->dsn~context-switcher-tag~1]
    fun withContextSwitcherTags(): Task {
        val ids = tokens.mapNotNull { CONTEXT_SWITCHER_LINK.matchEntire(it)?.groupValues?.get(1) }
        if (ids.isEmpty()) return this
        return copy(body = (tokens.filterNot(CONTEXT_SWITCHER_LINK::matches) + ids.map { "$CONTEXT_SWITCHER:$it" }).joinToString(" "))
    }

    /** Drops the address for the browser that OneNote copies together with its own link: both lead to the same page. */
    // [impl->dsn~onenote-tag~1]
    fun withoutOneNoteWebLinks(): Task =
        if (tag(ONENOTE) == null || tokens.none(ONENOTE_WEB_LINK::matches)) this else copy(body = tokens.filterNot(ONENOTE_WEB_LINK::matches).joinToString(" "))

    /** The day to have the task done by; a task without that tag is due on its deadline, and without that on its last day. */
    // [impl->dsn~deadline~1]
    // [impl->dsn~expiry~1]
    val due: LocalDate? get() = tag(DUE)?.let(::parseDate) ?: deadline ?: expires

    /**
     * Whether the user can tick the task off: not an open TODO of LaTeX, as the application does not change the document
     * and the TODO is done only when it is removed there. A completed one can be reopened.
     */
    // [impl->dsn~latex-todos~1]
    val completable: Boolean get() = completed || tag(LATEX) == null

    /** The last day on which the task is of use: an open task is removed from the file after it. */
    val expires: LocalDate? get() = tag(EXPIRES)?.let(::parseDate)

    /** The day that others set for the task, which the application does not move. */
    val deadline: LocalDate? get() = tag(DEADLINE)?.let(::parseDeadline)?.first

    /** The time of the deadline in minutes of the day, for a tag that states one, as `deadline:2026-11-30T12:00`. */
    // [impl->dsn~deadline~1]
    val deadlineTime: Int? get() = tag(DEADLINE)?.let(::parseDeadline)?.second

    /** The threshold date: the task is not relevant before it. */
    val threshold: LocalDate? get() = tag(THRESHOLD)?.let(::parseDate)

    val recurrence: Recurrence? get() = tag(RECURRENCE)?.let(Recurrence::parse)

    /** The names of the periods whose days the next occurrences leave out, from the tag `except:`, separated by commas. */
    val except: List<String> get() = tag(EXCEPT)?.split(',')?.map(String::trim)?.filter(String::isNotEmpty).orEmpty()

    /** The time the task is expected to take. */
    val duration: Duration? get() = tag(DURATION)?.let(::parseDuration)

    /** The time that was worked on the task so far; the plan gives the task what is left of its duration. */
    // [impl->dsn~time-spent~1]
    val spent: Duration? get() = tag(SPENT)?.let(::parseDuration)

    /** This task with [worked] added to the time spent on it. */
    fun withSpent(worked: Duration): Task = withTag(SPENT, durationText((spent ?: Duration.ZERO) + worked))

    /** When the work on the task was started, while its clock runs; `null` if it does not run. */
    // [impl->dsn~time-tracking~1]
    val started: LocalDateTime? get() = tag(STARTED)?.let { runCatching { LocalDateTime.parse(it) }.getOrNull() }

    /** This task with its clock running from [now]. */
    fun start(now: LocalDateTime): Task = withTag(STARTED, now.toString())

    /** The time since the start of the clock; zero if it does not run, or if [now] lies before the start, as after a change of the clock of the device. */
    fun runningFor(now: LocalDateTime): Duration = started?.let { between(it, now) } ?: Duration.ZERO

    /** This task with its clock stopped at [now] and the time since its start added to the time spent. */
    fun stop(now: LocalDateTime): Task = withSpent(runningFor(now)).withTag(STARTED, null)

    /** The stars that completing the task is worth to the member of a family who does it: one, unless the tag says otherwise. */
    // [impl->dsn~stars~1]
    val stars: Int get() = tag(STARS)?.toIntOrNull()?.takeIf { it >= 0 } ?: 1

    /** The minutes of the day at which the task takes place, for a task with a fixed time. */
    // [impl->dsn~fixed-time~1]
    val at: Int? get() = tag(AT)?.let(::parseTime)

    /** Whether the task takes the last free time of the green times of its time map on its day, as `at:end` states. */
    // [impl->dsn~end-of-day-time~1]
    val atEnd: Boolean get() = tag(AT) == END

    /** Whether the block of the task rings like an alarm clock on Android, as `alarm:on` states; any value counts, as a tag has one. */
    // [impl->dsn~task-alarm~1]
    val alarm: Boolean get() = tag(ALARM) != null

    /** The time of the day of the threshold date before which the task is not planned; ignored on other days and without a threshold date. */
    // [impl->dsn~not-before-time~1]
    val after: Int? get() = tag(AFTER)?.let(::parseTime)

    /** The times that the way to the task and the way back take. */
    // [impl->dsn~travel-time~1]
    val travel: Travel? get() = tag(TRAVEL)?.let(::parseTravel)

    /** The minutes of the due date by which the task is due, for a task that is due at a time of that day. */
    // [impl->dsn~due-time~1]
    // A task that is due on its deadline is due by the time of the deadline.
    val by: Int? get() = tag(BY)?.let(::parseTime) ?: deadlineTime.takeIf { tag(DUE) == null }

    // [impl->dsn~task-serializer~1]
    fun toLine(): String = buildString {
        if (completed) append("x ")
        if (priority != null) append('(').append(priority).append(") ")
        if (completionDate != null) append(completionDate).append(' ')
        if (creationDate != null) append(creationDate).append(' ')
        append(body)
    }

    /**
     * Marks the task as completed.
     * The priority moves to a `pri:` tag, as other todo.txt tools do, so that [reopen] restores it.
     */
    // [impl->dsn~completion-dates~1]
    fun complete(today: LocalDate, writeDate: Boolean): Task {
        if (completed) return this
        return copy(
            completed = true,
            priority = null,
            // A creation date without a completion date in front of it would be read as the completion date.
            completionDate = if (writeDate || creationDate != null) today else null,
            body = if (priority == null) body else "$body $PRIORITY:$priority",
        )
    }

    fun reopen(): Task {
        if (!completed) return this
        val kept = tag(PRIORITY)?.singleOrNull()?.takeIf { it in 'A'..'Z' }
        return copy(
            completed = false,
            priority = kept,
            completionDate = null,
            body = if (kept == null) body else tokens.filterNot { it == "$PRIORITY:$kept" }.joinToString(" "),
            // [impl->dsn~tasks-of-several-members~1]
            // Who did the task is said anew when it is completed again. Only then: removing a tag puts the line into the order of the edit dialog.
        ).let { if (it.tag(DONE_BY) == null) it else it.withTag(DONE_BY, null) }
    }

    /**
     * Replaces description and metadata.
     * The body is rebuilt in a fixed order: description, projects, contexts, hashtags, tags.
     */
    // [impl->dsn~canonical-order-on-edit~1]
    fun edit(
        description: String = this.description,
        priority: Char? = this.priority,
        projects: List<String> = this.projects,
        contexts: List<String> = this.contexts,
        tags: List<Pair<String, String>> = this.tags,
        hashtags: List<String> = this.hashtags,
    ): Task {
        if (description == this.description && priority == this.priority && projects == this.projects &&
            contexts == this.contexts && tags == this.tags && hashtags == this.hashtags
        ) {
            return this
        }
        val parts = buildList {
            add(description.trim().replace(WHITESPACE, " "))
            projects.distinct().forEach { add("+$it") }
            contexts.distinct().forEach { add("@$it") }
            hashtags.distinct().forEach { add("#$it") }
            tags.forEach { (key, value) -> add("$key:$value") }
        }
        return copy(priority = priority, body = parts.filter { it.isNotEmpty() }.joinToString(" "))
    }

    /**
     * Sets the tag; `null` or blank removes it.
     * An existing tag keeps its position, so that setting a tag to the value it has changes nothing.
     */
    fun withTag(key: String, value: String?): Task {
        val index = tags.indexOfFirst { it.first == key }
        val others = tags.filterIndexed { i, tag -> tag.first != key || i == index }
        return edit(
            tags = when {
                value.isNullOrBlank() -> others.filterNot { it.first == key }
                index < 0 -> others + (key to value)
                else -> others.map { if (it.first == key) key to value else it }
            },
        )
    }

    /**
     * The next occurrence of a recurring task, to be added when this one is completed; `null` without a `rec:` tag.
     *
     * A strict recurrence counts from the due date (or, without one, the threshold date) of this task,
     * a plain one from [today]. The distance between threshold and due date is kept.
     * A task without either date gets a due date, as the recurrence would otherwise be invisible.
     * A day in one of the [periods] that `except:` names is passed over; in a period without end, the series ends with `null`.
     */
    // [impl->dsn~recurrence-on-completion~1]
    fun nextOccurrence(today: LocalDate, periods: Periods = Periods.NONE): Task? {
        val recurrence = recurrence ?: return null
        val due = due
        val threshold = threshold
        val from = if (recurrence.strict) due ?: threshold ?: today else today
        var next = recurrence.next(from)
        // [impl->dsn~recurrence-except~1]
        while (true) {
            val span = periods.covering(except, next) ?: break
            val last = span.to ?: return null
            while (next <= last) next = recurrence.next(next)
        }
        // The next occurrence starts anew: nothing was worked on it.
        // [impl->dsn~not-before-time~1]
        val open = (if (completed) reopen() else this).withTag(SPENT, null).withTag(STARTED, null).withTag(AFTER, null)
        return when {
            due != null && threshold != null ->
                open.withTag(DUE, next.toString()).withTag(THRESHOLD, next.minus(threshold.daysUntil(due), DateTimeUnit.DAY).toString())
            due == null && threshold != null -> open.withTag(THRESHOLD, next.toString())
            else -> open.withTag(DUE, next.toString())
        }.let { moved ->
            // [impl->dsn~deadline~1]
            // The deadline keeps its distance to the due date; where it was the due date itself, it stays that.
            val deadline = deadline ?: return@let moved
            // The day as it is written moves, as with an offset it can be another one than the day in the zone of the device.
            val written = tag(DEADLINE)!!
            val day = parseDate(written.substringBefore('T'))!!.plus(due!!.daysUntil(next), DateTimeUnit.DAY)
            moved.withTag(DEADLINE, day.toString() + written.substringAfter('T', "").let { if (it.isEmpty()) "" else "T$it" })
                .withTag(DUE, if (tag(DUE) == null) null else moved.tag(DUE))
        }.let { moved ->
            // [impl->dsn~expiry~1]
            // The last day keeps its distance to the due date, as the deadline does.
            val expires = expires ?: return@let moved
            moved.withTag(EXPIRES, expires.plus(due!!.daysUntil(next), DateTimeUnit.DAY).toString())
                .withTag(DUE, if (tag(DUE) == null && tag(DEADLINE) == null) null else moved.tag(DUE))
        }.copy(creationDate = null, completionDate = null)
    }

    /** The task as it is added to the file: with today as creation date if dates are written. */
    // [impl->dsn~creation-date~1]
    fun created(today: LocalDate, writeDate: Boolean): Task =
        if (writeDate && creationDate == null && !completed) copy(creationDate = today) else this

    companion object {
        const val DUE = "due"
        const val DEADLINE = "deadline"
        const val EXPIRES = "exp"
        const val THRESHOLD = "t"
        const val RECURRENCE = "rec"
        const val PRIORITY = "pri"
        const val NOTE = "note"
        const val CONTEXT_SWITCHER = "cs"
        const val OUTLOOK = "ol"

        /** The link of OneNote without its scheme `onenote:`, so that a pasted link is the tag as it stands. */
        const val ONENOTE = "onenote"
        const val LATEX = "tex"
        const val DURATION = "dur"
        const val AT = "at"

        /** The value of [AT] for the end of the green times of the time map. */
        const val END = "end"
        const val AFTER = "after"
        const val ALARM = "alarm"
        const val BY = "dueby"
        const val TRAVEL = "tt"
        const val MAP = "map"
        const val SPENT = "spent"
        const val STARTED = "started"
        const val STARS = "stars"

        /** The member of a family who completed a task of several members. */
        const val DONE_BY = "doneby"
        const val EXCEPT = "except"

        /** As topydo writes dependencies: a task with [ID] waits for the tasks whose [PARENT] has the same value. */
        const val ID = "id"
        const val PARENT = "p"

        private val TIME = Regex("^([01]?\\d|2[0-3]):([0-5]\\d)$")

        /** Reads a time of the day such as `9:30` or `12:00` as the minutes since midnight; `null` if the text is none. */
        fun parseTime(text: String): Int? = TIME.matchEntire(text)?.destructured?.let { (hours, minutes) -> hours.toInt() * 60 + minutes.toInt() }

        /** The whole minutes from [from] to [to]; zero if [to] lies before [from], as after a change of the clock of the device. */
        fun between(from: LocalDateTime, to: LocalDateTime): Duration =
            maxOf(0, from.date.daysUntil(to.date) * 24 * 60 + (to.hour * 60 + to.minute) - (from.hour * 60 + from.minute)).minutes

        /**
         * Reads a travel time: `30m` for the way there and the way back, `1h30m/0` or `0/1h30m` for ways of their own;
         * `null` if the text is none or both ways are zero.
         */
        // [impl->dsn~travel-time~1]
        fun parseTravel(text: String): Travel? {
            val ways = text.split('/').takeIf { it.size <= 2 }?.map { if (it == "0") Duration.ZERO else parseDuration(it) ?: return null } ?: return null
            return Travel(ways.first(), ways.last()).takeIf { it.there.isPositive() || it.back.isPositive() }
        }

        /** Reads a duration such as `45m`, `2h` or `1h30m`; `null` if the text is none or not positive. */
        // [impl->dsn~duration~1]
        fun parseDuration(text: String): Duration? = Duration.parseOrNull(text)?.takeIf { it.isPositive() && it.isFinite() }

        /** Writes a duration as [parseDuration] reads it, in hours and minutes: `1h30m`; empty for less than a minute. */
        fun durationText(duration: Duration): String =
            duration.inWholeMinutes.let { (if (it >= 60) "${it / 60}h" else "") + (if (it % 60 > 0) "${it % 60}m" else "") }

        /**
         * The link that makes ContextSwitcher switch to the task that a tag `cs:` names.
         * The tag holds the id as a link of ContextSwitcher has it, so the link needs no encoding.
         */
        // [impl->dsn~context-switcher-tag~1]
        fun contextSwitcherLink(id: String) = "contextswitcher://switch/$id"

        /** The value of the tag `cs:` for what the user entered: the id itself or a link of ContextSwitcher. */
        // [impl->dsn~context-switcher-tag~1]
        fun contextSwitcherId(input: String): String =
            input.trim().let { CONTEXT_SWITCHER_LINK.matchEntire(it)?.groupValues?.get(1) ?: it }.replace(WHITESPACE, "%20")

        /** The name of the page that a link of OneNote leads to, as its fragment has it; `null` for a link without one. */
        // [impl->dsn~onenote-tag~1]
        fun oneNotePage(link: String): String? = link.substringAfter('#', "").substringBefore('&').ifEmpty { null }
            ?.let { name -> PERCENT_ENCODED.replace(name) { run -> run.value.split('%').drop(1).map { it.toInt(16).toByte() }.toByteArray().decodeToString() } }

        // A run of bytes is decoded at once: a letter such as ä takes two bytes in UTF-8.
        private val PERCENT_ENCODED = Regex("(%[0-9A-Fa-f]{2})+")
        private val ONENOTE_WEB_LINK = Regex("^https://onedrive\\.live\\.com/view\\.aspx\\?\\S*wd=target.*$")

        private val CONTEXT_SWITCHER_LINK = Regex("^contextswitcher://(?:task|switch)/(.+)$")

        private val WHITESPACE = Regex("\\s+")
        private val PRIORITY_PREFIX = Regex("^\\(([A-Z])\\) ")
        private val DATE_PREFIX = Regex("^(\\d{4}-\\d{2}-\\d{2}) ")
        private val TAG = Regex("^[^:\\s]+:[^:\\s/\\\\][^\\s]*$")

        // [impl->dsn~task-parser~1]
        fun parse(line: String): Task {
            var rest = line.trim()
            val completed = rest.startsWith("x ")
            if (completed) rest = rest.substring(2).trimStart()

            var priority: Char? = null
            PRIORITY_PREFIX.find(rest)?.let {
                priority = it.groupValues[1].single()
                rest = rest.substring(it.value.length).trimStart()
            }

            val dates = mutableListOf<LocalDate>()
            while (dates.size < (if (completed) 2 else 1)) {
                val match = DATE_PREFIX.find(rest) ?: break
                val date = parseDate(match.groupValues[1]) ?: break
                dates += date
                rest = rest.substring(match.value.length).trimStart()
            }

            return Task(
                completed = completed,
                priority = priority,
                completionDate = if (completed) dates.getOrNull(0) else null,
                creationDate = if (completed) dates.getOrNull(1) else dates.getOrNull(0),
                body = rest,
            )
        }

        // Hours, minutes, seconds that are not used, and the offset from UTC, as ISO 8601 and RFC 3339 write them.
        private val DEADLINE_TIME = Regex("^([01]?\\d|2[0-3]):([0-5]\\d)(?::[0-5]\\d)?(Z|[+-](?:[01]\\d|2[0-3]):[0-5]\\d)?$")

        /**
         * The day of a deadline, and its time in minutes of the day if the text states one: `2026-11-30` or `2026-11-30T12:00`.
         * A time with an offset from UTC, as `2026-11-30T23:59-12:00`, is given as the day and the time of the zone.
         */
        // ponytail: the zone of the device is read here, not passed in as today is; pass it down from the callers if tasks are ever read for another place.
        // [impl->dsn~deadline~1]
        fun parseDeadline(text: String, zone: TimeZone = TimeZone.currentSystemDefault()): Pair<LocalDate, Int?>? {
            val date = parseDate(text.substringBefore('T')) ?: return null
            if ('T' !in text) return date to null
            val (hours, minutes, offset) = DEADLINE_TIME.matchEntire(text.substringAfter('T'))?.destructured ?: return null
            val written = LocalDateTime(date, LocalTime(hours.toInt(), minutes.toInt()))
            val local = if (offset.isEmpty()) written else written.toInstant(UtcOffset.parse(offset)).toLocalDateTime(zone)
            return local.date to local.hour * 60 + local.minute
        }

        /** The day and the time of a deadline with an offset from UTC as they are in the zone; `null` for a deadline without offset, which is written as it counts. */
        // [impl->dsn~deadline~1]
        fun localDeadline(text: String, zone: TimeZone = TimeZone.currentSystemDefault()): String? {
            if (text.substringAfter('T', "").none { it == 'Z' || it == '+' || it == '-' }) return null
            val (date, minutes) = parseDeadline(text, zone) ?: return null
            return "$date ${(minutes!! / 60).toString().padStart(2, '0')}:${(minutes % 60).toString().padStart(2, '0')}"
        }

        /**
         * A start date written as its distance before [due], such as `7d` or `1w`; `null` for another text.
         * The file keeps the date: other todo.txt tools read only a date in `t:`.
         */
        // [impl->dsn~start-before-due~1]
        fun startBefore(text: String, due: LocalDate): LocalDate? {
            val match = DAYS_BEFORE.matchEntire(text) ?: return null
            val days = match.groupValues[1].toIntOrNull() ?: return null
            return due.minus(if (match.groupValues[2] == "w") 7 * days else days, DateTimeUnit.DAY)
        }

        private val DAYS_BEFORE = Regex("^(\\d{1,4})([dw])$")

        fun parseDate(text: String): LocalDate? = try {
            LocalDate.parse(text)
        } catch (_: IllegalArgumentException) {
            null
        }

        private fun isProject(token: String) = token.length > 1 && token.startsWith('+')
        private fun isContext(token: String) = token.length > 1 && token.startsWith('@')
        private fun isHashtag(token: String) = token.startsWith('#') && isHashtagName(token.substring(1))

        /** Whether a hashtag can have that name: `money` and `$$$` can, `123` cannot. */
        // [impl->dsn~hashtags~1]
        fun isHashtagName(name: String) = name.isNotEmpty() && (name[0].isLetter() || name[0].category == CharCategory.CURRENCY_SYMBOL)

        // "http://example.org" and "12:30" are words, not tags.
        private fun isTag(token: String) = TAG.matches(token) && !token.first().isDigit()
        private fun isMetadata(token: String) = isProject(token) || isContext(token) || isHashtag(token) || isTag(token)
    }
}

/** The times that the way to a task and the way back from it take. */
data class Travel(val there: Duration, val back: Duration)
