package com.freefit.app.presentation.features.nutrition

import androidx.lifecycle.viewModelScope
import com.freefit.app.data.remote.dto.MealLogDto
import com.freefit.app.domain.repository.MealRepository
import com.freefit.app.presentation.base.BaseViewModel
import com.freefit.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MealLoggerViewModel @Inject constructor(
    private val repository: MealRepository
) : BaseViewModel<MealLoggerState, MealLoggerEvent>() {

    override fun initialState() = MealLoggerState()

    init {
        onEvent(MealLoggerEvent.LoadDailySummary)
    }

    override fun onEvent(event: MealLoggerEvent) {
        when (event) {
            is MealLoggerEvent.MealTypeSelected -> updateState { copy(selectedMealType = event.type) }
            is MealLoggerEvent.AddFoodEntry -> {
                val newList = state.value.currentEntries + event.entry
                updateState { copy(currentEntries = newList) }
            }
            MealLoggerEvent.SaveMeal -> saveMeal()
            MealLoggerEvent.LoadDailySummary -> loadSummary()
        }
    }

    private fun saveMeal() {
        val log = MealLogDto(
            meal_type = state.value.selectedMealType,
            entries = state.value.currentEntries
        )
        viewModelScope.launch {
            repository.logMeal(log).onEach { result ->
                when (result) {
                    is Resource.Loading -> updateState { copy(isLoading = true) }
                    is Resource.Success -> {
                        updateState { copy(isLoading = false, isSuccess = true, currentEntries = emptyList()) }
                        loadSummary()
                    }
                    is Resource.Error -> updateState { copy(isLoading = false, error = result.message) }
                }
            }.launchIn(this)
        }
    }

    private fun loadSummary() {
        viewModelScope.launch {
            repository.getDailySummary().onEach { result ->
                if (result is Resource.Success) {
                    updateState { copy(dailySummary = result.data) }
                }
            }.launchIn(this)
        }
    }
}
