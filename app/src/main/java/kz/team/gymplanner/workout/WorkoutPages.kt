package kz.team.gymplanner.workout

import androidx.compose.runtime.Composable
import java.time.LocalDate
import kz.team.gymplanner.core.*

/** Аяқталған жаттығулардың беттері. Жүріп жатқан жаттығу бөлек ашылады: WorkoutRun.kt */
@Composable
fun WorkoutPages(page: Page, g: Gym, go: Guide, today: LocalDate) {
    when (page.kind) {
        Kind.HISTORY -> HistoryScreen(g, go, today)
        Kind.SESSION -> g.done.firstOrNull { it.id == page.id }?.let { SessionScreen(g, go, it) }
        else -> {}
    }
}
