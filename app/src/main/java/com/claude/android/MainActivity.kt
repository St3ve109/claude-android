package com.claude.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.claude.android.data.model.GithubRelease
import com.claude.android.ui.components.BottomNavBar
import com.claude.android.ui.components.ChatDrawer
import com.claude.android.ui.components.ClaudeTopBar
import com.claude.android.ui.components.HeyClaudeOverlay
import com.claude.android.ui.components.ProfilePopup
import com.claude.android.ui.navigation.ClaudeNavHost
import com.claude.android.ui.navigation.Screen
import com.claude.android.ui.navigation.bottomNavScreens
import com.claude.android.ui.theme.ClaudeTheme
import com.claude.android.ui.theme.LocalClaudeColors
import com.claude.android.util.UpdateChecker
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { ClaudeApp() }
    }
}

@Composable
fun ClaudeApp() {
    var darkTheme by remember { mutableStateOf(false) }
    ClaudeTheme(darkTheme = darkTheme) {
        ClaudeAppContent(
            darkTheme = darkTheme,
            onToggleDark = { darkTheme = !darkTheme },
        )
    }
}

@Composable
private fun ClaudeAppContent(darkTheme: Boolean, onToggleDark: () -> Unit) {
    val c = LocalClaudeColors.current
    val navController = rememberNavController()
    val backstackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backstackEntry?.destination?.route

    var showDrawer by remember { mutableStateOf(false) }
    var showProfilePopup by remember { mutableStateOf(false) }
    var showHeyClaudeOverlay by remember { mutableStateOf(false) }
    var updateRelease by remember { mutableStateOf<GithubRelease?>(null) }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // Check for updates on launch
    LaunchedEffect(Unit) {
        val release = UpdateChecker.checkForUpdate()
        if (release != null) updateRelease = release
    }

    val isBottomScreen = bottomNavScreens.any { it.route == currentRoute }
    val topBarScreens = listOf(Screen.Home.route, Screen.Library.route, Screen.Settings.route)
    val showTopBar = currentRoute in topBarScreens

    Box(modifier = Modifier.fillMaxSize().background(c.bg)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Status bar spacer
            Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))

            // Top bar (only on main screens)
            if (showTopBar) {
                ClaudeTopBar(
                    onMenu = { showDrawer = true },
                    onProfile = { showProfilePopup = true },
                )
            }

            // Nav host
            Box(modifier = Modifier.weight(1f)) {
                ClaudeNavHost(
                    navController = navController,
                    darkTheme = darkTheme,
                    onToggleDark = onToggleDark,
                )
            }

            // Bottom nav bar
            if (isBottomScreen) {
                BottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        }

        // Drawer overlay
        AnimatedVisibility(
            visible = showDrawer,
            enter = fadeIn() + slideInHorizontally { -it },
            exit = fadeOut() + slideOutHorizontally { -it },
        ) {
            ChatDrawer(
                onClose = { showDrawer = false },
                onChatPick = {
                    showDrawer = false
                    navController.navigate(Screen.Chat.route)
                },
            )
        }

        // Hey Claude overlay
        AnimatedVisibility(
            visible = showHeyClaudeOverlay,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            HeyClaudeOverlay(
                transcript = "Hi Avery — what can I help with?",
                hints = listOf("What's on my calendar?", "Summarize the doc", "Read my last message"),
                onClose = { showHeyClaudeOverlay = false },
            )
        }

        // Profile popup
        if (showProfilePopup) {
            ProfilePopup(
                onDismiss = { showProfilePopup = false },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
            )
        }

        // Update dialog
        updateRelease?.let { release ->
            AlertDialog(
                onDismissRequest = { updateRelease = null },
                title = { Text("Update available") },
                text = { Text("Version ${release.tag_name} is available. Download the update?") },
                confirmButton = {
                    TextButton(onClick = {
                        UpdateChecker.openDownloadPage(context, release)
                        updateRelease = null
                    }) { Text("Download") }
                },
                dismissButton = {
                    TextButton(onClick = { updateRelease = null }) { Text("Later") }
                },
            )
        }
    }
}
