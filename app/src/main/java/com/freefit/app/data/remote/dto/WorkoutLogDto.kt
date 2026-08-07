package com.freefit.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class WorkoutLogSetDto(
    val id: String? = null,
    val reps: Int,
    val weight: Float,
    val is_completed: Boolean = true,
    val order: Int = 0
)

@Serializable
data class WorkoutLogExerciseDto(
    val id: String? = null,
    val exercise_id: String,
    val exercise_name: String? = null,
    val order: Int = 0,
    val notes: String? = null,
    val sets: List<WorkoutLogSetDto>
)

@Serializable
data class WorkoutLogDto(
    val id: String? = null,
    val user_id: String? = null,
    val template_id: String? = null,
    val start_time: String,
    val end_time: String? = null,
    val notes: String? = null,
    val exercises: List<WorkoutLogExerciseDto>
)

@Serializable
data class PersonalRecordDto(
    val exercise_id: String,
    val exercise_name: String,
    val max_weight: Float,
    val date: String
)
