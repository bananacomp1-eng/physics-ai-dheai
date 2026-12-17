package com.hash3.physicsai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hash3.physicsai.data.local.ChatEntity

@Composable
fun SidebarDrawer(
    chats: List<ChatEntity>,
    currentChatId: Long?,
    onNewChat: () -> Unit,
    onSelectChat: (Long) -> Unit,
    onDeleteChat: (Long) -> Unit,
    onNavigateToTasks: () -> Unit,
    onNavigateToImageGen: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onCloseDrawer: () -> Unit
) {
    ModalDrawerSheet {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(300.dp)
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PhysicsAI",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = onCloseDrawer) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close Drawer")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    onNewChat()
                    onCloseDrawer()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("New Physics Chat")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Recent Chats", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(chats) { chat ->
                    NavigationDrawerItem(
                        label = { Text(chat.title, maxLines = 1) },
                        selected = chat.id == currentChatId,
                        onClick = {
                            onSelectChat(chat.id)
                            onCloseDrawer()
                        },
                        badge = {
                            IconButton(onClick = { onDeleteChat(chat.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete Chat", modifier = Modifier.size(18.dp))
                            }
                        }
                    )
                }
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            NavigationDrawerItem(
                label = { Text("AI Tasks & Solver") },
                icon = { Icon(Icons.Rounded.Assignment, contentDescription = null) },
                selected = false,
                onClick = {
                    onNavigateToTasks()
                    onCloseDrawer()
                }
            )
            NavigationDrawerItem(
                label = { Text("Simulation Visualizer") },
                icon = { Icon(Icons.Rounded.Image, contentDescription = null) },
                selected = false,
                onClick = {
                    onNavigateToImageGen()
                    onCloseDrawer()
                }
            )
            NavigationDrawerItem(
                label = { Text("Settings") },
                icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                selected = false,
                onClick = {
                    onNavigateToSettings()
                    onCloseDrawer()
                }
            )
        }
    }
}
