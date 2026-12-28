package kz.team.gymplanner.workout

import androidx.compose.runtime.Composable
import java.time.LocalDate
import kz.team.gymplanner.core.*

/** Күннің есебі. Әзірге тақырыбы ғана, қалғанын 3-адам қосады. */
@Composable
fun DayReport(g: Gym, go: Guide, d: LocalDate, today: LocalDate) =
    FloatSheet(shortDate(d), null, go::hide) {}
