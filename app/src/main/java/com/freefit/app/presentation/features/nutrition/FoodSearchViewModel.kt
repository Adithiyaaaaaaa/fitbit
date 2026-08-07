package com.freefit.app.presentation.features.nutrition

import androidx.lifecycle.viewModelScope
import com.freefit.app.domain.repository.FoodRepository
import com.freefit.app.presentation.base.BaseViewModel
import com.freefit.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FoodSearchViewModel @Inject constructor(
    private val repository: FoodRepository
) : BaseViewModel<FoodSearchState, FoodSearchEvent>() {

    override fun initialState() = FoodSearchState()

    private var searchJob: Job? = null

    init {
        repository.getRecent().onEach { list ->
            updateState { copy(recent = list) }
        }.launchIn(viewModelScope)
    }

    override fun onEvent(event: FoodSearchEvent) {
        when (event) {
            is FoodSearchEvent.QueryChanged -> {
                updateState { copy(query = event.query) }
                searchJob?.cancel()
                searchJob = viewModelScope.launch {
                    delay(500)
                    search()
                }
            }
            is FoodSearchEvent.BarcodeScanned -> {
                scanBarcode(event.code)
            }
            is FoodSearchEvent.ToggleFavorite -> {
                viewModelScope.launch {
                    repository.toggleFavorite(event.foodId, !event.currentStatus)
                }
            }
        }
    }

    private fun search() {
        if (state.value.query.isBlank()) {
            updateState { copy(results = emptyList()) }
            return
        }
        repository.searchFoods(state.value.query).onEach { result ->
            when (result) {
                is Resource.Loading -> updateState { copy(isLoading = true, results = result.data ?: emptyList()) }
                is Resource.Success -> updateState { copy(isLoading = false, results = result.data ?: emptyList()) }
                is Resource.Error -> updateState { copy(isLoading = false, error = result.message) }
            }
        }.launchIn(viewModelScope)
    }

    private fun scanBarcode(code: String) {
        repository.getFoodByBarcode(code).onEach { result ->
            when (result) {
                is Resource.Loading -> updateState { copy(isLoading = true) }
                is Resource.Success -> {
                    updateState { copy(isLoading = false, results = listOfNotNull(result.data)) }
                }
                is Resource.Error -> updateState { copy(isLoading = false, error = result.message) }
            }
        }.launchIn(viewModelScope)
    }
}
