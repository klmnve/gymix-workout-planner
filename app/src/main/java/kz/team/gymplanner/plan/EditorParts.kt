package kz.team.gymplanner.plan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*
import kz.team.gymplanner.exercises.*

@Composable
fun NameField(name: String, onChange: (String) -> Unit) =
    OutlinedTextField(
        name,
        onChange,
        Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        label = { Text(tr("Атауы", "Название", "Name")) },
        placeholder = {
            Text(
                tr(
                    "Мысалы: Аяқ және пресс",
                    "Например: Ноги и пресс",
                    "For example: Legs and abs",
                )
            )
        },
    )

/** Дене бөліктері. Адам суретінде таңдалған бөліктер мен қосылған жаттығулар бірге жанады. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PartsCard(g: Gym, draft: Draft, onToggle: (String) -> Unit) = HomeCard {
    val trained = g.musclesOf(draft.chosen)
    val planned =
        musclesIn(draft.parts).filter { m -> draft.chosen.none { m in g.links[it].orEmpty() } }
    Heading(tr("Қай денені жаттықтырасыз?", "Что тренируем?", "What are you training?"))
    Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        FlowRow(Modifier.weight(1f), Arrangement.spacedBy(8.dp)) {
            bodyParts.forEach { p ->
                FilterChip(
                    p.id in draft.parts,
                    { onToggle(p.id) },
                    { Text(tr(p.kk, p.ru, p.en)) },
                    shape = RoundedCornerShape(12.dp),
                )
            }
        }
        BodyFigure(
            trained + planned,
            Modifier.padding(start = 6.dp).size(if (narrow()) 92.dp else 126.dp, 170.dp),
        )
    }
}

@Composable
fun ExercisesCard(g: Gym, draft: Draft, onChange: (Draft) -> Unit, onAdd: () -> Unit) = HomeCard {
    val chosen = draft.chosen
    Ends({
        if (chosen.isNotEmpty()) {
            val time = estimateMinutes(chosen.size, g.user.restSeconds)
            Soft("${chosen.size} · ~$time\u00A0" + tr("мин", "мин", "min"))
        }
    }) {
        Heading(tr("Жаттығулар", "Упражнения", "Exercises"))
    }
    if (chosen.isEmpty())
        Empty(R.drawable.art_clipboard, tr("Әзірге бос", "Пока пусто", "Nothing here yet"))
    chosen.forEachIndexed { i, id ->
        key(id) {
            ExerciseLine(g.exercises[id]) {
                IconButton({ onChange(draft.moveUp(i)) }, enabled = i > 0) {
                    Icon(
                        painterResource(R.drawable.ic_chevron_down),
                        tr("Жоғары", "Выше", "Up"),
                        Modifier.rotate(180f),
                    )
                }
                IconButton({ onChange(draft.toggle(id)) }) {
                    Icon(
                        painterResource(R.drawable.ic_close),
                        tr("Алып тастау", "Убрать", "Remove"),
                        Modifier.size(20.dp),
                    )
                }
            }
        }
    }
    SoftButton(
        tr("Жаттығу қосу", "Добавить упражнение", "Add exercise"),
        Modifier.padding(top = 8.dp).fillMaxWidth(),
        MaterialTheme.colorScheme.primary,
        R.drawable.ic_add,
        onClick = onAdd,
    )
}

@Composable
fun DaysCard(draft: Draft, onChange: (Set<Int>) -> Unit) = HomeCard {
    Heading(tr("Қай күндері?", "В какие дни?", "On which days?"))
    Soft(
        tr("Апта сайын қайталанады.", "Повторяется каждую неделю.", "Repeats every week."),
        Modifier.padding(top = 2.dp, bottom = 12.dp),
    )
    DayToggles(draft.days.toSet(), onChange)
}

@Composable
fun OnlyFor(date: LocalDate) =
    Soft(
        tr(
            "Тек ${shortDate(date)} күніне қойылады.",
            "Только на ${shortDate(date)}.",
            "Only for ${shortDate(date)}.",
        ),
        Modifier.padding(horizontal = 4.dp),
    )

@Composable
private fun Heading(text: String) =
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

@Composable
fun LeavePopup(canSave: Boolean, onClose: () -> Unit, onLeave: () -> Unit, onSave: () -> Unit) =
    Popup(
        tr("Өзгерістер сақталсын ба?", "Сохранить изменения?", "Save changes?"),
        if (canSave) null
        else
            tr(
                "Сақтау үшін кемінде бір жаттығу керек.",
                "Чтобы сохранить, нужно хотя бы одно упражнение.",
                "You need at least one exercise to save.",
            ),
        onClose,
    ) {
        BrandButton(tr("Сақтау", "Сохранить", "Save"), enabled = canSave, onClick = onSave)
        SoftButton(
            tr("Сақтамау", "Не сохранять", "Don't save"),
            Modifier.fillMaxWidth(),
            MaterialTheme.colorScheme.error,
            onClick = onLeave,
        )
    }

/** Бірнеше күнде тұрған бағдарлама: onPick(true) - тек осы күнге жеке көшірме жасалады */
@Composable
fun WherePopup(date: LocalDate, once: Boolean, onClose: () -> Unit, onPick: (Boolean) -> Unit) =
    Popup(
        tr("Қай жерде өзгертеміз?", "Где изменить?", "Where should it change?"),
        tr(
            "Бұл бағдарлама бірнеше күнде тұр.",
            "Эта программа стоит в нескольких днях.",
            "This routine is used on several days.",
        ),
        onClose,
    ) {
        val day = shortDate(date)
        BrandButton(
            if (once) tr("Тек $day", "Только $day", "Only $day") else everyDay(date.dayOfWeek.value)
        ) {
            onPick(true)
        }
        SoftButton(tr("Барлық күнде", "Во всех днях", "On all days"), Modifier.fillMaxWidth()) {
            onPick(false)
        }
    }
