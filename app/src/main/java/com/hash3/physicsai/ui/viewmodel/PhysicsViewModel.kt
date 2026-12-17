package com.hash3.physicsai.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hash3.physicsai.data.local.ConversationEntity
import com.hash3.physicsai.data.local.MessageEntity
import com.hash3.physicsai.data.local.PhysicsDatabase
import com.hash3.physicsai.data.local.TaskEntity
import com.hash3.physicsai.data.repository.PhysicsRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

private val Context.dataStore by preferencesDataStore(name = "settings")

class PhysicsViewModel(application: Application) : AndroidViewModel(application) {

    private val db = PhysicsDatabase.getDatabase(application)
    private val repository = PhysicsRepository(db.conversationDao(), db.messageDao(), db.taskDao())

    val conversations: StateFlow<List<ConversationEntity>> = repository.allConversations
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val tasks: StateFlow<List<TaskEntity>> = repository.allTasks
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _currentConversationId = MutableStateFlow<Long?>(null)
    val currentConversationId: StateFlow<Long?> = _currentConversationId

    val currentMessages: StateFlow<List<MessageEntity>> = _currentConversationId
        .flatMapLatest { id ->
            if (id != null) repository.getMessages(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _apiKey = MutableStateFlow("")
    val apiKey: StateFlow<String> = _apiKey

    init {
        viewModelScope.launch {
            getApplication<Application>().dataStore.data.collect { prefs ->
                val storedKey = prefs[API_KEY_PREF]
                if (storedKey.isNullOrBlank()) {
                    _apiKey.value = ""
                } else {
                    _apiKey.value = storedKey
                }
            }
        }
    }

    fun setApiKey(key: String) {
        _apiKey.value = key
        viewModelScope.launch {
            getApplication<Application>().dataStore.edit { prefs ->
                prefs[API_KEY_PREF] = key
            }
        }
    }

    fun selectConversation(id: Long?) {
        _currentConversationId.value = id
    }

    fun createNewChat(title: String = "New Physics Query", onCreated: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.createConversation(title)
            _currentConversationId.value = id
            onCreated(id)
        }
    }

    fun deleteConversation(id: Long) {
        viewModelScope.launch {
            repository.deleteConversation(id)
            if (_currentConversationId.value == id) {
                _currentConversationId.value = null
            }
        }
    }

    fun sendMessage(text: String) {
        val convId = _currentConversationId.value ?: return
        if (text.isBlank()) return

        viewModelScope.launch {
            repository.saveMessage(convId, "user", text)
            val aiReply = repository.askGemini(_apiKey.value, text)
            repository.saveMessage(convId, "model", aiReply)
        }
    }

    fun updateTaskStatus(taskId: Long, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.updateTaskStatus(taskId, isCompleted)
        }
    }

    companion object {
        private val API_KEY_PREF = stringPreferencesKey("gemini_api_key")
    }
}
