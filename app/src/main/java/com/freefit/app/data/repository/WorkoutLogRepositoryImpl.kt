package com.freefit.app.data.repository

import com.freefit.app.data.remote.FreeFitApi
import com.freefit.app.data.remote.dto.PersonalRecordDto
import com.freefit.app.data.remote.dto.WorkoutLogDto
import com.freefit.app.domain.repository.WorkoutLogRepository
import com.freefit.app.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class WorkoutLogRepositoryImpl @Inject constructor(
    private val api: FreeFitApi
) : WorkoutLogRepository {

    override suspend fun logWorkout(log: WorkoutLogDto): Flow<Resource<WorkoutLogDto>> = flow {
        emit(Resource.Loading())
        try {
            emit(Resource.Success(api.createWorkoutLog(log)))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to log workout"))
        }
    }

    override suspend fun getHistory(): Flow<Resource<List<WorkoutLogDto>>> = flow {
        emit(Resource.Loading())
        try {
            emit(Resource.Success(api.getWorkoutHistory()))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to fetch history"))
        }
    }

    override suspend fun getPRs(): Flow<Resource<List<PersonalRecordDto>>> = flow {
        emit(Resource.Loading())
        try {
            emit(Resource.Success(api.getPersonalRecords()))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to fetch PRs"))
        }
    }
}
