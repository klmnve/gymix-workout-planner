package kz.team.gymplanner.plan

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.dp
import java.time.*
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*
import kz.team.gymplanner.workout.DayReport

/** Күн басылғанда: болған жаттығудың есебі, жоспардағы жаттығу, ал бос күнде бағдарлама таңдау */
@Composable
fun DaySheet(g: Gym, go: Guide, d: LocalDate, today: LocalDate) {
    if (d in g.byDay) return DayReport(g, go, d, today)
    val p = g.programOn(d)
    val title = fullDay(d.dayOfWeek.value) + ", " + shortDate(d)
    if (d < today.minusDays(today.dayOfWeek.value - 1L))
        return FloatSheet(title, null, go::hide) {
            Empty(
                R.drawable.art_calendar,
                tr(
                    "Бұл күні жаттығу болған жоқ",
                    "В этот день тренировок не было",
                    "No workouts on this day",
                ),
            )
        }
    if (p == null || d < today) return PlanSheet(g, go, d, today, false)
    FloatSheet(planName(p.name), title, go::hide) {
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
            ProgramBody(g, p)
        }
        if (d == today)
            BrandButton(
                if (go.active)
                    tr("Жаттығуды жалғастыру", "Продолжить тренировку", "Continue workout")
                else tr("Жаттығуды бастау", "Начать тренировку", "Start workout"),
                Modifier.padding(top = 12.dp),
                icon = R.drawable.ic_play,
            ) {
                go.hide()
                go.start(if (go.active) null else p.id)
            }
        Row(Modifier.padding(top = 10.dp), Arrangement.spacedBy(10.dp)) {
            SoftButton(
                tr("Өзгерту", "Изменить", "Edit"),
                Modifier.weight(1f),
                icon = R.drawable.ic_edit,
            ) {
                go.open(Kind.PROGRAM, p.id, d, once = d in g.dates)
            }
            SoftButton(
                tr("Ауыстыру", "Заменить", "Swap"),
                Modifier.weight(1f),
                icon = R.drawable.ic_swap,
            ) {
                go.show(Kind.PLAN, date = d, once = d in g.dates)
            }
        }
    }
}
