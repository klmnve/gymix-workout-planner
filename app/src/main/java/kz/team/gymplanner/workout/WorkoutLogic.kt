package kz.team.gymplanner.workout

import kz.team.gymplanner.core.*

/** Экрандағы бір жаттығу: баптауы, сеттері және өткен тренировкадағы сеттері */
data class WorkoutItem(
    val info: SessionExercise,
    val sets: List<WorkoutSet>,
    val previous: List<WorkoutSet>,
) {
    val id
        get() = info.exerciseId

    val group
        get() = sets.firstOrNull()?.supersetGroup

    /**
     * Бос өрісте сұр түспен тұратын мән: өткен тренировкадағы дәл осы сет, ол жоқ болса бүгінгі
     * соңғы толған сет, ол да жоқ болса өткен тренировканың соңғы сеті
     */
    fun hintFor(i: Int) =
        previous.getOrNull(i) ?: sets.take(i).lastOrNull { it.reps > 0 } ?: previous.lastOrNull()
}

/** Базадан бөлек оқылған жаттығулар мен сеттерді экранға біріктіру */
fun itemsOf(
    info: List<SessionExercise>,
    sets: List<WorkoutSet>,
    previous: Map<Int, List<WorkoutSet>>,
): List<WorkoutItem> {
    val byExercise = sets.groupBy { it.exerciseId }
    return info.map { e ->
        WorkoutItem(
            e,
            byExercise[e.exerciseId].orEmpty(),
            previous[e.exerciseId].orEmpty(),
        )
    }
}

fun parseWeight(s: String) = s.replace(',', '.').toDoubleOrNull()?.takeIf { it in 0.0..1000.0 }

fun parseReps(s: String) = s.toIntOrNull()?.takeIf { it in 1..1000 }

/**
 * Өрістерге жазылғаны. Салмағы бос болуы мүмкін (өз салмағымен). Қате жазылса, нөл сақталып,
 * орындалды белгісі алынады.
 */
fun WorkoutSet.typed(kg: String, times: String): WorkoutSet {
    val ok = parseReps(times) != null && (kg.isBlank() || parseWeight(kg) != null)
    return copy(
        weightKg = parseWeight(kg) ?: 0.0,
        reps = parseReps(times) ?: 0,
        isDone = isDone && ok,
    )
}

/** Жаңа сеттің кг мен реті: алдыңғы сеттен, ол жоқ болса өткен тренировкадан көшіріледі */
fun nextSet(
    sessionId: Long,
    exerciseId: Int,
    sets: List<WorkoutSet>,
    previous: List<WorkoutSet>,
): WorkoutSet {
    val from = sets.lastOrNull() ?: previous.firstOrNull()
    return WorkoutSet(
        sessionId = sessionId,
        exerciseId = exerciseId,
        weightKg = from?.weightKg ?: 0.0,
        reps = from?.reps ?: 0,
        supersetGroup = sets.firstOrNull()?.supersetGroup,
    )
}

/** Екеуі қосылатын суперсеттің нөмірі: біреуі топта болса, сол топ, әйтпесе келесі бос нөмір */
fun groupFor(a: WorkoutItem, b: WorkoutItem, all: List<WorkoutItem>) =
    b.group ?: a.group ?: ((all.mapNotNull { it.group }.maxOrNull() ?: 0) + 1)

/** Топтан біреуі шыққанда белгісі алынатын сеттер: екеу ғана болса, екіншісі де жалғыз қалады */
fun unpaired(item: WorkoutItem, all: List<WorkoutItem>): List<WorkoutSet> {
    val rest = all.filter { it.group == item.group && it.id != item.id }
    return item.sets + if (rest.size == 1) rest[0].sets else emptyList()
}

/** Қайталанатын тренировканың жаттығулары: орындалған сеті барлары ғана, бұрынғы ретімен */
fun repeatOrder(info: List<SessionExercise>, done: Map<Int, List<WorkoutSet>>) =
    (info.map { it.exerciseId }.filter { it in done } + done.keys).distinct()

/** Таймердің соңына дейін қалған секунд, жоғары қарай дөңгелектенеді. end = 0 - таймер тұр */
fun secondsLeft(end: Long, now: Long) =
    if (end == 0L) 0 else ((end - now + 999) / 1000).toInt().coerceAtLeast(0)

/** 45 с, 12 мин 5 с, 1 сағ 20 мин */
fun workoutTime(seconds: Long) =
    if (seconds !in 60 until 3600) spell(seconds)
    else "${seconds / 60} ${tr("мин", "мин", "min")} ${seconds % 60} ${tr("с", "с", "s")}"
