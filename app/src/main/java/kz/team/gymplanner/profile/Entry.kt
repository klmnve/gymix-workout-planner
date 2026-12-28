package kz.team.gymplanner.profile

import androidx.compose.animation.Crossfade
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import kz.team.gymplanner.core.*

private enum class Step {
    LANGUAGE,
    ACCOUNT,
    SURVEY,
    GENDER, // жынысы сұралмай тұрған кезде ашылған аккаунт, бір рет қана сұралады
    APP,
}

/** Қосымшаға кіру: тілі, аккаунты, сауалнамасы. Бәрі белгілі болса, app бірден ашылады. */
@Composable
fun Entry(app: @Composable (account: Int) -> Unit) {
    val context = LocalContext.current
    var language by rememberSaveable { mutableStateOf(languageChosen(context)) }
    val user by ProfileStore.profile.collectAsState()
    val account by Accounts.current.collectAsState()
    val step =
        when {
            !language -> Step.LANGUAGE
            account == null -> Step.ACCOUNT
            user == null -> Step.SURVEY
            user!!.gender.isEmpty() -> Step.GENDER
            else -> Step.APP
        }
    // басқа аккаунтқа кіргенде экран толық жаңарады, сондықтан нөмірі де қаралады
    Crossfade(step to account?.id, label = "entry") { (now, id) ->
        when (now) {
            Step.LANGUAGE -> LanguageScreen { language = true }
            Step.ACCOUNT -> AuthScreen { language = false }
            Step.SURVEY -> SurveyScreen(null, { language = false })
            Step.GENDER -> user?.let { SurveyScreen(it, null, only = SurveyStep.GENDER) }
            Step.APP -> app(id!!)
        }
    }
}
