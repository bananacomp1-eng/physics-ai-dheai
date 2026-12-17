package com.hash3.physicsai.navigation

import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.hash3.physicsai.ui.components.SidebarDrawer
import com.hash3.physicsai.ui.screens.*
import com.hash3.physicsai.ui.viewmodel.PhysicsViewModel
import kotlinx.coroutines.launch

sealed class Screen(val route: String) {
    object Welcome : Screen("welcome")
    object Chat : Screen("chat")
    object Tasks : Screen("tasks")
    object ImageGen : Screen("image_gen")
    object Settings : Screen("settings")
}

@Composable
fun AppNavigation(viewModel: PhysicsViewModel) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val chats by viewModel.chats.collectAsState()
    val currentChatId by viewModel.currentChatId.collectAsState()
    val currentMessages by viewModel.currentMessages.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val generatedImages by viewModel.generatedImages.collectAsState()
    val apiKey by viewModel.apiKey.collectAsState()

    val activeChat = chats.find { it.id == currentChatId }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            SidebarDrawer(
                chats = chats,
                currentChatId = currentChatId,
                onChatSelected = { chatId ->
                    viewModel.selectChat(chatId)
                    if (chatId != null) {
                        navController.navigate(Screen.Chat.route)
                    }
                },
                onNewChat = {
                    viewModel.createNewChat("New Physics Query") {
                        navController.navigate(Screen.Chat.route)
                    }
                },
                onDeleteChat = { chatId ->
                    viewModel.deleteChat(chatId)
                },
                onNavigateToTasks = { navController.navigate(Screen.Tasks.route) },
                onNavigateToImageGen = { navController.navigate(Screen.ImageGen.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onCloseDrawer = { scope.launch { drawerState.close() } }
            )
        }
    ) {
        NavHost(
            navController = navController,
            startDestination = Screen.Welcome.route
        ) {
            composable(Screen.Welcome.route) {
                NewChatWelcomeScreen(
                    onOpenDrawer = { scope.launch { drawerState.open() } },
                    onStartChat = { prompt ->
                        viewModel.createNewChat(prompt.take(30)) { chatId ->
                            viewModel.sendMessage(prompt)
                            navController.navigate(Screen.Chat.route)
                        }
                    }
                )
            }

            composable(Screen.Chat.route) {
                ChatScreen(
                    chatTitle = activeChat?.title ?: "Physics AI",
                    messages = currentMessages,
                    onOpenDrawer = { scope.launch { drawerState.open() } },
                    onSendMessage = { text, imageUrl ->
                        viewModel.sendMessage(text, imageUrl)
                    }
                )
            }

            composable(Screen.Tasks.route) {
                TasksScreen(
                    tasks = tasks,
                    onAddTask = { title, desc, cat -> viewModel.addTask(title, desc, cat) },
                    onDeleteTask = { task -> viewModel.deleteTask(task) },
                    onUpdateTaskCompletion = { id, comp -> viewModel.updateTaskCompletion(id, comp) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.ImageGen.route) {
                ImageGenScreen(
                    images = generatedImages,
                    onGenerate = { prompt -> viewModel.generateImage(prompt) },
                    onDelete = { img -> viewModel.deleteGeneratedImage(img) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Settings.route) {
                SettingsScreen(
                    currentApiKey = apiKey,
                    onSaveApiKey = { key -> viewModel.saveApiKey(key) },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
