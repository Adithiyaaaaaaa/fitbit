package com.freefit.app.data.repository

import com.freefit.app.data.local.dao.ExerciseDao
import com.freefit.app.data.local.entities.ExerciseEntity
import com.freefit.app.data.remote.FreeFitApi
import com.freefit.app.domain.model.Exercise
import com.freefit.app.domain.model.ExerciseDetail
import com.freefit.app.domain.repository.ExerciseRepository
import com.freefit.app.util.Resource
import kotlinx.coroutines.flow.*
import javax.inject.Inject

import com.freefit.app.util.networkBoundResource

class ExerciseRepositoryImpl @Inject constructor(
    private val api: FreeFitApi,
    private val dao: ExerciseDao
) : ExerciseRepository {

    override fun getExercises(
        search: String?,
        category: String?,
        muscle: String?,
        difficulty: String?
    ): Flow<Resource<List<Exercise>>> = networkBoundResource(
        query = { dao.getAllExercises().map { list -> list.map { it.toDomain() } } },
        fetch = { api.getExercises(0, 100, search, category, muscle, null, difficulty) },
        saveFetchResult = { remote ->
            val entities = remote.map { dto ->
                ExerciseEntity(
                    id = dto.id,
                    name = dto.name,
                    categoryName = dto.category_name,
                    body_part_name = dto.body_part_name,
                    difficulty = dto.difficulty,
                    thumbnailUrl = dto.thumbnail_url
                )
            }
            dao.insertExercises(entities)
        },
        shouldFetch = { true }
    )

    override fun getExerciseDetail(id: String): Flow<Resource<ExerciseDetail>> = flow {
        emit(Resource.Loading())
        try {
            val dto = api.getExerciseDetail(id)
            dao.updateLastViewed(id, System.currentTimeMillis())
            
            val detail = ExerciseDetail(
                id = dto.id,
                name = dto.name,
                description = dto.description,
                instructions = dto.instructions.map { it.content },
                gifUrl = dto.media.find { it.media_type == "gif" }?.file_path,
                muscles = dto.target_muscles.map { it.name },
                equipment = dto.equipment.map { it.name },
                isFavorite = false // Logic for favorite status
            )
            emit(Resource.Success(detail))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to load detail"))
        }
    }

    override fun getFavorites(): Flow<List<Exercise>> = dao.getFavoriteExercises().map { list ->
        list.map { it.toDomain() }
    }

    override fun getRecentlyViewed(): Flow<List<Exercise>> = dao.getRecentlyViewed().map { list ->
        list.map { it.toDomain() }
    }

    override suspend fun toggleFavorite(id: String, isFavorite: Boolean) {
        dao.toggleFavorite(id, isFavorite)
    }

    private fun ExerciseEntity.toDomain() = Exercise(
        id = id,
        name = name,
        categoryName = categoryName,
        bodyPartName = bodyPartName,
        difficulty = difficulty,
        thumbnailUrl = thumbnailUrl,
        isFavorite = isFavorite
    )
}
