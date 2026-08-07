package com.freefit.app.presentation.features.admin

import com.freefit.app.data.remote.dto.UserManagementViewDto

data class UserManagementState(
    val users: List<UserManagementViewDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val filterActive: Boolean? = null,
    val page: Int = 0
)

sealed class UserManagementEvent {
    data class SearchQueryChanged(val query: String) : UserManagementEvent()
    data class FilterActiveChanged(val isActive: Boolean?) : UserManagementEvent()
    object LoadUsers : UserManagementEvent()
    data class DeleteUser(val userId: String) : UserManagementEvent()
    data class ToggleUserStatus(val userId: String, val currentStatus: Boolean) : UserManagementEvent()
}
