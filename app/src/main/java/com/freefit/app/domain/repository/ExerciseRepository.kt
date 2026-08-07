package com.freefit.app.domain.repository

import com.freefit.app.domain.model.Exercise
import com.freefit.app.domain.model.ExerciseDetail
import com.freefit.app.util.Resource
import kotlinx.coroutines.flow.Flow

interface ExerciseRepository {
    fun getExercises(
        search: String? = null,
        category: String? = null,
        muscle: String? = null,
        difficulty: String? = null
    ): Flow<Resource<List<Exercise>>>

    fun getExerciseDetail(id: String): Flow<Resource<ExerciseDetail>>
    fun getFavorites(): Flow<List<Exercise>>
    fun getRecentlyViewed(): Flow<List<Exercise>>
    suspend fun toggleFavorite(id: String, isFavorite: Boolean)
}
