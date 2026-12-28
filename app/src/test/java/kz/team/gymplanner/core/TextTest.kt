package kz.team.gymplanner.core

import org.junit.After
import org.junit.Assert.*
import org.junit.Test

class TextTest {
    @After
    fun back() {
        lang = "kk"
    }

    @Test
    fun russianCount() {
        lang = "ru"
        assertEquals(
            listOf(
                "1 тренировка",
                "3 тренировки",
                "11 тренировок",
                "21 тренировка",
                "25 тренировок",
            ),
            listOf(1, 3, 11, 21, 25).map(::workouts),
        )
    }

    @Test
    fun kgWithoutZero() {
        assertEquals("5", trimKg(5.0))
        assertEquals("62.5", trimKg(62.5))
    }

    @Test
    fun volumeCountsDoneOnly() =
        assertEquals(
            600.0,
            volume(
                listOf(
                    WorkoutSet(
                        sessionId = 1,
                        exerciseId = 1,
                        weightKg = 60.0,
                        reps = 10,
                        isDone = true,
                    ),
                    WorkoutSet(sessionId = 1, exerciseId = 1, weightKg = 60.0, reps = 10),
                )
            ),
            0.001,
        )

    @Test fun movesUp() = assertEquals(listOf(2, 1, 3), swapUp(listOf(1, 2, 3), 1))

    @Test fun firstStays() = assertEquals(listOf(1, 2), swapUp(listOf(1, 2), 0))

    @Test fun badIndexIgnored() = assertEquals(listOf(1), swapUp(listOf(1), 5))
}
