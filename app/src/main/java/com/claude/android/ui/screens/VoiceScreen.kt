package com.claude.android.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.claude.android.ui.theme.*
import com.claude.android.ui.viewmodel.ChatViewModel
import java.util.Locale
import androidx.compose.ui.graphics.vector.ImageVector as VI

private enum class VoiceState { IDLE, LISTENING, THINKING, SPEAKING }

@Composable
fun VoiceScreen(onBack: () -> Unit) {
    val c = LocalClaudeColors.current
    val context = LocalContext.current
    val vm: ChatViewModel = viewModel()
    val chatState by vm.state.collectAsState()

    var voiceState  by remember { mutableStateOf(VoiceState.IDLE) }
    var transcript  by remember { mutableStateOf("") }
    var spokenReply by remember { mutableStateOf("") }
    var tts         by remember { mutableStateOf<TextToSpeech?>(null) }
    var recognizer  by remember { mutableStateOf<SpeechRecognizer?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) voiceState = VoiceState.LISTENING
    }

    // Init TTS once
    LaunchedEffect(Unit) {
        vm.init(null)
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
            }
        }
    }

    // Watch for assistant reply to speak it
    LaunchedEffect(chatState.messages) {
        val last = chatState.messages.lastOrNull()
        if (last != null && last.role == com.claude.android.data.model.Role.ASSISTANT && !last.isStreaming && last.content.isNotBlank()) {
            val reply = last.content
            if (reply != spokenReply) {
                spokenReply = reply
                voiceState = VoiceState.SPEAKING
                tts?.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "voice_reply")
            }
        }
    }

    // Poll TTS speaking state
    LaunchedEffect(voiceState) {
        if (voiceState == VoiceState.SPEAKING) {
            while (tts?.isSpeaking == true) {
                kotlinx.coroutines.delay(300)
            }
            if (voiceState == VoiceState.SPEAKING) voiceState = VoiceState.IDLE
        }
    }

    // Watch streaming state
    LaunchedEffect(chatState.isStreaming) {
        if (chatState.isStreaming) voiceState = VoiceState.THINKING
    }

    DisposableEffect(Unit) {
        onDispose {
            tts?.stop(); tts?.shutdown()
            recognizer?.destroy()
        }
    }

    fun startListening() {
        voiceState = VoiceState.LISTENING
        transcript = ""
        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(context).also { sr ->
            sr.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(p: Bundle?) {}
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(v: Float) {}
                override fun onBufferReceived(b: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onPartialResults(r: Bundle?) {
                    val partial = r?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull() ?: return
                    transcript = partial
                }
                override fun onResults(r: Bundle?) {
                    val text = r?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull() ?: return
                    transcript = text
                    voiceState = VoiceState.THINKING
                    vm.sendMessage(text)
                }
                override fun onError(code: Int) {
                    voiceState = VoiceState.IDLE
                    transcript = "Didn't catch that — tap to try again."
                }
                override fun onEvent(t: Int, p: Bundle?) {}
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            }
            sr.startListening(intent)
        }
    }

    val infinite = rememberInfiniteTransition(label = "voice")
    val orbScale by infinite.animateFloat(
        1f, 1.05f,
        infiniteRepeatable(tween(2800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "orb",
    )
    val ringScale by infinite.animateFloat(1f, 1.35f,
        infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "r1")
    val ringAlpha by infinite.animateFloat(0.4f, 0f,
        infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "r1a")

    val micRing by infinite.animateFloat(0.96f, 1.45f,
        infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing)), label = "vring")
    val micRingAlpha by infinite.animateFloat(1f, 0f,
        infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing)), label = "vra")

    Column(modifier = Modifier.fillMaxSize().background(c.bg)) {
        Row(
            modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { tts?.stop(); recognizer?.destroy(); onBack() }) {
                Icon(Icons.Outlined.ArrowBack, "Back", tint = c.ink2)
            }
            Text(
                when (voiceState) {
                    VoiceState.IDLE      -> "Voice"
                    VoiceState.LISTENING -> "Listening…"
                    VoiceState.THINKING  -> "Thinking…"
                    VoiceState.SPEAKING  -> "Speaking…"
                },
                fontFamily = InstrumentSerif,
                fontSize = 18.sp,
                color = c.ink,
                modifier = Modifier.weight(1f).padding(start = 4.dp),
            )
        }

        Column(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (voiceState != VoiceState.IDLE) {
                    Box(
                        modifier = Modifier
                            .size(220.dp)
                            .graphicsLayer(scaleX = ringScale, scaleY = ringScale, alpha = ringAlpha)
                            .clip(CircleShape)
                            .border(2.dp, c.accent.copy(alpha = 0.3f), CircleShape),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .graphicsLayer(scaleX = if (voiceState != VoiceState.IDLE) orbScale else 1f, scaleY = if (voiceState != VoiceState.IDLE) orbScale else 1f)
                        .shadow(32.dp, CircleShape, ambientColor = Accent.copy(alpha = 0.4f), spotColor = Accent.copy(alpha = 0.4f))
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0xFFEFD9CD), Color(0xFFC96442), Color(0xFF6B2D17)),
                                radius = 360f,
                            )
                        ),
                )
            }

            Spacer(Modifier.height(36.dp))

            val displayText = when {
                transcript.isNotBlank() -> "\"$transcript\""
                voiceState == VoiceState.IDLE -> "Tap the mic to start"
                voiceState == VoiceState.THINKING -> "Thinking…"
                voiceState == VoiceState.SPEAKING -> spokenReply.take(80).let { if (spokenReply.length > 80) "$it…" else it }
                else -> ""
            }
            Text(
                displayText,
                fontFamily = if (transcript.isNotBlank()) InstrumentSerif else GeistSans,
                fontSize = if (transcript.isNotBlank()) 22.sp else 16.sp,
                lineHeight = 28.sp,
                textAlign = TextAlign.Center,
                color = c.ink,
                modifier = Modifier.padding(horizontal = 32.dp),
            )

            Spacer(Modifier.height(8.dp))
            Text(
                when (voiceState) {
                    VoiceState.LISTENING -> "Speak now"
                    VoiceState.SPEAKING  -> "Speaking · Aria"
                    else -> ""
                },
                style = MaterialTheme.typography.bodySmall,
                color = c.muted,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            VoiceActionButton(icon = Icons.Outlined.TextFields, onClick = {}) // future: switch to text
            Box(contentAlignment = Alignment.Center) {
                if (voiceState == VoiceState.LISTENING) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .graphicsLayer(scaleX = micRing, scaleY = micRing, alpha = micRingAlpha)
                            .clip(CircleShape)
                            .border(2.dp, c.accent.copy(0.4f), CircleShape),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(
                            if (voiceState == VoiceState.LISTENING)
                                Brush.verticalGradient(listOf(Color(0xFFD8775B), Color(0xFFC96442)))
                            else
                                Brush.verticalGradient(listOf(c.surface, c.surface))
                        )
                        .border(1.dp, if (voiceState == VoiceState.LISTENING) Color.Transparent else c.bg2, CircleShape)
                        .clickable(enabled = voiceState == VoiceState.IDLE || voiceState == VoiceState.LISTENING) {
                            if (voiceState == VoiceState.LISTENING) {
                                recognizer?.stopListening()
                                voiceState = VoiceState.IDLE
                            } else {
                                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                if (SpeechRecognizer.isRecognitionAvailable(context)) startListening()
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        if (voiceState == VoiceState.LISTENING) Icons.Outlined.Stop else Icons.Outlined.Mic,
                        "Mic",
                        tint = if (voiceState == VoiceState.LISTENING) Color.White else c.ink2,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
            VoiceActionButton(icon = Icons.Outlined.Close, onClick = { tts?.stop(); recognizer?.destroy(); onBack() })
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
