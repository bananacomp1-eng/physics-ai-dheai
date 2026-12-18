package com.hash3.physicsai.ui.screens

import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import com.hash3.physicsai.ui.components.SidebarDrawer
import com.hash3.physicsai.ui.viewmodel.PhysicsViewModel
import kotlinx.coroutines.launch

@Composable
fun MainContainerScreen(
    viewModel: PhysicsViewModel,
    onNavigateToChat: (Long) -> Unit,
    onNavigateToImageGen: () -> Unit,
    onNavigateToTasks: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val conversations by viewModel.conversations.collectAsState()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            SidebarDrawer(
                conversations = conversations,
                onNewChat = {
                    scope.launch {
                        drawerState.close()
                        val newId = viewModel.createConversation("New Physics Session")
                        onNavigateToChat(newId)
                    }
                },
                onSelectConversation = { convId ->
                    scope.launch {
                        drawerState.close()
                        onNavigateToChat(convId)
                    }
                },
                onDeleteConversation = { convId ->
                    viewModel.deleteConversation(convId)
                },
                onNavigateToImageGen = {
                    scope.launch {
                        drawerState.close()
                        onNavigateToImageGen()
                    }
                },
                onNavigateToTasks = {
                    scope.launch {
                        drawerState.close()
                        onNavigateToTasks()
                    }
                },
                onNavigateToSettings = {
                    scope.launch {
                        drawerState.close()
                        onNavigateToSettings()
                    }
                }
            )
        }
    ) {
        NewChatWelcomeScreen(
            onOpenDrawer = { scope.launch { drawerState.open() } },
            onStartPrompt = { prompt ->
                scope.launch {
                    val newId = viewModel.createConversation(prompt.take(30) + "...")
                    viewModel.sendMessage(newId, prompt, viewModel.apiKey.value)
                    onNavigateToChat(newId)
                }
            }
        )
    }
}
