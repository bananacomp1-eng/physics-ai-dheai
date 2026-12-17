package com.hash3.physicsai.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hash3.physicsai.ui.components.SidebarDrawer
import com.hash3.physicsai.ui.viewmodel.PhysicsViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContainerScreen(
    viewModel: PhysicsViewModel = viewModel(),
    onNavigateTasks: () -> Unit,
    onNavigateImageGen: () -> Unit,
    onNavigateSettings: () -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    val conversations by viewModel.conversations.collectAsState()
    val currentConversationId by viewModel.currentConversationId.collectAsState()
    val messages by viewModel.messages.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            SidebarDrawer(
                conversations = conversations,
                currentConversationId = currentConversationId,
                onNewChat = { viewModel.createNewConversation() },
                onSelectConversation = { id -> viewModel.selectConversation(id) },
                onDeleteConversation = { id -> viewModel.deleteConversation(id) },
                onNavigateTasks = onNavigateTasks,
                onNavigateImageGen = onNavigateImageGen,
                onNavigateSettings = onNavigateSettings,
                onCloseDrawer = {
                    coroutineScope.launch { drawerState.close() }
                }
            )
        }
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "PhysicsAI Lab",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            coroutineScope.launch { drawerState.open() }
                        }) {
                            Icon(imageVector = Icons.Rounded.Menu, contentDescription = "Menu")
                        }
                    },
                    actions = {
                        IconButton(onClick = onNavigateSettings) {
                            Icon(imageVector = Icons.Rounded.Settings, contentDescription = "Settings")
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                ChatScreen(
                    messages = messages,
                    isLoading = isLoading,
                    onSendMessage = { prompt -> viewModel.sendMessage(prompt) }
                )
            }
        }
    }
}
