package kz.team.gymplanner.exercises

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*
import kz.team.gymplanner.plan.SyncViewModel

/**
 * Жаттығулар тізімі. onPick = null - тек қарау: басқанда жаттығудың беті ашылады. picked берілсе,
 * бірнеше жаттығу белгіленеді, әйтпесе біреуін басқанда жабылады. only - ұсынылатын бұлшықеттер.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExercisePicker(
    onPick: ((Exercise) -> Unit)?,
    onExit: () -> Unit,
    only: Set<Int> = emptySet(),
    picked: List<Int>? = null,
    vm: ExercisesViewModel = viewModel(),
    sync: SyncViewModel = viewModel(),
) {
    val filter by vm.filter.collectAsStateWithLifecycle()
    val found by vm.found.collectAsStateWithLifecycle()
    val muscles by vm.muscles.collectAsStateWithLifecycle(emptyList())
    val tools by vm.tools.collectAsStateWithLifecycle(emptyList())
    val state by sync.state.collectAsStateWithLifecycle()
    var info by rememberSaveable { mutableStateOf<Int?>(null) } // беті ашық тұрған жаттығу
    var creating by rememberSaveable { mutableStateOf(false) }
    fun close() {
        vm.clear()
        onExit()
    }
    fun pick(e: Exercise) {
        if (onPick == null) info = e.id
        else {
            onPick(e)
            if (picked == null) close()
        }
    }
    LaunchedEffect(Unit) { vm.suggest(only) }
    val scroll = rememberLazyListState()
    // жаңа іздеу әрқашан басынан көрінеді
    LaunchedEffect(found?.filter) { scroll.scrollToItem(0) }
    BackHandler { if (creating) creating = false else close() }
    if (creating)
        return CreateExercise(muscles, tools, { creating = false }) { name, chosen, gear ->
            vm.create(name, chosen, gear)
            vm.clear()
            vm.search(name.trim())
            creating = false
        }
    info?.let { id ->
        val add =
            found?.list?.firstOrNull { it.id == id && onPick != null && it.id !in picked.orEmpty() }
        return ExercisePage(
            id,
            { info = null },
            onAdd =
                add?.let {
                    {
                        info = null
                        pick(it)
                    }
                },
        )
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopBar(tr("Жаттығулар", "Упражнения", "Exercises"), ::close) {
            val create = tr("Жасау", "Создать", "Create")
            if (narrow())
                RoundButton(R.drawable.ic_add, create, color = MaterialTheme.colorScheme.primary) {
                    creating = true
                }
            else SmallButton(create, icon = R.drawable.ic_add) { creating = true }
        }
        Column(
            Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
            Arrangement.spacedBy(10.dp),
        ) {
            SearchField(filter.text, vm::search)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                maxItemsInEachRow = if (wide()) 2 else 1,
            ) {
                Segments(
                    listOf(false to tr("Барлығы", "Все", "All"), true to "Wger API"),
                    filter.wger,
                    Modifier.weight(1f),
                    onPick = vm::showWger,
                )
                Row(
                    Modifier.weight(1f).align(Alignment.CenterVertically),
                    Arrangement.spacedBy(10.dp),
                ) {
                    FilterPills(filter, muscles, tools, vm::pickMuscle, vm::pickTool)
                }
            }
            SyncRow(state, found?.list?.size ?: 0, filter.wger, sync::start)
        }
        val frequent by vm.frequent.collectAsStateWithLifecycle(emptyList())
        val groups by vm.groups.collectAsStateWithLifecycle(emptyMap())
        val now = found
        if (now == null || now.list.isEmpty() && filter.wger && state is SyncState.Loading)
            Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
                CircularProgressIndicator()
            }
        else
            LazyColumn(
                Modifier.weight(1f),
                scroll,
                PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
            ) {
                val quick = onPick != null && picked == null && !filter.wger
                if (quick && filter.text.isBlank() && frequent.isNotEmpty())
                    item(key = "frequent") { Frequent(frequent, ::pick) }
                if (now.list.isEmpty())
                    item(key = "empty") { NothingFound(filter.wger && state is SyncState.Failed) }
                val firstWger = now.list.firstOrNull { it.fromWger() }?.id.takeIf { !filter.wger }
                items(now.list, key = { it.id }) { e ->
                    Column {
                        if (e.id == firstWger)
                            Section(
                                tr(
                                    "Қосымша, Wger тізімі",
                                    "Дополнительно, список Wger",
                                    "More from Wger",
                                )
                            )
                        ExerciseRow(
                            e,
                            groups[e.id]?.let { muscleName(it) },
                            picked?.contains(e.id),
                            if (onPick == null) null else ({ info = e.id }),
                        ) {
                            pick(e)
                        }
                    }
                }
            }
        if (picked != null)
            BrandButton(
                tr("Дайын", "Готово", "Done") + if (picked.isEmpty()) "" else " · ${picked.size}",
                Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                icon = R.drawable.ic_check,
            ) {
                close()
            }
    }
}

@Composable
private fun SearchField(text: String, onText: (String) -> Unit) =
    OutlinedTextField(
        text,
        onText,
        Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        placeholder = { Text(tr("Жаттығу іздеу", "Поиск упражнения", "Search exercise")) },
        leadingIcon = { Icon(painterResource(R.drawable.ic_search), null) },
        trailingIcon =
            if (text.isEmpty()) null
            else
                ({
                    IconButton({ onText("") }) {
                        Icon(
                            painterResource(R.drawable.ic_close),
                            tr("Тазалау", "Очистить", "Clear"),
                            Modifier.size(20.dp),
                        )
                    }
                }),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        colors =
            OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            ),
    )

/** Бұлшықет пен құрал сүзгісі */
@Composable
private fun RowScope.FilterPills(
    filter: Filter,
    muscles: List<Muscle>,
    tools: List<Equipment>,
    onMuscle: (Int?) -> Unit,
    onTool: (Int?) -> Unit,
) {
    var pickingMuscle by remember { mutableStateOf(false) }
    var pickingTool by remember { mutableStateOf(false) }
    val allMuscles = tr("Барлық бұлшықет", "Все мышцы", "All muscles")
    val allTools = tr("Барлық құрал", "Все снаряды", "All equipment")
    val muscle = muscles.firstOrNull { it.id == filter.muscle }?.let { muscleName(it.name) }
    val tool = tools.firstOrNull { it.id == filter.tool }?.let { equipmentName(it.name) }
    val suggested = filter.only.isNotEmpty() && filter.text.isBlank()
    Pill(
        muscle ?: if (suggested) partsTitleOf(filter.only) else allMuscles,
        turn = 0f,
        modifier = Modifier.weight(1f),
    ) {
        pickingMuscle = true
    }
    Pill(tool ?: allTools, turn = 0f, modifier = Modifier.weight(1f)) { pickingTool = true }
    if (pickingMuscle)
        ChoiceSheet(
            tr("Бұлшықет", "Мышца", "Muscle"),
            allMuscles,
            muscles.map { it.id to muscleName(it.name) },
            filter.muscle,
            onMuscle,
        ) {
            pickingMuscle = false
        }
    if (pickingTool)
        ChoiceSheet(
            tr("Құрал-жабдық", "Оборудование", "Equipment"),
            allTools,
            tools.map { it.id to equipmentName(it.name) },
            filter.tool,
            onTool,
        ) {
            pickingTool = false
        }
}

