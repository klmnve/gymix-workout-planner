package kz.team.gymplanner.exercises

import java.io.File
import kz.team.gymplanner.core.*
import org.junit.Assert.*
import org.junit.Test

class SearchTest {
    private val rows = File("src/main/assets/exercises.tsv").useLines { parseCatalog(it) }

    private fun find(q: String) =
        rows
            .map { it.exercise }
            .filter { it.matchRank(searchWords(q)) != null }
            .sortedBy { it.matchRank(searchWords(q)) }
            .map { it.name }

    @Test
    fun threeLanguages() =
        listOf("bench press barbell", "жим лежа штанга", "жатып итеру штанга").forEach {
            assertTrue(it, "Bench Press (Barbell)" in find(it))
        }

    @Test fun kazakhLettersOptional() = assertEquals(find("қолды жаю"), find("колды жаю"))

    @Test
    fun wordFormsAndYo() {
        assertTrue("Bench Press (Smith Machine)" in find("ЖИМ ЛЕЖА СМИТ"))
        assertTrue("Bicep Curl (Dumbbell)" in find("гантели бицепс"))
    }

    @Test
    fun closestFirst() {
        assertTrue(find("жим лежа").take(4).all { it.startsWith("Bench Press (") })
        assertTrue(find("squat").first().startsWith("Squat"))
    }

    @Test fun nothing() = assertTrue(find("абракадабра").isEmpty())

    // ---------- Сүзгі: өз тізіміміз бен Wger ----------
    private val own = Exercise(CATALOG_START + 1, "Squat (Barbell)", "", null)
    private val mine = Exercise(-5, "Менің жаттығуым", "", null, true)
    private val wger = Exercise(10, "Air Squat", "", null)
    private val twin = Exercise(11, "Barbell Squat", "", null) // біздің тізімде де бар
    private val all = listOf(wger, twin, mine, own)

    private fun show(f: Filter, near: Set<Int> = emptySet()) =
        all.pick(f, near) { it == twin }.map { it.id }

    @Test
    fun ownListFirstWithoutTwins() = assertEquals(listOf(own.id, mine.id, wger.id), show(Filter()))

    @Test
    fun wgerShowsEverythingFromApi() =
        assertEquals(listOf(wger.id, twin.id), show(Filter(wger = true)))

    @Test
    fun suggestedMusclesUntilSearch() {
        assertEquals(listOf(wger.id), show(Filter(only = setOf(10)), setOf(wger.id)))
        assertEquals(
            listOf(own.id, wger.id),
            show(Filter(text = "squat", only = setOf(10)), setOf(wger.id)),
        )
    }
}
