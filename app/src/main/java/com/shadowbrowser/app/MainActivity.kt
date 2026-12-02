package com.shadowbrowser.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.shadowbrowser.app.browser.Browser
import com.shadowbrowser.app.ui.ShadowApp
import com.shadowbrowser.app.ui.theme.ShadowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Browser.init(applicationContext)
        enableEdgeToEdge()
        setContent { ShadowTheme { ShadowApp() } }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing) Browser.onExit()
    }
}
