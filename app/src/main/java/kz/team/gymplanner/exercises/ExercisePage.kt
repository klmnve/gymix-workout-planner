package kz.team.gymplanner.exercises

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*
import kz.team.gymplanner.profile.*

private enum class Tab {
    HOW,
    RESULT,
    LOG,
}

/**
 * Жаттығудың беті: қалай жасалады, нәтижелерім және тарихы. onAdd берілсе, төменде «Қосу» батырмасы
 * тұрады.
 */
@Composable
fun ExercisePage(
    id: Int,
    onBack: () -> Unit,
    result: Boolean = false,
    onAdd: (() -> Unit)? = null,
) {
    val g = LocalGym.current ?: return
    val e = g.exercises[id] ?: return
    val context = LocalContext.current
    val tries = remember(g, id) { g.attempts(id) }
    var tab by rememberSaveable {
        mutableStateOf(if (result && tries.isNotEmpty()) Tab.RESULT else Tab.HOW)
    }
    val main = g.links[id].orEmpty()
    val helpers = remember(id) { Manual.helpers(context, id) }.filter { it !in main }
    BackHandler { onBack() }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopBar(e.title, onBack)
        Column(
            Modifier.weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 28.dp),
            Arrangement.spacedBy(14.dp),
        ) {
            Motion(e, main)
            Segments(
                listOf(
                    Tab.HOW to tr("Нұсқау", "Как делать", "How to"),
                    Tab.RESULT to tr("Нәтижем", "Результат", "Results"),
                    Tab.LOG to tr("Тарих", "История", "History"),
                ),
                tab,
            ) {
                tab = it
            }
            when (tab) {
                Tab.HOW -> How(e, main, helpers)
                Tab.RESULT -> if (tries.isEmpty()) NoTries() else Results(tries)
                Tab.LOG ->
                    if (tries.isEmpty()) NoTries()
                    else tries.asReversed().forEach { AttemptCard(it) }
            }
        }
        if (onAdd != null)
            BrandButton(
                tr("Қосу", "Добавить", "Add"),
                Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                icon = R.drawable.ic_add,
            ) {
                onAdd()
            }
    }
}

@Composable
private fun NoTries() = HomeCard {
    Empty(
        R.drawable.art_barbell,
        tr(
            "Бұл жаттығуды әлі жасаған жоқсыз",
            "Вы ещё не делали это упражнение",
            "You haven't done this exercise yet",
        ),
    )
}

/** Үлкен сурет: қозғалыстың басы мен соңы кезектесіп көрінеді. Басса, тоқтайды не жалғасады. */
@Composable
private fun Motion(e: Exercise, muscles: List<Int>) {
    val context = LocalContext.current
    val female = ProfileStore.profile.collectAsState().value?.female == true
    val first = remember(e.id, female) { Manual.picture(context, e.id, female, false) }
    val last = remember(e.id, female) { Manual.picture(context, e.id, female, true) }
    val moves = remember(e.id) { first != null && Manual.moves(context, e.id) }
    var end by remember { mutableStateOf(false) }
    var moving by remember { mutableStateOf(moves) }
    LaunchedEffect(moving) {
        while (moving) {
            delay(1300)
            end = !end
        }
    }
    val part by animateFloatAsState(if (end) 1f else 0f, tween(450), label = "motion")
    val shape = RoundedCornerShape(24.dp)
    Box(
        Modifier.fillMaxWidth()
            .height(if (narrow()) 270.dp else 340.dp)
            .clip(shape)
            .background(pictureBack())
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .then(
                if (moves)
                    Modifier.clickable(
                        onClickLabel =
                            if (moving) tr("Тоқтату", "Остановить", "Pause")
                            else tr("Жалғастыру", "Продолжить", "Play"),
                        role = Role.Button,
                    ) {
                        moving = !moving
                    }
                else Modifier
            ),
        Alignment.Center,
    ) {
        if (first == null)
            return@Box if (muscles.isEmpty()) Art(R.drawable.art_dumbbell, 140.dp)
            else BodyPair(muscles, Modifier.fillMaxWidth().fillMaxHeight().padding(18.dp))
        if (!moves) return@Box AsyncImage(first, e.title, Modifier.fillMaxSize().padding(10.dp))
        AsyncImage(
            first,
            e.title,
            Modifier.fillMaxSize().padding(bottom = 34.dp).graphicsLayer { alpha = 1f - part },
        )
        AsyncImage(
            last,
            null,
            Modifier.fillMaxSize().padding(bottom = 34.dp).graphicsLayer { alpha = part },
        )
        Row(
            Modifier.align(Alignment.BottomCenter)
                .padding(12.dp)
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f), CircleShape)
                .padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painterResource(if (moving) R.drawable.ic_pause else R.drawable.ic_play),
                null,
                Modifier.size(16.dp),
                MaterialTheme.colorScheme.onSurfaceVariant,
            )
            listOf(false to tr("Басы", "Начало", "Start"), true to tr("Соңы", "Конец", "End"))
                .forEach { (side, text) ->
                    Text(
                        text,
                        Modifier.padding(start = 10.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color =
                            if (side == end) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                    )
                }
        }
    }
}

