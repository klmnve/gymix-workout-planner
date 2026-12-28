package kz.team.gymplanner.plan

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.LocalDate
import java.util.*
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*
import kz.team.gymplanner.exercises.*
import kz.team.gymplanner.profile.*

/** Басты бет: келесі жаттығуға дейінгі уақыт, бүгінгі жаттығу, апталық прогресс */
@Composable
fun HomeScreen(g: Gym, go: Guide, sync: SyncViewModel = viewModel()) {
    val state by sync.state.collectAsStateWithLifecycle()
    val account by Accounts.current.collectAsStateWithLifecycle()
    val now = rememberClock()
    val today = dateOf(now)
    LazyColumn(
        Modifier.fillMaxSize(),
        rememberLazyListState(),
        PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 28.dp),
    ) {
        item(key = "hello") {
            Column {
                // домалақ блок, бәрі бір қатарда: сәлемдесу, күні, суреті
                Row(
                    Modifier.fillMaxWidth()
                        .card(32.dp)
                        .clickable(
                            onClickLabel = tr("Профильді ашу", "Открыть профиль", "Open profile"),
                            role = Role.Button,
                        ) {
                            go.go(Kind.PROFILE)
                        }
                        .padding(start = 22.dp, end = 7.dp, top = 7.dp, bottom = 7.dp)
                        .heightIn(min = 50.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FitText(
                        tr("Сәлем", "Привет", "Hi") + ", ${g.user.name}!",
                        Modifier.weight(1f).padding(end = 8.dp),
                        MaterialTheme.typography.titleLarge,
                        weight = FontWeight.ExtraBold,
                        lines = 1,
                    )
                    if (!narrow()) Soft(shortDate(today), Modifier.padding(end = 12.dp), lines = 1)
                    account?.let { Avatar(it.login, it.photo, 50.dp) }
                }
                Box(Modifier.padding(vertical = 12.dp)) { GoalChip(g.user.goal) }
                // бірінші ашылғанда жаттығулар базаға жазылып жатыр
                if (state is SyncState.Loading && g.exercises.isEmpty())
                    LinearProgressIndicator(Modifier.fillMaxWidth().padding(bottom = 12.dp))
            }
        }
        item(key = "next") { NextCard(g, now, today) { go.show(Kind.REMINDER) } }
        item(key = "today") {
            Column {
                TodayTitle(g, go, today)
                TodayCard(g, go, today)
            }
        }
        item(key = "progress") { Column { ProgressCard(g, go, today) } }
    }
}

/** «Бүгінгі жаттығу» жазуы, бағдарлама қойылған болса «Өзгерту» батырмасымен */
@Composable
fun TodayTitle(g: Gym, go: Guide, today: LocalDate) =
    Section(tr("Бүгінгі жаттығу", "Тренировка сегодня", "Today's workout")) {
        if (g.mark(today) == DayMark.PLANNED && !go.active)
            Pill(tr("Өзгерту", "Изменить", "Edit"), R.drawable.ic_edit, null) {
                go.show(Kind.DAY, date = today)
            }
    }

/**
 * Бүгінгі карта: жүріп жатқан, орындалған, демалыс, жоспарсыз не жоспарланған күн. brief -
 * жаттығулар тізімінсіз
 */
