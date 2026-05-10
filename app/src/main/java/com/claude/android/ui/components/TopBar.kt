package com.claude.android.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.claude.android.ui.theme.*

@Composable
fun ClaudeTopBar(
    onMenu: () -> Unit,
    onProfile: () -> Unit,
    title: String = "Claude",
    subtitle: String = "2.5 Sonnet",
    userInitial: String = "A",
) {
    val c = LocalClaudeColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onMenu) {
            Icon(Icons.Outlined.Menu, contentDescription = "Menu", tint = c.ink2)
        }
        Spacer(Modifier.weight(1f))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(title, fontFamily = InstrumentSerif, fontSize = 18.sp, color = c.ink)
            Text("· $subtitle", fontSize = 13.sp, color = c.muted)
        }
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onProfile),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier.size(28.dp).clip(CircleShape).background(c.accent),
                contentAlignment = Alignment.Center,
            ) {
                Text(userInitial, fontFamily = InstrumentSerif, fontSize = 14.sp, color = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}

@Composable
fun ChatTopBar(title: String, onBack: () -> Unit, onMore: () -> Unit = {}) {
    val c = LocalClaudeColors.current
    Row(
        modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = c.ink2)
        }
        Text(
            title,
            modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
            style = MaterialTheme.typography.titleMedium,
            color = c.ink,
            maxLines = 1,
        )
        IconButton(onClick = onMore) {
            Icon(Icons.Outlined.MoreVert, contentDescription = "More", tint = c.ink2)
        }
    }
}
