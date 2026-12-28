package kz.team.gymplanner.core

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import java.io.Serializable
import java.time.LocalDate
import kz.team.gymplanner.R

/** Бетті қай бөлім көрсетеді. Әр бөлімнің өз папкасы және өз Pages файлы бар. */
enum class Part {
    CORE,
    PLAN,
    EXERCISES,
    WORKOUT,
    PROFILE,
}

/** Барлық бет пен терезе. full - төменгі мәзірсіз, толық экранда ашылады */
enum class Kind(val part: Part, val full: Boolean = false) {
    // төменгі мәзірдің төрт беті
    HOME(Part.PLAN),
    TRAIN(Part.PLAN),
    STATS(Part.EXERCISES),
    PROFILE(Part.PROFILE),

    // бөлек ашылатын беттер
    PROGRAM(Part.PLAN, full = true),
    CATALOG(Part.PLAN),
    EXERCISES(Part.EXERCISES, full = true),
    EXERCISE(Part.EXERCISES),
    BALANCE(Part.EXERCISES),
    SETS(Part.EXERCISES),
    BODY(Part.EXERCISES),
    TOP(Part.EXERCISES),
    RECORDS(Part.EXERCISES),
    HISTORY(Part.WORKOUT),
    SESSION(Part.WORKOUT),
    MONTH(Part.PROFILE),
    MEASURES(Part.PROFILE),
    SETTINGS(Part.PROFILE),
    SURVEY(Part.PROFILE, full = true),

    // төменнен шығатын терезелер
    QUICK(Part.CORE),
    DATES(Part.PLAN),
    PLAN(Part.PLAN),
    DAY(Part.PLAN),
    SETUP(Part.PLAN),
    DETAILS(Part.PLAN),
    REMINDER(Part.PLAN),
    WEIGHT(Part.PROFILE),
    SHARE(Part.PROFILE),
    PASSWORD(Part.PROFILE),
    LICENSES(Part.PROFILE),
}

/**
 * Ашылған бет не терезе. id - жазбаның не бағдарламаның нөмірі, date - күні, once - тек осы күнге,
 * key - үлгінің id-і не бөлісетін аралық
 */
data class Page(
    val kind: Kind,
    val id: Long = 0,
    val date: LocalDate? = null,
    val once: Boolean = false,
    val key: String = "",
) : Serializable

/**
 * Қосымшаның жол көрсеткіші: қай бет пен қай терезе ашық екенін біледі, барлық экран осы арқылы
 * ауысады.
 */
class Guide(
    tab: MutableState<Kind>,
    pages: MutableState<List<Page>>,
    sheet: MutableState<Page?>,
    val toaster: Toaster,
) {
    var tab by tab
        private set

    /** Беттердің тізбегі: соңғысы көрініп тұр, «Артқа» басылса алып тасталады */
    var pages by pages
        private set

    var sheet by sheet
        private set

    /** Жаттығуды бастау: бағдарламаның нөмірі, null - бос жаттығу не жүріп жатқанын ашу */
    var start: (Long?) -> Unit = {}
    /** Бұрынғы жаттығуды салмақтарымен қайталау */
    var repeat: (Long) -> Unit = {}
    /** Жаттығу жүріп жатыр ма */
    var active by mutableStateOf(false)
    /** «Жаттығу» беті ашылғанда айналдырылатын бөлім */
    var target by mutableStateOf("")

    fun go(to: Kind) {
        tab = to
        pages = emptyList()
        sheet = null
    }

    fun open(
        kind: Kind,
        id: Long = 0,
        date: LocalDate? = null,
        once: Boolean = false,
        key: String = "",
    ) {
        sheet = null
        pages = pages + Page(kind, id, date, once, key)
    }

    fun back() {
        pages = pages.dropLast(1)
    }

    /** Ашық тұрған беттің күнін ауыстыру: ай есебінде айлар осылай ауысады */
    fun turn(date: LocalDate) {
        pages = pages.dropLast(1) + pages.last().copy(date = date)
    }

    fun show(
        kind: Kind,
        id: Long = 0,
        date: LocalDate? = null,
        once: Boolean = false,
        key: String = "",
    ) {
        sheet = Page(kind, id, date, once, key)
    }

    fun hide() {
        sheet = null
    }

    fun showMine() {
        go(Kind.TRAIN)
        target = "mine"
    }

    fun showWeek() {
        go(Kind.TRAIN)
        target = "week"
    }

    fun say(text: String, undo: (() -> Unit)? = null) = toaster.say(text, undo)
}

