package kz.team.gymplanner.profile

import androidx.compose.runtime.*
import kz.team.gymplanner.core.*

/** Қосымшаға кіру. Әзірге үлгі профильмен бірден ашылады, тіл мен сауалнаманы 4-адам қосады. */
@Composable
fun Entry(app: @Composable (account: Int) -> Unit) {
    val user by ProfileStore.profile.collectAsState()
    LaunchedEffect(Unit) {
        if (ProfileStore.profile.value == null)
            ProfileStore.profile.value =
                UserProfile("GYMIX", "fit", 170, 1, setOf(1, 3, 5), null, "gym", "m")
    }
    if (user != null) app(1)
}
