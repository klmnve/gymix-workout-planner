package kz.team.gymplanner.profile

import java.time.*
import kz.team.gymplanner.core.Gym

/** Апта мен айдың есебі: басты бет осыны шақырады. Есептеуін 4-адам жазады. */
class Report(
    val done: Int,
    val norm: Int,
    val kg: Double,
    val minutes: Long,
    val sets: Int,
    val missed: Int,
    val coming: Int,
) {
    val part
        get() = if (norm == 0) 0f else (done.toFloat() / norm).coerceAtMost(1f)

    val percent
        get() = (part * 100).toInt()

    val left
        get() = (norm - done).coerceAtLeast(0)
}

fun Gym.report(from: LocalDate, to: LocalDate, today: LocalDate) = Report(0, 0, 0.0, 0, 0, 0, 0)

fun Gym.report(m: YearMonth, today: LocalDate) = report(m.atDay(1), m.atEndOfMonth(), today)
