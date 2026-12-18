package com.hash3.physicsai.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hash3.physicsai.ui.screens.ChatScreen
import com.hash3.physicsai.ui.screens.ImageGenScreen
import com.hash3.physicsai.ui.screens.MainContainerScreen
import com.hash3.physicsai.ui.screens.SettingsScreen
import com.hash3.physicsai.ui.screens.TasksScreen
import com.hash3.physicsai.ui.viewmodel.PhysicsViewModel

sealed class Screen(val route: String) {
    object MainContainer : Screen("main_container")
    object Chat : Screen("chat/{conversationId}") {
        fun createRoute(conversationId: Long) = "chat/$conversationId"
    }
    object ImageGen : Screen("image_gen")
    object Tasks : Screen("tasks")
    object Settings : Screen("settings")
}

@Composable
fun AppNavigation(viewModel: PhysicsViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.MainContainer.route) {
        composable(Screen.MainContainer.route) {
            MainContainerScreen(
                viewModel = viewModel,
                onNavigateToChat = { convId -> navController.navigate(Screen.Chat.createRoute(convId)) },
                onNavigateToImageGen = { navController.navigate(Screen.ImageGen.route) },
                onNavigateToTasks = { navController.navigate(Screen.Tasks.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
            )
        }
        composable(
            route = Screen.Chat.route,
            arguments = listOf(navArgument("conversationId") { type = NavType.LongType })
        ) { backStackEntry ->
            val convId = backStackEntry.arguments?.getLong("conversationId") ?: 0L
            ChatScreen(
                conversationId = convId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.ImageGen.route) {
            ImageGenScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Tasks.route) {
            TasksScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
