package kz.team.gymplanner.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import java.io.File
import kotlin.math.*
import kotlinx.coroutines.launch
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*
import kz.team.gymplanner.exercises.*

/** Барлық өлшем мен прогресс суреттері */
@Composable
fun MeasuresScreen(g: Gym, go: Guide, vm: BodyViewModel = viewModel()) =
    Column(Modifier.fillMaxSize()) {
        val (photos, list) = remember(g.body) { g.body.partition { it.photoUri != null } }
        var deleting by remember { mutableStateOf<BodyMeasurement?>(null) }
        val addPhoto = photoAdder(go, vm)
        TopBar(tr("Өлшемдер мен фото", "Измерения и фото", "Measurements and photos"), go::back)
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
        ) {
            item(key = "weight") { WeightCard(g.body, g.user.goal, go) }
            item(key = "photos") { Photos(photos, addPhoto) { deleting = it } }
            item(key = "title") {
                Section(tr("Жазбалар", "Записи", "Entries")) { Soft("${list.size}") }
            }
            items(list, key = { it.id }) { m -> EntryRow(m) { deleting = m } }
            if (list.isEmpty())
                item(key = "empty") {
                    HomeCard {
                        Empty(
                            R.drawable.art_scale,
                            tr("Әзірге жазба жоқ", "Записей пока нет", "Nothing logged yet"),
                        )
                    }
                }
        }
        deleting?.let { m ->
            Ask(
                tr("Өшіресіз бе?", "Удалить?", "Delete this?"),
                null,
                tr("Өшіру", "Удалить", "Delete"),
                { deleting = null },
            ) {
                vm.delete(m)
            }
        }
    }

/** Телефонның суреттерін ашатын әрекет: таңдалған сурет көшіріліп, базаға жазылады */
@Composable
private fun photoAdder(go: Guide, vm: BodyViewModel): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val picker =
        rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
            if (uri != null)
                scope.launch {
                    val copy = copyPhoto(context, uri)
                    if (copy == null)
                        go.say(
                            tr(
                                "Сурет ашылмады, басқасын таңдаңыз.",
                                "Не удалось открыть фото, выберите другое.",
                                "Couldn't open the photo, pick another.",
                            )
                        )
                    else
                        vm.save(
                            BodyMeasurement(
                                date = System.currentTimeMillis(),
                                weightKg = null,
                                waistCm = null,
                                photoUri = copy,
                            )
                        ) {
                            go.say(tr("Сурет қосылды", "Фото добавлено", "Photo added"))
                        }
                }
        }
    return { picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }
}

@Composable
private fun Photos(
    photos: List<BodyMeasurement>,
    onAdd: () -> Unit,
    onDelete: (BodyMeasurement) -> Unit,
) = Column {
    Section(tr("Прогресс суреттері", "Фото прогресса", "Progress photos")) {
        SmallButton(tr("Қосу", "Добавить", "Add"), icon = R.drawable.ic_photo, onClick = onAdd)
    }
    if (photos.isEmpty())
        Soft(
            tr(
                "Суреттер тек осы телефонда сақталады.",
                "Фото хранятся только на этом телефоне.",
                "Photos stay on this phone only.",
            )
        )
    else
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(photos, key = { it.id }) { m -> PhotoTile(m) { onDelete(m) } }
        }
}

