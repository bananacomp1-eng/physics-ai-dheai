package com.hash3.physicsai.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.hash3.physicsai.ui.screens.MainContainerScreen
import com.hash3.physicsai.ui.viewmodel.PhysicsViewModel

@Composable
fun AppNavigation(viewModel: PhysicsViewModel) {
    var currentScreen by remember { mutableStateOf("welcome") }

    val conversations by viewModel.conversations.collectAsState()
    val currentConversationId by viewModel.currentConversationId.collectAsState()
    val currentMessages by viewModel.currentMessages.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val apiKey by viewModel.apiKey.collectAsState()

    MainContainerScreen(
        currentScreen = currentScreen,
        conversations = conversations,
        currentConversationId = currentConversationId,
        currentMessages = currentMessages,
        tasks = tasks,
        isLoading = isLoading,
        apiKey = apiKey,
        onNewChatClicked = {
            viewModel.selectConversation(null)
            currentScreen = "welcome"
        },
        onConversationClicked = { convId ->
            viewModel.selectConversation(convId)
            currentScreen = "chat"
        },
        onDeleteConversation = { convId ->
            viewModel.deleteConversation(convId)
        },
        onTasksClicked = {
            currentScreen = "tasks"
        },
        onImageGenClicked = {
            currentScreen = "imagegen"
        },
        onSettingsClicked = {
            currentScreen = "settings"
        },
        onSendMessage = { text ->
            if (currentConversationId == null) {
                viewModel.createNewChat(text) { _ ->
                    currentScreen = "chat"
                }
            } else {
                viewModel.sendMessage(text)
                currentScreen = "chat"
            }
        },
        onAddTask = { title, desc, formula, solution ->
            viewModel.insertTask(title, desc, formula, solution)
        },
        onUpdateTaskCompletion = { id, completed ->
            viewModel.updateTaskCompletion(id, completed)
        },
        onDeleteTask = { id ->
            viewModel.deleteTask(id)
        },
        onSaveApiKey = { key ->
            viewModel.saveApiKey(key)
        }
    )
}
