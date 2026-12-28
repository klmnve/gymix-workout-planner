package kz.team.gymplanner.plan

import android.app.Application
import androidx.lifecycle.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kz.team.gymplanner.core.*

/** Әзірге тек қосымшаның өз тізімін базаға жазады. Wger-ден жүктеуді 1-адам қосады. */
class SyncViewModel(app: Application) : AndroidViewModel(app) {
    private val _state = MutableStateFlow<SyncState>(SyncState.Done)
    val state: StateFlow<SyncState> = _state.asStateFlow()

    init {
        start()
    }

    fun start() {
        val dao = WorkoutDatabase.get(getApplication()).exerciseDao()
        viewModelScope.launch { loadCatalog(getApplication(), dao) }
    }
}
