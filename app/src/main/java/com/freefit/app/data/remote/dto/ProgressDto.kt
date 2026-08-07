package com.freefit.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class WeightLogDto(
    val id: String? = null,
    val weight: Float,
    val body_fat_percentage: Float? = null,
    val logged_at: String? = null
)

@Serializable
data class DashboardAnalyticsDto(
    val weight_history: List<WeightLogDto>,
    val workout_frequency: List<AnalyticsPointDto>,
    val calories_consumed: List<AnalyticsPointDto>,
    val earned_achievements: List<AchievementDto>,
    val bmi: Float
)

@Serializable
data class AnalyticsPointDto(
    val date: String,
    val value: Float? = null,
    val count: Int? = null
)

@Serializable
data class AchievementDto(
    val id: String,
    val name: String,
    val description: String,
    val icon_url: String,
    val earned_at: String? = null
)
