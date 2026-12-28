package kz.team.gymplanner.plan

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import java.time.LocalDate
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*

/** Басты бет, «Жаттығу» беті, бағдарламалар мен жоспардың терезелері */
@Composable
fun PlanPages(page: Page, g: Gym, go: Guide, today: LocalDate) {
    val day = page.date ?: today
    when (page.kind) {
        Kind.HOME -> HomeScreen(g, go)
        Kind.TRAIN -> TrainScreen(g, go)
        Kind.CATALOG -> CatalogScreen(g, go)
        Kind.DATES -> DatesSheet(g, go, today)
        Kind.PLAN -> PlanSheet(g, go, day, today, page.once)
        Kind.DAY -> DaySheet(g, go, day, today)
        Kind.SETUP -> templateOf(page.key)?.let { SetupSheet(g, go, it) }
        Kind.DETAILS -> g.program(page.id)?.let { ProgramSheet(g, go, it) }
        Kind.REMINDER -> ReminderSheet(g.user, go::hide)
        else -> Soon(page == go.sheet, go)
    }
}

/** Уақытша жазу: барлық бет дайын болғанда бұл функция керек болмайды */
@Composable
private fun Soon(sheet: Boolean, go: Guide) {
    val text =
        @Composable {
            Empty(
                R.drawable.art_clipboard,
                tr("Бұл бөлім әзірленіп жатыр", "Раздел в разработке", "Coming soon"),
                tr("Оны 1-адам қосады", "Его добавит участник 1", "Member 1 will add it"),
            )
        }
    if (sheet) FloatSheet(tr("Әзірге жоқ", "Пока нет", "Not ready yet"), null, go::hide) { text() }
    else Box(Modifier.fillMaxSize(), Alignment.Center) { text() }
}
