package kz.team.gymplanner.profile

import android.app.Application
import androidx.lifecycle.*
import java.io.File
import kotlinx.coroutines.launch
import kz.team.gymplanner.core.*

/** Салмақ пен өлшемдерді жазу және өшіру. Тізімнің өзі Gym.body арқылы келеді. */
class BodyViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = WorkoutDatabase.get(app).measurementDao()

    fun save(m: BodyMeasurement, onDone: (undo: () -> Unit) -> Unit) = viewModelScope.launch {
        val id = dao.add(m)
        onDone { delete(m.copy(id = id)) }
    }

    fun delete(m: BodyMeasurement) = viewModelScope.launch {
        dao.delete(m)
        m.photoUri?.let { File(it).delete() }
    }
}
