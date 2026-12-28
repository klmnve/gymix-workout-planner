package kz.team.gymplanner.exercises

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*

/** Бір жаттығудан бір тренировкада шыққан нәтиже */
class Attempt(val session: WorkoutSession, val sets: List<WorkoutSet>) {
    val day = dayOf(session.startedAt)
    val weight = sets.maxOf { it.weightKg }
    val single = sets.maxOf { oneRep(it) }
    val volume = volume(sets)
    val most = sets.maxOf { it.reps }
    val reps = sets.sumOf { it.reps }
}

/** Бір рет қана көтере алатын салмақтың шамасы, Эпли формуласы: салмақ × (1 + рет / 30) */
fun oneRep(s: WorkoutSet) = if (s.reps <= 1) s.weightKg else s.weightKg * (1 + s.reps / 30.0)

/** Ескісінен жаңасына қарай */
fun Gym.attempts(exercise: Int) =
    done.asReversed().mapNotNull { s ->
        setsOf(s)
            .filter { it.exerciseId == exercise && it.reps > 0 }
            .takeIf { it.isNotEmpty() }
            ?.let { Attempt(s, it) }
    }

/** Бір көрсеткіш: атауы, мәні қалай алынатыны және қалай жазылатыны */
private class Mark(val name: String, val of: (Attempt) -> Double, val text: (Double) -> String)

/** Нәтиженің графигі мен рекордтары */
@Composable
fun Results(tries: List<Attempt>) {
    fun kilos(v: Double) = trimKg(Math.round(v * 10) / 10.0) + "\u00A0" + tr("кг", "кг", "kg")
    fun times(v: Double) = "${v.toInt()} " + tr("рет", "повт.", "reps")
    val heavy = tries.any { it.weight > 0 }
    val marks =
        if (heavy)
            listOf(
                Mark(tr("Ең ауыр", "Макс. вес", "Heaviest"), { it.weight }, ::kilos),
                Mark("1RM", { it.single }, ::kilos),
                Mark(tr("Көлем", "Объём", "Volume"), { it.volume }, ::kg),
            )
        else
            listOf(
                Mark(tr("Ең көп рет", "Макс. повт.", "Most reps"), { it.most.toDouble() }, ::times),
                Mark(
                    tr("Барлық рет", "Всего повт.", "Total reps"),
                    { it.reps.toDouble() },
                    ::times,
                ),
            )
    var number by rememberSaveable { mutableIntStateOf(0) }
    val mark = marks[number.coerceAtMost(marks.lastIndex)]
    val shown = tries.takeLast(40)
    var chosen by remember(number, tries) { mutableStateOf<Int?>(null) }
    HomeCard {
        Segments(marks.indices.map { it to marks[it].name }, number) { number = it }
        val at = shown[chosen ?: shown.lastIndex]
        Row(Modifier.padding(top = 14.dp, bottom = 8.dp), verticalAlignment = Alignment.Bottom) {
            Text(
                mark.text(mark.of(at)),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Soft(shortDate(at.day), Modifier.padding(start = 10.dp, bottom = 3.dp), lines = 1)
        }
        LineChart(
            shown.map { it.session.startedAt / 60_000 to mark.of(it) },
            shortDate(shown.first().day) to shortDate(shown.last().day),
            chosen,
            mark.name +
                ": " +
                mark.text(mark.of(shown.first())) +
                " → " +
                mark.text(mark.of(shown.last())),
        ) {
            chosen = it
        }
        if (number == 1 && heavy)
            Soft(
                tr(
                    "1RM: бір рет көтере алатын салмағыңыздың шамасы",
                    "1RM: примерный вес на одно повторение",
                    "1RM: estimated weight you can lift once",
                ),
                Modifier.padding(top = 10.dp),
                MaterialTheme.typography.bodySmall,
            )
    }
    HomeCard {
        CardHead(tr("Рекордтар", "Рекорды", "Records")) {
            Icon(painterResource(R.drawable.ic_medal), null, Modifier.size(24.dp), Amber)
        }
        marks.forEachIndexed { i, m ->
            val best = tries.maxBy(m.of)
            if (i > 0) HorizontalDivider()
            Row(
                Modifier.fillMaxWidth().padding(vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(m.name, fontWeight = FontWeight.Medium)
                    Soft(shortDate(best.day), style = MaterialTheme.typography.bodySmall)
                }
                Text(m.text(m.of(best)), fontWeight = FontWeight.Bold)
            }
        }
    }
}

/** Тарихтың бір күні: барлық сеті */
@Composable
fun AttemptCard(a: Attempt) = HomeCard {
    CardHead(sessionTitle(a.session)) { Soft(shortDate(a.day)) }
    a.sets.forEachIndexed { i, s ->
        Row(Modifier.padding(top = 8.dp)) {
            Soft("${i + 1}", Modifier.width(30.dp))
            Text(setText(s), fontWeight = FontWeight.Medium)
        }
    }
}
