package kz.team.gymplanner.exercises

import java.io.File
import kz.team.gymplanner.core.*
import org.junit.Assert.*
import org.junit.Test

class CatalogTest {
    private val rows = File("src/main/assets/exercises.tsv").useLines { parseCatalog(it) }

    @Test
    fun complete() {
        assertEquals(451, rows.size)
        listOf<(Exercise) -> Any>({ it.id }, { it.name }, { it.nameRu }, { it.nameKk }).forEach { f
            ->
            assertEquals(451, rows.map { f(it.exercise) }.toSet().size)
        }
        assertTrue(
            rows.all { r ->
                catalogMuscles.any { it.id == r.muscleId } &&
                    catalogEquipment.any { it.id == r.equipmentId }
            }
        )
    }

    private val numbers = rows.map { it.exercise.id - CATALOG_START }

    /**
     * Әр жаттығудың еркекке де, әйелге де басы мен соңының суреті бар. Қозғалыссыз жаттығуда сурет
     * біреу.
     */
    @Test
    fun picturesExist() = numbers.forEach { n ->
        listOf("m", "f").forEach { who ->
            (if (n in Manual.holds) listOf("a") else listOf("a", "b")).forEach { side ->
                val file = File("src/main/assets/ex/$who/%03d$side.webp".format(n))
                assertTrue(file.path, file.length() > 1000)
            }
        }
    }

    @Test
    fun howToInThreeLanguages() =
        listOf("kk", "ru", "en").forEach { l ->
            val all = File("src/main/assets/howto_$l.tsv").useLines { parseHowTo(it) }
            assertEquals(numbers.toSet(), all.keys)
            all.forEach { (n, h) ->
                assertEquals("$l $n", 4, h.steps.size)
                assertTrue("$l $n", (h.steps + h.tip).all { it.length > 10 })
            }
        }

    @Test
    fun howToLine() {
        val h = parseHowTo(sequenceOf("7\tБір\tЕкі\tҮш\tТөрт\tКеңес", "")).getValue(7)
        assertEquals(listOf("Бір", "Екі", "Үш", "Төрт"), h.steps)
        assertEquals("Кеңес", h.tip)
    }

    @Test
    fun helpersAreKnown() = rows.forEach { r ->
        assertTrue(
            r.exercise.name,
            r.helpers.all { h -> h != r.muscleId && catalogMuscles.any { it.id == h } },
        )
    }

    @Test
    fun sameAsWger() {
        val all =
            File("src/main/assets/wger_same.tsv")
                .readLines()
                .filter { it.isNotBlank() }
                .map { l -> l.split('\t').map { it.toInt() } }
        assertEquals(all.size, all.map { it[0] }.toSet().size)
        assertTrue(all.all { it.size == 2 && it[1] in numbers })
    }
}
