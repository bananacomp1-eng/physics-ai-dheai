package com.hash3.physicsai.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.hash3.physicsai.data.api.Content
import com.hash3.physicsai.data.api.GeminiApiService
import com.hash3.physicsai.data.api.GeminiRequest
import com.hash3.physicsai.data.api.Part
import com.hash3.physicsai.data.local.ConversationEntity
import com.hash3.physicsai.data.local.MessageEntity
import com.hash3.physicsai.data.local.PhysicsDatabase
import com.hash3.physicsai.data.local.TaskEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class PhysicsRepository(context: Context) {
    private val db = PhysicsDatabase.getDatabase(context)
    private val conversationDao = db.conversationDao()
    private val messageDao = db.messageDao()
    private val taskDao = db.taskDao()
    private val dataStore = context.dataStore

    companion object {
        private val API_KEY_PREF = stringPreferencesKey("gemini_api_key")
    }

    val apiKeyFlow: Flow<String?> = dataStore.data.map { preferences ->
        preferences[API_KEY_PREF]
    }

    suspend fun saveApiKey(key: String) {
        dataStore.edit { preferences ->
            preferences[API_KEY_PREF] = key
        }
    }

    fun getAllConversations() = conversationDao.getAllConversations()

    suspend fun createConversation(title: String): Long {
        return conversationDao.insertConversation(ConversationEntity(title = title))
    }

    suspend fun deleteConversation(id: Long) {
        conversationDao.deleteConversation(id)
    }

    fun getMessagesForConversation(convId: Long) = messageDao.getMessagesForConversation(convId)

    suspend fun addMessage(convId: Long, sender: String, text: String): Long {
        return messageDao.insertMessage(MessageEntity(conversationId = convId, sender = sender, text = text))
    }

    fun getAllTasks() = taskDao.getAllTasks()

    suspend fun addTask(title: String, description: String, category: String, dueDate: Long): Long {
        return taskDao.insertTask(TaskEntity(title = title, description = description, category = category, dueDate = dueDate))
    }

    suspend fun updateTaskStatus(id: Long, isCompleted: Boolean) {
        taskDao.updateTaskStatus(id, isCompleted)
    }

    suspend fun deleteTask(id: Long) {
        taskDao.deleteTask(id)
    }

    suspend fun queryGemini(apiKey: String, prompt: String): String {
        return try {
            val request = GeminiRequest(listOf(Content(listOf(Part(prompt)))))
            val response = GeminiApiService.api.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "No response generated."
        } catch (e: Exception) {
            "Error querying Physics AI: ${e.localizedMessage}"
        }
    }
}
