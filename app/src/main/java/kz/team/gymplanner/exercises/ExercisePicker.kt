package kz.team.gymplanner.exercises

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kz.team.gymplanner.core.*

/** Жаттығу таңдау. Әзірге жай тізім, іздеу мен сүзгіні 2-адам қосады. */
@Composable
fun ExercisePicker(
    onPick: ((Exercise) -> Unit)?,
    onExit: () -> Unit,
    only: Set<Int> = emptySet(),
    picked: List<Int>? = null,
) = Column {
    val all = LocalGym.current?.exercises?.values?.sortedBy { it.title }.orEmpty()
    TopBar(tr("Жаттығулар", "Упражнения", "Exercises"), onExit)
    LazyColumn {
        items(all, key = { it.id }) { e ->
            val mark = if (picked != null && e.id in picked) "✓ " else ""
            Text(
                mark + e.title,
                Modifier.fillMaxWidth()
                    .clickable(onPick != null) {
                        onPick?.invoke(e)
                        if (picked == null) onExit()
                    }
                    .padding(horizontal = 20.dp, vertical = 14.dp),
            )
        }
    }
}
