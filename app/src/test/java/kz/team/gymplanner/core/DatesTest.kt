package kz.team.gymplanner.core

import java.time.LocalDate
import java.time.YearMonth
import java.util.Calendar
import org.junit.After
import org.junit.Assert.*
import org.junit.Test

class DatesTest {
    @After
    fun back() {
        lang = "kk"
    }

    @Test
    fun decemberStartsOnTuesday() {
        val g = monthGrid(YearMonth.of(2026, 12))
        assertEquals(listOf(0, 1, 2, 3, 4, 5, 6), g[0])
        assertEquals(listOf(28, 29, 30, 31, 0, 0, 0), g.last())
    }

    @Test fun leapFebruary() = assertEquals(29, monthGrid(YearMonth.of(2024, 2)).flatten().max())

    @Test
    fun fullWeeks() {
        for (y in 2000..2030) for (m in 1..12) {
            val g = monthGrid(YearMonth.of(y, m))
            assertTrue(g.all { it.size == 7 })
            assertEquals(
                (1..YearMonth.of(y, m).lengthOfMonth()).toList(),
                g.flatten().filter { it > 0 },
            )
        }
    }

    private fun at(day: Int, h: Int, m: Int = 0) =
        Calendar.getInstance().apply {
            clear()
            set(2026, Calendar.DECEMBER, day, h, m)
        }

    @Test
    fun weekStartsMonday() {
        assertEquals(6, isoDay(at(26, 12, 0)))
        assertEquals(7, isoDay(at(27, 12, 0)))
        assertEquals(1, isoDay(at(28, 12, 0)))
    }

    @Test
    fun weekStartsOnMonday() {
        assertEquals(at(21, 0), weekStart(at(26, 15)))
        assertEquals(at(21, 0), weekStart(at(27, 23)))
        assertEquals(at(28, 0), weekStart(at(28, 0)))
    }

    @Test
    fun weekRange() {
        lang = "ru"
        assertEquals("21 – 27 дек", weekText(LocalDate.of(2026, 12, 21)))
        assertEquals("28 дек – 3 янв", weekText(LocalDate.of(2026, 12, 28)))
    }

    @Test
    fun clockText() {
        assertEquals("0:55", clock(55))
        assertEquals("1:01:05", clock(3665))
    }
}
