package com.shadowbrowser.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shadowbrowser.app.browser.Browser

@Composable
fun BookmarksScreen(onOpen: (String) -> Unit) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 20.dp)) {
        ScreenHeader("Bookmarks")
        if (Browser.bookmarks.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("No bookmarks yet. Tap the star in the browser to add one.", color = muted)
            }
        } else {
            LazyColumn(Modifier.weight(1f)) {
                items(Browser.bookmarks.toList(), key = { it.url }) { site ->
                    Row(
                        Modifier.fillMaxWidth().clickable { onOpen(site.url) }.padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.Star, null)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(site.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(site.url, fontSize = 12.sp, color = muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        IconButton(onClick = { Browser.removeBookmark(site) }) {
                            Icon(Icons.Outlined.Delete, "Remove bookmark")
                        }
                    }
                }
            }
        }
    }
}
