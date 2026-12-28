package kz.team.gymplanner.plan

import com.google.gson.Gson
import java.io.File
import kz.team.gymplanner.core.*
import org.junit.*
import org.junit.Assert.*

class WgerApiTest {
    private val names = File("src/main/assets/wger_names.tsv").useLines { parseNames(it) }

    private fun exercise(name: String?) =
        WgerExercise(1, null, null, null, listOf(WgerTranslation(2, name, "<p>x</p>")))

    @After
    fun back() {
        lang = "kk"
    }

    /** Wger-дің шын жауабының қысқартылған түрі: біз білмейтін өрістер кедергі емес */
    @Test
    fun realAnswer() {
        val json =
            """
            {"count": 989, "next": "https://wger.de/api/v2/exerciseinfo/?limit=100&offset=100",
             "results": [{"id": 73, "uuid": "5da6340b", "category": {"id": 11, "name": "Chest"},
               "muscles": [{"id": 4, "name": "Pectoralis major", "name_en": "Chest"}],
               "equipment": [{"id": 1, "name": "Barbell"}],
               "images": [{"id": 3, "image": "https://wger.de/media/1.png", "is_main": true}],
               "translations": [{"id": 5, "language": 1, "name": "Bankdrücken"},
                 {"id": 9, "language": 2, "name": " Bench Press ", "description": "<p>Lie down</p>"}]}]}
            """
        val page = Gson().fromJson(json, WgerPage::class.java)
        assertEquals(989, page.count)
        assertEquals(
            Exercise(73, "Bench Press", "Lie down", "https://wger.de/media/1.png"),
            page.results!!.single().toExercise(),
        )
    }

    @Test
    fun withoutEnglishNameSkipped() {
        assertNull(exercise(" ").toExercise())
        assertNull(exercise(null).toExercise())
        assertNull(Gson().fromJson("""{"id": 7}""", WgerExercise::class.java).toExercise())
    }

    @Test fun htmlRemoved() = assertEquals("x", exercise("Squat").toExercise()!!.description)

    @Test
    fun namesAreTranslated() {
        assertEquals(989, names.size)
        assertTrue(names.values.all { it.first.isNotBlank() && it.second.isNotBlank() })
        val e = Exercise(73, "Bench Press", "", null).translated(names)
        lang = "ru"
        assertEquals("Жим лёжа", e.title)
        lang = "kk"
        assertEquals("Жатып итеру", e.title)
        lang = "en"
        assertEquals("Bench Press", e.title)
    }

    @Test
    fun ownExerciseKeepsItsName() {
        val e = Exercise(-5, "Менікі", "", null, true)
        assertEquals(e, e.translated(names))
    }
}
