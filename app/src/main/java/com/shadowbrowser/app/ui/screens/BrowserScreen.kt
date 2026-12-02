package com.shadowbrowser.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.shadowbrowser.app.browser.Browser
import com.shadowbrowser.app.browser.BrowserTab
import org.mozilla.geckoview.GeckoView

@Composable
fun BrowserScreen(onHome: () -> Unit, onTabs: () -> Unit, onExit: () -> Unit) {
    val tab = Browser.current
    if (tab == null) {
        LaunchedEffect(Unit) { onExit() }
        return
    }
    BackHandler { if (tab.canGoBack) tab.session.goBack() else onExit() }

    Column(Modifier.fillMaxSize().systemBarsPadding()) {
        AddressBar(tab)
        if (tab.loading) {
            LinearProgressIndicator(
                progress = { tab.progress / 100f },
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
            )
        }
        AndroidView(
            factory = { GeckoView(it) },
            modifier = Modifier.weight(1f).fillMaxWidth(),
            update = { view ->
                if (view.session !== tab.session) {
                    view.releaseSession()
                    view.setSession(tab.session)
                }
            },
            onRelease = { it.releaseSession() },
        )
        ToolBar(tab, onHome, onTabs)
    }
}

@Composable
private fun AddressBar(tab: BrowserTab) {
    var text by remember(tab.id, tab.url) { mutableStateOf(tab.url) }
    val focus = LocalFocusManager.current
    Surface(
        Modifier.fillMaxWidth().padding(8.dp),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (tab.secure) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                contentDescription = if (tab.secure) "Secure connection" else "Not secure",
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(10.dp))
            BasicTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
                cursorBrush = SolidColor(Color.White),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go, keyboardType = KeyboardType.Uri),
                keyboardActions = KeyboardActions(onGo = {
                    tab.session.loadUri(Browser.toUri(text))
                    focus.clearFocus()
                }),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ToolBar(tab: BrowserTab, onHome: () -> Unit, onTabs: () -> Unit) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val bookmarked = Browser.isBookmarked(tab.url)
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
        IconButton(onClick = { tab.session.goBack() }, enabled = tab.canGoBack) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back", tint = if (tab.canGoBack) Color.White else muted)
        }
        IconButton(onClick = { tab.session.goForward() }, enabled = tab.canGoForward) {
            Icon(Icons.AutoMirrored.Outlined.ArrowForward, "Forward", tint = if (tab.canGoForward) Color.White else muted)
        }
        IconButton(onClick = { if (tab.loading) tab.session.stop() else tab.session.reload() }) {
            Icon(if (tab.loading) Icons.Outlined.Close else Icons.Outlined.Refresh, "Reload")
        }
        IconButton(onClick = { Browser.toggleBookmark(tab) }) {
            Icon(if (bookmarked) Icons.Outlined.Star else Icons.Outlined.StarBorder, "Bookmark")
        }
        IconButton(onClick = onTabs) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color.Transparent,
                border = BorderStroke(1.5.dp, Color.White),
                modifier = Modifier.size(22.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(Browser.tabs.size.toString(), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        IconButton(onClick = onHome) { Icon(Icons.Outlined.Home, "Home") }
    }
}
