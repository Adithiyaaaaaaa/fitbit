package com.freefit.app.data.repository

import com.freefit.app.data.local.dao.FoodDao
import com.freefit.app.data.local.entities.FoodEntity
import com.freefit.app.data.remote.FreeFitApi
import com.freefit.app.domain.model.Food
import com.freefit.app.domain.repository.FoodRepository
import com.freefit.app.util.Resource
import kotlinx.coroutines.flow.*
import javax.inject.Inject

class FoodRepositoryImpl @Inject constructor(
    private val api: FreeFitApi,
    private val dao: FoodDao
) : FoodRepository {

    override fun searchFoods(query: String): Flow<Resource<List<Food>>> = flow {
        emit(Resource.Loading())
        val cached = dao.searchFoods(query).map { it.toDomain() }
        emit(Resource.Loading(cached))

        try {
            val remote = api.searchFoods(search = query)
            val entities = remote.map { it.toEntity() }
            dao.insertFoods(entities)
            val updated = dao.searchFoods(query).map { it.toDomain() }
            emit(Resource.Success(updated))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Search failed", cached))
        }
    }

    override fun getFoodByBarcode(barcode: String): Flow<Resource<Food>> = flow {
        emit(Resource.Loading())
        try {
            val remote = api.searchFoods(barcode = barcode)
            if (remote.isNotEmpty()) {
                val food = remote.first().toDomain()
                dao.insertFoods(listOf(remote.first().toEntity()))
                emit(Resource.Success(food))
            } else {
                emit(Resource.Error("Food not found"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Scan failed"))
        }
    }

    override fun getFavorites(): Flow<List<Food>> = dao.getFavoriteFoods().map { list -> list.map { it.toDomain() } }

    override fun getRecent(): Flow<List<Food>> = dao.getRecentFoods().map { list -> list.map { it.toDomain() } }

    override suspend fun toggleFavorite(id: String, isFavorite: Boolean) {
        dao.toggleFavorite(id, isFavorite)
    }

    private fun com.freefit.app.data.remote.dto.FoodDto.toEntity() = FoodEntity(
        id = id, name = name, barcode = barcode, calories = calories,
        protein = protein, carbs = carbs, fats = fats, servingSize = serving_size,
        fiber = fiber, sugar = sugar, sodium = sodium, potassium = potassium
    )

    private fun FoodEntity.toDomain() = Food(
        id = id, name = name, barcode = barcode, calories = calories,
        protein = protein, carbs = carbs, fats = fats, servingSize = servingSize,
        fiber = fiber, sugar = sugar, sodium = sodium, potassium = potassium,
        isFavorite = isFavorite
    )
}
