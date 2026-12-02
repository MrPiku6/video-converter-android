package com.videoconverter

import android.app.Application
import android.os.Build
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.VideoFrameDecoder
import com.videoconverter.service.NotificationHelper

class VideoConverterApp : Application(), ImageLoaderFactory {

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannel(this)
        com.videoconverter.util.NetworkMonitor.startMonitoring(this)
        com.videoconverter.ads.AdMobManager.init(this)
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .components {
                add(VideoFrameDecoder.Factory())
            }
            .crossfade(true)
            .build()
    }
}
