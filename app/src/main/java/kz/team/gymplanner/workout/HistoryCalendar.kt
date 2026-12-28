package kz.team.gymplanner.workout

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.dp
import java.time.*
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*

/**
 * Тарих күнтізбесі. counts - күн -> сол күнгі жаттығу саны. Ай атауын басса, жыл мен ай таңдалады.
 */
@Composable
fun HistoryCalendar(
    month: YearMonth,
    selected: LocalDate?,
    today: LocalDate,
    counts: Map<LocalDate, Int>,
    onMonth: (YearMonth) -> Unit,
    onDay: (LocalDate) -> Unit,
) = HomeCard {
    var choosing by remember { mutableStateOf(false) }
    var year by remember(month) { mutableIntStateOf(month.year) }
    val current = YearMonth.from(today)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Arrow(true, if (choosing) year > FIRST_YEAR else month > YearMonth.of(FIRST_YEAR, 1)) {
            if (choosing) year-- else onMonth(month.minusMonths(1))
        }
        MonthButton(
            if (choosing) "$year" else "${monthName(month)} ${month.year}",
            choosing,
            Modifier.weight(1f),
        ) {
            choosing = !choosing
            year = month.year
        }
        Arrow(false, if (choosing) year < current.year else month < current) {
            if (choosing) year++ else onMonth(month.plusMonths(1))
        }
    }
    if (choosing)
        YearMonths(year, month, current, counts) {
            choosing = false
            onMonth(it)
        }
    else MonthTable(month, selected, today, counts, onDay)
}

@Composable
private fun MonthButton(text: String, open: Boolean, modifier: Modifier, onClick: () -> Unit) =
    Row(
        modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                onClickLabel =
                    tr("Жыл мен айды таңдау", "Выбрать год и месяц", "Pick year and month"),
                role = Role.Button,
                onClick = onClick,
            ),
        Arrangement.Center,
        Alignment.CenterVertically,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Icon(
            painterResource(R.drawable.ic_chevron_down),
            null,
            Modifier.padding(start = 2.dp).size(20.dp).rotate(if (open) 180f else 0f),
            MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

/** Бір жылдың он екі айы, әрқайсысында жаттығу саны */
@Composable
private fun YearMonths(
    year: Int,
    month: YearMonth,
    current: YearMonth,
    counts: Map<LocalDate, Int>,
    onPick: (YearMonth) -> Unit,
) {
    val byMonth =
        counts.entries.groupingBy { YearMonth.from(it.key) }.fold(0) { n, e -> n + e.value }
    (1..12).chunked(if (tight()) 2 else 3).forEach { line ->
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), Arrangement.spacedBy(8.dp)) {
            line.forEach { n ->
                val m = YearMonth.of(year, n)
                MonthTile(m, byMonth[m], m == month, m > current, Modifier.weight(1f)) {
                    onPick(m)
                }
            }
        }
    }
}

@Composable
private fun MonthTile(
    month: YearMonth,
    count: Int?,
    on: Boolean,
    ahead: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) =
    Column(
        modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(12.dp))
            .then(
                if (on) Modifier.background(BrandGradient)
                else Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
            )
            .clickable(!ahead, role = Role.Button, onClick = onClick)
            .padding(4.dp),
        Arrangement.Center,
        Alignment.CenterHorizontally,
    ) {
        Text(
            monthName(month),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color =
                if (on) Color.White
                else if (ahead) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                else MaterialTheme.colorScheme.onSurface,
        )
        if (count != null)
            Text(
                workouts(count),
                maxLines = 1,
                style = MaterialTheme.typography.labelSmall,
                color = if (on) Color.White else MaterialTheme.colorScheme.secondary,
            )
    }

@Composable
private fun MonthTable(
    month: YearMonth,
    selected: LocalDate?,
    today: LocalDate,
    counts: Map<LocalDate, Int>,
    onDay: (LocalDate) -> Unit,
) {
    Row(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp)) {
        dayNames().forEach {
            Text(
                it.uppercase(),
                Modifier.weight(1f),
                textAlign = TextAlign.Center,
                softWrap = false,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    monthGrid(month).forEach { week ->
        Row(Modifier.fillMaxWidth()) {
            week.forEach { n ->
                if (n == 0) Spacer(Modifier.weight(1f))
                else {
                    val day = month.atDay(n)
                    DayCell(day, counts[day] ?: 0, day == selected, today, Modifier.weight(1f)) {
                        onDay(day)
                    }
                }
            }
        }
    }
}

/** Бір күн. Жаттыққан күн толық боялады, бүгін мен таңдалған күннің шеті сызылады. */
@Composable
private fun DayCell(
    day: LocalDate,
    count: Int,
    on: Boolean,
    today: LocalDate,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val done = count > 0
    val ahead = day > today
    val about = dayText(day) + if (done) ", " + workouts(count) else ""
    val ring =
        if (on) Modifier.border(2.dp, colors.primary, CircleShape)
        else if (day == today) Modifier.border(1.5.dp, colors.secondary, CircleShape) else Modifier
    Box(
        modifier
            .height(48.dp)
            .semantics {
                contentDescription = about
                this.selected = on
            }
            .clip(CircleShape)
            .clickable(!ahead, role = Role.Button, onClick = onClick),
        Alignment.Center,
    ) {
        Box(
            Modifier.sizeIn(maxWidth = 42.dp, maxHeight = 42.dp)
                .aspectRatio(1f)
                .then(ring)
                .padding(if (tight()) 2.dp else 4.dp)
                .then(if (done) Modifier.background(BrandGradient, CircleShape) else Modifier),
            Alignment.Center,
        ) {
            Text(
                "${day.dayOfMonth}",
                softWrap = false,
                fontWeight = if (done || on || day == today) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier.clearAndSetSemantics {},
                color =
                    if (done) Color.White
                    else if (ahead) colors.onSurfaceVariant.copy(alpha = 0.45f)
                    else if (day == today) colors.secondary else colors.onSurface,
            )
        }
    }
}

@Composable
private fun Arrow(back: Boolean, enabled: Boolean, onClick: () -> Unit) =
    IconButton(onClick, enabled = enabled) {
        Icon(
            painterResource(R.drawable.ic_chevron_down),
            if (back) tr("Алдыңғы", "Назад", "Previous") else tr("Келесі", "Вперёд", "Next"),
            Modifier.size(28.dp).rotate(if (back) 90f else -90f),
        )
    }
