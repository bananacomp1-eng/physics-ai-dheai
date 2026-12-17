package com.hash3.physicsai.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hash3.physicsai.ui.components.SidebarDrawer
import com.hash3.physicsai.ui.screens.*
import com.hash3.physicsai.ui.viewmodel.PhysicsViewModel
import kotlinx.coroutines.launch

sealed class Screen(val route: String) {
    object Welcome : Screen("welcome")
    object Chat : Screen("chat/{chatId}") {
        fun createRoute(chatId: Long) = "chat/$chatId"
    }
    object Tasks : Screen("tasks")
    object ImageGen : Screen("image_gen")
    object Settings : Screen("settings")
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: PhysicsViewModel = viewModel()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val chats by viewModel.chats.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val apiKey by viewModel.apiKey.collectAsState()
    val model by viewModel.model.collectAsState()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            SidebarDrawer(
                chats = chats,
                currentChatId = null,
                onNewChat = {
                    viewModel.createChat("New Physics Consultation") { newId ->
                        navController.navigate(Screen.Chat.createRoute(newId))
                    }
                },
                onSelectChat = { chatId ->
                    navController.navigate(Screen.Chat.createRoute(chatId))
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
        NavHost(navController = navController, startDestination = Screen.Welcome.route) {
            composable(Screen.Welcome.route) {
                NewChatWelcomeScreen(
                    onOpenDrawer = { scope.launch { drawerState.open() } },
                    onStartChat = {
                        viewModel.createChat("Initial Physics Discussion") { newId ->
                            navController.navigate(Screen.Chat.createRoute(newId))
                        }
                    }
                )
            }
            composable(
                route = Screen.Chat.route,
                arguments = listOf(navArgument("chatId") { type = NavType.LongType })
            ) { backStackEntry ->
                val chatId = backStackEntry.arguments?.getLong("chatId") ?: 0L
                val messages by viewModel.getMessages(chatId).collectAsState()

                ChatScreen(
                    chatId = chatId,
                    messages = messages,
                    apiKey = apiKey,
                    model = model,
                    onOpenDrawer = { scope.launch { drawerState.open() } },
                    onSendMessage = { text ->
                        viewModel.sendMessage(chatId, text, apiKey, model)
                    }
                )
            }
            composable(Screen.Tasks.route) {
                TasksScreen(
                    tasks = tasks,
                    onAddTask = { title, desc -> viewModel.addTask(title, desc) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.ImageGen.route) {
                ImageGenScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    currentApiKey = apiKey,
                    currentModel = model,
                    onSaveKey = { viewModel.saveApiKey(it) },
                    onSaveModel = { viewModel.saveModel(it) },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
