package kz.team.gymplanner.plan

import android.app.Application
import androidx.lifecycle.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kz.team.gymplanner.core.*

/** Жаттығулар тізімін қосымша ашылғанда бір рет, сосын «Жаңарту» басылғанда жаңартады */
class SyncViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = WorkoutDatabase.get(app).exerciseDao()
    private val repository = WgerRepository(createWgerApi(), dao) { wgerNames(app) }
    private val _state = MutableStateFlow<SyncState>(SyncState.Loading())
    val state: StateFlow<SyncState> = _state.asStateFlow()
    private var job: Job? = null

    init {
        start()
    }

    /** Алдымен өз тізіміміз (интернетсіз), сосын Wger. Жүріп жатса, екінші рет басталмайды. */
    fun start() {
        if (job?.isActive == true) return
        _state.value = SyncState.Loading()
        job = viewModelScope.launch {
            loadCatalog(getApplication(), dao)
            translateSaved(getApplication(), dao)
            repository.sync().collect { _state.value = it }
        }
    }
}
