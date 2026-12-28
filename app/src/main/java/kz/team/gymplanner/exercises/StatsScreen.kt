package kz.team.gymplanner.exercises

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.*
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*

/** Статистика: таңдалған аралықтың қорытындысы, графигі, бұлшықеттері және толық беттер */
@Composable
fun StatsScreen(g: Gym, go: Guide, today: LocalDate) {
    var span by rememberSaveable { mutableStateOf(Span.WEEK) }
    var start by rememberSaveable { mutableStateOf(span.start(today)) }
    var seen by rememberSaveable { mutableStateOf(today) }
    if (seen != today) {
        seen = today
        start = g.latest(span, today)
    } // күн ауысса, қазіргі аралық ашылады
    val end = span.plus(start, 1)
    LazyColumn(
        Modifier.fillMaxSize(),
        rememberLazyListState(),
        PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "title") {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        tr("Статистика", "Статистика", "Statistics"),
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                    )
                    if (g.done.isNotEmpty())
                        RoundButton(
                            R.drawable.ic_share,
                            tr("Нәтижемен бөлісу", "Поделиться результатом", "Share the result"),
                            color = MaterialTheme.colorScheme.primary,
                        ) {
                            go.show(Kind.SHARE, date = start, key = span.name)
                        }
                }
                if (g.done.isNotEmpty()) {
                    Segments(spans, span, Modifier.padding(top = 14.dp)) {
                        span = it
                        start = g.latest(it, today)
                    }
                    val back = g.turn(span, start, -1, today)
                    val next = g.turn(span, start, 1, today)
                    Turner(
                        span.title(start),
                        back?.let { { start = it } },
                        next?.let { { start = it } },
                        Modifier.padding(top = 12.dp),
                    )
                }
            }
        }
        if (g.done.isEmpty())
            item(key = "empty") {
                HomeCard {
                    Empty(
                        R.drawable.art_trophy,
                        tr(
                            "Бірінші жаттығудан кейін ашылады",
                            "Откроется после первой тренировки",
                            "Opens after your first workout",
                        ),
                    ) {
                        BrandButton(
                            tr("Жаттығуды таңдау", "Выбрать тренировку", "Choose a workout"),
                            Modifier.padding(top = 14.dp),
                            icon = R.drawable.ic_dumbbell,
                        ) {
                            go.go(Kind.TRAIN)
                        }
                    }
                }
            }
        else {
            item(key = "sum") { SpanSum(g, span, start, today) }
            item(key = "chart") {
                if (span == Span.DAY) DayCard(g, go, start) else VolumeCard(g, span, start, today)
            }
            item(key = "muscles") { MuscleCard(g, start, end) }
            item(key = "more") {
                Column {
                    Section(tr("Толығырақ", "Подробнее", "In detail"))
                    Group {
                        Line(
                            R.drawable.ic_radar,
                            tr("Бұлшықет теңгерімі", "Баланс мышц", "Muscle balance"),
                        ) {
                            go.open(Kind.BALANCE)
                        }
                        Line(
                            R.drawable.ic_bars,
                            tr("Бұлшықетке сеттер", "Сеты по мышцам", "Sets per muscle"),
                        ) {
                            go.open(Kind.SETS)
                        }
                        Line(
                            R.drawable.ic_body,
                            tr("Апталық дене картасы", "Карта тела за неделю", "Weekly body map"),
                        ) {
                            go.open(Kind.BODY)
                        }
                        Line(
                            R.drawable.ic_dumbbell,
                            tr("Негізгі жаттығулар", "Основные упражнения", "Main exercises"),
                        ) {
                            go.open(Kind.TOP)
                        }
                        Line(
                            R.drawable.ic_medal,
                            tr("Жеке рекордтар", "Личные рекорды", "Personal records"),
                        ) {
                            go.open(Kind.RECORDS)
                        }
                        Line(
                            R.drawable.ic_calendar,
                            tr("Ай есебі", "Отчёт за месяц", "Monthly report"),
                        ) {
                            go.open(Kind.MONTH, date = today.withDayOfMonth(1))
                        }
                        Line(
                            R.drawable.ic_scale,
                            tr("Дене салмағы", "Вес тела", "Body weight"),
                            g.body
                                .firstNotNullOfOrNull { it.weightKg }
                                ?.let { trimKg(it) + " " + tr("кг", "кг", "kg") },
                            true,
                        ) {
                            go.open(Kind.MEASURES)
                        }
                    }
                }
            }
        }
    }
}

