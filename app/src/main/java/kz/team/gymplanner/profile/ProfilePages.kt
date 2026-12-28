package kz.team.gymplanner.profile

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*

/** Профиль, өлшемдер, есеп және баптау: оларды 4-адам қосады */
@Composable
fun ProfilePages(page: Page, g: Gym, go: Guide, today: LocalDate) =
    if (page.kind == Kind.PROFILE) Links(go) else Soon(page == go.sheet, go)

/** Профиль дайын болғанша осы жерден 2 және 3-адамның беттері ашылады */
@Composable
private fun Links(go: Guide) =
    Column(
        Modifier.fillMaxSize().padding(16.dp),
        Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Empty(
            R.drawable.art_clipboard,
            tr("Бұл бөлім әзірленіп жатыр", "Раздел в разработке", "Coming soon"),
            tr("Оны 4-адам қосады", "Его добавит участник 4", "Member 4 will add it"),
        )
        SoftButton(tr("Жаттығулар", "Упражнения", "Exercises"), Modifier.fillMaxWidth()) {
            go.open(Kind.EXERCISES)
        }
        SoftButton(
            tr("Жаттығу тарихы", "История тренировок", "Workout history"),
            Modifier.fillMaxWidth(),
        ) {
            go.open(Kind.HISTORY)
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
                tr("Оны 4-адам қосады", "Его добавит участник 4", "Member 4 will add it"),
            )
        }
    if (sheet) FloatSheet(tr("Әзірге жоқ", "Пока нет", "Not ready yet"), null, go::hide) { text() }
    else Box(Modifier.fillMaxSize(), Alignment.Center) { text() }
}
