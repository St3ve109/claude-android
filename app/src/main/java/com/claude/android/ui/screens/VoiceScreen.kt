package com.claude.android.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.claude.android.ui.theme.*
import androidx.compose.ui.graphics.vector.ImageVector as VI

@Composable
fun VoiceScreen(onBack: () -> Unit) {
    val c = LocalClaudeColors.current
    val infinite = rememberInfiniteTransition(label = "voice")
    val orbScale by infinite.animateFloat(
        1f, 1.04f,
        infiniteRepeatable(tween(3400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "orb",
    )
    val ring1 by infinite.animateFloat(1f, 1.3f, infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "r1")
    val ring1Alpha by infinite.animateFloat(0.4f, 0f, infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "r1a")

    Column(
        modifier = Modifier.fillMaxSize().background(c.bg),
    ) {
        // Top bar
        Row(
            modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, "Back", tint = c.ink2) }
            Text(
                "Voice",
                fontFamily = InstrumentSerif,
                fontSize = 18.sp,
                color = c.ink,
                modifier = Modifier.weight(1f).padding(start = 4.dp),
            )
            IconButton(onClick = {}) { Icon(Icons.Outlined.MoreVert, "More", tint = c.ink2) }
        }

        // Orb area
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(contentAlignment = Alignment.Center) {
                // Outer ring
                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .graphicsLayer(scaleX = ring1, scaleY = ring1, alpha = ring1Alpha)
                        .clip(CircleShape)
                        .border(2.dp, c.accent.copy(alpha = 0.3f), CircleShape),
                )
                // Orb
                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .graphicsLayer(scaleX = orbScale, scaleY = orbScale)
                        .shadow(
                            elevation = 40.dp,
                            shape = CircleShape,
                            ambientColor = Accent.copy(alpha = 0.45f),
                            spotColor = Accent.copy(alpha = 0.45f),
                        )
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0xFFEFD9CD), Color(0xFFC96442), Color(0xFF6B2D17)),
                                radius = 400f,
                            )
                        ),
                )
            }

            Spacer(Modifier.height(32.dp))

            Text(
                "\"Read me the gist of the Q3 board memo.\"",
                fontFamily = InstrumentSerif,
                fontSize = 26.sp,
                lineHeight = 32.sp,
                textAlign = TextAlign.Center,
                color = c.ink,
                modifier = Modifier.padding(horizontal = 32.dp),
            )

            Spacer(Modifier.height(12.dp))

            Text("Speaking · Aria", style = MaterialTheme.typography.bodySmall, color = c.muted)
        }

        // Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            VoiceActionButton(icon = Icons.Outlined.Edit, onClick = {})
            Box(contentAlignment = Alignment.Center) {
                // Pulsing ring
                val ring by infinite.animateFloat(0.96f, 1.45f, infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing)), label = "vring")
                val rAlpha by infinite.animateFloat(1f, 0f, infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing)), label = "vra")
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .graphicsLayer(scaleX = ring, scaleY = ring, alpha = rAlpha)
                        .clip(CircleShape)
                        .border(2.dp, c.accent.copy(0.4f), CircleShape),
                )
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(Color(0xFFD8775B), Color(0xFFC96442))))
                        .clickable {},
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.Mic, "Mic", tint = Color.White, modifier = Modifier.size(28.dp))
                }
            }
            VoiceActionButton(icon = Icons.Outlined.Close, onClick = onBack)
        }
    }
}

@Composable
private fun VoiceActionButton(icon: VI, onClick: () -> Unit) {
    val c = LocalClaudeColors.current
    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(c.bg2)
            .border(1.dp, c.bg2, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, tint = c.ink2, modifier = Modifier.size(20.dp))
    }
}
