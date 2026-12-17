package com.hash3.physicsai.navigation

import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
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
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: PhysicsViewModel = viewModel()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val conversations by viewModel.conversations.collectAsState()
    val currentConvId by viewModel.currentConversationId.collectAsState()
    val messages by viewModel.currentMessages.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val apiKey by viewModel.apiKey.collectAsState()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            SidebarDrawer(
                conversations = conversations,
                currentConversationId = currentConvId,
                onNewChatClicked = {
                    scope.launch { drawerState.close() }
                    viewModel.createNewChat {
                        navController.navigate(Screen.Chat.route) {
                            popUpTo(Screen.Welcome.route)
                        }
                    }
                },
                onConversationSelected = { id ->
                    scope.launch { drawerState.close() }
                    viewModel.selectConversation(id)
                    navController.navigate(Screen.Chat.route) {
                        popUpTo(Screen.Welcome.route)
                    }
                },
                onDeleteConversation = { id ->
                    viewModel.deleteConversation(id)
                },
                onTasksClicked = {
                    scope.launch { drawerState.close() }
                    navController.navigate(Screen.Tasks.route)
                },
                onImageGenClicked = {
                    scope.launch { drawerState.close() }
                    navController.navigate(Screen.ImageGen.route)
                },
                onSettingsClicked = {
                    scope.launch { drawerState.close() }
                    navController.navigate(Screen.Settings.route)
                }
            )
        }
    ) {
        NavHost(
            navController = navController,
            startDestination = Screen.Welcome.route
        ) {
            composable(Screen.Welcome.route) {
                NewChatWelcomeScreen(
                    onSuggestionClicked = { prompt ->
                        viewModel.createNewChat(title = prompt.take(30)) {
                            viewModel.sendMessage(prompt)
                            navController.navigate(Screen.Chat.route)
                        }
                    },
                    onMenuClicked = { scope.launch { drawerState.open() } }
                )
            }
            composable(Screen.Chat.route) {
                ChatScreen(
                    messages = messages,
                    onSendMessage = { text -> viewModel.sendMessage(text) },
                    onMenuClicked = { scope.launch { drawerState.open() } }
                )
            }
            composable(Screen.Tasks.route) {
                TasksScreen(
                    tasks = tasks,
                    onTaskCheckedChange = { taskId, completed ->
                        viewModel.updateTaskStatus(taskId, completed)
                    },
                    onBackClicked = { navController.popBackStack() }
                )
            }
            composable(Screen.ImageGen.route) {
                ImageGenScreen(
                    onBackClicked = { navController.popBackStack() }
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    currentApiKey = apiKey,
                    onSaveApiKey = { key -> viewModel.setApiKey(key) },
                    onBackClicked = { navController.popBackStack() }
                )
            }
        }
    }
}
