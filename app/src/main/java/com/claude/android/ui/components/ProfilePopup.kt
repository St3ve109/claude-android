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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.claude.android.ui.theme.*

@Composable
fun ProfilePopup(onDismiss: () -> Unit, onNavigateToSettings: () -> Unit) {
    val c = LocalClaudeColors.current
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
                    .width(260.dp)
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
                        Text("A", fontFamily = InstrumentSerif, fontSize = 20.sp, color = Color.White)
                    }
                    Column {
                        Text("Avery Chen", style = MaterialTheme.typography.titleMedium, color = c.ink)
                        Text("avery.chen@studio.co", style = MaterialTheme.typography.bodySmall, color = c.muted)
                        Text("Pro plan", style = MaterialTheme.typography.labelSmall, color = c.accent)
                    }
                }

                HorizontalDivider(color = c.bg2, thickness = 1.dp)

                PopupItem(Icons.Outlined.Person, "Your profile", c) {}
                PopupItem(Icons.Outlined.Settings, "Settings", c) { onNavigateToSettings(); onDismiss() }
                PopupItem(Icons.Outlined.WorkspacePremium, "Upgrade plan", c) {}
                PopupItem(Icons.Outlined.HelpOutline, "Help & support", c) {}

                HorizontalDivider(color = c.bg2, thickness = 1.dp)

                PopupItem(Icons.Outlined.Logout, "Sign out", c, isDestructive = true) {}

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
