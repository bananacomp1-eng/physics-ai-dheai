package com.hash3.physicsai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.hash3.physicsai.data.local.ChatEntity

@Composable
fun SidebarDrawer(
    chats: List<ChatEntity>,
    currentChatId: Long?,
    onChatSelected: (Long?) -> Unit,
    onNewChat: () -> Unit,
    onDeleteChat: (Long) -> Unit,
    onNavigateToTasks: () -> Unit,
    onNavigateToImageGen: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onCloseDrawer: () -> Unit
) {
    ModalDrawerSheet(
        modifier = Modifier.width(320.dp),
        drawerContainerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Science,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Physics AI",
                        style = MaterialTheme.colorScheme.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(onClick = onCloseDrawer) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    onNewChat()
                    onCloseDrawer()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("New Physics Chat")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Navigation items
            NavigationDrawerItem(
                label = { Text("Calculations & Tasks") },
                selected = false,
                icon = { Icon(Icons.Rounded.Calculate, contentDescription = null) },
                onClick = {
                    onNavigateToTasks()
                    onCloseDrawer()
                },
                shape = MaterialTheme.shapes.medium
            )

            NavigationDrawerItem(
                label = { Text("Simulation Visualizer") },
                selected = false,
                icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null) },
                onClick = {
                    onNavigateToImageGen()
                    onCloseDrawer()
                },
                shape = MaterialTheme.shapes.medium
            )

            NavigationDrawerItem(
                label = { Text("Settings & API Key") },
                selected = false,
                icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                onClick = {
                    onNavigateToSettings()
                    onCloseDrawer()
                },
                shape = MaterialTheme.shapes.medium
            )

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            Text(
                text = "Recent Chats",
                style = MaterialTheme.colorScheme.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(chats) { chat ->
                    val isSelected = chat.id == currentChatId
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onChatSelected(chat.id)
                                onCloseDrawer()
                            },
                        shape = MaterialTheme.shapes.medium,
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = chat.title,
                                style = MaterialTheme.colorScheme.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                                maxLines = 1
                            )
                            IconButton(
                                onClick = { onDeleteChat(chat.id) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
