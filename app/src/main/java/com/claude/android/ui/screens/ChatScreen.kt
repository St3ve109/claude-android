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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.claude.android.R
import com.claude.android.data.model.Message
import com.claude.android.data.model.Role
import com.claude.android.ui.components.Composer
import com.claude.android.ui.theme.*
import com.claude.android.ui.viewmodel.ChatViewModel

@Composable
fun ChatScreen(chatId: String? = null, onBack: () -> Unit) {
    val vm: ChatViewModel = viewModel(key = chatId ?: "new_chat")
    val state by vm.state.collectAsState()
    val listState = rememberLazyListState()
    var inputText by remember { mutableStateOf("") }

    LaunchedEffect(chatId) { vm.init(chatId) }

    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) listState.animateScrollToItem(state.messages.size - 1)
    }

    val c = LocalClaudeColors.current

    Column(modifier = Modifier.fillMaxSize().background(c.bg)) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Outlined.ArrowBack, "Back", tint = c.ink2)
            }
            Text(
                state.title,
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                style = MaterialTheme.typography.titleMedium,
                color = c.ink,
                maxLines = 1,
            )
            if (state.isStreaming) {
                IconButton(onClick = vm::stopStreaming) {
                    Icon(Icons.Outlined.Stop, "Stop", tint = c.accent)
                }
            } else {
                IconButton(onClick = {}) {
                    Icon(Icons.Outlined.MoreVert, "More", tint = c.ink2)
                }
            }
        }
        HorizontalDivider(color = c.bg2, thickness = 1.dp)

        // Error banner
        AnimatedVisibility(visible = state.error != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFF3CD))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    state.error ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF856404),
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = vm::clearError, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Outlined.Close, "Dismiss", tint = Color(0xFF856404), modifier = Modifier.size(16.dp))
                }
            }
        }

        // Empty state
        if (state.messages.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Image(
                        painter = painterResource(R.mipmap.ic_launcher_round),
                        contentDescription = null,
                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(20.dp)),
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text("How can I help?", fontFamily = InstrumentSerif, fontSize = 22.sp, color = c.ink)
                        Text("Start a conversation with Claude.", style = MaterialTheme.typography.bodySmall, color = c.muted)
                    }
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                items(state.messages, key = { it.id }) { msg ->
                    ChatBubble(msg)
                }
                if (state.isStreaming && state.messages.lastOrNull()?.role != Role.ASSISTANT) {
                    item { TypingIndicator() }
                }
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
                    if (inputText.isNotBlank() && !state.isStreaming) {
                        vm.sendMessage(inputText.trim())
                        inputText = ""
                    }
                },
                enabled = !state.isStreaming,
            )
        }
    }
}

