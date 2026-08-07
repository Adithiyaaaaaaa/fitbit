package com.freefit.app.presentation.features.workout

import com.freefit.app.data.remote.dto.WorkoutLogDto

data class WorkoutHistoryState(
    val history: List<WorkoutLogDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed class WorkoutHistoryEvent {
    object LoadHistory : WorkoutHistoryEvent()
}
