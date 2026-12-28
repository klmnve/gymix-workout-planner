package kz.team.gymplanner.workout

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.focus.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*
import kz.team.gymplanner.exercises.*
import kz.team.gymplanner.profile.*

/** Жаттығудың мәзірінен шығатын әрекеттер */
class BlockActions(
    val sheet: (WorkoutSheet) -> Unit,
    val open: () -> Unit,
    val replace: () -> Unit,
    val unpair: () -> Unit,
)

/** Бір жаттығудың картасы: аты, демалысы, ескертпесі және сеттерінің кестесі */
@Composable
fun ExerciseBlock(
    item: WorkoutItem,
    exercise: Exercise?,
    vm: WorkoutViewModel,
    actions: BlockActions,
) {
    var noteOpen by rememberSaveable(item.id) { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().card().padding(top = 12.dp, bottom = 4.dp)) {
        BlockTitle(item, exercise, actions) { vm.remove(item) }
        PinnedNote(item.id)
        BlockPills(item, { actions.sheet(WorkoutSheet.REST) }) { noteOpen = !noteOpen }
        NoteField(item, noteOpen) { vm.update(item.info.copy(note = it)) }
        SetsHead()
        item.sets.forEachIndexed { i, set ->
            key(set.id) {
                SetRow(
                    i + 1,
                    set,
                    item.previous.getOrNull(i),
                    item.hintFor(i),
                    { now ->
                        vm.save(now)
                        val rest = item.info.restSeconds
                        if (now.isDone && !set.isDone && rest > 0) vm.timer.start(rest)
                    },
                    { vm.delete(set) },
                )
            }
        }
        SoftButton(
            tr("Сет қосу", "Добавить сет", "Add set"),
            Modifier.padding(horizontal = 10.dp, vertical = 10.dp).fillMaxWidth(),
            icon = R.drawable.ic_add,
        ) {
            vm.addSet(item.id)
        }
    }
}

