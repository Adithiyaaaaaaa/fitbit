package com.freefit.app.presentation.features.admin

import androidx.lifecycle.viewModelScope
import com.freefit.app.domain.repository.AdminRepository
import com.freefit.app.presentation.base.BaseViewModel
import com.freefit.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminDashboardViewModel @Inject constructor(
    private val adminRepository: AdminRepository
) : BaseViewModel<AdminDashboardState, AdminDashboardEvent>() {

    override fun initialState() = AdminDashboardState()

    init {
        onEvent(AdminDashboardEvent.RefreshStats)
        onEvent(AdminDashboardEvent.LoadUsers)
    }

    override fun onEvent(event: AdminDashboardEvent) {
        when (event) {
            AdminDashboardEvent.RefreshStats -> fetchStats()
            AdminDashboardEvent.LoadUsers -> fetchUsers()
            is AdminDashboardEvent.ToggleUserStatus -> toggleUser(event.userId, event.currentStatus)
        }
    }

    private fun fetchStats() {
        viewModelScope.launch {
            adminRepository.getDashboardStats().onEach { result ->
                when (result) {
                    is Resource.Loading -> updateState { copy(isLoading = true) }
                    is Resource.Success -> updateState { copy(isLoading = false, stats = result.data) }
                    is Resource.Error -> updateState { copy(isLoading = false, error = result.message) }
                }
            }.launchIn(this)
        }
    }

    private fun fetchUsers() {
        viewModelScope.launch {
            adminRepository.getUsers(limit = 5).onEach { result ->
                when (result) {
                    is Resource.Loading -> updateState { copy(isLoading = true) }
                    is Resource.Success -> updateState { copy(isLoading = false, users = result.data?.map { 
                        com.freefit.app.data.remote.dto.UserAdminViewDto(
                            it.id, it.email, it.first_name, it.last_name, it.is_active, it.is_superuser
                        )
                    } ?: emptyList()) }
                    is Resource.Error -> updateState { copy(isLoading = false, error = result.message) }
                }
            }.launchIn(this)
        }
    }

    private fun toggleUser(userId: String, currentStatus: Boolean) {
        viewModelScope.launch {
            adminRepository.updateUser(userId, com.freefit.app.data.remote.dto.UserAdminUpdateDto(is_active = !currentStatus)).onEach { result ->
                if (result is Resource.Success) {
                    fetchUsers()
                }
            }.launchIn(this)
        }
    }
}
