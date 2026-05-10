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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.claude.android.ui.theme.*

@Composable
fun SettingsScreen(darkTheme: Boolean, onToggleDark: () -> Unit) {
    val c = LocalClaudeColors.current
    var notif by remember { mutableStateOf(true) }
    var memory by remember { mutableStateOf(true) }
    var training by remember { mutableStateOf(false) }
    var haptics by remember { mutableStateOf(true) }
    var autoVoice by remember { mutableStateOf(false) }
    var heyClaudeWake by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier.fillMaxSize().background(c.bg).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(0.dp),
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
                .clickable {}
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
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(c.accent)
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                ) { Text("PRO", style = MaterialTheme.typography.labelSmall, color = Color.White, fontSize = 11.sp) }
                Spacer(Modifier.height(10.dp))
                Text("More from Claude", fontFamily = InstrumentSerif, fontSize = 26.sp, color = c.bg, lineHeight = 30.sp)
                Text("Higher limits, priority access, projects.", style = MaterialTheme.typography.bodySmall, color = c.bg.copy(alpha = 0.65f))
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(c.bg)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text("Manage plan", style = MaterialTheme.typography.labelLarge, color = c.ink, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                    Icon(Icons.Outlined.ChevronRight, null, tint = c.ink, modifier = Modifier.size(14.dp))
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        SettingsSection("Account") {
            SettingRow(Icons.Outlined.Person, "Profile", value = "Avery Chen")
            SettingRow(Icons.Outlined.Lock, "Sign in & security")
            SettingRow(Icons.Outlined.CreditCard, "Subscription", value = "Pro · monthly")
            SettingRow(Icons.Outlined.GridView, "Workspaces", value = "2")
        }

        SettingsSection("Models & tools") {
            SettingRow(Icons.Outlined.AutoAwesome, "Default model", value = "Claude 2.5 Sonnet")
            SettingRow(Icons.Outlined.Code, "Claude Code", value = "Connected")
            SettingRow(Icons.Outlined.Brush, "Claude Design", value = "On")
            SettingRow(Icons.Outlined.MenuBook, "Research depth", value = "Balanced")
            SettingRow(Icons.Outlined.Link, "Connected apps", value = "Gmail, Drive +3")
        }

        SettingsSection("Voice & Hey Claude") {
            SettingRow(Icons.Outlined.RecordVoiceOver, "Voice", value = "Aria")
            SettingRow(Icons.Outlined.Mic, "\"Hey Claude\" wake", toggle = heyClaudeWake, onToggle = { heyClaudeWake = !heyClaudeWake })
            SettingRow(Icons.Outlined.Mic, "Auto-listen on open", toggle = autoVoice, onToggle = { autoVoice = !autoVoice })
            SettingRow(Icons.Outlined.Speed, "Speech rate", value = "Normal")
            SettingRow(Icons.Outlined.Language, "Language", value = "English (US)")
        }

        SettingsSection("Personalization") {
            SettingRow(Icons.Outlined.Psychology, "Memory", toggle = memory, onToggle = { memory = !memory })
            SettingRow(Icons.Outlined.Edit, "Custom instructions", value = "Edit")
            SettingRow(Icons.Outlined.Person, "Tone & style", value = "Friendly, concise")
            SettingRow(Icons.Outlined.Bookmarks, "Saved prompts", value = "12")
        }

        SettingsSection("Appearance") {
            SettingRow(Icons.Outlined.DarkMode, "Theme", value = "System")
            SettingRow(Icons.Outlined.DarkMode, "Dark mode", toggle = darkTheme, onToggle = onToggleDark)
            SettingRow(Icons.Outlined.TextFields, "Text size", value = "Medium")
            SettingRow(Icons.Outlined.SpaceDashboard, "Density", value = "Comfortable")
        }

        SettingsSection("Notifications & sound") {
            SettingRow(Icons.Outlined.Notifications, "Push notifications", toggle = notif, onToggle = { notif = !notif })
            SettingRow(Icons.Outlined.VolumeUp, "Reply ready", value = "Sound + vibrate")
            SettingRow(Icons.Outlined.Vibration, "Haptics", toggle = haptics, onToggle = { haptics = !haptics })
        }

        SettingsSection("Privacy & data") {
            SettingRow(Icons.Outlined.Lock, "Improve Claude with chats", toggle = training, onToggle = { training = !training })
            SettingRow(Icons.Outlined.History, "Chat history", value = "On · 30 days")
            SettingRow(Icons.Outlined.Download, "Export data")
            SettingRow(Icons.Outlined.PhoneLocked, "App lock", value = "Off")
            SettingRow(Icons.Outlined.PrivacyTip, "Privacy policy")
            SettingRow(Icons.Outlined.DeleteForever, "Delete account", isDanger = true)
        }

        SettingsSection("About") {
            SettingRow(Icons.Outlined.Info, "Version", value = "2026.5.0")
            SettingRow(Icons.Outlined.NewReleases, "What's new")
            SettingRow(Icons.Outlined.HelpOutline, "Help & support")
            SettingRow(Icons.Outlined.Article, "Acknowledgements")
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
    isDanger: Boolean = false,
) {
    val c = LocalClaudeColors.current
    val labelColor = if (isDanger) Color(0xFF8C2A12) else c.ink
    val iconBg = if (isDanger) Color(0xFFF4D9CD) else c.bg2
    val iconTint = if (isDanger) Color(0xFF8C2A12) else c.ink2

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = toggle == null || onToggle == null) {
                    if (toggle != null) onToggle?.invoke()
                }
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
            } else {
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
            .width(44.dp)
            .height(26.dp)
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
