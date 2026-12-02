package com.shadowbrowser.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val quickAccess = listOf("Google", "YouTube", "Wikipedia")

@Composable
fun HomeScreen() {
    Column(Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(32.dp))
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("SHADOW", fontSize = 32.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
            Text("B R O W S E R", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text("Your security is our priority.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(24.dp))
        // TODO(step 2): wire to GeckoSession navigation
        Surface(
            Modifier.fillMaxWidth().clickable { },
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Search, null)
                Spacer(Modifier.width(12.dp))
                Text("Search or enter address", Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Icon(Icons.Outlined.Mic, null)
            }
        }
        Spacer(Modifier.height(24.dp))
        Text("Quick Access", fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            quickAccess.forEach { name ->
                Surface(
                    Modifier.weight(1f).height(72.dp).clickable { },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Outlined.Language, null)
                        Text(name, fontSize = 12.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        Text("Recent Websites", fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Text("No recent history.", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
