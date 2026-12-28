package kz.team.gymplanner.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*

/** Жоғарғы жолақ: демалыстың қалған бөлігі */
@Composable
fun RestLine(timer: WorkoutTimer) {
    val now = if (timer.end != 0L) rememberNow(250) else 0L
    val part = if (timer.end == 0L) 0f else (timer.end - now).toFloat() / (timer.total * 1000f)
    Box(Modifier.fillMaxWidth().height(3.dp).background(MaterialTheme.colorScheme.outlineVariant)) {
        Box(Modifier.fillMaxWidth(part.coerceIn(0f, 1f)).fillMaxHeight().background(BrandGradient))
    }
}

/** Төмендегі демалыс жолағы */
@Composable
fun RestBar(timer: WorkoutTimer) {
    if (timer.end == 0L) return
    val now = rememberNow(250)
    val back =
        if (dark) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.surfaceVariant
    Row(
        Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
            .fillMaxWidth()
            .tile(true, 20.dp)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        Arrangement.spacedBy(8.dp),
        Alignment.CenterVertically,
    ) {
        SoftButton("−15", Modifier.width(60.dp), back = back) { timer.shift(-15) }
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                clock(timer.left(now).toLong()),
                style =
                    MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = EVEN_DIGITS),
                fontWeight = FontWeight.Bold,
                softWrap = false,
            )
            if (!tight())
                Soft(tr("Демалыс", "Отдых", "Rest"), style = MaterialTheme.typography.labelMedium)
        }
        SoftButton("+15", Modifier.width(60.dp), back = back) { timer.shift(15) }
        val skip = tr("Өткізу", "Пропустить", "Skip")
        if (tight()) RoundButton(R.drawable.ic_close, skip) { timer.stop() }
        else SoftButton(skip, back = back) { timer.stop() }
    }
}
