package kz.team.gymplanner.profile

import kz.team.gymplanner.core.*

/** Кіру, тіркелу және парольді ауыстыру кезіндегі қателер */
enum class AuthError {
    LOGIN,
    SHORT,
    DIFFERENT,
    TAKEN,
    WRONG,
    OLD_PASSWORD,
    PHOTO,
}

/** Аккаунттар тізіміне жүгінбей тұрып тексеру. null - бәрі дұрыс толтырылған. */
fun checkAuth(joining: Boolean, login: String, password: String, again: String): AuthError? =
    when {
        !joining -> AuthError.WRONG.takeIf { login.isBlank() || password.isEmpty() }
        !loginOk(login) -> AuthError.LOGIN
        else -> checkNewPassword(password, again)
    }

fun checkNewPassword(password: String, again: String): AuthError? =
    when {
        password.length < MIN_PASSWORD -> AuthError.SHORT
        password != again -> AuthError.DIFFERENT
        else -> null
    }

fun AuthError.text() =
    when (this) {
        AuthError.LOGIN ->
            tr(
                "Кемінде 3 таңба, бос орынсыз",
                "Минимум 3 символа, без пробелов",
                "At least 3 characters, no spaces",
            )
        AuthError.SHORT ->
            tr(
                "Кемінде $MIN_PASSWORD таңба",
                "Минимум $MIN_PASSWORD символов",
                "At least $MIN_PASSWORD characters",
            )
        AuthError.DIFFERENT ->
            tr("Парольдер сәйкес емес", "Пароли не совпадают", "Passwords don't match")
        AuthError.TAKEN -> tr("Бұл логин бос емес", "Этот логин занят", "This login is taken")
        AuthError.WRONG ->
            tr("Логин не пароль қате", "Неверный логин или пароль", "Wrong login or password")
        AuthError.OLD_PASSWORD -> tr("Пароль қате", "Неверный пароль", "Wrong password")
        AuthError.PHOTO ->
            tr(
                "Сурет ашылмады, басқасын таңдаңыз",
                "Не удалось открыть, выберите другое",
                "Couldn't open it, pick another",
            )
    }
