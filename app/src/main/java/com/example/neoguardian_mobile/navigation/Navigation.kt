package com.example.neoguardian_mobile.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.neoguardian_mobile.ui.screens.DashboardScreen
import com.example.neoguardian_mobile.ui.screens.NotificationsScreen
import com.example.neoguardian_mobile.viewmodel.CollisionViewModel

/**
 * Navigation routes for the app
 */
sealed class Screen(val route: String) {
    object Notifications : Screen("notifications")
    object Dashboard : Screen("dashboard")
}

/**
 * Main navigation setup
 * Uses shared ViewModel across screens
 */
@Composable
fun NeoOrreryNavigation() {
    val navController = rememberNavController()

    // Shared ViewModel across navigation
    val viewModel: CollisionViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Screen.Notifications.route
    ) {
        composable(Screen.Notifications.route) {
            NotificationsScreen(
                viewModel = viewModel,
                onNavigateToDashboard = {
                    navController.navigate(Screen.Dashboard.route)
                }
            )
        }

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}