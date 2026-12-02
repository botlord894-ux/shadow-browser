package com.shadowbrowser.app.browser

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.webkit.URLUtil
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.mozilla.geckoview.ContentBlocking
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoRuntimeSettings
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.StorageController
import org.mozilla.geckoview.WebResponse

class BrowserTab(val id: Int, val session: GeckoSession) {
    var title by mutableStateOf("")
    var url by mutableStateOf("")
    var progress by mutableStateOf(0)
    var loading by mutableStateOf(false)
    var canGoBack by mutableStateOf(false)
    var canGoForward by mutableStateOf(false)
    var secure by mutableStateOf(false)
    var issuer by mutableStateOf<String?>(null)
    var blocked by mutableStateOf(0)
    val label: String get() = title.ifBlank { url.ifBlank { "New tab" } }
}

data class PendingDownload(val url: String, val name: String)

object Browser {
    private lateinit var app: Context
    lateinit var runtime: GeckoRuntime
        private set

    val tabs = mutableStateListOf<BrowserTab>()
    val bookmarks = mutableStateListOf<Site>()
    val history = mutableStateListOf<Site>()

    var currentId by mutableStateOf<Int?>(null)
        private set
    var trackers by mutableStateOf(true)
        private set
    var cookies by mutableStateOf(true)
        private set
    var fingerprint by mutableStateOf(true)
        private set
    var autoClear by mutableStateOf(false)
        private set
    var blockedTotal by mutableStateOf(0)
        private set
    var pendingDownload by mutableStateOf<PendingDownload?>(null)
        private set

    private var nextId = 1
    val current: BrowserTab? get() = tabs.firstOrNull { it.id == currentId }

    fun init(context: Context) {
        if (::runtime.isInitialized) return
        app = context.applicationContext
        Store.init(app)
        trackers = Store.bool("trackers", true)
        cookies = Store.bool("cookies", true)
        fingerprint = Store.bool("fingerprint", true)
        autoClear = Store.bool("autoclear", false)
        bookmarks.addAll(Store.sites("bookmarks"))
        history.addAll(Store.sites("history"))

        val settings = GeckoRuntimeSettings.Builder()
            .allowInsecureConnections(GeckoRuntimeSettings.HTTPS_ONLY) // HTTPS-only mode, always on
            .build()
        runtime = GeckoRuntime.create(app, settings)
        applyBlocking()
    }

    // ---- settings -------------------------------------------------------
    fun setPref(key: String, value: Boolean) {
        when (key) {
            "trackers" -> trackers = value
            "cookies" -> cookies = value
            "fingerprint" -> fingerprint = value
            "autoclear" -> autoClear = value
        }
        Store.putBool(key, value)
        applyBlocking()
    }

    private fun applyBlocking() {
        val cb = runtime.settings.contentBlocking
        var at = ContentBlocking.AntiTracking.NONE
        if (trackers) {
            at = at or ContentBlocking.AntiTracking.AD or ContentBlocking.AntiTracking.ANALYTIC or
                ContentBlocking.AntiTracking.SOCIAL or ContentBlocking.AntiTracking.CRYPTOMINING
        }
        if (fingerprint) at = at or ContentBlocking.AntiTracking.FINGERPRINTING
        cb.setAntiTracking(at)
        cb.setCookieBehavior(
            if (cookies) ContentBlocking.CookieBehavior.ACCEPT_FIRST_PARTY
            else ContentBlocking.CookieBehavior.ACCEPT_ALL
        )
    }

    fun clearBrowsingData() {
        runtime.storageController.clearData(StorageController.ClearFlags.ALL)
        history.clear()
        Store.putSites("history", history)
        toast("Browsing data cleared")
    }

    fun onExit() {
        if (autoClear) runtime.storageController.clearData(StorageController.ClearFlags.ALL)
    }

