package com.hash3.physicsai.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.hash3.physicsai.data.api.GeminiApiService
import com.hash3.physicsai.data.api.GeminiRequest
import com.hash3.physicsai.data.local.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "settings")

class PhysicsRepository(
    private val context: Context,
    private val db: PhysicsDatabase,
    private val apiService: GeminiApiService
) {
    companion object {
        val API_KEY = stringPreferencesKey("api_key")
        val MODEL_NAME = stringPreferencesKey("model_name")
    }

    val apiKeyFlow: Flow<String> = context.dataStore.data.map { it[API_KEY] ?: "" }
    val modelNameFlow: Flow<String> = context.dataStore.data.map { it[MODEL_NAME] ?: "gemini-1.5-flash" }

    suspend fun saveApiKey(key: String) {
        context.dataStore.edit { it[API_KEY] = key }
    }

    suspend fun saveModelName(model: String) {
        context.dataStore.edit { it[MODEL_NAME] = model }
    }

    // Conversations & Messages
    fun getAllConversations(): Flow<List<ConversationEntity>> = db.conversationDao().getAllConversations()
    fun getMessages(convId: String): Flow<List<MessageEntity>> = db.messageDao().getMessagesForConversation(convId)

    suspend fun createConversation(id: String, title: String) {
        db.conversationDao().insertConversation(ConversationEntity(id, title, System.currentTimeMillis()))
    }

    suspend fun deleteConversation(id: String) {
        db.messageDao().deleteMessagesForConversation(id)
        db.conversationDao().deleteConversation(id)
    }

    suspend fun sendMessage(convId: String, userText: String, apiKey: String, model: String): String {
        val userMsg = MessageEntity(conversationId = convId, sender = "user", text = userText, timestamp = System.currentTimeMillis())
        db.messageDao().insertMessage(userMsg)

        val replyText = if (apiKey.isBlank()) {
            "Please configure your Gemini API Key in Settings to chat with Physics AI."
        } else {
            try {
                val req = GeminiRequest(
                    contents = listOf(
                        GeminiRequest.Content(
                            role = "user",
                            parts = listOf(GeminiRequest.Content.Part(text = userText))
                        )
                    )
                )
                val response = apiService.generateContent(model, apiKey, req)
                response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "No response from AI."
            } catch (e: Exception) {
                "Error connecting to AI: ${e.localizedMessage}"
            }
        }

        val modelMsg = MessageEntity(conversationId = convId, sender = "model", text = replyText, timestamp = System.currentTimeMillis())
        db.messageDao().insertMessage(modelMsg)
        return replyText
    }

    // Tasks
    fun getAllTasks(): Flow<List<TaskEntity>> = db.taskDao().getAllTasks()
    suspend fun insertTask(task: TaskEntity) = db.taskDao().insertTask(task)
    suspend fun deleteTask(id: Long) = db.taskDao().deleteTask(id)

    // Images
    fun getAllImages(): Flow<List<GeneratedImageEntity>> = db.imageDao().getAllImages()
    suspend fun insertImage(image: GeneratedImageEntity) = db.imageDao().insertImage(image)
    suspend fun deleteImage(id: Long) = db.imageDao().deleteImage(id)
}
