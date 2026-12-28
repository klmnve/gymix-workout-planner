package kz.team.gymplanner.workout

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import java.time.LocalDate
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*

/** Жаттығу тарихы: оны 3-адам қосады */
@Composable
fun WorkoutPages(page: Page, g: Gym, go: Guide, today: LocalDate) = Soon(page == go.sheet, go)

/** Уақытша жазу: барлық бет дайын болғанда бұл функция керек болмайды */
@Composable
private fun Soon(sheet: Boolean, go: Guide) {
    val text =
        @Composable {
            Empty(
                R.drawable.art_clipboard,
                tr("Бұл бөлім әзірленіп жатыр", "Раздел в разработке", "Coming soon"),
                tr("Оны 3-адам қосады", "Его добавит участник 3", "Member 3 will add it"),
            )
        }
    if (sheet) FloatSheet(tr("Әзірге жоқ", "Пока нет", "Not ready yet"), null, go::hide) { text() }
    else Box(Modifier.fillMaxSize(), Alignment.Center) { text() }
}
