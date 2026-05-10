package com.claude.android.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.claude.android.data.model.Project
import com.claude.android.data.model.ProjectIcon
import com.claude.android.data.repository.ProjectRepository
import com.claude.android.ui.theme.*

@Composable
fun ProjectsScreen(
    onBack: () -> Unit,
    onOpenProjectChat: (String) -> Unit,
) {
    val c = LocalClaudeColors.current
    val projects by ProjectRepository.projects.collectAsState()

    var showCreateDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf<Project?>(null) }
    var showEditDialog by remember { mutableStateOf<Project?>(null) }

    if (showCreateDialog) {
        ProjectDialog(
            title = "New project",
            initialName = "",
            initialPrompt = "",
            onDismiss = { showCreateDialog = false },
            onSave = { name, prompt ->
                if (name.isNotBlank()) ProjectRepository.create(name, prompt)
                showCreateDialog = false
            },
        )
    }

    showEditDialog?.let { project ->
        ProjectDialog(
            title = "Edit project",
            initialName = project.name,
            initialPrompt = project.systemPrompt,
            onDismiss = { showEditDialog = null },
            onSave = { name, prompt ->
                if (name.isNotBlank()) ProjectRepository.update(project.id, name, prompt)
                showEditDialog = null
            },
        )
    }

    showDeleteConfirm?.let { project ->
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = null },
            title = { Text("Delete \"${project.name}\"?") },
            text  = { Text("This will remove the project. Chats inside it won't be deleted.") },
            confirmButton = {
                TextButton(onClick = { ProjectRepository.delete(project.id); showDeleteConfirm = null }) {
                    Text("Delete", color = Color(0xFF8C2A12))
                }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = null }) { Text("Cancel") } },
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(c.bg)) {
        Row(
            modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, "Back", tint = c.ink2) }
            Text(
                "Projects",
                fontFamily = InstrumentSerif,
                fontSize = 30.sp,
                color = c.ink,
                modifier = Modifier.weight(1f).padding(start = 8.dp),
            )
            IconButton(onClick = { showCreateDialog = true }) {
                Icon(Icons.Outlined.Add, "New", tint = c.ink2)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(c.accentSoft)
                        .clickable { showCreateDialog = true }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(Icons.Outlined.Add, "New", tint = c.accentInk, modifier = Modifier.size(18.dp))
                    Text("New project", style = MaterialTheme.typography.titleSmall, color = c.accentInk)
                }
                Spacer(Modifier.height(8.dp))
                if (projects.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Outlined.Folder, null, tint = c.muted2, modifier = Modifier.size(40.dp))
                            Spacer(Modifier.height(12.dp))
                            Text("No projects yet", style = MaterialTheme.typography.titleSmall, color = c.muted)
                            Text("Tap + to create one", style = MaterialTheme.typography.bodySmall, color = c.muted2)
                        }
                    }
                }
            }

            items(projects, key = { it.id }) { project ->
                ProjectItem(
                    project = project,
                    onClick = {
                        ProjectRepository.incrementChatCount(project.id)
                        onOpenProjectChat(project.id)
                    },
                    onEdit   = { showEditDialog = project },
                    onDelete = { showDeleteConfirm = project },
                )
            }
        }
    }
}

@Composable
private fun ProjectItem(
    project: Project,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val c = LocalClaudeColors.current
    val icon = when (project.icon) {
        ProjectIcon.SPARKLE -> Icons.Outlined.AutoAwesome
        ProjectIcon.BOOK    -> Icons.Outlined.MenuBook
        ProjectIcon.EDIT    -> Icons.Outlined.Edit
        ProjectIcon.GRID    -> Icons.Outlined.GridView
    }
    var showMenu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(project.swatchColor)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, project.name, tint = c.ink, modifier = Modifier.size(18.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(project.name, style = MaterialTheme.typography.titleSmall, color = c.ink)
            val sub = buildString {
                append("${project.chatCount} chats")
                if (project.fileCount > 0) append(" · ${project.fileCount} files")
                if (project.systemPrompt.isNotBlank()) append(" · Custom prompt")
            }
            Text(sub, style = MaterialTheme.typography.bodySmall, color = c.muted)
        }

        Box {
            IconButton(onClick = { showMenu = true }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Outlined.MoreVert, null, tint = c.muted2, modifier = Modifier.size(16.dp))
            }
            DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                DropdownMenuItem(
                    text = { Text("Edit") },
                    leadingIcon = { Icon(Icons.Outlined.Edit, null) },
                    onClick = { showMenu = false; onEdit() },
                )
                DropdownMenuItem(
                    text = { Text("Delete", color = Color(0xFF8C2A12)) },
                    leadingIcon = { Icon(Icons.Outlined.Delete, null, tint = Color(0xFF8C2A12)) },
                    onClick = { showMenu = false; onDelete() },
                )
            }
        }
    }
}

@Composable
private fun ProjectDialog(
    title: String,
    initialName: String,
    initialPrompt: String,
    onDismiss: () -> Unit,
    onSave: (name: String, systemPrompt: String) -> Unit,
) {
    val c = LocalClaudeColors.current
    var name   by remember { mutableStateOf(initialName) }
    var prompt by remember { mutableStateOf(initialPrompt) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Name", style = MaterialTheme.typography.labelMedium, color = c.muted)
                    BasicTextField(
                        value = name,
                        onValueChange = { name = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(c.bg2)
                            .padding(12.dp),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = c.ink),
                        decorationBox = { inner ->
                            if (name.isEmpty()) Text("e.g. Q4 planning", color = c.muted, style = MaterialTheme.typography.bodyMedium)
                            inner()
                        },
                        singleLine = true,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("System prompt (optional)", style = MaterialTheme.typography.labelMedium, color = c.muted)
                    BasicTextField(
                        value = prompt,
                        onValueChange = { prompt = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(c.bg2)
                            .padding(12.dp),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = c.ink),
                        decorationBox = { inner ->
                            if (prompt.isEmpty()) Text("Context Claude should always know for this project…", color = c.muted, style = MaterialTheme.typography.bodySmall)
                            inner()
                        },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name.trim(), prompt.trim()) }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
