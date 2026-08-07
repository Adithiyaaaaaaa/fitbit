package com.freefit.app.data.remote

import com.freefit.app.data.remote.dto.AdminDashboardStatsDto
import com.freefit.app.data.remote.dto.TokenDto
import com.freefit.app.data.remote.dto.UserAdminViewDto
import retrofit2.http.*

interface FreeFitApi {
    
    @GET("dashboard")
    suspend fun getDashboard(): DashboardDto

    @FormUrlEncoded
    @POST("auth/login")
    suspend fun login(
        @Field("username") email: String,
        @Field("password") pass: String
    ): TokenDto

    @FormUrlEncoded
    @POST("auth/logout")
    suspend fun logout(
        @Field("refresh_token") refreshToken: String
    ): Unit

    @FormUrlEncoded
    @POST("auth/refresh")
    suspend fun refreshToken(
        @Field("refresh_token") refreshToken: String
    ): TokenDto

    // Admin Endpoints
    @GET("admin/stats")
    suspend fun getAdminStats(): AdminDashboardStatsDto

    @GET("admin/users")
    suspend fun getUsers(
        @Query("skip") skip: Int = 0,
        @Query("limit") limit: Int = 100,
        @Query("search") search: String? = null,
        @Query("is_active") isActive: Boolean? = null
    ): List<UserManagementViewDto>

    @PATCH("admin/users/{userId}")
    suspend fun updateUser(
        @Path("userId") userId: String,
        @Body userUpdate: UserAdminUpdateDto
    ): UserManagementViewDto

    @DELETE("admin/users/{userId}")
    suspend fun deleteUser(@Path("userId") userId: String): Unit

    @PATCH("admin/users/{userId}/goals")
    suspend fun updateUserGoals(
        @Path("userId") userId: String,
        @Body goalsUpdate: UserGoalDto
    ): UserManagementViewDto

    // Exercise Library
    @GET("exercises")
    suspend fun getExercises(
        @Query("skip") skip: Int,
        @Query("limit") limit: Int,
        @Query("search") search: String? = null,
        @Query("category_id") categoryId: String? = null,
        @Query("muscle_id") muscleId: String? = null,
        @Query("equipment_id") equipmentId: String? = null,
        @Query("difficulty") difficulty: String? = null
    ): List<ExerciseListDto>

    @GET("exercises/{exerciseId}")
    suspend fun getExerciseDetail(@Path("exerciseId") id: String): ExerciseDetailDto

    // Workout Builder
    @GET("workouts")
    suspend fun getWorkouts(): List<WorkoutTemplateDto>

    @POST("workouts")
    suspend fun createWorkout(@Body template: WorkoutTemplateDto): WorkoutTemplateDto

    @POST("workouts/{id}/duplicate")
    suspend fun duplicateWorkout(@Path("id") id: String): WorkoutTemplateDto

    @DELETE("workouts/{id}")
    suspend fun deleteWorkout(@Path("id") id: String): Unit

    // Workout Logging
    @POST("workout-logs")
    suspend fun createWorkoutLog(@Body log: WorkoutLogDto): WorkoutLogDto

    @GET("workout-logs/history")
    suspend fun getWorkoutHistory(
        @Query("skip") skip: Int = 0,
        @Query("limit") limit: Int = 20
    ): List<WorkoutLogDto>

    @GET("workout-logs/prs")
    suspend fun getPersonalRecords(): List<PersonalRecordDto>

    // Food Library
    @GET("foods")
    suspend fun searchFoods(
        @Query("search") query: String? = null,
        @Query("barcode") barcode: String? = null,
        @Query("skip") skip: Int = 0,
        @Query("limit") limit: Int = 50
    ): List<FoodDto>

    @GET("foods/{id}")
    suspend fun getFoodDetail(@Path("id") id: String): FoodDto

    // Meal Logging
    @POST("meals")
    suspend fun logMeal(@Body mealLog: MealLogDto): MealLogDto

    @GET("meals/daily-summary")
    suspend fun getDailySummary(@Query("date_str") date: String? = null): DailyNutritionSummaryDto

    // Notifications
    @GET("notifications")
    suspend fun getNotifications(): List<NotificationDto>

    @POST("notifications/register-token")
    suspend fun registerToken(@Body token: TokenRegistrationDto): Unit

    @PATCH("notifications/{id}/read")
    suspend fun markNotificationRead(@Path("id") id: String): Unit

    // Recipe Library
    @GET("recipes")
    suspend fun getRecipes(
        @Query("search") query: String? = null,
        @Query("category_id") categoryId: String? = null,
        @Query("skip") skip: Int = 0,
        @Query("limit") limit: Int = 50
    ): List<RecipeListDto>

    @GET("recipes/{id}")
    suspend fun getRecipeDetail(@Path("id") id: String): RecipeDetailDto

    // Progress Tracking
    @GET("progress/analytics")
    suspend fun getAnalytics(): DashboardAnalyticsDto

    @POST("progress/weight")
    suspend fun logWeight(@Body log: WeightLogDto): WeightLogDto
}
