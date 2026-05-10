package com.claude.wear.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.*

private val Coral = Color(0xFFC96442)
private val CoralLight = Color(0xFFEFD9CD)
private val Ink = Color(0xFFF4EFE6)
private val InkMuted = Color(0xFFF4EFE6).copy(alpha = 0.7f)
private val BgDark = Color(0xFF0A0907)

@Composable
fun IdleScreen(onReply: () -> Unit, onWake: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                "SAT · MAY 9",
                color = InkMuted,
                fontSize = 10.sp,
                letterSpacing = 0.5.sp,
            )
            Text(
                "9:41",
                color = Ink,
                fontSize = 40.sp,
                fontWeight = FontWeight.Light,
                lineHeight = 44.sp,
            )
            Spacer(Modifier.height(2.dp))
            // Notification pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(Coral.copy(alpha = 0.18f))
                    .border(1.dp, Coral.copy(alpha = 0.4f), RoundedCornerShape(100.dp))
                    .clickable(onClick = onReply)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(Modifier.size(5.dp).clip(CircleShape).background(Coral))
                Text("Claude · 2 replies", color = CoralLight, fontSize = 10.sp)
            }
            Spacer(Modifier.height(4.dp))
            // Quick actions
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                // Mic
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Coral)
                        .clickable(onClick = onWake),
                    contentAlignment = Alignment.Center,
                ) { Text("🎤", fontSize = 12.sp) }
                // Sparkle
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Ink.copy(alpha = 0.08f)),
                    contentAlignment = Alignment.Center,
                ) { Text("✦", color = CoralLight, fontSize = 11.sp) }
                // Book
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Ink.copy(alpha = 0.08f)),
                    contentAlignment = Alignment.Center,
                ) { Text("📖", fontSize = 11.sp) }
            }
        }
    }
}

@Composable
fun ReplyScreen(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(22.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // Claude header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Coral),
                    contentAlignment = Alignment.Center,
                ) { Text("✦", color = Color.White, fontSize = 8.sp) }
                Text("Claude · now", color = InkMuted, fontSize = 10.sp)
            }

            Spacer(Modifier.height(2.dp))

            Text(
                "Tomorrow at 2 works for both. Want me to send a hold?",
                color = Ink,
                fontSize = 12.sp,
                lineHeight = 16.sp,
            )

            Spacer(Modifier.weight(1f))

            // Actions
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Send button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(100.dp))
                        .background(Coral)
                        .clickable {}
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Send", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                }
                // Mic button
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Ink.copy(alpha = 0.08f))
                        .clickable {},
                    contentAlignment = Alignment.Center,
                ) { Text("🎤", fontSize = 11.sp) }
            }
        }
    }
}

@Composable
fun ListeningScreen(onBack: () -> Unit) {
    val infinite = rememberInfiniteTransition(label = "listen")
    val barHeights = (0 until 5).map { i ->
        infinite.animateFloat(
            0.5f, 1.0f,
            infiniteRepeatable(tween(800 + i * 60, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "bar$i",
        )
    }
    val baseHeights = listOf(10, 16, 22, 18, 12)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    listOf(Color(0xFF6B2D17), Color(0xFF1F0E08)),
                    radius = 300f,
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            Text(
                "LISTENING",
                color = InkMuted,
                fontSize = 9.sp,
                letterSpacing = 1.sp,
                fontWeight = FontWeight.Medium,
            )

            // Visualizer bars
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height(28.dp),
            ) {
                baseHeights.forEachIndexed { i, h ->
                    val anim by barHeights[i]
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height((h * anim).dp)
                            .clip(RoundedCornerShape(100.dp))
                            .background(
                                Brush.verticalGradient(listOf(CoralLight, Coral))
                            ),
                    )
                }
            }

            Text(
                "\"Set a reminder for the meeting.\"",
                color = Ink,
                fontSize = 13.sp,
                lineHeight = 17.sp,
                textAlign = TextAlign.Center,
                fontStyle = FontStyle.Italic,
            )
        }
    }
}
