package com.freefit.app.domain.repository

import com.freefit.app.data.remote.dto.DailyNutritionSummaryDto
import com.freefit.app.data.remote.dto.MealLogDto
import com.freefit.app.util.Resource
import kotlinx.coroutines.flow.Flow

interface MealRepository {
    suspend fun logMeal(mealLog: MealLogDto): Flow<Resource<MealLogDto>>
    suspend fun getDailySummary(date: String? = null): Flow<Resource<DailyNutritionSummaryDto>>
}
