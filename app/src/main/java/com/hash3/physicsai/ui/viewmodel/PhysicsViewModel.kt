package com.hash3.physicsai.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hash3.physicsai.data.local.ConversationEntity
import com.hash3.physicsai.data.local.MessageEntity
import com.hash3.physicsai.data.local.TaskEntity
import com.hash3.physicsai.data.repository.PhysicsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PhysicsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PhysicsRepository(application)

    val apiKey: StateFlow<String?> = repository.apiKeyFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val conversations: StateFlow<List<ConversationEntity>> = repository.getAllConversations().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val tasks: StateFlow<List<TaskEntity>> = repository.getAllTasks().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun saveApiKey(key: String) {
        viewModelScope.launch {
            repository.saveApiKey(key)
        }
    }

    suspend fun createConversation(title: String): Long {
        return repository.createConversation(title)
    }

    fun deleteConversation(id: Long) {
        viewModelScope.launch {
            repository.deleteConversation(id)
        }
    }

    fun getMessages(convId: Long): StateFlow<List<MessageEntity>> {
        return repository.getMessagesForConversation(convId).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun sendMessage(convId: Long, text: String, currentKey: String?, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.addMessage(convId, "user", text)
            val responseText = if (!currentKey.isNullOrBlank()) {
                repository.queryGemini(currentKey, text)
            } else {
                "API key not set. Physics AI offline simulator: Analysing '$text' based on quantum mechanics and general relativity. All parameters nominal."
            }
            repository.addMessage(convId, "model", responseText)
            onComplete()
        }
    }

    fun addTask(title: String, description: String, category: String, dueDate: Long) {
        viewModelScope.launch {
            repository.addTask(title, description, category, dueDate)
        }
    }

    fun updateTaskStatus(id: Long, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.updateTaskStatus(id, isCompleted)
        }
    }

    fun deleteTask(id: Long) {
        viewModelScope.launch {
            repository.deleteTask(id)
        }
    }
}
