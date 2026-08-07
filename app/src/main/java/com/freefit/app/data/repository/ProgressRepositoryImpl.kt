package com.freefit.app.data.repository

import com.freefit.app.data.remote.FreeFitApi
import com.freefit.app.data.remote.dto.DashboardAnalyticsDto
import com.freefit.app.data.remote.dto.WeightLogDto
import com.freefit.app.domain.repository.ProgressRepository
import com.freefit.app.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class ProgressRepositoryImpl @Inject constructor(
    private val api: FreeFitApi
) : ProgressRepository {
    override fun getAnalytics(): Flow<Resource<DashboardAnalyticsDto>> = flow {
        emit(Resource.Loading())
        try {
            emit(Resource.Success(api.getAnalytics()))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to fetch analytics"))
        }
    }

    override suspend fun logWeight(weight: Float, bodyFat: Float?): Flow<Resource<WeightLogDto>> = flow {
        emit(Resource.Loading())
        try {
            val result = api.logWeight(WeightLogDto(weight = weight, body_fat_percentage = bodyFat))
            emit(Resource.Success(result))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to log weight"))
        }
    }
}
