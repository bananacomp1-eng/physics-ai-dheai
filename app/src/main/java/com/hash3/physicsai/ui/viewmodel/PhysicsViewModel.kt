package com.hash3.physicsai.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hash3.physicsai.data.local.*
import com.hash3.physicsai.data.repository.PhysicsRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PhysicsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: PhysicsRepository

    init {
        val db = PhysicsDatabase.getDatabase(application)
        repository = PhysicsRepository(db, application)
    }

    val apiKey: StateFlow<String> = repository.apiKeyFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val chats: StateFlow<List<ChatEntity>> = repository.getAllChats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<TaskEntity>> = repository.getAllTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val generatedImages: StateFlow<List<GeneratedImageEntity>> = repository.getAllGeneratedImages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentChatId = MutableStateFlow<Long?>(null)
    val currentChatId: StateFlow<Long?> = _currentChatId.asStateFlow()

    val currentMessages: StateFlow<List<MessageEntity>> = _currentChatId
        .flatMapLatest { chatId ->
            if (chatId != null) {
                repository.getMessagesForChat(chatId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun saveApiKey(key: String) {
        viewModelScope.launch {
            repository.saveApiKey(key)
        }
    }

    fun selectChat(chatId: Long?) {
        _currentChatId.value = chatId
    }

    fun createNewChat(title: String, onCreated: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.createNewChat(title)
            _currentChatId.value = id
            onCreated(id)
        }
    }

    fun deleteChat(chatId: Long) {
        viewModelScope.launch {
            if (_currentChatId.value == chatId) {
                _currentChatId.value = null
            }
            repository.deleteChat(chatId)
        }
    }

    fun sendMessage(text: String, imageUrl: String? = null) {
        val chatId = _currentChatId.value ?: return
        val key = apiKey.value

        viewModelScope.launch {
            repository.addMessage(chatId, "user", text, imageUrl)

            if (key.isBlank()) {
                repository.addMessage(chatId, "ai", "Please configure your Gemini API Key in Settings to chat with AI.")
                return@launch
            }

            val prompt = if (imageUrl != null) "Analyze this physics image with prompt: $text" else text
            val aiResponse = repository.askGemini(key, prompt)
            repository.addMessage(chatId, "ai", aiResponse)
        }
    }

    // Tasks
    fun addTask(title: String, description: String, category: String) {
        viewModelScope.launch {
            repository.insertTask(TaskEntity(title = title, description = description, category = category))
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    fun updateTaskCompletion(taskId: Long, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.updateTaskCompletion(taskId, isCompleted)
        }
    }

    // Image Gen & Physics Simulation Art
    fun generateImage(prompt: String) {
        viewModelScope.launch {
            // Simulated AI image generation based on physics prompt with picsum seed
            val seed = prompt.hashCode().let { if (it < 0) -it else it } % 1000
            val url = "https://picsum.photos/seed/$seed/600/600"
            repository.insertGeneratedImage(GeneratedImageEntity(prompt = prompt, imageUrl = url))
        }
    }

    fun deleteGeneratedImage(image: GeneratedImageEntity) {
        viewModelScope.launch {
            repository.deleteGeneratedImage(image)
        }
    }
}
