package kz.team.gymplanner.core

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import java.time.*

/** Айдың шағын күнтізбесі: орындалған, жоспарланған және өткізілген күндер */
@Composable
fun MonthDays(
    g: Gym,
    month: YearMonth,
    today: LocalDate,
    chosen: LocalDate? = null,
    past: Boolean = true,
    onDay: (LocalDate) -> Unit,
) = Column {
    val soft = MaterialTheme.colorScheme.onSurfaceVariant
    Row(Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
        dayNames().forEach {
            Text(
                it,
                Modifier.weight(1f),
                textAlign = TextAlign.Center,
                softWrap = false,
                style = MaterialTheme.typography.labelMedium,
                color = soft,
            )
        }
    }
    monthGrid(month).forEach { week ->
        Row(Modifier.fillMaxWidth()) {
            week.forEach { n ->
                if (n == 0) Spacer(Modifier.weight(1f))
                else {
                    val d = month.atDay(n)
                    val done = d in g.byDay
                    val missed = g.missed(d, today)
                    val plan = g.training(d) && d >= today
                    val on = d == chosen
                    val open = past || d >= today
                    val state =
                        if (done) tr("орындалды", "выполнено", "done")
                        else if (missed) tr("өткізілді", "пропущено", "missed")
                        else if (plan) tr("жоспарда", "в плане", "planned") else ""
                    Box(
                        Modifier.weight(1f)
                            .height(44.dp)
                            .clip(CircleShape)
                            .clickable(open, role = Role.Button) { onDay(d) }
                            .semantics {
                                contentDescription =
                                    dayText(d) + if (state.isEmpty()) "" else ", $state"
                                selected = on
                            },
                        Alignment.Center,
                    ) {
                        Box(
                            Modifier.size(36.dp)
                                .then(
                                    if (on)
                                        Modifier.border(2.dp, GlowGradient, CircleShape)
                                            .padding(3.dp)
                                    else Modifier.padding(2.dp)
                                )
                                .then(
                                    if (done) Modifier.background(BrandGradient, CircleShape)
                                    else if (plan)
                                        Modifier.border(
                                            1.5.dp,
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.75f),
                                            CircleShape,
                                        )
                                    else Modifier
                                ),
                            Alignment.Center,
                        ) {
                            Text(
                                "$n",
                                Modifier.clearAndSetSemantics {},
                                softWrap = false,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight =
                                    if (done || on || d == today) FontWeight.Bold
                                    else FontWeight.Normal,
                                color =
                                    if (done) Color.White
                                    else if (d == today) MaterialTheme.colorScheme.secondary
                                    else if (!open) soft.copy(alpha = 0.45f)
                                    else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        if (missed)
                            Box(
                                Modifier.align(Alignment.BottomCenter)
                                    .padding(bottom = 3.dp)
                                    .size(5.dp)
                                    .background(MaterialTheme.colorScheme.outline, CircleShape)
                            )
                    }
                }
            }
        }
    }
}
