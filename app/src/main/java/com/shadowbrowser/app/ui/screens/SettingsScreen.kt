package com.shadowbrowser.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shadowbrowser.app.browser.Browser

@Composable
private fun SettingRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title)
            Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
fun SettingsScreen() {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 20.dp).verticalScroll(rememberScrollState())) {
        ScreenHeader("Settings")
        Panel {
            Text("Privacy Centre", fontWeight = FontWeight.SemiBold)
            SettingRow("Tracker blocking", "Block ads, analytics, social and crypto-mining trackers", Browser.trackers) {
                Browser.setPref("trackers", it)
            }
            SettingRow("Third-party cookies", "Block cookies from other sites", Browser.cookies) {
                Browser.setPref("cookies", it)
            }
            SettingRow("Fingerprint protection", "Limit browser fingerprinting", Browser.fingerprint) {
                Browser.setPref("fingerprint", it)
            }
            SettingRow("Auto-clear data", "Clear browsing data when the app closes", Browser.autoClear) {
                Browser.setPref("autoclear", it)
            }
            Text("Changes apply to pages you load next.", fontSize = 12.sp, color = muted)
        }
        Spacer(Modifier.height(16.dp))
        Panel {
            InfoRow("Trackers blocked", Browser.blockedTotal.toString())
            InfoRow("HTTPS-only mode", "Always on")
        }
        Spacer(Modifier.height(16.dp))
        OutlinedButton(onClick = { Browser.clearBrowsingData() }, modifier = Modifier.fillMaxWidth().height(50.dp)) {
            Text("Clear browsing data now")
        }
        Spacer(Modifier.height(24.dp))
        Text("Shadow Browser v0.2.0", color = muted, fontSize = 12.sp)
        Text("Bookmarks and history are stored unencrypted until the Data Vault arrives.", color = muted, fontSize = 12.sp)
        Spacer(Modifier.height(16.dp))
    }
}
