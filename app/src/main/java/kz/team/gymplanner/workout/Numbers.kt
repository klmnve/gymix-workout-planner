package kz.team.gymplanner.workout

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kz.team.gymplanner.core.*

/** Жаттығудың үш саны: көлемі, уақыты және орындалған сеттері */
@Composable
fun Numbers(ms: Long, done: List<WorkoutSet>, modifier: Modifier = Modifier) =
    Row(modifier.fillMaxWidth()) {
        val minutes = ms / 60_000
        Number(tr("Көлем", "Объём", "Volume"), kg(volume(done)))
        Number(
            tr("Уақыт", "Время", "Time"),
            spell(if (minutes == 0L) ms / 1000 else minutes * 60),
            MaterialTheme.colorScheme.primary,
        )
        Number(tr("Сеттер", "Сеты", "Sets"), "${done.size}")
    }

@Composable
private fun RowScope.Number(label: String, value: String, color: Color = Color.Unspecified) =
    Column(Modifier.weight(1f)) {
        Soft(label, style = MaterialTheme.typography.labelMedium)
        FitText(
            value,
            Modifier.padding(end = 8.dp),
            color = color,
            weight = FontWeight.Bold,
            lines = 1,
        )
    }
