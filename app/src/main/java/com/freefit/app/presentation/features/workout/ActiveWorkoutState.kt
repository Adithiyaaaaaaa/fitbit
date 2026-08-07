package com.freefit.app.presentation.features.workout

import com.freefit.app.data.remote.dto.WorkoutLogExerciseDto
import com.freefit.app.data.remote.dto.WorkoutLogSetDto
import java.util.UUID

data class ActiveWorkoutState(
    val id: String = UUID.randomUUID().toString(),
    val templateId: String? = null,
    val workoutName: String = "Current Workout",
    val startTime: Long = System.currentTimeMillis(),
    val exercises: List<WorkoutLogExerciseDto> = emptyList(),
    val isLoading: Boolean = false,
    val isCompleted: Boolean = false,
    val error: String? = null
)

sealed class ActiveWorkoutEvent {
    data class AddExercise(val exerciseId: String, val name: String) : ActiveWorkoutEvent()
    data class RemoveExercise(val index: Int) : ActiveWorkoutEvent()
    data class AddSet(val exerciseIndex: Int) : ActiveWorkoutEvent()
    data class RemoveSet(val exerciseIndex: Int, val setIndex: Int) : ActiveWorkoutEvent()
    data class UpdateSet(val exerciseIndex: Int, val setIndex: Int, val reps: String, val weight: String) : ActiveWorkoutEvent()
    object FinishWorkout : ActiveWorkoutEvent()
}
