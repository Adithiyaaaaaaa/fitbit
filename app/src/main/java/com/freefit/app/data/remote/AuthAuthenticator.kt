package com.freefit.app.data.remote

import com.freefit.app.data.local.TokenManager
import com.freefit.app.data.remote.dto.TokenDto
import com.freefit.app.domain.manager.SessionManager
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Provider

class AuthAuthenticator @Inject constructor(
    private val tokenManager: TokenManager,
    private val sessionManager: SessionManager,
    private val apiProvider: Provider<FreeFitApi>
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        val refreshToken = tokenManager.getRefreshToken() ?: return null

        synchronized(this) {
            val currentToken = tokenManager.getAccessToken()
            val requestToken = response.request.header("Authorization")?.replace("Bearer ", "")

            // If token was already refreshed by another thread
            if (currentToken != requestToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentToken")
                    .build()
            }

            return runBlocking {
                try {
                    val api = apiProvider.get()
                    val newTokenResponse = api.refreshToken(refreshToken)
                    sessionManager.updateSession(newTokenResponse.access_token, newTokenResponse.refresh_token)
                    
                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${newTokenResponse.access_token}")
                        .build()
                } catch (e: Exception) {
                    sessionManager.clearSession()
                    null
                }
            }
        }
    }
}
