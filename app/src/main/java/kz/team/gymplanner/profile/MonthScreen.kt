package kz.team.gymplanner.profile

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import java.time.*
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*
import kz.team.gymplanner.exercises.*

/** Бір айдың есебі: норма, негізгі сандар, жылдық график, күнтізбе және бұлшықет теңгерімі */
@Composable
fun MonthScreen(g: Gym, go: Guide, month: YearMonth, today: LocalDate) {
    val now = YearMonth.from(today)
    val start = month.atDay(1)
    val r = remember(g, month) { g.report(month, today) }
    fun open(m: YearMonth) = go.turn(m.atDay(1))
    Column(Modifier.fillMaxSize()) {
        TopBar(tr("Ай есебі", "Отчёт за месяц", "Monthly report"), go::back) {
            if (r.done > 0)
                RoundButton(
                    R.drawable.ic_share,
                    tr("Нәтижемен бөлісу", "Поделиться результатом", "Share the result"),
                    color = MaterialTheme.colorScheme.primary,
                ) {
                    go.show(Kind.SHARE, date = start, key = Span.MONTH.name)
                }
        }
        Column(
            Modifier.weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 28.dp),
            Arrangement.spacedBy(14.dp),
        ) {
            Turner(
                "${monthName(month)} ${month.year}",
                { open(month.minusMonths(1)) },
                if (month <= now) ({ open(month.plusMonths(1)) }) else null,
            )
            NormCard(r, month, now)
            if (r.done > 0) SpanSum(g, Span.MONTH, start, today)
            YearChart(g, now, month, ::open)
            MonthDaysCard(g, go, month, today)
            if (r.done > 0) MuscleBalance(g, month)
        }
    }
}

/** Айлық норма: орындалған жаттығу саны және жоспардан озып не қалып тұрғаны */
@Composable
private fun NormCard(r: Report, month: YearMonth, now: YearMonth) = HomeCard {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 10.dp)) {
            Soft(tr("Орындалған жаттығу", "Выполнено тренировок", "Workouts done"))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    "${r.done}",
                    fontSize = 44.sp,
                    lineHeight = 48.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                if (r.norm > 0)
                    Soft(
                        " / ${r.norm}",
                        Modifier.padding(bottom = 7.dp),
                        MaterialTheme.typography.titleLarge,
                    )
            }
            if (r.norm > 0) {
                Bar(r.part, Modifier.padding(vertical = 10.dp))
                val pace = r.pace(month, now)
                Text(
                    pace.text(r),
                    color =
                        when (pace) {
                            Pace.REACHED,
                            Pace.AHEAD,
                            Pace.ON_PLAN -> Green
                            Pace.SHORT,
                            Pace.BEHIND -> Amber
                            Pace.FUTURE -> MaterialTheme.colorScheme.primary
                        },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        Art(
            if (r.norm in 1..r.done) R.drawable.art_trophy else R.drawable.art_flame,
            if (narrow()) 76.dp else 96.dp,
        )
    }
}

/** Соңғы 12 айдың бағандары. Баған басылса, сол айдың есебі ашылады. */
@Composable
private fun YearChart(g: Gym, now: YearMonth, month: YearMonth, onOpen: (YearMonth) -> Unit) =
    HomeCard {
        var metric by rememberSaveable { mutableStateOf(Metric.DONE) }
        val months = remember(now) { (11L downTo 0L).map { now.minusMonths(it) } }
        val sums = remember(g, now) { months.map { g.sum(it.atDay(1), it.plusMonths(1).atDay(1)) } }
        val at = months.indexOf(month).takeIf { it >= 0 }
        fun name(i: Int) = monthName(months[i]) + " ${months[i].year}"
        Segments(
            listOf(
                Metric.DONE to tr("Саны", "Число", "Count"),
                Metric.KG to tr("Көлем", "Объём", "Volume"),
                Metric.TIME to tr("Уақыт", "Время", "Time"),
                Metric.SETS to tr("Сеттер", "Сеты", "Sets"),
            ),
            metric,
        ) {
            metric = it
        }
        MetricChart(
            sums,
            metric,
            at,
            at?.let { name(it) } ?: tr("12 айда", "За 12 месяцев", "In 12 months"),
            months.mapIndexed { i, m -> if (i % 2 == 1) monthName(m).take(3).lowercase() else "" },
            at,
            ::name,
        ) {
            it?.let { i -> onOpen(months[i]) }
        }
    }

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MonthDaysCard(g: Gym, go: Guide, month: YearMonth, today: LocalDate) = HomeCard {
    val row = streak(g.byDay.keys, today)
    CardHead(tr("Жаттығу күндері", "Дни тренировок", "Workout days")) {
        if (month == YearMonth.from(today) && row > 0)
            Tag(
                tr(
                    "$row апта қатарынан",
                    "$row нед. подряд",
                    if (row == 1) "1 week in a row" else "$row weeks in a row",
                ),
                Amber,
                icon = R.drawable.ic_flame,
            )
    }
    Spacer(Modifier.height(10.dp))
    MonthDays(g, month, today) { go.show(Kind.DAY, date = it) }
    FlowRow(Modifier.fillMaxWidth().padding(top = 10.dp), Arrangement.spacedBy(16.dp)) {
        Sign(
            Modifier.background(BrandGradient, CircleShape),
            tr("орындалды", "выполнено", "done"),
        )
        Sign(
            Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape),
            tr("жоспарда", "в плане", "planned"),
        )
        Sign(
            Modifier.background(MaterialTheme.colorScheme.outline, CircleShape),
            tr("өткізілді", "пропущено", "missed"),
        )
    }
}

/** Күнтізбедегі белгінің мағынасы */
@Composable
private fun Sign(mark: Modifier, text: String) =
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(12.dp).then(mark))
        Soft(text, Modifier.padding(start = 6.dp), MaterialTheme.typography.bodySmall)
    }

/** Осы ай мен өткен айды салыстыратын радар */
@Composable
private fun MuscleBalance(g: Gym, month: YearMonth) {
    val start = month.atDay(1)
    val sets = remember(g, month) { g.setsIn(start, start.plusMonths(1)) }
    val old = remember(g, month) { g.setsIn(start.minusMonths(1), start) }
    fun count(list: List<WorkoutSet>) = bigParts.map { p -> list.count { g.trains(it, p) } }
    BalanceCard(
        count(sets),
        if (old.isEmpty()) null else count(old),
        monthName(month),
        monthName(month.minusMonths(1)),
        tr("Бұлшықет теңгерімі", "Баланс мышц", "Muscle balance"),
    )
}
