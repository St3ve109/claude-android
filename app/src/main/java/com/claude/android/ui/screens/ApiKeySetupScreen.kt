package com.claude.android.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
fun ApiKeySetupScreen(
    userName: String,
    userEmail: String,
    onSuccess: () -> Unit,
) {
    val vm: LoginViewModel = viewModel()
    val state by vm.state.collectAsState()
    val uriHandler = LocalUriHandler.current
    var showKey by remember { mutableStateOf(false) }

    // Persist Google profile to DataStore as soon as screen loads
    LaunchedEffect(userEmail, userName) {
        if (userEmail.isNotBlank()) vm.saveUserProfile(userEmail, userName)
    }

    LaunchedEffect(state.success) {
        if (state.success) onSuccess()
    }

    val c = LocalClaudeColors.current
    val initials = userName.split(" ").mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("")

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
            // User avatar
            Box(
                modifier = Modifier.size(64.dp).clip(CircleShape).background(c.accent),
                contentAlignment = Alignment.Center,
            ) {
                Text(initials.ifEmpty { "?" }, fontFamily = InstrumentSerif, fontSize = 24.sp, color = Color.White)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Hello, $userName", fontFamily = InstrumentSerif, fontSize = 28.sp, color = c.ink)
                Text(userEmail, style = MaterialTheme.typography.bodySmall, color = c.muted)
                Spacer(Modifier.height(4.dp))
                Text(
                    "One last step — connect your Anthropic API key to start using Claude.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.muted,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp,
                )
            }

            // API key input
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Anthropic API Key", style = MaterialTheme.typography.labelLarge, color = c.ink2)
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
                                Text("sk-ant-api03-…", color = c.muted, fontFamily = GeistMono, fontSize = 13.sp)
                            }
                            inner()
                        },
                        singleLine = true,
                    )
                    IconButton(onClick = { showKey = !showKey }, modifier = Modifier.size(24.dp)) {
                        Icon(
                            if (showKey) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = null,
                            tint = c.muted,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                AnimatedVisibility(visible = state.error != null) {
                    Text(state.error ?: "", style = MaterialTheme.typography.bodySmall, color = Color(0xFFC0392B))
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
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                        Text("Verifying…", style = MaterialTheme.typography.titleSmall, color = Color.White)
                    }
                } else {
                    Text("Get started", style = MaterialTheme.typography.titleSmall, color = Color.White)
                }
            }

            Text(
                "Get your free API key at console.anthropic.com",
                style = MaterialTheme.typography.bodySmall,
                color = c.accent,
                modifier = Modifier.clickable {
                    uriHandler.openUri("https://console.anthropic.com/settings/keys")
                },
            )
        }
    }
}