@Composable
fun TodayCard(g: Gym, go: Guide, today: LocalDate, brief: Boolean = false) {
    val p = g.programOn(today)
    val mark = g.mark(today)
    if (go.active)
        return StateCard(
            R.drawable.art_stopwatch,
            tr("Жаттығу жүріп жатыр", "Тренировка идёт", "Workout in progress"),
            null,
        ) {
            BrandButton(
                tr("Жалғастыру", "Продолжить", "Continue"),
                Modifier.padding(top = 14.dp),
                icon = R.drawable.ic_play,
            ) {
                go.start(null)
            }
        }
    if (mark == DayMark.DONE)
        return StateCard(
            R.drawable.art_trophy,
            tr(
                "Бүгінгі жаттығу орындалды",
                "Сегодняшняя тренировка выполнена",
                "Today's workout is done",
            ),
            tr("Керемет!", "Отлично!", "Great!"),
        ) {
            SoftButton(
                tr("Есебін көру", "Посмотреть отчёт", "See the report"),
                Modifier.padding(top = 14.dp).fillMaxWidth(),
                icon = R.drawable.ic_list,
            ) {
                go.show(Kind.DAY, date = today)
            }
        }
    if (g.programs.isEmpty())
        return StateCard(
            R.drawable.art_clipboard,
            tr("Неден бастаймыз?", "С чего начать?", "Where to start?"),
            tr(
                "Дайын бағдарлама таңдаңыз не + арқылы өзіңіз құрыңыз.",
                "Выберите готовую программу или создайте свою через +.",
                "Pick a ready-made program or build your own with +.",
            ),
        ) {
            BrandButton(
                tr("Бағдарлама таңдау", "Выбрать программу", "Choose a program"),
                Modifier.padding(top = 14.dp),
                icon = R.drawable.ic_dumbbell,
            ) {
                go.open(Kind.CATALOG)
            }
        }
    if (mark == DayMark.REST)
        return StateCard(
            R.drawable.art_kettlebell,
            tr("Бүгін демалыс", "Сегодня отдых", "Rest day"),
            tr(
                "Бұлшықет демалғанда өседі.",
                "Мышцы растут во время отдыха.",
                "Muscles grow while you rest.",
            ),
        )
    if (p == null)
        return StateCard(
            R.drawable.art_calendar,
            tr(
                "Бүгінге жаттығу қойылмаған",
                "На сегодня тренировка не назначена",
                "Nothing planned for today",
            ),
            null,
        ) {
            BrandButton(
                tr("Жоспарлау", "Запланировать", "Plan it"),
                Modifier.padding(top = 14.dp),
            ) {
                go.show(Kind.PLAN, date = today)
            }
        }

    val list = g.exercisesOf(p)
    HomeCard(
        Modifier.clickable(onClickLabel = tr("Толығырақ", "Подробнее", "Details")) {
            go.show(Kind.DETAILS, p.id)
        }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                IconTile(R.drawable.ic_dumbbell, Accent)
                Text(
                    planName(p.name),
                    Modifier.padding(top = 10.dp),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                PartsLine(planName(p.name), g.muscles(p), Modifier.padding(top = 3.dp))
                Soft(g.about(p), Modifier.padding(top = 3.dp))
            }
            BodyFigure(g.muscles(p), Modifier.size(if (narrow()) 108.dp else 142.dp, 150.dp))
        }
        if (!brief || list.isEmpty())
            HorizontalDivider(Modifier.padding(top = 12.dp, bottom = 6.dp))
        if (list.isEmpty()) {
            Soft(
                tr("Әзірге бос", "Пока пусто", "Nothing here yet"),
                Modifier.padding(vertical = 10.dp),
            )
            BrandButton(
                tr("Жаттығу қосу", "Добавить упражнения", "Add exercises"),
                icon = R.drawable.ic_add,
            ) {
                go.open(Kind.PROGRAM, p.id)
            }
        } else {
            if (!brief) list.forEach { ExerciseLine(g.exercises[it]) }
            StartButton { go.start(p.id) }
        }
    }
}

/** Суреті, түсініктемесі және батырмасы бар карта */
@Composable
private fun StateCard(
    art: Int,
    title: String,
    about: String?,
    button: @Composable () -> Unit = {},
) = HomeCard {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            if (about != null) Soft(about, Modifier.padding(top = 6.dp))
        }
        Art(art, if (narrow()) 76.dp else 100.dp)
    }
    button()
}

/** Бүгінгі картаның қызыл батырмасы */
@Composable
private fun StartButton(onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Button(
        onClick,
        Modifier.padding(top = 12.dp)
            .fillMaxWidth()
            .glow(16.dp, 11.dp, SolidColor(Accent))
            .background(
                Brush.horizontalGradient(listOf(Color(0xFFE8194C), Color(0xFFDC2020))),
                shape,
            )
            .border(1.dp, Color(0xFFFF5A69).copy(alpha = 0.6f), shape)
            .heightIn(min = 56.dp),
        shape = shape,
        colors = ButtonDefaults.buttonColors(Color.Transparent, Color.White),
    ) {
        FitText(
            tr("Жаттығуды бастау", "Начать тренировку", "Start workout"),
            Modifier.weight(1f, fill = false),
            MaterialTheme.typography.titleMedium,
            weight = FontWeight.Bold,
            align = TextAlign.Center,
        )
        Icon(painterResource(R.drawable.ic_play), null, Modifier.padding(start = 10.dp).size(24.dp))
    }
}

