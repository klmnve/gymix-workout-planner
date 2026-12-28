package kz.team.gymplanner.plan

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*
import kz.team.gymplanner.exercises.*

/** Бағдарламаның толық терезесі: бастау, өзгерту, өшіру */
@Composable
fun ProgramSheet(g: Gym, go: Guide, p: WorkoutProgram, vm: PlanViewModel = viewModel()) {
    val days = g.weekdays(p)
    FloatSheet(
        planName(p.name),
        if (days.isEmpty())
            tr(
                "Апталық жоспарға қойылмаған",
                "Не стоит в плане на неделю",
                "Not in the weekly plan",
            )
        else days.joinToString(", ") { fullDay(it) },
        go::hide,
    ) {
        SourceTag(templateOf(p.source), Modifier.padding(bottom = 12.dp))
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
            ProgramBody(g, p)
        }
        if (g.exercisesOf(p).isNotEmpty())
            BrandButton(
                if (go.active)
                    tr("Жаттығуды жалғастыру", "Продолжить тренировку", "Continue workout")
                else tr("Жаттығуды бастау", "Начать тренировку", "Start workout"),
                Modifier.padding(top = 12.dp),
                icon = R.drawable.ic_play,
            ) {
                go.hide()
                go.start(if (go.active) null else p.id)
            }
        Row(Modifier.padding(top = 10.dp), Arrangement.spacedBy(10.dp)) {
            SoftButton(
                tr("Өзгерту", "Изменить", "Edit"),
                Modifier.weight(1f),
                icon = R.drawable.ic_edit,
            ) {
                go.open(Kind.PROGRAM, p.id)
            }
            SoftButton(
                tr("Өшіру", "Удалить", "Delete"),
                Modifier.weight(1f),
                MaterialTheme.colorScheme.error,
                R.drawable.ic_delete,
            ) {
                go.hide()
                vm.delete(listOf(p)) { undo ->
                    go.say(tr("Өшірілді", "Удалено", "Deleted") + ": " + planName(p.name), undo)
                }
            }
        }
    }
}

/** Бағдарламаның ішкі мазмұны: дене суреті және жаттығулары */
@Composable
fun ProgramBody(g: Gym, p: WorkoutProgram) {
    val muscles = g.muscles(p)
    val list = g.exercisesOf(p)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        BodyPair(
            muscles,
            if (narrow()) Modifier.width(118.dp).height(124.dp)
            else Modifier.width(150.dp).height(156.dp),
        )
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            FitText(
                partsTitleOf(muscles),
                style = MaterialTheme.typography.titleMedium,
                weight = FontWeight.Bold,
            )
            FitText(
                g.about(p),
                Modifier.padding(top = 4.dp),
                MaterialTheme.typography.bodyMedium,
                MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    list.forEach { id -> ExerciseLine(g.exercises[id]) }
}

/** Суреті бар бір жаттығу жолы */
@Composable
fun ExerciseLine(
    e: Exercise?,
    size: androidx.compose.ui.unit.Dp = 46.dp,
    end: @Composable RowScope.() -> Unit = {
        Soft(tr("$SETS_PER_EXERCISE сет", "$SETS_PER_EXERCISE сета", "$SETS_PER_EXERCISE sets"))
    },
) =
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ExerciseImage(e, size, RoundedCornerShape(12.dp))
        Text(
            e?.title.orEmpty(),
            Modifier.weight(1f).padding(horizontal = 12.dp),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
        )
        end()
    }

/** Бағдарлама қайдан шыққанын айтатын белгі */
@Composable
fun SourceTag(t: Template?, modifier: Modifier = Modifier) =
    if (t == null)
        Tag(tr("Өзім құрған", "Создано вручную", "Made by me"), Green, modifier, R.drawable.ic_edit)
    else
        Tag(
            tr("Дайын үлгі", "Готовая", "Ready-made") + ": " + t.name.here(),
            MaterialTheme.colorScheme.primary,
            modifier,
            R.drawable.ic_list,
        )