/** Төменгі мәзір: ортасында кез келген беттен ашылатын «+» */
@Composable
fun BottomBar(tab: Kind, onTab: (Kind) -> Unit, onPlus: () -> Unit) {
    val shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    val edge = MaterialTheme.colorScheme.outlineVariant
    // жазулар бір қатарға сыюы үшін мұнда қаріп шамалы ғана үлкейеді
    val density = LocalDensity.current
    val most = if (LocalConfiguration.current.screenWidthDp < 360) 0.94f else 1.12f
    CompositionLocalProvider(
        LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(most))
    ) {
        Row(
            Modifier.fillMaxWidth()
                .shadow(18.dp, shape)
                .background(if (dark) Color(0xFF1A202C) else Color.White, shape)
                .border(1.dp, edge, shape)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .height(76.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            @Composable
            fun item(kind: Kind, icon: Int, text: String) {
                val color =
                    if (tab == kind) MaterialTheme.colorScheme.secondary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                Column(
                    Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(18.dp)).selectable(
                        tab == kind,
                        role = Role.Tab,
                    ) {
                        onTab(kind)
                    },
                    Arrangement.Center,
                    Alignment.CenterHorizontally,
                ) {
                    Icon(painterResource(icon), null, Modifier.size(27.dp), color)
                    Text(
                        text,
                        Modifier.padding(top = 4.dp).wrapContentWidth(unbounded = true),
                        color,
                        11.5.sp,
                        fontWeight = if (tab == kind) FontWeight.SemiBold else FontWeight.Medium,
                        letterSpacing = 0.sp,
                        softWrap = false,
                    )
                }
            }
            item(Kind.HOME, R.drawable.ic_home, tr("Басты", "Главная", "Home"))
            item(Kind.TRAIN, R.drawable.ic_dumbbell, tr("Жаттығу", "Тренировки", "Workouts"))
            Box(Modifier.width(72.dp).fillMaxHeight(), Alignment.Center) {
                Box(
                    Modifier.size(56.dp)
                        .glow(28.dp, 10.dp, SolidColor(Accent))
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFFFF5A62), Color(0xFFD92B39))),
                            CircleShape,
                        )
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onPlus),
                    Alignment.Center,
                ) {
                    Icon(
                        painterResource(R.drawable.ic_add),
                        tr("Жылдам әрекет", "Быстрое действие", "Quick action"),
                        Modifier.size(32.dp),
                        Color.White,
                    )
                }
            }
            item(Kind.STATS, R.drawable.ic_stats, tr("Статистика", "Статистика", "Stats"))
            item(Kind.PROFILE, R.drawable.ic_person, tr("Профиль", "Профиль", "Profile"))
        }
    }
}

/** «+» мәзірі: ең жиі керек төрт әрекет */
@Composable
fun QuickSheet(go: Guide) =
    FloatSheet(tr("Жылдам әрекет", "Быстрое действие", "Quick action"), null, go::hide) {
        Column(
            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
            Arrangement.spacedBy(10.dp),
        ) {
            QuickRow(
                R.drawable.art_bolt,
                if (go.active)
                    tr("Жаттығуды жалғастыру", "Продолжить тренировку", "Continue workout")
                else tr("Бос жаттығуды бастау", "Начать пустую тренировку", "Start empty workout"),
            ) {
                go.hide()
                go.start(null)
            }
            QuickRow(
                R.drawable.art_clipboard,
                tr("Бағдарлама құру", "Создать программу", "Create a routine"),
            ) {
                go.open(Kind.PROGRAM)
            }
            QuickRow(
                R.drawable.art_scale,
                tr("Салмақ пен өлшем жазу", "Записать вес и замеры", "Log weight and measurements"),
            ) {
                go.show(Kind.WEIGHT)
            }
            QuickRow(
                R.drawable.art_calendar,
                tr("Жаттығуды жоспарлау", "Запланировать тренировку", "Plan a workout"),
            ) {
                go.show(Kind.DATES)
            }
        }
    }

@Composable
private fun QuickRow(art: Int, title: String, onClick: () -> Unit) =
    Row(
        Modifier.fillMaxWidth()
            .tile(radius = 18.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Art(art, 52.dp)
        FitText(
            title,
            Modifier.weight(1f).padding(horizontal = 14.dp),
            MaterialTheme.typography.titleMedium,
            weight = FontWeight.Bold,
        )
        Chevron()
    }
