package com.hash3.physicsai.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.hash3.physicsai.ui.components.SidebarDrawer
import com.hash3.physicsai.ui.screens.ChatScreen
import com.hash3.physicsai.ui.screens.ImageGenScreen
import com.hash3.physicsai.ui.screens.NewChatWelcomeScreen
import com.hash3.physicsai.ui.screens.SettingsScreen
import com.hash3.physicsai.ui.screens.TasksScreen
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
    val selectedChatId by viewModel.selectedChatId.collectAsState()
    val currentMessages by viewModel.currentMessages.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val apiKey by viewModel.apiKey.collectAsState()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            SidebarDrawer(
                chats = chats,
                selectedChatId = selectedChatId,
                onChatSelected = { chatId ->
                    viewModel.selectChat(chatId)
                    if (chatId != null) {
                        navController.navigate(Screen.Chat.route) {
                            popUpTo(Screen.Welcome.route)
                        }
                    } else {
                        navController.navigate(Screen.Welcome.route) {
                            popUpTo(Screen.Welcome.route)
                        }
                    }
                },
                onNewChat = {
                    viewModel.selectChat(null)
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(Screen.Welcome.route)
                    }
                },
                onDeleteChat = { chat -> viewModel.deleteChat(chat) },
                onNavigateTasks = { navController.navigate(Screen.Tasks.route) },
                onNavigateImageGen = { navController.navigate(Screen.ImageGen.route) },
                onNavigateSettings = { navController.navigate(Screen.Settings.route) },
                onClose = { scope.launch { drawerState.close() } }
            )
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = Screen.Welcome.route
            ) {
                composable(Screen.Welcome.route) {
                    NewChatWelcomeScreen(
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onSendMessage = { prompt ->
                            viewModel.sendMessage(prompt)
                            navController.navigate(Screen.Chat.route)
                        }
                    )
                }
                composable(Screen.Chat.route) {
                    ChatScreen(
                        messages = currentMessages,
                        isLoading = isLoading,
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onSendMessage = { prompt -> viewModel.sendMessage(prompt) }
                    )
                }
                composable(Screen.Tasks.route) {
                    TasksScreen(
                        tasks = tasks,
                        onBack = { navController.popBackStack() },
                        onAddTask = { title, desc, due -> viewModel.addTask(title, desc, due) },
                        onDeleteTask = { task -> viewModel.deleteTask(task) }
                    )
                }
                composable(Screen.ImageGen.route) {
                    ImageGenScreen(
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(Screen.Settings.route) {
                    SettingsScreen(
                        currentApiKey = apiKey,
                        onSaveApiKey = { key -> viewModel.setApiKey(key) },
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
