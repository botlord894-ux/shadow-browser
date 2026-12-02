package com.shadowbrowser.app.ui.screens

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.text.format.Formatter
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.InsertDriveFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shadowbrowser.app.browser.DownloadItem
import com.shadowbrowser.app.browser.queryDownloads
import kotlinx.coroutines.delay

@Composable
fun DownloadsScreen() {
    val ctx = LocalContext.current
    var items by remember { mutableStateOf(emptyList<DownloadItem>()) }
    var filter by remember { mutableIntStateOf(0) }
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    LaunchedEffect(Unit) {
        while (true) {
            items = queryDownloads(ctx)
            delay(1500)
        }
    }
    val shown = when (filter) {
        1 -> items.filter { it.completed }
        2 -> items.filter { !it.completed && !it.failed }
        else -> items
    }

    Column(Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 20.dp)) {
        ScreenHeader("Downloads")
        Row(Modifier.fillMaxWidth()) {
            listOf("All", "Completed", "In Progress").forEachIndexed { i, label ->
                TextButton(onClick = { filter = i }, modifier = Modifier.weight(1f)) {
                    Text(
                        label, fontSize = 13.sp,
                        fontWeight = if (filter == i) FontWeight.Bold else FontWeight.Normal,
                        color = if (filter == i) MaterialTheme.colorScheme.onBackground else muted,
                    )
                }
            }
        }
        if (shown.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("No downloads", color = muted)
            }
        } else {
            LazyColumn(Modifier.weight(1f)) {
                items(shown, key = { it.id }) { d ->
                    val size = if (d.total > 0) Formatter.formatShortFileSize(ctx, d.total) else "—"
                    Row(
                        Modifier.fillMaxWidth()
                            .clickable(enabled = d.completed) { openDownload(ctx, d.id) }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.InsertDriveFile, null)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(d.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("$size · ${d.statusText}", fontSize = 12.sp, color = muted)
                        }
                        IconButton(onClick = {
                            ctx.getSystemService(DownloadManager::class.java).remove(d.id)
                            items = items.filter { it.id != d.id }
                        }) { Icon(Icons.Outlined.Delete, "Delete download and file") }
                    }
                }
            }
        }
        Text(
            "Files are saved to your Downloads folder. Tap a completed file to open it.",
            fontSize = 12.sp, color = muted, modifier = Modifier.padding(vertical = 12.dp),
        )
    }
}

private fun openDownload(ctx: Context, id: Long) {
    val dm = ctx.getSystemService(DownloadManager::class.java)
    val uri = dm.getUriForDownloadedFile(id) ?: return
    try {
        ctx.startActivity(
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, dm.getMimeTypeForDownloadedFile(id))
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        )
    } catch (e: Exception) {
        Toast.makeText(ctx, "No app can open this file", Toast.LENGTH_SHORT).show()
    }
}
