package kz.team.gymplanner.plan

import android.content.Context
import kotlinx.coroutines.*
import kz.team.gymplanner.core.*
import kz.team.gymplanner.exercises.ExerciseDao

/**
 * Wger-де қазақшасы мүлде жоқ, орысшасы аз, сондықтан аудармасы өзімізде: assets/wger_names.tsv.
 * Бір жол - Wger нөмірі, орысша, қазақша атауы.
 */
fun parseNames(lines: Sequence<String>): Map<Int, Pair<String, String>> =
    lines
        .filter { it.isNotBlank() }
        .associate {
            val p = it.split('\t')
            p[0].toInt() to (p[1] to p[2])
        }

private var loadedNames: Map<Int, Pair<String, String>>? = null

fun wgerNames(context: Context) =
    loadedNames
        ?: context.assets
            .open("wger_names.tsv")
            .bufferedReader()
            .useLines { parseNames(it) }
            .also { loadedNames = it }

fun Exercise.translated(names: Map<Int, Pair<String, String>>) =
    if (inCatalog() || isCustom) this
    else names[id]?.let { copy(nameRu = it.first, nameKk = it.second) } ?: this

/** Бұрын жүктелген Wger жаттығулары: аударма файлы толықса, интернетсіз де атауы жаңарады */
suspend fun translateSaved(context: Context, dao: ExerciseDao) =
    withContext(Dispatchers.IO) {
        val names = wgerNames(context)
        val old = dao.allExercises()
        val changed = old.map { it.translated(names) }.filterIndexed { i, e -> e != old[i] }
        if (changed.isNotEmpty()) dao.saveExercises(changed)
    }
