package kz.team.gymplanner.core

import androidx.compose.runtime.*
import java.util.Locale

var lang by mutableStateOf("kk")

fun tr(kk: String, ru: String, en: String) =
    when (lang) {
        "ru" -> ru
        "en" -> en
        else -> kk
    }

/** Орысша сан есімнен кейінгі сөз: 1 сет, 2 сета, 5 сетов */
fun form(n: Int, one: String, few: String, many: String) =
    if (n % 10 == 1 && n % 100 != 11) one
    else if (n % 10 in 2..4 && n % 100 !in 12..14) few else many

/** Бір сөз үш тілде */
class Say(val kk: String, val ru: String, val en: String)

fun Say.here() = tr(kk, ru, en)

fun countText(n: Int) =
    if (n == 0) tr("жаттығу қосылмаған", "упражнений пока нет", "no exercises yet")
    else
        tr(
            "$n жаттығу",
            "$n " + form(n, "упражнение", "упражнения", "упражнений"),
            if (n == 1) "1 exercise" else "$n exercises",
        )

/** 1 тренировка, 2 тренировки, 5 тренировок */
fun workouts(n: Int) =
    tr(
        "$n жаттығу",
        "$n " + form(n, "тренировка", "тренировки", "тренировок"),
        if (n == 1) "1 workout" else "$n workouts",
    )

fun kg(v: Double) = "%,.0f ".format(Locale.US, v).replace(',', '\u00A0') + tr("кг", "кг", "kg")

/** 5.0 -> "5", 62.5 -> "62.5" */
fun trimKg(v: Double) = if (v % 1.0 == 0.0) v.toLong().toString() else v.toString()

fun volume(sets: List<WorkoutSet>) = sets.filter { it.isDone }.sumOf { it.weightKg * it.reps }

fun <T> swapUp(list: List<T>, i: Int): List<T> =
    if (i !in 1 until list.size) list
    else
        list.toMutableList().apply {
            this[i - 1] = list[i]
            this[i] = list[i - 1]
        }

/** Таңдалған тілдегі атауы */
val Exercise.title
    get() = tr(nameKk.ifEmpty { name }, nameRu.ifEmpty { name }, name)

private val muscleNames =
    mapOf(
        "Shoulders" to ("Иық" to "Плечи"),
        "Chest" to ("Кеуде" to "Грудь"),
        "Biceps" to ("Бицепс" to "Бицепс"),
        "Triceps" to ("Трицепс" to "Трицепс"),
        "Abs" to ("Пресс" to "Брюшной пресс"),
        "Quads" to ("Квадрицепс" to "Квадрицепс"),
        "Calves" to ("Балтыр" to "Икры"),
        "Glutes" to ("Бөксе" to "Ягодицы"),
        "Lats" to ("Арқаның кең еті" to "Широчайшие"),
        "Hamstrings" to ("Санның артқы еті" to "Подколенные сухожилия"),
        "Trapezius" to ("Трапеция" to "Трапеции"),
        "Upper back" to ("Арқаның жоғарғы бөлігі" to "Верх спины"),
        "Lower back" to ("Бел" to "Нижняя часть спины"),
        "Forearms" to ("Білек" to "Предплечья"),
        "Neck" to ("Мойын" to "Шея"),
        "Brachialis" to ("Иық еті (брахиалис)" to "Брахиалис"),
        "Soleus" to ("Камбала тәрізді ет" to "Камбаловидная мышца"),
        "Obliquus externus abdominis" to ("Іштің қиғаш еті" to "Косые мышцы живота"),
        "Serratus anterior" to ("Тісті ет" to "Зубчатая мышца"),
        "Abductors" to ("Санды сыртқа апаратын ет" to "Отводящие мышцы"),
        "Adductors" to ("Санды ішке қосатын ет" to "Приводящие мышцы"),
        "Cardio" to ("Кардио" to "Кардио"),
        "Full body" to ("Бүкіл дене" to "Всё тело"),
        "Other" to ("Басқа" to "Другое"),
    )

fun muscleName(n: String) = muscleNames[n]?.let { tr(it.first, it.second, n) } ?: n

private val equipmentNames =
    mapOf(
        "Barbell" to ("Штанга" to "Штанга"),
        "SZ-Bar" to ("EZ-штанга" to "EZ-штанга"),
        "Dumbbell" to ("Гантель" to "Гантели"),
        "Gym mat" to ("Кілемше" to "Коврик"),
        "Swiss Ball" to ("Фитбол" to "Фитбол"),
        "Pull-up bar" to ("Керме" to "Турник"),
        "none (bodyweight exercise)" to ("Құралсыз" to "Без оборудования"),
        "Bench" to ("Орындық" to "Скамья"),
        "Incline bench" to ("Көлбеу орындық" to "Наклонная скамья"),
        "Kettlebell" to ("Гір" to "Гиря"),
        "Resistance band" to ("Эспандер" to "Эспандер"),
        "Cable machine" to ("Блок" to "Блок"),
        "Machine" to ("Тренажер" to "Тренажёр"),
        "Smith machine" to ("Смит" to "Смит"),
        "Suspension" to ("Ілмек" to "Подвес"),
        "Plate" to ("Диск" to "Блин"),
        "Other" to ("Басқа" to "Другое"),
    )

fun equipmentName(n: String) =
    equipmentNames[n]?.let {
        tr(it.first, it.second, if (n.startsWith("none")) "Bodyweight" else n)
    } ?: n
