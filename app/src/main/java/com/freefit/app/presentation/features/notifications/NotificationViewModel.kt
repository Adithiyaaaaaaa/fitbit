package com.freefit.app.presentation.features.notifications

import androidx.lifecycle.viewModelScope
import com.freefit.app.data.remote.FreeFitApi
import com.freefit.app.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val api: FreeFitApi
) : BaseViewModel<NotificationState, NotificationEvent>() {

    override fun initialState() = NotificationState()

    init {
        onEvent(NotificationEvent.LoadNotifications)
    }

    override fun onEvent(event: NotificationEvent) {
        when (event) {
            NotificationEvent.LoadNotifications -> fetchNotifications()
            is NotificationEvent.MarkAsRead -> markRead(event.id)
        }
    }

    private fun fetchNotifications() {
        viewModelScope.launch {
            updateState { copy(isLoading = true) }
            try {
                val list = api.getNotifications()
                updateState { copy(isLoading = false, notifications = list) }
            } catch (e: Exception) {
                updateState { copy(isLoading = false, error = e.message) }
            }
        }
    }

    private fun markRead(id: String) {
        viewModelScope.launch {
            try {
                api.markNotificationRead(id)
                fetchNotifications()
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
}
