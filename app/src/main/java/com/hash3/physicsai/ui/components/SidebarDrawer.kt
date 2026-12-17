package com.hash3.physicsai.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hash3.physicsai.data.local.ChatEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SidebarDrawer(
    chats: List<ChatEntity>,
    selectedChatId: Long?,
    onChatSelected: (Long?) -> Unit,
    onNewChat: () -> Unit,
    onDeleteChat: (ChatEntity) -> Unit,
    onNavigateTasks: () -> Unit,
    onNavigateImageGen: () -> Unit,
    onNavigateSettings: () -> Unit,
    onClose: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(300.dp)
            .fillMaxHeight(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.fillMaxHeight()) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = "Physics AI",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Divider()

            // Navigation Items
            Spacer(modifier = Modifier.height(8.dp))
            NavigationDrawerItem(
                label = { Text("New Physics Chat") },
                selected = false,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                onClick = {
                    onNewChat()
                    onClose()
                },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
            NavigationDrawerItem(
                label = { Text("AI Tasks & Solver") },
                selected = false,
                icon = { Icon(Icons.Rounded.CheckCircle, contentDescription = null) },
                onClick = {
                    onNavigateTasks()
                    onClose()
                },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
            NavigationDrawerItem(
                label = { Text("Lab Image Generator") },
                selected = false,
                icon = { Icon(Icons.Rounded.Image, contentDescription = null) },
                onClick = {
                    onNavigateImageGen()
                    onClose()
                },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
            NavigationDrawerItem(
                label = { Text("Settings") },
                selected = false,
                icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                onClick = {
                    onNavigateSettings()
                    onClose()
                },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )

            Spacer(modifier = Modifier.height(8.dp))
            Divider()
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Recent Discussions",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                color = MaterialTheme.colorScheme.secondary
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                items(chats) { chat ->
                    val isSelected = chat.id == selectedChatId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onChatSelected(chat.id)
                                onClose()
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = chat.title,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                        IconButton(onClick = { onDeleteChat(chat) }) {
                            Icon(
                                Icons.Rounded.Delete,
                                contentDescription = "Delete Chat",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.height(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
