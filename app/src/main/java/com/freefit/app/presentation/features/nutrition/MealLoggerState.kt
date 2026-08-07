package com.freefit.app.presentation.features.nutrition

import com.freefit.app.data.remote.dto.DailyNutritionSummaryDto
import com.freefit.app.data.remote.dto.MealEntryDto

data class MealLoggerState(
    val dailySummary: DailyNutritionSummaryDto? = null,
    val selectedMealType: String = "Breakfast",
    val currentEntries: List<MealEntryDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

sealed class MealLoggerEvent {
    data class MealTypeSelected(val type: String) : MealLoggerEvent()
    data class AddFoodEntry(val entry: MealEntryDto) : MealLoggerEvent()
    object SaveMeal : MealLoggerEvent()
    object LoadDailySummary : MealLoggerEvent()
}
