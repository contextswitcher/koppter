package io.github.koppor.koppter.caldav

import io.github.koppor.koppter.plan.Block
import io.github.koppor.koppter.plan.Ics
import io.github.koppor.koppter.plan.dateTime
import io.github.koppor.koppter.plan.unfolded
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

/** A calendar of a CalDAV server: whether its events are [busy] times for planning, and whether it takes the [plan]. */
data class CalDavCalendar(val url: String, val name: String, val busy: Boolean = false, val plan: Boolean = false)

/** The account on a CalDAV server and what each of its calendars is used for. */
// ponytail: one account; a list of them when somebody plans around calendars of two servers.
data class CalDavSetup(val server: String = "", val user: String = "", val password: String = "", val calendars: List<CalDavCalendar> = emptyList()) {
    /** The calendar that takes the plan; `null` if none does. */
    val planCalendar: CalDavCalendar? get() = calendars.firstOrNull { it.plan }

    /** Without the password, so that no log and no message can contain it. */
    override fun toString(): String = "CalDavSetup($server, $user, ${calendars.size} calendars)"
}

/** Reads and writes the calendars of a CalDAV server. The functions block while the server answers, and throw with a message for the user. */
interface CalDavBridge {
    /** The calendars of the account that hold events, without a use. */
    fun calendars(setup: CalDavSetup): List<CalDavCalendar>

    /** The events of the calendar from the day [from] on, repeating ones with their rule, as one text of iCalendar. */
    fun events(setup: CalDavSetup, url: String, from: LocalDate): String

    /** Makes the blocks of koppter that start in the window those given, and leaves every other event alone; returns what changed, for the user. */
    fun syncBlocks(setup: CalDavSetup, url: String, window: ClosedRange<LocalDateTime>, blocks: List<CalDavBlock>): String

    /** The number of the blocks of koppter in the calendar. */
    fun countBlocks(setup: CalDavSetup, url: String): Int

    /** Deletes all blocks of koppter in the calendar, and nothing else; returns their number. */
    fun clearBlocks(setup: CalDavSetup, url: String): Int
}

/** A block of the plan as an event; [uid] marks it as one of koppter. */
data class CalDavBlock(val uid: String, val start: LocalDateTime, val end: LocalDateTime, val text: String = "")

// [impl->dsn~caldav-blocks~1]
object CalDav {
    /** For how many weeks from today the plan is written. */
    // ponytail: fixed at the default of Outlook; a setting when somebody asks for another span.
    const val WEEKS = 3

    /** The blocks of the plan that start in the window. */
    fun blocks(plan: List<Block>, window: ClosedRange<LocalDateTime>): List<CalDavBlock> =
        plan.map { CalDavBlock(Ics.uid(it), at(it.date, it.span.start), at(it.date, it.span.end), it.text) }
            .filter { it.start >= window.start && it.start < window.endInclusive }

    /**
     * The block that a resource of a calendar holds, without its text; `null` for an event that koppter did not write.
     * A resource is one of koppter only if each event in it has a UID of koppter.
     */
    fun blockOf(ics: String, zone: TimeZone): CalDavBlock? {
        // The parts before the event define its time zone, whose DTSTART is another one.
        val lines = unfolded(ics).dropWhile { it != "BEGIN:VEVENT" }
        val uids = lines.filter { it.startsWith("UID:") }.map { it.substringAfter(':').trim() }
        if (uids.isEmpty() || uids.size != lines.count { it == "BEGIN:VEVENT" } || !uids.all { it.endsWith(Ics.UID_SUFFIX) }) return null
        fun time(name: String) = lines.firstOrNull { it.startsWith("$name:") || it.startsWith("$name;") }
            ?.let { dateTime(it.substringBefore(':').substringAfter(';', ""), it.substringAfter(':'), zone) }
        val start = time("DTSTART") ?: return null
        return CalDavBlock(uids.first(), start, time("DTEND") ?: start)
    }

    /**
     * The block as a resource of a calendar. Its times are in UTC, as a server and the other devices do not know the zone of this one.
     * It is tentative as in Outlook, and confidential: who sees the calendar shared sees the time as taken, not the task.
     */
    fun resource(block: CalDavBlock, now: String, zone: TimeZone): String = "BEGIN:VCALENDAR\r\nVERSION:2.0\r\nPRODID:-//koppter//plan//EN\r\n" +
        Ics.event(block.uid, now, utc(block.start, zone), utc(block.end, zone), block.text, "CLASS:CONFIDENTIAL") + "END:VCALENDAR\r\n"

    /** The time as iCalendar writes it in UTC, such as `20261230T080000Z`. */
    fun utc(time: LocalDateTime, zone: TimeZone): String =
        time.toInstant(zone).toLocalDateTime(TimeZone.UTC).let { "${it.date.toString().replace("-", "")}T${two(it.hour)}${two(it.minute)}${two(it.second)}Z" }

    private fun two(number: Int) = number.toString().padStart(2, '0')

    private fun at(date: LocalDate, minute: Int): LocalDateTime =
        if (minute >= 24 * 60) LocalDateTime(date.plus(DatePeriod(days = 1)), LocalTime(0, 0)) else LocalDateTime(date, LocalTime(minute / 60, minute % 60))
}
