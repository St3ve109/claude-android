package com.claude.android.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.claude.android.data.api.AnthropicClient
import com.claude.android.data.api.ApiMessage
import com.claude.android.data.local.DataStoreManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DesignVersion(val label: String, val html: String)

data class DesignUiState(
    val currentHtml: String? = null,
    val versions: List<DesignVersion> = emptyList(),
    val isGenerating: Boolean = false,
    val error: String? = null,
    val activeTab: String = "Preview",
    val prompt: String = "",
)

private val DESIGN_SYSTEM = """
You are Claude Design, a UI generation assistant. When given a design request, respond with ONLY a
complete, self-contained HTML document using embedded CSS. Do not include markdown, code blocks, or
any explanatory text — output only the raw HTML. Requirements:
- Use a clean, modern aesthetic with tasteful colors and whitespace
- Include embedded <style> with responsive CSS (flexbox/grid)
- Make it visually polished: proper typography, spacing, and hierarchy
- Use system fonts or Google Fonts via <link> if needed
- Include subtle hover states and micro-interactions where appropriate
""".trimIndent()

class DesignViewModel(application: Application) : AndroidViewModel(application) {
    private val dataStore = DataStoreManager.get(application)
    private val _state = MutableStateFlow(DesignUiState())
    val state: StateFlow<DesignUiState> = _state.asStateFlow()
    private var genJob: Job? = null

    fun onPromptChange(p: String) = _state.update { it.copy(prompt = p) }
    fun onTabChange(tab: String)  = _state.update { it.copy(activeTab = tab) }
    fun clearError()              = _state.update { it.copy(error = null) }

    fun generate(userPrompt: String = _state.value.prompt) {
        if (userPrompt.isBlank()) return
        _state.update { it.copy(isGenerating = true, error = null, prompt = "") }

        genJob?.cancel()
        genJob = viewModelScope.launch {
            val apiKey = dataStore.apiKeyFlow.first() ?: run {
                _state.update { it.copy(isGenerating = false, error = "No API key. Go to Settings.") }
                return@launch
            }

            val messages = buildList {
                _state.value.currentHtml?.let { prev ->
                    add(ApiMessage("user", "Here is the current design:\n$prev\nNow: $userPrompt"))
                } ?: add(ApiMessage("user", userPrompt))
            }

            var html = ""
            try {
                AnthropicClient.stream(
                    apiKey = apiKey,
                    messages = messages,
                    model = "claude-opus-4-7",
                    systemPrompt = DESIGN_SYSTEM,
                ).collect { chunk -> html += chunk }

                val versionCount = _state.value.versions.size + 1
                val label = "v$versionCount — $userPrompt".take(50)
                val newVersion = DesignVersion(label, html)
                _state.update {
                    it.copy(
                        isGenerating = false,
                        currentHtml = html,
                        versions = listOf(newVersion) + it.versions,
                        activeTab = "Preview",
                    )
                }
            } catch (e: Exception) {
                _state.update { it.copy(isGenerating = false, error = e.message) }
            }
        }
    }

    fun restoreVersion(version: DesignVersion) {
        _state.update { it.copy(currentHtml = version.html, activeTab = "Preview") }
    }
}
