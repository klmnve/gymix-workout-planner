package kz.team.gymplanner.workout

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import java.io.File
import java.time.LocalDate
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*
import kz.team.gymplanner.exercises.*

/** Тарих: күнтізбесі және жаттығулар тізімі. Әр жаттығуды қайталауға не өшіруге болады. */
@Composable
fun HistoryScreen(g: Gym, go: Guide, today: LocalDate, vm: HistoryViewModel = viewModel()) =
    Column(Modifier.fillMaxSize()) {
        val month by vm.month.collectAsStateWithLifecycle()
        val day by vm.day.collectAsStateWithLifecycle()
        var deleting by remember { mutableStateOf<WorkoutSession?>(null) }
        val shown =
            remember(g, month, day) {
                g.done.filter { s ->
                    dayOf(s.startedAt).let {
                        if (day != null) it == day
                        else it.year == month.year && it.month == month.month
                    }
                }
            }
        TopBar(tr("Жаттығу тарихы", "История тренировок", "Workout history"), go::back)
        LazyColumn(
            Modifier.weight(1f),
            rememberLazyListState(),
            PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "calendar") {
                HistoryCalendar(
                    month,
                    day,
                    today,
                    g.byDay.mapValues { it.value.size },
                    vm::showMonth,
                    vm::pickDay,
                )
            }
            item(key = "title") {
                Ends(
                    {
                        if (day != null)
                            SmallButton(tr("Бүкіл ай", "Весь месяц", "Whole month")) {
                                vm.pickDay(null)
                            }
                    },
                    Modifier.padding(top = 8.dp).heightIn(min = 40.dp),
                ) {
                    Text(
                        (day?.let { dayText(it) } ?: "${monthName(month)} ${month.year}")
                            .replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    if (shown.isNotEmpty())
                        Soft(
                            workouts(shown.size) +
                                " · " +
                                kg(shown.sumOf { volume(g.setsOf(it)) }) +
                                " · " +
                                timeText(shown.sumOf { minutesOf(it) })
                        )
                }
            }
            if (shown.isEmpty())
                item(key = "empty") {
                    Empty(
                        R.drawable.art_calendar,
                        if (g.done.isEmpty())
                            tr("Әзірге жаттығу жоқ", "Тренировок пока нет", "No workouts yet")
                        else if (day != null)
                            tr(
                                "Бұл күні жаттығу болған жоқ",
                                "В этот день тренировок не было",
                                "No workouts on this day",
                            )
                        else
                            tr(
                                "Бұл айда жаттығу болған жоқ",
                                "В этом месяце тренировок не было",
                                "No workouts this month",
                            ),
                    )
                }
            items(shown, key = { it.id }) { s ->
                HistoryCard(g, s, { go.open(Kind.SESSION, s.id) }, { go.repeat(s.id) }) {
                    deleting = s
                }
            }
        }
        deleting?.let { s ->
            DeleteDialog({ deleting = null }) {
                vm.delete(s)
                go.say(tr("Жазба өшірілді", "Запись удалена", "Entry deleted"))
            }
        }
    }

/** Тарихтағы бір жаттығу: күні, уақыты, көлемі, ұзақтығы */
@Composable
private fun HistoryCard(
    g: Gym,
    s: WorkoutSession,
    onOpen: () -> Unit,
    onRepeat: () -> Unit,
    onDelete: () -> Unit,
) =
    Column(
        Modifier.fillMaxWidth()
            .card()
            .clickable(onClickLabel = tr("Толығырақ", "Подробнее", "Details"), onClick = onOpen)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BodyFigure(g.muscles(s), Modifier.size(64.dp, 70.dp))
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(
                    sessionTitle(s),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Soft(
                    dayOf(s.startedAt).let { shortDate(it) + ", " + dayWord(it.dayOfWeek.value) } +
                        " · " +
                        sessionTime(s),
                    Modifier.padding(top = 2.dp),
                )
                if (s.note.isNotBlank())
                    Text(
                        s.note,
                        Modifier.padding(top = 4.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
            }
        }
        s.photo?.let {
            AsyncImage(
                File(it),
                tr("Жаттығу суреті", "Фото тренировки", "Workout photo"),
                Modifier.padding(top = 12.dp)
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop,
            )
        }
        Numbers(
            (s.finishedAt ?: s.startedAt) - s.startedAt,
            g.setsOf(s),
            Modifier.padding(vertical = 12.dp),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SoftButton(
                tr("Қайталау", "Повторить", "Repeat"),
                Modifier.weight(1f),
                MaterialTheme.colorScheme.primary,
                R.drawable.ic_repeat,
                onClick = onRepeat,
            )
            SoftButton(
                tr("Өшіру", "Удалить", "Delete"),
                Modifier.weight(1f),
                MaterialTheme.colorScheme.error,
                R.drawable.ic_delete,
                onClick = onDelete,
            )
        }
    }

@Composable
fun DeleteDialog(onClose: () -> Unit, onYes: () -> Unit) =
    Ask(
        tr("Бұл жазбаны өшіресіз бе?", "Удалить эту запись?", "Delete this entry?"),
        tr(
            "Статистикадан да жоғалады.",
            "Из статистики она тоже исчезнет.",
            "It will leave the statistics too.",
        ),
        tr("Өшіру", "Удалить", "Delete"),
        onClose,
        onYes,
    )
