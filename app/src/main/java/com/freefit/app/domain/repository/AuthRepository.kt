package com.freefit.app.domain.repository

import com.freefit.app.util.Resource
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun login(email: String, password: String): Flow<Resource<Unit>>
    suspend fun logout(): Flow<Resource<Unit>>
    fun isLoggedIn(): Boolean
}
