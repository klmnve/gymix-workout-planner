package kz.team.gymplanner.profile

import androidx.activity.compose.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.*
import kotlinx.coroutines.launch
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*
import kz.team.gymplanner.plan.*

/** Кіру және тіркелу. Аккаунт осы телефонда ғана сақталады. */
@Composable
fun AuthScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val keyboard = LocalSoftwareKeyboardController.current
    val known = remember { Accounts.all(context) }
    val old = remember { Accounts.hasOldData(context) }
    var joining by rememberSaveable { mutableStateOf(known.isEmpty()) }
    // аккаунт біреу болса, логині дайын тұрады
    var login by rememberSaveable { mutableStateOf(known.singleOrNull()?.login.orEmpty()) }
    var photo by rememberSaveable { mutableStateOf<String?>(null) }
    // парольдер әдейі сақталмайды: экран бұрылса, қайта жазылады
    var password by remember { mutableStateOf("") }
    var again by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<AuthError?>(null) }
    var busy by remember { mutableStateOf(false) }
    BackHandler { onBack() }

    fun submit() {
        if (busy) return
        keyboard?.hide() // әйтпесе қате жазуы пернетақтаның астында қалады
        error = checkAuth(joining, login, password, again)
        if (error != null) return
        busy = true
        scope.launch {
            val ok =
                if (joining) Accounts.register(context, login, password, photo)
                else Accounts.signIn(context, login, password)
            if (ok)
                ProfileStore.profile.value?.let {
                    ReminderWorker.schedule(context, it, replace = true)
                }
            else {
                error = if (joining) AuthError.TAKEN else AuthError.WRONG
                busy = false
            }
        }
    }

    AuthPage(onBack) {
        Segments(
            listOf(
                false to tr("Кіру", "Вход", "Sign in"),
                true to tr("Тіркелу", "Регистрация", "Sign up"),
            ),
            joining,
            enabled = !busy,
        ) {
            joining = it
            error = null
            if (it && known.any { a -> a.login == cleanLogin(login) }) login = ""
        }
        if (joining && old)
            Soft(
                tr(
                    "Қазіргі жаттығуларыңыз осы аккаунтқа өтеді.",
                    "Ваши тренировки перейдут в этот аккаунт.",
                    "Your workouts will move to this account.",
                )
            )
        if (joining)
            PhotoField(login, photo, error == AuthError.PHOTO, busy) {
                if (it == null) error = AuthError.PHOTO
                else {
                    photo = it
                    if (error == AuthError.PHOTO) error = null
                }
            }
        else if (known.isNotEmpty())
            KnownAccounts(known, login, busy) {
                login = it
                error = null
            }
        LoginField(login, busy, error) {
            login = it
            error = null
        }
        PasswordField(
            password,
            {
                password = it
                error = null
            },
            tr("Пароль", "Пароль", "Password"),
            busy,
            if (joining) ImeAction.Next else ImeAction.Done,
            error.takeIf { it == AuthError.SHORT },
            ::submit,
        )
        if (joining)
            PasswordField(
                again,
                {
                    again = it
                    error = null
                },
                tr("Парольді қайталаңыз", "Повторите пароль", "Repeat password"),
                busy,
                ImeAction.Done,
                error.takeIf { it == AuthError.DIFFERENT },
                ::submit,
            )
        if (error == AuthError.WRONG) Problem(AuthError.WRONG)
        BrandButton(
            if (busy) tr("Күте тұрыңыз…", "Подождите…", "Please wait…")
            else if (joining) tr("Тіркелу", "Зарегистрироваться", "Create account")
            else tr("Кіру", "Войти", "Sign in"),
            Modifier.padding(top = 4.dp),
            !busy,
            onClick = ::submit,
        )
        if (joining)
            Soft(
                tr(
                    "Аккаунт тек осы телефонда сақталады. " +
                        "Парольді ұмытсаңыз, қалпына келмейді.",
                    "Аккаунт хранится только на этом телефоне. " +
                        "Забытый пароль не восстановить.",
                    "The account stays on this phone only. " +
                        "A forgotten password can't be restored.",
                ),
                Modifier.fillMaxWidth(),
                MaterialTheme.typography.bodySmall,
            )
    }
}

/** Суреті, «Артқа» батырмасы және өрістер тұратын карта */
@Composable
private fun AuthPage(onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) =
    Column(
        Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
    ) {
        Box {
            Hero()
            RoundButton(
                R.drawable.ic_back,
                tr("Артқа", "Назад", "Back"),
                Modifier.padding(16.dp, 11.dp),
                color = MaterialTheme.colorScheme.onSurface,
                onClick = onBack,
            )
        }
        // карта суреттің төменгі шетін сәл жауып тұрады
        Column(
            Modifier.offset(y = (-22).dp)
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .card(28.dp)
                .padding(18.dp),
            Arrangement.spacedBy(14.dp),
            content = content,
        )
    }
