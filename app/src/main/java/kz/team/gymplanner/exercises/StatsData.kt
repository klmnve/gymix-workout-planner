package kz.team.gymplanner.exercises

import androidx.compose.runtime.*
import java.time.*
import kz.team.gymplanner.core.*

/** Аралықтың төрт саны */
class Sum(val done: Int, val kg: Double, val minutes: Long, val sets: Int)

fun Gym.between(from: LocalDate, end: LocalDate) =
    byDay.filterKeys { it >= from && it < end }.values.flatten()

fun Gym.setsIn(from: LocalDate, end: LocalDate) = between(from, end).flatMap { setsOf(it) }

fun Gym.sum(from: LocalDate, end: LocalDate) =
    between(from, end).let { list ->
        list
            .flatMap { setsOf(it) }
            .let { sets -> Sum(list.size, volume(sets), list.sumOf { minutesOf(it) }, sets.size) }
    }

/** Осы сет дененің осы бөлігіне жасалған ба. 108 - бүкіл дене жаттығуы, бәріне саналады. */
fun Gym.trains(s: WorkoutSet, p: BodyPart) =
    links[s.exerciseId].orEmpty().any { it in p.muscles || it == 108 }

/** Бет ашылғандағы аралық: күн үшін соңғы жаттығу болған күн */
fun Gym.latest(span: Span, today: LocalDate) =
    if (span == Span.DAY) byDay.keys.filter { it <= today }.maxOrNull() ?: today
    else span.start(today)

/**
 * Көрсеткі басылғанда: күн болса, келесі не алдыңғы жаттығу болған күн, әйтпесе көрші аралық.
 * null - әрі қарай дерек жоқ
 */
fun Gym.turn(span: Span, start: LocalDate, by: Int, today: LocalDate): LocalDate? {
    if (span == Span.DAY)
        return byDay.keys
            .filter { if (by < 0) it < start else it > start && it <= today }
            .let { if (by < 0) it.maxOrNull() else it.minOrNull() }
    val first = byDay.keys.minOrNull() ?: return null
    return span.plus(start, by.toLong()).takeIf { it <= today && span.plus(it, 1) > first }
}

/** Салыстыруға алынатын алдыңғы аралық: күнде алдыңғы жаттығу */
fun Gym.before(span: Span, start: LocalDate, today: LocalDate) =
    if (span == Span.DAY) turn(span, start, -1, today)?.let { sum(it, it.plusDays(1)) }
    else span.before(start, today).let { (from, to) -> sum(from, to) }

/** Әр жаттығудың ең ауыр сеті. Салмақсыз жаттығуда ең көп қайталау алынады. */
fun records(sets: List<WorkoutSet>): List<WorkoutSet> =
    sets
        .filter { it.isDone && it.reps > 0 }
        .groupBy { it.exerciseId }
        .map { (_, own) -> own.maxWith(compareBy({ it.weightKg }, { it.reps })) }
        .sortedWith(compareByDescending<WorkoutSet> { it.weightKg }.thenByDescending { it.reps })

/** 100 кг × 5 не 20 рет */
fun setText(s: WorkoutSet) =
    if (s.weightKg > 0) trimKg(s.weightKg) + "\u00A0" + tr("кг", "кг", "kg") + " × ${s.reps}"
    else "${s.reps} " + tr("рет", "повт.", "reps")

fun setsText(n: Int) =
    tr("$n сет", "$n " + form(n, "сет", "сета", "сетов"), if (n == 1) "1 set" else "$n sets")

enum class Metric {
    KG,
    TIME,
    SETS,
    DONE,
}

fun Sum.value(m: Metric) =
    when (m) {
        Metric.KG -> kg
        Metric.TIME -> minutes.toDouble()
        Metric.SETS -> sets.toDouble()
        Metric.DONE -> done.toDouble()
    }

fun Metric.text(v: Double) =
    when (this) {
        Metric.KG -> kg(v)
        Metric.TIME -> timeText(v.toLong())
        Metric.SETS -> setsText(v.toInt())
        Metric.DONE -> workouts(v.toInt())
    }
