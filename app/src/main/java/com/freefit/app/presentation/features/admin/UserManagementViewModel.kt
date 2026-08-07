package com.freefit.app.presentation.features.admin

import androidx.lifecycle.viewModelScope
import com.freefit.app.data.remote.dto.UserAdminUpdateDto
import com.freefit.app.domain.repository.AdminRepository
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
class UserManagementViewModel @Inject constructor(
    private val adminRepository: AdminRepository
) : BaseViewModel<UserManagementState, UserManagementEvent>() {

    override fun initialState() = UserManagementState()

    private var searchJob: Job? = null

    init {
        onEvent(UserManagementEvent.LoadUsers)
    }

    override fun onEvent(event: UserManagementEvent) {
        when (event) {
            is UserManagementEvent.SearchQueryChanged -> {
                updateState { copy(searchQuery = event.query) }
                searchJob?.cancel()
                searchJob = viewModelScope.launch {
                    delay(500)
                    fetchUsers()
                }
            }
            is UserManagementEvent.FilterActiveChanged -> {
                updateState { copy(filterActive = event.isActive) }
                fetchUsers()
            }
            UserManagementEvent.LoadUsers -> fetchUsers()
            is UserManagementEvent.DeleteUser -> deleteUser(event.userId)
            is UserManagementEvent.ToggleUserStatus -> toggleUser(event.userId, event.currentStatus)
        }
    }

    private fun fetchUsers() {
        viewModelScope.launch {
            adminRepository.getUsers(
                skip = state.value.page * 100,
                search = state.value.searchQuery.takeIf { it.isNotBlank() },
                isActive = state.value.filterActive
            ).onEach { result ->
                when (result) {
                    is Resource.Loading -> updateState { copy(isLoading = true) }
                    is Resource.Success -> updateState { copy(isLoading = false, users = result.data ?: emptyList()) }
                    is Resource.Error -> updateState { copy(isLoading = false, error = result.message) }
                }
            }.launchIn(this)
        }
    }

    private fun toggleUser(userId: String, currentStatus: Boolean) {
        viewModelScope.launch {
            adminRepository.updateUser(userId, UserAdminUpdateDto(is_active = !currentStatus)).onEach { result ->
                if (result is Resource.Success) {
                    fetchUsers()
                }
            }.launchIn(this)
        }
    }

    private fun deleteUser(userId: String) {
        viewModelScope.launch {
            adminRepository.deleteUser(userId).onEach { result ->
                if (result is Resource.Success) {
                    fetchUsers()
                }
            }.launchIn(this)
        }
    }
}
