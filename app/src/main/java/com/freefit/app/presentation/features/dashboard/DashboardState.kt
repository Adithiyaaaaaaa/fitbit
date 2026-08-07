package com.freefit.app.presentation.features.dashboard

import com.freefit.app.data.remote.dto.DashboardDto

data class DashboardState(
    val data: DashboardDto? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed class DashboardEvent {
    object Refresh : DashboardEvent()
}
