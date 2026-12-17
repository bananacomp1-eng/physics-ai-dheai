package com.hash3.physicsai.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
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
    object Chat : Screen("chat/{conversationId}") {
        fun createRoute(id: Long) = "chat/$id"
    }
    object Tasks : Screen("tasks")
    object ImageGen : Screen("image_gen")
    object Settings : Screen("settings")
}

@Composable
fun AppNavigation(viewModel: PhysicsViewModel = viewModel()) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val conversations by viewModel.conversations.collectAsState(initial = emptyList())

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            SidebarDrawer(
                conversations = conversations,
                currentConvId = null,
                onNewChat = {
                    scope.launch {
                        val newId = viewModel.createConversation("New Physics Chat")
                        navController.navigate(Screen.Chat.createRoute(newId))
                    }
                },
                onSelectChat = { convId ->
                    navController.navigate(Screen.Chat.createRoute(convId))
                },
                onDeleteChat = { convId ->
                    viewModel.deleteConversation(convId)
                },
                onNavigateTasks = { navController.navigate(Screen.Tasks.route) },
                onNavigateImageGen = { navController.navigate(Screen.ImageGen.route) },
                onNavigateSettings = { navController.navigate(Screen.Settings.route) },
                onCloseDrawer = { scope.launch { drawerState.close() } }
            )
        }
    ) {
        NavHost(
            navController = navController,
            startDestination = Screen.Welcome.route,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(Screen.Welcome.route) {
                NewChatWelcomeScreen(
                    onOpenDrawer = { scope.launch { drawerState.open() } },
                    onStartChat = { initialQuery ->
                        scope.launch {
                            val newId = viewModel.createConversation(initialQuery.take(25))
                            viewModel.sendMessage(newId, initialQuery, viewModel.apiKey.value, viewModel.model.value) {
                                navController.navigate(Screen.Chat.createRoute(newId))
                            }
                        }
                    }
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
                    onOpenDrawer = { scope.launch { drawerState.open() } }
                )
            }

            composable(Screen.Tasks.route) {
                TasksScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }

            composable(Screen.ImageGen.route) {
                ImageGenScreen(onBack = { navController.popBackStack() })
            }

            composable(Screen.Settings.route) {
                SettingsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }
        }
    }
}
