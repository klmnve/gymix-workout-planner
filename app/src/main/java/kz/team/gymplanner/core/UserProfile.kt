package kz.team.gymplanner.core

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kz.team.gymplanner.plan.*
import kz.team.gymplanner.profile.*

/** Сауалнама жауаптары, әр аккаунтта бөлек. Телефонда ғана сақталады, серверге жіберілмейді. */
data class UserProfile(
    val name: String,
    val goal: String, // gain, lose, muscle, fit
    val heightCm: Int?,
    val activity: Int, // 0..3
    val days: Set<Int>, // 1 - дүйсенбі ... 7 - жексенбі
    val timeMinutes: Int?, // тәулік басынан бері минут; null - әр уақытта, ескертусіз
    val place: String, // gym, street
    val gender: String = "", // m, f; бос болса, әлі сұралмаған
) {
    val female
        get() = gender == "f"

    /** Сеттер арасындағы демалыс, секунд */
    val restSeconds
        get() =
            when (goal) {
                "gain" -> 120
                "lose" -> 45
                "fit" -> 60
                else -> 90
            }
}

object ProfileStore {
    val profile = MutableStateFlow<UserProfile?>(null)

    fun load(context: Context): UserProfile? {
        val p = context.getSharedPreferences(Accounts.settingsName(context), 0)
        val name =
            p.getString("name", null)
                ?: run {
                    profile.value = null
                    return null
                }
        return UserProfile(
                name,
                p.getString("goal", null) ?: "fit",
                p.getInt("height", 0).takeIf { it > 0 },
                p.getInt("activity", 0),
                p.getStringSet("days", null).orEmpty().map { it.toInt() }.toSet(),
                p.getInt("time", -1).takeIf { it >= 0 },
                p.getString("place", null) ?: "gym",
                p.getString("gender", null) ?: "",
            )
            .also { profile.value = it }
    }

    fun save(context: Context, u: UserProfile) {
        context
            .getSharedPreferences(Accounts.settingsName(context), 0)
            .edit()
            .putString("name", u.name)
            .putString("goal", u.goal)
            .putInt("height", u.heightCm ?: 0)
            .putInt("activity", u.activity)
            .putStringSet("days", u.days.map { "$it" }.toSet())
            .putInt("time", u.timeMinutes ?: -1)
            .putString("place", u.place)
            .putString("gender", u.gender)
            .apply()
        profile.value = u
    }
}

fun goalName(g: String) =
    when (g) {
        "gain" -> tr("Салмақ қосу", "Набрать вес", "Gain weight")
        "lose" -> tr("Арықтау", "Похудеть", "Lose weight")
        "muscle" -> tr("Бұлшықет өсіру", "Нарастить мышцы", "Build muscle")
        else -> tr("Дене шынықтыру", "Быть в форме", "Stay fit")
    }

/** Сауалнама жауаптары мен ескерту бір жерде сақталады: жоспар және басты бет осыны оқиды */
fun saveProfile(context: Context, user: UserProfile) {
    ProfileStore.save(context, user)
    ReminderWorker.schedule(context, user, replace = true)
}
