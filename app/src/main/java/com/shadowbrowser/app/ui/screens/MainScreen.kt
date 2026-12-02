package com.shadowbrowser.app.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.shadowbrowser.app.browser.Browser

private enum class Tab(val route: String, val label: String, val icon: ImageVector) {
    Home("home", "Home", Icons.Outlined.Home),
    Security("security", "Security", Icons.Outlined.Shield),
    Downloads("downloads", "Downloads", Icons.Outlined.Download),
    Bookmarks("bookmarks", "Bookmarks", Icons.Outlined.BookmarkBorder),
    Settings("settings", "Settings", Icons.Outlined.Settings),
}

@Composable
fun MainScreen() {
    val nav = rememberNavController()
    val current by nav.currentBackStackEntryAsState()
    val route = current?.destination?.route
    val goBrowser: () -> Unit = { nav.navigate("browser") { launchSingleTop = true } }
    val goHome: () -> Unit = { nav.navigate("home") { popUpTo("home"); launchSingleTop = true } }

    Scaffold(
        bottomBar = {
            if (Tab.entries.any { it.route == route }) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.background) {
                    Tab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = route == tab.route,
                            onClick = { nav.navigate(tab.route) { popUpTo("home"); launchSingleTop = true } },
                            icon = { Icon(tab.icon, tab.label) },
                            label = { Text(tab.label, fontSize = 11.sp, maxLines = 1, softWrap = false) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = Color.White,
                                indicatorColor = Color(0xFF2C2C2E),
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(nav, startDestination = "home", modifier = Modifier.padding(padding)) {
            composable("home") { HomeScreen { Browser.open(it); goBrowser() } }
            composable("browser") {
                BrowserScreen(onHome = goHome, onTabs = { nav.navigate("tabs") }, onExit = { nav.popBackStack() })
            }
            composable("tabs") {
                TabsScreen(onSelect = { nav.popBackStack() }, onNone = goHome)
            }
            composable("security") { SecurityScreen() }
            composable("downloads") { DownloadsScreen() }
            composable("bookmarks") { BookmarksScreen { Browser.open(it); goBrowser() } }
            composable("settings") { SettingsScreen() }
        }
    }
}