/** Wger тізімінің күйі: жүктелу барысы не қатенің себебі. shown - экрандағы жаттығулар саны */
@Composable
private fun SyncRow(state: SyncState, shown: Int, onlyWger: Boolean, onSync: () -> Unit) {
    when (state) {
        is SyncState.Loading -> {
            val total = state.total
            if (total == null) LinearProgressIndicator(Modifier.fillMaxWidth())
            else LinearProgressIndicator({ state.done / total.toFloat() }, Modifier.fillMaxWidth())
            if (onlyWger)
                Soft(
                    tr("Wger-ден жүктеліп жатыр", "Загружается из Wger", "Loading from Wger") +
                        if (total == null) "" else ": ${state.done} / $total"
                )
        }
        is SyncState.Failed ->
            SyncLine(state.reason.text(shown > 0), tr("Қайталау", "Повторить", "Retry"), onSync)
        SyncState.Done ->
            if (onlyWger) SyncLine(countText(shown), tr("Жаңарту", "Обновить", "Refresh"), onSync)
    }
}

@Composable
private fun SyncLine(text: String, button: String, onClick: () -> Unit) =
    Row(verticalAlignment = Alignment.CenterVertically) {
        Soft(text, Modifier.weight(1f))
        TextButton(onClick) { Text(button) }
    }

