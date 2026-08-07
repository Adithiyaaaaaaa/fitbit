package com.freefit.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class StatCardDto(
    val label: String,
    val value: String,
    val trend: Float? = null
)

@Serializable
data class AdminDashboardStatsDto(
    val cards: List<StatCardDto>,
    val user_growth: List[ChartPointDto] = emptyList(),
    val popular_exercises: List[ChartPointDto] = emptyList()
)

@Serializable
data class ChartPointDto(
    val label: String,
    val value: Float
)

@Serializable
data class UserAdminViewDto(
    val id: String,
    val email: String,
    val first_name: String?,
    val last_name: String?,
    val is_active: Boolean,
    val is_superuser: Boolean
)
