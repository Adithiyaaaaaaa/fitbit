package com.freefit.app.data.repository

import com.freefit.app.data.remote.FreeFitApi
import com.freefit.app.data.remote.dto.*
import com.freefit.app.domain.repository.AdminRepository
import com.freefit.app.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class AdminRepositoryImpl @Inject constructor(
    private val api: FreeFitApi
) : AdminRepository {

    override suspend fun getDashboardStats(): Flow<Resource<AdminDashboardStatsDto>> = flow {
        emit(Resource.Loading())
        try {
            val stats = api.getAdminStats()
            emit(Resource.Success(stats))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to fetch stats"))
        }
    }

    override suspend fun getUsers(
        skip: Int,
        limit: Int,
        search: String?,
        isActive: Boolean?
    ): Flow<Resource<List<UserManagementViewDto>>> = flow {
        emit(Resource.Loading())
        try {
            val users = api.getUsers(skip, limit, search, isActive)
            emit(Resource.Success(users))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to fetch users"))
        }
    }

    override suspend fun updateUser(
        userId: String,
        update: UserAdminUpdateDto
    ): Flow<Resource<UserManagementViewDto>> = flow {
        emit(Resource.Loading())
        try {
            val user = api.updateUser(userId, update)
            emit(Resource.Success(user))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to update user"))
        }
    }

    override suspend fun deleteUser(userId: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            api.deleteUser(userId)
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to delete user"))
        }
    }

    override suspend fun updateUserGoals(
        userId: String,
        goals: UserGoalDto
    ): Flow<Resource<UserManagementViewDto>> = flow {
        emit(Resource.Loading())
        try {
            val user = api.updateUserGoals(userId, goals)
            emit(Resource.Success(user))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to update user goals"))
        }
    }
}
