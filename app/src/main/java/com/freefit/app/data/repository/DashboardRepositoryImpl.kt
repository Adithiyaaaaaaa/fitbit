package com.freefit.app.data.repository

import com.freefit.app.data.remote.FreeFitApi
import com.freefit.app.data.remote.dto.DashboardDto
import com.freefit.app.domain.repository.DashboardRepository
import com.freefit.app.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class DashboardRepositoryImpl @Inject constructor(
    private val api: FreeFitApi
) : DashboardRepository {
    override fun getDashboardData(): Flow<Resource<DashboardDto>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.getDashboard()
            emit(Resource.Success(response))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "An unknown error occurred"))
        }
    }
}
