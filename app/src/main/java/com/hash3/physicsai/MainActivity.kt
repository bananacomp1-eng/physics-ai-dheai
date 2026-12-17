package com.hash3.physicsai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hash3.physicsai.navigation.Screen
import com.hash3.physicsai.ui.components.SidebarDrawer
import com.hash3.physicsai.ui.screens.*
import com.hash3.physicsai.ui.theme.PhysicsAITheme
import com.hash3.physicsai.ui.viewmodel.PhysicsViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: PhysicsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PhysicsAITheme {
                val navController = rememberNavController()
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val coroutineScope = rememberCoroutineScope()

                val chats by viewModel.chats.collectAsState()
                val tasks by viewModel.tasks.collectAsState()
                val apiKey by viewModel.apiKey.collectAsState()

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        SidebarDrawer(
                            chats = chats,
                            currentChatId = null,
                            onNewChatClick = {
                                coroutineScope.launch {
                                    val newId = viewModel.createNewChat("New Physics Session")
                                    navController.navigate(Screen.Chat.createRoute(newId))
                                }
                            },
                            onChatClick = { chatId ->
                                navController.navigate(Screen.Chat.createRoute(chatId))
                            },
                            onDeleteChat = { chatId ->
                                viewModel.deleteChat(chatId)
                            },
                            onImageGenClick = {
                                navController.navigate(Screen.ImageGen.route)
                            },
                            onTasksClick = {
                                navController.navigate(Screen.Tasks.route)
                            },
                            onSettingsClick = {
                                navController.navigate(Screen.Settings.route)
                            },
                            onCloseDrawer = {
                                coroutineScope.launch { drawerState.close() }
                            }
                        )
                    }
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = Screen.NewChatWelcome.route
                        ) {
                            composable(Screen.NewChatWelcome.route) {
                                NewChatWelcomeScreen(
                                    onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                                    onStartChat = { initialPrompt ->
                                        coroutineScope.launch {
                                            val newId = viewModel.createNewChat(
                                                if (initialPrompt.length > 25) initialPrompt.substring(0, 25) + "..." else initialPrompt
                                            )
                                            viewModel.sendMessage(newId, initialPrompt, emptyList(), apiKey) {
                                                navController.navigate(Screen.Chat.createRoute(newId))
                                            }
                                            navController.navigate(Screen.Chat.createRoute(newId))
                                        }
                                    },
                                    onNavigateImageGen = { navController.navigate(Screen.ImageGen.route) },
                                    onNavigateTasks = { navController.navigate(Screen.Tasks.route) },
                                    onNavigateSettings = { navController.navigate(Screen.Settings.route) }
                                )
                            }

                            composable(
                                route = Screen.Chat.route,
                                arguments = listOf(navArgument("chatId") { type = NavType.LongType })
                            ) { backStackEntry ->
                                val chatId = backStackEntry.arguments?.getLong("chatId") ?: 0L
                                val messages by viewModel.getMessages(chatId).collectAsState(initial = emptyList())

                                ChatScreen(
                                    chatId = chatId,
                                    messages = messages,
                                    apiKey = apiKey,
                                    onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                                    onSendMessage = { cId, text, history, key, onComplete ->
                                        viewModel.sendMessage(cId, text, history, key, onComplete)
                                    },
                                    onNavigateSettings = { navController.navigate(Screen.Settings.route) }
                                )
                            }

                            composable(Screen.ImageGen.route) {
                                ImageGenScreen(
                                    onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                                    onNavigateSettings = { navController.navigate(Screen.Settings.route) }
                                )
                            }

                            composable(Screen.Tasks.route) {
                                TasksScreen(
                                    tasks = tasks,
                                    onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                                    onAddTask = { title, desc, cat, due -> viewModel.addTask(title, desc, cat, due) },
                                    onUpdateTaskStatus = { id, comp -> viewModel.updateTaskStatus(id, comp) },
                                    onDeleteTask = { id -> viewModel.deleteTask(id) },
                                    onNavigateSettings = { navController.navigate(Screen.Settings.route) }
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
            }
        }
    }
}
