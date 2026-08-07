package com.freefit.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class MealEntryDto(
    val food_id: String? = null,
    val recipe_id: String? = null,
    val servings: Float = 1.0f,
    val calories: Float,
    val protein: Float,
    val carbs: Float,
    val fats: Float,
    val fiber: Float = 0f,
    val sugar: Float = 0f,
    val sodium: Float = 0f
)

@Serializable
data class MealLogDto(
    val id: String? = null,
    val meal_type: String, // Breakfast, Lunch, Dinner, Snack
    val logged_at: String? = null,
    val entries: List<MealEntryDto>
)

@Serializable
data class DailyNutritionSummaryDto(
    val date: String,
    val total_calories: Float,
    val total_protein: Float,
    val total_carbs: Float,
    val total_fats: Float,
    val total_fiber: Float
)
