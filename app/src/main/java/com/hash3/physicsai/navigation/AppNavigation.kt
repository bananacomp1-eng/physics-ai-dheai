package com.hash3.physicsai.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.hash3.physicsai.ui.screens.*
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

    val conversations by viewModel.conversations.collectAsState()
    val currentId by viewModel.currentConversationId.collectAsState()
    val messages by viewModel.currentMessages.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val images by viewModel.images.collectAsState()
    val apiKey by viewModel.apiKey.collectAsState()
    val modelName by viewModel.modelName.collectAsState()

    NavHost(navController = navController, startDestination = Screen.Main.route) {
        composable(Screen.Main.route) {
            MainContainerScreen(
                viewModel = viewModel,
                conversations = conversations,
                currentId = currentId,
                messages = messages,
                isLoading = isLoading,
                onNavigateTasks = { navController.navigate(Screen.Tasks.route) },
                onNavigateImageGen = { navController.navigate(Screen.ImageGen.route) },
                onNavigateSettings = { navController.navigate(Screen.Settings.route) }
            )
        }
        composable(Screen.Tasks.route) {
            TasksScreen(
                tasks = tasks,
                onAddTask = { title, desc, due -> viewModel.addTask(title, desc, due) },
                onDeleteTask = { id -> viewModel.deleteTask(id) }
            )
        }
        composable(Screen.ImageGen.route) {
            ImageGenScreen(
                images = images,
                isLoading = isLoading,
                onGenerate = { prompt -> viewModel.generateImage(prompt) },
                onDelete = { id -> viewModel.deleteImage(id) }
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                currentApiKey = apiKey,
                currentModel = modelName,
                onSaveApiKey = { viewModel.saveApiKey(it) },
                onSaveModel = { viewModel.saveModelName(it) },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
