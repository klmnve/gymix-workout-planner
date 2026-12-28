package kz.team.gymplanner.core

import android.app.Application
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.*
import androidx.compose.ui.*
import androidx.lifecycle.*
import androidx.lifecycle.viewmodel.*
import androidx.lifecycle.viewmodel.compose.*
import java.time.LocalDate
import kotlinx.coroutines.delay
import kz.team.gymplanner.exercises.ExercisePages
import kz.team.gymplanner.plan.*
import kz.team.gymplanner.profile.*
import kz.team.gymplanner.workout.*

/** Әр аккаунттың ViewModel-дері бөлек: біреуінің дерегі екіншісінің экранына шықпайды */
class AccountStores(private val app: Application) : AndroidViewModel(app) {
    private val stores = mutableMapOf<Int, ViewModelStore>()

    fun owner(id: Int): ViewModelStoreOwner =
        object : ViewModelStoreOwner, HasDefaultViewModelProviderFactory {
            override val viewModelStore = stores.getOrPut(id) { ViewModelStore() }
            override val defaultViewModelProviderFactory =
                ViewModelProvider.AndroidViewModelFactory(app)
            override val defaultViewModelCreationExtras =
                MutableCreationExtras().apply {
                    set(ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY, app)
                }
        }

    fun close(id: Int) {
        stores.remove(id)?.clear()
    }

    override fun onCleared() {
        stores.values.forEach { it.clear() }
    }
}

/** Аккаунт ауысқанда барлық экран мен ViewModel жаңадан ашылады */
@Composable
fun AccountApp(id: Int, stores: AccountStores) {
    val owner = remember(id) { stores.owner(id) }
    DisposableEffect(id) { onDispose { if (Accounts.current.value?.id != id) stores.close(id) } }
    CompositionLocalProvider(LocalViewModelStoreOwner provides owner) {
        viewModel<SyncViewModel>() // жаттығулар тізімі қосымша ашылысымен жаңара бастайды
        val gym by viewModel<GymViewModel>().gym.collectAsState()
        CompositionLocalProvider(LocalGym provides gym) { App(gym) }
    }
}

/** Деректер оқылып жатыр. Белгі тез оқылғанда жыпылықтамайды, ұзақ болса ғана шығады. */
@Composable
private fun Loading() =
    Box(Modifier.fillMaxSize(), Alignment.Center) {
        var late by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            delay(400)
            late = true
        }
        if (late) CircularProgressIndicator()
    }

/** Кіргеннен кейінгі қосымша: төрт бет, олардың үстіне ашылатын беттер мен терезелер */
@Composable
private fun App(gym: Gym?) {
    val scope = rememberCoroutineScope()
    val tab = rememberSaveable { mutableStateOf(Kind.HOME) }
    val pages = rememberSaveable { mutableStateOf(emptyList<Page>()) }
    val sheet = rememberSaveable { mutableStateOf<Page?>(null) }
    val go = remember { Guide(tab, pages, sheet, Toaster(scope)) }
    val run = rememberWorkoutRun(gym, go)
    // үстіне басқа бет ашылып қайтқанда беттегі таңдау (аралық, іздеу, сүзгі) мен айналдырылған
    // орны сақталады, ал жабылған беттікі ұмытылады
    val keep = rememberSaveableStateHolder()
    var opened by remember { mutableStateOf(go.pages) }
    LaunchedEffect(go.pages) {
        (opened - go.pages.toSet()).forEach { keep.removeState(it.toString()) }
        opened = go.pages
    }

    val g = gym ?: return Loading()
    if (run.open) return WorkoutFull(run, g, go)

    val today = dateOf(rememberClock())
    BackHandler(go.pages.isNotEmpty() || go.tab != Kind.HOME) {
        if (go.pages.isNotEmpty()) go.back() else go.go(Kind.HOME)
    }
    val page = go.pages.lastOrNull() ?: Page(go.tab)
    if (page.kind.full) return Show(page, g, go, today)
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(go.toaster.host) { Notice(it) } },
        bottomBar = {
            Column {
                WorkoutBar(run)
                BottomBar(go.tab, go::go) { go.show(Kind.QUICK) }
            }
        },
    ) { pad ->
        Crossfade(page, Modifier.padding(pad), tween(180), label = "page") {
            keep.SaveableStateProvider(it.toString()) { Show(it, g, go, today) }
        }
    }
    go.sheet?.let { Show(it, g, go, today) }
}

/** Бетті не терезені сол бөлімнің өзі көрсетеді: әр бөлім тек өз папкасында өзгереді */
@Composable
private fun Show(page: Page, g: Gym, go: Guide, today: LocalDate) =
    when (page.kind.part) {
        Part.CORE -> QuickSheet(go)
        Part.PLAN -> PlanPages(page, g, go, today)
        Part.EXERCISES -> ExercisePages(page, g, go, today)
        Part.WORKOUT -> WorkoutPages(page, g, go, today)
        Part.PROFILE -> ProfilePages(page, g, go, today)
    }
