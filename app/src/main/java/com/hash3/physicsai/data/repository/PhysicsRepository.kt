package com.hash3.physicsai.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.hash3.physicsai.data.api.GeminiApiService
import com.hash3.physicsai.data.api.GeminiRequest
import com.hash3.physicsai.data.api.Content
import com.hash3.physicsai.data.api.Part
import com.hash3.physicsai.data.local.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "settings")

class PhysicsRepository(private val db: PhysicsDatabase, private val context: Context) {
    private val apiService = GeminiApiService.create()

    private object PreferencesKeys {
        val API_KEY = stringPreferencesKey("api_key")
    }

    val apiKeyFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[PreferencesKeys.API_KEY] ?: ""
    }

    suspend fun saveApiKey(key: String) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.API_KEY] = key
        }
    }

    // Chats & Messages
    fun getAllChats(): Flow<List<ChatEntity>> = db.chatDao().getAllChats()
    fun getMessagesForChat(chatId: Long): Flow<List<MessageEntity>> = db.messageDao().getMessagesForChat(chatId)

    suspend fun createNewChat(title: String): Long {
        return db.chatDao().insertChat(ChatEntity(title = title))
    }

    suspend fun deleteChat(chatId: Long) {
        db.messageDao().deleteMessagesForChat(chatId)
        db.chatDao().deleteChat(chatId)
    }

    suspend fun addMessage(chatId: Long, sender: String, text: String, imageUrl: String? = null): Long {
        return db.messageDao().insertMessage(MessageEntity(chatId = chatId, sender = sender, text = text, imageUrl = imageUrl))
    }

    suspend fun askGemini(apiKey: String, prompt: String): String {
        return try {
            val request = GeminiRequest(contents = listOf(Content(parts = listOf(Part(text = prompt)))))
            val response = apiService.generateContent(apiKey = apiKey, request = request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "No response generated."
        } catch (e: Exception) {
            "Error communicating with Gemini AI: ${e.localizedMessage}"
        }
    }

    // Tasks
    fun getAllTasks(): Flow<List<TaskEntity>> = db.taskDao().getAllTasks()
    suspend fun insertTask(task: TaskEntity) = db.taskDao().insertTask(task)
    suspend fun deleteTask(task: TaskEntity) = db.taskDao().deleteTask(task)
    suspend fun updateTaskCompletion(taskId: Long, isCompleted: Boolean) = db.taskDao().updateTaskCompletion(taskId, isCompleted)

    // Generated Images
    fun getAllGeneratedImages(): Flow<List<GeneratedImageEntity>> = db.generatedImageDao().getAllImages()
    suspend fun insertGeneratedImage(image: GeneratedImageEntity) = db.generatedImageDao().insertImage(image)
    suspend fun deleteGeneratedImage(image: GeneratedImageEntity) = db.generatedImageDao().deleteImage(image)
}