/** Жиі жасалатын жаттығулар: бір басу арқылы қосылады */
@Composable
private fun Frequent(list: List<Exercise>, onPick: (Exercise) -> Unit) =
    Column(Modifier.padding(bottom = 10.dp)) {
        Soft(
            tr("Жиі жасайтындарым", "Делаю часто", "My frequent ones"),
            Modifier.padding(bottom = 6.dp),
        )
        Row(Modifier.horizontalScroll(rememberScrollState()), Arrangement.spacedBy(8.dp)) {
            list.forEach { e ->
                Pill(e.title, turn = null, modifier = Modifier.widthIn(max = 220.dp)) { onPick(e) }
            }
        }
    }

/** offline - Wger тізімі бір рет те жүктелмеген */
@Composable
private fun NothingFound(offline: Boolean) =
    if (offline)
        Empty(
            R.drawable.art_barbell,
            tr("Wger тізімі жүктелмеген", "Список Wger не загружен", "The Wger list isn't loaded"),
            tr(
                "Интернетке қосылып, «Қайталау» басыңыз.",
                "Подключитесь к интернету и нажмите «Повторить».",
                "Connect to the internet and tap Retry.",
            ),
        )
    else
        Empty(
            R.drawable.art_barbell,
            tr("Жаттығу табылмады", "Ничего не найдено", "Nothing found"),
            tr(
                "Басқаша жазып көріңіз не өзіңіз жасаңыз.",
                "Напишите иначе или создайте своё.",
                "Try another word or create your own.",
            ),
        )

/**
 * Тізімнің бір жолы. on - белгіленген бе, null болса белгі қойылмайды. onInfo берілсе, оң жағында
 * жаттығудың бетін ашатын батырма тұрады.
 */
@Composable
private fun ExerciseRow(
    e: Exercise,
    muscle: String?,
    on: Boolean?,
    onInfo: (() -> Unit)?,
    onClick: () -> Unit,
) =
    Row(
        Modifier.padding(bottom = 8.dp)
            .fillMaxWidth()
            .then(if (on == true) Modifier.tile(true, 16.dp) else Modifier.card(16.dp))
            .clickable(onClick = onClick)
            .padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ExerciseImage(e, 64.dp)
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(
                e.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            if (muscle != null) Soft(muscle, Modifier.padding(top = 2.dp))
        }
        if (onInfo == null) Chevron(Modifier.padding(end = 2.dp))
        else
            IconButton(onInfo) {
                Icon(
                    painterResource(R.drawable.ic_info),
                    tr("Жаттығу туралы", "Об упражнении", "About the exercise"),
                    Modifier.size(22.dp),
                    MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        if (on != null) PickMark(on)
    }

@Composable
private fun PickMark(on: Boolean) =
    Box(
        Modifier.padding(end = 8.dp)
            .size(28.dp)
            .clip(CircleShape)
            .then(
                if (on) Modifier.background(BrandGradient)
                else Modifier.border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape)
            ),
        Alignment.Center,
    ) {
        if (on)
            Icon(
                painterResource(R.drawable.ic_check),
                tr("Таңдалды", "Выбрано", "Selected"),
                Modifier.size(18.dp),
                Color.White,
            )
    }

/** Тізімнен біреуін таңдайтын терезе */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChoiceSheet(
    title: String,
    all: String,
    options: List<Pair<Int, String>>,
    chosen: Int?,
    onPick: (Int?) -> Unit,
    onClose: () -> Unit,
) =
    FloatSheet(title, null, onClose) {
        FlowRow(
            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
            Arrangement.spacedBy(8.dp),
            Arrangement.spacedBy(8.dp),
        ) {
            (listOf<Pair<Int?, String>>(null to all) + options).forEach { (id, text) ->
                val on = id == chosen
                Box(
                    Modifier.heightIn(min = 46.dp)
                        .tile(on, 14.dp)
                        .selectable(on, role = Role.RadioButton) {
                            onPick(id)
                            onClose()
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    Alignment.Center,
                ) {
                    Text(text, fontWeight = if (on) FontWeight.Bold else FontWeight.Medium)
                }
            }
        }
    }
