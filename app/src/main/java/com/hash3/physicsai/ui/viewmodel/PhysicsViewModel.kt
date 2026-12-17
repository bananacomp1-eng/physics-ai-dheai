package com.hash3.physicsai.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hash3.physicsai.BuildConfig
import com.hash3.physicsai.data.local.*
import com.hash3.physicsai.data.repository.PhysicsRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PhysicsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PhysicsRepository(application)

    val chatSessions: StateFlow<List<ChatSessionEntity>> = repository.getAllSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<TaskEntity>> = repository.getAllTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val apiKey: StateFlow<String> = repository.apiKey
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val selectedModel: StateFlow<String> = repository.selectedModel
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "gemini-2.5-flash")

    private val _currentSessionId = MutableStateFlow<Long?>(null)
    val currentSessionId: StateFlow<Long?> = _currentSessionId.asStateFlow()

    val currentMessages: StateFlow<List<MessageEntity>> = _currentSessionId
        .flatMapLatest { sessionId ->
            if (sessionId != null) {
                repository.getMessagesForSession(sessionId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _generatedImageUrl = MutableStateFlow<String?>(null)
    val generatedImageUrl: StateFlow<String?> = _generatedImageUrl.asStateFlow()

    fun saveApiKey(key: String) {
        viewModelScope.launch {
            repository.saveApiKey(key)
        }
    }

    fun saveModel(model: String) {
        viewModelScope.launch {
            repository.saveModel(model)
        }
    }

    fun createNewChat(title: String = "New Physics Chat"): Long {
        var newId = 0L
        viewModelScope.launch {
            newId = repository.createSession(title)
            _currentSessionId.value = newId
        }
        return newId
    }

    fun selectSession(sessionId: Long) {
        _currentSessionId.value = sessionId
    }

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch {
            repository.deleteSession(sessionId)
            if (_currentSessionId.value == sessionId) {
                _currentSessionId.value = null
            }
        }
    }

    fun sendMessage(prompt: String) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            var sessionId = _currentSessionId.value
            if (sessionId == null) {
                // If title is default, use first few words of prompt
                val title = if (prompt.length > 25) prompt.substring(0, 25) + "..." else prompt
                sessionId = repository.createSession(title)
                _currentSessionId.value = sessionId
            }

            // Insert user message
            repository.insertMessage(sessionId, prompt, isUser = true)
            _isGenerating.value = true

            // Call Gemini API
            val key = apiKey.value.ifBlank { "" }
            val model = selectedModel.value
            val responseText = repository.generateGeminiResponse(key, model, prompt, currentMessages.value)

            repository.insertMessage(sessionId, responseText, isUser = false)
            _isGenerating.value = false
        }
    }

    fun generateImage(prompt: String) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            _isGenerating.value = true
            // Use Pollinations AI / Unsplash source as high fidelity physics/scientific image generator fallback or direct Gemini image prompt
            val encodedQuery = java.net.URLEncoder.encode("scientific physics illustration $prompt", "UTF-8")
            val imageUrl = "https://image.pollinations.ai/prompt/$encodedQuery?width=1024&height=1024&nologo=true"
            _generatedImageUrl.value = imageUrl
            _isGenerating.value = false
        }
    }

    fun addTask(title: String, description: String) {
        viewModelScope.launch {
            repository.insertTask(TaskEntity(title = title, description = description))
        }
    }

    fun toggleTaskCompletion(task: TaskEntity) {
        viewModelScope.launch {
            repository.updateTask(task.copy(isCompleted = !task.isCompleted))
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData()
            _currentSessionId.value = null
        }
    }
}
