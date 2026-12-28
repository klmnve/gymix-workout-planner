package kz.team.gymplanner.core

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class SpanTest {
    // 27.12.2026 - жексенбі
    private val today = LocalDate.of(2026, 12, 27)

    private fun day(d: Int) = LocalDate.of(2026, 12, d)

    @Test
    fun statBars() {
        assertEquals(7, Span.WEEK.bars(day(21)).size)
        assertEquals(31, Span.MONTH.bars(day(1)).size)
        assertEquals(LocalDate.of(2026, 3, 1), Span.YEAR.bars(LocalDate.of(2026, 1, 1))[2])
    }

    @Test
    fun statStarts() {
        assertEquals(today, Span.DAY.start(today))
        assertEquals(day(21), Span.WEEK.start(today))
        assertEquals(day(1), Span.MONTH.start(today))
        assertEquals(LocalDate.of(2026, 1, 1), Span.YEAR.start(today))
    }

    @Test
    fun runningPeriodComparedFairly() {
        assertEquals(
            LocalDate.of(2026, 11, 1) to LocalDate.of(2026, 11, 28),
            Span.MONTH.before(day(1), today),
        ) // 1-27 желтоқсан мен 1-27 қараша
        assertEquals(
            day(7) to day(14),
            Span.WEEK.before(day(14), today),
        ) // біткен апта толық салыстырылады
        assertEquals(
            LocalDate.of(2026, 2, 1) to LocalDate.of(2026, 3, 1),
            Span.MONTH.before(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 30)),
        )
    }
}
