package kz.team.gymplanner.plan

import java.time.LocalDate
import java.util.Calendar
import kz.team.gymplanner.core.*
import org.junit.Assert.*
import org.junit.Test

class NextWorkoutTest {
    // 26.12.2026 - сенбі
    private fun at(day: Int, h: Int, m: Int = 0) =
        Calendar.getInstance().apply {
            clear()
            set(2026, Calendar.DECEMBER, day, h, m)
        }

    private fun hours(from: Calendar, to: Calendar?) =
        (to!!.timeInMillis - from.timeInMillis) / 3_600_000

    @Test
    fun todayIfTimeAhead() =
        assertEquals(2, hours(at(26, 16), nextWorkout(at(26, 16), setOf(6), 1080, false)))

    @Test
    fun skipsTodayWhenDone() =
        assertEquals(7 * 24 + 2, hours(at(26, 16), nextWorkout(at(26, 16), setOf(6), 1080, true)))

    @Test
    fun passedTimeGoesToNextDay() =
        assertEquals(1, isoDay(nextWorkout(at(26, 19), setOf(1, 6), 1080, false)!!))

    @Test fun noDaysNoWorkout() = assertNull(nextWorkout(at(26, 19), emptySet(), 1080, false))

    @Test
    fun anyTimeStillToday() =
        assertEquals(6, isoDay(nextWorkout(at(26, 22), setOf(6), null, false)!!))

    @Test
    fun onceDayCounts() {
        val d = LocalDate.of(2026, 12, 29)
        assertEquals(d, dateOf(nextWorkout(at(26, 19), emptySet(), 1080, false, setOf(d))!!))
        assertEquals(
            LocalDate.of(2026, 12, 28),
            dateOf(nextWorkout(at(26, 19), setOf(1), 1080, false, setOf(d))!!),
        )
    }
}
