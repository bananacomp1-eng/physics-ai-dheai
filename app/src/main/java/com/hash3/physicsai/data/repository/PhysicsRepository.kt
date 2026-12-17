package com.hash3.physicsai.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.hash3.physicsai.data.api.Content
import com.hash3.physicsai.data.api.GeminiClient
import com.hash3.physicsai.data.api.GeminiRequest
import com.hash3.physicsai.data.api.Part
import com.hash3.physicsai.data.local.ConversationDao
import com.hash3.physicsai.data.local.ConversationEntity
import com.hash3.physicsai.data.local.MessageDao
import com.hash3.physicsai.data.local.MessageEntity
import com.hash3.physicsai.data.local.TaskDao
import com.hash3.physicsai.data.local.TaskEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class PhysicsRepository(
    private val context: Context,
    private val conversationDao: ConversationDao,
    private val messageDao: MessageDao,
    private val taskDao: TaskDao
) {
    companion object {
        private val API_KEY = stringPreferencesKey("gemini_api_key")
        private val MODEL_NAME = stringPreferencesKey("gemini_model")
    }

    val apiKeyFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[API_KEY] ?: ""
    }

    val modelFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[MODEL_NAME] ?: "gemini-1.5-flash"
    }

    suspend fun saveApiKey(key: String) {
        context.dataStore.edit { prefs -> prefs[API_KEY] = key }
    }

    suspend fun saveModel(model: String) {
        context.dataStore.edit { prefs -> prefs[MODEL_NAME] = model }
    }

    val allConversations: Flow<List<ConversationEntity>> = conversationDao.getAllConversations()

    fun getMessages(convId: Long): Flow<List<MessageEntity>> = messageDao.getMessagesForConversation(convId)

    suspend fun createConversation(title: String): Long {
        return conversationDao.insertConversation(ConversationEntity(title = title))
    }

    suspend fun deleteConversation(id: Long) {
        messageDao.deleteMessagesForConversation(id)
        conversationDao.deleteConversation(id)
    }

    suspend fun sendMessage(convId: Long, userText: String, apiKey: String, model: String): String {
        messageDao.insertMessage(MessageEntity(conversationId = convId, sender = "user", text = userText))

        val replyText = try {
            if (apiKey.isBlank()) {
                "Please configure your Gemini API Key in Settings to receive real AI responses. Here is a simulated response regarding physics: $userText is a fascinating phenomenon governed by quantum mechanics and relativity!"
            } else {
                val request = GeminiRequest(listOf(Content(listOf(Part(userText)))))
                val response = GeminiClient.api.generateContent(model, apiKey, request)
                response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "No response generated."
            }
        } catch (e: Exception) {
            "Error connecting to AI: ${e.localizedMessage}. Please check your API key and connection."
        }

        messageDao.insertMessage(MessageEntity(conversationId = convId, sender = "ai", text = replyText))
        return replyText
    }

    val allTasks: Flow<List<TaskEntity>> = taskDao.getAllTasks()

    suspend fun insertTask(task: TaskEntity) = taskDao.insertTask(task)

    suspend fun updateTaskStatus(id: Long, isCompleted: Boolean) = taskDao.updateTaskStatus(id, isCompleted)

    suspend fun deleteTask(task: TaskEntity) = taskDao.deleteTask(task)
}
