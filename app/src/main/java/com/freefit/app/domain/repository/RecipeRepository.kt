package com.freefit.app.domain.repository

import com.freefit.app.data.remote.dto.RecipeDetailDto
import com.freefit.app.data.remote.dto.RecipeListDto
import com.freefit.app.util.Resource
import kotlinx.coroutines.flow.Flow

interface RecipeRepository {
    fun getRecipes(search: String? = null, categoryId: String? = null): Flow<Resource<List<RecipeListDto>>>
    fun getRecipeDetail(id: String): Flow<Resource<RecipeDetailDto>>
}
