package kz.team.gymplanner.workout

import kz.team.gymplanner.core.*
import org.junit.Assert.*
import org.junit.Test

class WorkoutLogicTest {
    private fun set(
        kg: Double,
        reps: Int,
        done: Boolean = true,
        group: Int? = null,
        exercise: Int = 7,
    ) =
        WorkoutSet(
            sessionId = 1,
            exerciseId = exercise,
            weightKg = kg,
            reps = reps,
            isDone = done,
            supersetGroup = group,
        )

    private fun info(exercise: Int, position: Int = 0) = SessionExercise(1, exercise, position, 90)

    private fun item(exercise: Int, group: Int? = null) =
        WorkoutItem(
            info(exercise),
            listOf(set(10.0, 10, group = group, exercise = exercise)),
            emptyList(),
        )

    @Test
    fun newSetCopiesLastOne() {
        val n = nextSet(1, 7, listOf(set(40.0, 12), set(50.0, 8, group = 2)), listOf(set(30.0, 5)))
        assertEquals(50.0, n.weightKg, 0.0)
        assertEquals(8, n.reps)
        assertFalse(n.isDone)
        assertEquals(0L, n.id)
    }

    @Test
    fun firstSetTakesPreviousWorkout() {
        val n = nextSet(1, 7, emptyList(), listOf(set(30.0, 5)))
        assertEquals(30.0, n.weightKg, 0.0)
        assertEquals(5, n.reps)
    }

    @Test fun nothingToCopy() = assertEquals(0, nextSet(1, 7, emptyList(), emptyList()).reps)

    @Test fun negativeWeightRejected() = assertNull(parseWeight("-5"))

    @Test fun commaAccepted() = assertEquals(2.5, parseWeight("2,5")!!, 0.001)

    @Test fun zeroRepsRejected() = assertNull(parseReps("0"))

    @Test
    fun emptyWeightMeansBodyweight() {
        val s = set(0.0, 0).typed("", "12")
        assertEquals(0.0, s.weightKg, 0.0)
        assertEquals(12, s.reps)
        assertTrue(s.isDone)
    }

    @Test
    fun wrongInputLosesTheTick() {
        assertFalse(set(40.0, 10).typed("40", "").isDone)
        assertFalse(set(40.0, 10).typed("4x", "10").isDone)
        assertFalse(set(40.0, 10, done = false).typed("40", "10").isDone)
    }

    @Test
    fun setsGoToTheirExercises() {
        val items =
            itemsOf(
                listOf(info(7), info(9, 1)),
                listOf(set(10.0, 5, exercise = 9), set(20.0, 6), set(30.0, 7)),
                mapOf(9 to listOf(set(5.0, 5, exercise = 9))),
            )
        assertEquals(listOf(7, 9), items.map { it.id })
        assertEquals(listOf(6, 7), items[0].sets.map { it.reps })
        assertTrue(items[0].previous.isEmpty())
        assertEquals(1, items[1].previous.size)
    }

    @Test
    fun hintPrefersPreviousWorkout() {
        val item =
            WorkoutItem(info(7), listOf(set(50.0, 8), set(0.0, 0, false)), listOf(set(45.0, 9)))
        assertEquals(9, item.hintFor(0)!!.reps) // өткен тренировкадағы осы сет
        assertEquals(8, item.hintFor(1)!!.reps) // бүгінгі соңғы толған сет
        assertEquals(9, item.copy(sets = emptyList()).hintFor(3)!!.reps)
        assertNull(item.copy(sets = emptyList(), previous = emptyList()).hintFor(0))
    }

    @Test
    fun supersetNumbers() {
        val alone = item(1)
        val other = item(2)
        val paired = item(3, group = 1)
        val all = listOf(alone, other, paired, item(4, group = 1))
        assertEquals(2, groupFor(alone, other, all)) // 1 бос емес
        assertEquals(1, groupFor(alone, paired, all))
        assertEquals(1, groupFor(paired, alone, all))
        assertEquals(1, groupFor(alone, other, listOf(alone, other)))
    }

    @Test
    fun lastPairLosesTheGroupTogether() {
        val two = listOf(item(1, 1), item(2, 1), item(3))
        assertEquals(listOf(1, 2), unpaired(two[0], two).map { it.exerciseId })
        val three = listOf(item(1, 1), item(2, 1), item(3, 1))
        assertEquals(listOf(1), unpaired(three[0], three).map { it.exerciseId })
    }

    @Test
    fun repeatSkipsExercisesWithoutDoneSets() {
        val info = listOf(info(5), info(6, 1), info(7, 2))
        val done = mapOf(7 to listOf(set(1.0, 1)), 5 to listOf(set(1.0, 1, exercise = 5)))
        assertEquals(listOf(5, 7), repeatOrder(info, done))
        assertEquals(listOf(7, 5), repeatOrder(emptyList(), done)) // баптауы жоқ ескі жазба
    }

    @Test
    fun timerRoundsUp() {
        assertEquals(0, secondsLeft(0, 5000))
        assertEquals(60, secondsLeft(60_000, 0))
        assertEquals(1, secondsLeft(60_000, 59_001))
        assertEquals(0, secondsLeft(60_000, 60_000))
        assertEquals(0, secondsLeft(60_000, 90_000))
    }

    @Test
    fun timeText() {
        assertEquals("45 с", workoutTime(45))
        assertEquals("12 мин 5 с", workoutTime(725))
        assertEquals("1 сағ 20 мин", workoutTime(4805))
    }

    @Test
    fun volumeCountsDoneSetsOnly() =
        assertEquals(400.0, volume(listOf(set(40.0, 10), set(50.0, 5, done = false))), 0.0)
}
