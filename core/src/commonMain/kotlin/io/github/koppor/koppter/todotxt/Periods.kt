package io.github.koppor.koppter.todotxt

import kotlinx.datetime.LocalDate

/**
 * Named spans of days, such as the lecture-free times of a semester, which a recurring task with `except:` leaves out.
 *
 * Each value lists days and spans separated by blanks: `2026-12-24..2027-01-06 2027-04-03 2027-01-16..`.
 * A span without its last day lasts forever, so that a series ends there.
 */
// [impl->dsn~recurrence-except~1]
class Periods(private val spans: Map<String, List<DaySpan>>) {
    /** One day or a span of days; [to] is `null` for a span without end. */
    data class DaySpan(val from: LocalDate, val to: LocalDate?) {
        operator fun contains(date: LocalDate) = date >= from && (to == null || date <= to)
    }

    /** The span of one of the named periods that holds the date; `null` if none does. */
    fun covering(names: List<String>, date: LocalDate): DaySpan? = names.firstNotNullOfOrNull { name -> spans[name]?.firstOrNull { date in it } }

    fun isDefined(name: String) = name in spans

    companion object {
        val NONE = Periods(emptyMap())

        /** The periods of the entries of the configuration; a token that is no date or span is left out, see [problems]. */
        fun of(entries: List<Pair<String, String>>): Periods = Periods(entries.associate { (name, value) -> name.trim() to tokens(value).mapNotNull(::span) })

        /** A message for each token of the entries that is no date or span. */
        fun problems(entries: List<Pair<String, String>>): List<String> = entries.flatMap { (name, value) ->
            tokens(value).filter { span(it) == null }.map { "period \"${name.trim()}\": \"$it\" is no date and no span like 2026-12-24..2027-01-06" }
        }

        private fun tokens(value: String) = value.split(Regex("\\s+")).filter(String::isNotEmpty)

        private fun span(token: String): DaySpan? {
            val from = token.substringBefore("..")
            val to = token.substringAfter("..", missingDelimiterValue = from)
            val start = Task.parseDate(from) ?: return null
            val end = if (to.isEmpty()) null else Task.parseDate(to) ?: return null
            return if (end != null && end < start) null else DaySpan(start, end)
        }
    }
}
