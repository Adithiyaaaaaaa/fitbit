package com.freefit.app.presentation.features.progress

import androidx.lifecycle.viewModelScope
import com.freefit.app.domain.repository.ProgressRepository
import com.freefit.app.presentation.base.BaseViewModel
import com.freefit.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProgressViewModel @Inject constructor(
    private val repository: ProgressRepository
) : BaseViewModel<ProgressState, ProgressEvent>() {

    override fun initialState() = ProgressState()

    init {
        onEvent(ProgressEvent.LoadAnalytics)
    }

    override fun onEvent(event: ProgressEvent) {
        when (event) {
            ProgressEvent.LoadAnalytics -> loadAnalytics()
            is ProgressEvent.WeightInputChanged -> updateState { copy(weightInput = event.value) }
            is ProgressEvent.BodyFatInputChanged -> updateState { copy(bodyFatInput = event.value) }
            ProgressEvent.LogWeight -> logWeight()
        }
    }

    private fun loadAnalytics() {
        repository.getAnalytics().onEach { result ->
            when (result) {
                is Resource.Loading -> updateState { copy(isLoading = true) }
                is Resource.Success -> updateState { copy(isLoading = false, analytics = result.data) }
                is Resource.Error -> updateState { copy(isLoading = false, error = result.message) }
            }
        }.launchIn(viewModelScope)
    }

    private fun logWeight() {
        val weight = state.value.weightInput.toFloatOrNull() ?: return
        val bodyFat = state.value.bodyFatInput.toFloatOrNull()
        
        viewModelScope.launch {
            repository.logWeight(weight, bodyFat).onEach { result ->
                if (result is Resource.Success) {
                    updateState { copy(weightInput = "", bodyFatInput = "") }
                    loadAnalytics()
                }
            }.launchIn(this)
        }
    }
}
