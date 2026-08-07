package com.freefit.app.presentation.features.nutrition

import androidx.lifecycle.viewModelScope
import com.freefit.app.domain.repository.RecipeRepository
import com.freefit.app.presentation.base.BaseViewModel
import com.freefit.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecipeViewModel @Inject constructor(
    private val repository: RecipeRepository
) : BaseViewModel<RecipeState, RecipeEvent>() {

    override fun initialState() = RecipeState()

    private var searchJob: Job? = null

    init {
        loadRecipes()
    }

    override fun onEvent(event: RecipeEvent) {
        when (event) {
            is RecipeEvent.SearchQueryChanged -> {
                updateState { copy(searchQuery = event.query) }
                searchJob?.cancel()
                searchJob = viewModelScope.launch {
                    delay(500)
                    loadRecipes()
                }
            }
            is RecipeEvent.SelectRecipe -> {
                loadRecipeDetail(event.id)
            }
            is RecipeEvent.AdjustServings -> {
                updateState { copy(servingMultiplier = event.multiplier) }
            }
        }
    }

    private fun loadRecipes() {
        repository.getRecipes(state.value.searchQuery.takeIf { it.isNotBlank() }).onEach { result ->
            when (result) {
                is Resource.Loading -> updateState { copy(isLoading = true) }
                is Resource.Success -> updateState { copy(isLoading = false, recipes = result.data ?: emptyList()) }
                is Resource.Error -> updateState { copy(isLoading = false, error = result.message) }
            }
        }.launchIn(viewModelScope)
    }

    private fun loadRecipeDetail(id: String) {
        repository.getRecipeDetail(id).onEach { result ->
            when (result) {
                is Resource.Loading -> updateState { copy(isLoading = true) }
                is Resource.Success -> updateState { copy(isLoading = false, selectedRecipe = result.data) }
                is Resource.Error -> updateState { copy(isLoading = false, error = result.message) }
            }
        }.launchIn(viewModelScope)
    }
}
