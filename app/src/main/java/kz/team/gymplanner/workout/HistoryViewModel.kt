package kz.team.gymplanner.workout

import android.app.Application
import androidx.lifecycle.*
import java.io.File
import java.time.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kz.team.gymplanner.core.*

/** Тарих беті: күнтізбеде таңдалған ай мен күн, жаттығуды қарау және өшіру */
class HistoryViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = WorkoutDatabase.get(app).workoutDao()
    private val _month = MutableStateFlow(YearMonth.now())
    val month: StateFlow<YearMonth> = _month.asStateFlow()
    private val _day = MutableStateFlow<LocalDate?>(null)
    /** null - айдың барлық жаттығуы көрінеді */
    val day: StateFlow<LocalDate?> = _day.asStateFlow()

    fun showMonth(month: YearMonth) {
        _month.value = month
        _day.value = null
    }

    /** Таңдалған күнді қайта басса, бүкіл ай көрсетіледі */
    fun pickDay(day: LocalDate?) {
        _day.value = day.takeIf { it != _day.value }
    }

    fun exercisesOf(sessionId: Long): Flow<List<SessionExercise>> = dao.exercisesOf(sessionId)

    fun delete(s: WorkoutSession) = viewModelScope.launch {
        dao.discard(s)
        s.photo?.let { File(it).delete() }
    }
}
