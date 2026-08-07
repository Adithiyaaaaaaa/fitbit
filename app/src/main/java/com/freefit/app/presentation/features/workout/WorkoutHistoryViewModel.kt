package com.freefit.app.presentation.features.workout

import androidx.lifecycle.viewModelScope
import com.freefit.app.domain.repository.WorkoutLogRepository
import com.freefit.app.presentation.base.BaseViewModel
import com.freefit.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WorkoutHistoryViewModel @Inject constructor(
    private val repository: WorkoutLogRepository
) : BaseViewModel<WorkoutHistoryState, WorkoutHistoryEvent>() {

    override fun initialState() = WorkoutHistoryState()

    init {
        onEvent(WorkoutHistoryEvent.LoadHistory)
    }

    override fun onEvent(event: WorkoutHistoryEvent) {
        when (event) {
            WorkoutHistoryEvent.LoadHistory -> fetchHistory()
        }
    }

    private fun fetchHistory() {
        viewModelScope.launch {
            repository.getHistory().onEach { result ->
                when (result) {
                    is Resource.Loading -> updateState { copy(isLoading = true) }
                    is Resource.Success -> updateState { copy(isLoading = false, history = result.data ?: emptyList()) }
                    is Resource.Error -> updateState { copy(isLoading = false, error = result.message) }
                }
            }.launchIn(this)
        }
    }
}
