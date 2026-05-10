package com.claude.android.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.claude.android.data.model.Message
import com.claude.android.data.model.Role
import com.claude.android.data.model.SampleData
import com.claude.android.ui.components.Composer
import com.claude.android.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ChatScreen(onBack: () -> Unit) {
    val c = LocalClaudeColors.current
    var inputText by remember { mutableStateOf("") }
    var messages by remember { mutableStateOf(SampleData.chatMessages) }
    var isStreaming by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    Column(
        modifier = Modifier.fillMaxSize().background(c.bg),
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Outlined.ArrowBack, "Back", tint = c.ink2)
            }
            Text(
                "Launch announcement copy",
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                style = MaterialTheme.typography.titleMedium,
                color = c.ink,
                maxLines = 1,
            )
            IconButton(onClick = {}) {
                Icon(Icons.Outlined.MoreVert, "More", tint = c.ink2)
            }
        }
        HorizontalDivider(color = c.bg2, thickness = 1.dp)

        // Messages
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            items(messages) { msg ->
                ChatBubble(msg)
            }
            if (isStreaming) {
                item { TypingIndicator() }
            }
        }

        // Composer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        listOf(Color.Transparent, c.bg)
                    )
                ),
        ) {
            Composer(
                value = inputText,
                onValueChange = { inputText = it },
                onSend = {
                    val userMsg = Message(
                        id = (messages.size + 1).toString(),
                        role = Role.USER,
                        content = inputText,
                    )
                    messages = messages + userMsg
                    inputText = ""
                    isStreaming = true
                    scope.launch {
                        delay(1200)
                        messages = messages + Message(
                            id = (messages.size + 1).toString(),
                            role = Role.ASSISTANT,
                            content = "That's a great follow-up. Let me think through this carefully and give you the best possible answer for your specific context.",
                        )
                        isStreaming = false
                    }
                },
                placeholder = "Reply to Claude…",
            )
        }
    }
}

@Composable
private fun ChatBubble(message: Message) {
    val c = LocalClaudeColors.current
    val isUser = message.role == Role.USER

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top,
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(c.accent),
                contentAlignment = Alignment.Center,
            ) {
                Text("✦", color = Color.White, fontSize = 12.sp)
            }
            Spacer(Modifier.width(10.dp))
        }
        Column(modifier = if (isUser) Modifier else Modifier.weight(1f)) {
            Box(
                modifier = if (isUser)
                    Modifier
                        .clip(RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp))
                        .background(c.ink)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                else
                    Modifier.padding(top = 4.dp),
            ) {
                // Parse basic markdown for assistant
                if (isUser) {
                    Text(message.content, color = c.bg, fontSize = 15.sp, lineHeight = 22.sp)
                } else {
                    AssistantContent(message.content)
                }
            }
            if (!isUser) {
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    listOf(Icons.Outlined.ContentCopy, Icons.Outlined.Refresh, Icons.Outlined.ThumbUp, Icons.Outlined.ThumbDown).forEach { icon ->
                        IconButton(onClick = {}, modifier = Modifier.size(30.dp)) {
                            Icon(icon, null, tint = c.muted, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AssistantContent(text: String) {
    val c = LocalClaudeColors.current
    val lines = text.split("\n")
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        lines.forEach { line ->
            when {
                line.startsWith("**") && line.endsWith("**") -> {
                    val bold = line.removeSurrounding("**")
                    Text(bold, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = c.ink, lineHeight = 23.sp)
                }
                line.startsWith("• ") -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("•", color = c.muted, fontSize = 15.sp)
                        Text(line.removePrefix("• "), fontSize = 15.sp, color = c.ink, lineHeight = 23.sp)
                    }
                }
                line.isNotEmpty() -> {
                    // Handle **bold** inline
                    val parts = line.split("**")
                    if (parts.size > 1) {
                        Text(
                            buildAnnotatedString {
                                parts.forEachIndexed { i, part ->
                                    if (i % 2 == 0) append(part)
                                    else withStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.SemiBold)) { append(part) }
                                }
                            },
                            fontSize = 15.sp, color = c.ink, lineHeight = 23.sp,
                        )
                    } else {
                        Text(line, fontSize = 15.sp, color = c.ink, lineHeight = 23.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun TypingIndicator() {
    val c = LocalClaudeColors.current
    val infinite = rememberInfiniteTransition(label = "typing")
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.size(28.dp).clip(CircleShape).background(c.accent), contentAlignment = Alignment.Center) {
            Text("✦", color = Color.White, fontSize = 12.sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            (0..2).forEach { i ->
                val offset by infinite.animateFloat(
                    0f, -4f,
                    infiniteRepeatable(tween(600, delayMillis = i * 150, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                    label = "dot$i",
                )
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .offset(y = offset.dp)
                        .clip(CircleShape)
                        .background(c.muted),
                )
            }
        }
    }
}
