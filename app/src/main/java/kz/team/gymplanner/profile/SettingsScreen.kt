package kz.team.gymplanner.profile

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*
import kz.team.gymplanner.exercises.*
import kz.team.gymplanner.plan.*

/**
 * Баптау: жеке мәлімет, жаттығу, қосымшаның тілі және аккаунт. Әр жол басылғанда тек сол сұрақ
 * ашылады.
 */
@Composable
fun SettingsScreen(g: Gym, go: Guide) =
    Column(Modifier.fillMaxSize()) {
        val context = LocalContext.current
        val user = g.user
        var leaving by remember { mutableStateOf(false) }
        fun ask(step: SurveyStep) = go.open(Kind.SURVEY, step.ordinal.toLong())
        TopBar(tr("Баптау", "Настройки", "Settings"), go::back)
        Column(
            Modifier.weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 28.dp)
        ) {
            Section(tr("Тіл", "Язык", "Language"))
            Segments(languages, lang) { saveLanguage(context, it) }
            Section(tr("Жаттығу", "Тренировки", "Training"))
            Group {
                Line(
                    R.drawable.ic_calendar,
                    tr("Жаттығу күндері", "Дни тренировок", "Training days"),
                    user.days
                        .sorted()
                        .joinToString(", ") { dayNames()[it - 1] }
                        .ifEmpty { tr("Таңдалмаған", "Не выбраны", "Not chosen") },
                ) {
                    ask(SurveyStep.DAYS)
                }
                Line(
                    R.drawable.ic_alarm,
                    tr("Жаттығу уақыты", "Время тренировки", "Workout time"),
                    user.timeMinutes?.let { "%d:%02d".format(it / 60, it % 60) }
                        ?: tr("Әр уақытта", "По-разному", "It varies"),
                ) {
                    go.show(Kind.REMINDER)
                }
                Line(
                    R.drawable.ic_place,
                    tr("Орны", "Место", "Place"),
                    if (user.place == "street") tr("Далада", "На улице", "Outdoors")
                    else tr("Залда", "В зале", "Gym"),
                ) {
                    ask(SurveyStep.PLACE)
                }
                var awake by remember { mutableStateOf(option(context, "keepAwake")) }
                var signal by remember { mutableStateOf(option(context, "timerSignal")) }
                Line(
                    R.drawable.ic_phone,
                    tr("Экран сөнбесін", "Не гасить экран", "Keep the screen on"),
                    on = awake,
                ) {
                    awake = !awake
                    saveOption(context, "keepAwake", awake)
                }
                Line(
                    R.drawable.ic_sound,
                    tr("Демалыс дыбысы", "Звук после отдыха", "Rest timer sound"),
                    last = true,
                    on = signal,
                ) {
                    signal = !signal
                    saveOption(context, "timerSignal", signal)
                }
            }
            Section(tr("Жеке мәлімет", "Личные данные", "About you"))
            Group {
                Line(R.drawable.ic_edit, tr("Аты", "Имя", "Name"), user.name) {
                    ask(SurveyStep.NAME)
                }
                Line(
                    if (user.female) R.drawable.ic_female else R.drawable.ic_male,
                    tr("Жынысы", "Пол", "Gender"),
                    genderName(user.gender),
                ) {
                    ask(SurveyStep.GENDER)
                }
                Line(
                    R.drawable.ic_run,
                    tr("Белсенділік", "Активность", "Activity"),
                    activityName(user.activity),
                    true,
                ) {
                    ask(SurveyStep.ACTIVITY)
                }
            }
            Section(tr("Аккаунт", "Аккаунт", "Account"))
            Group {
                Line(
                    R.drawable.ic_lock,
                    tr("Парольді ауыстыру", "Сменить пароль", "Change password"),
                ) {
                    go.show(Kind.PASSWORD)
                }
                Line(R.drawable.ic_text, tr("Лицензиялар", "Лицензии", "Licenses")) {
                    go.show(Kind.LICENSES)
                }
                Line(
                    R.drawable.ic_logout,
                    tr("Аккаунттан шығу", "Выйти из аккаунта", "Sign out"),
                    last = true,
                    color = MaterialTheme.colorScheme.error,
                ) {
                    leaving = true
                }
            }
        }
        if (leaving)
            Ask(
                tr("Аккаунттан шығасыз ба?", "Выйти из аккаунта?", "Sign out?"),
                tr(
                    "Жаттығуларыңыз сақталады.",
                    "Тренировки сохранятся.",
                    "Your workouts stay saved.",
                ),
                tr("Шығу", "Выйти", "Sign out"),
                { leaving = false },
            ) {
                ReminderWorker.cancel(context)
                Accounts.signOut(context)
            }
    }

