package com.claude.android.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.claude.android.ui.screens.*

sealed class Screen(val route: String) {
    object Login    : Screen("login")
    object Home     : Screen("home")
    object Chat     : Screen("chat")
    object Library  : Screen("library")
    object Settings : Screen("settings")
    object Projects : Screen("projects")
    object Voice    : Screen("voice")
    object Design   : Screen("design")
    object Code     : Screen("code")
}

val bottomNavScreens = listOf(Screen.Home, Screen.Chat, Screen.Library, Screen.Settings)

@Composable
fun ClaudeNavHost(
    navController: NavHostController,
    startDestination: String,
    darkTheme: Boolean,
    onToggleDark: () -> Unit,
    onLogout: () -> Unit,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition   = { fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 12 } },
        exitTransition    = { fadeOut(tween(160)) },
        popEnterTransition  = { fadeIn(tween(220)) },
        popExitTransition   = { fadeOut(tween(160)) + slideOutVertically(tween(220)) { it / 12 } },
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
            )
        }
        composable(Screen.Home.route) {
            HomeScreen(
                onOpenChat      = { navController.navigate(Screen.Chat.route) },
                onOpenVoice     = { navController.navigate(Screen.Voice.route) },
                onOpenDesign    = { navController.navigate(Screen.Design.route) },
                onOpenCode      = { navController.navigate(Screen.Code.route) },
                onOpenProjects  = { navController.navigate(Screen.Projects.route) },
            )
        }
        composable(
            route = Screen.Chat.route + "?chatId={chatId}",
            arguments = listOf(navArgument("chatId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }),
        ) { backStackEntry ->
            ChatScreen(
                chatId = backStackEntry.arguments?.getString("chatId"),
                onBack = { navController.popBackStack() },
            )
        }
        composable(Screen.Library.route) {
            LibraryScreen(onOpenChat = { chatId ->
                navController.navigate(Screen.Chat.route + "?chatId=$chatId")
            })
        }
        composable(Screen.Settings.route) {
            SettingsScreen(darkTheme = darkTheme, onToggleDark = onToggleDark, onLogout = onLogout)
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