@Composable
private fun PhotoTile(m: BodyMeasurement, onDelete: () -> Unit) {
    val day = shortDate(dayOf(m.date))
    Column(Modifier.width(128.dp)) {
        Box {
            AsyncImage(
                photo(m.photoUri!!),
                tr("Прогресс суреті", "Фото прогресса", "Progress photo") + ", " + day,
                Modifier.size(128.dp, 170.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentScale = ContentScale.Crop,
            )
            RoundButton(
                R.drawable.ic_close,
                tr("Суретті өшіру", "Удалить фото", "Delete photo"),
                Modifier.align(Alignment.TopEnd).padding(6.dp).size(34.dp),
                onClick = onDelete,
            )
        }
        Soft(
            day + " ${dayOf(m.date).year}",
            Modifier.padding(top = 4.dp),
            MaterialTheme.typography.bodySmall,
        )
    }
}

/** Бір жазба: салмағы, толтырылған өлшемдері және күні */
@Composable
private fun EntryRow(m: BodyMeasurement, onDelete: () -> Unit) =
    Row(
        Modifier.padding(bottom = 10.dp)
            .fillMaxWidth()
            .card(16.dp)
            .padding(start = 14.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                m.weightKg?.let { trimKg(it) + " " + tr("кг", "кг", "kg") }
                    ?: tr("Дене өлшемі", "Замеры тела", "Body sizes"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            val sizes = m.sizes.mapNotNull { (name, v) -> v?.let { name + " " + cm(it) } }
            if (sizes.isNotEmpty())
                Text(
                    sizes.joinToString(" · "),
                    Modifier.padding(top = 2.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            Soft(
                dayText(dayOf(m.date)),
                Modifier.padding(top = 2.dp),
                MaterialTheme.typography.bodySmall,
            )
        }
        IconButton(onDelete) {
            Icon(
                painterResource(R.drawable.ic_delete),
                tr("Өшіру", "Удалить", "Delete"),
                Modifier.size(22.dp),
                MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

/**
 * Бұрынғы нұсқада қосылған суреттер галереядан (content://), жаңалары қосымшаның өз көшірмесінен
 * ашылады
 */
private fun photo(saved: String): Any = if (saved.startsWith("content:")) saved else File(saved)

/** Дене салмағының графигі. Нүктені басса, сол күнгі салмақ шығады. */
@Composable
private fun WeightCard(body: List<BodyMeasurement>, goal: String, go: Guide) = HomeCard {
    val points =
        remember(body) { body.filter { it.weightKg != null }.sortedBy { it.date }.takeLast(40) }
    CardHead(tr("Дене салмағы", "Вес тела", "Body weight")) {
        SmallButton(tr("Жазу", "Записать", "Log"), icon = R.drawable.ic_add) {
            go.show(Kind.WEIGHT)
        }
    }
    if (points.isEmpty())
        return@HomeCard Row(
            Modifier.padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Soft(
                tr(
                    "Салмағыңызды жазсаңыз, график шығады.",
                    "Запишите вес, и появится график.",
                    "Log your weight to see the chart.",
                ),
                Modifier.weight(1f).padding(end = 12.dp),
            )
            Art(R.drawable.art_scale, 84.dp)
        }
    var chosen by remember(points) { mutableStateOf<Int?>(null) }
    val shown = points[chosen ?: points.lastIndex]
    fun text(kg: Double) = trimKg(kg) + " " + tr("кг", "кг", "kg")
    Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.Bottom) {
        Text(
            text(shown.weightKg!!),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        Soft(shortDate(dayOf(shown.date)), Modifier.padding(start = 10.dp, bottom = 3.dp))
    }
    val change = shown.weightKg!! - points[0].weightKg!!
    if (points.size > 1)
        Soft(
            (if (change > 0) "+" else if (change < 0) "−" else "") +
                text(abs((change * 10).roundToInt() / 10.0)) +
                ", " +
                tr(
                    "${shortDate(dayOf(points[0].date))} бастап",
                    "с ${shortDate(dayOf(points[0].date))}",
                    "since ${shortDate(dayOf(points[0].date))}",
                ) +
                " · " +
                tr("Мақсат", "Цель", "Goal") +
                ": " +
                goalName(goal).lowercase()
        )
    LineChart(
        points.map { it.date / 60_000 to it.weightKg!! },
        shortDate(dayOf(points.first().date)) to shortDate(dayOf(points.last().date)),
        chosen,
        tr("Салмақ графигі", "График веса", "Weight chart") +
            ": " +
            text(points.first().weightKg!!) +
            " → " +
            text(points.last().weightKg!!),
        Modifier.padding(top = 10.dp),
    ) {
        chosen = it
    }
}
