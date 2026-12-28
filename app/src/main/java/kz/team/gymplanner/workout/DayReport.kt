package kz.team.gymplanner.workout

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*
import kz.team.gymplanner.exercises.*

/** Күннің есебі: сол күні болған жаттығулар, бөлісу және қайталау */
@Composable
fun DayReport(g: Gym, go: Guide, d: LocalDate, today: LocalDate) =
    FloatSheet(
        if (d == today)
            tr(
                "Бүгінгі жаттығу орындалды",
                "Сегодняшняя тренировка выполнена",
                "Today's workout is done",
            )
        else tr("Жаттығу есебі", "Отчёт о тренировке", "Workout report"),
        fullDay(d.dayOfWeek.value) + ", " + shortDate(d),
        go::hide,
        R.drawable.art_trophy,
    ) {
        Column(
            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
            Arrangement.spacedBy(18.dp),
        ) {
            g.byDay[d].orEmpty().forEach { s -> SessionBrief(g, go, s) }
        }
        BrandButton(
            tr("Бөлісу", "Поделиться", "Share"),
            Modifier.padding(top = 12.dp),
            icon = R.drawable.ic_share,
        ) {
            go.show(Kind.SHARE, date = d, key = Span.DAY.name)
        }
    }

/** Бір жаттығудың қысқа есебі: бұлшықеттері, көлемі, уақыты */
@Composable
private fun SessionBrief(g: Gym, go: Guide, s: WorkoutSession) = Column {
    val sets = g.setsOf(s)
    val muscles = g.muscles(s)
    Row(verticalAlignment = Alignment.CenterVertically) {
        BodyFigure(muscles, Modifier.size(104.dp, 112.dp))
        Column(Modifier.weight(1f).padding(start = 14.dp)) {
            Text(
                sessionTitle(s),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            PartsLine(sessionTitle(s), muscles, Modifier.padding(top = 2.dp))
            Soft(sessionTime(s), Modifier.padding(top = 2.dp))
        }
    }
    Row(Modifier.padding(top = 12.dp).height(IntrinsicSize.Max), Arrangement.spacedBy(8.dp)) {
        NumberTile(
            R.drawable.ic_dumbbell,
            kg(volume(sets)),
            tr("Көлем", "Объём", "Volume"),
            Modifier.weight(1f).fillMaxHeight(),
        )
        NumberTile(
            R.drawable.ic_clock,
            timeText(minutesOf(s)),
            tr("Уақыт", "Время", "Time"),
            Modifier.weight(1f).fillMaxHeight(),
        )
        NumberTile(
            R.drawable.ic_check,
            "${sets.size}",
            tr("Сеттер", "Сеты", "Sets"),
            Modifier.weight(1f).fillMaxHeight(),
        )
    }
    Row(Modifier.padding(top = 12.dp), Arrangement.spacedBy(10.dp)) {
        SoftButton(
            tr("Толығырақ", "Подробнее", "Details"),
            Modifier.weight(1f),
            icon = R.drawable.ic_list,
        ) {
            go.open(Kind.SESSION, s.id)
        }
        SoftButton(
            tr("Қайталау", "Повторить", "Repeat"),
            Modifier.weight(1f),
            MaterialTheme.colorScheme.primary,
            R.drawable.ic_repeat,
        ) {
            go.hide()
            go.repeat(s.id)
        }
    }
}
