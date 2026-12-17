package com.hash3.physicsai.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hash3.physicsai.data.local.ConversationEntity
import com.hash3.physicsai.data.local.MessageEntity
import com.hash3.physicsai.data.local.PhysicsDatabase
import com.hash3.physicsai.data.local.TaskEntity
import com.hash3.physicsai.data.repository.PhysicsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PhysicsViewModel(application: Application) : AndroidViewModel(application) {
    private val db = PhysicsDatabase.getDatabase(application)
    private val repository = PhysicsRepository(application, db.conversationDao(), db.messageDao(), db.taskDao())

    val apiKey: StateFlow<String> = repository.apiKeyFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")
    val model: StateFlow<String> = repository.modelFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "gemini-1.5-flash")

    val conversations: StateFlow<List<ConversationEntity>> = repository.allConversations.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val tasks: StateFlow<List<TaskEntity>> = repository.allTasks.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun saveApiKey(key: String) {
        viewModelScope.launch { repository.saveApiKey(key) }
    }

    fun saveModel(modelName: String) {
        viewModelScope.launch { repository.saveModel(modelName) }
    }

    suspend fun createConversation(title: String): Long {
        return repository.createConversation(title)
    }

    fun deleteConversation(id: Long) {
        viewModelScope.launch { repository.deleteConversation(id) }
    }

    fun getMessages(convId: Long): Flow<List<MessageEntity>> {
        return repository.getMessages(convId)
    }

    fun sendMessage(convId: Long, text: String, currentApiKey: String, currentModel: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.sendMessage(convId, text, currentApiKey, currentModel)
            onComplete()
        }
    }

    fun insertTask(title: String, description: String, category: String, dueDate: Long) {
        viewModelScope.launch {
            repository.insertTask(TaskEntity(title = title, description = description, category = category, dueDate = dueDate))
        }
    }

    fun updateTaskStatus(id: Long, isCompleted: Boolean) {
        viewModelScope.launch { repository.updateTaskStatus(id, isCompleted) }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch { repository.deleteTask(task) }
    }
}
