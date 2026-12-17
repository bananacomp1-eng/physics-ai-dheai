package com.hash3.physicsai.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.hash3.physicsai.data.local.ConversationEntity
import com.hash3.physicsai.data.local.MessageEntity
import com.hash3.physicsai.data.local.PhysicsTaskEntity
import com.hash3.physicsai.ui.components.SidebarDrawer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContainerScreen(
    currentScreen: String,
    conversations: List<ConversationEntity>,
    currentConversationId: Long?,
    currentMessages: List<MessageEntity>,
    tasks: List<PhysicsTaskEntity>,
    isLoading: Boolean,
    apiKey: String,
    onNewChatClicked: () -> Unit,
    onConversationClicked: (Long) -> Unit,
    onDeleteConversation: (Long) -> Unit,
    onTasksClicked: () -> Unit,
    onImageGenClicked: () -> Unit,
    onSettingsClicked: () -> Unit,
    onSendMessage: (String) -> Unit,
    onAddTask: (String, String, String, String) -> Unit,
    onUpdateTaskCompletion: (Long, Boolean) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onSaveApiKey: (String) -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            SidebarDrawer(
                conversations = conversations,
                currentConversationId = currentConversationId,
                onNewChatClicked = {
                    onNewChatClicked()
                },
                onConversationClicked = { convId ->
                    onConversationClicked(convId)
                },
                onDeleteConversation = onDeleteConversation,
                onTasksClicked = onTasksClicked,
                onImageGenClicked = onImageGenClicked,
                onSettingsClicked = onSettingsClicked,
                onCloseDrawer = {
                    coroutineScope.launch { drawerState.close() }
                }
            )
        }
    ) {
        val openDrawerAction: () -> Unit = {
            coroutineScope.launch { drawerState.open() }
        }

        when (currentScreen) {
            "welcome" -> NewChatWelcomeScreen(
                onOpenDrawer = openDrawerAction,
                onSendMessage = onSendMessage,
                onSettingsClicked = onSettingsClicked
            )
            "chat" -> ChatScreen(
                messages = currentMessages,
                isLoading = isLoading,
                onOpenDrawer = openDrawerAction,
                onSendMessage = onSendMessage,
                onSettingsClicked = onSettingsClicked
            )
            "tasks" -> TasksScreen(
                tasks = tasks,
                onAddTask = onAddTask,
                onUpdateCompletion = onUpdateTaskCompletion,
                onDeleteTask = onDeleteTask,
                onOpenDrawer = openDrawerAction
            )
            "imagegen" -> ImageGenScreen(
                onOpenDrawer = openDrawerAction
            )
            "settings" -> SettingsScreen(
                currentApiKey = apiKey,
                onSaveApiKey = onSaveApiKey,
                onBackClicked = { onNewChatClicked() }
            )
        }
    }
}
