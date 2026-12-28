package kz.team.gymplanner.plan

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*
import kz.team.gymplanner.exercises.*

/**
 * Бағдарламаны аптаға бөлу: адам неше күн бара алатынын таңдайды, күндер мен жаттығулар өзі
 * бейімделеді
 */
@Composable
fun SetupSheet(g: Gym, go: Guide, t: Template, vm: PlanViewModel = viewModel()) {
    val own = g.programs.filter { it.source == t.id }
    val now = own.flatMap { g.weekdays(it) }.toSet() // қазір осы үлгі тұрған күндер
    var days by remember {
        mutableStateOf(
            now.ifEmpty {
                suggestDays(g.user.days.size.takeIf { it > 0 } ?: t.best.first, g.user.days)
            }
        )
    }
    val names = remember(g) { g.byName() }
    val week = if (days.isEmpty()) emptyList() else days.sorted().zip(t.week(days.size))
    fun apply(chosen: Set<Int>) =
        vm.useTemplate(t, chosen) { undo ->
            if (undo == null)
                return@useTemplate go.say(
                    tr(
                        "Жаттығулар әлі жүктелуде, сәл күтіп қайталаңыз",
                        "Упражнения ещё загружаются, повторите чуть позже",
                        "Exercises are still loading, try again shortly",
                    )
                )
            if (chosen.isEmpty()) go.showMine()
            else {
                vm.weekDay.value = 0
                go.showWeek()
            }
            go.say(
                if (chosen.isEmpty())
                    tr("Тізіміңізге қосылды", "Добавлено в мои программы", "Added to my programs")
                else
                    tr(
                        "Апталық жоспар дайын",
                        "План на неделю готов",
                        "Your weekly plan is ready",
                    ) + ": " + chosen.sorted().joinToString(", ") { dayNames()[it - 1] },
                undo,
            )
        }
    FloatSheet(t.name.here(), t.about.here(), go::hide) {
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
            Text(
                tr(
                    "Аптасына неше күн бара аласыз?",
                    "Сколько дней в неделю можете ходить?",
                    "How many days a week can you go?",
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), Arrangement.spacedBy(5.dp)) {
                (1..7).forEach { n ->
                    val on = n == days.size
                    Box(
                        Modifier.weight(1f).height(48.dp).tile(on, 12.dp).selectable(
                            on,
                            role = Role.RadioButton,
                        ) {
                            days = suggestDays(n, g.user.days)
                        },
                        Alignment.Center,
                    ) {
                        Text(
                            "$n",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            Soft(bestText(t), Modifier.padding(top = 8.dp), MaterialTheme.typography.bodySmall)
            Text(
                tr("Қай күндері?", "В какие дни?", "Which days?"),
                Modifier.padding(top = 18.dp, bottom = 10.dp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            DayToggles(days) { days = it }
            if (week.isNotEmpty())
                Text(
                    tr("Аптаңыз осылай болады", "Ваша неделя", "Your week"),
                    Modifier.padding(top = 18.dp, bottom = 4.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            week.forEach { (d, f) -> key(d) { FocusRow(g, d, f, names) } }
            if (g.plan.keys.any { it in g.user.days } && now.isEmpty())
                Soft(
                    tr(
                        "Қазіргі жоспардың орнына қойылады.",
                        "Заменит текущий план.",
                        "Replaces your current plan.",
                    ),
                    Modifier.padding(top = 10.dp),
                    MaterialTheme.typography.bodySmall,
                )
        }
        BrandButton(
            tr("Аптама қою", "Поставить в мою неделю", "Put it in my week"),
            Modifier.padding(top = 14.dp),
            days.isNotEmpty(),
            R.drawable.ic_check,
        ) {
            apply(days)
        }
        TextButton(
            {
                if (own.isEmpty()) apply(emptySet())
                else {
                    go.hide()
                    vm.delete(own) { undo ->
                        go.say(
                            tr("Тізімнен алынды", "Убрано из моих", "Removed from mine") +
                                ": " +
                                t.name.here(),
                            undo,
                        )
                    }
                }
            },
            Modifier.fillMaxWidth(),
        ) {
            Text(
                if (own.isEmpty())
                    tr(
                        "Күнге қоймай, тек тізімге қосу",
                        "Только добавить в мои программы",
                        "Just add to my programs",
                    )
                else
                    tr(
                        "Тізімнен алып тастау",
                        "Убрать из моих программ",
                        "Remove from my programs",
                    ),
                color =
                    if (own.isEmpty()) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.error,
            )
        }
    }
}

/** Аптаның бір күні: басса, жаттығулары ашылады */
@Composable
private fun FocusRow(g: Gym, day: Int, f: Focus, names: Map<String, Exercise>) =
    Column(Modifier.fillMaxWidth().padding(top = 8.dp).tile()) {
        var open by remember { mutableStateOf(false) }
        val list = f.exercises(g.street)
        Row(
            Modifier.fillMaxWidth()
                .clickable(
                    onClickLabel =
                        if (open) tr("Жинау", "Свернуть", "Collapse")
                        else tr("Жаттығуларын көру", "Посмотреть упражнения", "See the exercises")
                ) {
                    open = !open
                }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                dayNames()[day - 1],
                Modifier.width(34.dp),
                MaterialTheme.colorScheme.primary,
                softWrap = false,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            BodyFigure(g.musclesOf(list.mapNotNull { names[it]?.id }), Modifier.size(46.dp, 50.dp))
            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                Text(
                    f.title(),
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Soft(
                    countText(list.size) +
                        " · ~${estimateMinutes(list.size, g.user.restSeconds)}\u00A0" +
                        tr("мин", "мин", "min"),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            val turn by animateFloatAsState(if (open) 180f else 0f, label = "turn")
            Icon(
                painterResource(R.drawable.ic_chevron_down),
                null,
                Modifier.size(22.dp).rotate(turn),
                MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        AnimatedVisibility(open) {
            Column(Modifier.padding(start = 12.dp, end = 12.dp, bottom = 6.dp)) {
                list.forEach { ExerciseLine(names[it], 40.dp) }
            }
        }
    }

/** Үлгідегі ағылшынша атау бойынша жаттығу */
fun Gym.byName(): Map<String, Exercise> =
    exercises.values.filter { it.inCatalog() }.associateBy { it.name }
