package com.hash3.physicsai.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.hash3.physicsai.ui.screens.ImageGenScreen
import com.hash3.physicsai.ui.screens.MainContainerScreen
import com.hash3.physicsai.ui.screens.SettingsScreen
import com.hash3.physicsai.ui.screens.TasksScreen
import com.hash3.physicsai.ui.viewmodel.PhysicsViewModel

sealed class Screen(val route: String) {
    object Main : Screen("main")
    object Tasks : Screen("tasks")
    object ImageGen : Screen("image_gen")
    object Settings : Screen("settings")
}

@Composable
fun AppNavigation(viewModel: PhysicsViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Main.route
    ) {
        composable(Screen.Main.route) {
            MainContainerScreen(
                viewModel = viewModel,
                onNavigateTasks = { navController.navigate(Screen.Tasks.route) },
                onNavigateImageGen = { navController.navigate(Screen.ImageGen.route) },
                onNavigateSettings = { navController.navigate(Screen.Settings.route) }
            )
        }
        composable(Screen.Tasks.route) {
            val tasks by viewModel.tasks.collectAsState()
            TasksScreen(
                tasks = tasks,
                onUpdateTaskSolved = { id, solved -> viewModel.updateTaskSolved(id, solved) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.ImageGen.route) {
            ImageGenScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Settings.route) {
            val apiKey by viewModel.apiKey.collectAsState()
            SettingsScreen(
                currentApiKey = apiKey,
                onSaveApiKey = { key -> viewModel.saveApiKey(key) },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
