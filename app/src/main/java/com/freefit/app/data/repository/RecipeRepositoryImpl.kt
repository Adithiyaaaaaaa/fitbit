package com.freefit.app.data.repository

import com.freefit.app.data.remote.FreeFitApi
import com.freefit.app.data.remote.dto.RecipeDetailDto
import com.freefit.app.data.remote.dto.RecipeListDto
import com.freefit.app.domain.repository.RecipeRepository
import com.freefit.app.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class RecipeRepositoryImpl @Inject constructor(
    private val api: FreeFitApi
) : RecipeRepository {
    override fun getRecipes(search: String?, categoryId: String?): Flow<Resource<List<RecipeListDto>>> = flow {
        emit(Resource.Loading())
        try {
            emit(Resource.Success(api.getRecipes(search, categoryId)))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to fetch recipes"))
        }
    }

    override fun getRecipeDetail(id: String): Flow<Resource<RecipeDetailDto>> = flow {
        emit(Resource.Loading())
        try {
            emit(Resource.Success(api.getRecipeDetail(id)))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to fetch recipe detail"))
        }
    }
}
