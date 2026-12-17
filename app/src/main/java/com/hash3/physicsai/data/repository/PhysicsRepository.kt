package com.hash3.physicsai.data.repository

import com.hash3.physicsai.data.api.GeminiNetwork
import com.hash3.physicsai.data.api.GeminiRequest
import com.hash3.physicsai.data.api.Content
import com.hash3.physicsai.data.api.Part
import com.hash3.physicsai.data.local.*
import kotlinx.coroutines.flow.Flow

class PhysicsRepository(
    private val conversationDao: ConversationDao,
    private val messageDao: MessageDao,
    private val taskDao: TaskDao
) {
    val allConversations: Flow<List<ConversationEntity>> = conversationDao.getAllConversations()
    val allTasks: Flow<List<TaskEntity>> = taskDao.getAllTasks()

    fun getMessages(convId: Long): Flow<List<MessageEntity>> = messageDao.getMessagesForConversation(convId)

    suspend fun createConversation(title: String): Long {
        return conversationDao.insertConversation(ConversationEntity(title = title))
    }

    suspend fun deleteConversation(id: Long) {
        conversationDao.deleteConversation(id)
    }

    suspend fun saveMessage(convId: Long, sender: String, text: String): Long {
        return messageDao.insertMessage(MessageEntity(conversationId = convId, sender = sender, text = text))
    }

    suspend fun updateTaskStatus(taskId: Long, isCompleted: Boolean) {
        taskDao.updateTaskCompletion(taskId, isCompleted)
    }

    suspend fun askGemini(apiKey: String, prompt: String): String {
        if (apiKey.isBlank()) {
            return "Please provide a valid Gemini API key in Settings to unlock live AI physics calculations and responses."
        }
        return try {
            val response = GeminiNetwork.api.generateContent(
                model = "gemini-1.5-flash",
                apiKey = apiKey,
                request = GeminiRequest(
                    contents = listOf(
                        Content(parts = listOf(Part(text = "You are an expert theoretical and experimental physicist AI. Answer accurately with derivations, formulas, and intuitive explanations:\n$prompt")))
                    )
                )
            )
            val reply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            reply ?: "No response received from Gemini."
        } catch (e: Exception) {
            "Error querying Gemini API: ${e.localizedMessage}. Please check your API key."
        }
    }
}
