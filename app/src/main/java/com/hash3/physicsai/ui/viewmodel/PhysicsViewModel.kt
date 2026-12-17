package com.hash3.physicsai.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hash3.physicsai.data.local.ConversationEntity
import com.hash3.physicsai.data.local.MessageEntity
import com.hash3.physicsai.data.local.PhysicsTaskEntity
import com.hash3.physicsai.data.repository.PhysicsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.UUID

class PhysicsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PhysicsRepository(application)

    private val _conversations = MutableStateFlow<List<ConversationEntity>>(emptyList())
    val conversations: StateFlow<List<ConversationEntity>> = _conversations.asStateFlow()

    private val _currentConversationId = MutableStateFlow<String?>(null)
    val currentConversationId: StateFlow<String?> = _currentConversationId.asStateFlow()

    private val _messages = MutableStateFlow<List<MessageEntity>>(emptyList())
    val messages: StateFlow<List<MessageEntity>> = _messages.asStateFlow()

    private val _tasks = MutableStateFlow<List<PhysicsTaskEntity>>(emptyList())
    val tasks: StateFlow<List<PhysicsTaskEntity>> = _tasks.asStateFlow()

    private val _apiKey = MutableStateFlow("")
    val apiKey: StateFlow<String> = _apiKey.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _generatedImagePrompt = MutableStateFlow("")
    val generatedImagePrompt: StateFlow<String> = _generatedImagePrompt.asStateFlow()

    init {
        viewModelScope.launch {
            repository.conversations.collectLatest { list ->
                _conversations.value = list
                if (_currentConversationId.value == null && list.isNotEmpty()) {
                    selectConversation(list.first().id)
                }
            }
        }

        viewModelScope.launch {
            repository.tasks.collectLatest { list ->
                if (list.isEmpty()) {
                    seedDefaultTasks()
                } else {
                    _tasks.value = list
                }
            }
        }

        viewModelScope.launch {
            repository.apiKeyFlow.collectLatest { key ->
                _apiKey.value = key
            }
        }
    }

    private suspend fun seedDefaultTasks() {
        val defaults = listOf(
            PhysicsTaskEntity(
                title = "Quantum Harmonic Oscillator",
                description = "Calculate the zero-point energy and first excited state of an electron in a 1D harmonic trap.",
                category = "Quantum Mechanics",
                solved = true,
                solutionText = "Zero-point energy $E_0 = \\frac{1}{2}\\hbar\\omega$. First excited state $E_1 = \\frac{3}{2}\\hbar\\omega$."
            ),
            PhysicsTaskEntity(
                title = "Relativistic Time Dilation",
                description = "A spaceship travels at 0.8c. How much time passes on Earth when 1 year passes aboard the ship?",
                category = "Relativity",
                solved = false,
                solutionText = "Using $\\Delta t = \\frac{\\Delta t_0}{\\sqrt{1 - v^2/c^2}}$, $\\Delta t = 1 / \\sqrt{1 - 0.64} = 1 / 0.6 = 1.67$ years."
            ),
            PhysicsTaskEntity(
                title = "Electromagnetic Wave Propagation",
                description = "Determine the electric field amplitude for an EM wave with intensity $1380 \\text{ W/m}^2$.",
                category = "Electrodynamics",
                solved = false,
                solutionText = "$I = \\frac{1}{2} c \\varepsilon_0 E_0^2 \\implies E_0 = \\sqrt{\\frac{2I}{c \\varepsilon_0}} \\approx 1020 \\text{ V/m}."
            )
        )
        defaults.forEach { repository.insertTask(it) }
    }

    fun selectConversation(conversationId: String?) {
        _currentConversationId.value = conversationId
        viewModelScope.launch {
            if (conversationId != null) {
                repository.getMessages(conversationId).collectLatest { msgs ->
                    _messages.value = msgs
                }
            } else {
                _messages.value = emptyList()
            }
        }
    }

    fun createNewConversation(title: String = "New Physics Query"): String {
        val id = UUID.randomUUID().toString()
        viewModelScope.launch {
            repository.createConversation(id, title)
            selectConversation(id)
        }
        return id
    }

    fun deleteConversation(id: String) {
        viewModelScope.launch {
            repository.deleteConversation(id)
            if (_currentConversationId.value == id) {
                _currentConversationId.value = _conversations.value.firstOrNull { it.id != id }?.id
                selectConversation(_currentConversationId.value)
            }
        }
    }

    fun sendMessage(prompt: String) {
        viewModelScope.launch {
            var convId = _currentConversationId.value
            if (convId == null) {
                convId = createNewConversation(prompt.take(30))
            }
            _isLoading.value = true
            val response = repository.askGemini(_apiKey.value, prompt)
            repository.saveMessage(convId, prompt, response)
            _isLoading.value = false
        }
    }

    fun updateTaskSolved(taskId: Long, solved: Boolean) {
        viewModelScope.launch {
            repository.updateTaskSolved(taskId, solved)
        }
    }

    fun saveApiKey(key: String) {
        viewModelScope.launch {
            repository.saveApiKey(key)
        }
    }

    fun generatePhysicsDiagram(prompt: String) {
        _generatedImagePrompt.value = prompt
    }
}
