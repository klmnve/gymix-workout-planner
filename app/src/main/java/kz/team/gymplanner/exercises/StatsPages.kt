package kz.team.gymplanner.exercises

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.*
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*

/** Толық беттердегі кезең. days = null - басынан бері */
enum class Period(val days: Long?) {
    MONTH(30),
    QUARTER(90),
    YEAR(365),
    ALL(null),
}

/** Кезеңнің бірінші күні мен соңғы күнінен кейінгі күн */
fun Period.range(g: Gym, today: LocalDate): Pair<LocalDate, LocalDate> =
    (days?.let { today.minusDays(it - 1) } ?: g.byDay.keys.minOrNull() ?: today) to
        today.plusDays(1)

/** Алдындағы дәл сондай кезең, «Барлығы» үшін жоқ */
fun Period.before(today: LocalDate): Pair<LocalDate, LocalDate>? = days?.let {
    today.minusDays(2 * it - 1) to today.minusDays(it - 1)
}

@Composable
private fun Periods(chosen: Period, onPick: (Period) -> Unit) =
    Segments(
        listOf(
            Period.MONTH to tr("30 күн", "30 дней", "30 days"),
            Period.QUARTER to tr("3 ай", "3 мес.", "3 months"),
            Period.YEAR to tr("1 жыл", "1 год", "1 year"),
            Period.ALL to tr("Барлығы", "Всё", "All"),
        ),
        chosen,
        onPick = onPick,
    )

/** Статистиканың толық беті: тақырыбы және айналатын мазмұны */
@Composable
private fun Sheet(title: String, go: Guide, content: @Composable ColumnScope.() -> Unit) =
    Column(Modifier.fillMaxSize()) {
        TopBar(title, go::back)
        Column(
            Modifier.weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 28.dp),
            Arrangement.spacedBy(14.dp),
            content = content,
        )
    }

/** Бұлшықет теңгерімі: алты топтың радары, алдыңғы кезеңмен салыстырылған */
@Composable
fun BalanceScreen(g: Gym, go: Guide, today: LocalDate) =
    Sheet(tr("Бұлшықет теңгерімі", "Баланс мышц", "Muscle balance"), go) {
        var period by rememberSaveable { mutableStateOf(Period.MONTH) }
        val now =
            remember(g, period) {
                period.range(g, today).let { (a, b) -> g.setsIn(a, b) to g.sum(a, b) }
            }
        val old =
            remember(g, period) {
                period
                    .before(today)
                    ?.let { (a, b) -> g.setsIn(a, b) to g.sum(a, b) }
                    ?.takeIf { it.first.isNotEmpty() }
            }
        Periods(period) { period = it }
        BalanceCard(
            bigParts.map { p -> now.first.count { g.trains(it, p) } },
            old?.first?.let { sets -> bigParts.map { p -> sets.count { g.trains(it, p) } } },
            tr("Осы кезең", "Этот период", "This period"),
            tr("Алдыңғы кезең", "Прошлый период", "Previous period"),
        )
        SumTiles(now.second, old?.second)
    }

