package kz.team.gymplanner.exercises

import java.time.LocalDate
import kz.team.gymplanner.core.*

/** Статистика есебінің сыртқы көрінісі: басқа бөлімдер осыны шақырады. Есебін 2-адам жазады. */
class Sum(val done: Int, val kg: Double, val minutes: Long, val sets: Int)

enum class Metric {
    KG,
    TIME,
    SETS,
    DONE,
}

fun Sum.value(m: Metric) = 0.0

fun Metric.text(v: Double) = trimKg(v)

fun Gym.sum(from: LocalDate, end: LocalDate) = Sum(0, 0.0, 0, 0)

fun Gym.setsIn(from: LocalDate, end: LocalDate) = emptyList<WorkoutSet>()

fun Gym.trains(s: WorkoutSet, p: BodyPart) = false

fun Gym.latest(span: Span, today: LocalDate) = span.start(today)

fun Gym.turn(span: Span, start: LocalDate, by: Int, today: LocalDate): LocalDate? = null

fun records(sets: List<WorkoutSet>) = emptyList<WorkoutSet>()

fun setText(s: WorkoutSet) = "${trimKg(s.weightKg)} × ${s.reps}"

fun setsText(n: Int) = "$n"
