package com.claude.android.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.claude.android.data.api.AnthropicClient
import com.claude.android.data.api.ApiMessage
import com.claude.android.data.local.DataStoreManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val apiKey: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false,
)

class LoginViewModel(application: Application) : AndroidViewModel(application) {
    private val dataStore = DataStoreManager.get(application)
    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun onKeyChange(key: String) = _state.update { it.copy(apiKey = key, error = null) }

    fun saveUserProfile(email: String, name: String) {
        viewModelScope.launch {
            dataStore.saveUserEmail(email)
            dataStore.saveUserName(name)
        }
    }

    fun submit() {
        val key = _state.value.apiKey.trim()
        if (key.isBlank()) {
            _state.update { it.copy(error = "Please enter your Anthropic API key") }
            return
        }
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                var got = false
                AnthropicClient.stream(
                    apiKey = key,
                    messages = listOf(ApiMessage("user", "Hi")),
                    model = "claude-haiku-4-5-20251001",
                    systemPrompt = "Reply with just 'ok'.",
                ).collect { got = true }
                if (got) {
                    dataStore.saveApiKey(key)
                    _state.update { it.copy(isLoading = false, success = true) }
                } else {
                    _state.update { it.copy(isLoading = false, error = "No response. Please verify your API key.") }
                }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: "Authentication failed") }
            }
        }
    }
}
