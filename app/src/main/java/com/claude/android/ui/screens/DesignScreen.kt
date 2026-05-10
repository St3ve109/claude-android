package com.claude.android.ui.screens

import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.claude.android.ui.components.Composer
import com.claude.android.ui.theme.*
import com.claude.android.ui.viewmodel.DesignVersion
import com.claude.android.ui.viewmodel.DesignViewModel

@Composable
fun DesignScreen(onBack: () -> Unit) {
    val vm: DesignViewModel = viewModel()
    val state by vm.state.collectAsState()
    val c = LocalClaudeColors.current
    val clipboard = LocalClipboardManager.current
    var composerText by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(c.bg)) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, "Back", tint = c.ink2) }
            Text(
                if (state.versions.isEmpty()) "Claude Design" else state.versions.first().label,
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                style = MaterialTheme.typography.titleMedium, color = c.ink, maxLines = 1,
            )
            if (state.currentHtml != null) {
                IconButton(onClick = { clipboard.setText(AnnotatedString(state.currentHtml!!)) }) {
                    Icon(Icons.Outlined.ContentCopy, "Copy HTML", tint = c.ink2)
                }
            }
        }

        // Tab row
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf("Preview", "Code", "Versions").forEach { tab ->
                val active = tab == state.activeTab
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(if (active) c.ink else Color.Transparent)
                        .border(1.dp, if (active) c.ink else c.bg2, RoundedCornerShape(100.dp))
                        .clickable { vm.onTabChange(tab) }
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                ) {
                    Text(tab, style = MaterialTheme.typography.labelLarge, color = if (active) c.bg else c.muted)
                }
            }
        }

        // Error banner
        if (state.error != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFF3CD))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(state.error!!, style = MaterialTheme.typography.bodySmall, color = Color(0xFF856404), modifier = Modifier.weight(1f))
                IconButton(onClick = vm::clearError, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Outlined.Close, "Dismiss", tint = Color(0xFF856404), modifier = Modifier.size(16.dp))
                }
            }
        }

        // Content area
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (state.activeTab) {
                "Preview" -> PreviewTab(html = state.currentHtml, isGenerating = state.isGenerating)
                "Code"    -> CodeTab(html = state.currentHtml)
                "Versions" -> VersionsTab(versions = state.versions, onRestore = vm::restoreVersion)
            }
        }

        // Composer
        Composer(
            value = composerText,
            onValueChange = { composerText = it },
            onSend = {
                if (!state.isGenerating) {
                    vm.generate(composerText.trim())
                    composerText = ""
                }
            },
            placeholder = if (state.currentHtml == null) "Describe the UI you want to create…"
                          else "Refine the design…",
            enabled = !state.isGenerating,
        )
    }
}

@Composable
private fun PreviewTab(html: String?, isGenerating: Boolean) {
    val c = LocalClaudeColors.current

    Box(
        modifier = Modifier.fillMaxSize().background(c.bg2),
        contentAlignment = Alignment.Center,
    ) {
        when {
            isGenerating -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator(color = c.accent, modifier = Modifier.size(32.dp))
                    Text("Generating design…", style = MaterialTheme.typography.bodyMedium, color = c.muted)
                }
            }
            html != null -> {
                val webViewRef = remember { mutableStateOf<WebView?>(null) }
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                loadWithOverviewMode = true
                                useWideViewPort = true
                                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                            }
                            webViewClient = WebViewClient()
                            webChromeClient = WebChromeClient()
                            webViewRef.value = this
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                    update = { wv ->
                        if (wv.tag != html) {
                            wv.tag = html
                            wv.loadDataWithBaseURL(
                                "https://claude.ai",
                                html,
                                "text/html",
                                "UTF-8",
                                null,
                            )
                        }
                    },
                )
            }
            else -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(32.dp),
                ) {
                    Box(
                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(18.dp)).background(c.accentSoft),
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Outlined.Brush, null, tint = c.accent, modifier = Modifier.size(28.dp)) }
                    Text("No design yet", fontFamily = InstrumentSerif, fontSize = 22.sp, color = c.ink)
                    Text(
                        "Type a prompt below to generate a design.\nTry: \"Create a pricing page\" or \"Make a login form\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.muted,
                        lineHeight = 18.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun CodeTab(html: String?) {
    val c = LocalClaudeColors.current
    val clipboard = LocalClipboardManager.current

    if (html == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Generate a design to see its code.", style = MaterialTheme.typography.bodyMedium, color = c.muted)
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF1F1D1A))) {
        // Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("HTML", style = MaterialTheme.typography.labelSmall, color = Color(0xFF9A948A), fontFamily = GeistMono)
            IconButton(
                onClick = { clipboard.setText(AnnotatedString(html)) },
                modifier = Modifier.size(28.dp),
            ) {
                Icon(Icons.Outlined.ContentCopy, "Copy", tint = Color(0xFF9A948A), modifier = Modifier.size(16.dp))
            }
        }
        HorizontalDivider(color = Color(0xFF2A2620), thickness = 1.dp)
        // Code content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            html.lines().forEachIndexed { i, line ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "${i + 1}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF5C5750),
                        fontFamily = GeistMono,
                        modifier = Modifier.width(28.dp),
                    )
                    Text(
                        line,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorForHtmlLine(line),
                        fontFamily = GeistMono,
                        lineHeight = 20.sp,
                    )
                }
            }
        }
    }
}

private fun colorForHtmlLine(line: String): Color {
    val trimmed = line.trim()
    return when {
        trimmed.startsWith("<!--")                    -> Color(0xFF6B8E6B)
        trimmed.startsWith("<style") || trimmed.startsWith("</style") -> Color(0xFFD4A057)
        trimmed.startsWith("<script") || trimmed.startsWith("</script") -> Color(0xFFD4A057)
        trimmed.startsWith("<")                       -> Color(0xFF8BBAD4)
        else                                          -> Color(0xFFF4EFE6)
    }
}

@Composable
private fun VersionsTab(versions: List<DesignVersion>, onRestore: (DesignVersion) -> Unit) {
    val c = LocalClaudeColors.current

    if (versions.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No versions yet.", style = MaterialTheme.typography.bodyMedium, color = c.muted)
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        versions.forEachIndexed { i, version ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (i == 0) c.accentSoft else c.surface)
                    .border(1.dp, if (i == 0) c.accent.copy(alpha = 0.25f) else c.bg2, RoundedCornerShape(12.dp))
                    .clickable { onRestore(version) }
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        version.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (i == 0) c.accentInk else c.ink,
                    )
                }
                if (i == 0) {
                    Text("Current", style = MaterialTheme.typography.labelSmall, color = c.accent)
                } else {
                    Text("Restore", style = MaterialTheme.typography.labelSmall, color = c.muted)
                }
            }
        }
    }
}
