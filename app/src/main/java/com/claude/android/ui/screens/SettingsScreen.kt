package com.claude.android.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.claude.android.data.local.DataStoreManager
import com.claude.android.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(darkTheme: Boolean, onToggleDark: () -> Unit, onLogout: () -> Unit) {
    val c = LocalClaudeColors.current
    val context = LocalContext.current
    val dataStore = remember { DataStoreManager.get(context) }
    val scope = rememberCoroutineScope()

    val model by dataStore.modelFlow.collectAsState("claude-opus-4-7")

    var notif by remember { mutableStateOf(true) }
    var memory by remember { mutableStateOf(true) }
    var training by remember { mutableStateOf(false) }
    var haptics by remember { mutableStateOf(true) }
    var autoVoice by remember { mutableStateOf(false) }
    var heyClaudeWake by remember { mutableStateOf(true) }
    var showModelPicker by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val models = listOf(
        "claude-opus-4-7" to "Claude Opus 4.7",
        "claude-sonnet-4-6" to "Claude Sonnet 4.6",
        "claude-haiku-4-5-20251001" to "Claude Haiku 4.5",
    )

    if (showModelPicker) {
        AlertDialog(
            onDismissRequest = { showModelPicker = false },
            title = { Text("Default model") },
            text = {
                Column {
                    models.forEach { (id, name) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    scope.launch { dataStore.saveModel(id) }
                                    showModelPicker = false
                                }
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(name, style = MaterialTheme.typography.bodyMedium, color = c.ink)
                            if (model == id) {
                                Icon(Icons.Outlined.Check, "Selected", tint = c.accent, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showModelPicker = false }) { Text("Cancel") }
            },
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Sign out?") },
            text = { Text("Your API key will be removed from this device. You'll need to enter it again to use Claude.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            dataStore.clearApiKey()
                            onLogout()
                        }
                    },
                ) { Text("Sign out", color = Color(0xFF8C2A12)) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") }
            },
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().background(c.bg).verticalScroll(rememberScrollState()),
    ) {
        Spacer(Modifier.height(8.dp))

        // Profile card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(c.surface)
                .border(1.dp, c.bg2, RoundedCornerShape(22.dp))
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier.size(56.dp).clip(CircleShape).background(c.accent),
                contentAlignment = Alignment.Center,
            ) { Text("A", fontFamily = InstrumentSerif, fontSize = 22.sp, color = Color.White) }
            Column(Modifier.weight(1f)) {
                Text("Avery Chen", style = MaterialTheme.typography.titleLarge, color = c.ink)
                Text("avery.chen@studio.co", style = MaterialTheme.typography.bodySmall, color = c.muted)
            }
            Icon(Icons.Outlined.ChevronRight, null, tint = c.muted)
        }

        Spacer(Modifier.height(12.dp))

        // Pro plan card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(c.ink)
                .padding(18.dp),
        ) {
            Column {
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(100.dp)).background(c.accent).padding(horizontal = 10.dp, vertical = 3.dp),
                ) { Text("API", style = MaterialTheme.typography.labelSmall, color = Color.White, fontSize = 11.sp) }
                Spacer(Modifier.height(10.dp))
                Text("Using your API key", fontFamily = InstrumentSerif, fontSize = 22.sp, color = c.bg, lineHeight = 26.sp)
                Text("Billed per use · check console.anthropic.com", style = MaterialTheme.typography.bodySmall, color = c.bg.copy(alpha = 0.65f))
            }
        }

        Spacer(Modifier.height(18.dp))

        SettingsSection("Models & tools") {
            SettingRow(Icons.Outlined.AutoAwesome, "Default model",
                value = models.firstOrNull { it.first == model }?.second ?: model,
                onTap = { showModelPicker = true })
            SettingRow(Icons.Outlined.Code, "Claude Code", value = "Connected")
            SettingRow(Icons.Outlined.Brush, "Claude Design", value = "On")
        }

        SettingsSection("Voice & Hey Claude") {
            SettingRow(Icons.Outlined.RecordVoiceOver, "Voice", value = "Aria")
            SettingRow(Icons.Outlined.Mic, "\"Hey Claude\" wake", toggle = heyClaudeWake, onToggle = { heyClaudeWake = !heyClaudeWake })
            SettingRow(Icons.Outlined.Mic, "Auto-listen on open", toggle = autoVoice, onToggle = { autoVoice = !autoVoice })
        }

        SettingsSection("Personalization") {
            SettingRow(Icons.Outlined.Psychology, "Memory", toggle = memory, onToggle = { memory = !memory })
            SettingRow(Icons.Outlined.Edit, "Custom instructions", value = "Edit")
            SettingRow(Icons.Outlined.Bookmarks, "Saved prompts", value = "12")
        }

        SettingsSection("Appearance") {
            SettingRow(Icons.Outlined.DarkMode, "Dark mode", toggle = darkTheme, onToggle = {
                onToggleDark()
                scope.launch { dataStore.saveDarkTheme(!darkTheme) }
            })
            SettingRow(Icons.Outlined.TextFields, "Text size", value = "Medium")
        }

        SettingsSection("Notifications & sound") {
            SettingRow(Icons.Outlined.Notifications, "Push notifications", toggle = notif, onToggle = { notif = !notif })
            SettingRow(Icons.Outlined.Vibration, "Haptics", toggle = haptics, onToggle = { haptics = !haptics })
        }

        SettingsSection("Privacy & data") {
            SettingRow(Icons.Outlined.Lock, "Improve Claude with chats", toggle = training, onToggle = { training = !training })
            SettingRow(Icons.Outlined.History, "Chat history", value = "On · 30 days")
            SettingRow(Icons.Outlined.Download, "Export data")
            SettingRow(Icons.Outlined.PrivacyTip, "Privacy policy")
        }

        SettingsSection("About") {
            SettingRow(Icons.Outlined.Info, "Version", value = "1.0.0")
            SettingRow(Icons.Outlined.NewReleases, "What's new")
            SettingRow(Icons.Outlined.HelpOutline, "Help & support")
        }

        SettingsSection("Account") {
            SettingRow(Icons.Outlined.Logout, "Sign out", isDanger = true, onTap = { showLogoutDialog = true })
        }

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    val c = LocalClaudeColors.current
    Text(
        title,
        modifier = Modifier.padding(start = 24.dp, top = 14.dp, bottom = 6.dp, end = 16.dp),
        style = MaterialTheme.typography.labelMedium,
        color = c.muted,
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(c.surface)
            .border(1.dp, c.bg2, RoundedCornerShape(18.dp)),
        content = content,
    )
    Spacer(Modifier.height(4.dp))
}

