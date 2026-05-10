package com.claude.android.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.claude.android.ui.screens.*

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Chat : Screen("chat")
    object Library : Screen("library")
    object Settings : Screen("settings")
    object Projects : Screen("projects")
    object Voice : Screen("voice")
    object Design : Screen("design")
    object Code : Screen("code")
}

val bottomNavScreens = listOf(Screen.Home, Screen.Chat, Screen.Library, Screen.Settings)

@Composable
fun ClaudeNavHost(
    navController: NavHostController,
    darkTheme: Boolean,
    onToggleDark: () -> Unit,
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        enterTransition = { fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 12 } },
        exitTransition = { fadeOut(tween(160)) },
        popEnterTransition = { fadeIn(tween(220)) },
        popExitTransition = { fadeOut(tween(160)) + slideOutVertically(tween(220)) { it / 12 } },
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onOpenChat = { navController.navigate(Screen.Chat.route) },
                onOpenVoice = { navController.navigate(Screen.Voice.route) },
                onOpenDesign = { navController.navigate(Screen.Design.route) },
                onOpenCode = { navController.navigate(Screen.Code.route) },
                onOpenProjects = { navController.navigate(Screen.Projects.route) },
            )
        }
        composable(Screen.Chat.route) {
            ChatScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Library.route) {
            LibraryScreen(onOpenChat = { navController.navigate(Screen.Chat.route) })
        }
        composable(Screen.Settings.route) {
            SettingsScreen(darkTheme = darkTheme, onToggleDark = onToggleDark)
        }
        composable(Screen.Projects.route) {
            ProjectsScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Voice.route) {
            VoiceScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Design.route) {
            DesignScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Code.route) {
            CodeScreen(onBack = { navController.popBackStack() })
        }
    }
}
