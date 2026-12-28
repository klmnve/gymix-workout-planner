package kz.team.gymplanner.profile

import androidx.compose.runtime.*
import java.time.*
import kz.team.gymplanner.core.*

/**
 * Аптаның не айдың есебі. done - болған жаттығу, norm - жоспар бойынша қанша болуы керек. missed -
 * бүгінге дейін жоспардан қанша қалып қойды (теріс болса, озып тұр), coming - алда жоспарланған
 * күндер.
 */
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

/** Айлық нормаға қатысты қай жерде тұр */
enum class Pace {
    REACHED,
    FUTURE, // ай әлі басталған жоқ
    SHORT, // ай аяқталды, нормаға жетпеді
    BEHIND,
    AHEAD,
    ON_PLAN,
}

fun Report.pace(month: YearMonth, now: YearMonth) =
    when {
        left == 0 -> Pace.REACHED
        month > now -> Pace.FUTURE
        month < now -> Pace.SHORT
        missed > 0 -> Pace.BEHIND
        missed < 0 -> Pace.AHEAD
        else -> Pace.ON_PLAN
    }

fun Pace.text(r: Report) =
    when (this) {
        Pace.REACHED ->
            tr("Айлық норма орындалды", "Норма месяца выполнена", "Monthly goal reached")
        Pace.FUTURE -> workouts(r.norm).let { tr("Жоспарда $it", "В плане $it", "$it planned") }
        Pace.SHORT ->
            workouts(r.left).let {
                tr("Нормаға $it жетпеді", "До нормы не хватило: $it", "$it short of the goal")
            }
        Pace.BEHIND ->
            workouts(r.missed).let {
                tr("Жоспардан $it артта", "Отставание от плана: $it", "$it behind the plan")
            }
        Pace.AHEAD ->
            workouts(-r.missed).let {
                tr("Жоспардан $it озып тұрсыз", "Опережаете план: $it", "$it ahead of the plan")
            }
        Pace.ON_PLAN -> tr("Жоспар бойынша келе жатырсыз", "Идёте точно по плану", "Right on plan")
    }

/**
 * Норма алғашқы жаттығудан (әлі болмаса, бүгіннен) бері есептеледі: жаңадан бастаған адамға өткен
 * күндер борыш болып жазылмайды.
 */
fun report(
    from: LocalDate,
    to: LocalDate,
    today: LocalDate,
    workouts: List<WorkoutSession>,
    sets: List<WorkoutSet>,
    days: Set<Int>,
    dates: Set<LocalDate>,
): Report {
    val start = workouts.minOfOrNull { dayOf(it.startedAt) } ?: today
    val own = workouts.filter { dayOf(it.startedAt) in from..to }
    val ids = own.map { it.id }.toSet()
    val trained = own.map { dayOf(it.startedAt) }.toSet()
    val planned =
        generateSequence(from) { it.plusDays(1) }
            .takeWhile { it <= to }
            .filter { it >= start && (it.dayOfWeek.value in days || it in dates) }
            .toList()
    val mine = sets.filter { it.sessionId in ids }
    return Report(
        own.size,
        planned.size,
        volume(mine),
        own.sumOf { minutesOf(it) },
        mine.size,
        planned.count { it < today || it == today && it in trained } - own.size,
        planned.count { it > today || it == today && it !in trained },
    )
}

fun Gym.report(from: LocalDate, to: LocalDate, today: LocalDate) =
    report(from, to, today, done, sets, user.days, dates.keys)

fun Gym.report(m: YearMonth, today: LocalDate) = report(m.atDay(1), m.atEndOfMonth(), today)

/** Қатарынан неше апта жаттыққан. Осы аптада әлі жаттықпаса, серия үзілмейді. */
fun streak(days: Set<LocalDate>, today: LocalDate): Int {
    val weeks = days.map { Span.WEEK.start(it) }.toSet()
    val now = Span.WEEK.start(today)
    return generateSequence(if (now in weeks) now else now.minusWeeks(1)) { it.minusWeeks(1) }
        .takeWhile { it in weeks }
        .count()
}
