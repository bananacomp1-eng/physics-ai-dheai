package com.hash3.physicsai.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hash3.physicsai.data.api.GeminiApiService
import com.hash3.physicsai.data.local.ConversationEntity
import com.hash3.physicsai.data.local.GeneratedImageEntity
import com.hash3.physicsai.data.local.MessageEntity
import com.hash3.physicsai.data.local.PhysicsDatabase
import com.hash3.physicsai.data.local.TaskEntity
import com.hash3.physicsai.data.repository.PhysicsRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class PhysicsViewModel(application: Application) : AndroidViewModel(application) {
    private val database = PhysicsDatabase.getDatabase(application)
    private val apiService = GeminiApiService.create()
    private val repository = PhysicsRepository(application, database, apiService)

    val apiKey: StateFlow<String> = repository.apiKeyFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val modelName: StateFlow<String> = repository.modelNameFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "gemini-1.5-flash")

    val conversations: StateFlow<List<ConversationEntity>> = repository.getAllConversations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<TaskEntity>> = repository.getAllTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val images: StateFlow<List<GeneratedImageEntity>> = repository.getAllImages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentConversationId = MutableStateFlow<String?>(null)
    val currentConversationId: StateFlow<String?> = _currentConversationId

    val currentMessages: StateFlow<List<MessageEntity>> = _currentConversationId
        .flatMapLatest { id ->
            if (id != null) repository.getMessages(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun saveApiKey(key: String) {
        viewModelScope.launch { repository.saveApiKey(key) }
    }

    fun saveModelName(model: String) {
        viewModelScope.launch { repository.saveModelName(model) }
    }

    fun startNewConversation(title: String = "New Physics Chat"): String {
        val id = UUID.randomUUID().toString()
        viewModelScope.launch {
            repository.createConversation(id, title)
            _currentConversationId.value = id
        }
        return id
    }

    fun selectConversation(id: String) {
        _currentConversationId.value = id
    }

    fun deleteConversation(id: String) {
        viewModelScope.launch {
            repository.deleteConversation(id)
            if (_currentConversationId.value == id) {
                _currentConversationId.value = null
            }
        }
    }

    fun sendMessage(text: String) {
        val convId = _currentConversationId.value ?: startNewConversation(text.take(30))
        viewModelScope.launch {
            _isLoading.value = true
            repository.sendMessage(convId, text, apiKey.value, modelName.value)
            _isLoading.value = false
        }
    }

    fun addTask(title: String, description: String, dueDate: Long) {
        viewModelScope.launch {
            repository.insertTask(TaskEntity(title = title, description = description, isCompleted = false, dueDate = dueDate))
        }
    }

    fun deleteTask(id: Long) {
        viewModelScope.launch { repository.deleteTask(id) }
    }

    fun generateImage(prompt: String) {
        viewModelScope.launch {
            _isLoading.value = true
            // Simulate generation delay and create image from picsum
            kotlinx.coroutines.delay(2000)
            val seed = prompt.hashCode().let { if (it < 0) -it else it } % 1000
            val url = "https://picsum.photos/seed/$seed/600/600"
            repository.insertImage(GeneratedImageEntity(prompt = prompt, imageUrl = url, timestamp = System.currentTimeMillis()))
            _isLoading.value = false
        }
    }

    fun deleteImage(id: Long) {
        viewModelScope.launch { repository.deleteImage(id) }
    }
}
