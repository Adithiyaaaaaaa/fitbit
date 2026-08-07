package com.freefit.app.presentation.features.nutrition

import com.freefit.app.domain.model.Food

data class FoodSearchState(
    val query: String = "",
    val results: List<Food> = emptyList(),
    val recent: List<Food> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed class FoodSearchEvent {
    data class QueryChanged(val query: String) : FoodSearchEvent()
    data class BarcodeScanned(val code: String) : FoodSearchEvent()
    data class ToggleFavorite(val foodId: String, val currentStatus: Boolean) : FoodSearchEvent()
}