@Composable
private fun SettingRow(
    icon: ImageVector,
    label: String,
    value: String? = null,
    toggle: Boolean? = null,
    onToggle: (() -> Unit)? = null,
    onTap: (() -> Unit)? = null,
    isDanger: Boolean = false,
) {
    val c = LocalClaudeColors.current
    val labelColor = if (isDanger) Color(0xFF8C2A12) else c.ink
    val iconBg   = if (isDanger) Color(0xFFF4D9CD) else c.bg2
    val iconTint = if (isDanger) Color(0xFF8C2A12) else c.ink2

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onTap?.invoke() ?: onToggle?.invoke() }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)).background(iconBg),
                contentAlignment = Alignment.Center,
            ) { Icon(icon, contentDescription = label, tint = iconTint, modifier = Modifier.size(18.dp)) }

            Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = labelColor)

            if (value != null) {
                Text(value, style = MaterialTheme.typography.bodySmall, color = c.muted)
            }
            if (toggle != null) {
                ClaudeSwitch(checked = toggle, onCheckedChange = { onToggle?.invoke() })
            } else if (!isDanger) {
                Icon(Icons.Outlined.ChevronRight, null, tint = c.muted2, modifier = Modifier.size(16.dp))
            }
        }
        HorizontalDivider(color = c.bg2, thickness = 1.dp, modifier = Modifier.padding(start = 62.dp))
    }
}

@Composable
private fun ClaudeSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val c = LocalClaudeColors.current
    val thumbOffset by animateFloatAsState(if (checked) 18f else 0f, label = "sw")
    Box(
        modifier = Modifier
            .width(44.dp).height(26.dp)
            .clip(RoundedCornerShape(100.dp))
            .background(if (checked) c.accent else c.muted2)
            .clickable { onCheckedChange(!checked) },
    ) {
        Box(
            modifier = Modifier
                .padding(start = (3 + thumbOffset).dp, top = 3.dp)
                .size(20.dp)
                .clip(CircleShape)
                .background(Color.White),
        )
    }
}
