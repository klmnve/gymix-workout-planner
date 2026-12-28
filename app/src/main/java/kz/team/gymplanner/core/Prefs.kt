package kz.team.gymplanner.core

import android.content.Context

/** Телефондағы ортақ баптаулар: тіл және жаттығу кезіндегі қосқыштар */
private fun prefs(context: Context) = context.getSharedPreferences("app", 0)

val languages = listOf("kk" to "Қазақша", "ru" to "Русский", "en" to "English")

fun languageChosen(context: Context) = prefs(context).contains("lang")

fun loadLanguage(context: Context) {
    lang = prefs(context).getString("lang", null) ?: "kk"
}

fun saveLanguage(context: Context, code: String) {
    lang = code
    prefs(context).edit().putString("lang", code).apply()
}

/** Жаттығу кезіндегі қосқыштар: баптау бетінен де, жаттығу экранынан да өзгереді */
fun option(context: Context, key: String) = prefs(context).getBoolean(key, true)

fun saveOption(context: Context, key: String, on: Boolean) =
    prefs(context).edit().putBoolean(key, on).apply()
