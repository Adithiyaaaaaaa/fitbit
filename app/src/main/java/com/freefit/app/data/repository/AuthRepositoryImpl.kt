package com.freefit.app.data.repository

import com.freefit.app.data.local.TokenManager
import com.freefit.app.data.remote.FreeFitApi
import com.freefit.app.domain.manager.SessionManager
import com.freefit.app.domain.repository.AuthRepository
import com.freefit.app.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: FreeFitApi,
    private val tokenManager: TokenManager,
    private val sessionManager: SessionManager
) : AuthRepository {
    
    override suspend fun login(email: String, password: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.login(email, password)
            sessionManager.updateSession(response.access_token, response.refresh_token)
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "An unknown error occurred"))
        }
    }

    override suspend fun logout(): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            val refreshToken = tokenManager.getRefreshToken()
            if (refreshToken != null) {
                api.logout(refreshToken)
            }
            sessionManager.clearSession()
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            sessionManager.clearSession() 
            emit(Resource.Success(Unit))
        }
    }

    override fun isLoggedIn(): Boolean {
        return sessionManager.isLoggedIn.value
    }
}
