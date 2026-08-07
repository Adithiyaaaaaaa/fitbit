package com.freefit.app.presentation.features.workout

import com.freefit.app.data.remote.dto.WorkoutTemplateDto

data class WorkoutBuilderState(
    val templates: List<WorkoutTemplateDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

sealed class WorkoutBuilderEvent {
    object LoadTemplates : WorkoutBuilderEvent()
    data class CreateWorkout(val template: WorkoutTemplateDto) : WorkoutBuilderEvent()
    data class DuplicateWorkout(val id: String) : WorkoutBuilderEvent()
    data class DeleteWorkout(val id: String) : WorkoutBuilderEvent()
}