@Composable
private fun ChatBubble(message: Message) {
    val c = LocalClaudeColors.current
    val clipboard = LocalClipboardManager.current
    val isUser = message.role == Role.USER

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top,
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier.size(28.dp).clip(CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.mipmap.ic_launcher_round),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                )
                if (message.isStreaming && message.content.isEmpty()) {
                    StreamingDot()
                }
            }
            Spacer(Modifier.width(10.dp))
        }

        Column(modifier = if (isUser) Modifier else Modifier.weight(1f)) {
            if (isUser) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp))
                        .background(c.ink)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Text(message.content, color = c.bg, fontSize = 15.sp, lineHeight = 22.sp)
                }
            } else {
                Box(modifier = Modifier.padding(top = 4.dp)) {
                    AssistantContent(message.content, isStreaming = message.isStreaming)
                }
                if (!message.isStreaming && message.content.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        IconButton(
                            onClick = { clipboard.setText(AnnotatedString(message.content)) },
                            modifier = Modifier.size(30.dp),
                        ) {
                            Icon(Icons.Outlined.ContentCopy, "Copy", tint = c.muted, modifier = Modifier.size(15.dp))
                        }
                        IconButton(onClick = {}, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Outlined.ThumbUp, "Good", tint = c.muted, modifier = Modifier.size(15.dp))
                        }
                        IconButton(onClick = {}, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Outlined.ThumbDown, "Bad", tint = c.muted, modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AssistantContent(text: String, isStreaming: Boolean) {
    val c = LocalClaudeColors.current
    if (text.isEmpty()) return

    val lines = text.split("\n")
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        var inCodeBlock = false
        val codeLines = mutableListOf<String>()

        lines.forEach { line ->
            when {
                line.startsWith("```") -> {
                    if (inCodeBlock) {
                        // Render accumulated code block
                        CodeBlock(codeLines.joinToString("\n"))
                        codeLines.clear()
                        inCodeBlock = false
                    } else {
                        inCodeBlock = true
                    }
                }
                inCodeBlock -> codeLines.add(line)
                line.startsWith("### ") -> {
                    Text(line.removePrefix("### "), fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = c.ink, lineHeight = 20.sp)
                }
                line.startsWith("## ") -> {
                    Text(line.removePrefix("## "), fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = c.ink, lineHeight = 22.sp)
                }
                line.startsWith("# ") -> {
                    Text(line.removePrefix("# "), fontWeight = FontWeight.Bold, fontSize = 17.sp, color = c.ink, lineHeight = 24.sp)
                }
                line.startsWith("- ") || line.startsWith("• ") -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("•", color = c.accent, fontSize = 15.sp, modifier = Modifier.padding(top = 1.dp))
                        InlineText(line.removePrefix("- ").removePrefix("• "), c)
                    }
                }
                line.matches(Regex("^\\d+\\. .+")) -> {
                    val (num, rest) = line.split(". ", limit = 2).let { it[0] to it.getOrElse(1) { "" } }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("$num.", color = c.accent, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        InlineText(rest, c)
                    }
                }
                line.isNotEmpty() -> InlineText(line, c)
                else -> Spacer(Modifier.height(4.dp))
            }
        }
        // Flush partial code block during streaming
        if (inCodeBlock && codeLines.isNotEmpty()) {
            CodeBlock(codeLines.joinToString("\n"))
        }
        // Streaming cursor
        if (isStreaming) {
            Text("▋", color = c.accent, fontSize = 15.sp)
        }
    }
}

@Composable
private fun InlineText(text: String, c: ClaudeColors) {
    val parts = text.split("**")
    if (parts.size <= 1) {
        Text(text, fontSize = 15.sp, color = c.ink, lineHeight = 23.sp)
        return
    }
    Text(
        buildAnnotatedString {
            parts.forEachIndexed { i, part ->
                if (i % 2 == 0) append(part)
                else withStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.SemiBold)) { append(part) }
            }
        },
        fontSize = 15.sp, color = c.ink, lineHeight = 23.sp,
    )
}

@Composable
private fun CodeBlock(code: String) {
    val c = LocalClaudeColors.current
    val clipboard = LocalClipboardManager.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(c.ink)
            .padding(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            IconButton(
                onClick = { clipboard.setText(AnnotatedString(code)) },
                modifier = Modifier.size(24.dp),
            ) {
                Icon(Icons.Outlined.ContentCopy, "Copy code", tint = c.muted2, modifier = Modifier.size(14.dp))
            }
        }
        Text(
            code,
            fontFamily = GeistMono,
            fontSize = 12.sp,
            color = Color(0xFFF4EFE6),
            lineHeight = 18.sp,
        )
    }
}

@Composable
private fun StreamingDot() {
    val inf = rememberInfiniteTransition(label = "dot")
    val alpha by inf.animateFloat(
        1f, 0.3f,
        infiniteRepeatable(tween(600), RepeatMode.Reverse),
        label = "a",
    )
    Box(
        modifier = Modifier.fillMaxSize().background(Color.White.copy(alpha = alpha)),
    )
}

@Composable
private fun TypingIndicator() {
    val c = LocalClaudeColors.current
    val inf = rememberInfiniteTransition(label = "typing")
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.size(28.dp).clip(CircleShape)) {
            Image(
                painter = painterResource(R.mipmap.ic_launcher_round),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            (0..2).forEach { i ->
                val offset by inf.animateFloat(
                    0f, -4f,
                    infiniteRepeatable(tween(600, delayMillis = i * 150, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                    label = "d$i",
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
