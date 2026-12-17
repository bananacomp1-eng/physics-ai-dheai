package com.hash3.physicsai.data.repository

import com.hash3.physicsai.data.api.Content
import com.hash3.physicsai.data.api.GeminiRequest
import com.hash3.physicsai.data.api.Part
import com.hash3.physicsai.data.api.RetrofitClient
import com.hash3.physicsai.data.local.ChatDao
import com.hash3.physicsai.data.local.ChatEntity
import com.hash3.physicsai.data.local.MessageDao
import com.hash3.physicsai.data.local.MessageEntity
import com.hash3.physicsai.data.local.TaskDao
import com.hash3.physicsai.data.local.TaskEntity
import kotlinx.coroutines.flow.Flow

class PhysicsRepository(
    private val chatDao: ChatDao,
    private val messageDao: MessageDao,
    private val taskDao: TaskDao
) {
    val allChats: Flow<List<ChatEntity>> = chatDao.getAllChats()
    val allTasks: Flow<List<TaskEntity>> = taskDao.getAllTasks()

    fun getMessagesForChat(chatId: Long): Flow<List<MessageEntity>> {
        return messageDao.getMessagesForChat(chatId)
    }

    suspend fun createChat(title: String): Long {
        return chatDao.insertChat(ChatEntity(title = title))
    }

    suspend fun deleteChat(chat: ChatEntity) {
        chatDao.deleteChat(chat)
    }

    suspend fun addMessage(chatId: Long, prompt: String, response: String, imageUrl: String? = null): Long {
        return messageDao.insertMessage(MessageEntity(chatId = chatId, prompt = prompt, response = response, imageUrl = imageUrl))
    }

    suspend fun addTask(title: String, description: String, dueDate: Long): Long {
        return taskDao.insertTask(TaskEntity(title = title, description = description, dueDate = dueDate))
    }

    suspend fun deleteTask(task: TaskEntity) {
        taskDao.deleteTask(task)
    }

    suspend fun fetchAiResponse(apiKey: String, prompt: String): String {
        return try {
            val request = GeminiRequest(listOf(Content(listOf(Part(prompt)))))
            val response = RetrofitClient.api.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "No response from Gemini API."
        } catch (e: Exception) {
            "Error querying AI: ${e.localizedMessage}\n\nPlease check your API key in Settings."
        }
    }
}
