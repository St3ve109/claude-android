package com.claude.android.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.claude.android.data.local.DataStoreManager
import com.claude.android.data.model.SampleData
import com.claude.android.data.repository.ChatRepository
import com.claude.android.ui.theme.*
import java.time.LocalTime

private data class ToolCard(
    val id: String,
    val name: String,
    val sub: String,
    val icon: ImageVector,
    val isDark: Boolean = false,
    val isNew: Boolean = false,
    val swatchBg: Color = Color.Transparent,
    val swatchFg: Color = Color.White,
)

private data class Suggestion(
    val icon: ImageVector,
    val label: String,
    val sub: String,
    val swatchBg: Color,
    val swatchFg: Color,
    val prompt: String,
)

@Composable
fun HomeScreen(
    onOpenChat: () -> Unit,
    onOpenVoice: () -> Unit,
    onOpenDesign: () -> Unit,
    onOpenCode: () -> Unit,
    onOpenProjects: () -> Unit,
    onOpenLibrary: () -> Unit,
) {
    val c = LocalClaudeColors.current
    val context = LocalContext.current
    val dataStore = remember { DataStoreManager.get(context) }
    val userName  by dataStore.userNameFlow.collectAsState(initial = null)
    val userEmail by dataStore.userEmailFlow.collectAsState(initial = null)
    val sessions  by ChatRepository.sessions.collectAsState()
    val scrollState = rememberScrollState()

    val displayName = userName
        ?: userEmail?.substringBefore("@")?.split(".")?.joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
        ?: "there"

    val greeting = when (LocalTime.now().hour) {
        in 5..11  -> "Good morning,"
        in 12..17 -> "Good afternoon,"
        else      -> "Good evening,"
    }

    val tools = listOf(
        ToolCard("code",    "Claude Code",    "Plan, refactor, ship — with full repo context.", Icons.Outlined.Code,     isDark = true),
        ToolCard("design",  "Claude Design",  "Mocks, prototypes, slides — rendered live.",     Icons.Outlined.Brush,    isNew = true, swatchBg = c.accent, swatchFg = Color.White),
        ToolCard("research","Research",       "Multi-source briefs with citations.",             Icons.Outlined.MenuBook, swatchBg = c.swSage,  swatchFg = c.swSageInk),
        ToolCard("vision",  "Vision",         "Read screenshots, PDFs, whiteboards.",            Icons.Outlined.Image,    swatchBg = c.swSand,  swatchFg = c.swSandInk),
        ToolCard("voice",   "Voice",          "Hands-free conversations on the go.",             Icons.Outlined.Mic,      swatchBg = c.swStone, swatchFg = c.swStoneInk),
        ToolCard("projects","Projects",       "Organize your work with context.",                Icons.Outlined.Folder,   swatchBg = c.accentSoft, swatchFg = c.accentInk),
    )

    val suggestions = listOf(
        Suggestion(Icons.Outlined.Edit,        "Help me write",  "Drafts, tone, edits",       c.accentSoft, c.accentInk, "Help me write a "),
        Suggestion(Icons.Outlined.AutoAwesome, "Brainstorm",     "Generate ideas",             c.swSage,     c.swSageInk, "Brainstorm ideas for "),
        Suggestion(Icons.Outlined.MenuBook,    "Summarize",      "Articles, papers, PDFs",     c.swSand,     c.swSandInk, "Summarize this: "),
        Suggestion(Icons.Outlined.Code,        "Code with me",   "Plan, debug, ship",          c.swStone,    c.swStoneInk,"Help me code "),
    )

    val recentChats = if (sessions.isNotEmpty()) sessions.map { it.chat } else SampleData.recents

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .verticalScroll(scrollState),
    ) {
        // Greeting
        Column(modifier = Modifier.padding(start = 24.dp, top = 24.dp, end = 24.dp)) {
            Text(
                buildAnnotatedString {
                    append("$greeting ")
                    withStyle(SpanStyle(color = c.accent, fontStyle = FontStyle.Italic, fontFamily = InstrumentSerif)) {
                        append(displayName)
                    }
                },
                fontFamily = InstrumentSerif,
                fontSize = 38.sp,
                lineHeight = 44.sp,
                color = c.ink,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "How can I help you today?",
                style = MaterialTheme.typography.bodyLarge,
                color = c.muted,
            )
        }

        Spacer(Modifier.height(24.dp))

        // Tools row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(tools) { tool ->
                ToolCardItem(
                    tool = tool,
                    onClick = {
                        when (tool.id) {
                            "voice"    -> onOpenVoice()
                            "design"   -> onOpenDesign()
                            "code"     -> onOpenCode()
                            "projects" -> onOpenProjects()
                            else       -> onOpenChat()
                        }
                    },
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // Suggested section
        SectionHeader("Suggested")
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                suggestions.take(2).forEach { s ->
                    SuggestionCard(s, Modifier.weight(1f), onOpenChat)
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                suggestions.drop(2).forEach { s ->
                    SuggestionCard(s, Modifier.weight(1f), onOpenChat)
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Recent section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Recent", style = MaterialTheme.typography.labelMedium, color = c.muted)
            Text(
                "See all",
                style = MaterialTheme.typography.labelMedium,
                color = c.accent,
                modifier = Modifier.clickable(onClick = onOpenLibrary),
            )
        }

        Column(modifier = Modifier.padding(horizontal = 12.dp)) {
            recentChats.take(5).forEach { chat ->
                RecentItem(
                    title   = chat.title,
                    preview = chat.preview,
                    time    = chat.timestamp,
                    onClick = onOpenChat,
                )
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun ToolCardItem(tool: ToolCard, onClick: () -> Unit) {
    val c = LocalClaudeColors.current
    val bg = if (tool.isDark) Color(0xFF1F1D1A) else c.surface
    val border = if (tool.isDark) Color.Transparent else c.bg2

    Box(
        modifier = Modifier
            .width(148.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (tool.name == "Claude Design")
                    androidx.compose.ui.graphics.Brush.linearGradient(listOf(c.accentSoft, c.surface))
                else androidx.compose.ui.graphics.Brush.linearGradient(listOf(bg, bg))
            )
            .border(1.dp, border, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
    ) {
        if (tool.isNew) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(RoundedCornerShape(100.dp))
                    .background(c.accentSoft)
                    .padding(horizontal = 7.dp, vertical = 3.dp),
            ) {
                Text("New", style = MaterialTheme.typography.labelSmall, color = c.accentInk, fontSize = 9.5.sp)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(18.dp), modifier = Modifier.padding(top = 2.dp)) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (tool.isDark) Color(0x14FFFFFF) else tool.swatchBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    tool.icon,
                    contentDescription = tool.name,
                    tint = if (tool.isDark) Color(0xFFEFD9CD) else tool.swatchFg,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column {
                Text(
                    tool.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (tool.isDark) Color(0xFFF4EFE6) else c.ink,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    tool.sub,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (tool.isDark) Color(0xA6F4EFE6) else c.muted,
                    lineHeight = 16.sp,
                )
            }
        }
    }
}

@Composable
private fun SuggestionCard(s: Suggestion, modifier: Modifier, onClick: () -> Unit) {
    val c = LocalClaudeColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(c.surface)
            .border(1.dp, c.bg2, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        Box(
            modifier = Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(s.swatchBg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(s.icon, s.label, tint = s.swatchFg, modifier = Modifier.size(16.dp))
        }
        Column {
            Text(s.label, style = MaterialTheme.typography.titleSmall, color = c.ink)
            Text(s.sub, style = MaterialTheme.typography.bodySmall, color = c.muted)
        }
    }
}

@Composable
private fun RecentItem(title: String, preview: String, time: String, onClick: () -> Unit) {
    val c = LocalClaudeColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(c.accent.copy(alpha = 0.9f)))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = c.ink, maxLines = 1)
            Text(preview, style = MaterialTheme.typography.bodySmall, color = c.muted, maxLines = 1)
        }
        Text(time, style = MaterialTheme.typography.labelSmall, color = c.muted2)
    }
}

@Composable
private fun SectionHeader(text: String) {
    val c = LocalClaudeColors.current
    Text(
        text,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
        style = MaterialTheme.typography.labelMedium,
        color = c.muted,
    )
}
