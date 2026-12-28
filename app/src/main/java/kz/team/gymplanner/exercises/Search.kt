package kz.team.gymplanner.exercises

import java.text.Collator
import java.util.Locale
import kz.team.gymplanner.core.*

private val similar =
    mapOf(
        'ё' to 'е',
        'ә' to 'а',
        'ғ' to 'г',
        'қ' to 'к',
        'ң' to 'н',
        'ө' to 'о',
        'ұ' to 'у',
        'ү' to 'у',
        'һ' to 'х',
        'і' to 'и',
    )

/** Іздеу үшін ықшамдау: кіші әріп, белгілерсіз, қазақ әріптері орысша пернетақтамен де табылады */
fun searchKey(s: String) =
    s.lowercase().map { c -> similar[c] ?: if (c.isLetterOrDigit()) c else ' ' }.joinToString("")

/**
 * Сұраудың әр сөзі. Ұзын сөздің соңғы дауыстысы алынады: «гантели» деп жазса да «Гантель» шығады
 */
fun searchWords(text: String) =
    searchKey(text)
        .split(' ')
        .filter { it.isNotEmpty() }
        .map { if (it.length >= 5 && it.last() in "аеиоуыьяюйs") it.dropLast(1) else it }

/**
 * Барлық сөз үш тілдегі атаулардың бірінде болуы керек, әйтпесе null. Аз сан - дәлірек: алдымен
 * сұраудан басталатын қысқа атаулар шығады.
 */
fun Exercise.matchRank(words: List<String>): Int? {
    if (words.isEmpty()) return 0
    return listOf(name, nameRu, nameKk)
        .mapNotNull { n ->
            val key = searchKey(n).trim()
            if (words.any { it !in key }) null
            else key.split(' ').count { it.isNotEmpty() } + if (key.startsWith(words[0])) 0 else 100
        }
        .minOrNull()
}

/** Тізімнің сүзгілері. Бәрі бос тұрса, барлық жаттығу көрінеді. */
data class Filter(
    val text: String = "",
    val muscle: Int? = null,
    val tool: Int? = null,
    /** Жоспарланған күннің бұлшықеттері: іздеу бос тұрғанда тек солардың жаттығулары шығады */
    val only: Set<Int> = emptySet(),
    /** Тек Wger API-ден келген жаттығулар */
    val wger: Boolean = false,
)

/**
 * Сүзгіге сай жаттығулар: алдымен өз тізіміміз, сосын Wger, әрқайсысының ішінде іздеуге ең жақыны
 * бірінші. near - күннің бұлшықеттеріне сай нөмірлер, isTwin - Wger жаттығуы біздің тізімде де бар:
 * ортақ тізімде ол қайталанбайды, ал тек Wger көрсетілгенде бәрі шығады.
 */
fun List<Exercise>.pick(
    f: Filter,
    near: Set<Int> = emptySet(),
    isTwin: (Exercise) -> Boolean = { false },
): List<Exercise> {
    val words = searchWords(f.text)
    val nearOnly = words.isEmpty() && f.only.isNotEmpty() && f.muscle == null
    val order = Collator.getInstance(Locale("ru"))
    return asSequence()
        .filter { if (f.wger) it.fromWger() else !it.fromWger() || !isTwin(it) }
        .filter { !nearOnly || it.id in near }
        .mapNotNull { e -> e.matchRank(words)?.let { e to it } }
        .sortedWith(
            compareBy<Pair<Exercise, Int>> { it.first.fromWger() }
                .thenBy { it.second }
                .thenBy(order) { it.first.title.trimStart('«') }
        )
        .map { it.first }
        .toList()
}
