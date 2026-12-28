package kz.team.gymplanner.workout

import android.content.Context
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*

/** Жүріп жатқан жаттығу: кез келген беттен басталады, жиырылады және қайта ашылады */
class WorkoutRun(
    val vm: WorkoutViewModel,
    val session: WorkoutSession?,
    private val full: MutableState<Boolean>,
    val quote: MutableState<Int?>, // жаңа жаттығу басталғанда шығатын сөз
    val saved: MutableState<Long?>, // жаңа ғана сақталған жаттығу, есебі көрсетіледі
) {
    /** Жаттығу экраны толық ашық па */
    val open
        get() = session != null && full.value

    fun show() {
        full.value = true
    }

    fun hide() {
        full.value = false
    }

    /** Жаттығуды бастау. Бірі жүріп жатса, жаңасы ашылмай, сол көрсетіледі. */
    fun begin(context: Context, goal: String, go: Guide, new: Boolean, act: () -> Unit) {
        if (vm.session.value == null) {
            quote.value = nextQuote(context, goal)
            act()
        } else if (new)
            go.say(
                tr(
                    "Алдымен жүріп жатқан жаттығуды аяқтаңыз",
                    "Сначала закончите текущую тренировку",
                    "Finish the current workout first",
                )
            )
        show()
    }
}

/**
 * Жаттығудың күйін жол көрсеткішке қосады: «Бастау» мен «Қайталау» кез келген беттен жұмыс істейді
 */
@Composable
fun rememberWorkoutRun(g: Gym?, go: Guide, vm: WorkoutViewModel = viewModel()): WorkoutRun {
    val context = LocalContext.current
    val session by vm.session.collectAsState()
    val full = rememberSaveable { mutableStateOf(false) }
    val quote = rememberSaveable { mutableStateOf<Int?>(null) }
    val saved = rememberSaveable { mutableStateOf<Long?>(null) }
    val run = WorkoutRun(vm, session, full, quote, saved)
    val goal = g?.user?.goal ?: "fit"
    go.start = { id ->
        run.begin(context, goal, go, id != null) { vm.start(id) }
    }
    go.repeat = { id -> run.begin(context, goal, go, true) { vm.repeat(id) } }
    SideEffect { go.active = session != null }
    // сақталған жаттығу базадан оқылғанда сол күннің есебі ашылады
    LaunchedEffect(saved.value, g) {
        g?.done
            ?.firstOrNull { it.id == saved.value }
            ?.let {
                saved.value = null
                go.show(Kind.DAY, date = dayOf(it.startedAt))
            }
    }
    return run
}

/** Толық ашылған жаттығу */
@Composable
fun WorkoutFull(run: WorkoutRun, g: Gym, go: Guide) =
    Box(Modifier.fillMaxSize()) {
        WorkoutScreen(run.vm, run::hide) {
            run.hide()
            run.saved.value = it
            go.go(Kind.HOME)
        }
        SnackbarHost(
            go.toaster.host,
            Modifier.align(Alignment.BottomCenter).safeDrawingPadding(),
        ) {
            Notice(it)
        }
        run.quote.value?.let { n -> QuoteDialog(g.user.goal, n) { run.quote.value = null } }
    }

/** Жиырылған жаттығу: төменгі мәзірдің үстінде тұрады */
@Composable
fun WorkoutBar(run: WorkoutRun) {
    val session = run.session ?: return
    val now = rememberNow()
    Row(
        Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(BrandGradient)
            .clickable(role = Role.Button, onClick = run::show)
            .heightIn(min = 52.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(R.drawable.ic_dumbbell), null, tint = Color.White)
        Text(
            tr("Жаттығу жүріп жатыр", "Тренировка идёт", "Workout in progress"),
            Modifier.weight(1f).padding(horizontal = 12.dp),
            color = Color.White,
            fontWeight = FontWeight.Bold,
        )
        Text(
            clock(((now - session.startedAt) / 1000).coerceAtLeast(0)),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            style = LocalTextStyle.current.copy(fontFeatureSettings = EVEN_DIGITS),
        )
    }
}
