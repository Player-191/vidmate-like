package com.antigravity.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.antigravity.app.navigation.AntiGravityNavHost
import com.antigravity.core.clipboard.ClipboardMonitor
import com.antigravity.core.ui.theme.AntiGravityTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Main Activity - Single Activity architecture with Compose Navigation.
 * Handles:
 * - Share intents from external apps
 * - Clipboard URL detection
 * - App navigation
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var clipboardMonitor: ClipboardMonitor

    private var keepSplashScreen = true

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        // Keep splash screen visible while loading
        splashScreen.setKeepOnScreenCondition { keepSplashScreen }

        // Simulate initial loading
        lifecycleScope.launch {
            delay(1000) // Replace with actual initialization
            keepSplashScreen = false
        }

        enableEdgeToEdge()

        setContent {
            AntiGravityTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Handle incoming intent
                    var sharedUrl by remember { mutableStateOf<String?>(null) }
                    var clipboardUrl by remember { mutableStateOf<String?>(null) }

                    // Check for shared URL
                    LaunchedEffect(Unit) {
                        sharedUrl = handleIncomingIntent(intent)
                    }

                    // Check clipboard for video URLs
                    LaunchedEffect(Unit) {
                        clipboardUrl = clipboardMonitor.getVideoUrlFromClipboard()
                    }

                    AntiGravityNavHost(
                        sharedUrl = sharedUrl,
                        clipboardUrl = clipboardUrl,
                        onClipboardUrlHandled = { clipboardUrl = null }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Handle new share intents when app is already running
        setIntent(intent)
    }

    /**
     * Extract video URL from incoming share/view intent.
     */
    private fun handleIncomingIntent(intent: Intent?): String? {
        if (intent == null) return null

        return when (intent.action) {
            Intent.ACTION_SEND -> {
                intent.getStringExtra(Intent.EXTRA_TEXT)?.let { text ->
                    extractUrlFromText(text)
                }
            }
            Intent.ACTION_VIEW -> {
                intent.dataString
            }
            else -> null
        }
    }

    /**
     * Extract URL from shared text (handles "Check out this video: https://...")
     */
    private fun extractUrlFromText(text: String): String? {
        val urlPattern = Regex(
            """https?://[^\s<>"{}|\\^`\[\]]+""",
            RegexOption.IGNORE_CASE
        )
        return urlPattern.find(text)?.value
    }
}
