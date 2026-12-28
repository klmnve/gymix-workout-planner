package kz.team.gymplanner.exercises

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import java.time.LocalDate
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*

/** Жаттығулар анықтамалығы мен статистика: толық нұсқасын 2-адам қосады */
@Composable
fun ExercisePages(page: Page, g: Gym, go: Guide, today: LocalDate) =
    when (page.kind) {
        Kind.EXERCISES ->
            Box(Modifier.fillMaxSize().safeDrawingPadding()) { ExercisePicker(null, go::back) }
        Kind.EXERCISE -> ExercisePage(page.id.toInt(), go::back)
        else -> Soon(page == go.sheet, go)
    }

/** Уақытша жазу: барлық бет дайын болғанда бұл функция керек болмайды */
@Composable
private fun Soon(sheet: Boolean, go: Guide) {
    val text =
        @Composable {
            Empty(
                R.drawable.art_clipboard,
                tr("Бұл бөлім әзірленіп жатыр", "Раздел в разработке", "Coming soon"),
                tr("Оны 2-адам қосады", "Его добавит участник 2", "Member 2 will add it"),
            )
        }
    if (sheet) FloatSheet(tr("Әзірге жоқ", "Пока нет", "Not ready yet"), null, go::hide) { text() }
    else Box(Modifier.fillMaxSize(), Alignment.Center) { text() }
}