    // ---- tabs -----------------------------------------------------------
    fun newTab(url: String? = null): BrowserTab {
        val session = GeckoSession()
        val tab = BrowserTab(nextId++, session)

        session.navigationDelegate = object : GeckoSession.NavigationDelegate {
            override fun onLocationChange(
                session: GeckoSession,
                url: String?,
                perms: List<GeckoSession.PermissionDelegate.ContentPermission>,
                hasUserGesture: Boolean,
            ) {
                tab.url = url ?: ""
            }

            override fun onCanGoBack(session: GeckoSession, canGoBack: Boolean) {
                tab.canGoBack = canGoBack
            }

            override fun onCanGoForward(session: GeckoSession, canGoForward: Boolean) {
                tab.canGoForward = canGoForward
            }
        }
        session.progressDelegate = object : GeckoSession.ProgressDelegate {
            override fun onPageStart(session: GeckoSession, url: String) {
                tab.loading = true
                tab.progress = 0
                tab.blocked = 0
                tab.url = url
            }

            override fun onPageStop(session: GeckoSession, success: Boolean) {
                tab.loading = false
                if (success) addHistory(tab)
            }

            override fun onProgressChange(session: GeckoSession, progress: Int) {
                tab.progress = progress
            }

            override fun onSecurityChange(
                session: GeckoSession,
                securityInfo: GeckoSession.ProgressDelegate.SecurityInformation,
            ) {
                tab.secure = securityInfo.isSecure
                tab.issuer = securityInfo.certificate?.issuerX500Principal?.name?.split(",")?.firstOrNull { it.startsWith("CN=") }?.removePrefix("CN=")
            }
        }
        session.contentDelegate = object : GeckoSession.ContentDelegate {
            override fun onTitleChange(session: GeckoSession, title: String?) {
                tab.title = title ?: ""
            }

            override fun onExternalResponse(session: GeckoSession, response: WebResponse) {
                handleDownload(response)
            }
        }
        session.contentBlockingDelegate = object : ContentBlocking.Delegate {
            override fun onContentBlocked(session: GeckoSession, event: ContentBlocking.BlockEvent) {
                tab.blocked++
                blockedTotal++
            }
        }

        session.open(runtime)
        tabs.add(tab)
        currentId = tab.id
        if (url != null) session.loadUri(url)
        return tab
    }

    fun select(id: Int) {
        currentId = id
    }

    fun closeTab(id: Int) {
        val t = tabs.firstOrNull { it.id == id } ?: return
        t.session.close()
        tabs.remove(t)
        if (currentId == id) currentId = tabs.lastOrNull()?.id
    }

    fun closeAll() {
        tabs.forEach { it.session.close() }
        tabs.clear()
        currentId = null
    }

    /** Loads [input] (URL or search) in the current tab, creating one if needed. */
    fun open(input: String) {
        val uri = toUri(input)
        val t = current
        if (t == null) newTab(uri) else t.session.loadUri(uri)
    }

    private val blockedSchemes = setOf("javascript", "data", "file", "content", "blob")

    fun toUri(raw: String): String {
        val s = raw.trim()
        if (s.isEmpty()) return "about:blank"
        val scheme = s.substringBefore(':', "").lowercase()
        val search = "https://duckduckgo.com/?q=" + Uri.encode(s)
        if (scheme in blockedSchemes) return search
        if (Regex("^[a-zA-Z][a-zA-Z0-9+.-]*://.*").matches(s)) return s
        val looksLikeHost = !s.contains(' ') && (s.contains('.') || s.startsWith("localhost"))
        return if (looksLikeHost) "https://$s" else search
    }

    // ---- history & bookmarks ---------------------------------------------
    private fun addHistory(t: BrowserTab) {
        if (!t.url.startsWith("http")) return
        history.removeAll { it.url == t.url }
        history.add(0, Site(t.title.ifBlank { t.url }, t.url))
        while (history.size > 50) history.removeAt(history.lastIndex)
        Store.putSites("history", history)
    }

    fun isBookmarked(url: String) = bookmarks.any { it.url == url }

    fun toggleBookmark(t: BrowserTab) {
        if (isBookmarked(t.url)) {
            bookmarks.removeAll { it.url == t.url }
        } else if (t.url.startsWith("http")) {
            bookmarks.add(0, Site(t.title.ifBlank { t.url }, t.url))
        }
        Store.putSites("bookmarks", bookmarks)
    }

    fun removeBookmark(s: Site) {
        bookmarks.remove(s)
        Store.putSites("bookmarks", bookmarks)
    }

    // ---- downloads --------------------------------------------------------
    private val dangerousExt = setOf(
        "apk", "apks", "xapk", "exe", "msi", "bat", "cmd", "sh", "jar", "scr", "vbs", "ps1", "dll", "dmg",
    )

    private fun handleDownload(r: WebResponse) {
        if (!r.uri.startsWith("http", ignoreCase = true)) {
            toast("This download type isn't supported yet")
            return
        }
        val h = r.headers.entries.associate { it.key.lowercase() to it.value }
        val name = URLUtil.guessFileName(r.uri, h["content-disposition"], h["content-type"])
        val d = PendingDownload(r.uri, name)
        if (name.substringAfterLast('.', "").lowercase() in dangerousExt) pendingDownload = d else enqueue(d)
    }

    fun confirmDownload() {
        pendingDownload?.let { enqueue(it) }
        pendingDownload = null
    }

    fun cancelDownload() {
        pendingDownload = null
    }

    private fun enqueue(d: PendingDownload) {
        try {
            val req = DownloadManager.Request(Uri.parse(d.url))
                .setTitle(d.name)
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, d.name)
            app.getSystemService(DownloadManager::class.java).enqueue(req)
            toast("Downloading ${d.name}")
        } catch (e: Exception) {
            toast("Download failed: ${e.message}")
        }
    }

    private fun toast(msg: String) = Toast.makeText(app, msg, Toast.LENGTH_LONG).show()
}
