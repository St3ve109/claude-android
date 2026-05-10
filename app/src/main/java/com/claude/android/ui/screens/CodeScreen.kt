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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.claude.android.R
import com.claude.android.ui.components.Composer
import com.claude.android.ui.theme.*

private data class CodeLine(val num: Int, val text: String, val isComment: Boolean = false, val isAdded: Boolean = false)

@Composable
fun CodeScreen(onBack: () -> Unit) {
    val c = LocalClaudeColors.current
    val tabs = listOf("Diff", "Files (3)", "Run")
    var activeTab by remember { mutableStateOf("Diff") }
    var composerText by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(c.bg)) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, "Back", tint = c.ink2) }
            Text("checkout/route.ts", modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                style = MaterialTheme.typography.titleMedium, color = c.ink, maxLines = 1)
            IconButton(onClick = {}) { Icon(Icons.Outlined.MoreVert, "More", tint = c.ink2) }
        }

        // Tabs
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
                ) { Text(tab, style = MaterialTheme.typography.labelLarge, color = if (active) c.bg else c.muted) }
            }
        }

        // Code area
        when (activeTab) {
            "Diff" -> DiffView(Modifier.weight(1f))
            "Files (3)" -> FilesView(Modifier.weight(1f))
            "Run" -> RunView(Modifier.weight(1f))
        }

        Composer(
            value = composerText,
            onValueChange = { composerText = it },
            onSend = { composerText = "" },
            placeholder = "Ask Claude Code…",
        )
    }
}

@Composable
private fun DiffView(modifier: Modifier) {
    val lines = listOf(
        CodeLine(1, "// app/api/checkout/route.ts", isComment = true),
        CodeLine(2, "export async function POST(req: Request) {"),
        CodeLine(3, "  const { items } = await req.json();"),
        CodeLine(4, "  const total = items.reduce((s, i) =>"),
        CodeLine(5, "    s + i.price * i.qty, 0);", isAdded = true),
        CodeLine(6, "  return Response.json({ total });", isAdded = true),
        CodeLine(7, "}"),
    )
    Column(
        modifier = modifier
            .background(Color(0xFF1F1D1A))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        lines.forEach { line ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (line.isAdded) Modifier.background(Color(0x1A5A7A4F)) else Modifier)
                    .padding(vertical = 1.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    line.num.toString(),
                    color = Color(0x5AF4EFE6),
                    fontFamily = GeistMono,
                    fontSize = 12.sp,
                    modifier = Modifier.width(20.dp),
                )
                if (line.isAdded) Text("+", color = Color(0xFF5A7A4F), fontFamily = GeistMono, fontSize = 12.sp)
                Text(
                    line.text,
                    color = if (line.isComment) Color(0xFF9A948A) else Color(0xFFF4EFE6),
                    fontFamily = GeistMono,
                    fontSize = 12.5.sp,
                    lineHeight = 20.sp,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        // Claude suggestion
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0x2EC96442))
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.mipmap.ic_launcher_round),
                contentDescription = null,
                modifier = Modifier.size(16.dp).clip(RoundedCornerShape(4.dp)),
            )
            Text(
                "Added the checkout endpoint. Want me to wire the cart store next?",
                color = Color(0xFFEFD9CD),
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
        }
    }
}

@Composable
private fun FilesView(modifier: Modifier) {
    val c = LocalClaudeColors.current
    Column(
        modifier = modifier.background(Color(0xFF1F1D1A)).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        listOf(
            "app/api/checkout/route.ts" to "Modified",
            "lib/cart/store.ts" to "Modified",
            "types/cart.d.ts" to "Added",
        ).forEach { (file, status) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0x14F4EFE6))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(file, color = Color(0xFFF4EFE6), fontFamily = GeistMono, fontSize = 12.sp)
                Text(status, color = if (status == "Added") Color(0xFF5A7A4F) else Color(0xFFC96442), fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun RunView(modifier: Modifier) {
    Column(
        modifier = modifier.background(Color(0xFF1F1D1A)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("▶ npm run build", color = Color(0xFF9A948A), fontFamily = GeistMono, fontSize = 12.sp)
        Spacer(Modifier.height(4.dp))
        Text("✓ Compiled successfully in 1.2s", color = Color(0xFF5A7A4F), fontFamily = GeistMono, fontSize = 12.sp)
        Text("✓ Type checking passed", color = Color(0xFF5A7A4F), fontFamily = GeistMono, fontSize = 12.sp)
        Text("✓ 3 files changed", color = Color(0xFFF4EFE6), fontFamily = GeistMono, fontSize = 12.sp)
    }
}
