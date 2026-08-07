package com.freefit.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class RecipeIngredientDto(
    val food: FoodDto,
    val quantity_display: String
)

@Serializable
data class RecipeListDto(
    val id: String,
    val name: String,
    val image_url: String? = null,
    val prep_time_minutes: Int? = null,
    val category_name: String? = null
)

@Serializable
data class RecipeDetailDto(
    val id: String,
    val name: String,
    val description: String? = null,
    val instructions: String,
    val prep_time_minutes: Int? = null,
    val cook_time_minutes: Int? = null,
    val servings: Int,
    val image_url: String? = null,
    val category_name: String? = null,
    val ingredients: List<RecipeIngredientDto>
)
