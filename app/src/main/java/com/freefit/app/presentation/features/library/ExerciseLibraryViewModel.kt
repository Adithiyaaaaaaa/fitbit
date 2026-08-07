package com.freefit.app.presentation.features.library

import androidx.lifecycle.viewModelScope
import com.freefit.app.domain.repository.ExerciseRepository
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
class ExerciseLibraryViewModel @Inject constructor(
    private val repository: ExerciseRepository
) : BaseViewModel<ExerciseLibraryState, ExerciseLibraryEvent>() {

    override fun initialState() = ExerciseLibraryState()

    private var searchJob: Job? = null

    init {
        loadData()
        repository.getFavorites().onEach { favs ->
            updateState { copy(favorites = favs) }
        }.launchIn(viewModelScope)

        repository.getRecentlyViewed().onEach { recent ->
            updateState { copy(recentlyViewed = recent) }
        }.launchIn(viewModelScope)
    }

    override fun onEvent(event: ExerciseLibraryEvent) {
        when (event) {
            is ExerciseLibraryEvent.SearchQueryChanged -> {
                updateState { copy(searchQuery = event.query) }
                searchJob?.cancel()
                searchJob = viewModelScope.launch {
                    delay(500)
                    loadData()
                }
            }
            is ExerciseLibraryEvent.DifficultySelected -> {
                updateState { copy(selectedDifficulty = event.difficulty) }
                loadData()
            }
            is ExerciseLibraryEvent.ToggleFavorite -> {
                viewModelScope.launch {
                    repository.toggleFavorite(event.id, !event.currentStatus)
                }
            }
        }
    }

    private fun loadData() {
        repository.getExercises(
            search = state.value.searchQuery.takeIf { it.isNotBlank() },
            difficulty = state.value.selectedDifficulty
        ).onEach { result ->
            when (result) {
                is Resource.Loading -> updateState { copy(isLoading = true, exercises = result.data ?: emptyList()) }
                is Resource.Success -> updateState { copy(isLoading = false, exercises = result.data ?: emptyList()) }
                is Resource.Error -> updateState { copy(isLoading = false, error = result.message) }
            }
        }.launchIn(viewModelScope)
    }
}
