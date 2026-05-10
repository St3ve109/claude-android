package com.claude.android.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.claude.android.data.local.DataStoreManager
import com.claude.android.ui.theme.*

@Composable
fun ProfilePopup(
    onDismiss: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onSignOut: () -> Unit,
) {
    val c = LocalClaudeColors.current
    val context = LocalContext.current
    val dataStore = remember { DataStoreManager.get(context) }
    val userEmail by dataStore.userEmailFlow.collectAsState(initial = null)
    val userName  by dataStore.userNameFlow.collectAsState(initial = null)
    val uriHandler = LocalUriHandler.current
    var showSignOutDialog by remember { mutableStateOf(false) }

    val displayName  = userName ?: userEmail?.substringBefore("@")?.replaceFirstChar { it.uppercase() } ?: "You"
    val displayEmail = userEmail ?: "API Key user"
    val initials = displayName.split(" ").mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("")

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text("Sign out?") },
            text  = { Text("Your account and API key will be removed from this device.") },
            confirmButton = {
                TextButton(onClick = { showSignOutDialog = false; onSignOut() }) {
                    Text("Sign out", color = Color(0xFF8C2A12))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) { Text("Cancel") }
            },
        )
    }

    Popup(
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true),
    ) {
        Box(
            modifier = Modifier.fillMaxSize().clickable(onClick = onDismiss),
            contentAlignment = Alignment.TopEnd,
        ) {
            Column(
                modifier = Modifier
                    .padding(top = 60.dp, end = 12.dp)
                    .width(270.dp)
                    .shadow(16.dp, RoundedCornerShape(18.dp))
                    .clip(RoundedCornerShape(18.dp))
                    .background(c.surface)
                    .border(1.dp, c.bg2, RoundedCornerShape(18.dp))
                    .clickable(enabled = false, onClick = {}),
            ) {
                // User card
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier.size(48.dp).clip(CircleShape).background(c.accent),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(initials.ifEmpty { "?" }, fontFamily = InstrumentSerif, fontSize = 20.sp, color = Color.White)
                    }
                    Column {
                        Text(displayName, style = MaterialTheme.typography.titleMedium, color = c.ink)
                        Text(displayEmail, style = MaterialTheme.typography.bodySmall, color = c.muted)
                    }
                }

                HorizontalDivider(color = c.bg2, thickness = 1.dp)

                PopupItem(Icons.Outlined.Settings, "Settings", c) { onNavigateToSettings() }
                PopupItem(Icons.Outlined.HelpOutline, "Help & support", c) {
                    uriHandler.openUri("https://support.anthropic.com")
                    onDismiss()
                }
                PopupItem(Icons.Outlined.OpenInNew, "Claude on the web", c) {
                    uriHandler.openUri("https://claude.ai")
                    onDismiss()
                }

                HorizontalDivider(color = c.bg2, thickness = 1.dp)

                PopupItem(Icons.Outlined.Logout, "Sign out", c, isDestructive = true) {
                    showSignOutDialog = true
                }

                Spacer(Modifier.height(4.dp))
            }
        }
    }
}

@Composable
private fun PopupItem(
    icon: ImageVector,
    label: String,
    c: ClaudeColors,
    isDestructive: Boolean = false,
    onClick: () -> Unit,
) {
    val color = if (isDestructive) Color(0xFF8C2A12) else c.ink
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon, contentDescription = label, tint = if (isDestructive) color else c.muted, modifier = Modifier.size(18.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = color)
    }
}
