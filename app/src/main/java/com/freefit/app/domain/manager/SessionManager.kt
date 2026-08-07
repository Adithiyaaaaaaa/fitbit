package com.freefit.app.domain.manager

import com.freefit.app.data.local.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    private val tokenManager: TokenManager
) {
    private val _isLoggedIn = MutableStateFlow(tokenManager.getAccessToken() != null)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    fun updateSession(accessToken: String, refreshToken: String) {
        tokenManager.saveTokens(accessToken, refreshToken)
        _isLoggedIn.value = true
    }

    fun clearSession() {
        tokenManager.clearTokens()
        _isLoggedIn.value = false
    }
}
