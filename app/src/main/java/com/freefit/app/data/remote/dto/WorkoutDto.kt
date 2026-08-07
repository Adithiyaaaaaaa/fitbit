package com.freefit.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class WorkoutSetDto(
    val id: String? = null,
    val reps: Int,
    val weight: Float? = null,
    val is_dropset: Boolean = false,
    val order: Int = 0
)

@Serializable
data class WorkoutExerciseDto(
    val id: String? = null,
    val exercise_id: String,
    val exercise_name: String? = null,
    val order: Int = 0,
    val notes: String? = null,
    val superset_id: String? = null,
    val is_warmup: Boolean = false,
    val is_cooldown: Boolean = false,
    val rest_time_seconds: Int = 60,
    val sets: List<WorkoutSetDto>
)

@Serializable
data class WorkoutTemplateDto(
    val id: String? = null,
    val name: String,
    val description: String? = null,
    val is_public: Boolean = true,
    val created_by_admin: Boolean = false,
    val exercises: List<WorkoutExerciseDto>
)