/** Келесі жаттығуға дейінгі уақыт. Басса, еске салғыш бапталады. */
@Composable
private fun NextCard(g: Gym, now: Calendar, today: LocalDate, onClick: () -> Unit) {
    val context = LocalContext.current
    val time = g.user.timeMinutes
    val next = nextWorkout(now, g.user.days, time, today in g.byDay, g.dates.keys)
    val shape = RoundedCornerShape(22.dp)
    val fill =
        if (dark) listOf(Color(0xFF3A1A27), Color(0xFF1B2340), Color(0xFF14284A))
        else listOf(Color(0xFFFFE4E7), Color(0xFFEFEBFB), Color(0xFFDCE9FF))
    Row(
        Modifier.fillMaxWidth()
            .clip(shape)
            .background(Brush.linearGradient(fill))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 18.dp, top = 16.dp, bottom = 16.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Soft(tr("Келесі жаттығуға дейін", "До следующей тренировки", "Until next workout"))
            if (next == null)
                Text(
                    tr(
                        "Жаттығу күні таңдалмаған",
                        "Дни тренировок не выбраны",
                        "No training days chosen",
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            else {
                val day = fullDay(isoDay(next))
                Text(
                    if (time == null) day
                    else leftText((next.timeInMillis - now.timeInMillis) / 60_000),
                    Modifier.padding(top = 2.dp),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                )
                val about =
                    listOfNotNull(
                        if (time == null) null
                        else
                            day +
                                ", %d:%02d"
                                    .format(next[Calendar.HOUR_OF_DAY], next[Calendar.MINUTE]),
                        g.programOn(dateOf(next))?.let { planName(it.name) },
                    )
                if (about.isNotEmpty())
                    Text(about.joinToString(" · "), style = MaterialTheme.typography.bodyMedium)
            }
            val off =
                time == null || !NotificationManagerCompat.from(context).areNotificationsEnabled()
            Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painterResource(R.drawable.ic_alarm),
                    null,
                    Modifier.size(18.dp),
                    if (off) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.secondary,
                )
                Soft(
                    if (time == null)
                        tr("Еске салғыш өшірулі", "Напоминание выключено", "Reminder is off")
                    else if (off)
                        tr(
                            "Телефонда хабарламаға рұқсат жоқ",
                            "Уведомления запрещены в телефоне",
                            "Notifications are blocked on this phone",
                        )
                    else
                        tr("Еске саламыз", "Напомним в", "Reminder at") +
                            " %d:%02d"
                                .format(
                                    (time - REMIND_BEFORE + 1440) % 1440 / 60,
                                    (time - REMIND_BEFORE + 1440) % 60,
                                ),
                    Modifier.padding(start = 6.dp),
                    MaterialTheme.typography.bodySmall,
                )
            }
        }
        Art(R.drawable.art_dumbbell, if (narrow()) 84.dp else 118.dp)
    }
}

/** Жаттығу уақыты: еске салғыш содан 30 минут бұрын келеді */
@Composable
fun ReminderSheet(user: UserProfile, onClose: () -> Unit) {
    val context = LocalContext.current
    FloatSheet(
        tr("Жаттығу уақыты", "Время тренировки", "Workout time"),
        tr(
            "30 минут бұрын еске саламыз",
            "Напомним за 30 минут",
            "We'll remind you 30 minutes before",
        ),
        onClose,
        R.drawable.art_stopwatch,
    ) {
        Column(
            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
            Arrangement.spacedBy(8.dp),
        ) {
            if (!NotificationManagerCompat.from(context).areNotificationsEnabled())
                SoftButton(
                    tr(
                        "Телефонда хабарламаға рұқсат беру",
                        "Разрешить уведомления в телефоне",
                        "Allow notifications on this phone",
                    ),
                    Modifier.fillMaxWidth(),
                    MaterialTheme.colorScheme.primary,
                ) {
                    context.startActivity(
                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    )
                }
            TimeOptions(user.timeMinutes ?: VARIES) {
                saveProfile(context, user.copy(timeMinutes = it.takeIf { t -> t != VARIES }))
                onClose()
            }
        }
    }
}
