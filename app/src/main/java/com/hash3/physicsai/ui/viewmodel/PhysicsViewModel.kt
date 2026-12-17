package com.hash3.physicsai.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hash3.physicsai.data.local.ConversationEntity
import com.hash3.physicsai.data.local.MessageEntity
import com.hash3.physicsai.data.local.PhysicsDatabase
import com.hash3.physicsai.data.local.PhysicsTaskEntity
import com.hash3.physicsai.data.repository.PhysicsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PhysicsViewModel(application: Application) : AndroidViewModel(application) {
    private val database = PhysicsDatabase.getDatabase(application)
    private val repository = PhysicsRepository(
        application,
        database.conversationDao(),
        database.messageDao(),
        database.physicsTaskDao()
    )

    val apiKey: StateFlow<String> = repository.apiKeyFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ""
    )

    val conversations: StateFlow<List<ConversationEntity>> = repository.conversations.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val tasks: StateFlow<List<PhysicsTaskEntity>> = repository.tasks.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _currentConversationId = MutableStateFlow<Long?>(null)
    val currentConversationId: StateFlow<Long?> = _currentConversationId.asStateFlow()

    private val _currentMessages = MutableStateFlow<List<MessageEntity>>(emptyList())
    val currentMessages: StateFlow<List<MessageEntity>> = _currentMessages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _selectedImageUri = MutableStateFlow<String?>(null)
    val selectedImageUri: StateFlow<String?> = _selectedImageUri.asStateFlow()

    fun saveApiKey(key: String) {
        viewModelScope.launch {
            repository.saveApiKey(key)
        }
    }

    fun selectConversation(convId: Long?) {
        _currentConversationId.value = convId
        if (convId != null) {
            viewModelScope.launch {
                repository.getMessagesForConversation(convId).collect { msgs ->
                    _currentMessages.value = msgs
                }
            }
        } else {
            _currentMessages.value = emptyList()
        }
    }

    fun createNewChat(initialMessage: String, callback: (Long) -> Unit) {
        viewModelScope.launch {
            val title = if (initialMessage.length > 25) initialMessage.take(25) + "..." else initialMessage
            val convId = repository.createConversation(title)
            _currentConversationId.value = convId
            repository.addMessage(convId, initialMessage, true)
            callback(convId)
            
            // Generate AI response
            _isLoading.value = true
            val currentKey = apiKey.value
            val response = repository.askGemini(currentKey, initialMessage)
            repository.addMessage(convId, response, false)
            _isLoading.value = false
        }
    }

    fun sendMessage(text: String) {
        val convId = _currentConversationId.value ?: return
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.addMessage(convId, text, true)
            _isLoading.value = true
            val currentKey = apiKey.value
            val response = repository.askGemini(currentKey, text)
            repository.addMessage(convId, response, false)
            _isLoading.value = false
        }
    }

    fun deleteConversation(id: Long) {
        viewModelScope.launch {
            if (_currentConversationId.value == id) {
                _currentConversationId.value = null
                _currentMessages.value = emptyList()
            }
            repository.deleteConversation(id)
        }
    }

    fun setSelectedImageUri(uri: String?) {
        _selectedImageUri.value = uri
    }

    fun insertTask(title: String, description: String, formula: String, solution: String) {
        viewModelScope.launch {
            repository.insertTask(
                PhysicsTaskEntity(
                    title = title,
                    description = description,
                    formulaUsed = formula,
                    solution = solution
                )
            )
        }
    }

    fun updateTaskCompletion(id: Long, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.updateTaskCompletion(id, isCompleted)
        }
    }

    fun deleteTask(id: Long) {
        viewModelScope.launch {
            repository.deleteTask(id)
        }
    }
}
