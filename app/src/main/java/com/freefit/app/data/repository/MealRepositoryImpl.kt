package com.freefit.app.data.repository

import com.freefit.app.data.remote.FreeFitApi
import com.freefit.app.data.remote.dto.DailyNutritionSummaryDto
import com.freefit.app.data.remote.dto.MealLogDto
import com.freefit.app.domain.repository.MealRepository
import com.freefit.app.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class MealRepositoryImpl @Inject constructor(
    private val api: FreeFitApi
) : MealRepository {

    override suspend fun logMeal(mealLog: MealLogDto): Flow<Resource<MealLogDto>> = flow {
        emit(Resource.Loading())
        try {
            emit(Resource.Success(api.logMeal(mealLog)))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to log meal"))
        }
    }

    override suspend fun getDailySummary(date: String?): Flow<Resource<DailyNutritionSummaryDto>> = flow {
        emit(Resource.Loading())
        try {
            emit(Resource.Success(api.getDailySummary(date)))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to fetch summary"))
        }
    }
}
