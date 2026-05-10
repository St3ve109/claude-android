package com.claude.android.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.claude.android.ui.theme.*
import com.claude.android.ui.viewmodel.LoginViewModel

@Composable
fun LoginScreen(onSuccess: () -> Unit) {
    val vm: LoginViewModel = viewModel()
    val state by vm.state.collectAsState()
    val uriHandler = LocalUriHandler.current
    var showKey by remember { mutableStateOf(false) }
    var showHelp by remember { mutableStateOf(false) }

    LaunchedEffect(state.success) {
        if (state.success) onSuccess()
    }

    val c = LocalClaudeColors.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Logo
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(c.accent),
                contentAlignment = Alignment.Center,
            ) {
                Text("✦", color = Color.White, fontSize = 28.sp)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "Welcome to Claude",
                    fontFamily = InstrumentSerif,
                    fontSize = 32.sp,
                    color = c.ink,
                    lineHeight = 36.sp,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Enter your Anthropic API key to get started.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.muted,
                    textAlign = TextAlign.Center,
                )
            }

            // API key field
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("API Key", style = MaterialTheme.typography.labelLarge, color = c.ink2)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(c.surface)
                        .border(
                            1.dp,
                            if (state.error != null) Color(0xFFC0392B) else c.bg2,
                            RoundedCornerShape(14.dp),
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    BasicTextField(
                        value = state.apiKey,
                        onValueChange = vm::onKeyChange,
                        modifier = Modifier.weight(1f),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = c.ink,
                            fontFamily = GeistMono,
                        ),
                        visualTransformation = if (showKey) VisualTransformation.None
                                               else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(onDone = { vm.submit() }),
                        decorationBox = { inner ->
                            if (state.apiKey.isEmpty()) {
                                Text(
                                    "sk-ant-api03-…",
                                    color = c.muted,
                                    fontFamily = GeistMono,
                                    fontSize = 13.sp,
                                )
                            }
                            inner()
                        },
                        singleLine = true,
                    )
                    IconButton(
                        onClick = { showKey = !showKey },
                        modifier = Modifier.size(24.dp),
                    ) {
                        Icon(
                            if (showKey) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (showKey) "Hide" else "Show",
                            tint = c.muted,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                AnimatedVisibility(visible = state.error != null) {
                    Text(
                        state.error ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFC0392B),
                    )
                }
            }

            // Continue button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (state.isLoading) c.muted2 else c.accent)
                    .clickable(enabled = !state.isLoading) { vm.submit() }
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (state.isLoading) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color.White,
                            strokeWidth = 2.dp,
                        )
                        Text(
                            "Verifying…",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                        )
                    }
                } else {
                    Text(
                        "Continue",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                    )
                }
            }

            // Get API key link
            Text(
                "Get an API key at console.anthropic.com",
                style = MaterialTheme.typography.bodySmall,
                color = c.accent,
                modifier = Modifier.clickable {
                    uriHandler.openUri("https://console.anthropic.com/settings/keys")
                },
            )

            // Help accordion
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(c.surface)
                    .border(1.dp, c.bg2, RoundedCornerShape(12.dp)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showHelp = !showHelp }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "What is an API key?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.ink,
                    )
                    Icon(
                        if (showHelp) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        null,
                        tint = c.muted,
                        modifier = Modifier.size(18.dp),
                    )
                }
                AnimatedVisibility(visible = showHelp) {
                    Text(
                        "An API key lets this app talk to Claude on your behalf. " +
                        "It's linked to your Anthropic account and billed per use. " +
                        "Your key is stored only on this device and never sent anywhere except Anthropic's servers.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.muted,
                        modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                        lineHeight = 18.sp,
                    )
                }
            }
        }
    }
}
