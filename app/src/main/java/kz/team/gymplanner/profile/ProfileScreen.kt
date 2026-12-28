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
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import java.time.LocalDate
import kotlinx.coroutines.launch
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*
import kz.team.gymplanner.exercises.*

/**
 * Профиль: аккаунт, негізгі сандар, дене мәліметі және жазбалар. Қалғанының бәрі «Баптау» бетінде.
 */
@Composable
fun ProfileScreen(g: Gym, go: Guide, today: LocalDate) {
    val user = g.user
    val weight = g.body.firstNotNullOfOrNull { it.weightKg }
    fun ask(step: SurveyStep) = go.open(Kind.SURVEY, step.ordinal.toLong())
    LazyColumn(
        Modifier.fillMaxSize(),
        rememberLazyListState(),
        PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "title") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    tr("Профиль", "Профиль", "Profile"),
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
                DayNight()
            }
        }
        item(key = "account") { AccountCard(user) }
        item(key = "numbers") {
            Row(Modifier.height(IntrinsicSize.Max), Arrangement.spacedBy(10.dp)) {
                val weeks = remember(g, today) { streak(g.byDay.keys, today) }
                val best = remember(g) { records(g.sets).size }
                NumberTile(
                    R.drawable.ic_dumbbell,
                    "${g.done.size}",
                    workouts(g.done.size).substringAfter(' '),
                    Modifier.weight(1f).fillMaxHeight(),
                )
                NumberTile(
                    R.drawable.ic_flame,
                    "$weeks",
                    tr(
                        "апта қатарынан",
                        form(weeks, "неделя", "недели", "недель") + " подряд",
                        if (weeks == 1) "week in a row" else "weeks in a row",
                    ),
                    Modifier.weight(1f).fillMaxHeight(),
                )
                NumberTile(
                    R.drawable.ic_medal,
                    "$best",
                    tr(
                        "рекорд",
                        form(best, "рекорд", "рекорда", "рекордов"),
                        if (best == 1) "record" else "records",
                    ),
                    Modifier.weight(1f).fillMaxHeight(),
                )
            }
        }
        item(key = "me") {
            Group {
                Line(R.drawable.ic_target, tr("Мақсат", "Цель", "Goal"), goalName(user.goal)) {
                    ask(SurveyStep.GOAL)
                }
                Line(
                    R.drawable.ic_scale,
                    tr("Салмақ", "Вес", "Weight"),
                    weight?.let { trimKg(it) + " " + tr("кг", "кг", "kg") }
                        ?: tr("Жазу", "Записать", "Log"),
                ) {
                    go.show(Kind.WEIGHT)
                }
                Line(
                    R.drawable.ic_height,
                    tr("Бой", "Рост", "Height"),
                    user.heightCm?.let { "$it " + tr("см", "см", "cm") }
                        ?: tr("Жазу", "Записать", "Log"),
                    true,
                ) {
                    ask(SurveyStep.BODY)
                }
            }
        }
        item(key = "data") {
            Group {
                Line(
                    R.drawable.ic_history,
                    tr("Жаттығу тарихы", "История тренировок", "Workout history"),
                ) {
                    go.open(Kind.HISTORY)
                }
                Line(
                    R.drawable.ic_ruler,
                    tr("Өлшемдер мен фото", "Измерения и фото", "Measurements and photos"),
                ) {
                    go.open(Kind.MEASURES)
                }
                Line(R.drawable.ic_list, tr("Жаттығулар", "Упражнения", "Exercises"), last = true) {
                    go.open(Kind.EXERCISES)
                }
            }
        }
        item(key = "settings") {
            Group {
                Line(R.drawable.ic_settings, tr("Баптау", "Настройки", "Settings"), last = true) {
                    go.open(Kind.SETTINGS)
                }
            }
        }
    }
}

/** Профильдің жоғарғы картасы: сурет, аты, логин және дене суреті */
@Composable
private fun AccountCard(user: UserProfile) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val account = Accounts.current.collectAsState().value
    val picker =
        rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
            if (uri != null)
                scope.launch { copyPhoto(context, uri)?.let { Accounts.setPhoto(context, it) } }
        }
    val shape = RoundedCornerShape(22.dp)
    val fill =
        if (dark) listOf(Color(0xFF3A1A27), Color(0xFF1B2340), Color(0xFF14284A))
        else listOf(Color(0xFFFFE4E7), Color(0xFFEFEBFB), Color(0xFFDCE9FF))
    Row(
        Modifier.fillMaxWidth()
            .clip(shape)
            .background(Brush.linearGradient(fill))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .padding(start = 16.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (account != null)
            Box(
                Modifier.padding(vertical = 18.dp).clip(CircleShape).clickable(
                    onClickLabel = tr("Суретті ауыстыру", "Сменить фото", "Change photo"),
                    role = Role.Button,
                ) {
                    picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
                }
            ) {
                Avatar(account.login, account.photo, 76.dp)
                Box(
                    Modifier.align(Alignment.BottomEnd)
                        .size(28.dp)
                        .background(MaterialTheme.colorScheme.background, CircleShape)
                        .padding(2.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                    Alignment.Center,
                ) {
                    Icon(
                        painterResource(R.drawable.ic_photo),
                        tr("Суретті ауыстыру", "Сменить фото", "Change photo"),
                        Modifier.size(15.dp),
                    )
                }
            }
        Column(Modifier.weight(1f).padding(horizontal = 14.dp, vertical = 18.dp)) {
            Text(
                user.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (account != null) Soft("@" + account.login, lines = 1)
        }
        if (!narrow())
            BodyFigure(listOf(4, 2, 1, 6, 14), Modifier.size(92.dp, 118.dp), BodyView.FRONT)
    }
}
