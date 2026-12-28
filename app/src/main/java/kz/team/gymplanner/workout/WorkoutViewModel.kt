package kz.team.gymplanner.workout

import android.app.Application
import androidx.lifecycle.*
import androidx.room.withTransaction
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.*
import kz.team.gymplanner.core.*

/** Жүріп жатқан жаттығу. Әр сет бірден базаға жазылады, сондықтан қосымша жабылса да жоғалмайды. */
@OptIn(ExperimentalCoroutinesApi::class)
class WorkoutViewModel(app: Application) : AndroidViewModel(app) {
    private val db = WorkoutDatabase.get(app)
    private val dao = db.workoutDao()
    val timer = WorkoutTimer(app, viewModelScope)
    val session = MutableStateFlow<WorkoutSession?>(null)
    private val previous = MutableStateFlow<Map<Int, List<WorkoutSet>>>(emptyMap())
    /** null - әлі оқылып жатыр */
    val items: StateFlow<List<WorkoutItem>?> =
        session
            .flatMapLatest { s ->
                if (s == null) flowOf(null)
                else combine(dao.exercisesOf(s.id), dao.setsOf(s.id), previous, ::itemsOf)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val muscles = session.flatMapLatest {
        if (it == null) flowOf(emptyList()) else dao.musclesOf(it.id)
    }
    val exercises =
        db.exerciseDao()
            .all()
            .map { l -> l.associateBy { it.id } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    init {
        viewModelScope.launch { dao.activeSession()?.let { open(it) } }
    }

    private suspend fun open(s: WorkoutSession) {
        val known = dao.exercisesOf(s.id).first()
        // ескі нұсқада басталған жаттығудың баптау жолдары болмайды
        val ids = dao.setsOf(s.id).first().map { it.exerciseId }.distinct()
        (ids - known.map { it.exerciseId }.toSet()).forEachIndexed { i, id ->
            dao.saveExercise(SessionExercise(s.id, id, known.size + i, defaultRest(id)))
        }
        previous.value =
            (ids + known.map { it.exerciseId }).distinct().associateWith { dao.previousSets(it) }
        session.value = s
    }

    private suspend fun defaultRest(exerciseId: Int) =
        dao.lastRest(exerciseId) ?: ProfileStore.profile.value?.restSeconds ?: 90

    private val lock = Mutex()

    /** Жаңа жаттығу ашады. Бірі жүріп жатса, жаңасы басталмай, сол ашылады. */
    private fun begin(create: suspend () -> Unit) = viewModelScope.launch {
        lock.withLock {
            if (session.value == null) {
                if (dao.activeSession() == null) db.withTransaction { create() }
                dao.activeSession()?.let { open(it) }
            }
        }
    }

    /** programId = null - бос жаттығу */
    fun start(programId: Long?) = begin {
        val program = db.programDao().programs().first().firstOrNull { it.id == programId }
        val id =
            dao.start(
                WorkoutSession(
                    startedAt = System.currentTimeMillis(),
                    title = program?.name.orEmpty(),
                )
            )
        db.programDao()
            .exercises()
            .first()
            .filter { it.programId == programId }
            .distinctBy { it.exerciseId }
            .forEachIndexed { i, e ->
                dao.saveExercise(SessionExercise(id, e.exerciseId, i, defaultRest(e.exerciseId)))
                repeat(SETS_PER_EXERCISE) {
                    dao.saveSet(WorkoutSet(sessionId = id, exerciseId = e.exerciseId))
                }
            }
    }

    /**
     * Бұрынғы жаттығуды қайталау: жаттығулары, сеттері, салмағы мен реті жаңасына көшіріледі, тек
     * құсбелгілері бос тұрады
     */
    fun repeat(sessionId: Long) = begin {
        val old = dao.session(sessionId) ?: return@begin
        val info = dao.exercisesOf(sessionId).first()
        val sets = dao.setsOf(sessionId).first().filter { it.isDone }.groupBy { it.exerciseId }
        val id =
            dao.start(WorkoutSession(startedAt = System.currentTimeMillis(), title = old.title))
        repeatOrder(info, sets).forEachIndexed { i, e ->
            val rest = info.firstOrNull { it.exerciseId == e }?.restSeconds ?: defaultRest(e)
            dao.saveExercise(SessionExercise(id, e, i, rest))
            sets.getValue(e).forEach {
                dao.saveSet(it.copy(id = 0, sessionId = id, isDone = false))
            }
        }
    }

    fun addExercise(exerciseId: Int) = viewModelScope.launch {
        val s = session.value ?: return@launch
        val now = dao.exercisesOf(s.id).first()
        if (now.any { it.exerciseId == exerciseId }) {
            addSet(exerciseId)
            return@launch
        }
        val prev = dao.previousSets(exerciseId)
        previous.value += exerciseId to prev
        dao.saveExercise(
            SessionExercise(
                s.id,
                exerciseId,
                (now.maxOfOrNull { it.position } ?: -1) + 1,
                defaultRest(exerciseId),
            )
        )
        dao.saveSet(WorkoutSet(sessionId = s.id, exerciseId = exerciseId))
    }

    /** Кг мен рет алдыңғы сеттен көшіріледі */
    fun addSet(exerciseId: Int) = viewModelScope.launch {
        val s = session.value ?: return@launch
        dao.saveSet(
            nextSet(
                s.id,
                exerciseId,
                dao.setsOf(s.id).first().filter { it.exerciseId == exerciseId },
                previous.value[exerciseId].orEmpty(),
            )
        )
    }

    fun save(set: WorkoutSet) = viewModelScope.launch { dao.saveSet(set) }

    fun delete(set: WorkoutSet) = viewModelScope.launch { dao.deleteSet(set) }

    fun update(info: SessionExercise) = viewModelScope.launch { dao.saveExercise(info) }

    fun remove(item: WorkoutItem) = viewModelScope.launch {
        dao.deleteSets(item.info.sessionId, item.id)
        dao.deleteExercise(item.info)
    }

    /** Басқа жаттығуға ауыстыру: орны мен сет саны қалады, кг мен рет тазарады */
    fun replace(item: WorkoutItem, exerciseId: Int) = viewModelScope.launch {
        if (dao.exercisesOf(item.info.sessionId).first().any { it.exerciseId == exerciseId })
            return@launch
        previous.value += exerciseId to dao.previousSets(exerciseId)
        dao.saveExercise(
            item.info.copy(
                exerciseId = exerciseId,
                restSeconds = defaultRest(exerciseId),
                note = "",
            )
        )
        item.sets.forEach {
            dao.saveSet(it.copy(exerciseId = exerciseId, weightKg = 0.0, reps = 0, isDone = false))
        }
        dao.deleteExercise(item.info)
    }

    fun moveUp(list: List<WorkoutItem>, i: Int) = viewModelScope.launch {
        swapUp(list, i).forEachIndexed { n, e -> dao.saveExercise(e.info.copy(position = n)) }
    }

    fun pair(a: WorkoutItem, b: WorkoutItem, all: List<WorkoutItem>) = viewModelScope.launch {
        val group = groupFor(a, b, all)
        (a.sets + b.sets).forEach { dao.saveSet(it.copy(supersetGroup = group)) }
    }

    fun unpair(item: WorkoutItem, all: List<WorkoutItem>) = viewModelScope.launch {
        unpaired(item, all).forEach { dao.saveSet(it.copy(supersetGroup = null)) }
    }

    fun discard() = viewModelScope.launch {
        session.value?.let { dao.discard(it) }
        close()
    }

    fun finish(title: String, note: String, photo: String?, finishedAt: Long) =
        viewModelScope.launch {
            session.value?.let {
                dao.update(
                    it.copy(
                        title = title.trim(),
                        note = note.trim(),
                        photo = photo,
                        finishedAt = finishedAt,
                    )
                )
            }
            close()
        }

    private fun close() {
        timer.stop()
        timer.resetWatch()
        session.value = null
    }
}
