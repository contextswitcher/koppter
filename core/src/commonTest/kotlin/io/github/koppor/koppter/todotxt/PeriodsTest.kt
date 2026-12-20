package io.github.koppor.koppter.todotxt

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

// [utest->dsn~recurrence-except~1]
class PeriodsTest {
    private val today = LocalDate(2026, 12, 21)
    private val periods = Periods.of(listOf("lecture-free" to "2026-12-24..2027-01-06 2027-01-16..", "holiday" to "2027-01-11"))

    private fun next(line: String) = Task.parse(line).nextOccurrence(today, periods)?.toLine()

    @Test
    fun theNextOccurrenceLeavesOutTheDaysOfThePeriod() {
        assertEquals("Prepare the lecture due:2027-01-07 exp:2027-01-07 rec:+1w except:lecture-free", next("Prepare the lecture due:2026-12-17 exp:2026-12-17 rec:+1w except:lecture-free"))
        assertEquals("Prepare the lecture due:2026-12-23 rec:+1w except:lecture-free", next("Prepare the lecture due:2026-12-16 rec:+1w except:lecture-free"))
        // A plain recurrence counts from today, and from there over the period.
        assertEquals("Sweep the floor due:2027-01-11 rec:1w except:lecture-free", next("Sweep the floor due:2026-12-20 rec:1w except:lecture-free"))
    }

    @Test
    fun aPeriodWithoutEndEndsTheSeries() {
        assertNull(next("Prepare the lecture due:2027-01-14 rec:+1w except:lecture-free"))
    }

    @Test
    fun severalPeriodsAreSeparatedByCommas() {
        assertEquals("Prepare the lecture due:2027-01-12 rec:+1d except:lecture-free,holiday", next("Prepare the lecture due:2027-01-10 rec:+1d except:lecture-free,holiday"))
    }

    @Test
    fun withoutTheTagOrAnUnknownNameNothingIsLeftOut() {
        assertEquals("Prepare the lecture due:2026-12-24 rec:+1w", next("Prepare the lecture due:2026-12-17 rec:+1w"))
        assertEquals("Prepare the lecture due:2026-12-24 rec:+1w except:vacation", next("Prepare the lecture due:2026-12-17 rec:+1w except:vacation"))
    }

    @Test
    fun anExpiredTaskWhoseSeriesEndsIsRemoved() {
        val expired = expire(TodoFile(listOf("Prepare the lecture due:2026-12-17 exp:2026-12-17 rec:+1w except:lecture-free")), LocalDate(2027, 1, 20), periods)!!
        assertEquals(emptyList(), expired.file.lines)
        assertEquals(listOf("Prepare the lecture"), expired.removed.map { it.description })
    }

    @Test
    fun aTokenThatIsNoDateIsAProblem() {
        assertEquals(
            listOf("period \"lecture-free\": \"2027-01-06..2026-12-24\" is no date and no span like 2026-12-24..2027-01-06", "period \"lecture-free\": \"christmas\" is no date and no span like 2026-12-24..2027-01-06"),
            Periods.problems(listOf("lecture-free" to "2027-01-06..2026-12-24 christmas 2027-01-16..")),
        )
    }
}
