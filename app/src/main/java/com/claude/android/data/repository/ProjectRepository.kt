package com.claude.android.data.repository

import com.claude.android.data.model.Project
import com.claude.android.data.model.ProjectIcon
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

object ProjectRepository {
    private val _projects = MutableStateFlow<List<Project>>(emptyList())
    val projects: StateFlow<List<Project>> = _projects.asStateFlow()

    private val swatches = listOf(0xFFEFD9CDL, 0xFFDCE2D2L, 0xFFE8DDC9L, 0xFFDDD7CCL, 0xFFD4DEEFL, 0xFFE8D4EFL)
    private val icons = ProjectIcon.entries

    fun create(name: String, systemPrompt: String = ""): Project {
        val project = Project(
            id           = UUID.randomUUID().toString(),
            name         = name,
            chatCount    = 0,
            fileCount    = 0,
            swatchColor  = swatches[_projects.value.size % swatches.size],
            icon         = icons[_projects.value.size % icons.size],
            systemPrompt = systemPrompt,
        )
        _projects.value = listOf(project) + _projects.value
        return project
    }

    fun delete(id: String) {
        _projects.value = _projects.value.filter { it.id != id }
    }

    fun update(id: String, name: String, systemPrompt: String) {
        _projects.value = _projects.value.map { p ->
            if (p.id == id) p.copy(name = name, systemPrompt = systemPrompt) else p
        }
    }

    fun incrementChatCount(id: String) {
        _projects.value = _projects.value.map { p ->
            if (p.id == id) p.copy(chatCount = p.chatCount + 1) else p
        }
    }
}
