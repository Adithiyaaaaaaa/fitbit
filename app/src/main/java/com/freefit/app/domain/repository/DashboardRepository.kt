package com.freefit.app.domain.repository

import com.freefit.app.data.remote.dto.DashboardDto
import com.freefit.app.util.Resource
import kotlinx.coroutines.flow.Flow

interface DashboardRepository {
    fun getDashboardData(): Flow<Resource<DashboardDto>>
}
