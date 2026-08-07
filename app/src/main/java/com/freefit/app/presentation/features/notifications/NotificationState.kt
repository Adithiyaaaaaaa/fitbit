package com.freefit.app.presentation.features.notifications

import com.freefit.app.data.remote.dto.NotificationDto

data class NotificationState(
    val notifications: List<NotificationDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed class NotificationEvent {
    object LoadNotifications : NotificationEvent()
    data class MarkAsRead(val id: String) : NotificationEvent()
}
