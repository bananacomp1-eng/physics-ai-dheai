package com.hash3.physicsai.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.hash3.physicsai.data.api.Content
import com.hash3.physicsai.data.api.GeminiApiService
import com.hash3.physicsai.data.api.GeminiRequest
import com.hash3.physicsai.data.api.Part
import com.hash3.physicsai.data.local.ConversationDao
import com.hash3.physicsai.data.local.ConversationEntity
import com.hash3.physicsai.data.local.MessageDao
import com.hash3.physicsai.data.local.MessageEntity
import com.hash3.physicsai.data.local.PhysicsTaskDao
import com.hash3.physicsai.data.local.PhysicsTaskEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

val Context.dataStore by preferencesDataStore(name = "settings")

class PhysicsRepository(
    private val context: Context,
    private val conversationDao: ConversationDao,
    private val messageDao: MessageDao,
    private val physicsTaskDao: PhysicsTaskDao
) {
    companion object {
        private val API_KEY_PREF = stringPreferencesKey("gemini_api_key")
        private const val BASE_URL = "https://generativelanguage.googleapis.com/"
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    private val apiService: GeminiApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(GeminiApiService::class.java)

    val apiKeyFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[API_KEY_PREF] ?: ""
    }

    suspend fun saveApiKey(key: String) {
        context.dataStore.edit { prefs ->
            prefs[API_KEY_PREF] = key
        }
    }

    val conversations: Flow<List<ConversationEntity>> = conversationDao.getAllConversations()
    val tasks: Flow<List<PhysicsTaskEntity>> = physicsTaskDao.getAllTasks()

    fun getMessagesForConversation(convId: Long): Flow<List<MessageEntity>> {
        return messageDao.getMessagesForConversation(convId)
    }

    suspend fun createConversation(title: String): Long {
        return conversationDao.insertConversation(ConversationEntity(title = title))
    }

    suspend fun deleteConversation(id: Long) {
        messageDao.deleteMessagesForConversation(id)
        conversationDao.deleteConversation(id)
    }

    suspend fun addMessage(convId: Long, text: String, isUser: Boolean): Long {
        return messageDao.insertMessage(MessageEntity(conversationId = convId, text = text, isUser = isUser))
    }

    suspend fun insertTask(task: PhysicsTaskEntity): Long {
        return physicsTaskDao.insertTask(task)
    }

    suspend fun updateTaskCompletion(id: Long, isCompleted: Boolean) {
        physicsTaskDao.updateTaskCompletion(id, isCompleted)
    }

    suspend fun deleteTask(id: Long) {
        physicsTaskDao.deleteTask(id)
    }

    suspend fun askGemini(apiKey: String, prompt: String): String {
        if (apiKey.isBlank()) {
            return "Please configure your Gemini API key in Settings to chat with Physics AI."
        }
        val systemPrompt = "You are Physics AI, an expert theoretical and experimental physicist. Answer clearly with formulas, step-by-step reasoning, and units."
        val fullPrompt = "$systemPrompt\n\nUser Question: $prompt"
        val request = GeminiRequest(
            contents = listOf(
                Content(parts = listOf(Part(text = fullPrompt)))
            )
        )
        try {
            val response = apiService.generateContent(apiKey, request)
            if (response.isSuccessful) {
                val body = response.body()
                val candidateText = body?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                return candidateText ?: "No response generated from Physics AI."
            } else {
                return "Error: ${response.code()} ${response.message()}"
            }
        } catch (e: Exception) {
            return "Network Error: ${e.localizedMessage ?: "Unknown error"}"
        }
    }
}
