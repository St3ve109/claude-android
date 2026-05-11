package com.claude.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import android.content.res.Configuration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.claude.android.data.local.DataStoreManager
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
    val context   = LocalContext.current
    val dataStore = remember { DataStoreManager.get(context) }
    val apiKey    by dataStore.apiKeyFlow.collectAsState(initial = "loading")
    val themeMode by dataStore.themeModeFlow.collectAsState(initial = "system")
    val configuration = LocalConfiguration.current
    val systemDark = configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES

    if (apiKey == "loading") return

    val darkTheme = when (themeMode) {
        "dark"  -> true
        "light" -> false
        else    -> systemDark  // "system" — follows OS setting
    }
    val startDestination = if (apiKey.isNullOrBlank()) Screen.Login.route else Screen.Home.route

    ClaudeTheme(darkTheme = darkTheme) {
        ClaudeAppContent(
            startDestination = startDestination,
            darkTheme        = darkTheme,
            themeMode        = themeMode,
        )
    }
}

@Composable
private fun ClaudeAppContent(
    startDestination: String,
    darkTheme: Boolean,
    themeMode: String,
) {
    val c         = LocalClaudeColors.current
    val context   = LocalContext.current
    val dataStore = remember { DataStoreManager.get(context) }
    val navController  = rememberNavController()
    val backstackEntry by navController.currentBackStackEntryAsState()
    val currentRoute   = backstackEntry?.destination?.route

    val model      by dataStore.modelFlow.collectAsState(initial = "claude-sonnet-4-6")
    val userName   by dataStore.userNameFlow.collectAsState(initial = null)
    val userEmail  by dataStore.userEmailFlow.collectAsState(initial = null)

    var showDrawer         by remember { mutableStateOf(false) }
    var showProfilePopup   by remember { mutableStateOf(false) }
    var showHeyClaudeOverlay by remember { mutableStateOf(false) }
    var updateRelease      by remember { mutableStateOf<GithubRelease?>(null) }
    val scope              = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        val release = UpdateChecker.checkForUpdate(dataStore)
        if (release != null) updateRelease = release
    }

    val onLogout: () -> Unit = {
        scope.launch { dataStore.clearAll() }
        navController.navigate(Screen.Login.route) { popUpTo(0) { inclusive = true } }
    }

    val isLoginScreen  = currentRoute == Screen.Login.route ||
                         currentRoute?.startsWith(Screen.ApiKeySetup.route) == true
    val isBottomScreen = bottomNavScreens.any { s ->
        currentRoute == s.route || currentRoute?.startsWith(s.route + "?") == true
    }
    val showTopBar = currentRoute in listOf(Screen.Home.route, Screen.Library.route, Screen.Settings.route)

    Box(modifier = Modifier.fillMaxSize().background(c.bg)) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (!isLoginScreen) Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))

            if (showTopBar) {
                val modelSubtitle = run {
                    val parts = model.split("-")
                    if (parts.size >= 4) "${parts[1].replaceFirstChar { it.uppercase() }} ${parts[2]}.${parts[3]}"
                    else model
                }
                val displayName = userName
                    ?: userEmail?.substringBefore("@")?.replaceFirstChar { it.uppercase() }
                    ?: ""
                val userInitial = displayName.split(" ")
                    .mapNotNull { it.firstOrNull()?.toString() }
                    .take(2).joinToString("").ifEmpty { "?" }
                ClaudeTopBar(
                    onMenu      = { showDrawer = true },
                    onProfile   = { showProfilePopup = true },
                    subtitle    = modelSubtitle,
                    userInitial = userInitial,
                )
            }

            Box(modifier = Modifier.weight(1f)) {
                ClaudeNavHost(
                    navController    = navController,
                    startDestination = startDestination,
                    darkTheme        = darkTheme,
                    themeMode        = themeMode,
                    onThemeModeChange = { mode -> scope.launch { dataStore.saveThemeMode(mode) } },
                    onLogout         = onLogout,
                )
            }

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

        AnimatedVisibility(
            visible = showDrawer,
            enter = fadeIn() + slideInHorizontally { -it },
            exit  = fadeOut() + slideOutHorizontally { -it },
        ) {
            ChatDrawer(
                onClose = { showDrawer = false },
                onNewChat = {
                    showDrawer = false
                    navController.navigate(Screen.Chat.route) { launchSingleTop = true }
                },
                onChatPick = { chat ->
                    showDrawer = false
                    navController.navigate(Screen.Chat.route + "?chatId=${chat.id}")
                },
            )
        }

        AnimatedVisibility(visible = showHeyClaudeOverlay, enter = fadeIn(), exit = fadeOut()) {
            HeyClaudeOverlay(
                transcript = "Hi — what can I help with?",
                hints = listOf("What's on my calendar?", "Summarize the doc", "Read my last message"),
                onClose = { showHeyClaudeOverlay = false },
            )
        }

        if (showProfilePopup) {
            ProfilePopup(
                onDismiss = { showProfilePopup = false },
                onNavigateToSettings = {
                    showProfilePopup = false
                    navController.navigate(Screen.Settings.route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onSignOut = { showProfilePopup = false; onLogout() },
            )
        }

        updateRelease?.let { release ->
            AlertDialog(
                onDismissRequest = { updateRelease = null },
                title = { Text("Update available") },
                text  = { Text("Version ${release.tag_name} is ready. Download now?") },
                confirmButton = {
                    TextButton(onClick = {
                        UpdateChecker.openDownloadPage(context, release)
                        scope.launch { dataStore.saveLastSeenRelease(release.tag_name) }
                        updateRelease = null
                    }) { Text("Download") }
                },
                dismissButton = {
                    TextButton(onClick = {
                        scope.launch { dataStore.saveLastSeenRelease(release.tag_name) }
                        updateRelease = null
                    }) { Text("Later") }
                },
            )
        }
    }
}
