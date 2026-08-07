package com.freefit.app.presentation.navigation

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object Workout : Screen("workout")
    object Nutrition : Screen("nutrition")
    object Progress : Screen("progress")
    object Profile : Screen("profile")
    object Login : Screen("login")
    object AdminDashboard : Screen("admin_dashboard")
    object UserManagement : Screen("user_management")
}
