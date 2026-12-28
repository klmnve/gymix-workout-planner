package kz.team.gymplanner.exercises

import java.time.*
import kz.team.gymplanner.core.*
import org.junit.Assert.*
import org.junit.Test

class StatsTest {
    // 27.12.2026 - жексенбі
    private val today = LocalDate.of(2026, 12, 27)

    private fun day(d: Int, m: Int = 12) = LocalDate.of(2026, m, d)

    private fun session(id: Long, d: LocalDate) =
        d.atTime(18, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli().let {
            WorkoutSession(id, it, it + 45 * 60_000)
        }

    private fun set(session: Long, exercise: Int, kg: Double, reps: Int) =
        WorkoutSet(
            sessionId = session,
            exerciseId = exercise,
            weightKg = kg,
            reps = reps,
            isDone = true,
        )

    /** 73 - кеуде, 74 - пресс, 75 - бүкіл дене */
    private val gym =
        Gym(
            UserProfile("Ермек", "gain", 172, 2, setOf(1, 3, 6), 1200, "gym", "m"),
            emptyList(),
            emptyMap(),
            emptyMap(),
            emptyMap(),
            emptyMap(),
            mapOf(73 to listOf(4), 74 to listOf(6), 75 to listOf(108)),
            listOf(
                session(4, day(26)),
                session(3, day(21)),
                session(2, day(12)),
                session(1, day(20, 11)),
            ),
            listOf(
                set(1, 73, 40.0, 10),
                set(2, 73, 50.0, 10),
                set(2, 74, 0.0, 20),
                set(3, 73, 55.0, 8),
                set(4, 73, 60.0, 6),
                set(4, 73, 57.5, 10),
                set(4, 75, 20.0, 12),
            ),
        )

    private fun part(id: String) = bigParts.first { it.id == id }

    @Test
    fun periodSum() {
        val s = gym.sum(day(21), day(28))
        assertEquals(2, s.done)
        assertEquals(4, s.sets)
        assertEquals(90L, s.minutes)
        assertEquals(440.0 + 360 + 575 + 240, s.kg, 0.01)
    }

    /** Күнде көрсеткі келесі жаттығу болған күнге апарады */
    @Test
    fun dayJumpsToWorkout() {
        assertEquals(day(26), gym.latest(Span.DAY, today))
        assertEquals(day(21), gym.turn(Span.DAY, day(26), -1, today))
        assertEquals(day(26), gym.turn(Span.DAY, day(21), 1, today))
        assertNull(gym.turn(Span.DAY, day(26), 1, today))
        assertNull(gym.turn(Span.DAY, day(20, 11), -1, today))
    }

    @Test
    fun turnStopsAtEdges() {
        assertEquals(day(1, 11), gym.turn(Span.MONTH, day(1), -1, today))
        assertNull(gym.turn(Span.MONTH, day(1, 11), -1, today))
        assertNull(gym.turn(Span.MONTH, day(1), 1, today))
    }

    @Test
    fun dayComparedWithPreviousWorkout() {
        assertEquals(440.0, gym.before(Span.DAY, day(26), today)!!.kg, 0.01)
        assertNull(gym.before(Span.DAY, day(20, 11), today))
    }

    @Test
    fun wholeBodyCountsEverywhere() {
        val sets = gym.setsIn(day(26), day(27))
        assertEquals(3, sets.count { gym.trains(it, part("chest")) })
        assertEquals(1, sets.count { gym.trains(it, part("legs")) })
    }

    @Test
    fun attempts() {
        val a = gym.attempts(73)
        assertEquals(listOf(1L, 2L, 3L, 4L), a.map { it.session.id })
        assertEquals(60.0, a.last().weight, 0.0)
        assertEquals(57.5 * (1 + 10 / 30.0), a.last().single, 0.001)
        assertEquals(935.0, a.last().volume, 0.01)
        assertTrue(gym.attempts(1).isEmpty())
    }

    @Test
    fun oneRepMax() {
        assertEquals(100.0, oneRep(set(1, 1, 100.0, 1)), 0.0)
        assertEquals(120.0, oneRep(set(1, 1, 90.0, 10)), 0.001)
        assertEquals(0.0, oneRep(set(1, 1, 0.0, 15)), 0.0)
    }

    @Test
    fun bestSets() {
        val r =
            records(
                listOf(
                    set(1, 73, 60.0, 5),
                    set(2, 73, 60.0, 8),
                    set(2, 74, 0.0, 20),
                    set(2, 74, 0.0, 25),
                )
            )
        assertEquals(listOf(73, 74), r.map { it.exerciseId })
        assertEquals(8, r[0].reps)
        assertEquals(25, r[1].reps)
    }

    @Test
    fun recordText() {
        lang = "ru"
        assertEquals("62.5\u00A0кг × 8", setText(set(1, 1, 62.5, 8)))
        assertEquals("20 повт.", setText(set(1, 1, 0.0, 20)))
        lang = "kk"
    }
}
