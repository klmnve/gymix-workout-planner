package kz.team.gymplanner.exercises

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kz.team.gymplanner.core.Soft

/** Сызықты график. Әзірге оның сипаттамасы жазылады, өзін 2-адам салады. */
@Composable
fun LineChart(
    points: List<Pair<Long, Double>>,
    ends: Pair<String, String>,
    chosen: Int?,
    about: String,
    modifier: Modifier = Modifier,
    onPick: (Int) -> Unit,
) = Soft(about, modifier)
