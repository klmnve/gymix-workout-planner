package kz.team.gymplanner.exercises

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Дененің қай жағы мен қай бөлігі көрінеді */
enum class BodyView {
    FRONT,
    BACK,
    LEGS_FRONT,
    LEGS_BACK,
    WHOLE_FRONT,
    WHOLE_BACK,
}

/** Дене суреті. Әзірге орны бос тұрады, бұлшықеттерді 2-адам салады. */
@Composable
fun BodyFigure(
    muscles: List<Int>,
    modifier: Modifier = Modifier,
    view: BodyView = BodyView.WHOLE_FRONT,
    heat: Map<Int, Float>? = null,
    female: Boolean = false,
) = Box(modifier)

/** Дененің алды мен арты қатар */
@Composable
fun BodyPair(
    muscles: List<Int>,
    modifier: Modifier = Modifier,
    heat: Map<Int, Float>? = null,
    female: Boolean = false,
) = Box(modifier)