/** Суреті мен аты: басылса, нұсқауы ашылады. Оң жағында мәзірі. */
@Composable
private fun BlockTitle(
    item: WorkoutItem,
    exercise: Exercise?,
    actions: BlockActions,
    onRemove: () -> Unit,
) =
    Row(
        Modifier.padding(start = 12.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier.weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .clickable(
                    onClickLabel = tr("Қалай жасалады", "Как делать", "How to do it"),
                    role = Role.Button,
                    onClick = actions.open,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ExerciseImage(exercise, 60.dp, RoundedCornerShape(14.dp))
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(
                    exercise?.title ?: "",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                item.group?.let {
                    Tag(
                        tr("Суперсет", "Суперсет", "Superset") + " $it",
                        MaterialTheme.colorScheme.secondary,
                        Modifier.padding(top = 4.dp),
                    )
                }
            }
        }
        BlockMenu(item.group != null, actions, onRemove)
    }

@Composable
private fun BlockMenu(paired: Boolean, actions: BlockActions, onRemove: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    fun close(act: () -> Unit) = {
        open = false
        act()
    }
    Box {
        IconButton({ open = true }) {
            Icon(painterResource(R.drawable.ic_more), tr("Мәзір", "Меню", "Menu"))
        }
        DropdownMenu(open, { open = false }) {
            MenuLine(
                tr("Жаттығулар ретін өзгерту", "Изменить порядок упражнений", "Reorder exercises"),
                R.drawable.ic_order,
                onClick = close { actions.sheet(WorkoutSheet.ORDER) },
            )
            MenuLine(
                tr("Жаттығуды ауыстыру", "Заменить упражнение", "Replace exercise"),
                R.drawable.ic_replace,
                onClick = close(actions.replace),
            )
            if (paired)
                MenuLine(
                    tr("Суперсеттен шығару", "Убрать из суперсета", "Remove from superset"),
                    R.drawable.ic_add,
                    onClick = close(actions.unpair),
                )
            else
                MenuLine(
                    tr("Суперсет қосу", "Добавить суперсет", "Add to superset"),
                    R.drawable.ic_add,
                    onClick = close { actions.sheet(WorkoutSheet.PAIR) },
                )
            MenuLine(
                tr("Жаттығуды өшіру", "Удалить упражнение", "Remove exercise"),
                R.drawable.ic_close,
                MaterialTheme.colorScheme.error,
                close(onRemove),
            )
        }
    }
}

@Composable
private fun MenuLine(
    text: String,
    icon: Int,
    color: Color = Color.Unspecified,
    onClick: () -> Unit,
) =
    DropdownMenuItem(
        { Text(text, color = color) },
        onClick,
        leadingIcon = {
            val tint = if (color == Color.Unspecified) LocalContentColor.current else color
            Icon(painterResource(icon), null, tint = tint)
        },
    )

/** Жаттығу бетінде өзіне жазған ескертпе: әр тренировкада осында тұрады */
@Composable
private fun PinnedNote(exerciseId: Int) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(Accounts.settingsName(context), 0) }
    val note = prefs.getString("note_$exerciseId", "").orEmpty()
    if (note.isBlank()) return
    Row(Modifier.padding(start = 14.dp, end = 14.dp, top = 10.dp)) {
        Icon(
            painterResource(R.drawable.ic_pin),
            null,
            Modifier.size(20.dp),
            MaterialTheme.colorScheme.primary,
        )
        Text(
            note,
            Modifier.weight(1f).padding(start = 10.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BlockPills(item: WorkoutItem, onRest: () -> Unit, onNote: () -> Unit) =
    FlowRow(
        Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        Arrangement.spacedBy(8.dp),
        Arrangement.spacedBy(8.dp),
    ) {
        val rest = item.info.restSeconds
        Pill(
            tr("Демалыс", "Отдых", "Rest") + ": " + if (rest == 0) "–" else spell(rest.toLong()),
            R.drawable.ic_timer,
            null,
            onClick = onRest,
        )
        Pill(tr("Ескертпе", "Заметка", "Note"), R.drawable.ic_note, null, onClick = onNote)
    }

/** Осы тренировкадағы ескертпе. Жазылған болса, ашылмаса да көрініп тұрады. */
@Composable
private fun NoteField(item: WorkoutItem, open: Boolean, onChange: (String) -> Unit) {
    var note by remember(item.id) { mutableStateOf(item.info.note) }
    val focus = remember { FocusRequester() }
    if (!open && note.isEmpty()) return
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val soft = MaterialTheme.colorScheme.onSurfaceVariant
        Icon(painterResource(R.drawable.ic_note), null, Modifier.size(20.dp), soft)
        BasicTextField(
            note,
            {
                note = it
                onChange(it)
            },
            Modifier.weight(1f).padding(start = 10.dp).heightIn(min = 32.dp).focusRequester(focus),
            textStyle =
                MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (note.isEmpty())
                        Text(
                            tr("Ескертпе жазыңыз", "Добавьте заметку", "Write a note"),
                            color = soft,
                        )
                    inner()
                }
            },
        )
    }
    LaunchedEffect(open) { if (open) runCatching { focus.requestFocus() } }
}

/** Кестенің тақырыбы: бағандарының ені SetRow-мен бірдей болуы керек */
@Composable
private fun SetsHead() =
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
        Arrangement.spacedBy(6.dp),
        Alignment.CenterVertically,
    ) {
        HeadText(tr("СЕТ", "СЕТ", "SET"), Modifier.width(40.dp))
        HeadText(tr("АЛД.", "ПРЕД.", "PREV"), Modifier.weight(1.1f))
        HeadText(tr("КГ", "КГ", "KG"), Modifier.weight(1f))
        HeadText(tr("РЕТ", "ПОВТ.", "REPS"), Modifier.weight(1f))
        Box(Modifier.width(48.dp), Alignment.Center) {
            Icon(
                painterResource(R.drawable.ic_check),
                null,
                Modifier.size(18.dp),
                MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

@Composable
private fun HeadText(text: String, modifier: Modifier) =
    Text(
        text,
        modifier,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        softWrap = false,
    )
