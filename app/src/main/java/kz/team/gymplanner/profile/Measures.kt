package kz.team.gymplanner.profile

import kotlin.math.roundToLong
import kz.team.gymplanner.core.*

/** Өрістерге жазылған сандарды тексеру. Қате не шектен тыс болса null қайтады. */
fun parseHeight(s: String) = s.trim().toIntOrNull()?.takeIf { it in 100..250 }

fun parseBodyWeight(s: String) =
    s.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it in 25.0..300.0 }

fun parseSize(s: String) = s.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it in 10.0..300.0 }

/** −0.1 және +0.1 батырмалары. Өріс бос болса, соңғы салмақтан басталады. */
fun stepWeight(text: String, last: Double?, by: Double): String {
    if (text.isBlank() && last == null) return "65"
    val from = parseBodyWeight(text) ?: last ?: 65.0
    return trimKg(((from + by) * 10).roundToLong() / 10.0)
}

val BodyMeasurement.sizes
    get() =
        listOf(
            tr("Бел", "Талия", "Waist") to waistCm,
            tr("Кеуде", "Грудь", "Chest") to chestCm,
            tr("Жамбас", "Бёдра", "Hips") to hipsCm,
            tr("Қол", "Рука", "Arm") to armCm,
        )

fun cm(v: Double) = trimKg(v) + "\u00A0" + tr("см", "см", "cm")
