package kz.team.gymplanner.exercises

import android.content.Context
import kz.team.gymplanner.core.*

/**
 * Қалай жасау керегі: төрт қадам және бір кеңес. assets/howto_kk.tsv, howto_ru.tsv, howto_en.tsv
 * ішінде
 */
class HowTo(val steps: List<String>, val tip: String)

fun parseHowTo(lines: Sequence<String>): Map<Int, HowTo> =
    lines
        .filter { it.isNotBlank() }
        .associate {
            val p = it.split('\t')
            p[0].toInt() to HowTo(p.subList(1, p.lastIndex), p.last())
        }

/**
 * Тізімнің базаға жазылмайтын бөлігі: суреттері, нұсқаулары және көмекші бұлшықеттері. Бір рет
 * оқылып, жадта тұрады.
 */
object Manual {
    private var same: Map<Int, Int>? = null
    private var helpers: Map<Int, List<Int>>? = null
    private val texts = mutableMapOf<String, Map<Int, HowTo>>()

    private fun <T> read(context: Context, name: String, parse: (Sequence<String>) -> T) =
        context.assets.open(name).bufferedReader().useLines(parse)

    /**
     * Тізіміміздегі нөмірі. Wger-дің дәл сондай жаттығуына да біздің сурет пен нұсқау беріледі:
     * assets/wger_same.tsv
     */
    fun number(context: Context, id: Int): Int? =
        if (id > CATALOG_START) id - CATALOG_START
        else
            (same
                ?: read(context, "wger_same.tsv") { l ->
                        l.filter { it.isNotBlank() }
                            .associate { it.split('\t').let { p -> p[0].toInt() to p[1].toInt() } }
                    }
                    .also { same = it })[id]

    /** Қозғалыссыз жаттығулар (ілініп не тіреліп тұру): суреті біреу ғана */
    val holds = setOf(86, 123, 145, 256, 444)

    fun moves(context: Context, id: Int) = number(context, id) !in holds

    /** end - қозғалыстың соңы */
    fun picture(context: Context, id: Int, female: Boolean, end: Boolean) =
        number(context, id)?.let {
            "file:///android_asset/ex/" +
                (if (female) "f/" else "m/") +
                "$it".padStart(3, '0') +
                (if (end && it !in holds) "b" else "a") +
                ".webp"
        }

    fun text(context: Context, id: Int, lang: String) =
        number(context, id)?.let { n ->
            synchronized(texts) {
                texts.getOrPut(lang) { read(context, "howto_$lang.tsv", ::parseHowTo) }
            }[n]
        }

    fun helpers(context: Context, id: Int) =
        number(context, id)
            ?.let { n ->
                (helpers
                    ?: read(context, "exercises.tsv") { l ->
                            parseCatalog(l).associate {
                                it.exercise.id - CATALOG_START to it.helpers
                            }
                        }
                        .also { helpers = it })[n]
            }
            .orEmpty()
}
