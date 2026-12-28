package kz.team.gymplanner.plan

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.*
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*
import kz.team.gymplanner.exercises.*

/** «Жаттығуды жоспарлау»: алдымен күнтізбеден күн, содан кейін бағдарлама таңдалады */
@Composable
fun DatesSheet(g: Gym, go: Guide, today: LocalDate) =
    FloatSheet(
        tr("Қай күнге?", "На какой день?", "Which day?"),
        null,
        go::hide,
        R.drawable.art_calendar,
    ) {
        var month by remember { mutableStateOf(YearMonth.from(today)) }
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
            Row(Modifier.padding(bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton(
                    R.drawable.ic_chevron_down,
                    tr("Алдыңғы ай", "Предыдущий месяц", "Previous month"),
                    turn = 90f,
                ) {
                    if (month > YearMonth.from(today)) month = month.minusMonths(1)
                }
                Text(
                    "${monthName(month)} ${month.year}",
                    Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                RoundButton(
                    R.drawable.ic_chevron_down,
                    tr("Келесі ай", "Следующий месяц", "Next month"),
                    turn = -90f,
                ) {
                    if (month < YearMonth.from(today).plusMonths(11)) month = month.plusMonths(1)
                }
            }
            MonthDays(g, month, today, past = false) { go.show(Kind.PLAN, date = it, once = true) }
        }
    }

/** Күнге бағдарлама қою: тек сол күнге немесе апта сайын */
@Composable
fun PlanSheet(
    g: Gym,
    go: Guide,
    d: LocalDate,
    today: LocalDate,
    first: Boolean,
    vm: PlanViewModel = viewModel(),
) =
    FloatSheet(
        fullDay(d.dayOfWeek.value) + ", " + shortDate(d),
        tr("Қай жаттығуды қоямыз?", "Какую тренировку поставить?", "Which workout goes here?"),
        go::hide,
        R.drawable.art_calendar,
    ) {
        val past = d < today
        var once by remember { mutableStateOf(first && !past) }
        val day = d.dayOfWeek.value
        val now = if (once) g.dates[d] else g.plan[day].takeIf { day in g.user.days }
        val text =
            tr("Жоспар жаңарды", "План обновлён", "Plan updated") +
                ": " +
                if (once) shortDate(d) else dayWord(day)
        if (past)
            Soft(
                tr(
                    "Келесі аптадан басталады.",
                    "Начнётся со следующей недели.",
                    "Starts next week.",
                ),
                Modifier.padding(bottom = 12.dp),
            )
        else
            Segments(
                listOf(
                    true to
                        tr("Тек ${shortDate(d)}", "Только ${shortDate(d)}", "Only ${shortDate(d)}"),
                    false to everyDay(day),
                ),
                once,
                Modifier.padding(bottom = 12.dp),
            ) {
                once = it
            }
        Column(
            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
            Arrangement.spacedBy(8.dp),
        ) {
            ProgramChoice(g, now) { p ->
                go.hide()
                vm.assign(d, once, p) { undo -> go.say(text, undo) }
            }
            if (g.programs.isEmpty())
                Action(
                    R.drawable.ic_dumbbell,
                    tr(
                        "Дайын бағдарлама таңдау",
                        "Выбрать готовую программу",
                        "Choose a ready-made program",
                    ),
                ) {
                    go.open(Kind.CATALOG)
                }
            Action(
                R.drawable.ic_edit,
                tr(
                    "Жаттығуларды өзім таңдаймын",
                    "Выбрать упражнения вручную",
                    "I'll choose the exercises",
                ),
            ) {
                go.open(Kind.PROGRAM, date = d, once = once)
            }
            if (now != null)
                Action(
                    R.drawable.ic_close,
                    tr("Жоспардан алып тастау", "Убрать из плана", "Remove from the plan"),
                    MaterialTheme.colorScheme.error,
                ) {
                    go.hide()
                    vm.clear(d, false) { undo -> go.say(text, undo) }
                }
            if (!once && day in g.user.days)
                Action(
                    R.drawable.ic_sleep,
                    tr("Демалыс күні қылу", "Сделать днём отдыха", "Make it a rest day"),
                ) {
                    go.hide()
                    vm.clear(d, true) { undo -> go.say(text, undo) }
                }
        }
    }

/** Әр дүйсенбі / Каждый понедельник */
fun everyDay(day: Int) =
    tr("Әр ", "Кажд", "Every ") +
        if (lang == "ru")
            when (day) {
                3 -> "ую среду"
                5 -> "ую пятницу"
                6 -> "ую субботу"
                7 -> "ое воскресенье"
                else -> "ый " + dayWord(day)
            }
        else dayWord(day)

@Composable
private fun Action(
    icon: Int,
    text: String,
    color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit,
) =
    Row(
        Modifier.fillMaxWidth()
            .tile()
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 54.dp)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), null, Modifier.size(22.dp), color)
        Text(text, Modifier.padding(start = 12.dp), color, fontWeight = FontWeight.SemiBold)
    }

/** Бағдарламалар тізімі: дайын үлгіден алынғандары мен өзі құрғандары бөлек топта тұрады */
@Composable
fun ProgramChoice(g: Gym, chosen: Long?, onPick: (WorkoutProgram) -> Unit) =
    groups(g.programs).forEach { (t, list) ->
        SourceTag(t, Modifier.padding(top = 6.dp))
        list.forEach { p ->
            val on = p.id == chosen
            Row(
                Modifier.fillMaxWidth()
                    .tile(on)
                    .selectable(on, role = Role.RadioButton) { onPick(p) }
                    .heightIn(min = 64.dp)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BodyFigure(g.muscles(p), Modifier.size(52.dp))
                Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                    Text(
                        planName(p.name),
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Soft(g.about(p), style = MaterialTheme.typography.bodySmall)
                }
                if (on)
                    Icon(
                        painterResource(R.drawable.ic_check),
                        tr("Таңдалды", "Выбрано", "Selected"),
                        Modifier.size(22.dp),
                        Green,
                    )
            }
        }
    }
