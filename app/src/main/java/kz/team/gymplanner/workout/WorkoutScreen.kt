package kz.team.gymplanner.workout

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*
import kz.team.gymplanner.exercises.*

/** Жүріп жатқан жаттығу. onCollapse - төмен жиыру, onSaved - сақталды не жойылды (null) */
@Composable
fun WorkoutScreen(vm: WorkoutViewModel, onCollapse: () -> Unit, onSaved: (Long?) -> Unit) {
    val session = vm.session.collectAsStateWithLifecycle().value ?: return
    val items = vm.items.collectAsStateWithLifecycle().value ?: return
    val muscles by vm.muscles.collectAsStateWithLifecycle(emptyList())
    val exercises by vm.exercises.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var picking by rememberSaveable { mutableStateOf(false) }
    var replacing by rememberSaveable { mutableStateOf<Int?>(null) }
    var opened by rememberSaveable { mutableStateOf<Int?>(null) } // нұсқауы ашылған жаттығу
    var finishedAt by rememberSaveable { mutableStateOf<Long?>(null) }
    var sheet by remember { mutableStateOf<WorkoutSheet?>(null) }
    var target by remember { mutableStateOf<Int?>(null) } // терезе қай жаттығуға ашылды
    var awake by remember { mutableStateOf(option(context, "keepAwake")) }
    val sets = items.flatMap { it.sets }
    KeepScreenOn(awake)

    if (picking || replacing != null) {
        Box(Modifier.fillMaxSize().safeDrawingPadding()) {
            ExercisePicker(
                { e ->
                    val old = items.firstOrNull { it.id == replacing }
                    if (old != null) vm.replace(old, e.id) else vm.addExercise(e.id)
                },
                {
                    picking = false
                    replacing = null
                },
            )
        }
        return
    }
    finishedAt?.let { end ->
        SaveWorkoutScreen(
            session,
            sets,
            muscles,
            end,
            { finishedAt = null },
            { sheet = WorkoutSheet.DISCARD },
        ) { title, note, photo ->
            vm.finish(title, note, photo, end)
            onSaved(session.id)
        }
        if (sheet == WorkoutSheet.DISCARD)
            DiscardDialog({ sheet = null }) {
                vm.discard()
                onSaved(null)
            }
        return
    }
    opened?.let { id ->
        FullPage { ExercisePage(id, { opened = null }) }
        return
    }
    BackHandler { onCollapse() }

    FullPage {
        WorkoutHeader(sessionTitle(session), onCollapse, { sheet = WorkoutSheet.TIMER }) {
            if (sets.none { it.isDone }) sheet = WorkoutSheet.EMPTY
            else finishedAt = System.currentTimeMillis()
        }
        RestLine(vm.timer)
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "numbers") { NumbersCard(session.startedAt, sets, muscles) }
            if (items.isEmpty()) item(key = "empty") { NoExercises() }
            items(items, key = { it.id }) { item ->
                val actions =
                    BlockActions(
                        {
                            target = item.id
                            sheet = it
                        },
                        { opened = item.id },
                        { replacing = item.id },
                        { vm.unpair(item, items) },
                    )
                ExerciseBlock(item, exercises[item.id], vm, actions)
            }
            item(key = "actions") { BottomActions({ picking = true }) { sheet = it } }
        }
        RestBar(vm.timer)
    }
    sheet?.let { open ->
        WorkoutSheets(
            open,
            vm,
            items,
            items.firstOrNull { it.id == target },
            { id -> exercises[id]?.title.orEmpty() },
            awake,
            {
                awake = it
                saveOption(context, "keepAwake", it)
            },
            onCollapse,
        ) {
            sheet = it
        }
    }
}

/** Жаттығу кезінде экран сөнбейді, жабылғанда бұрынғы қалпына келеді */
@Composable
private fun KeepScreenOn(on: Boolean) {
    val view = LocalView.current
    DisposableEffect(on) {
        view.keepScreenOn = on
        onDispose { view.keepScreenOn = false }
    }
}

@Composable
private fun FullPage(content: @Composable ColumnScope.() -> Unit) =
    Column(
        Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
        content = content,
    )

