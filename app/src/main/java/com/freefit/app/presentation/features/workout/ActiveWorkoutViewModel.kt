package com.freefit.app.presentation.features.workout

import androidx.lifecycle.viewModelScope
import com.freefit.app.data.remote.dto.WorkoutLogDto
import com.freefit.app.data.remote.dto.WorkoutLogExerciseDto
import com.freefit.app.data.remote.dto.WorkoutLogSetDto
import com.freefit.app.domain.repository.WorkoutLogRepository
import com.freefit.app.presentation.base.BaseViewModel
import com.freefit.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class ActiveWorkoutViewModel @Inject constructor(
    private val repository: WorkoutLogRepository
) : BaseViewModel<ActiveWorkoutState, ActiveWorkoutEvent>() {

    override fun initialState() = ActiveWorkoutState()

    override fun onEvent(event: ActiveWorkoutEvent) {
        when (event) {
            is ActiveWorkoutEvent.AddExercise -> {
                val newExercises = state.value.exercises.toMutableList().apply {
                    add(WorkoutLogExerciseDto(
                        exercise_id = event.exerciseId,
                        exercise_name = event.name,
                        sets = listOf(WorkoutLogSetDto(reps = 0, weight = 0f))
                    ))
                }
                updateState { copy(exercises = newExercises) }
            }
            is ActiveWorkoutEvent.RemoveExercise -> {
                val newExercises = state.value.exercises.toMutableList().apply {
                    removeAt(event.index)
                }
                updateState { copy(exercises = newExercises) }
            }
            is ActiveWorkoutEvent.AddSet -> {
                val newExercises = state.value.exercises.toMutableList()
                val targetEx = newExercises[event.exerciseIndex]
                val newSets = targetEx.sets.toMutableList().apply {
                    add(WorkoutLogSetDto(reps = 0, weight = 0f, order = targetEx.sets.size))
                }
                newExercises[event.exerciseIndex] = targetEx.copy(sets = newSets)
                updateState { copy(exercises = newExercises) }
            }
            is ActiveWorkoutEvent.UpdateSet -> {
                val newExercises = state.value.exercises.toMutableList()
                val targetEx = newExercises[event.exerciseIndex]
                val newSets = targetEx.sets.toMutableList()
                newSets[event.setIndex] = newSets[event.setIndex].copy(
                    reps = event.reps.toIntOrNull() ?: 0,
                    weight = event.weight.toFloatOrNull() ?: 0f
                )
                newExercises[event.exerciseIndex] = targetEx.copy(sets = newSets)
                updateState { copy(exercises = newExercises) }
            }
            ActiveWorkoutEvent.FinishWorkout -> finish()
            else -> {}
        }
    }

    private fun finish() {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        val log = WorkoutLogDto(
            template_id = state.value.templateId,
            start_time = sdf.format(Date(state.value.startTime)),
            end_time = sdf.format(Date()),
            exercises = state.value.exercises
        )
        
        viewModelScope.launch {
            repository.logWorkout(log).onEach { result ->
                when (result) {
                    is Resource.Loading -> updateState { copy(isLoading = true) }
                    is Resource.Success -> updateState { copy(isLoading = false, isCompleted = true) }
                    is Resource.Error -> updateState { copy(isLoading = false, error = result.message) }
                }
            }.launchIn(this)
        }
    }
}
