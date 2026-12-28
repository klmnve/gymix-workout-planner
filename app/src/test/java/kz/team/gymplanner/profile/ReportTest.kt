package kz.team.gymplanner.profile

import java.time.*
import kz.team.gymplanner.core.*
import org.junit.Assert.*
import org.junit.Test

class ReportTest {
    // 27.12.2026 - жексенбі
    private val today = LocalDate.of(2026, 12, 27)

    private fun day(d: Int) = LocalDate.of(2026, 12, d)

    private fun time(d: Int, h: Int) =
        day(d).atTime(h, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    private fun workout(id: Long, d: Int) = WorkoutSession(id, time(d, 18), time(d, 19))

    private fun set(session: Long, exercise: Int, kg: Double, reps: Int) =
        WorkoutSet(
            sessionId = session,
            exerciseId = exercise,
            weightKg = kg,
            reps = reps,
            isDone = true,
        )

    private val workouts = listOf(workout(2, 26), workout(1, 21))
    private val sets =
        listOf(
            set(1, 73, 50.0, 10),
            set(1, 73, 60.0, 5),
            set(2, 73, 60.0, 8),
            set(2, 74, 0.0, 20),
            set(2, 74, 0.0, 25),
        )

    private fun week(days: Set<Int>, dates: Set<LocalDate> = emptySet()) =
        report(day(21), day(27), today, workouts, sets, days, dates)

    @Test
    fun weekNumbers() {
        val r = week(setOf(1, 3, 6, 7))
        assertEquals(2, r.done)
        assertEquals(4, r.norm)
        assertEquals(1280.0, r.kg, 0.01)
        assertEquals(120L, r.minutes)
        assertEquals(50, r.percent)
        assertEquals(2, r.left)
    }

    @Test
    fun missedAndComing() {
        val r = week(setOf(1, 3, 6, 7))
        assertEquals(1, r.missed)
        assertEquals(1, r.coming)
    } // сәрсенбі өтіп кетті, жексенбі алда

    @Test
    fun onceDateIsInNorm() {
        assertEquals(3, week(setOf(1, 6), setOf(day(27))).norm)
        assertEquals(2, week(setOf(1, 6), setOf(day(26))).norm)
    }

    @Test
    fun moreThanPlanned() {
        val r = week(setOf(1))
        assertEquals(100, r.percent)
        assertEquals(0, r.left)
        assertEquals(-1, r.missed)
    }

    /** Норма алғашқы жаттығудан басталады, жаңа адамға өткен күндер есептелмейді */
    @Test
    fun startsFromFirstWorkout() {
        val all = setOf(1, 2, 3, 4, 5, 6, 7)
        assertEquals(
            11,
            report(day(1), day(31), today, workouts, sets, all, emptySet()).norm,
        ) // 21-31 желтоқсан
        val new = report(day(1), day(31), today, emptyList(), emptyList(), all, emptySet())
        assertEquals(5, new.norm)
        assertEquals(0, new.missed) // 27-31 желтоқсан
        assertEquals(
            0,
            report(
                    LocalDate.of(2026, 11, 1),
                    LocalDate.of(2026, 11, 30),
                    today,
                    workouts,
                    sets,
                    all,
                    emptySet(),
                )
                .norm,
        )
    }

    @Test
    fun noPlanNoNorm() {
        val r = week(emptySet())
        assertEquals(0, r.norm)
        assertEquals(0, r.percent)
    }

    @Test
    fun weeksInRow() {
        assertEquals(1, streak(setOf(day(26)), today))
        assertEquals(3, streak(setOf(day(26), day(15), day(9)), today))
        assertEquals(1, streak(setOf(day(26), day(9)), today))
        assertEquals(
            2,
            streak(setOf(day(19), day(9)), today),
        ) // осы аптада әлі жаттықпады, серия үзілген жоқ
        assertEquals(0, streak(setOf(day(9)), today))
        assertEquals(0, streak(emptySet(), today))
    }

    @Test
    fun monthPace() {
        val now = YearMonth.of(2026, 12)
        fun pace(done: Int, norm: Int, missed: Int, month: YearMonth = now) =
            Report(done, norm, 0.0, 0, 0, missed, 0).pace(month, now)
        assertEquals(Pace.REACHED, pace(12, 12, 0))
        assertEquals(Pace.BEHIND, pace(3, 12, 2))
        assertEquals(Pace.AHEAD, pace(5, 12, -1))
        assertEquals(Pace.ON_PLAN, pace(4, 12, 0))
        assertEquals(Pace.SHORT, pace(8, 12, 4, now.minusMonths(1)))
        assertEquals(Pace.FUTURE, pace(0, 12, 0, now.plusMonths(1)))
    }
}
