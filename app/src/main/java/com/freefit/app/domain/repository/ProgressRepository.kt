package com.freefit.app.domain.repository

import com.freefit.app.data.remote.dto.DashboardAnalyticsDto
import com.freefit.app.data.remote.dto.WeightLogDto
import com.freefit.app.util.Resource
import kotlinx.coroutines.flow.Flow

interface ProgressRepository {
    fun getAnalytics(): Flow<Resource<DashboardAnalyticsDto>>
    suspend fun logWeight(weight: Float, bodyFat: Float?): Flow<Resource<WeightLogDto>>
}
