package kz.team.gymplanner.plan

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.LocalDate
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*
import kz.team.gymplanner.exercises.*

/**
 * «Жаттығу» беті: бүгінгі жаттығу, апталық жоспар, танымал бағдарламалар және өз бағдарламаларым
 */
@Composable
fun TrainScreen(g: Gym, go: Guide) {
    val today = dateOf(rememberClock())
    val mine = groups(g.programs)
    val list = rememberLazyListState()
    LaunchedEffect(go.target) {
        if (go.target.isNotEmpty()) {
            list.animateScrollToItem(if (go.target == "week") 1 else 3)
            go.target = ""
        }
    }
    LazyColumn(Modifier.fillMaxSize(), list, PaddingValues(top = 14.dp, bottom = 28.dp)) {
        item(key = "today") {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Text(
                    tr("Жаттығу", "Тренировки", "Workouts"),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
                TodayTitle(g, go, today)
                TodayCard(g, go, today, brief = true)
            }
        }
        item(key = "week") {
            Column(Modifier.padding(horizontal = 16.dp)) {
                val monday = today.minusDays(today.dayOfWeek.value - 1L)
                Section(tr("Апталық жоспар", "План на неделю", "Weekly plan")) {
                    Soft(weekText(monday))
                }
                WeekCard(g, go, monday, today)
            }
        }
        item(key = "templates") {
            Column {
                Box(Modifier.padding(horizontal = 16.dp)) {
                    Section(
                        tr("Танымал бағдарламалар", "Популярные программы", "Popular programs")
                    ) {
                        Pill(tr("Барлығы", "Все", "All")) { go.open(Kind.CATALOG) }
                    }
                }
                // барлық картаның биіктігі ең ұзынымен бірдей
                Row(
                    Modifier.horizontalScroll(rememberScrollState())
                        .height(IntrinsicSize.Max)
                        .padding(horizontal = 16.dp),
                    Arrangement.spacedBy(12.dp),
                ) {
                    templates.forEach { t ->
                        TemplateCard(g, t, Modifier.width(276.dp).fillMaxHeight()) {
                            go.show(Kind.SETUP, key = t.id)
                        }
                    }
                }
            }
        }
        item(key = "mine") {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Section(tr("Менің бағдарламаларым", "Мои программы", "My programs"))
                if (mine.isEmpty())
                    HomeCard {
                        Empty(
                            R.drawable.art_clipboard,
                            tr("Әзірге бос", "Пока пусто", "Nothing here yet"),
                            tr(
                                "Дайынын таңдаңыз не + арқылы өзіңіз құрыңыз.",
                                "Выберите готовую или создайте свою через +.",
                                "Pick a ready-made one or build your own with +.",
                            ),
                        )
                    }
            }
        }
        items(mine, key = { (t, _) -> t?.id ?: OWN }) { (t, programs) ->
            Box(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)) {
                GroupCard(g, go, t, programs)
            }
        }
    }
}

/** Аптаның жеті күні. Күнді басса, астында сол күннің жоспары шығады. */
@Composable
private fun WeekCard(
    g: Gym,
    go: Guide,
    monday: LocalDate,
    today: LocalDate,
    vm: PlanViewModel = viewModel(),
) =
    Column(Modifier.fillMaxWidth().card().padding(14.dp)) {
        val chosen by vm.weekDay.collectAsStateWithLifecycle()
        val day = if (chosen == 0) today.dayOfWeek.value else chosen
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(5.dp)) {
            (1..7).forEach { d ->
                val date = monday.plusDays(d - 1L)
                val mark = g.mark(date)
                DayPill(
                    date,
                    mark,
                    date == today,
                    date < today,
                    d == day,
                    Modifier.weight(1f),
                    fullDay(d) +
                        ", " +
                        shortDate(date) +
                        ", " +
                        when (mark) {
                            DayMark.DONE -> tr("Орындалды", "Выполнено", "Done")
                            DayMark.REST -> tr("Демалыс", "Отдых", "Rest")
                            DayMark.PLANNED -> tr("Жоспар", "План", "Plan")
                            DayMark.EMPTY ->
                                tr(
                                    "Жаттығу қойылмаған",
                                    "Тренировка не назначена",
                                    "No workout set",
                                )
                        },
                ) {
                    vm.weekDay.value = if (date == today) 0 else d
                }
            }
        }
        HorizontalDivider(Modifier.padding(top = 14.dp, bottom = 12.dp))
        val date = monday.plusDays(day - 1L)
        val mark = g.mark(date)
        val p = g.programOn(date)
        val name = fullDay(day) + ", " + shortDate(date)
        Row(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(role = Role.Button) { go.show(Kind.DAY, date = date) }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val done = g.byDay[date].orEmpty()
            when (mark) {
                DayMark.DONE ->
                    BodyFigure(done.flatMap { g.muscles(it) }, Modifier.size(58.dp, 62.dp))
                DayMark.PLANNED -> BodyFigure(g.muscles(p!!), Modifier.size(58.dp, 62.dp))
                DayMark.REST ->
                    IconTile(R.drawable.ic_sleep, MaterialTheme.colorScheme.primary, 50.dp)
                DayMark.EMPTY -> IconTile(R.drawable.ic_plan, Amber, 50.dp)
            }
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Soft(name, style = MaterialTheme.typography.bodySmall)
                Text(
                    when (mark) {
                        DayMark.DONE -> done.map { sessionTitle(it) }.distinct().joinToString(", ")
                        DayMark.PLANNED -> planName(p!!.name)
                        DayMark.REST -> tr("Демалыс", "Отдых", "Rest")
                        DayMark.EMPTY ->
                            tr("Жаттығу қойылмаған", "Тренировка не назначена", "No workout set")
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                when (mark) {
                    DayMark.DONE ->
                        Tag(
                            tr("Орындалды", "Выполнено", "Done"),
                            Green,
                            Modifier.padding(top = 4.dp),
                            R.drawable.ic_check,
                        )
                    DayMark.PLANNED -> Soft(g.about(p!!))
                    DayMark.EMPTY ->
                        Soft(
                            tr("Таңдау үшін басыңыз", "Нажмите, чтобы выбрать", "Tap to choose one")
                        )
                    DayMark.REST -> {}
                }
            }
            Chevron()
        }
    }

