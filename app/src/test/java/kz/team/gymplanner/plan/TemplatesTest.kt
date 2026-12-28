package kz.team.gymplanner.plan

import java.io.File
import kz.team.gymplanner.core.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Test

class TemplatesTest {
    @After
    fun back() {
        lang = "kk"
    }

    private fun week(id: String, n: Int) = templateOf(id)!!.week(n).map { it.kk }

    @Test
    fun everyTemplateFitsAnyWeek() = templates.forEach { t ->
        (1..7).forEach { n ->
            val week = t.week(n)
            assertEquals("${t.id} $n", n, week.size)
            assertTrue(week.all { it.gym.size in 1..6 && it.street.size in 1..6 })
        }
    }

    @Test
    fun threeDaysGiveWholeSplit() = assertEquals(listOf("Push", "Pull", "Аяқ"), week("ppl", 3))

    @Test
    fun twoDaysJoinSplit() {
        assertEquals(listOf("Push + Pull", "Аяқ"), week("ppl", 2))
        assertEquals(6, templateOf("ppl")!!.week(2)[0].gym.size)
    }

    @Test fun oneDayTrainsWholeBody() = assertEquals(listOf("Бүкіл дене"), week("five", 1))

    @Test
    fun fiveDaySplitShrinks() =
        assertEquals(
            listOf("Кеуде", "Арқа", "Аяқ + иық және қол + кардио").size,
            week("five", 3).size,
        )

    @Test
    fun sixDaysRepeat() =
        assertEquals(
            listOf(
                "Жоғарғы бөлік",
                "Төменгі бөлік",
                "Жоғарғы бөлік",
                "Төменгі бөлік",
                "Жоғарғы бөлік",
                "Төменгі бөлік",
            ),
            week("ul", 6),
        )

    @Test
    fun joinedNameIsKnownInAnyLanguage() {
        val f = templateOf("ul")!!.week(1)[0]
        assertTrue(f.isNameOf("Всё тело", false))
        lang = "en"
        assertEquals("Full body", planName("Бүкіл дене"))
    }

    @Test
    fun suggestsOwnDaysFirst() {
        assertEquals(setOf(1, 3, 5), suggestDays(3, setOf(1, 3, 5)))
        assertTrue(suggestDays(4, setOf(1, 3, 5)).containsAll(setOf(1, 3, 5)))
        assertTrue(setOf(1, 3, 5).containsAll(suggestDays(2, setOf(1, 3, 5))))
    }

    @Test
    fun suggestsEvenRest() {
        val d = suggestDays(3, emptySet()).sorted()
        assertEquals(3, d.size)
        assertTrue(d.zipWithNext().all { (a, b) -> b - a >= 2 })
        assertEquals((1..7).toSet(), suggestDays(7, emptySet()))
    }

    @Test
    fun oldProgramsFindTemplate() {
        val s = guessSources(listOf("Push", "Pull", "Аяқ", "Менің күнім", "Верх тела"))
        assertEquals("ppl", s["Push"])
        assertEquals("ppl", s["Аяқ"])
        assertEquals("ul", s["Верх тела"])
        assertNull(s["Менің күнім"])
    }

    @Test
    fun previewTakesEveryDay() =
        assertEquals(
            listOf("Bench Press (Barbell)", "Lat Pulldown (Cable)", "Squat (Barbell)"),
            templates[0].preview(3, false),
        )

    @Test
    fun savedNameFoundInAnyLanguage() {
        val f = templateOf("ul")!!.days[0]
        assertTrue(f.isNameOf("Верх тела", false))
        assertTrue(f.isNameOf("Жоғарғы бөлік (далада)", true))
        assertFalse(f.isNameOf("Верх тела", true))
        assertFalse(f.isNameOf("Менің күнім", false))
    }

    @Test
    fun savedNameShownInChosenLanguage() {
        lang = "ru"
        assertEquals("Низ тела (улица)", planName("Lower body (outdoors)"))
        assertEquals("Арнольд: плечи, руки", planName("Арнольд: иық, қол"))
    }

    @Test
    fun planNamesFollowLanguage() {
        lang = "ru"
        assertEquals("Плечи и руки", planName("Иық және қол"))
        assertEquals("Грудь (улица)", planName("Chest (outdoors)"))
        assertEquals("Грудь, трицепс", planName("Кеуде, трицепс"))
        assertEquals("Мой день", planName("Мой день"))
        assertEquals("", planName(""))
    }

    @Test
    fun groupedBySource() {
        val list =
            listOf(
                WorkoutProgram(4, "Менікі"),
                WorkoutProgram(3, "Push", "ppl"),
                WorkoutProgram(2, "Pull", "ppl"),
                WorkoutProgram(1, "Ескі", ""),
            )
        val g = groups(list)
        assertEquals(listOf(null, "ppl"), g.map { it.first?.id })
        assertEquals(listOf(4L, 1L), g[0].second.map { it.id })
        assertEquals(2, g[1].second.size)
    }

    @Test fun unknownSourceIsOwn() = assertNull(templateOf(OWN))

    /** Үлгілердегі барлық атау қосымшаның өз тізімінде бар */
    @Test
    fun templatesUseCatalog() {
        val names = File("src/main/assets/exercises.tsv").readLines().map { it.split('\t')[1] }
        templates
            .flatMap { it.days }
            .forEach { f ->
                assertTrue(f.en, f.gym.isNotEmpty() && f.street.isNotEmpty())
                (f.gym + f.street).forEach { assertTrue(it, it in names) }
            }
    }

    @Test
    fun exactNameWinsOverLonger() {
        val all =
            listOf("Wide Squat (Barbell)", "Squat (Barbell)", "Leg Press (Machine) Wide")
                .mapIndexed { i, name ->
                    Exercise(i, name, "", null)
                }
        val legs = templateOf("ppl")!!.days[2]
        assertEquals(listOf(1, 2), legs.find(all, false))
        assertTrue(legs.find(emptyList(), false).isEmpty())
    }
}
