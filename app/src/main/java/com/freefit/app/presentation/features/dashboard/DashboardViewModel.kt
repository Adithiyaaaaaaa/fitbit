package com.freefit.app.presentation.features.dashboard

import androidx.lifecycle.viewModelScope
import com.freefit.app.domain.repository.DashboardRepository
import com.freefit.app.presentation.base.BaseViewModel
import com.freefit.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: DashboardRepository
) : BaseViewModel<DashboardState, DashboardEvent>() {

    override fun initialState() = DashboardState()

    init {
        loadData()
    }

    override fun onEvent(event: DashboardEvent) {
        when (event) {
            DashboardEvent.Refresh -> loadData()
        }
    }

    private fun loadData() {
        repository.getDashboardData().onEach { result ->
            when (result) {
                is Resource.Loading -> updateState { copy(isLoading = true) }
                is Resource.Success -> updateState { copy(isLoading = false, data = result.data) }
                is Resource.Error -> updateState { copy(isLoading = false, error = result.message) }
            }
        }.launchIn(viewModelScope)
    }
}
