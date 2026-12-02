package com.videoconverter.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.videoconverter.engine.ConversionEngine

class ConversionForegroundService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        try {
            NotificationHelper.createNotificationChannel(this)
            // Immediately start foreground in onCreate with an initial notification
            // to satisfy the strict Android foreground service startup requirement
            val initialNotification = NotificationHelper.buildProgressNotification(
                context = this,
                fileName = "Preparing...",
                progress = 0,
                remainingSeconds = 0L
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NotificationHelper.NOTIFICATION_ID,
                    initialNotification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                )
            } else {
                startForeground(NotificationHelper.NOTIFICATION_ID, initialNotification)
            }
        } catch (t: Throwable) {
            Log.e(TAG, "Error in onCreate startForeground", t)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action == ACTION_CANCEL) {
            ConversionEngine.cancel()
            stopForegroundSafely()
            stopSelf()
            return START_NOT_STICKY
        }

        if (action == ACTION_STOP) {
            stopForegroundSafely()
            stopSelf()
            return START_NOT_STICKY
        }

        val fileName = intent?.getStringExtra(EXTRA_FILE_NAME) ?: "Video"
        val progress = intent?.getIntExtra(EXTRA_PROGRESS, 0) ?: 0
        val remaining = intent?.getLongExtra(EXTRA_REMAINING, 0L) ?: 0L

        try {
            val notification = NotificationHelper.buildProgressNotification(
                context = this,
                fileName = fileName,
                progress = progress,
                remainingSeconds = remaining
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NotificationHelper.NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                )
            } else {
                startForeground(NotificationHelper.NOTIFICATION_ID, notification)
            }
        } catch (t: Throwable) {
            Log.e(TAG, "Error in onStartCommand startForeground", t)
        }

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        stopForegroundSafely()
    }

    private fun stopForegroundSafely() {
        try {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } catch (t: Throwable) {
            Log.e(TAG, "Error in stopForegroundSafely", t)
        }
    }

    companion object {
        private const val TAG = "ConversionService"

        const val ACTION_START = "com.videoconverter.action.START"
        const val ACTION_UPDATE = "com.videoconverter.action.UPDATE"
        const val ACTION_STOP = "com.videoconverter.action.STOP"
        const val ACTION_CANCEL = "com.videoconverter.action.CANCEL"

        const val EXTRA_FILE_NAME = "extra_file_name"
        const val EXTRA_PROGRESS = "extra_progress"
        const val EXTRA_REMAINING = "extra_remaining"

        fun startService(context: Context, fileName: String) {
            try {
                val intent = Intent(context, ConversionForegroundService::class.java).apply {
                    action = ACTION_START
                    putExtra(EXTRA_FILE_NAME, fileName)
                    putExtra(EXTRA_PROGRESS, 0)
                }
                ContextCompat.startForegroundService(context, intent)
            } catch (t: Throwable) {
                Log.e(TAG, "Failed to start foreground service", t)
            }
        }

        fun updateProgress(context: Context, fileName: String, progress: Int, remainingSeconds: Long) {
            try {
                val notification = NotificationHelper.buildProgressNotification(
                    context = context,
                    fileName = fileName,
                    progress = progress,
                    remainingSeconds = remainingSeconds
                )
                NotificationManagerCompat.from(context).notify(NotificationHelper.NOTIFICATION_ID, notification)
            } catch (t: Throwable) {
                // If notification permission not granted on Android 13+ or SecurityException
            }
        }

        fun stopService(context: Context) {
            try {
                val intent = Intent(context, ConversionForegroundService::class.java).apply {
                    action = ACTION_STOP
                }
                context.startService(intent)
            } catch (t: Throwable) {
                try {
                    val intent = Intent(context, ConversionForegroundService::class.java)
                    context.stopService(intent)
                } catch (ignored: Throwable) {}
            }
        }
    }
}
