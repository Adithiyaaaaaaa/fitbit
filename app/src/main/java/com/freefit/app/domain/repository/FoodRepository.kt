package com.freefit.app.domain.repository

import com.freefit.app.domain.model.Food
import com.freefit.app.util.Resource
import kotlinx.coroutines.flow.Flow

interface FoodRepository {
    fun searchFoods(query: String): Flow<Resource<List<Food>>>
    fun getFoodByBarcode(barcode: String): Flow<Resource<Food>>
    fun getFavorites(): Flow<List<Food>>
    fun getRecent(): Flow<List<Food>>
    suspend fun toggleFavorite(id: String, isFavorite: Boolean)
}
