package com.shadowbrowser.app.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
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
}
