package kz.team.gymplanner.plan

import com.google.gson.JsonSyntaxException
import com.google.gson.stream.MalformedJsonException
import java.io.EOFException
import java.net.*
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kz.team.gymplanner.core.*
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.*
import org.junit.Assert.*
import retrofit2.*

/** Серверсіз және базасыз тексеру: екеуінің де орнында жай сыныптар тұр */
class WgerRepositoryTest {
    /** Базаның орнына: не жазылғанын есте сақтайды */
    private class FakeStore : ExerciseStore {
        val exercises = mutableListOf<Exercise>()
        val muscles = mutableListOf<Muscle>()

        override suspend fun saveChanged(
            exercises: List<Exercise>,
            muscles: List<Muscle>,
            tools: List<Equipment>,
            muscleLinks: List<ExerciseMuscle>,
            toolLinks: List<ExerciseEquipment>,
        ) {
            this.exercises += exercises
            this.muscles += muscles
        }
    }

    /** Сервердің орнына: әр сұрауға кезекті жауабын береді не қатесін лақтырады */
    private class FakeApi(private val answers: List<() -> WgerPage>) : WgerApi {
        val offsets = mutableListOf<Int>()

        override suspend fun exercises(limit: Int, offset: Int): WgerPage {
            offsets += offset
            return answers[offsets.lastIndex]()
        }
    }

    private val store = FakeStore()

    private fun sync(vararg answers: () -> WgerPage): List<SyncState> = runBlocking {
        WgerRepository(FakeApi(answers.toList()), store) { emptyMap() }.sync().toList()
    }

    private fun page(id: Int, next: String? = null, count: Int? = null) =
        WgerPage(
            count,
            next,
            listOf(
                WgerExercise(
                    id,
                    listOf(WgerName(4, "Pectoralis major", "Chest")),
                    null,
                    null,
                    listOf(WgerTranslation(2, "Exercise $id", "<p>About</p>")),
                )
            ),
        )

    private fun failed(e: Throwable) = (sync({ throw e }).last() as SyncState.Failed).reason

    @After
    fun back() {
        lang = "kk"
    }

    @Test
    fun everyPageIsLoadedAndSaved() {
        val states = sync({ page(1, "next", 150) }, { page(2, null, 150) })
        assertEquals(
            listOf(
                SyncState.Loading(0, null),
                SyncState.Loading(100, 150),
                SyncState.Loading(150, 150),
                SyncState.Done,
            ),
            states,
        )
        assertEquals(listOf(1, 2), store.exercises.map { it.id })
        assertEquals("About", store.exercises[0].description)
        assertEquals("Chest", store.muscles[0].name)
    }

    @Test
    fun noInternet() {
        assertEquals(SyncError.NO_INTERNET, failed(UnknownHostException("wger.de")))
        assertEquals(SyncError.NO_INTERNET, failed(ConnectException()))
    }

    @Test fun timeout() = assertEquals(SyncError.TIMEOUT, failed(SocketTimeoutException()))

    @Test
    fun serverError() {
        val answer = Response.error<WgerPage>(500, "oops".toResponseBody())
        assertEquals(SyncError.SERVER, failed(HttpException(answer)))
        assertEquals(SyncError.SERVER, failed(JsonSyntaxException("<html>")))
        assertEquals(SyncError.SERVER, failed(MalformedJsonException("<html>")))
    }

    @Test
    fun emptyAnswer() {
        val empty = SyncState.Failed(SyncError.EMPTY)
        assertEquals(empty, sync({ WgerPage(0, null, emptyList()) }).last())
        assertEquals(empty, sync({ WgerPage(null, null, null) }).last())
        assertEquals(SyncError.EMPTY, failed(EOFException()))
        assertTrue(store.exercises.isEmpty())
    }

    /** Екінші бөлікте интернет үзілсе, бірінші бөлік базада қалады */
    @Test
    fun firstPageStaysAfterError() {
        val states = sync({ page(1, "next", 200) }, { throw SocketTimeoutException() })
        assertEquals(SyncState.Failed(SyncError.TIMEOUT), states.last())
        assertEquals(listOf(1), store.exercises.map { it.id })
    }

    @Test
    fun everyErrorHasItsOwnText() =
        listOf("kk", "ru", "en").forEach { l ->
            lang = l
            assertEquals(
                SyncError.entries.size,
                SyncError.entries.map { it.text(false) }.toSet().size,
            )
        }
}
