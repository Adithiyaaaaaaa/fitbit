package com.freefit.app.domain.repository

import com.freefit.app.data.remote.dto.PersonalRecordDto
import com.freefit.app.data.remote.dto.WorkoutLogDto
import com.freefit.app.util.Resource
import kotlinx.coroutines.flow.Flow

interface WorkoutLogRepository {
    suspend fun logWorkout(log: WorkoutLogDto): Flow<Resource<WorkoutLogDto>>
    suspend fun getHistory(): Flow<Resource<List<WorkoutLogDto>>>
    suspend fun getPRs(): Flow<Resource<List<PersonalRecordDto>>>
}
