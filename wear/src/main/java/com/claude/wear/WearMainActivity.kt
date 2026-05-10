package com.claude.wear

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.claude.wear.ui.screens.IdleScreen
import com.claude.wear.ui.screens.ListeningScreen
import com.claude.wear.ui.screens.ReplyScreen

class WearMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WearApp() }
    }
}

@Composable
fun WearApp() {
    val navController = rememberSwipeDismissableNavController()
    MaterialTheme {
        SwipeDismissableNavHost(navController = navController, startDestination = "idle") {
            composable("idle") { IdleScreen(onReply = { navController.navigate("reply") }, onWake = { navController.navigate("listening") }) }
            composable("reply") { ReplyScreen(onBack = { navController.popBackStack() }) }
            composable("listening") { ListeningScreen(onBack = { navController.popBackStack() }) }
        }
    }
}
