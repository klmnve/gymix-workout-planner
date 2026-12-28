package kz.team.gymplanner.core

import org.junit.Assert.*
import org.junit.Test

class GymTest {
    @Test
    fun dayMarks() {
        assertEquals(DayMark.DONE, dayMark(true, false, false))
        assertEquals(DayMark.REST, dayMark(false, false, true))
        assertEquals(DayMark.PLANNED, dayMark(false, true, true))
        assertEquals(DayMark.EMPTY, dayMark(false, true, false))
    }

    @Test
    fun durationRounded() {
        assertEquals(25, estimateMinutes(4, 90))
        assertEquals(5, estimateMinutes(0, 90))
    }

    @Test
    fun restDependsOnGoal() {
        assertEquals(120, user("gain").restSeconds)
        assertEquals(45, user("lose").restSeconds)
    }

    private fun user(goal: String) = UserProfile("Айдос", goal, 170, 1, setOf(1), 420, "gym")
}
