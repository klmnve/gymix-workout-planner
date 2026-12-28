package kz.team.gymplanner.workout

import androidx.activity.compose.*
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import java.io.File
import kotlinx.coroutines.*
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*
import kz.team.gymplanner.exercises.*
import kz.team.gymplanner.plan.*

/** Жаттығуды аяқтау: атауы, ескертпесі және суреті */
@Composable
fun SaveWorkoutScreen(
    session: WorkoutSession,
    sets: List<WorkoutSet>,
    muscles: List<Int>,
    finishedAt: Long,
    onBack: () -> Unit,
    onDiscard: () -> Unit,
    onSave: (String, String, String?) -> Unit,
) {
    var title by rememberSaveable { mutableStateOf(planName(session.title)) }
    var note by rememberSaveable { mutableStateOf("") }
    var photo by rememberSaveable { mutableStateOf<String?>(null) }
    fun change(now: String?) {
        photo?.let { File(it).delete() } // бұрынғы көшірмесі керек емес
        photo = now
    }
    BackHandler { onBack() }

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).safeDrawingPadding()
    ) {
        TopBar(tr("Жаттығуды сақтау", "Сохранить тренировку", "Save workout"), onBack)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            Arrangement.spacedBy(14.dp),
        ) {
            ResultCard(session, sets, muscles, finishedAt)
            HomeCard {
                PlainField(
                    title,
                    { title = it.take(60) },
                    tr("Жаттығу атауы", "Название тренировки", "Workout name"),
                    MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    true,
                    Modifier,
                )
                HorizontalDivider(Modifier.padding(vertical = 14.dp))
                PlainField(
                    note,
                    { note = it.take(1000) },
                    tr("Жаттығу қалай өтті?", "Как прошла тренировка?", "How did the workout go?"),
                    MaterialTheme.typography.bodyLarge,
                    false,
                    Modifier.heightIn(min = 56.dp),
                )
            }
            WorkoutPhoto(photo, ::change)
            TextButton(
                {
                    change(null)
                    onDiscard()
                },
                Modifier.fillMaxWidth(),
            ) {
                Text(
                    tr("Жаттығуды жою", "Удалить тренировку", "Discard workout"),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
        BrandButton(
            tr("Сақтау", "Сохранить", "Save"),
            Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            icon = R.drawable.ic_check,
        ) {
            onSave(title, note, photo)
        }
    }
}

@Composable
private fun ResultCard(
    session: WorkoutSession,
    sets: List<WorkoutSet>,
    muscles: List<Int>,
    finishedAt: Long,
) = HomeCard {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
                tr("Керемет жұмыс!", "Отличная работа!", "Great work!"),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Soft(sessionDate(session.startedAt), Modifier.padding(top = 2.dp))
        }
        if (!narrow()) Art(R.drawable.art_trophy, 84.dp)
        BodyFigure(muscles, Modifier.size(84.dp, 96.dp))
    }
    val done = sets.filter { it.isDone }
    Numbers(finishedAt - session.startedAt, done, Modifier.padding(top = 14.dp))
}

/** Суреті бар болса, өзі тұрады, жоқ болса, қосу орны. Басылса, телефонның суреттері ашылады. */
@Composable
private fun WorkoutPhoto(photo: String?, onChange: (String?) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var failed by remember { mutableStateOf(false) }
    val change by rememberUpdatedState(onChange)
    val picker =
        rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
            if (uri != null)
                scope.launch {
                    val copy = copyPhoto(context, uri)
                    failed = copy == null
                    if (copy != null) change(copy)
                }
        }
    val pick = { picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }
    if (photo != null) return PickedPhoto(photo, pick) { onChange(null) }
    AddPhoto(pick)
    if (failed)
        Text(
            tr(
                "Сурет ашылмады, басқасын таңдаңыз.",
                "Не удалось открыть фото, выберите другое.",
                "Couldn't open the photo, pick another.",
            ),
            color = MaterialTheme.colorScheme.error,
        )
}

@Composable
private fun AddPhoto(onPick: () -> Unit) {
    val line = MaterialTheme.colorScheme.outline
    Row(
        Modifier.fillMaxWidth()
            .height(110.dp)
            .drawBehind {
                val dash = PathEffect.dashPathEffect(floatArrayOf(18f, 14f))
                drawRoundRect(
                    line,
                    style = Stroke(1.5.dp.toPx(), pathEffect = dash),
                    cornerRadius = CornerRadius(20.dp.toPx()),
                )
            }
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onPick),
        Arrangement.Center,
        Alignment.CenterVertically,
    ) {
        Icon(painterResource(R.drawable.ic_photo), null)
        Text(
            tr("Сурет қосу", "Добавить фото", "Add photo"),
            Modifier.padding(start = 10.dp),
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun PickedPhoto(path: String, onPick: () -> Unit, onRemove: () -> Unit) = Box {
    AsyncImage(
        File(path),
        tr("Жаттығу суреті", "Фото тренировки", "Workout photo"),
        Modifier.fillMaxWidth()
            .heightIn(max = 320.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onPick),
        contentScale = ContentScale.Crop,
    )
    FilledIconButton(
        onRemove,
        Modifier.align(Alignment.TopEnd).padding(8.dp),
        colors = IconButtonDefaults.filledIconButtonColors(Color(0xB3000000), Color.White),
    ) {
        Icon(
            painterResource(R.drawable.ic_close),
            tr("Суретті алып тастау", "Убрать фото", "Remove photo"),
        )
    }
}

@Composable
private fun PlainField(
    value: String,
    onChange: (String) -> Unit,
    hint: String,
    style: TextStyle,
    single: Boolean,
    modifier: Modifier,
) =
    BasicTextField(
        value,
        onChange,
        modifier.fillMaxWidth(),
        textStyle = style.copy(color = MaterialTheme.colorScheme.onSurface),
        singleLine = single,
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = KeyboardOptions(KeyboardCapitalization.Sentences),
        decorationBox = { inner ->
            Box {
                if (value.isEmpty())
                    Text(hint, style = style, color = MaterialTheme.colorScheme.onSurfaceVariant)
                inner()
            }
        },
    )
