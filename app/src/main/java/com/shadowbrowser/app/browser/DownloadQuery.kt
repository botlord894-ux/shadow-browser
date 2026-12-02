package com.shadowbrowser.app.browser

import android.app.DownloadManager
import android.content.Context

data class DownloadItem(val id: Long, val name: String, val status: Int, val total: Long, val done: Long) {
    val completed get() = status == DownloadManager.STATUS_SUCCESSFUL
    val failed get() = status == DownloadManager.STATUS_FAILED
    val statusText
        get() = when (status) {
            DownloadManager.STATUS_SUCCESSFUL -> "Completed"
            DownloadManager.STATUS_RUNNING -> "In progress"
            DownloadManager.STATUS_PAUSED -> "Paused"
            DownloadManager.STATUS_PENDING -> "Pending"
            else -> "Failed"
        }
}

fun queryDownloads(ctx: Context): List<DownloadItem> {
    val dm = ctx.getSystemService(DownloadManager::class.java)
    val out = mutableListOf<DownloadItem>()
    dm.query(DownloadManager.Query())?.use { c ->
        while (c.moveToNext()) {
            out += DownloadItem(
                id = c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_ID)),
                name = c.getString(c.getColumnIndexOrThrow(DownloadManager.COLUMN_TITLE)) ?: "file",
                status = c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)),
                total = c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)),
                done = c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)),
            )
        }
    }
    return out.sortedByDescending { it.id }
}
