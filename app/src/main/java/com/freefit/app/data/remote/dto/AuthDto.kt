package com.freefit.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class TokenDto(
    val access_token: String,
    val refresh_token: String,
    val token_type: String
)

@Serializable
data class LoginResponse(
    val access_token: String,
    val refresh_token: String,
    val token_type: String,
    val user: UserDto
)

@Serializable
data class UserDto(
    val id: String,
    val email: String,
    val first_name: String?,
    val last_name: String?,
    val is_superuser: Boolean
)
