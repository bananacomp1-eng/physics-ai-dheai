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

    val apiKey: StateFlow<String> = repository.apiKeyFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")
    val model: StateFlow<String> = repository.modelFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "gemini-1.5-flash")

    val chats: StateFlow<List<ChatEntity>> = repository.getAllChats().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val tasks: StateFlow<List<TaskEntity>> = repository.getAllTasks().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun saveApiKey(key: String) {
        viewModelScope.launch { repository.saveApiKey(key) }
    }

    fun saveModel(m: String) {
        viewModelScope.launch { repository.saveModel(m) }
    }

    fun createChat(title: String, onCreated: (Long) -> Unit) {
        viewModelScope.launch {
            val id = repository.createChat(title)
            onCreated(id)
        }
    }

    fun deleteChat(chatId: Long) {
        viewModelScope.launch { repository.deleteChat(chatId) }
    }

    fun getMessages(chatId: Long): StateFlow<List<MessageEntity>> {
        return repository.getMessages(chatId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun sendMessage(chatId: Long, text: String, currentKey: String, currentModel: String) {
        viewModelScope.launch {
            repository.sendMessage(chatId, "user", text)
            val aiResponse = if (currentKey.isBlank()) {
                "Please configure your Gemini API key in Settings to get real AI physics responses."
            } else {
                repository.queryGemini(currentKey, currentModel, text)
            }
            repository.sendMessage(chatId, "ai", aiResponse)
        }
    }

    fun addTask(title: String, desc: String) {
        viewModelScope.launch {
            repository.insertTask(TaskEntity(title = title, description = desc, status = "In Progress", progress = 0.5f))
        }
    }

    fun updateTask(id: Long, status: String, progress: Float) {
        viewModelScope.launch {
            repository.updateTaskStatus(id, status, progress)
        }
    }
}
