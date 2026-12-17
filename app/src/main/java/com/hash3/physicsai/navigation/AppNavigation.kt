package com.hash3.physicsai.navigation

import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.hash3.physicsai.ui.screens.*
import com.hash3.physicsai.ui.viewmodel.PhysicsViewModel

sealed class Screen(val route: String) {
    object Chat : Screen("chat")
    object NewChat : Screen("new_chat")
    object ImageGen : Screen("image_gen")
    object Tasks : Screen("tasks")
    object Settings : Screen("settings")
}

@Composable
fun AppNavigation(
    navController: NavHostController,
    viewModel: PhysicsViewModel,
    onOpenDrawer: () -> Unit
) {
    val currentSessionId by viewModel.currentSessionId.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Screen.Chat.route
    ) {
        composable(Screen.Chat.route) {
            if (currentSessionId == null) {
                NewChatWelcomeScreen(
                    viewModel = viewModel,
                    onMenuClick = onOpenDrawer,
                    onPromptSelected = { prompt ->
                        viewModel.sendMessage(prompt)
                    }
                )
            } else {
                ChatScreen(
                    viewModel = viewModel,
                    onMenuClick = onOpenDrawer
                )
            }
        }
        composable(Screen.NewChat.route) {
            NewChatWelcomeScreen(
                viewModel = viewModel,
                onMenuClick = onOpenDrawer,
                onPromptSelected = { prompt ->
                    viewModel.createNewChat(prompt)
                    viewModel.sendMessage(prompt)
                    navController.navigate(Screen.Chat.route) {
                        popUpTo(Screen.Chat.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.ImageGen.route) {
            ImageGenScreen(
                viewModel = viewModel,
                onMenuClick = onOpenDrawer
            )
        }
        composable(Screen.Tasks.route) {
            TasksScreen(
                viewModel = viewModel,
                onMenuClick = onOpenDrawer
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                viewModel = viewModel,
                onMenuClick = onOpenDrawer
            )
        }
    }
}
