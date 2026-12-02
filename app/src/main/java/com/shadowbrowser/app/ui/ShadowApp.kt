package com.shadowbrowser.app.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.shadowbrowser.app.browser.Browser
import com.shadowbrowser.app.ui.screens.MainScreen
import com.shadowbrowser.app.ui.screens.OnboardingScreen
import com.shadowbrowser.app.ui.screens.SplashScreen

@Composable
fun ShadowApp() {
    val nav = rememberNavController()
    NavHost(nav, startDestination = "splash") {
        composable("splash") {
            SplashScreen {
                nav.navigate("onboarding") { popUpTo("splash") { inclusive = true } }
            }
        }
        composable("onboarding") {
            OnboardingScreen {
                nav.navigate("main") { popUpTo("onboarding") { inclusive = true } }
            }
        }
        composable("main") { MainScreen() }
    }

    Browser.pendingDownload?.let { d ->
        AlertDialog(
            onDismissRequest = { Browser.cancelDownload() },
            title = { Text("Potentially dangerous file") },
            text = {
                Text("${d.name} could harm your device (for example, an APK installs apps). Only download files from sources you trust.")
            },
            confirmButton = { TextButton(onClick = { Browser.confirmDownload() }) { Text("Download anyway") } },
            dismissButton = { TextButton(onClick = { Browser.cancelDownload() }) { Text("Cancel") } },
        )
    }
}
