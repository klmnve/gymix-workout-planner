package kz.team.gymplanner.plan

import com.google.gson.JsonParseException
import com.google.gson.stream.MalformedJsonException
import java.io.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kz.team.gymplanner.core.*
import retrofit2.HttpException

private const val PAGE_SIZE = 100

/**
 * Wger-ден жаттығуларды жүктеп, базаға жазады. Экран тек базаны оқиды, сондықтан интернетсіз де
 * жұмыс істейді.
 */
class WgerRepository(
    private val api: WgerApi,
    private val store: ExerciseStore,
    private val names: () -> Map<Int, Pair<String, String>>,
) {
    /**
     * Тізім 100 жаттығудан бөліктеп келеді, әр бөлігі бірден жазылады: ортасында қате шықса,
     * жүктелгені қалады. Қате ағынды құлатпайды, SyncState.Failed болып шығады.
     */
    fun sync(): Flow<SyncState> = flow {
        emit(SyncState.Loading())
        val names = names()
        var offset = 0
        do {
            val page = api.exercises(PAGE_SIZE, offset)
            val list = page.results.orEmpty()
            if (offset == 0 && list.isEmpty()) return@flow emit(SyncState.Failed(SyncError.EMPTY))
            save(list, names)
            offset += PAGE_SIZE
            emit(SyncState.Loading(minOf(offset, page.count ?: offset), page.count))
        } while (page.next != null && list.isNotEmpty())
        emit(SyncState.Done)
    }
        .catch { emit(SyncState.Failed(reasonOf(it))) }
        .flowOn(Dispatchers.IO)

    private suspend fun save(list: List<WgerExercise>, names: Map<Int, Pair<String, String>>) =
        store.saveChanged(
            list.mapNotNull { it.toExercise()?.translated(names) },
            list
                .flatMap { it.muscles.orEmpty() }
                .mapNotNull { m ->
                    (m.name_en?.ifBlank { null } ?: m.name)?.let { Muscle(m.id, it) }
                }
                .distinct(),
            list
                .flatMap { it.equipment.orEmpty() }
                .mapNotNull { t -> t.name?.let { Equipment(t.id, it) } }
                .distinct(),
            list.flatMap { e -> e.muscles.orEmpty().map { ExerciseMuscle(e.id, it.id) } },
            list.flatMap { e -> e.equipment.orEmpty().map { ExerciseEquipment(e.id, it.id) } },
        )
}

/** Қатенің себебі: экранда әрқайсысының өз мәтіні бар */
fun reasonOf(e: Throwable): SyncError =
    when (e) {
        is InterruptedIOException -> SyncError.TIMEOUT // SocketTimeoutException да осыған жатады
        is HttpException,
        is JsonParseException,
        is MalformedJsonException -> SyncError.SERVER
        is EOFException,
        is KotlinNullPointerException -> SyncError.EMPTY // жауаптың ішінде ештеңе жоқ
        is IOException -> SyncError.NO_INTERNET
        else -> SyncError.SERVER
    }
