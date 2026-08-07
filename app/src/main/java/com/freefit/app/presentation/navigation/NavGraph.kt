package com.freefit.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.material3.Text
import com.freefit.app.presentation.features.auth.LoginScreen
import com.freefit.app.presentation.features.admin.AdminDashboardScreen
import com.freefit.app.presentation.features.admin.UserManagementScreen
import com.freefit.app.presentation.features.library.ExerciseLibraryScreen

@Composable
fun NavGraph(startDestination: String = Screen.Login.route) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(navController = navController)
        }
        composable(Screen.AdminDashboard.route) {
            AdminDashboardScreen(navController = navController)
        }
        composable("workout_builder") {
            com.freefit.app.presentation.features.workout.WorkoutBuilderScreen(navController = navController)
        }
        composable("active_workout") {
            com.freefit.app.presentation.features.workout.ActiveWorkoutScreen(navController = navController)
        }
        composable("workout_history") {
            com.freefit.app.presentation.features.workout.WorkoutHistoryScreen(navController = navController)
        }
        composable(Screen.Nutrition.route) {
            com.freefit.app.presentation.features.nutrition.FoodSearchScreen(navController = navController)
        }
        composable("meal_logger") {
            com.freefit.app.presentation.features.nutrition.MealLoggerScreen(navController = navController)
        }
        composable("recipe_list") {
            com.freefit.app.presentation.features.nutrition.RecipeListScreen(navController = navController)
        }
        composable("notifications") {
            com.freefit.app.presentation.features.notifications.NotificationScreen(navController = navController)
        }
        composable("recipe_detail/{recipeId}") { backStackEntry ->
            val recipeId = backStackEntry.arguments?.getString("recipeId") ?: ""
            com.freefit.app.presentation.features.nutrition.RecipeDetailScreen(recipeId, navController = navController)
        }
        composable(Screen.Progress.route) {
            com.freefit.app.presentation.features.progress.ProgressScreen(navController = navController)
        }
        composable(Screen.UserManagement.route) {
            UserManagementScreen(navController = navController)
        }
        composable(Screen.Workout.route) {
            ExerciseLibraryScreen(navController = navController)
        }
        composable("${Screen.Workout.route}/{exerciseId}") {
            Text("Exercise Detail Screen (Implementation Pending)")
        }
        composable(Screen.Dashboard.route) {
            com.freefit.app.presentation.features.dashboard.DashboardScreen(navController = navController)
        }
        composable(Screen.Workout.route) {
            Text("Workout Screen")
        }
        composable(Screen.Nutrition.route) {
            Text("Nutrition Screen")
        }
        composable(Screen.Progress.route) {
            Text("Progress Screen")
        }
        composable(Screen.Profile.route) {
            Text("Profile Screen")
        }
        composable(Screen.Login.route) {
            Text("Login Screen")
        }
    }
}
