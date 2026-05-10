package com.claude.android.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.claude.android.data.api.AnthropicClient
import com.claude.android.data.api.ApiMessage
import com.claude.android.data.local.DataStoreManager
import com.claude.android.data.model.Message
import com.claude.android.data.model.Role
import com.claude.android.data.repository.ChatRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class ChatUiState(
    val messages: List<Message> = emptyList(),
    val isStreaming: Boolean = false,
    val error: String? = null,
    val title: String = "New conversation",
    val chatId: String = "",
)

class ChatViewModel(application: Application) : AndroidViewModel(application) {
    private val dataStore = DataStoreManager.get(application)
    private val _state = MutableStateFlow(ChatUiState())
    val state: StateFlow<ChatUiState> = _state.asStateFlow()
    private var streamJob: Job? = null

    fun init(chatId: String? = null) {
        val id = chatId ?: ChatRepository.createSession()
        val existing = ChatRepository.getSession(id)
        _state.value = ChatUiState(
            chatId = id,
            messages = existing?.messages ?: emptyList(),
            title = existing?.chat?.title ?: "New conversation",
        )
    }

    fun sendMessage(content: String) {
        val id = _state.value.chatId
        val userMsg = Message(UUID.randomUUID().toString(), Role.USER, content)
        val updated = _state.value.messages + userMsg
        _state.update { it.copy(messages = updated, isStreaming = true, error = null) }

        streamJob?.cancel()
        streamJob = viewModelScope.launch {
            val apiKey = dataStore.apiKeyFlow.first() ?: run {
                _state.update { it.copy(isStreaming = false, error = "No API key. Go to Settings → Sign out.") }
                return@launch
            }
            val model = dataStore.modelFlow.first()

            val apiMessages = _state.value.messages.map {
                ApiMessage(if (it.role == Role.USER) "user" else "assistant", it.content)
            }

            val assistantId = UUID.randomUUID().toString()
            val assistantMsg = Message(assistantId, Role.ASSISTANT, "", isStreaming = true)
            _state.update { it.copy(messages = it.messages + assistantMsg) }

            var accumulated = ""
            try {
                AnthropicClient.stream(apiKey, apiMessages, model).collect { chunk ->
                    accumulated += chunk
                    _state.update { s ->
                        s.copy(messages = s.messages.map { m ->
                            if (m.id == assistantId) m.copy(content = accumulated) else m
                        })
                    }
                }
                val finalMessages = _state.value.messages.map { m ->
                    if (m.id == assistantId) m.copy(isStreaming = false) else m
                }
                val newTitle = if (_state.value.title == "New conversation") {
                    userMsg.content.take(42).trimEnd()
                        .let { if (userMsg.content.length > 42) "$it…" else it }
                } else _state.value.title
                _state.update { it.copy(messages = finalMessages, isStreaming = false, title = newTitle) }
                ChatRepository.updateSession(id, finalMessages)
            } catch (e: Exception) {
                val errMessages = _state.value.messages.map { m ->
                    if (m.id == assistantId) m.copy(content = "⚠ ${e.message}", isStreaming = false) else m
                }
                _state.update { it.copy(messages = errMessages, isStreaming = false, error = e.message) }
                ChatRepository.updateSession(id, errMessages)
            }
        }
    }

    fun stopStreaming() { streamJob?.cancel() }
    fun clearError()   { _state.update { it.copy(error = null) } }
}
