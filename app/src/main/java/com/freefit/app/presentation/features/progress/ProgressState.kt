package com.freefit.app.presentation.features.progress

import com.freefit.app.data.remote.dto.DashboardAnalyticsDto

data class ProgressState(
    val analytics: DashboardAnalyticsDto? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val weightInput: String = "",
    val bodyFatInput: String = ""
)

sealed class ProgressEvent {
    object LoadAnalytics : ProgressEvent()
    data class WeightInputChanged(val value: String) : ProgressEvent()
    data class BodyFatInputChanged(val value: String) : ProgressEvent()
    object LogWeight : ProgressEvent()
}
