package kz.team.gymplanner.exercises

import android.app.Application
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kz.team.gymplanner.core.*

/** Табылған жаттығулар және олар қай сүзгімен ізделгені */
class Found(val filter: Filter, val list: List<Exercise>)

@OptIn(ExperimentalCoroutinesApi::class)
class ExercisesViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = WorkoutDatabase.get(app).exerciseDao()
    private val _filter = MutableStateFlow(Filter())
    val filter: StateFlow<Filter> = _filter.asStateFlow()

    /** Бұлшықет не құрал ауысқанда ғана база қайта оқылады, мәтін жадта ізделеді */
    private val rows =
        _filter
            .map { it.muscle to it.tool }
            .distinctUntilChanged()
            .flatMapLatest { (muscle, tool) -> dao.filtered(muscle, tool) }

    /** null - әлі оқылып жатыр */
    val found: StateFlow<Found?> =
        combine(rows, _filter, dao.muscleLinks(), snapshotFlow { lang }) { all, f, links, _ ->
                val near = links.filter { it.muscleId in f.only }.map { it.exerciseId }.toSet()
                Found(f, all.pick(f, near) { Manual.number(app, it.id) != null })
            }
            .flowOn(Dispatchers.Default)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val muscles = dao.muscles()
    val tools = dao.equipment()
    val groups = dao.muscleOf().map { l -> l.associate { it.id to it.name } }
    val frequent = dao.frequent()

    fun search(text: String) = _filter.update { it.copy(text = text) }

    /** Бұлшықет қолмен таңдалса, күннің бұлшықеттері бойынша сүзу тоқтайды */
    fun pickMuscle(id: Int?) = _filter.update { it.copy(muscle = id, only = emptySet()) }

    fun pickTool(id: Int?) = _filter.update { it.copy(tool = id) }

    fun showWger(on: Boolean) = _filter.update { it.copy(wger = on) }

    /** Бет ашылғанда: тек осы бұлшықеттердің жаттығулары ұсынылады */
    fun suggest(muscles: Set<Int>) = _filter.update { it.copy(only = muscles) }

    fun clear() {
        _filter.value = Filter()
    }

    /** Өз жаттығуы: нөмірі теріс, сондықтан Wger нөмірлерімен шатаспайды */
    fun create(name: String, muscleIds: Set<Int>, toolId: Int?) = viewModelScope.launch {
        val id = -(System.currentTimeMillis() / 1000).toInt()
        dao.saveExercises(listOf(Exercise(id, name.trim(), "", null, true)))
        dao.saveMuscleLinks(muscleIds.map { ExerciseMuscle(id, it) })
        toolId?.let { dao.saveEquipmentLinks(listOf(ExerciseEquipment(id, it))) }
    }
}
