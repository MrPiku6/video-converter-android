package com.videoconverter

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.videoconverter.ads.AdMobManager
import com.videoconverter.data.repository.SettingsRepository
import com.videoconverter.ui.navigation.NavGraph
import com.videoconverter.ui.navigation.Screen
import com.videoconverter.ui.theme.BackgroundDark
import com.videoconverter.ui.theme.VideoConverterTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        AdMobManager.init(this)

        val settingsRepo = SettingsRepository.getInstance(applicationContext)

        setContent {
            val settings by settingsRepo.appSettingsFlow.collectAsState(
                initial = com.videoconverter.data.model.AppSettings()
            )
            val navController = rememberNavController()

            VideoConverterTheme(appTheme = settings.theme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.background
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        NavGraph(navController = navController)
                    }

                    // Handle shared video from external apps
                    if (intent?.action == Intent.ACTION_SEND && intent.type?.startsWith("video/") == true) {
                        (intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM))?.let { sharedUri ->
                            val name = com.videoconverter.util.FileUtils.getFileName(this@MainActivity, sharedUri, "Shared_Video")
                            val size = com.videoconverter.util.FileUtils.getFileSize(this@MainActivity, sharedUri)
                            navController.navigate(
                                Screen.ConversionSettings.createRoute(
                                    videoUri = sharedUri.toString(),
                                    videoPath = "",
                                    videoName = name,
                                    mode = "convert",
                                    sizeBytes = size
                                )
                            ) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }
                    }
                }
            }
        }
    }

}
