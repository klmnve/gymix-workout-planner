package kz.team.gymplanner.exercises

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import java.time.LocalDate
import kz.team.gymplanner.core.*

/** Жаттығулар анықтамалығы мен статистика беттері */
@Composable
fun ExercisePages(page: Page, g: Gym, go: Guide, today: LocalDate) =
    when (page.kind) {
        Kind.EXERCISES ->
            Box(Modifier.fillMaxSize().safeDrawingPadding()) { ExercisePicker(null, go::back) }
        Kind.EXERCISE -> ExercisePage(page.id.toInt(), go::back, page.key == "result")
        Kind.STATS -> StatsScreen(g, go, today)
        Kind.BALANCE -> BalanceScreen(g, go, today)
        Kind.SETS -> SetsScreen(g, go, today)
        Kind.BODY -> BodyScreen(g, go, today)
        Kind.TOP -> TopScreen(g, go, today)
        Kind.RECORDS -> RecordsScreen(g, go, today)
        else -> {}
    }
