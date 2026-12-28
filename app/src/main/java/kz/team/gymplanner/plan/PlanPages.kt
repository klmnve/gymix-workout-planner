package kz.team.gymplanner.plan

import androidx.compose.runtime.Composable
import java.time.LocalDate
import kz.team.gymplanner.core.*

/** Басты бет, «Жаттығу» беті, бағдарламалар мен жоспардың терезелері */
@Composable
fun PlanPages(page: Page, g: Gym, go: Guide, today: LocalDate) {
    val day = page.date ?: today
    when (page.kind) {
        Kind.HOME -> HomeScreen(g, go)
        Kind.TRAIN -> TrainScreen(g, go)
        Kind.PROGRAM -> ProgramEditor(g, go, page.id, page.date, page.once)
        Kind.CATALOG -> CatalogScreen(g, go)
        Kind.DATES -> DatesSheet(g, go, today)
        Kind.PLAN -> PlanSheet(g, go, day, today, page.once)
        Kind.DAY -> DaySheet(g, go, day, today)
        Kind.SETUP -> templateOf(page.key)?.let { SetupSheet(g, go, it) }
        Kind.DETAILS -> g.program(page.id)?.let { ProgramSheet(g, go, it) }
        Kind.REMINDER -> ReminderSheet(g.user, go::hide)
        else -> {}
    }
}
