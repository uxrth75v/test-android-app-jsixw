package com.just6weeks.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.just6weeks.app.data.ProgressRepository
import com.just6weeks.app.data.ProgressState
import com.just6weeks.app.data.Session
import com.just6weeks.app.data.WorkoutProgram
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = ProgressRepository(application)

    val progress: StateFlow<ProgressState> = repo.state.stateIn(
        viewModelScope, SharingStarted.Eagerly, ProgressState()
    )

    val sessions: StateFlow<List<Session>> = progress.map { p ->
        if (p.initialMax > 0) WorkoutProgram.buildProgram(p.initialMax) else emptyList()
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun submitInitialMax(max: Int) {
        viewModelScope.launch { repo.saveInitialMax(max) }
    }

    fun completeSession(sessionIndex: Int, reps: List<Int>) {
        viewModelScope.launch { repo.saveSessionResult(sessionIndex, reps) }
    }

    fun submitFinalTest(reps: Int) {
        viewModelScope.launch { repo.saveFinalTest(reps) }
    }

    fun resetProgram() {
        viewModelScope.launch { repo.resetAll() }
    }

    fun nextIncompleteSession(): Session? {
        val s = sessions.value
        val p = progress.value
        return s.firstOrNull { !p.isSessionDone(it.index) }
    }
}