@Composable
private fun WorkoutHeader(
    title: String,
    onCollapse: () -> Unit,
    onTimer: () -> Unit,
    onFinish: () -> Unit,
) =
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 16.dp),
        Arrangement.spacedBy(10.dp),
        Alignment.CenterVertically,
    ) {
        RoundButton(
            R.drawable.ic_chevron_down,
            tr("Жиыру", "Свернуть", "Minimize"),
            onClick = onCollapse,
        )
        Text(
            title,
            Modifier.weight(1f),
            style =
                if (tight()) MaterialTheme.typography.titleSmall
                else MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        RoundButton(
            R.drawable.ic_timer,
            tr("Таймер мен секундомер", "Таймер и секундомер", "Timer and stopwatch"),
            onClick = onTimer,
        )
        SmallBrandButton(tr("Аяқтау", "Закончить", "Finish"), onClick = onFinish)
    }

/** Уақыты, көлемі, сет саны және жұмыс істеген бұлшықеттер */
@Composable
private fun NumbersCard(startedAt: Long, sets: List<WorkoutSet>, muscles: List<Int>) =
    Row(
        Modifier.fillMaxWidth().card().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1.2f)) {
            StatLabel(tr("Уақыт", "Время", "Time"))
            Elapsed(startedAt)
        }
        Column(Modifier.weight(1f)) {
            StatLabel(tr("Көлем", "Объём", "Volume"))
            StatValue(kg(volume(sets)))
        }
        Column(Modifier.weight(0.7f)) {
            StatLabel(tr("Сеттер", "Сеты", "Sets"))
            StatValue("${sets.count { it.isDone }}/${sets.size}")
        }
        if (!tight()) BodyPair(muscles, Modifier.size(62.dp, 66.dp))
    }

@Composable
private fun NoExercises() = HomeCard {
    Empty(
        R.drawable.art_barbell,
        tr("Бірінші жаттығуды қосыңыз", "Добавьте первое упражнение", "Add your first exercise"),
    )
}

@Composable
private fun BottomActions(onAdd: () -> Unit, onSheet: (WorkoutSheet) -> Unit) =
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BrandButton(
            tr("Жаттығу қосу", "Добавить упражнение", "Add exercise"),
            icon = R.drawable.ic_add,
            onClick = onAdd,
        )
        Row(Modifier.height(IntrinsicSize.Max), Arrangement.spacedBy(12.dp)) {
            SoftButton(
                tr("Баптау", "Настройки", "Settings"),
                Modifier.weight(1f).fillMaxHeight(),
                icon = R.drawable.ic_bell,
            ) {
                onSheet(WorkoutSheet.SETTINGS)
            }
            SoftButton(
                tr("Жаттығуды жою", "Удалить тренировку", "Discard workout"),
                Modifier.weight(1f).fillMaxHeight(),
                MaterialTheme.colorScheme.error,
                R.drawable.ic_delete,
            ) {
                onSheet(WorkoutSheet.DISCARD)
            }
        }
    }

/** Бөлек функция: секунд сайын карта емес, осы жазу ғана қайта салынады */
@Composable
private fun Elapsed(startedAt: Long) {
    val seconds = ((rememberNow() - startedAt) / 1000).coerceAtLeast(0)
    StatValue(workoutTime(seconds), MaterialTheme.colorScheme.primary)
}

@Composable
private fun StatLabel(t: String) =
    Text(
        t,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

@Composable
private fun StatValue(t: String, color: Color = Color.Unspecified) =
    Text(
        t,
        style =
            (if (tight()) MaterialTheme.typography.bodyMedium
                else MaterialTheme.typography.bodyLarge)
                .copy(fontFeatureSettings = EVEN_DIGITS),
        fontWeight = FontWeight.Medium,
        color = color,
        maxLines = 1,
    )

@Composable
fun SmallBrandButton(text: String, enabled: Boolean = true, onClick: () -> Unit) =
    Box(
        Modifier.heightIn(min = 44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(BrandGradient)
            .clickable(enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = if (tight()) 10.dp else 16.dp, vertical = 10.dp),
        Alignment.Center,
    ) {
        Text(
            text,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            style = if (tight()) MaterialTheme.typography.labelLarge else LocalTextStyle.current,
        )
    }
