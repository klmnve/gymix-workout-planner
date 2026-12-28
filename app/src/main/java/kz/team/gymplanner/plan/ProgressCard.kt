package kz.team.gymplanner.plan

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.*
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*
import kz.team.gymplanner.profile.*

/**
 * Басты беттегі прогресс картасы. Әр бөлігі басылады: тарих, ай таңдау, аптаның күндері, айлық
 * есеп, соңғы жаттығуды қайталау. Басқа ай таңдалса, аптаның орнына сол айдың есебі мен күнтізбесі
 * шығады.
 */
@Composable
fun ProgressCard(g: Gym, go: Guide, today: LocalDate, vm: PlanViewModel = viewModel()) {
    val shown by vm.shownMonth.collectAsStateWithLifecycle()
    val month = shown ?: YearMonth.from(today)
    var choosing by remember { mutableStateOf(false) }
    val current = month == YearMonth.from(today)
    val monday = today.minusDays(today.dayOfWeek.value - 1L)
    val r = if (current) g.report(monday, monday.plusDays(6), today) else g.report(month, today)
    val soft = MaterialTheme.colorScheme.onSurfaceVariant

    Section(
        if (current) tr("Апталық прогресс", "Прогресс за неделю", "Weekly progress")
        else tr("Айлық прогресс", "Прогресс за месяц", "Monthly progress")
    ) {
        Pill(tr("Тарих", "История", "History"), R.drawable.ic_history) { go.open(Kind.HISTORY) }
    }
    Column(Modifier.fillMaxWidth().card().padding(top = 16.dp)) {
        Column(Modifier.padding(horizontal = 16.dp)) {
            Ends({ Pill("${monthName(month)} ${month.year}", turn = 0f) { choosing = true } }) {
                CardTitle(
                    R.drawable.ic_calendar,
                    if (current) tr("Осы апта", "Эта неделя", "This week") else monthName(month),
                )
            }
            Row(Modifier.padding(top = 14.dp), Arrangement.spacedBy(16.dp)) {
                Column(Modifier.weight(1f)) {
                    Soft(tr("Жаттығу", "Тренировки", "Workouts"))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (r.norm > 0) "${r.done} / ${r.norm}" else "${r.done}",
                            Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        if (r.norm > 0) Soft("${r.percent}%")
                    }
                    Bar(r.part, Modifier.padding(top = 8.dp))
                }
                Column(Modifier.weight(1.15f)) {
                    Soft(tr("Жалпы көлем", "Общий объём", "Total volume"))
                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        Text(
                            kg(r.kg),
                            Modifier.align(Alignment.CenterVertically).padding(end = 6.dp),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                        Soft(
                            timeText(r.minutes),
                            Modifier.align(Alignment.CenterVertically),
                            MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
            if (current)
                Row(Modifier.fillMaxWidth().padding(top = 18.dp), Arrangement.spacedBy(5.dp)) {
                    (0L..6L).forEach { i ->
                        val d = monday.plusDays(i)
                        WeekTile(g, d, today, Modifier.weight(1f)) { go.show(Kind.DAY, date = d) }
                    }
                }
            else
                Box(Modifier.padding(top = 16.dp)) {
                    MonthDays(g, month, today) { go.show(Kind.DAY, date = it) }
                }
        }
        val m = if (current) g.report(month, today) else r
        Row(
            Modifier.fillMaxWidth()
                .padding(top = 6.dp)
                .clickable(
                    onClickLabel =
                        tr("Айлық есепті ашу", "Открыть отчёт за месяц", "Open the monthly report"),
                    role = Role.Button,
                ) {
                    go.open(Kind.MONTH, date = month.atDay(1))
                }
                .heightIn(min = 50.dp)
                .padding(start = 16.dp, end = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            MaterialTheme.colorScheme.tertiary,
                            fontWeight = FontWeight.Medium,
                        )
                    ) {
                        append(monthName(month))
                    }
                    append(
                        ": " +
                            (if (m.norm > 0) "${m.done} / ${m.norm} (${m.percent}%)"
                            else "${m.done}") +
                            " · " +
                            kg(m.kg)
                    )
                },
                Modifier.weight(1f),
                soft,
                style = MaterialTheme.typography.bodyMedium,
            )
            Chevron()
        }
        g.done.firstOrNull()?.let { last ->
            HorizontalDivider(Modifier.padding(horizontal = 16.dp))
            Row(
                Modifier.fillMaxWidth()
                    .clickable(role = Role.Button) { go.repeat(last.id) }
                    .heightIn(min = 58.dp)
                    .padding(start = 16.dp, end = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    buildAnnotatedString {
                        append(
                            tr("Жаттығуды қайталау", "Повтор тренировки", "Repeat workout") + " "
                        )
                        withStyle(SpanStyle(MaterialTheme.colorScheme.secondary)) {
                            append(
                                dayOf(last.startedAt).let {
                                    "%02d.%02d".format(it.dayOfMonth, it.monthValue)
                                }
                            )
                        }
                    },
                    Modifier.weight(1f).padding(end = 8.dp),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Icon(
                    painterResource(R.drawable.ic_repeat),
                    null,
                    Modifier.padding(end = 8.dp).size(24.dp),
                    soft,
                )
                Chevron()
            }
        } ?: Spacer(Modifier.height(6.dp))
    }
    if (choosing)
        MonthSheet(g, month, today, { choosing = false }) {
            vm.shownMonth.value = it.takeIf { m -> m != YearMonth.from(today) }
            choosing = false
        }
}

/** Аптаның бір күні: орындалса құсбелгі, бүгін болса жарқыраған жиек, алда жоспарланса нүкте */
@Composable
private fun WeekTile(
    g: Gym,
    d: LocalDate,
    today: LocalDate,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val mark = g.mark(d)
    val now = d == today
    val state =
        if (mark == DayMark.DONE) tr("орындалды", "выполнено", "done")
        else if (mark == DayMark.REST) tr("демалыс", "отдых", "rest")
        else if (d < today) tr("жаттығу болмады", "тренировки не было", "no workout")
        else if (mark == DayMark.PLANNED) tr("жоспарда", "в плане", "planned")
        else tr("жоспар жоқ", "нет плана", "no plan")
    Column(
        modifier
            .height(58.dp)
            .tile(now, 12.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) {
                contentDescription = fullDay(d.dayOfWeek.value) + ", $state"
            },
        Arrangement.Center,
        Alignment.CenterHorizontally,
    ) {
        Text(
            dayNames()[d.dayOfWeek.value - 1],
            Modifier.clearAndSetSemantics {},
            softWrap = false,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (now) FontWeight.Bold else FontWeight.Medium,
            color =
                if (now || mark == DayMark.DONE) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (mark == DayMark.DONE)
            Icon(
                painterResource(R.drawable.ic_check),
                null,
                Modifier.padding(top = 3.dp).size(18.dp),
                Green,
            )
        else if (now)
            Box(
                Modifier.padding(top = 7.dp, bottom = 3.dp)
                    .size(8.dp)
                    .background(GlowGradient, CircleShape)
            )
        else if (d > today && mark == DayMark.PLANNED)
            Box(
                Modifier.padding(top = 8.dp, bottom = 3.dp)
                    .size(6.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
            )
    }
}

/** Ай таңдау: келесі айдан бастап алғашқы жаттығуға дейін, кемінде бір жыл */
@Composable
private fun MonthSheet(
    g: Gym,
    chosen: YearMonth,
    today: LocalDate,
    onClose: () -> Unit,
    onPick: (YearMonth) -> Unit,
) =
    FloatSheet(
        tr("Айды таңдаңыз", "Выберите месяц", "Choose a month"),
        null,
        onClose,
        R.drawable.art_calendar,
    ) {
        val now = YearMonth.from(today)
        val first =
            minOf(
                g.done.lastOrNull()?.let { YearMonth.from(dayOf(it.startedAt)) } ?: now,
                now.minusMonths(11),
            )
        val months = remember {
            generateSequence(now.plusMonths(1)) { it.minusMonths(1) }
                .takeWhile { it >= first }
                .toList()
        }
        LazyColumn(
            Modifier.weight(1f, fill = false),
            rememberLazyListState((months.indexOf(chosen) - 1).coerceAtLeast(0)),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(months) { m ->
                val r = remember(g, m) { g.report(m, today) }
                val on = m == chosen
                Row(
                    Modifier.fillMaxWidth()
                        .then(
                            if (on) Modifier.border(2.dp, GlowGradient, RoundedCornerShape(14.dp))
                            else Modifier
                        )
                        .tile()
                        .selectable(on, role = Role.RadioButton) { onPick(m) }
                        .heightIn(min = 56.dp)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("${monthName(m)} ${m.year}", fontWeight = FontWeight.Bold)
                        Soft(
                            if (m > now)
                                tr("Жоспарда", "В плане", "Planned") + ": " + workouts(r.norm)
                            else if (r.done == 0)
                                tr("Жаттығу болмаған", "Тренировок не было", "No workouts")
                            else kg(r.kg) + " · " + timeText(r.minutes),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    if (m <= now && r.norm > 0)
                        Column(Modifier.width(78.dp), horizontalAlignment = Alignment.End) {
                            Text(
                                "${r.done} / ${r.norm}",
                                style = MaterialTheme.typography.labelLarge,
                            )
                            Bar(r.part, Modifier.padding(top = 5.dp))
                        }
                    if (on)
                        Icon(
                            painterResource(R.drawable.ic_check),
                            tr("Таңдалды", "Выбрано", "Selected"),
                            Modifier.padding(start = 10.dp).size(22.dp),
                            Green,
                        )
                }
            }
        }
    }
