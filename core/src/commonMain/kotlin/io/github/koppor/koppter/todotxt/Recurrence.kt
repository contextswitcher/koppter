package io.github.koppor.koppter.todotxt

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

/**
 * The value of a `rec:` tag: an interval such as `1m`, `+2w` or, without amount, `w` for one week.
 *
 * A [strict] recurrence (leading `+`) counts from the previous due date, a plain one from the day of completion.
 */
// [impl->dsn~recurrence-syntax~1]
data class Recurrence(val amount: Int, val unit: Unit, val strict: Boolean = false) {
    enum class Unit(val letter: Char) { DAY('d'), BUSINESS_DAY('b'), WEEK('w'), MONTH('m'), YEAR('y') }

    fun next(from: LocalDate): LocalDate = step(from, amount, 1)

    /** The day one interval before [due]; a longer interval than [MAX_LOOK_BACK] units is cut, as this runs for every task shown and the file may hold any number. */
    // [impl->dsn~overview~1]
    fun previous(due: LocalDate): LocalDate = step(due, amount.coerceAtMost(MAX_LOOK_BACK), -1)

    private fun step(from: LocalDate, amount: Int, sign: Int): LocalDate = when (unit) {
        Unit.DAY -> from.plus(DatePeriod(days = sign * amount))
        Unit.WEEK -> from.plus(DatePeriod(days = sign * 7 * amount))
        Unit.MONTH -> from.plus(DatePeriod(months = sign * amount))
        Unit.YEAR -> from.plus(DatePeriod(years = sign * amount))
        Unit.BUSINESS_DAY -> {
            var date = from
            repeat(amount) {
                do date = date.plus(DatePeriod(days = sign)) while (date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY)
            }
            date
        }
    }

    override fun toString(): String = (if (strict) "+" else "") + amount + unit.letter

    companion object {
        private const val MAX_LOOK_BACK = 1000
        private val PATTERN = Regex("^(\\+?)(\\d*)([dbwmy])$")

        fun parse(text: String): Recurrence? {
            val match = PATTERN.matchEntire(text) ?: return null
            // Without an amount, the interval is one unit, as other todo.txt tools read it.
            val amount = if (match.groupValues[2].isEmpty()) 1 else match.groupValues[2].toIntOrNull()?.takeIf { it > 0 } ?: return null
            val unit = Unit.entries.first { it.letter == match.groupValues[3].single() }
            return Recurrence(amount, unit, strict = match.groupValues[1] == "+")
        }
    }
}
