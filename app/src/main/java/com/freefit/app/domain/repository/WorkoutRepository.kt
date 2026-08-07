package com.freefit.app.domain.repository

import com.freefit.app.data.remote.dto.WorkoutTemplateDto
import com.freefit.app.util.Resource
import kotlinx.coroutines.flow.Flow

interface WorkoutRepository {
    suspend fun getWorkouts(): Flow<Resource<List<WorkoutTemplateDto>>>
    suspend fun createWorkout(template: WorkoutTemplateDto): Flow<Resource<WorkoutTemplateDto>>
    suspend fun duplicateWorkout(id: String): Flow<Resource<WorkoutTemplateDto>>
    suspend fun deleteWorkout(id: String): Flow<Resource<Unit>>
}