@Composable
private fun DayPill(
    date: LocalDate,
    mark: DayMark,
    today: Boolean,
    past: Boolean,
    selected: Boolean,
    modifier: Modifier,
    about: String,
    onClick: () -> Unit,
) {
    val soft = MaterialTheme.colorScheme.onSurfaceVariant
    val blue = MaterialTheme.colorScheme.primary
    Column(
        modifier
            .tile(selected, 12.dp)
            .selectable(selected, role = Role.Tab, onClick = onClick)
            .semantics { contentDescription = about }
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            Modifier.clearAndSetSemantics {},
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                dayNames()[date.dayOfWeek.value - 1],
                softWrap = false,
                style = MaterialTheme.typography.labelMedium,
                color = if (today) MaterialTheme.colorScheme.secondary else soft,
            )
            Text(
                "${date.dayOfMonth}",
                softWrap = false,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        Box(Modifier.padding(top = 2.dp).size(20.dp), Alignment.Center) {
            if (mark == DayMark.DONE)
                Icon(painterResource(R.drawable.ic_check_circle), null, Modifier.size(18.dp), Green)
            else if (mark == DayMark.REST)
                Icon(painterResource(R.drawable.ic_sleep), null, Modifier.size(16.dp), soft)
            else if (today) TodayDot()
            else
                Box(
                    Modifier.size(if (mark == DayMark.PLANNED) 8.dp else 6.dp)
                        .background(
                            if (mark == DayMark.PLANNED && !past) blue else soft.copy(alpha = 0.6f),
                            CircleShape,
                        )
                )
        }
    }
}

/** Бүгінгі күннің нүктесі: бет ашылғанда бірнеше рет жыпылықтайды */
@Composable
private fun TodayDot() {
    val light = remember { Animatable(1f) }
    LaunchedEffect(Unit) {
        repeat(3) {
            light.animateTo(0.3f, tween(600))
            light.animateTo(1f, tween(600))
        }
    }
    Box(
        Modifier.size(9.dp)
            .graphicsLayer { alpha = light.value }
            .background(GlowGradient, CircleShape)
    )
}

/** Бір топ: дайын үлгіден алынған бағдарламалар не өзі құрғандары (t = null) */
@Composable
private fun GroupCard(g: Gym, go: Guide, t: Template?, programs: List<WorkoutProgram>) =
    Column(Modifier.fillMaxWidth().card().padding(vertical = 14.dp)) {
        Ends(
            {
                if (t != null)
                    SmallButton(tr("Күндері", "Дни", "Days"), icon = R.drawable.ic_calendar) {
                        go.show(Kind.SETUP, key = t.id)
                    }
            },
            Modifier.padding(start = 14.dp, end = 14.dp, bottom = 4.dp),
        ) {
            SourceTag(t)
        }
        programs.forEachIndexed { i, p ->
            if (i > 0) HorizontalDivider(Modifier.padding(horizontal = 14.dp))
            ProgramRow(g, go, p)
        }
    }

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProgramRow(g: Gym, go: Guide, p: WorkoutProgram) =
    Row(
        Modifier.fillMaxWidth()
            .clickable(onClickLabel = tr("Ашу", "Открыть", "Open")) { go.show(Kind.DETAILS, p.id) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BodyFigure(g.muscles(p), Modifier.size(56.dp, 62.dp))
        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
            Text(
                planName(p.name),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Soft(g.about(p), style = MaterialTheme.typography.bodySmall)
            val days = g.weekdays(p)
            FlowRow(
                Modifier.padding(top = 6.dp),
                Arrangement.spacedBy(5.dp),
                Arrangement.spacedBy(5.dp),
            ) {
                if (days.isEmpty())
                    Tag(
                        tr("Күнге қойылмаған", "Не в плане", "Not planned"),
                        MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                days.forEach { Tag(dayNames()[it - 1], MaterialTheme.colorScheme.primary) }
            }
        }
        Box(
            Modifier.size(44.dp).clip(CircleShape).background(Accent.copy(alpha = 0.15f)).clickable(
                role = Role.Button
            ) {
                if (g.exercisesOf(p).isEmpty()) go.open(Kind.PROGRAM, p.id) else go.start(p.id)
            },
            Alignment.Center,
        ) {
            Icon(
                painterResource(R.drawable.ic_play),
                tr("Бастау", "Начать", "Start") + ": " + planName(p.name),
                Modifier.size(24.dp),
                MaterialTheme.colorScheme.secondary,
            )
        }
    }
