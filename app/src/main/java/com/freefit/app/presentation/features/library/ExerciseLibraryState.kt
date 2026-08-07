package com.freefit.app.presentation.features.library

import com.freefit.app.domain.model.Exercise

data class ExerciseLibraryState(
    val exercises: List<Exercise> = emptyList(),
    val favorites: List<Exercise> = emptyList(),
    val recentlyViewed: List<Exercise> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val selectedDifficulty: String? = null
)

sealed class ExerciseLibraryEvent {
    data class SearchQueryChanged(val query: String) : ExerciseLibraryEvent()
    data class DifficultySelected(val difficulty: String?) : ExerciseLibraryEvent()
    data class ToggleFavorite(val id: String, val currentStatus: Boolean) : ExerciseLibraryEvent()
}
