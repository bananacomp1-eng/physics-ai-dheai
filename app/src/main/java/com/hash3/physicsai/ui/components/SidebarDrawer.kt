package com.hash3.physicsai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hash3.physicsai.data.local.ChatSessionEntity
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun SidebarDrawer(
    sessions: List<ChatSessionEntity>,
    currentSessionId: Long?,
    onNewChat: () -> Unit,
    onSelectSession: (Long) -> Unit,
    onDeleteSession: (Long) -> Unit,
    onNavigateImageGen: () -> Unit,
    onNavigateTasks: () -> Unit,
    onNavigateSettings: () -> Unit,
    onCloseDrawer: () -> Unit
) {
    ModalDrawerSheet(
        modifier = Modifier.width(320.dp),
        drawerContainerColor = Color.White,
        drawerContentColor = Color(0xFF111827)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(16.dp)
        ) {
            // New Chat Button
            Button(
                onClick = {
                    onNewChat()
                    onCloseDrawer()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF16A34A),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = "New Chat",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "New Chat",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Navigation Links
            NavigationDrawerItem(
                icon = Icons.Outlined.Image,
                label = "Generate Image",
                onClick = {
                    onNavigateImageGen()
                    onCloseDrawer()
                }
            )
            NavigationDrawerItem(
                icon = Icons.Outlined.CheckCircle,
                label = "Tasks",
                onClick = {
                    onNavigateTasks()
                    onCloseDrawer()
                }
            )
            NavigationDrawerItem(
                icon = Icons.Outlined.Settings,
                label = "Settings",
                onClick = {
                    onNavigateSettings()
                    onCloseDrawer()
                }
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 16.dp),
                color = Color(0xFFE5E7EB)
            )

            // Chat History Header
            Text(
                text = "Chat History",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF6B7280),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Grouped Chat Sessions List
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val groupedSessions = groupSessionsByDate(sessions)

                groupedSessions.forEach { (groupTitle, groupList) ->
                    if (groupList.isNotEmpty()) {
                        item {
                            Text(
                                text = groupTitle,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF9CA3AF),
                                modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp)
                            )
                        }
                        items(groupList, key = { it.id }) { session ->
                            val isSelected = session.id == currentSessionId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) Color(0xFFF3F4F6) else Color.Transparent)
                                    .clickable {
                                        onSelectSession(session.id)
                                        onCloseDrawer()
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ChatBubbleOutline,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (isSelected) Color(0xFF16A34A) else Color(0xFF6B7280)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = session.title,
                                    fontSize = 14.sp,
                                    color = if (isSelected) Color(0xFF111827) else Color(0xFF4B5563),
                                    maxLines = 1,
                                    modifier = Modifier.weight(1.dp)
                                )
                                IconButton(
                                    onClick = { onDeleteSession(session.id) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Delete",
                                        modifier = Modifier.size(16.dp),
                                        tint = Color(0xFF9CA3AF)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NavigationDrawerItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = Color(0xFF16A34A),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF111827)
        )
    }
}

fun groupSessionsByDate(sessions: List<ChatSessionEntity>): Map<String, List<ChatSessionEntity>> {
    val todayList = mutableListOf<ChatSessionEntity>()
    val yesterdayList = mutableListOf<ChatSessionEntity>()
    val olderList = mutableListOf<ChatSessionEntity>()

    val calendarToday = Calendar.getInstance()
    val calendarItem = Calendar.getInstance()

    for (session in sessions) {
        calendarItem.timeInMillis = session.updatedAt
        val isSameDay = calendarToday.get(Calendar.YEAR) == calendarItem.get(Calendar.YEAR) &&
                calendarToday.get(Calendar.DAY_OF_YEAR) == calendarItem.get(Calendar.DAY_OF_YEAR)

        calendarToday.timeInMillis = System.currentTimeMillis()
        calendarToday.add(Calendar.DAY_OF_YEAR, -1)
        val isYesterday = calendarToday.get(Calendar.YEAR) == calendarItem.get(Calendar.YEAR) &&
                calendarToday.get(Calendar.DAY_OF_YEAR) == calendarItem.get(Calendar.DAY_OF_YEAR)

        calendarToday.timeInMillis = System.currentTimeMillis() // reset

        if (isSameDay) {
            todayList.add(session)
        } else if (isYesterday) {
            yesterdayList.add(session)
        } else {
            olderList.add(session)
        }
    }

    return mapOf(
        "Today" to todayList,
        "Yesterday" to yesterdayList,
        "Older" to olderList
    )
}
