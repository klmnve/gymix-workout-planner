package kz.team.gymplanner

import android.graphics.drawable.ColorDrawable
import android.os.*
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.graphics.*
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import kz.team.gymplanner.core.*
import kz.team.gymplanner.plan.ReminderWorker
import kz.team.gymplanner.profile.*

class MainActivity : ComponentActivity() {
    override fun onCreate(state: Bundle?) {
        loadDark(this)
        if (dark) setTheme(R.style.Theme_Gymix_Dark)
        super.onCreate(state)
        loadLanguage(this)
        Accounts.load(this)
        if (!Accounts.signedOut(this))
            ProfileStore.load(this)?.let { ReminderWorker.schedule(this, it, replace = false) }
        setContent {
            MaterialTheme(if (dark) DarkColors else LightColors, typography = AppType) {
                // focusTarget: ескі Android-та бет ауысқанда пернетақта өзі ашылып кетпеуі үшін
                Surface(Modifier.focusTarget(), color = MaterialTheme.colorScheme.background) {
                    var splash by rememberSaveable { mutableStateOf(true) }
                    val stores: AccountStores = viewModel()
                    LaunchedEffect(splash, dark) { paintWindow(!splash) }
                    Crossfade(splash, label = "splash") {
                        if (it) SplashScreen { splash = false }
                        else
                            Entry { account ->
                                LaunchedEffect(account) { askNotifications() }
                                AccountApp(account, stores)
                            }
                    }
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun paintWindow(afterSplash: Boolean) {
        val colors = if (dark) DarkColors else LightColors
        val color = (if (afterSplash || dark) colors.background else Color.White).toArgb()
        if (afterSplash) window.setBackgroundDrawable(ColorDrawable(color))
        window.statusBarColor = color
        window.navigationBarColor = color
        WindowCompat.getInsetsController(window, window.decorView).run {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
        // Android 12+: келесі ашылуда жүйелік ашылу экраны да осы түсте шығады
        if (Build.VERSION.SDK_INT >= 31)
            splashScreen.setSplashScreenTheme(
                if (dark) R.style.Theme_Gymix_Dark else R.style.Theme_Gymix
            )
    }

    private fun askNotifications() {
        if (Build.VERSION.SDK_INT >= 33)
            requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1)
    }
}