/** Қалай жасау керегі: қадамдары, кеңесі, бұлшықеттері және өз ескертпесі */
@Composable
private fun How(e: Exercise, main: List<Int>, helpers: List<Int>) {
    val context = LocalContext.current
    val text = remember(e.id, lang) { Manual.text(context, e.id, lang) }
    if (text != null)
        HomeCard {
            text.steps.forEachIndexed { i, step ->
                Row(Modifier.padding(vertical = 8.dp)) {
                    Box(
                        Modifier.size(28.dp).background(BrandGradient, CircleShape),
                        Alignment.Center,
                    ) {
                        Text(
                            "${i + 1}",
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(step, Modifier.weight(1f).padding(start = 12.dp, top = 2.dp))
                }
            }
            Row(
                Modifier.padding(top = 8.dp)
                    .fillMaxWidth()
                    .background(Amber.copy(alpha = 0.13f), RoundedCornerShape(14.dp))
                    .padding(12.dp)
            ) {
                Icon(painterResource(R.drawable.ic_tip), null, Modifier.size(22.dp), Amber)
                Text(
                    text.tip,
                    Modifier.weight(1f).padding(start = 10.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    else if (e.description.isNotEmpty() && lang == "en") HomeCard { Text(e.description) }
    if (main.isNotEmpty())
        HomeCard {
            val names = catalogMuscles.associate { it.id to it.name }
            CardHead(tr("Жұмыс істейтін бұлшықеттер", "Работающие мышцы", "Muscles worked"))
            Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                BodyPair(
                    main,
                    Modifier.width(if (narrow()) 130.dp else 170.dp).height(180.dp),
                    if (108 in main) null
                    else helpers.associateWith { 0.3f } + main.associateWith { 1f },
                )
                Column(Modifier.weight(1f).padding(start = 14.dp), Arrangement.spacedBy(12.dp)) {
                    @Composable
                    fun part(title: String, list: List<Int>) {
                        val known = list.mapNotNull { names[it] }
                        if (known.isNotEmpty())
                            Column {
                                Soft(title, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    known.joinToString(", ") { muscleName(it) },
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                    }
                    part(tr("Негізгі", "Основные", "Main"), main)
                    part(tr("Көмекші", "Помогают", "Helping"), helpers)
                }
            }
        }
    HomeCard {
        val prefs = remember { context.getSharedPreferences(Accounts.settingsName(context), 0) }
        var note by remember(e.id) { mutableStateOf(prefs.getString("note_${e.id}", "").orEmpty()) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painterResource(R.drawable.ic_pin),
                null,
                Modifier.size(22.dp),
                MaterialTheme.colorScheme.primary,
            )
            BasicTextField(
                note,
                {
                    note = it.take(300)
                    prefs.edit().putString("note_${e.id}", note).apply()
                },
                Modifier.weight(1f).padding(start = 12.dp).heightIn(min = 28.dp),
                textStyle = LocalTextStyle.current.copy(MaterialTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(KeyboardCapitalization.Sentences),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (note.isEmpty())
                            Soft(
                                tr("Өзіңізге ескертпе", "Заметка для себя", "Note to self"),
                                style = LocalTextStyle.current,
                            )
                        inner()
                    }
                },
            )
        }
    }
}
