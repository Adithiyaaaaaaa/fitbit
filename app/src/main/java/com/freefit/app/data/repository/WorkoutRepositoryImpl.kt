package com.freefit.app.data.repository

import com.freefit.app.data.remote.FreeFitApi
import com.freefit.app.data.remote.dto.WorkoutTemplateDto
import com.freefit.app.domain.repository.WorkoutRepository
import com.freefit.app.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class WorkoutRepositoryImpl @Inject constructor(
    private val api: FreeFitApi
) : WorkoutRepository {

    override suspend fun getWorkouts(): Flow<Resource<List<WorkoutTemplateDto>>> = flow {
        emit(Resource.Loading())
        try {
            emit(Resource.Success(api.getWorkouts()))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to fetch workouts"))
        }
    }

    override suspend fun createWorkout(template: WorkoutTemplateDto): Flow<Resource<WorkoutTemplateDto>> = flow {
        emit(Resource.Loading())
        try {
            emit(Resource.Success(api.createWorkout(template)))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to create workout"))
        }
    }

    override suspend fun duplicateWorkout(id: String): Flow<Resource<WorkoutTemplateDto>> = flow {
        emit(Resource.Loading())
        try {
            emit(Resource.Success(api.duplicateWorkout(id)))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to duplicate workout"))
        }
    }

    override suspend fun deleteWorkout(id: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            api.deleteWorkout(id)
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to delete workout"))
        }
    }
}
