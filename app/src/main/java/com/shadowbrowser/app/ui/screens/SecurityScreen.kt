package com.shadowbrowser.app.ui.screens

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GppMaybe
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shadowbrowser.app.browser.Browser

private fun onOff(v: Boolean) = if (v) "On" else "Off"

@Composable
fun SecurityScreen() {
    val tab = Browser.current
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 20.dp).verticalScroll(rememberScrollState())) {
        ScreenHeader("Security Report")
        if (tab == null || !tab.url.startsWith("http")) {
            Text("Open a website to see its security report.", color = muted)
        } else {
            val ok = tab.secure
            Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(if (ok) Icons.Outlined.VerifiedUser else Icons.Outlined.GppMaybe, null, Modifier.size(72.dp))
                Spacer(Modifier.height(8.dp))
                Text(
                    if (ok) "Connection is secure" else "Connection is not secure",
                    fontSize = 22.sp, fontWeight = FontWeight.Bold,
                )
                Text(Uri.parse(tab.url).host ?: tab.url, color = muted)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Shadow reduces risk but can't guarantee a site is safe.",
                    color = muted, fontSize = 12.sp, textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(12.dp))
            Panel {
                Text("This page", fontWeight = FontWeight.SemiBold)
                InfoRow("HTTPS encryption", if (ok) "Active" else "Not active")
                InfoRow("Certificate issuer", tab.issuer?.ifBlank { null } ?: "Unknown")
                InfoRow("Trackers blocked", tab.blocked.toString())
            }
        }
        Spacer(Modifier.height(16.dp))
        Panel {
            Text("Your protections", fontWeight = FontWeight.SemiBold)
            InfoRow("HTTPS-only mode", "Always on")
            InfoRow("Tracker blocking", onOff(Browser.trackers))
            InfoRow("Third-party cookies blocked", onOff(Browser.cookies))
            InfoRow("Fingerprinting protection", onOff(Browser.fingerprint))
        }
        Spacer(Modifier.height(16.dp))
    }
}
