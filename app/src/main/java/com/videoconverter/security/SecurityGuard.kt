package com.videoconverter.security

import android.content.Context
import android.content.pm.ApplicationInfo
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Debug
import android.util.Log
import com.videoconverter.util.NetworkMonitor
import java.io.File

object SecurityGuard {
    private const val TAG = "SecurityGuard"

    private val REQUIRED_CLASSES = listOf(
        "com.google.android.gms.ads.MobileAds",
        "com.google.android.gms.ads.interstitial.InterstitialAd",
        "com.google.android.gms.ads.rewarded.RewardedAd",
        "com.videoconverter.ads.AdMobManager",
        "com.videoconverter.ads.ProFeatureManager",
        "com.videoconverter.util.NetworkMonitor",
        "com.videoconverter.security.SecurityGuard"
    )

    fun verifyRuntimeIntegrity(context: Context): Boolean {
        for (className in REQUIRED_CLASSES) {
            try {
                Class.forName(className)
            } catch (e: ClassNotFoundException) {
                Log.e(TAG, "Critical component missing: $className", e)
                return false
            }
        }

        if (detectHookingFrameworks()) {
            Log.e(TAG, "Hooking framework detected")
            return false
        }

        val isDebuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        if (!isDebuggable && Debug.isDebuggerConnected()) {
            Log.e(TAG, "Debugger connected in release mode")
            return false
        }

        return true
    }

    fun verifyNetworkAndIntegrity(context: Context): Boolean {
        if (!verifyRuntimeIntegrity(context)) {
            return false
        }

        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val activeNetwork = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(activeNetwork) ?: return false
        val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val monitorOnline = NetworkMonitor.isNetworkConnected(context)

        return hasInternet && monitorOnline
    }

    fun verifyOrThrow(context: Context) {
        if (!verifyNetworkAndIntegrity(context)) {
            throw SecurityException("Security & Network verification failed. Studio conversion cannot proceed.")
        }
    }

    private fun detectHookingFrameworks(): Boolean {
        val knownHookPaths = listOf(
            "/system/framework/XposedBridge.jar",
            "/data/local/tmp/frida-server",
            "/system/bin/failsafe/su",
            "/system/xbin/daemonsu"
        )
        for (path in knownHookPaths) {
            try {
                if (File(path).exists()) return true
            } catch (_: Throwable) {
            }
        }

        try {
            val trace = Throwable().stackTrace
            for (element in trace) {
                val cls = element.className
                if (cls.contains("de.robv.android.xposed") || cls.contains("com.saurik.substrate")) {
                    return true
                }
            }
        } catch (_: Throwable) {
        }

        return false
    }
}
