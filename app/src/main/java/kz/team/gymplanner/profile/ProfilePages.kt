package kz.team.gymplanner.profile

import androidx.compose.runtime.Composable
import java.time.*
import kz.team.gymplanner.core.*

/** Профиль, өлшемдер, ай есебі, баптау және нәтижемен бөлісу */
@Composable
fun ProfilePages(page: Page, g: Gym, go: Guide, today: LocalDate) {
    val day = page.date ?: today
    when (page.kind) {
        Kind.PROFILE -> ProfileScreen(g, go, today)
        Kind.MONTH -> MonthScreen(g, go, YearMonth.from(day), today)
        Kind.MEASURES -> MeasuresScreen(g, go)
        Kind.SETTINGS -> SettingsScreen(g, go)
        Kind.SURVEY ->
            SurveyScreen(
                g.user,
                go::back,
                {
                    go.back()
                    go.say(tr("Сақталды", "Сохранено", "Saved"))
                },
                g.body.firstNotNullOfOrNull { it.weightKg },
                SurveyStep.entries[page.id.toInt()],
            )
        Kind.WEIGHT -> WeightSheet(g, go)
        Kind.SHARE -> ShareSheet(g, go, Span.valueOf(page.key), day, today)
        Kind.PASSWORD -> PasswordSheet(go)
        Kind.LICENSES -> LicensesSheet(go)
        else -> {}
    }
}
