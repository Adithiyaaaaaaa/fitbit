package com.freefit.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class DashboardDto(
    val nutrition: DailyNutritionSummaryDto,
    val water_ml: Int,
    val sleep_hours: Float,
    val workout_streak: Int,
    val today_workout: WorkoutLogDto? = null,
    val weekly_workout_count: Int,
    val recent_workouts: List<WorkoutLogDto>
)
