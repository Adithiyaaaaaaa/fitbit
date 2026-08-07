package com.freefit.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class NotificationDto(
    val id: String,
    val title: String,
    val message: String,
    val is_read: Boolean,
    val notification_type: String,
    val created_at: String
)

@Serializable
data class TokenRegistrationDto(
    val token: String,
    val device_type: String = "android"
)
