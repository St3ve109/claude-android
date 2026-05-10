package com.claude.android.data.repository

import com.claude.android.data.model.Chat
import com.claude.android.data.model.Message
import com.claude.android.data.model.Role
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

data class ChatSession(
    val chat: Chat,
    val messages: List<Message> = emptyList(),
)

object ChatRepository {
    private val _sessions = MutableStateFlow<List<ChatSession>>(emptyList())
    val sessions: StateFlow<List<ChatSession>> = _sessions.asStateFlow()

    fun createSession(): String {
        val id = UUID.randomUUID().toString()
        val chat = Chat(id = id, title = "New conversation", preview = "", timestamp = "now")
        _sessions.value = listOf(ChatSession(chat)) + _sessions.value
        return id
    }

    fun getSession(id: String) = _sessions.value.firstOrNull { it.chat.id == id }

    fun updateSession(id: String, messages: List<Message>) {
        _sessions.value = _sessions.value.map { s ->
            if (s.chat.id != id) s
            else {
                val title = messages.firstOrNull { it.role == Role.USER }
                    ?.content?.take(42)?.trimEnd()
                    ?.let { if (messages.first { it.role == Role.USER }.content.length > 42) "$it…" else it }
                    ?: s.chat.title
                val preview = messages.lastOrNull { it.role == Role.ASSISTANT }
                    ?.content?.take(60) ?: ""
                s.copy(
                    chat = s.chat.copy(title = title, preview = preview, timestamp = "now"),
                    messages = messages,
                )
            }
        }
    }

    fun deleteSession(id: String) {
        _sessions.value = _sessions.value.filterNot { it.chat.id == id }
    }
}
