package com.thesis.edgecloud.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.thesis.edgecloud.ui.BenchmarkViewModel
import com.thesis.edgecloud.ui.screens.*

sealed class Screen(val route: String) {
    object Home     : Screen("home")
    object Settings : Screen("settings")
    object Running  : Screen("running")
    object Results  : Screen("results")
    object About    : Screen("about")
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: BenchmarkViewModel = viewModel()

    NavHost(navController = navController, startDestination = Screen.Home.route) {

        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = viewModel,
                onStartBenchmark = {
                    viewModel.startBenchmark()
                    navController.navigate(Screen.Running.route)
                },
                onSettings = { navController.navigate(Screen.Settings.route) },
                onAbout    = { navController.navigate(Screen.About.route) },
                onViewResults = { navController.navigate(Screen.Results.route) }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Running.route) {
            RunningScreen(
                viewModel = viewModel,
                onComplete = { navController.navigate(Screen.Results.route) {
                    popUpTo(Screen.Home.route)
                }},
                onCancel = {
                    viewModel.reset()
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Results.route) {
            ResultsScreen(
                viewModel = viewModel,
                onBack = { navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Home.route) { inclusive = true }
                }},
                onNewBenchmark = {
                    viewModel.reset()
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.About.route) {
            AboutScreen(onBack = { navController.popBackStack() })
        }
    }
}
