package kz.team.gymplanner.workout

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import java.io.File
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*
import kz.team.gymplanner.exercises.*

/** Бір жаттығудың толық жазбасы */
@Composable
fun SessionScreen(g: Gym, go: Guide, s: WorkoutSession, vm: HistoryViewModel = viewModel()) {
    val info by remember(s.id) { vm.exercisesOf(s.id) }.collectAsStateWithLifecycle(emptyList())
    var asking by remember { mutableStateOf(false) }
    val own = g.setsOf(s)
    val muscles = g.muscles(s)
    Column(Modifier.fillMaxSize()) {
        TopBar(sessionTitle(s), go::back) {
            RoundButton(
                R.drawable.ic_share,
                tr("Нәтижемен бөлісу", "Поделиться результатом", "Share the result"),
                Modifier.padding(end = 8.dp),
                color = MaterialTheme.colorScheme.primary,
            ) {
                go.show(Kind.SHARE, date = dayOf(s.startedAt), key = Span.DAY.name)
            }
            RoundButton(
                R.drawable.ic_delete,
                tr("Жазбаны өшіру", "Удалить запись", "Delete entry"),
                color = MaterialTheme.colorScheme.error,
            ) {
                asking = true
            }
        }
        Column(
            Modifier.weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 28.dp),
            Arrangement.spacedBy(12.dp),
        ) {
            HomeCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            dayText(dayOf(s.startedAt)).replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Soft(sessionTime(s), Modifier.padding(top = 2.dp))
                        PartsLine(sessionTitle(s), muscles, Modifier.padding(top = 6.dp))
                    }
                    if (narrow()) BodyFigure(muscles, Modifier.size(104.dp, 112.dp))
                    else BodyPair(muscles, Modifier.width(134.dp).height(140.dp))
                }
                Numbers(
                    (s.finishedAt ?: s.startedAt) - s.startedAt,
                    own,
                    Modifier.padding(top = 12.dp),
                )
                if (s.note.isNotBlank()) Text(s.note, Modifier.padding(top = 12.dp))
            }
            s.photo?.let {
                AsyncImage(
                    File(it),
                    tr("Жаттығу суреті", "Фото тренировки", "Workout photo"),
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.FillWidth,
                )
            }
            val order = info.map { it.exerciseId }
            own.groupBy { it.exerciseId }
                .entries
                .sortedBy { e -> order.indexOf(e.key).let { if (it < 0) Int.MAX_VALUE else it } }
                .forEach { (id, sets) ->
                    HomeCard {
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(
                                role = Role.Button
                            ) {
                                go.open(Kind.EXERCISE, id.toLong(), key = "result")
                            },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ExerciseImage(g.exercises[id], 52.dp, RoundedCornerShape(12.dp))
                            Text(
                                g.name(id),
                                Modifier.weight(1f).padding(horizontal = 12.dp),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Chevron()
                        }
                        info
                            .firstOrNull { it.exerciseId == id }
                            ?.note
                            ?.takeIf { it.isNotBlank() }
                            ?.let { Soft(it, Modifier.padding(top = 6.dp)) }
                        Spacer(Modifier.height(6.dp))
                        sets.forEachIndexed { i, x ->
                            Row(
                                Modifier.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Soft("${i + 1}", Modifier.width(32.dp))
                                Text(
                                    (if (x.weightKg > 0)
                                        trimKg(x.weightKg) + " " + tr("кг", "кг", "kg") + " × "
                                    else "") + "${x.reps} " + tr("рет", "повт.", "reps"),
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            BrandButton(
                tr("Осы жаттығуды қайталау", "Повторить эту тренировку", "Repeat this workout"),
                icon = R.drawable.ic_repeat,
            ) {
                go.repeat(s.id)
            }
        }
    }
    if (asking)
        DeleteDialog({ asking = false }) {
            go.back()
            vm.delete(s)
        }
}
