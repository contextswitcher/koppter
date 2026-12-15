package io.github.koppor.koppter.todotxt

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

// [utest->dsn~expiry~1]
class ExpiryTest {
    private val today = LocalDate(2026, 11, 26)

    private fun file(vararg lines: String) = TodoFile(lines.toList())

    @Test
    fun anOpenTaskIsRemovedAfterItsLastDay() {
        val expired = expire(file("(A) Put out the bins @home exp:2026-11-25", "", "Water the plants"), today)!!
        assertEquals(listOf("", "Water the plants"), expired.file.lines)
        assertEquals(listOf("Put out the bins"), expired.removed.map { it.description })
    }

    @Test
    fun aTaskStaysOnItsLastDay() {
        assertNull(expire(file("Put out the bins exp:2026-11-26"), today))
    }

    @Test
    fun completedTasksAndTasksWithoutTheTagStay() {
        assertNull(expire(file("x 2026-11-24 Put out the bins exp:2026-11-25", "Water the plants due:2026-11-01"), today))
    }

    @Test
    fun tasksOfOutlookAndLatexStay() {
        assertNull(expire(file("Answer the mail #outlook ol:AAAA exp:2026-11-01", "Fix the figure #latex tex:1x2 exp:2026-11-01"), today))
    }

    @Test
    fun aTaskWithoutDueDateIsDueOnItsLastDay() {
        assertEquals(LocalDate(2026, 11, 25), Task.parse("Put out the bins exp:2026-11-25").due)
        assertEquals(LocalDate(2026, 11, 24), Task.parse("Put out the bins due:2026-11-24 exp:2026-11-25").due)
    }

    private fun expiredLine(line: String) = expire(file("Buy milk", line, "Water the plants"), today)!!.also {
        assertEquals(emptyList(), it.removed)
        assertEquals(1, it.skipped.size)
        assertEquals(listOf("Buy milk", "Water the plants"), it.file.lines.filterIndexed { index, _ -> index != 1 })
    }.file.lines[1]

    // [utest->dsn~expired-occurrence~1]
    @Test
    fun anExpiredRecurringTaskIsReplacedByItsNextOccurrence() {
        assertEquals(
            "(D) Prepare the lecture +PROG1 due:2026-12-02 exp:2026-12-02 rec:+1w dur:4h",
            expiredLine("(D) 2026-11-18 Prepare the lecture +PROG1 due:2026-11-25 exp:2026-11-25 rec:+1w dur:4h"),
        )
        assertEquals("Sweep the floor exp:2026-12-03 rec:1w", expiredLine("Sweep the floor exp:2026-11-20 rec:1w"))
    }

    // [utest->dsn~expired-occurrence~1]
    @Test
    fun occurrencesThatHaveExpiredAsWellAreLeftOut() {
        // 2026-11-26 is the last day of an occurrence, which is still of use.
        assertEquals("Prepare the lecture due:2026-11-25 exp:2026-11-26 rec:+1w", expiredLine("Prepare the lecture due:2026-11-04 exp:2026-11-05 rec:+1w"))
        assertEquals("Prepare the lecture due:2026-12-01 exp:2026-12-01 rec:+1w", expiredLine("Prepare the lecture due:2026-11-03 exp:2026-11-03 rec:+1w"))
    }

    // [utest->dsn~expired-occurrence~1]
    @Test
    fun aLastDayLongBeforeTheDueDateDoesNotLoop() {
        assertEquals("Sweep the floor due:2026-11-27 exp:2026-11-17 rec:1d", expiredLine("Sweep the floor due:2026-11-20 exp:2026-11-10 rec:1d"))
    }

    @Test
    fun theNextOccurrenceMovesTheLastDayAsFarAsTheDueDate() {
        val next = Task.parse("Put out the bins exp:2026-11-25 rec:+2w").nextOccurrence(today)!!
        assertEquals("Put out the bins exp:2026-12-09 rec:+2w", next.toLine())
        val withDue = Task.parse("Put out the bins due:2026-11-24 exp:2026-11-25 rec:+2w").nextOccurrence(today)!!
        assertEquals("Put out the bins due:2026-12-08 exp:2026-12-09 rec:+2w", withDue.toLine())
    }
}