/** Бұлшықетке сеттер: апта не ай сайын. Топты басса, график сол топқа ауысады. */
@Composable
fun SetsScreen(g: Gym, go: Guide, today: LocalDate) =
    Sheet(tr("Бұлшықетке сеттер", "Сеты по мышцам", "Sets per muscle"), go) {
        var period by rememberSaveable { mutableStateOf(Period.QUARTER) }
        var part by rememberSaveable { mutableStateOf("") } // "" - барлық топ
        var chosen by remember(period, part) { mutableStateOf<Int?>(null) }
        val span = if (period == Period.MONTH || period == Period.QUARTER) Span.WEEK else Span.MONTH
        val starts =
            remember(g, period) {
                val (from, _) = period.range(g, today)
                generateSequence(
                        if (period == Period.YEAR) today.withDayOfMonth(1).minusMonths(11)
                        else span.start(from)
                    ) {
                        span.plus(it, 1)
                    }
                    .takeWhile { it <= today }
                    .toList()
                    .takeLast(24)
            }
        val weeks = remember(g, starts) { starts.map { g.setsIn(it, span.plus(it, 1)) } }
        fun count(id: String) = weeks.map { sets ->
            if (id.isEmpty()) sets.size
            else sets.count { s -> g.trains(s, bigParts.first { it.id == id }) }
        }
        val values = count(part)
        fun name(i: Int) = span.title(starts[i])
        Periods(period) { period = it }
        HomeCard {
            Row(verticalAlignment = Alignment.Bottom) {
                FitText(
                    setsText(chosen?.let { values[it] } ?: values.sum()),
                    Modifier.weight(1f, fill = false),
                    MaterialTheme.typography.headlineSmall,
                    weight = FontWeight.Bold,
                    lines = 1,
                )
                Soft(
                    chosen?.let { name(it) } ?: tr("Барлығы", "Всего", "Total"),
                    Modifier.padding(start = 10.dp, bottom = 3.dp),
                    lines = 1,
                )
            }
            val few = (starts.size + 5) / 6 // жазулар бірінің үстіне бірі түспейді
            BarChart(
                values.map { it.toDouble() },
                starts.mapIndexed { i, d ->
                    if ((starts.lastIndex - i) % few != 0) ""
                    else if (span == Span.WEEK) "%d.%02d".format(d.dayOfMonth, d.monthValue)
                    else monthName(YearMonth.from(d)).take(3).lowercase()
                },
                chosen,
                starts.lastIndex,
                { name(it) + ": " + setsText(values[it]) },
                Modifier.padding(top = 6.dp),
            ) {
                chosen = it
            }
        }
        HomeCard(Modifier) {
            val rows =
                (listOf("" to tr("Барлық бұлшықет", "Все мышцы", "All muscles")) +
                        bigParts.map { it.id to tr(it.kk, it.ru, it.en) })
                    .map { (id, text) -> Triple(id, text, count(id).sum()) }
            val top = rows.drop(1).maxOf { it.third }.coerceAtLeast(1)
            rows.forEachIndexed { i, (id, text, n) ->
                val on = id == part
                Column(
                    Modifier.fillMaxWidth()
                        .then(if (on) Modifier.tile(true) else Modifier)
                        .clip(RoundedCornerShape(14.dp))
                        .selectable(on, role = Role.RadioButton) { part = id }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row {
                        Text(
                            text,
                            Modifier.weight(1f),
                            fontWeight = if (on) FontWeight.Bold else FontWeight.Medium,
                        )
                        Text(setsText(n), fontWeight = FontWeight.Bold)
                    }
                    if (i > 0)
                        Box(
                            Modifier.padding(top = 8.dp)
                                .fillMaxWidth()
                                .height(8.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                        ) {
                            if (n > 0)
                                Box(
                                    Modifier.fillMaxWidth(n.toFloat() / top)
                                        .fillMaxHeight()
                                        .background(ChartBlue, CircleShape)
                                )
                        }
                }
            }
        }
    }

/** Бір аптаның дене картасы: көрсеткілермен апта ауысады */
@Composable
fun BodyScreen(g: Gym, go: Guide, today: LocalDate) =
    Sheet(tr("Апталық дене картасы", "Карта тела за неделю", "Weekly body map"), go) {
        var monday by rememberSaveable { mutableStateOf(Span.WEEK.start(today)) }
        val sets = remember(g, monday) { g.setsIn(monday, monday.plusWeeks(1)) }
        Turner(
            weekText(monday),
            g.turn(Span.WEEK, monday, -1, today)?.let { { monday = it } },
            g.turn(Span.WEEK, monday, 1, today)?.let { { monday = it } },
        )
        HomeCard {
            Row(Modifier.fillMaxWidth().padding(bottom = 14.dp), Arrangement.spacedBy(5.dp)) {
                (0L..6L).forEach { i ->
                    val d = monday.plusDays(i)
                    val done = d in g.byDay
                    Column(
                        Modifier.weight(1f)
                            .tile(d == today, 12.dp)
                            .then(
                                if (done)
                                    Modifier.clickable(role = Role.Button) {
                                        go.show(Kind.DAY, date = d)
                                    }
                                else Modifier
                            )
                            .padding(vertical = 8.dp)
                            .semantics(mergeDescendants = true) {
                                contentDescription =
                                    dayText(d) +
                                        if (done) ", " + tr("орындалды", "выполнено", "done")
                                        else ""
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            dayNames()[i.toInt()],
                            Modifier.clearAndSetSemantics {},
                            MaterialTheme.colorScheme.onSurfaceVariant,
                            softWrap = false,
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Text(
                            "${d.dayOfMonth}",
                            Modifier.clearAndSetSemantics {},
                            softWrap = false,
                            fontWeight = FontWeight.Bold,
                        )
                        Box(Modifier.padding(top = 3.dp).size(18.dp), Alignment.Center) {
                            if (done)
                                Icon(
                                    painterResource(R.drawable.ic_check_circle),
                                    null,
                                    tint = Green,
                                )
                            else
                                Box(
                                    Modifier.size(5.dp)
                                        .background(MaterialTheme.colorScheme.outline, CircleShape)
                                )
                        }
                    }
                }
            }
            if (sets.isEmpty()) {
                BodyPair(emptyList(), Modifier.fillMaxWidth().height(300.dp))
                Soft(
                    tr(
                        "Бұл аптада жаттығу болған жоқ",
                        "На этой неделе тренировок не было",
                        "No workouts this week",
                    ),
                    Modifier.padding(top = 10.dp).fillMaxWidth().wrapContentWidth(),
                )
            } else HeatBody(g, sets)
        }
        if (sets.isNotEmpty())
            HomeCard {
                val names = catalogMuscles.associate { it.id to it.name }
                val rows =
                    sets
                        .flatMap { g.links[it.exerciseId].orEmpty().distinct() }
                        .groupingBy { it }
                        .eachCount()
                        .entries
                        .filter { it.key in names }
                        .sortedByDescending { it.value }
                CardHead(tr("Бұлшықеттер", "Мышцы", "Muscles"))
                rows.forEachIndexed { i, (id, n) ->
                    if (i > 0) HorizontalDivider()
                    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                        Text(
                            muscleName(names.getValue(id)),
                            Modifier.weight(1f),
                            fontWeight = FontWeight.Medium,
                        )
                        Text(setsText(n), fontWeight = FontWeight.Bold)
                    }
                }
            }
    }

/** Негізгі жаттығулар: кезеңде ең жиі жасалғандары */
@Composable
fun TopScreen(g: Gym, go: Guide, today: LocalDate) =
    Sheet(tr("Негізгі жаттығулар", "Основные упражнения", "Main exercises"), go) {
        var period by rememberSaveable { mutableStateOf(Period.MONTH) }
        val list =
            remember(g, period) {
                period
                    .range(g, today)
                    .let { (a, b) -> g.setsIn(a, b) }
                    .groupBy { it.exerciseId }
                    .map { (id, sets) ->
                        Triple(id, sets.distinctBy { it.sessionId }.size, sets.size)
                    }
                    .sortedWith(
                        compareByDescending<Triple<Int, Int, Int>> { it.second }
                            .thenByDescending { it.third }
                    )
                    .take(30)
            }
        Periods(period) { period = it }
        HomeCard {
            if (list.isEmpty())
                Empty(
                    R.drawable.art_dumbbell,
                    tr(
                        "Бұл аралықта жаттығу болған жоқ",
                        "За этот период тренировок не было",
                        "No workouts in this period",
                    ),
                )
            list.forEachIndexed { i, (id, times, sets) ->
                ExerciseRow(
                    g.exercises[id],
                    tr(
                        "$times рет",
                        "$times " + form(times, "раз", "раза", "раз"),
                        if (times == 1) "once" else "$times times",
                    ) + " · " + setsText(sets),
                    {
                        Text(
                            "${i + 1}",
                            Modifier.width(26.dp),
                            MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            softWrap = false,
                        )
                    },
                ) {
                    go.open(Kind.EXERCISE, id.toLong(), key = "result")
                }
            }
        }
    }

/** Жеке рекордтар: әр жаттығудың ең жақсы сеті, соңғы 30 күндегісі белгіленеді */
@Composable
fun RecordsScreen(g: Gym, go: Guide, today: LocalDate) =
    Sheet(tr("Жеке рекордтар", "Личные рекорды", "Personal records"), go) {
        val best = remember(g) { records(g.sets) }
        val days = remember(g) { g.done.associate { it.id to dayOf(it.startedAt) } }
        val small = narrow()
        HomeCard {
            if (best.isEmpty())
                Empty(
                    R.drawable.art_trophy,
                    tr("Рекорд әзірге жоқ", "Рекордов пока нет", "No records yet"),
                )
            best.forEach { s ->
                val day = days[s.sessionId]
                val new = day != null && day > today.minusDays(30)
                ExerciseRow(
                    g.exercises[s.exerciseId],
                    listOfNotNull(
                            if (small) setText(s) else null,
                            day?.let { shortDate(it) },
                            if (new) tr("жаңа", "новый", "new") else null,
                        )
                        .joinToString(" · "),
                    end = {
                        if (small) Chevron()
                        else Tag(setText(s), if (new) Green else MaterialTheme.colorScheme.primary)
                    },
                ) {
                    go.open(Kind.EXERCISE, s.exerciseId.toLong(), key = "result")
                }
            }
        }
    }
