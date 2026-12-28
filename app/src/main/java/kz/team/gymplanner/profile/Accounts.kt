package kz.team.gymplanner.profile

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow

class Account(val id: Int, val login: String, val photo: String? = null)

/** Әзірге бір ғана қонақ аккаунты. Тіркелу мен кіруді 4-адам жазады. */
object Accounts {
    val current = MutableStateFlow<Account?>(Account(1, "guest"))

    fun load(context: Context) {}

    fun signedOut(context: Context) = false

    fun databaseName(context: Context) = "gym.db"

    fun settingsName(context: Context) = "app"
}