/** Көлемнің, уақыттың не сеттердің бағанды графигі. Бағанды басса, мәні жоғарыда шығады. */
@Composable
private fun VolumeCard(g: Gym, span: Span, start: LocalDate, today: LocalDate) = HomeCard {
    var metric by rememberSaveable { mutableStateOf(Metric.KG) }
    var chosen by remember(span, start) { mutableStateOf<Int?>(null) }
    val bars = span.bars(start)
    val sums =
        remember(g, span, start) {
            bars.map { g.sum(it, if (span == Span.YEAR) it.plusMonths(1) else it.plusDays(1)) }
        }
    Segments(
        listOf(
            Metric.KG to tr("Көлем", "Объём", "Volume"),
            Metric.TIME to tr("Уақыт", "Время", "Time"),
            Metric.SETS to tr("Сеттер", "Сеты", "Sets"),
        ),
        metric,
    ) {
        metric = it
    }
    fun name(i: Int) =
        if (span == Span.YEAR) monthName(YearMonth.from(bars[i]))
        else fullDay(bars[i].dayOfWeek.value) + ", " + shortDate(bars[i])
    MetricChart(
        sums,
        metric,
        chosen,
        chosen?.let { name(it) } ?: tr("Барлығы", "Всего", "Total"),
        bars.map { d ->
            when (span) {
                Span.YEAR ->
                    if ((d.monthValue - today.monthValue) % 2 == 0)
                        monthName(YearMonth.from(d)).take(3).lowercase()
                    else ""
                Span.MONTH -> if (d.dayOfMonth % 7 == 1) "${d.dayOfMonth}" else ""
                else -> dayNames()[d.dayOfWeek.value - 1]
            }
        },
        bars.indexOfLast { it <= today }.takeIf { today < span.plus(start, 1) },
        ::name,
    ) {
        chosen = it
    }
}

/** Бір күннің жаттығулары мен ең жақсы сеттері */
@Composable
private fun DayCard(g: Gym, go: Guide, day: LocalDate) = HomeCard {
    val sets = remember(g, day) { g.setsIn(day, day.plusDays(1)) }
    if (sets.isEmpty())
        return@HomeCard Soft(
            tr(
                "Бұл күні жаттығу болған жоқ",
                "В этот день тренировок не было",
                "No workouts on this day",
            )
        )
    CardHead(g.byDay[day].orEmpty().map { sessionTitle(it) }.distinct().joinToString(", "))
    sets
        .groupBy { it.exerciseId }
        .forEach { (id, own) ->
            ExerciseRow(
                g.exercises[id],
                setsText(own.size) +
                    " · " +
                    records(own).firstOrNull()?.let { setText(it) }.orEmpty(),
            ) {
                go.open(Kind.EXERCISE, id.toLong(), key = "result")
            }
        }
}

/** Басқанда жаттығудың беті ашылатын жол */
@Composable
fun ExerciseRow(
    e: Exercise?,
    about: String,
    start: @Composable RowScope.() -> Unit = {},
    end: @Composable RowScope.() -> Unit = { Chevron() },
    onClick: () -> Unit,
) =
    Row(
        Modifier.fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        start()
        ExerciseImage(e, 52.dp)
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            FitText(e?.title.orEmpty(), weight = FontWeight.SemiBold)
            Soft(about, Modifier.padding(top = 1.dp))
        }
        end()
    }

/** Қай бұлшықет қанша жұмыс істеді: көбірек сет жасалғаны қоюырақ */
@Composable
private fun MuscleCard(g: Gym, start: LocalDate, end: LocalDate) = HomeCard {
    val sets = remember(g, start, end) { g.setsIn(start, end) }
    CardHead(tr("Жұмыс істеген бұлшықеттер", "Работавшие мышцы", "Muscles trained"))
    if (sets.isEmpty())
        return@HomeCard Soft(
            tr(
                "Бұл аралықта жаттығу болған жоқ",
                "За этот период тренировок не было",
                "No workouts in this period",
            ),
            Modifier.padding(top = 6.dp),
        )
    HeatBody(g, sets, Modifier.padding(top = 12.dp))
}
