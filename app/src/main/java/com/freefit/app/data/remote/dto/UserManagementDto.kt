package com.freefit.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class UserGoalDto(
    val target_calories: Int? = null,
    val target_protein_grams: Float? = null,
    val target_carbs_grams: Float? = null,
    val target_fats_grams: Float? = null,
    val target_weight: Float? = null,
    val target_weight_date: String? = null
)

@Serializable
data class UserManagementViewDto(
    val id: String,
    val email: String,
    val first_name: String? = null,
    val last_name: String? = null,
    val is_active: Boolean,
    val is_superuser: Boolean,
    val goals: UserGoalDto? = null
)

@Serializable
data class UserAdminUpdateDto(
    val first_name: String? = null,
    val last_name: String? = null,
    val email: String? = null,
    val is_active: Boolean? = null,
    val is_superuser: Boolean? = null,
    val password: String? = null
)
