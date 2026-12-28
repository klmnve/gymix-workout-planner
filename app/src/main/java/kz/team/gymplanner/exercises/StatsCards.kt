package kz.team.gymplanner.exercises

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.*
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*

/** Немен салыстырылғаны */
private fun against(span: Span, running: Boolean) =
    when (span) {
        Span.DAY ->
            tr(
                "Алдыңғы жаттығумен салыстырғанда",
                "По сравнению с прошлой тренировкой",
                "Compared with the previous workout",
            )
        Span.WEEK ->
            if (running)
                tr(
                    "Өткен аптаның осы күнімен салыстырғанда",
                    "По сравнению с этим же днём прошлой недели",
                    "Compared with this point last week",
                )
            else
                tr(
                    "Алдыңғы аптамен салыстырғанда",
                    "По сравнению с предыдущей неделей",
                    "Compared with the week before",
                )
        Span.MONTH ->
            if (running)
                tr(
                    "Өткен айдың осы күнімен салыстырғанда",
                    "По сравнению с этим же днём прошлого месяца",
                    "Compared with this point last month",
                )
            else
                tr(
                    "Алдыңғы аймен салыстырғанда",
                    "По сравнению с предыдущим месяцем",
                    "Compared with the month before",
                )
        Span.YEAR ->
            if (running)
                tr(
                    "Былтырғы осы күнмен салыстырғанда",
                    "По сравнению с этим же днём прошлого года",
                    "Compared with this point last year",
                )
            else
                tr(
                    "Алдыңғы жылмен салыстырғанда",
                    "По сравнению с предыдущим годом",
                    "Compared with the year before",
                )
    }

/** Аралықтың төрт саны және олардың немен салыстырылғаны */
@Composable
fun SpanSum(g: Gym, span: Span, start: LocalDate, today: LocalDate) = Column {
    val end = span.plus(start, 1)
    val old = remember(g, span, start) { g.before(span, start, today) }
    SumTiles(remember(g, span, start) { g.sum(start, end) }, old)
    if (old != null && old.done > 0)
        Soft(
            against(span, today in start..<end),
            Modifier.padding(top = 8.dp, start = 4.dp),
            MaterialTheme.typography.bodySmall,
        )
}

/** Төрт негізгі сан, өзгерісімен */
@Composable
fun SumTiles(now: Sum, old: Sum?) =
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        @Composable
        fun RowScope.one(icon: Int, m: Metric, label: String) =
            NumberTile(
                icon,
                if (m == Metric.DONE || m == Metric.SETS) "${now.value(m).toInt()}"
                else m.text(now.value(m)),
                label,
                Modifier.weight(1f).fillMaxHeight(),
            ) {
                if (old != null) Change(now.value(m), old.value(m))
            }
        Row(Modifier.height(IntrinsicSize.Max), Arrangement.spacedBy(10.dp)) {
            one(R.drawable.ic_dumbbell, Metric.DONE, tr("Жаттығу", "Тренировки", "Workouts"))
            one(R.drawable.ic_scale, Metric.KG, tr("Көлем", "Объём", "Volume"))
        }
        Row(Modifier.height(IntrinsicSize.Max), Arrangement.spacedBy(10.dp)) {
            one(R.drawable.ic_clock, Metric.TIME, tr("Уақыт", "Время", "Time"))
            one(R.drawable.ic_check, Metric.SETS, tr("Сеттер", "Сеты", "Sets"))
        }
    }

/** Үстінде қосындысы не таңдалған бағанның мәні бар график. Ұзақ уақыт сағатпен көрсетіледі. */
@Composable
fun MetricChart(
    sums: List<Sum>,
    metric: Metric,
    chosen: Int?,
    title: String,
    labels: List<String>,
    now: Int?,
    name: (Int) -> String,
    onPick: (Int?) -> Unit,
) {
    val values = sums.map { it.value(metric) }
    val hours = metric == Metric.TIME && values.max() > 120
    @OptIn(ExperimentalLayoutApi::class)
    FlowRow(Modifier.padding(top = 14.dp), Arrangement.spacedBy(10.dp)) {
        Text(
            metric.text(chosen?.let { values[it] } ?: values.sum()),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
        Soft(title, Modifier.align(Alignment.Bottom).padding(bottom = 3.dp), lines = 1)
    }
    BarChart(
        values.map { if (hours) it / 60 else it },
        labels,
        chosen,
        now,
        { name(it) + ": " + metric.text(values[it]) },
        Modifier.padding(top = 6.dp),
        if (metric != Metric.TIME) ""
        else if (hours) tr(" сағ", " ч", " h") else tr(" мин", " мин", " min"),
        onPick = onPick,
    )
}

/** Жылу картасы: дененің алды мен арты және түсінің мағынасы */
@Composable
fun HeatBody(g: Gym, sets: List<WorkoutSet>, modifier: Modifier = Modifier) =
    Column(modifier) {
        val count =
            remember(g, sets) {
                sets
                    .flatMap { g.links[it.exerciseId].orEmpty().distinct() }
                    .groupingBy { it }
                    .eachCount()
            }
        val most = (count.values.maxOrNull() ?: 1).coerceAtLeast(1)
        BodyPair(
            count.keys.toList(),
            Modifier.fillMaxWidth().height(260.dp),
            if (108 in count) null else count.mapValues { 0.25f + 0.75f * it.value / most },
        )
        Row(
            Modifier.fillMaxWidth().padding(top = 10.dp),
            Arrangement.Center,
            Alignment.CenterVertically,
        ) {
            Soft(tr("аз", "мало", "less"), style = MaterialTheme.typography.bodySmall)
            Box(
                Modifier.padding(horizontal = 8.dp)
                    .width(96.dp)
                    .height(8.dp)
                    .background(
                        Brush.horizontalGradient(listOf(Accent.copy(alpha = 0.2f), Accent)),
                        CircleShape,
                    )
            )
            Soft(tr("көп", "много", "more"), style = MaterialTheme.typography.bodySmall)
        }
    }

/** Радар және оның сандары. now мен old - әр топқа жасалған сет саны, bigParts ретімен */
@Composable
fun BalanceCard(
    now: List<Int>,
    old: List<Int>?,
    nowName: String,
    oldName: String,
    title: String? = null,
) = HomeCard {
    if (title != null) CardHead(title)
    if (now.sum() == 0)
        return@HomeCard Soft(
            tr(
                "Бұл аралықта жаттығу болған жоқ",
                "За этот период тренировок не было",
                "No workouts in this period",
            ),
            Modifier.padding(top = 4.dp),
        )
    val names = bigParts.map { tr(it.kk, it.ru, it.en) }
    val most = maxOf(now.max(), old?.max() ?: 0).toFloat()
    RadarChart(
        names,
        now.map { it / most },
        old?.map { it / most },
        names.zip(now).joinToString(", ") { (n, v) -> "$n: ${setsText(v)}" },
        Modifier.fillMaxWidth().height(if (narrow()) 230.dp else 280.dp),
    )
    if (old != null)
        Legend(
            listOf(ChartBlue to nowName, ChartGrey to oldName),
            Modifier.padding(vertical = 8.dp),
        )
    names.forEachIndexed { i, name ->
        Column {
            HorizontalDivider()
            Row(
                Modifier.fillMaxWidth().padding(vertical = 10.dp).semantics(
                    mergeDescendants = true
                ) {},
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(name, Modifier.weight(1f), fontWeight = FontWeight.Medium)
                if (old != null) {
                    Soft("${old[i]}")
                    Soft("  →  ")
                }
                Text(setsText(now[i]), fontWeight = FontWeight.Bold)
            }
        }
    }
}
