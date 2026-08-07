package com.freefit.app.presentation.features.admin

import com.freefit.app.data.remote.dto.AdminDashboardStatsDto
import com.freefit.app.data.remote.dto.UserAdminViewDto

data class AdminDashboardState(
    val stats: AdminDashboardStatsDto? = null,
    val users: List<UserAdminViewDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed class AdminDashboardEvent {
    object RefreshStats : AdminDashboardEvent()
    object LoadUsers : AdminDashboardEvent()
    data class ToggleUserStatus(val userId: String, val currentStatus: Boolean) : AdminDashboardEvent()
}
