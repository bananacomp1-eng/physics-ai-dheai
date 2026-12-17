package com.hash3.physicsai.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.hash3.physicsai.data.api.Content
import com.hash3.physicsai.data.api.GeminiApiService
import com.hash3.physicsai.data.api.GeminiRequest
import com.hash3.physicsai.data.api.Part
import com.hash3.physicsai.data.local.ChatEntity
import com.hash3.physicsai.data.local.MessageEntity
import com.hash3.physicsai.data.local.PhysicsDatabase
import com.hash3.physicsai.data.local.TaskEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class PhysicsRepository(context: Context) {
    private val db = PhysicsDatabase.getDatabase(context)
    private val chatDao = db.chatDao()
    private val messageDao = db.messageDao()
    private val taskDao = db.taskDao()
    private val apiService = GeminiApiService.create()
    private val dataStore = context.dataStore

    companion object {
        private val API_KEY = stringPreferencesKey("api_key")
        private val MODEL_KEY = stringPreferencesKey("model_key")
    }

    val apiKeyFlow: Flow<String> = dataStore.data.map { it[API_KEY] ?: "" }
    val modelFlow: Flow<String> = dataStore.data.map { it[MODEL_KEY] ?: "gemini-1.5-flash" }

    suspend fun saveApiKey(key: String) {
        dataStore.edit { it[API_KEY] = key }
    }

    suspend fun saveModel(model: String) {
        dataStore.edit { it[MODEL_KEY] = model }
    }

    fun getAllChats(): Flow<List<ChatEntity>> = chatDao.getAllChats()
    suspend fun createChat(title: String): Long = chatDao.insertChat(ChatEntity(title = title))
    suspend fun deleteChat(chatId: Long) = chatDao.deleteChat(chatId)

    fun getMessages(chatId: Long): Flow<List<MessageEntity>> = messageDao.getMessagesForChat(chatId)
    suspend fun sendMessage(chatId: Long, sender: String, text: String): Long {
        return messageDao.insertMessage(MessageEntity(chatId = chatId, sender = sender, text = text))
    }

    fun getAllTasks(): Flow<List<TaskEntity>> = taskDao.getAllTasks()
    suspend fun insertTask(task: TaskEntity) = taskDao.insertTask(task)
    suspend fun updateTaskStatus(taskId: Long, status: String, progress: Float) = taskDao.updateTaskStatus(taskId, status, progress)

    suspend fun queryGemini(apiKey: String, model: String, prompt: String): String {
        return try {
            val req = GeminiRequest(listOf(Content(listOf(Part(prompt)))))
            val res = apiService.generateContent(model, apiKey, req)
            res.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "No response from AI."
        } catch (e: Exception) {
            "Error communicating with AI: ${e.localizedMessage}"
        }
    }
}
