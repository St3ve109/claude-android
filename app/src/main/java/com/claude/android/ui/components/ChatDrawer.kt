package com.claude.android.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.claude.android.R
import com.claude.android.data.local.DataStoreManager
import com.claude.android.data.model.Chat
import com.claude.android.data.repository.ChatRepository
import com.claude.android.ui.theme.*

@Composable
fun ChatDrawer(
    onClose: () -> Unit,
    onNewChat: () -> Unit,
    onChatPick: (Chat) -> Unit,
) {
    val c = LocalClaudeColors.current
    val context = LocalContext.current
    val dataStore = remember { DataStoreManager.get(context) }
    val sessions  by ChatRepository.sessions.collectAsState()
    val userEmail by dataStore.userEmailFlow.collectAsState(initial = null)
    val userName  by dataStore.userNameFlow.collectAsState(initial = null)

    val recentChats = if (sessions.isNotEmpty()) sessions.map { it.chat }
    else listOf(
        Chat("2", "Q3 roadmap synthesis", "14 interviews · themes", "1h"),
        Chat("3", "CSS grid vs flex", "Code · explanation", "Yest"),
        Chat("4", "Translation: clause 4.2", "Spanish + plain summary", "Mon"),
        Chat("5", "Reading list — DS rewrite", "8 articles, ranked", "Mon"),
        Chat("6", "Investor update — March", "Outline + first draft", "Mar 28"),
    )

    var query by remember { mutableStateOf("") }
    val displayName  = userName ?: userEmail?.substringBefore("@")?.replaceFirstChar { it.uppercase() } ?: "You"
    val displayEmail = userEmail ?: "Add your API key in Settings"
    val initials = displayName.split(" ").mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("")

    Box(modifier = Modifier.fillMaxSize()) {
        // Backdrop
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x5C141209))
                .clickable(onClick = onClose),
        )
        // Drawer panel
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.84f)
                .align(Alignment.CenterStart)
                .background(c.bg)
                .border(width = 1.dp, color = c.bg2, shape = RoundedCornerShape(0.dp)),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top: logo + close
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(start = 8.dp),
                    ) {
                        Image(
                            painter = painterResource(R.mipmap.ic_launcher_round),
                            contentDescription = null,
                            modifier = Modifier.size(30.dp).clip(RoundedCornerShape(8.dp)),
                        )
                        Text("Claude", fontFamily = InstrumentSerif, fontSize = 20.sp, color = c.ink)
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onClose) {
                        Icon(Icons.Outlined.Close, "Close", tint = c.ink2)
                    }
                }

                // New conversation button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(c.accentSoft)
                        .clickable(onClick = onNewChat)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Outlined.Add, "New", tint = c.accentInk, modifier = Modifier.size(18.dp))
                    Text("New conversation", style = MaterialTheme.typography.titleSmall, color = c.accentInk)
                }

                // Search
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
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
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = c.ink),
                        decorationBox = { inner ->
                            if (query.isEmpty()) Text("Search", color = c.muted)
                            inner()
                        },
                        singleLine = true,
                    )
                }

                // List
                LazyColumn(
                    modifier = Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 4.dp),
                ) {
                    item { DrawerSectionHeader("Recent") }
                    items(recentChats.filter { chat ->
                        query.isEmpty() || chat.title.contains(query, ignoreCase = true)
                    }) { chat ->
                        DrawerChatItem(chat, c = c) { onChatPick(chat) }
                    }
                }

                // Footer: user
                HorizontalDivider(color = c.bg2)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier.size(36.dp).clip(CircleShape).background(c.accent),
                        contentAlignment = Alignment.Center,
                    ) { Text(initials.ifEmpty { "?" }, fontFamily = InstrumentSerif, fontSize = 15.sp, color = Color.White) }
                    Column(Modifier.weight(1f)) {
                        Text(displayName, style = MaterialTheme.typography.titleSmall, color = c.ink, maxLines = 1)
                        Text(displayEmail, style = MaterialTheme.typography.labelSmall, color = c.muted, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerSectionHeader(text: String) {
    val c = LocalClaudeColors.current
    Text(
        text,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        style = MaterialTheme.typography.labelMedium,
        color = c.muted,
    )
}

@Composable
private fun DrawerChatItem(chat: Chat, c: ClaudeColors, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(c.accent.copy(alpha = 0.4f)))
        Column(Modifier.weight(1f)) {
            Text(chat.title, style = MaterialTheme.typography.titleSmall, color = c.ink, maxLines = 1)
            Text(chat.preview, style = MaterialTheme.typography.bodySmall, color = c.muted, maxLines = 1)
        }
    }
}
