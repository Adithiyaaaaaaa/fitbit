package com.freefit.app.presentation.features.workout

import androidx.lifecycle.viewModelScope
import com.freefit.app.domain.repository.WorkoutRepository
import com.freefit.app.presentation.base.BaseViewModel
import com.freefit.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WorkoutBuilderViewModel @Inject constructor(
    private val repository: WorkoutRepository
) : BaseViewModel<WorkoutBuilderState, WorkoutBuilderEvent>() {

    override fun initialState() = WorkoutBuilderState()

    init {
        onEvent(WorkoutBuilderEvent.LoadTemplates)
    }

    override fun onEvent(event: WorkoutBuilderEvent) {
        when (event) {
            WorkoutBuilderEvent.LoadTemplates -> loadTemplates()
            is WorkoutBuilderEvent.CreateWorkout -> createWorkout(event.template)
            is WorkoutBuilderEvent.DuplicateWorkout -> duplicateWorkout(event.id)
            is WorkoutBuilderEvent.DeleteWorkout -> deleteWorkout(event.id)
        }
    }

    private fun loadTemplates() {
        viewModelScope.launch {
            repository.getWorkouts().onEach { result ->
                when (result) {
                    is Resource.Loading -> updateState { copy(isLoading = true) }
                    is Resource.Success -> updateState { copy(isLoading = false, templates = result.data ?: emptyList()) }
                    is Resource.Error -> updateState { copy(isLoading = false, error = result.message) }
                }
            }.launchIn(this)
        }
    }

    private fun createWorkout(template: com.freefit.app.data.remote.dto.WorkoutTemplateDto) {
        viewModelScope.launch {
            repository.createWorkout(template).onEach { result ->
                if (result is Resource.Success) loadTemplates()
            }.launchIn(this)
        }
    }

    private fun duplicateWorkout(id: String) {
        viewModelScope.launch {
            repository.duplicateWorkout(id).onEach { result ->
                if (result is Resource.Success) loadTemplates()
            }.launchIn(this)
        }
    }

    private fun deleteWorkout(id: String) {
        viewModelScope.launch {
            repository.deleteWorkout(id).onEach { result ->
                if (result is Resource.Success) loadTemplates()
            }.launchIn(this)
        }
    }
}
