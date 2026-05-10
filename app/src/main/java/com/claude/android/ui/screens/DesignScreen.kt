package com.claude.android.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.claude.android.ui.components.Composer
import com.claude.android.ui.theme.*

@Composable
fun DesignScreen(onBack: () -> Unit) {
    val c = LocalClaudeColors.current
    val tabs = listOf("Preview", "Code", "Versions")
    var activeTab by remember { mutableStateOf("Preview") }
    var composerText by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(c.bg)) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, "Back", tint = c.ink2) }
            Text("Pricing page mock", modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                style = MaterialTheme.typography.titleMedium, color = c.ink, maxLines = 1)
            IconButton(onClick = {}) { Icon(Icons.Outlined.MoreVert, "More", tint = c.ink2) }
        }

        // Tab row
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            tabs.forEach { tab ->
                val active = tab == activeTab
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(if (active) c.ink else Color.Transparent)
                        .border(1.dp, if (active) c.ink else c.bg2, RoundedCornerShape(100.dp))
                        .clickable { activeTab = tab }
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                ) {
                    Text(tab, style = MaterialTheme.typography.labelLarge, color = if (active) c.bg else c.muted)
                }
            }
        }

        // Content area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(c.bg2)
                .verticalScroll(rememberScrollState()),
        ) {
            when (activeTab) {
                "Preview" -> DesignPreview()
                "Code" -> DesignCode()
                "Versions" -> DesignVersions()
            }
        }

        // Composer
        Composer(
            value = composerText,
            onValueChange = { composerText = it },
            onSend = { composerText = "" },
            placeholder = "Ask Claude to refine…",
        )
    }
}

@Composable
private fun DesignPreview() {
    val c = LocalClaudeColors.current
    Column(modifier = Modifier.padding(16.dp)) {
        // Rendered artifact mock
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFFBF8F2))
                .border(1.dp, Color(0x14000000), RoundedCornerShape(14.dp))
                .padding(20.dp),
        ) {
            Text("Pricing, simplified.", fontFamily = InstrumentSerif, fontSize = 26.sp, color = Color(0xFF1F1D1A))
            Spacer(Modifier.height(4.dp))
            Text("Three plans. Same core. Pick what fits.", style = MaterialTheme.typography.bodySmall, color = Color(0xFF8A857C))
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Triple("Starter", "$0", Color(0xFFECE6DA)),
                    Triple("Pro", "$18", Color(0xFFEFD9CD)),
                    Triple("Team", "$48", Color(0xFFDCE2D2)),
                ).forEach { (name, price, bg) ->
                    Column(
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(bg).padding(10.dp),
                    ) {
                        Text(name, style = MaterialTheme.typography.labelSmall, color = Color(0xFF1F1D1A), fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                        Text(price, fontFamily = InstrumentSerif, fontSize = 22.sp, color = Color(0xFF1F1D1A))
                        Text("per month", style = MaterialTheme.typography.labelSmall, color = Color(0xFF6B665D))
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFFECE6DA)))
            Spacer(Modifier.height(6.dp))
            Box(Modifier.fillMaxWidth(0.7f).height(8.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFFECE6DA)))
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "Generated with Claude Design · v3 · 2s ago",
            style = MaterialTheme.typography.labelSmall,
            color = c.muted,
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

@Composable
private fun DesignCode() {
    val c = LocalClaudeColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1F1D1A))
            .padding(16.dp),
    ) {
        val lines = listOf(
            "<!DOCTYPE html>",
            "<html lang=\"en\">",
            "<head>",
            "  <meta charset=\"UTF-8\" />",
            "  <title>Pricing</title>",
            "</head>",
            "<body>",
            "  <h1>Pricing, simplified.</h1>",
            "</body>",
            "</html>",
        )
        lines.forEachIndexed { i, line ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("${i + 1}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF6B665D), fontFamily = GeistMono)
                Text(line, style = MaterialTheme.typography.bodySmall, color = Color(0xFFF4EFE6), fontFamily = GeistMono)
            }
        }
    }
}

@Composable
private fun DesignVersions() {
    val c = LocalClaudeColors.current
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("v3 — Current", "v2 — Added pricing tiers", "v1 — Initial layout").forEachIndexed { i, label ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (i == 0) c.accentSoft else c.surface)
                    .border(1.dp, if (i == 0) c.accent.copy(alpha = 0.2f) else c.bg2, RoundedCornerShape(12.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(label, style = MaterialTheme.typography.bodyMedium, color = if (i == 0) c.accentInk else c.ink)
                if (i == 0) Text("Current", style = MaterialTheme.typography.labelSmall, color = c.accent)
            }
        }
    }
}
