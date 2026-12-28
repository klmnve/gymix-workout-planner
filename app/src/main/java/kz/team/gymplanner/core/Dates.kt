package kz.team.gymplanner.core

import androidx.compose.runtime.*
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.*

const val FIRST_YEAR = 2000

fun dayNames() =
    tr("Дс Сс Ср Бс Жм Сб Жс", "Пн Вт Ср Чт Пт Сб Вс", "Mo Tu We Th Fr Sa Su").split(" ")

fun fullDay(d: Int) =
    tr(
            "Дүйсенбі Сейсенбі Сәрсенбі Бейсенбі Жұма Сенбі Жексенбі",
            "Понедельник Вторник Среда Четверг Пятница Суббота Воскресенье",
            "Monday Tuesday Wednesday Thursday Friday Saturday Sunday",
        )
        .split(" ")[d - 1]

/** Сөйлем ортасындағы күн атауы: тек ағылшынша бас әріптен жазылады */
fun dayWord(d: Int) = fullDay(d).let { if (lang == "en") it else it.lowercase() }

fun dayOf(time: Long): LocalDate =
    Instant.ofEpochMilli(time).atZone(ZoneId.systemDefault()).toLocalDate()

/** Айдың торы, дүйсенбіден басталады. 0 - бос ұяшық */
fun monthGrid(m: YearMonth): List<List<Int>> =
    (List(m.atDay(1).dayOfWeek.value - 1) { 0 } + (1..m.lengthOfMonth())).chunked(7) {
        it + List(7 - it.size) { 0 }
    }

private fun format(pattern: String) = DateTimeFormatter.ofPattern(pattern, Locale(lang))

fun monthName(m: YearMonth): String = format("LLLL").format(m).replaceFirstChar { it.uppercase() }

fun dayText(d: LocalDate): String = format("d MMMM yyyy, EEEE").format(d)

/** 27 дек */
fun shortDate(d: LocalDate): String = format("d MMM").format(d).trimEnd('.')

/** 21 – 27 дек не 28 дек – 3 янв */
fun weekText(monday: LocalDate): String =
    monday.plusDays(6).let { end ->
        (if (monday.month == end.month) "${monday.dayOfMonth}" else shortDate(monday)) +
            " – " +
            shortDate(end)
    }

fun dateOf(c: Calendar): LocalDate =
    LocalDate.of(c[Calendar.YEAR], c[Calendar.MONTH] + 1, c[Calendar.DAY_OF_MONTH])

/** Осы аптаның дүйсенбісі, 00:00 */
fun weekStart(now: Calendar): Calendar =
    (now.clone() as Calendar).apply {
        add(Calendar.DAY_OF_MONTH, 1 - isoDay(now))
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

/** 1 - дүйсенбі ... 7 - жексенбі */
fun isoDay(c: Calendar) = (c[Calendar.DAY_OF_WEEK] + 5) % 7 + 1

fun dateText(c: Calendar): String =
    java.text.SimpleDateFormat("EEEE, d MMMM", Locale(lang)).format(c.time).replaceFirstChar {
        it.uppercase()
    }

fun minutesOf(w: WorkoutSession) = ((w.finishedAt ?: w.startedAt) - w.startedAt) / 60_000

/** 2 сағ 46 мин */
fun timeText(minutes: Long) =
    if (minutes < 60) "$minutes " + tr("мин", "мин", "min") else spell(minutes * 60)

fun spell(sec: Long): String {
    val h = sec / 3600
    val m = sec % 3600 / 60
    val s = sec % 60
    val hh = "$h " + tr("сағ", "ч", "h")
    val mm = "$m " + tr("мин", "мин", "min")
    val ss = "$s " + tr("с", "с", "s")
    return if (h > 0 && m > 0) "$hh $mm"
    else if (h > 0) hh else if (m > 0 && s > 0) "$mm $ss" else if (m > 0) mm else ss
}

/** Экранда жүріп тұратын қазіргі уақыт */
@Composable
fun rememberNow(step: Long = 1000): Long {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(step) {
        while (true) {
            delay(step)
            now = System.currentTimeMillis()
        }
    }
    return now
}

/** Экранда тұратын қазіргі күн мен уақыт, жиі жаңарып тұрады */
@Composable
fun rememberClock(): Calendar =
    produceState(Calendar.getInstance()) {
            while (true) {
                delay(20_000)
                value = Calendar.getInstance()
            }
        }
        .value

fun clock(sec: Long) =
    if (sec >= 3600) "%d:%02d:%02d".format(sec / 3600, sec % 3600 / 60, sec % 60)
    else "%d:%02d".format(sec / 60, sec % 60)
