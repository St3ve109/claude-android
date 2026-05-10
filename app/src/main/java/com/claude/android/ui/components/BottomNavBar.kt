package com.claude.android.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.claude.android.ui.navigation.Screen
import com.claude.android.ui.theme.*

private val tabs = listOf(
    Triple(Screen.Home.route, Icons.Outlined.Home, "Home"),
    Triple(Screen.Chat.route, Icons.Outlined.ChatBubbleOutline, "Chat"),
    Triple(Screen.Library.route, Icons.Outlined.MenuBook, "Library"),
    Triple(Screen.Settings.route, Icons.Outlined.Person, "You"),
)

@Composable
fun BottomNavBar(currentRoute: String?, onNavigate: (String) -> Unit) {
    val c = LocalClaudeColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(c.bg)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .navigationBarsPadding(),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        tabs.forEach { (route, icon, label) ->
            NavTab(
                icon = icon,
                label = label,
                selected = currentRoute == route || currentRoute?.startsWith("$route?") == true,
                onClick = { onNavigate(route) },
            )
        }
    }
}

@Composable
private fun NavTab(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val c = LocalClaudeColors.current
    val iconColor by animateColorAsState(
        if (selected) c.ink else c.muted,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
    )
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(56.dp, 28.dp)
                        .clip(RoundedCornerShape(100.dp))
                        .background(c.accentSoft),
                )
            }
            Icon(icon, contentDescription = label, tint = iconColor, modifier = Modifier.size(22.dp))
        }
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = iconColor,
        )
    }
}
