package com.claude.android.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.claude.android.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun HeyClaudeOverlay(
    transcript: String = "",
    hints: List<String> = emptyList(),
    onClose: () -> Unit,
    onTextInput: (String) -> Unit = {},
) {
    val infinite = rememberInfiniteTransition(label = "hc")
    val rotation1 by infinite.animateFloat(0f, 360f, infiniteRepeatable(tween(4500, easing = LinearEasing)), label = "r1")
    val rotation2 by infinite.animateFloat(360f, 0f, infiniteRepeatable(tween(6500, easing = LinearEasing)), label = "r2")

    // Visualizer bar animations
    val barHeights = (0 until 10).map { i ->
        infinite.animateFloat(
            0.45f, 1.15f,
            infiniteRepeatable(tween(900 + i * 30, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "bar$i",
        )
    }

    // Listening pulse
    val dotScale by infinite.animateFloat(
        1f, 0.7f,
        infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "dot",
    )

    // Text input state
    var showInput by remember { mutableStateOf(false) }
    var inputText by remember { mutableStateOf("") }

    // Animated transcript
    var displayedTranscript by remember { mutableStateOf("") }
    LaunchedEffect(transcript) {
        if (transcript.isEmpty()) { displayedTranscript = ""; return@LaunchedEffect }
        displayedTranscript = ""
        transcript.forEachIndexed { i, _ ->
            delay(38)
            displayedTranscript = transcript.take(i + 1)
        }
    }

    val c = LocalClaudeColors.current
    val coralColors = listOf(
        Color(0xFFC96442), Color(0xFFEFD9CD), Color(0xFFC96442),
        Color(0xFF6B2D17), Color(0xFFD8775B), Color(0xFFEFD9CD), Color(0xFFC96442),
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onClose),
    ) {
        // Edge lighting canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val maxR = size.maxDimension * 0.85f
            rotate(rotation1, Offset(size.width / 2, size.height / 2)) {
                drawCircle(
                    brush = Brush.sweepGradient(coralColors, center = Offset(size.width / 2, size.height / 2)),
                    radius = maxR,
                    alpha = 0.85f,
                    blendMode = BlendMode.Screen,
                )
            }
            rotate(rotation2, Offset(size.width / 2, size.height / 2)) {
                drawCircle(
                    brush = Brush.sweepGradient(coralColors.reversed(), center = Offset(size.width / 2, size.height / 2)),
                    radius = maxR * 0.85f,
                    alpha = 0.55f,
                    blendMode = BlendMode.Screen,
                )
            }
        }

        // Dark tint overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0x4D000000),
                            Color(0x8C000000),
                            Color(0xB3000000),
                        ),
                        radius = Float.POSITIVE_INFINITY,
                    )
                ),
        )

        // Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(22.dp)
                .statusBarsPadding()
                .navigationBarsPadding()
                .clickable(enabled = false, onClick = {}),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // Listening pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(Color(0x8C1F1D1A))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(c.accent)
                        .graphicsLayer(scaleX = dotScale, scaleY = dotScale),
                )
                Text("Listening", color = Color.White, fontSize = 13.sp, fontFamily = GeistFont)
            }

            Spacer(Modifier.height(32.dp))

            // Transcript
            if (showInput) {
                BasicTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x26FFFFFF))
                        .border(1.dp, Color(0x26FFFFFF), RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White, fontSize = 20.sp),
                    decorationBox = { inner ->
                        if (inputText.isEmpty()) Text("Type your message…", color = Color(0xB3FFFFFF), fontSize = 20.sp, fontFamily = GeistFont)
                        inner()
                    },
                    maxLines = 4,
                )
            } else {
                Text(
                    text = if (displayedTranscript.isNotEmpty()) displayedTranscript
                           else "Hi Avery — what can I help with?",
                    fontFamily = InstrumentSerif,
                    fontSize = 26.sp,
                    lineHeight = 32.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
            }

            Spacer(Modifier.height(24.dp))

            // Audio visualizer
            if (!showInput) {
                Row(
                    modifier = Modifier.height(48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    val barBaseHeights = listOf(14, 22, 32, 44, 36, 26, 18, 30, 22, 14)
                    barBaseHeights.forEachIndexed { i, h ->
                        val anim by barHeights[i]
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height((h * anim).dp)
                                .clip(RoundedCornerShape(100.dp))
                                .background(
                                    Brush.verticalGradient(listOf(Color(0xFFEFD9CD), Color(0xFFC96442)))
                                ),
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
            }

            // Hint chips
            if (hints.isNotEmpty() && !showInput) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    hints.forEach { hint ->
                        Box(
                            modifier = Modifier
                                .padding(4.dp)
                                .clip(RoundedCornerShape(100.dp))
                                .background(Color(0x14FFFFFF))
                                .border(1.dp, Color(0x1AFFFFFF), RoundedCornerShape(100.dp))
                                .clickable {}
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                        ) {
                            Text(hint, color = Color(0xEBFFFFFF), fontSize = 12.5.sp, fontFamily = GeistFont)
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }

            // Actions row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Keyboard / Done
                HcButton(
                    onClick = { showInput = !showInput; if (!showInput) onTextInput(inputText) },
                    size = 52,
                ) {
                    Icon(
                        if (showInput) Icons.Outlined.Check else Icons.Outlined.Keyboard,
                        contentDescription = if (showInput) "Done" else "Keyboard",
                        tint = Color.White, modifier = Modifier.size(20.dp),
                    )
                }

                // Mic (primary)
                Box(contentAlignment = Alignment.Center) {
                    // Pulsing rings
                    val ring1 by infinite.animateFloat(0.96f, 1.45f, infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing)), label = "ring1")
                    val ringAlpha1 by infinite.animateFloat(1f, 0f, infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing)), label = "ringA1")
                    val ring2 by infinite.animateFloat(0.96f, 1.45f, infiniteRepeatable(tween(1600, delayMillis = 800, easing = FastOutSlowInEasing)), label = "ring2")
                    val ringAlpha2 by infinite.animateFloat(1f, 0f, infiniteRepeatable(tween(1600, delayMillis = 800, easing = FastOutSlowInEasing)), label = "ringA2")
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .graphicsLayer(scaleX = ring1, scaleY = ring1, alpha = ringAlpha1)
                            .clip(CircleShape)
                            .border(2.dp, Color(0x66D8775B), CircleShape),
                    )
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .graphicsLayer(scaleX = ring2, scaleY = ring2, alpha = ringAlpha2)
                            .clip(CircleShape)
                            .border(2.dp, Color(0x66D8775B), CircleShape),
                    )
                    HcButton(
                        onClick = {},
                        size = 76,
                        isPrimary = true,
                    ) {
                        Icon(Icons.Outlined.Mic, "Listening", tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                }

                // Dismiss
                HcButton(onClick = onClose, size = 52) {
                    Icon(Icons.Outlined.Close, "Dismiss", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun HcButton(
    onClick: () -> Unit,
    size: Int,
    isPrimary: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(
                if (isPrimary)
                    Brush.verticalGradient(listOf(Color(0xFFD8775B), Color(0xFFC96442)))
                else
                    Brush.linearGradient(listOf(Color(0x1AFFFFFF), Color(0x1AFFFFFF)))
            )
            .then(
                if (isPrimary) Modifier
                else Modifier.border(1.dp, Color(0x1AFFFFFF), CircleShape)
            )
            .then(
                if (isPrimary) Modifier.boxShadow(Color(0x8CC96442), blurRadius = 40.dp, spreadRadius = (-4).dp)
                else Modifier
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

private fun Modifier.boxShadow(
    color: Color,
    blurRadius: androidx.compose.ui.unit.Dp,
    spreadRadius: androidx.compose.ui.unit.Dp,
) = this // Simplified; real shadow handled by Material elevation
