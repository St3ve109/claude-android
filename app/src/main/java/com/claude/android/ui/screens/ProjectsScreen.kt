package com.claude.android.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.claude.android.data.model.Project
import com.claude.android.data.model.ProjectIcon
import com.claude.android.data.model.SampleData
import com.claude.android.ui.theme.*

@Composable
fun ProjectsScreen(onBack: () -> Unit) {
    val c = LocalClaudeColors.current

    Column(modifier = Modifier.fillMaxSize().background(c.bg)) {
        // Header with back
        Row(
            modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, "Back", tint = c.ink2) }
            Text(
                "Projects",
                fontFamily = InstrumentSerif,
                fontSize = 30.sp,
                color = c.ink,
                modifier = Modifier.weight(1f).padding(start = 8.dp),
            )
            IconButton(onClick = {}) { Icon(Icons.Outlined.Add, "New", tint = c.ink2) }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            item {
                // New project CTA
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(c.accentSoft)
                        .clickable {}
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(Icons.Outlined.Add, "New", tint = c.accentInk, modifier = Modifier.size(18.dp))
                    Text("New project", style = MaterialTheme.typography.titleSmall, color = c.accentInk)
                }
                Spacer(Modifier.height(8.dp))
            }

            items(SampleData.projects) { project ->
                ProjectItem(project = project)
            }
        }
    }
}

@Composable
private fun ProjectItem(project: Project) {
    val c = LocalClaudeColors.current
    val icon = when (project.icon) {
        ProjectIcon.SPARKLE -> Icons.Outlined.AutoAwesome
        ProjectIcon.BOOK -> Icons.Outlined.MenuBook
        ProjectIcon.EDIT -> Icons.Outlined.Edit
        ProjectIcon.GRID -> Icons.Outlined.GridView
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable {}
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(project.swatchColor)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, project.name, tint = c.ink, modifier = Modifier.size(18.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(project.name, style = MaterialTheme.typography.titleSmall, color = c.ink)
            val sub = buildString {
                append("${project.chatCount} chats")
                if (project.fileCount > 0) append(" · ${project.fileCount} files")
            }
            Text(sub, style = MaterialTheme.typography.bodySmall, color = c.muted)
        }
        Icon(Icons.Outlined.ChevronRight, null, tint = c.muted2, modifier = Modifier.size(16.dp))
    }
}
