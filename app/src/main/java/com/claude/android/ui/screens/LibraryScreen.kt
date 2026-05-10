package com.claude.android.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import com.claude.android.data.model.Chat
import com.claude.android.data.model.SampleData
import com.claude.android.data.repository.ChatRepository
import com.claude.android.ui.theme.*

@Composable
fun LibraryScreen(onOpenChat: (String?) -> Unit = {}) {
    val c = LocalClaudeColors.current
    val sessions by ChatRepository.sessions.collectAsState()
    val filters = listOf("All", "Pinned", "Writing", "Code", "Research", "Personal")
    var activeFilter by remember { mutableStateOf("All") }
    var query by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(c.bg)) {
        Spacer(Modifier.height(4.dp))

        // Search bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(100.dp))
                .background(c.surface)
                .border(1.dp, c.bg2, RoundedCornerShape(100.dp))
                .height(44.dp)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(Icons.Outlined.Search, "Search", tint = c.muted, modifier = Modifier.size(18.dp))
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.weight(1f),
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = c.ink),
                decorationBox = { inner ->
                    if (query.isEmpty()) Text("Search your conversations", color = c.muted)
                    inner()
                },
                singleLine = true,
            )
            if (query.isNotEmpty()) {
                IconButton(onClick = { query = "" }, modifier = Modifier.size(18.dp)) {
                    Icon(Icons.Outlined.Close, "Clear", tint = c.muted, modifier = Modifier.size(16.dp))
                }
            }
        }

        // Filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            filters.forEach { filter ->
                val active = filter == activeFilter
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(if (active) c.ink else Color.Transparent)
                        .border(1.dp, if (active) c.ink else c.bg2, RoundedCornerShape(100.dp))
                        .clickable { activeFilter = filter }
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                ) {
                    Text(
                        filter,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) c.bg else c.muted,
                    )
                }
            }
        }

        // Grouped list: real sessions first, then sample placeholders if empty
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            if (sessions.isNotEmpty()) {
                item {
                    Text(
                        "Recent",
                        modifier = Modifier.padding(start = 24.dp, top = 14.dp, bottom = 4.dp, end = 16.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = c.muted,
                    )
                }
                items(sessions.filter { s ->
                    query.isEmpty() || s.chat.title.contains(query, ignoreCase = true)
                }) { session ->
                    LibraryItem(
                        chat = session.chat,
                        onClick = { onOpenChat(session.chat.id) },
                    )
                }
            } else {
                SampleData.libraryGroups.forEach { (groupTitle, chats) ->
                    item {
                        Text(
                            groupTitle,
                            modifier = Modifier.padding(start = 24.dp, top = 14.dp, bottom = 4.dp, end = 16.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = c.muted,
                        )
                    }
                    chats.forEach { chat ->
                        item {
                            LibraryItem(chat = chat, onClick = { onOpenChat(null) })
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun LibraryItem(chat: Chat, onClick: () -> Unit) {
    val c = LocalClaudeColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(c.accent.copy(alpha = 0.9f)))
        Column(Modifier.weight(1f)) {
            Text(chat.title, style = MaterialTheme.typography.titleSmall, color = c.ink, maxLines = 1)
            Text(chat.preview, style = MaterialTheme.typography.bodySmall, color = c.muted, maxLines = 1)
        }
        Text(chat.timestamp, style = MaterialTheme.typography.labelSmall, color = c.muted2)
    }
}
