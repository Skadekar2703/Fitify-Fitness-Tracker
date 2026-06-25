package com.tommy.fitify.ui.navigation

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.tommy.fitify.ui.screens.auth.LoginScreen
import com.tommy.fitify.ui.screens.auth.RegisterScreen
import com.tommy.fitify.ui.screens.dashboard.DashboardScreen
import com.tommy.fitify.ui.screens.dashboard.AICoachScreen
import com.tommy.fitify.ui.screens.dashboard.SearchScreen
import com.tommy.fitify.ui.screens.dashboard.SettingsScreen
import com.tommy.fitify.ui.screens.dashboard.NotificationScreen
import com.tommy.fitify.ui.screens.summary.SummaryScreen
import com.tommy.fitify.ui.screens.tracking.TrackingScreen
import com.tommy.fitify.ui.viewmodels.AuthViewModel
import com.tommy.fitify.ui.viewmodels.DashboardViewModel
import com.tommy.fitify.ui.viewmodels.TrackingViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel = hiltViewModel(),
    dashboardViewModel: DashboardViewModel = hiltViewModel(),
    trackingViewModel: TrackingViewModel = hiltViewModel()
) {
    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login") {
            LoginScreen(
                authViewModel = authViewModel,
                onNavigateToRegister = { navController.navigate("register") },
                onAuthSuccess = {
                    navController.navigate("dashboard") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("register") {
            RegisterScreen(
                authViewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onAuthSuccess = {
                    navController.navigate("dashboard") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("dashboard") {
            DashboardScreen(
                dashboardViewModel = dashboardViewModel,
                authViewModel = authViewModel,
                onStartActivity = { type, simulate ->
                    navController.navigate("tracking/$type/$simulate")
                },
                onNavigateToSettings = { navController.navigate("settings") },
                onNavigateToNotifications = { navController.navigate("notifications") },
                onNavigateToAICoach = { navController.navigate("ai_coach") },
                onNavigateToSearch = { navController.navigate("search") }
            )
        }

        composable("settings") {
            SettingsScreen(
                authViewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onLogoutSuccess = {
                    navController.navigate("login") {
                        popUpTo("dashboard") { inclusive = true }
                    }
                }
            )
        }

        composable("notifications") {
            NotificationScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("ai_coach") {
            AICoachScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("search") {
            SearchScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "tracking/{type}/{simulate}",
            arguments = listOf(
                navArgument("type") { type = NavType.StringType },
                navArgument("simulate") { type = NavType.BoolType }
            )
        ) { backStackEntry ->
            val type = backStackEntry.arguments?.getString("type") ?: "RUNNING"
            val simulate = backStackEntry.arguments?.getBoolean("simulate") ?: false

            if (type.uppercase() == "WORKOUT") {
                com.tommy.fitify.ui.screens.tracking.WorkoutTrackingScreen(
                    trackingViewModel = trackingViewModel,
                    onSaveSuccess = { activity ->
                        navController.navigate("summary/${activity.activityId}") {
                            popUpTo("tracking/$type/$simulate") { inclusive = true }
                        }
                    },
                    onDiscard = {
                        navController.popBackStack()
                    }
                )
            } else {
                TrackingScreen(
                    trackingViewModel = trackingViewModel,
                    activityTypeParam = type,
                    isSimulationParam = simulate,
                    onSaveSuccess = { activity ->
                        navController.navigate("summary/${activity.activityId}") {
                            popUpTo("tracking/$type/$simulate") { inclusive = true }
                        }
                    },
                    onDiscard = {
                        navController.popBackStack()
                    }
                )
            }
        }

        composable(
            route = "summary/{activityId}",
            arguments = listOf(
                navArgument("activityId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val activityId = backStackEntry.arguments?.getString("activityId") ?: ""
            val activitiesState = dashboardViewModel.filteredActivities.collectAsState()
            val activities = activitiesState.value
            val activity = remember(activityId, activities) {
                activities.find { it.activityId == activityId }
            }

            if (activity != null) {
                SummaryScreen(
                    activity = activity,
                    onDoneClick = {
                        navController.navigate("dashboard") {
                            popUpTo("summary/$activityId") { inclusive = true }
                        }
                    }
                )
            } else {
                CircularProgressIndicator()
            }
        }
    }
}
