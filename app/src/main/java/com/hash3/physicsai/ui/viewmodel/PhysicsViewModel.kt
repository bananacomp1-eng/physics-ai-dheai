package com.hash3.physicsai.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hash3.physicsai.data.local.ChatEntity
import com.hash3.physicsai.data.local.MessageEntity
import com.hash3.physicsai.data.local.TaskEntity
import com.hash3.physicsai.data.repository.PhysicsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PhysicsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PhysicsRepository(application)

    val apiKey: StateFlow<String> = repository.apiKeyFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ""
    )

    fun saveApiKey(key: String) {
        viewModelScope.launch {
            repository.saveApiKey(key)
        }
    }

    val chats: StateFlow<List<ChatEntity>> = repository.allChats.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val tasks: StateFlow<List<TaskEntity>> = repository.allTasks.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun getMessages(chatId: Long): StateFlow<List<MessageEntity>> {
        return repository.getMessagesForChat(chatId).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    suspend fun createNewChat(title: String): Long {
        return repository.createChat(title)
    }

    fun deleteChat(chatId: Long) {
        viewModelScope.launch {
            repository.deleteChat(chatId)
        }
    }

    fun sendMessage(chatId: Long, text: String, currentHistory: List<MessageEntity>, currentApiKey: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.addMessage(chatId, "user", text)
            val reply = repository.askGemini(currentApiKey, text, currentHistory)
            repository.addMessage(chatId, "ai", reply)
            onComplete()
        }
    }

    fun addTask(title: String, description: String, category: String, dueDate: Long) {
        viewModelScope.launch {
            repository.addTask(title, description, category, dueDate)
        }
    }

    fun updateTaskStatus(taskId: Long, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.updateTaskStatus(taskId, isCompleted)
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
        }
    }
}