/** Парольді ауыстыру: алдымен қазіргісі сұралады */
@Composable
fun PasswordSheet(go: Guide) =
    FloatSheet(tr("Парольді ауыстыру", "Сменить пароль", "Change password"), null, go::hide) {
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        var old by remember { mutableStateOf("") }
        var new by remember { mutableStateOf("") }
        var again by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<AuthError?>(null) }
        var busy by remember { mutableStateOf(false) }
        val keyboard = LocalSoftwareKeyboardController.current
        fun submit() {
            if (busy) return
            keyboard?.hide()
            error = if (old.isEmpty()) AuthError.OLD_PASSWORD else checkNewPassword(new, again)
            if (error != null) return
            busy = true
            scope.launch {
                if (Accounts.changePassword(context, old, new)) {
                    go.hide()
                    go.say(tr("Пароль ауысты", "Пароль изменён", "Password changed"))
                } else {
                    error = AuthError.OLD_PASSWORD
                    busy = false
                }
            }
        }
        Column(
            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
            Arrangement.spacedBy(12.dp),
        ) {
            PasswordField(
                old,
                {
                    old = it
                    error = null
                },
                tr("Қазіргі пароль", "Текущий пароль", "Current password"),
                busy,
                ImeAction.Next,
                error.takeIf { it == AuthError.OLD_PASSWORD },
                ::submit,
            )
            PasswordField(
                new,
                {
                    new = it
                    error = null
                },
                tr("Жаңа пароль", "Новый пароль", "New password"),
                busy,
                ImeAction.Next,
                error.takeIf { it == AuthError.SHORT },
                ::submit,
            )
            PasswordField(
                again,
                {
                    again = it
                    error = null
                },
                tr("Жаңа парольді қайталаңыз", "Повторите новый пароль", "Repeat new password"),
                busy,
                ImeAction.Done,
                error.takeIf { it == AuthError.DIFFERENT },
                ::submit,
            )
        }
        BrandButton(
            if (busy) tr("Күте тұрыңыз…", "Подождите…", "Please wait…")
            else tr("Сақтау", "Сохранить", "Save"),
            Modifier.padding(top = 16.dp),
            !busy,
            R.drawable.ic_check,
        ) {
            submit()
        }
    }

/** Бөтен материалдардың авторлары мен лицензиялары */
@Composable
fun LicensesSheet(go: Guide) =
    FloatSheet(tr("Лицензиялар", "Лицензии", "Licenses"), null, go::hide) {
        Column(
            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
            Arrangement.spacedBy(12.dp),
        ) {
            listOf(
                    tr(
                        "Қосымша жаттығулар тізімі",
                        "Дополнительный список упражнений",
                        "Extra exercise list",
                    ) to "Wger, CC BY-SA 4.0",
                    tr(
                        "Суреттердегі адам үлгісі",
                        "Модель человека на картинках",
                        "Human model in the pictures",
                    ) to "MakeHuman, CC0 1.0",
                    tr("Бұлшықеттер сызбасы", "Рисунок мышц", "Muscle drawing") to
                        "react-native-body-highlighter, MIT",
                    tr("Қаріп", "Шрифт", "Font") to "Onest, SIL OFL 1.1",
                    tr("Иконкалар", "Иконки", "Icons") to "Material Symbols, Apache 2.0",
                )
                .forEach { (what, who) ->
                    Column {
                        Text(who, fontWeight = FontWeight.SemiBold)
                        Soft(what, style = MaterialTheme.typography.bodySmall)
                    }
                }
        }
    }
