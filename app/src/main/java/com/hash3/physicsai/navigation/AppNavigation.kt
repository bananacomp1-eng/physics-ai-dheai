package com.hash3.physicsai.navigation

sealed class Screen(val route: String) {
    object NewChatWelcome : Screen("new_chat_welcome")
    object Chat : Screen("chat/{chatId}") {
        fun createRoute(chatId: Long) = "chat/$chatId"
    }
    object ImageGen : Screen("image_gen")
    object Tasks : Screen("tasks")
    object Settings : Screen("settings")
}
