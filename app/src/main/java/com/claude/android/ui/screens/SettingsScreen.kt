package com.claude.android.ui.screens

import android.os.Environment
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.claude.android.BuildConfig
import com.claude.android.data.local.DataStoreManager
import com.claude.android.data.repository.ChatRepository
import com.claude.android.ui.theme.*
import com.google.gson.Gson
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreen(
    themeMode: String,
    onThemeModeChange: (String) -> Unit,
    onLogout: () -> Unit,
) {
    val c = LocalClaudeColors.current
    val context   = LocalContext.current
    val dataStore = remember { DataStoreManager.get(context) }
    val scope     = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current

    val model      by dataStore.modelFlow.collectAsState("claude-sonnet-4-6")
    val userEmail  by dataStore.userEmailFlow.collectAsState(null)
    val userName   by dataStore.userNameFlow.collectAsState(null)
    val customInst by dataStore.customInstructionsFlow.collectAsState("")
    val notifOn    by dataStore.notificationsOnFlow.collectAsState(true)
    val hapticsOn  by dataStore.hapticsOnFlow.collectAsState(true)
    val voiceName  by dataStore.voiceNameFlow.collectAsState("Aria")

    val displayName  = userName ?: userEmail?.substringBefore("@")?.replaceFirstChar { it.uppercase() } ?: "You"
    val displayEmail = userEmail ?: "API Key user"
    val initials = displayName.split(" ").mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("")

    var showModelPicker      by remember { mutableStateOf(false) }
    var showLogoutDialog     by remember { mutableStateOf(false) }
    var showInstructions     by remember { mutableStateOf(false) }
    var showVoicePicker      by remember { mutableStateOf(false) }
    var showThemePicker      by remember { mutableStateOf(false) }
    var instructionsDraft    by remember { mutableStateOf(customInst) }
    var memory               by remember { mutableStateOf(true) }
    var training             by remember { mutableStateOf(false) }

    LaunchedEffect(customInst) { instructionsDraft = customInst }

    val models = listOf(
        "claude-opus-4-7"           to "Claude Opus 4.7",
        "claude-sonnet-4-6"         to "Claude Sonnet 4.6",
        "claude-haiku-4-5-20251001" to "Claude Haiku 4.5",
    )
    val voices = listOf("Aria", "Echo", "Nova", "Sage", "Ember")
    val themeModes = listOf(
        "system" to "System default",
        "light"  to "Light",
        "dark"   to "Dark",
    )

    if (showModelPicker) {
        AlertDialog(
            onDismissRequest = { showModelPicker = false },
            title = { Text("Default model") },
            text = {
                Column {
                    models.forEach { (id, name) ->
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .clickable { scope.launch { dataStore.saveModel(id) }; showModelPicker = false }
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(name, style = MaterialTheme.typography.bodyMedium, color = c.ink)
                            if (model == id) Icon(Icons.Outlined.Check, null, tint = c.accent, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showModelPicker = false }) { Text("Cancel") } },
        )
    }

    if (showVoicePicker) {
        AlertDialog(
            onDismissRequest = { showVoicePicker = false },
            title = { Text("Voice") },
            text = {
                Column {
                    voices.forEach { v ->
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .clickable { scope.launch { dataStore.saveVoiceName(v) }; showVoicePicker = false }
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(v, style = MaterialTheme.typography.bodyMedium, color = c.ink)
                            if (voiceName == v) Icon(Icons.Outlined.Check, null, tint = c.accent, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showVoicePicker = false }) { Text("Cancel") } },
        )
    }

    if (showThemePicker) {
        AlertDialog(
            onDismissRequest = { showThemePicker = false },
            title = { Text("Appearance") },
            text = {
                Column {
                    themeModes.forEach { (mode, label) ->
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .clickable { onThemeModeChange(mode); showThemePicker = false }
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(label, style = MaterialTheme.typography.bodyMedium, color = c.ink)
                            if (themeMode == mode) Icon(Icons.Outlined.Check, null, tint = c.accent, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showThemePicker = false }) { Text("Cancel") } },
        )
    }

    if (showInstructions) {
        AlertDialog(
            onDismissRequest = { showInstructions = false },
            title = { Text("Custom instructions") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Tell Claude how to respond — your tone, preferred format, or context it should always know.",
                        style = MaterialTheme.typography.bodySmall, color = c.muted,
                    )
                    BasicTextField(
                        value = instructionsDraft,
                        onValueChange = { instructionsDraft = it },
                        modifier = Modifier.fillMaxWidth().height(140.dp)
                            .clip(RoundedCornerShape(10.dp)).background(c.bg2).padding(12.dp),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = c.ink),
                        decorationBox = { inner ->
                            if (instructionsDraft.isEmpty()) Text("e.g. Always reply concisely. I'm a software engineer.", color = c.muted, style = MaterialTheme.typography.bodySmall)
                            inner()
                        },
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { scope.launch { dataStore.saveCustomInstructions(instructionsDraft) }; showInstructions = false }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showInstructions = false }) { Text("Cancel") } },
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Sign out?") },
            text  = { Text("Your account, API key, and settings will be removed from this device.") },
            confirmButton = {
                TextButton(onClick = { scope.launch { dataStore.clearAll() }; showLogoutDialog = false; onLogout() }) {
                    Text("Sign out", color = Color(0xFF8C2A12))
                }
            },
            dismissButton = { TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") } },
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(c.bg).verticalScroll(rememberScrollState())) {
        Spacer(Modifier.height(8.dp))

        // Profile card
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(22.dp)).background(c.surface)
                .border(1.dp, c.bg2, RoundedCornerShape(22.dp)).padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(modifier = Modifier.size(56.dp).clip(CircleShape).background(c.accent), contentAlignment = Alignment.Center) {
                Text(initials.ifEmpty { "?" }, fontFamily = InstrumentSerif, fontSize = 22.sp, color = Color.White)
            }
            Column(Modifier.weight(1f)) {
                Text(displayName, style = MaterialTheme.typography.titleLarge, color = c.ink)
                Text(displayEmail, style = MaterialTheme.typography.bodySmall, color = c.muted)
            }
        }

        Spacer(Modifier.height(12.dp))

        Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(22.dp)).background(c.ink).padding(18.dp),
        ) {
            Column {
                Box(modifier = Modifier.clip(RoundedCornerShape(100.dp)).background(c.accent).padding(horizontal = 10.dp, vertical = 3.dp)) {
                    Text("API", style = MaterialTheme.typography.labelSmall, color = Color.White, fontSize = 11.sp)
                }
                Spacer(Modifier.height(10.dp))
                Text("Using your API key", fontFamily = InstrumentSerif, fontSize = 22.sp, color = c.bg, lineHeight = 26.sp)
                Text("Billed per use · console.anthropic.com", style = MaterialTheme.typography.bodySmall, color = c.bg.copy(alpha = 0.65f))
            }
        }

        Spacer(Modifier.height(18.dp))

        SettingsSection("Models & tools") {
            SettingRow(Icons.Outlined.AutoAwesome, "Default model",
                value = models.firstOrNull { it.first == model }?.second ?: model,
                onTap = { showModelPicker = true })
        }

        SettingsSection("Voice") {
            SettingRow(Icons.Outlined.RecordVoiceOver, "Voice name", value = voiceName, onTap = { showVoicePicker = true })
        }

        SettingsSection("Personalization") {
            SettingRow(Icons.Outlined.Psychology, "Memory", toggle = memory, onToggle = { memory = !memory })
            SettingRow(Icons.Outlined.Edit, "Custom instructions",
                value = if (customInst.isNotBlank()) "Set" else "Add",
                onTap = { showInstructions = true })
        }

        SettingsSection("Appearance") {
            SettingRow(Icons.Outlined.BrightnessMedium, "Theme",
                value = themeModes.firstOrNull { it.first == themeMode }?.second ?: "System default",
                onTap = { showThemePicker = true })
        }

        SettingsSection("Notifications & sound") {
            SettingRow(Icons.Outlined.Notifications, "Push notifications", toggle = notifOn, onToggle = {
                scope.launch { dataStore.saveNotifications(!notifOn) }
            })
            SettingRow(Icons.Outlined.Vibration, "Haptics", toggle = hapticsOn, onToggle = {
                scope.launch { dataStore.saveHaptics(!hapticsOn) }
            })
        }

        SettingsSection("Privacy & data") {
            SettingRow(Icons.Outlined.Lock, "Improve Claude with chats", toggle = training, onToggle = { training = !training })
            SettingRow(Icons.Outlined.Download, "Export conversations", onTap = {
                val sessions = ChatRepository.sessions.value
                if (sessions.isNotEmpty()) {
                    try {
                        val json = Gson().toJson(sessions)
                        val ts = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
                        File(dir, "claude_export_$ts.json").writeText(json)
                    } catch (_: Exception) {}
                }
            })
            SettingRow(Icons.Outlined.PrivacyTip, "Privacy policy", onTap = {
                uriHandler.openUri("https://www.anthropic.com/privacy")
            })
        }

        SettingsSection("About") {
            SettingRow(Icons.Outlined.Info, "Version", value = BuildConfig.VERSION_NAME)
            SettingRow(Icons.Outlined.NewReleases, "What's new", onTap = {
                uriHandler.openUri("https://www.anthropic.com/news")
            })
            SettingRow(Icons.Outlined.HelpOutline, "Help & support", onTap = {
                uriHandler.openUri("https://support.anthropic.com")
            })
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
    Text(title, modifier = Modifier.padding(start = 24.dp, top = 14.dp, bottom = 6.dp, end = 16.dp),
        style = MaterialTheme.typography.labelMedium, color = c.muted)
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(18.dp)).background(c.surface)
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
    val iconBg     = if (isDanger) Color(0xFFF4D9CD) else c.bg2
    val iconTint   = if (isDanger) Color(0xFF8C2A12) else c.ink2

    Column {
        Row(
            modifier = Modifier.fillMaxWidth()
                .clickable { onTap?.invoke() ?: onToggle?.invoke() }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)).background(iconBg), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = iconTint, modifier = Modifier.size(18.dp))
            }
            Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = labelColor)
            if (value != null) Text(value, style = MaterialTheme.typography.bodySmall, color = c.muted)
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
        modifier = Modifier.width(44.dp).height(26.dp)
            .clip(RoundedCornerShape(100.dp))
            .background(if (checked) c.accent else c.muted2)
            .clickable { onCheckedChange(!checked) },
    ) {
        Box(modifier = Modifier.padding(start = (3 + thumbOffset).dp, top = 3.dp).size(20.dp).clip(CircleShape).background(Color.White))
    }
}
