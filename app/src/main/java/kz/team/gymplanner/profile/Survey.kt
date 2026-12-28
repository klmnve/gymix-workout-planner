package kz.team.gymplanner.profile

import java.io.Serializable
import kz.team.gymplanner.core.*

/** Сауалнаманың сұрақтары, экрандағы ретімен */
enum class SurveyStep {
    NAME,
    GENDER,
    GOAL,
    BODY,
    ACTIVITY,
    DAYS,
    TIME,
    PLACE,
}

/**
 * Сауалнаманың толтырылып жатқан жауаптары. Бойы мен салмағы жазылған күйінде тұрады. Serializable
 * болғандықтан, экран бұрылса да жоғалмайды.
 */
data class Answers(
    val name: String = "",
    val gender: String = "",
    val goal: String? = null,
    val height: String = "",
    val weight: String = "",
    val activity: Int? = null,
    val days: List<Int> = emptyList(),
    val time: Int? = null, // тәулік басынан бері минут немесе VARIES
    val place: String? = null,
) : Serializable {
    val heightOk
        get() = height.isBlank() || parseHeight(height) != null

    val weightOk
        get() = weight.isBlank() || parseBodyWeight(weight) != null

    /** Бұл сұраққа жауап берілді, келесісіне өтуге болады */
    fun ready(step: SurveyStep) =
        when (step) {
            SurveyStep.NAME -> name.isNotBlank()
            SurveyStep.GENDER -> gender.isNotEmpty()
            SurveyStep.GOAL -> goal != null
            SurveyStep.BODY -> heightOk && weightOk
            SurveyStep.ACTIVITY -> activity != null
            SurveyStep.DAYS -> days.isNotEmpty()
            SurveyStep.TIME -> time != null
            SurveyStep.PLACE -> place != null
        }

    /** Барлық сұраққа жауап берілгеннен кейін ғана шақырылады */
    fun toProfile() =
        UserProfile(
            name.trim(),
            goal!!,
            parseHeight(height),
            activity!!,
            days.toSet(),
            time.takeIf { it != VARIES },
            place!!,
            gender,
        )
}

/** Бұрын сақталған профильді сауалнамада қайта ашу */
fun UserProfile.toAnswers(weightKg: Double?) =
    Answers(
        name,
        gender,
        goal,
        heightCm?.toString().orEmpty(),
        weightKg?.let { trimKg(it) }.orEmpty(),
        activity,
        days.sorted(),
        timeMinutes ?: VARIES,
        place,
    )

fun genderName(g: String) =
    if (g == "f") tr("Әйел", "Женщина", "Female") else tr("Ер", "Мужчина", "Male")

fun activityName(i: Int) =
    when (i) {
        0 -> tr("Аз қозғаламын", "Мало двигаюсь", "Mostly sitting")
        1 -> tr("Жеңіл", "Лёгкая", "Light")
        2 -> tr("Орташа", "Средняя", "Moderate")
        else -> tr("Жоғары", "Высокая", "High")
    }

fun activityAbout(i: Int) =
    when (i) {
        0 -> tr("Көбіне отырамын", "В основном сижу", "Little movement in a day")
        1 -> tr("Аптасына 1–2 жаттығу", "1–2 тренировки в неделю", "1–2 workouts a week")
        2 -> tr("Аптасына 3–4 жаттығу", "3–4 тренировки в неделю", "3–4 workouts a week")
        else -> tr("Аптасына 5 және одан көп", "5 и больше в неделю", "5 or more a week")
    }
