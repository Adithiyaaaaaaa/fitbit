package com.freefit.app.presentation.features.nutrition

import com.freefit.app.data.remote.dto.RecipeDetailDto
import com.freefit.app.data.remote.dto.RecipeListDto

data class RecipeState(
    val recipes: List<RecipeListDto> = emptyList(),
    val selectedRecipe: RecipeDetailDto? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val servingMultiplier: Float = 1.0f
)

sealed class RecipeEvent {
    data class SearchQueryChanged(val query: String) : RecipeEvent()
    data class SelectRecipe(val id: String) : RecipeEvent()
    data class AdjustServings(val multiplier: Float) : RecipeEvent()
}
