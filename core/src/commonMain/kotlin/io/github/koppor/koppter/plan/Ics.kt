package io.github.koppor.koppter.plan

import kotlinx.datetime.LocalDate

/**
 * The plan as an iCalendar file, for calendar programs that import one.
 *
 * The blocks are tentative, and their times are local without a time zone: the calendar that imports them shows them at these times.
 */
// [impl->dsn~ics-export~1]
object Ics {
    const val NAME = "calendar.ics"

    /** The end of the UID of each block, by which koppter knows its own events. */
    const val UID_SUFFIX = "@koppter"

    fun write(blocks: List<Block>, today: LocalDate): String {
        val stamp = "${today.toString().replace("-", "")}T000000Z"
        return "BEGIN:VCALENDAR\r\nVERSION:2.0\r\nPRODID:-//koppter//plan//EN\r\n" + blocks.joinToString("") { block ->
            val day = block.date.toString().replace("-", "")
            event(uid(block), stamp, "${day}T${time(block.span.start)}", "${day}T${time(block.span.end)}", block.text)
        } + "END:VCALENDAR\r\n"
    }

    /** An event with its times as iCalendar writes them, and the lines of [more]. */
    fun event(uid: String, stamp: String, start: String, end: String, text: String, vararg more: String): String = listOf(
        "BEGIN:VEVENT",
        // The same block has the same id in every export, so that a calendar that knows the id replaces the event.
        "UID:$uid",
        "DTSTAMP:$stamp",
        "DTSTART:$start",
        "DTEND:$end",
        "SUMMARY:" + text.replace(Regex("[\\\\;,]")) { "\\" + it.value },
        "STATUS:TENTATIVE",
        "X-MICROSOFT-CDO-BUSYSTATUS:TENTATIVE",
        *more,
        "END:VEVENT",
        // A line has at most 75 octets; longer ones continue on the next line after a blank.
        // ponytail: cut by characters with a margin for characters of several octets, not by octets.
    ).joinToString("") { it.chunked(60).joinToString("\r\n ") + "\r\n" }

    /** The id of a block, derived from its day, start and text, so that the same plan gives the same ids. */
    fun id(block: Block): String = "${block.date.toString().replace("-", "")}-${block.span.start}-${block.text.hashCode().toUInt().toString(16)}"

    fun uid(block: Block): String = id(block) + UID_SUFFIX

    private fun time(minutes: Int) = "${(minutes / 60).toString().padStart(2, '0')}${(minutes % 60).toString().padStart(2, '0')}00"
}
