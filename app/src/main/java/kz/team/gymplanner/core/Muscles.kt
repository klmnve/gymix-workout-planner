package kz.team.gymplanner.core

/** Күнге таңдалатын дене бөліктері және олардың бұлшықет нөмірлері */
class BodyPart(
    val id: String,
    val kk: String,
    val ru: String,
    val en: String,
    val muscles: Set<Int>,
)

val bodyParts =
    listOf(
        BodyPart("chest", "Кеуде", "Грудь", "Chest", setOf(4, 3)),
        BodyPart("back", "Арқа", "Спина", "Back", setOf(12, 101, 102, 9)),
        BodyPart("shoulders", "Иық", "Плечи", "Shoulders", setOf(2)),
        BodyPart("biceps", "Бицепс", "Бицепс", "Biceps", setOf(1, 13)),
        BodyPart("triceps", "Трицепс", "Трицепс", "Triceps", setOf(5)),
        BodyPart("forearms", "Білек", "Предплечья", "Forearms", setOf(103)),
        BodyPart("abs", "Пресс", "Пресс", "Abs", setOf(6, 14)),
        BodyPart("legs", "Аяқ", "Ноги", "Legs", setOf(10, 11, 7, 15, 106)),
        BodyPart("glutes", "Бөксе", "Ягодицы", "Glutes", setOf(8, 105)),
        BodyPart("cardio", "Кардио", "Кардио", "Cardio", setOf(107)),
        BodyPart("full", "Бүкіл дене", "Всё тело", "Full body", setOf(108)),
    )

/**
 * Статистикадағы алты ірі топ, bodyParts бөліктерінен жиналады. Радарда осы ретпен, сағат тілімен
 * тұрады.
 */
private fun big(id: String, kk: String, ru: String, en: String, vararg parts: String) =
    BodyPart(id, kk, ru, en, musclesIn(parts.toList()))

val bigParts =
    listOf(
        big("back", "Арқа", "Спина", "Back", "back"),
        big("chest", "Кеуде", "Грудь", "Chest", "chest"),
        big("abs", "Пресс", "Пресс", "Abs", "abs"),
        big("shoulders", "Иық", "Плечи", "Shoulders", "shoulders"),
        big("arms", "Қол", "Руки", "Arms", "biceps", "triceps", "forearms"),
        big("legs", "Аяқ", "Ноги", "Legs", "legs", "glutes"),
    )

fun partsFrom(saved: String) = saved.split(",").filter { id -> bodyParts.any { it.id == id } }

fun partsOf(muscles: Collection<Int>) =
    bodyParts.filter { p -> muscles.any { it in p.muscles } }.map { it.id }

fun musclesIn(parts: Collection<String>) =
    bodyParts.filter { it.id in parts }.flatMap { it.muscles }.toSet()

/** "Кеуде, трицепс" */
fun partsTitle(parts: Collection<String>, name: (BodyPart) -> String) =
    bodyParts
        .filter { it.id in parts }
        .joinToString(", ") { name(it).lowercase() }
        .replaceFirstChar { it.uppercase() }

fun partsTitleOf(muscles: Collection<Int>) =
    partsTitle(partsOf(muscles)) { tr(it.kk, it.ru, it.en) }
