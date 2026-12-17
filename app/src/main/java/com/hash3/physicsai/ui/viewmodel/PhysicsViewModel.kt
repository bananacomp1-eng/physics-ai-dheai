package com.hash3.physicsai.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hash3.physicsai.data.local.ChatEntity
import com.hash3.physicsai.data.local.MessageEntity
import com.hash3.physicsai.data.local.PhysicsDatabase
import com.hash3.physicsai.data.local.TaskEntity
import com.hash3.physicsai.data.repository.PhysicsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PhysicsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: PhysicsRepository
    val chats: StateFlow<List<ChatEntity>>
    val tasks: StateFlow<List<TaskEntity>>

    private val prefs = application.getSharedPreferences("physics_prefs", Context.MODE_PRIVATE)

    private val _apiKey = MutableStateFlow(prefs.getString("api_key", "") ?: "")
    val apiKey: StateFlow<String> = _apiKey.asStateFlow()

    private val _selectedChatId = MutableStateFlow<Long?>(null)
    val selectedChatId: StateFlow<Long?> = _selectedChatId.asStateFlow()

    private val _currentMessages = MutableStateFlow<List<MessageEntity>>(emptyList())
    val currentMessages: StateFlow<List<MessageEntity>> = _currentMessages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        val db = PhysicsDatabase.getDatabase(application)
        repository = PhysicsRepository(db.chatDao(), db.messageDao(), db.taskDao())
        chats = repository.allChats.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
        tasks = repository.allTasks.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    }

    fun setApiKey(key: String) {
        _apiKey.value = key
        prefs.edit().putString("api_key", key).apply()
    }

    fun selectChat(chatId: Long?) {
        _selectedChatId.value = chatId
        if (chatId != null) {
            viewModelScope.launch {
                repository.getMessagesForChat(chatId).collect { msgs ->
                    _currentMessages.value = msgs
                }
            }
        } else {
            _currentMessages.value = emptyList()
        }
    }

    fun createNewChat(title: String, onCreated: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.createChat(title)
            selectChat(id)
            onCreated(id)
        }
    }

    fun deleteChat(chat: ChatEntity) {
        viewModelScope.launch {
            if (_selectedChatId.value == chat.id) {
                selectChat(null)
            }
            repository.deleteChat(chat)
        }
    }

    fun sendMessage(prompt: String, imageUrl: String? = null) {
        val chatId = _selectedChatId.value ?: run {
            viewModelScope.launch {
                val newId = repository.createChat(prompt.take(30))
                selectChat(newId)
                sendPromptToChat(newId, prompt, imageUrl)
            }
            return
        }
        sendPromptToChat(chatId, prompt, imageUrl)
    }

    private fun sendPromptToChat(chatId: Long, prompt: String, imageUrl: String?) {
        viewModelScope.launch {
            _isLoading.value = true
            val response = if (_apiKey.value.isBlank()) {
                "[Demo Mode] Physics AI Response to: $prompt\n\n(Please set your Gemini API Key in Settings for live AI responses)."
            } else {
                repository.fetchAiResponse(_apiKey.value, prompt)
            }
            repository.addMessage(chatId, prompt, response, imageUrl)
            _isLoading.value = false
        }
    }

    fun addTask(title: String, description: String, dueDate: Long) {
        viewModelScope.launch {
            repository.addTask(title, description, dueDate)
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }
}
