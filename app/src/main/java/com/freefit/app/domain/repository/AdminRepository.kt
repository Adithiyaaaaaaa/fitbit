package com.freefit.app.domain.repository

import com.freefit.app.data.remote.dto.AdminDashboardStatsDto
import com.freefit.app.data.remote.dto.UserAdminUpdateDto
import com.freefit.app.data.remote.dto.UserGoalDto
import com.freefit.app.data.remote.dto.UserManagementViewDto
import com.freefit.app.util.Resource
import kotlinx.coroutines.flow.Flow

interface AdminRepository {
    suspend fun getDashboardStats(): Flow<Resource<AdminDashboardStatsDto>>
    suspend fun getUsers(
        skip: Int = 0,
        limit: Int = 100,
        search: String? = null,
        isActive: Boolean? = null
    ): Flow<Resource<List<UserManagementViewDto>>>
    suspend fun updateUser(userId: String, update: UserAdminUpdateDto): Flow<Resource<UserManagementViewDto>>
    suspend fun deleteUser(userId: String): Flow<Resource<Unit>>
    suspend fun updateUserGoals(userId: String, goals: UserGoalDto): Flow<Resource<UserManagementViewDto>>
}
