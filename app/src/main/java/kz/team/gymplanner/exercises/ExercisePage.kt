package kz.team.gymplanner.exercises

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import kz.team.gymplanner.core.*

/** Жаттығудың беті. Әзірге атауы ғана, нұсқауы мен нәтижелерін 2-адам қосады. */
@Composable
fun ExercisePage(
    id: Int,
    onBack: () -> Unit,
    result: Boolean = false,
    onAdd: (() -> Unit)? = null,
) = Column { TopBar(LocalGym.current?.name(id).orEmpty(), onBack) }
