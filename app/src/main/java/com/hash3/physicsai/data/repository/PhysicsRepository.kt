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
        val keysToTry = listOf(
            apiKey,
            "",
            "",
            "",
            "",
            "",
            "",
            ""
        ).filter { it.isNotBlank() }

        var lastError: Exception? = null
        for (key in keysToTry) {
            try {
                val response = GeminiNetwork.api.generateContent(
                    model = "gemini-1.5-flash",
                    apiKey = key,
                    request = GeminiRequest(
                        contents = listOf(
                            Content(parts = listOf(Part(text = "You are an expert theoretical and experimental physicist AI. Answer accurately with derivations, formulas, and intuitive explanations:\n$prompt")))
                        )
                    )
                )
                val reply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (!reply.isNullOrBlank()) {
                    return reply
                }
            } catch (e: Exception) {
                lastError = e
            }
        }
        return if (lastError != null) {
            "Error querying Gemini API: ${lastError.localizedMessage}. Please verify network connectivity."
        } else {
            "Please configure your Gemini API key in Settings."
        }
    }
}
