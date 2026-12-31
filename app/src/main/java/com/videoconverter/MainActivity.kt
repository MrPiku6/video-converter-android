package com.videoconverter

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.videoconverter.ads.AdMobManager
import com.videoconverter.ads.ConsentManager
import com.videoconverter.data.model.VideoItem
import com.videoconverter.data.repository.SettingsRepository
import com.videoconverter.ui.navigation.NavGraph
import com.videoconverter.ui.theme.VideoConverterTheme
import com.videoconverter.util.FileUtils
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val sharedMediaRequest = MutableStateFlow<Pair<Long, VideoItem>?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (savedInstanceState == null &&
            ((intent?.flags ?: 0) and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) == 0
        ) {
            extractSharedMedia(intent)?.let { item ->
                sharedMediaRequest.value = System.nanoTime() to item
            }
        }

        val consentManager = ConsentManager.getInstance(this)
        consentManager.gatherConsent(this) { consentError ->
            if (consentError != null) {
                Log.w("MainActivity", "UMP consent error [${consentError.errorCode}]: ${consentError.message}")
            }
            if (consentManager.canRequestAds) {
                AdMobManager.init(applicationContext)
            } else {
                AdMobManager.clearCachedAds()
            }
        }
        // Returning users with cached consent or non-EEA status can initialize immediately.
        if (consentManager.canRequestAds) {
            AdMobManager.init(applicationContext)
        }

        val settingsRepo = SettingsRepository.getInstance(applicationContext)

        setContent {
            val settings by settingsRepo.appSettingsFlow.collectAsState(
                initial = com.videoconverter.data.model.AppSettings()
            )
            val sharedMedia by sharedMediaRequest.collectAsState()
            val navController = rememberNavController()

            VideoConverterTheme(appTheme = settings.theme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.background
                ) {
                    NavGraph(
                        navController = navController,
                        sharedMedia = sharedMedia,
                        onSharedMediaConsumed = { sharedMediaRequest.value = null }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractSharedMedia(intent)?.let { item ->
            sharedMediaRequest.value = System.nanoTime() to item
        }
    }

    private fun extractSharedMedia(intent: Intent?): VideoItem? {
        if (intent?.action != Intent.ACTION_SEND) return null

        val sharedUri: Uri = extractStreamUri(intent) ?: return null
        val declaredMime = intent.type
            ?.lowercase(Locale.US)
            ?.takeIf { it.isNotBlank() && it != "*/*" && it != "application/octet-stream" }
        val resolvedMime = declaredMime
            ?: runCatching { contentResolver.getType(sharedUri)?.lowercase(Locale.US) }.getOrNull()

        if (resolvedMime != null &&
            !resolvedMime.startsWith("video/") &&
            !resolvedMime.startsWith("audio/") &&
            resolvedMime != "*/*" &&
            resolvedMime != "application/octet-stream"
        ) {
            return null
        }

        val isAudio = resolvedMime?.startsWith("audio/") == true
        val fallbackName = if (isAudio) "Shared_Audio" else "Shared_Video"
        val name = FileUtils.getFileName(this, sharedUri, fallbackName)
        val size = FileUtils.getFileSize(this, sharedUri)
        val now = System.currentTimeMillis()

        return VideoItem(
            id = now,
            uri = sharedUri,
            path = "",
            displayName = name,
            durationMs = 0L,
            sizeBytes = size,
            width = 0,
            height = 0,
            dateModified = now,
            mimeType = resolvedMime ?: if (isAudio) "audio/*" else "video/mp4"
        )
    }

    private fun extractStreamUri(intent: Intent): Uri? {
        val streamUri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
        }
        if (streamUri != null) return streamUri

        return intent.clipData
            ?.takeIf { it.itemCount > 0 }
            ?.getItemAt(0)
            ?.uri
    }
}
