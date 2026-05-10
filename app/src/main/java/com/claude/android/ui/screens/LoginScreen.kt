package com.claude.android.ui.screens

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.claude.android.ui.theme.*

@Composable
fun LoginScreen(
    onGoogleAccount: (email: String, name: String) -> Unit,
    onUseApiKey: () -> Unit,
) {
    val c = LocalClaudeColors.current
    val context = LocalContext.current

    val googleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.result
                val email = account?.email ?: return@rememberLauncherForActivityResult
                val name = account?.displayName
                    ?: email.substringBefore("@")
                        .replace(".", " ")
                        .split(" ")
                        .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
                onGoogleAccount(email, name)
            } catch (_: Exception) {
                onUseApiKey()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            // Logo mark
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(c.accent),
                contentAlignment = Alignment.Center,
            ) {
                Text("✦", color = Color.White, fontSize = 32.sp)
            }

            Spacer(Modifier.height(24.dp))

            Text(
                "Welcome to Claude",
                fontFamily = InstrumentSerif,
                fontSize = 34.sp,
                color = c.ink,
                lineHeight = 38.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Your personal AI assistant, always ready to help.",
                style = MaterialTheme.typography.bodyLarge,
                color = c.muted,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
            )

            Spacer(Modifier.height(36.dp))

            // Continue with Google
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.surface)
                    .border(1.dp, c.bg2, RoundedCornerShape(14.dp))
                    .clickable {
                        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                            .requestEmail()
                            .requestProfile()
                            .build()
                        val client = GoogleSignIn.getClient(context, gso)
                        client.signOut().addOnCompleteListener {
                            googleLauncher.launch(client.signInIntent)
                        }
                    }
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Google "G" logo colours
                    Box(
                        modifier = Modifier.size(20.dp).clip(CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "G",
                            fontSize = 14.sp,
                            color = Color(0xFF4285F4),
                            fontFamily = GeistSans,
                        )
                    }
                    Text(
                        "Continue with Google",
                        style = MaterialTheme.typography.titleSmall,
                        color = c.ink,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Use API key
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.accentSoft)
                    .clickable(onClick = onUseApiKey)
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "Sign in with API Key",
                    style = MaterialTheme.typography.titleSmall,
                    color = c.accentInk,
                )
            }

            Spacer(Modifier.height(28.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                listOf("Terms of Service", "·", "Privacy Policy").forEach { item ->
                    Text(
                        item,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (item == "·") c.muted2 else c.muted,
                    )
                }
            }
        }
    }
}
