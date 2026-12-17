package com.hash3.physicsai.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.hash3.physicsai.data.local.ConversationEntity
import com.hash3.physicsai.data.local.MessageEntity
import com.hash3.physicsai.ui.components.SidebarDrawer
import com.hash3.physicsai.ui.viewmodel.PhysicsViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContainerScreen(
    viewModel: PhysicsViewModel,
    conversations: List<ConversationEntity>,
    currentId: String?,
    messages: List<MessageEntity>,
    isLoading: Boolean,
    onNavigateTasks: () -> Unit,
    onNavigateImageGen: () -> Unit,
    onNavigateSettings: () -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            SidebarDrawer(
                conversations = conversations,
                currentId = currentId,
                onSelectChat = { id -> viewModel.selectConversation(id) },
                onNewChat = { viewModel.startNewConversation() },
                onNavigateTasks = onNavigateTasks,
                onNavigateImageGen = onNavigateImageGen,
                onNavigateSettings = onNavigateSettings,
                onClose = { scope.launch { drawerState.close() } }
            )
        }
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("Physics AI Assistant") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Rounded.Menu, contentDescription = "Menu")
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.startNewConversation() }) {
                            Icon(Icons.Rounded.Add, contentDescription = "New Chat")
                        }
                    }
                )
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                ChatScreen(
                    messages = messages,
                    isLoading = isLoading,
                    onSendMessage = { text -> viewModel.sendMessage(text) }
                )
            }
        }
    }
}
