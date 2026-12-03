package com.videoconverter.ads

import android.app.Activity
import android.content.Context

object AdMobManager {
    fun init(context: Context) {}

    fun isInterstitialReady(): Boolean = false

    fun isInterstitialCurrentlyLoading(): Boolean = false

    fun loadInterstitial(context: Context) {}

    fun loadRewarded(context: Context) {}

    fun showInterstitialAfterSplash(activity: Activity, onDismissed: () -> Unit = {}) {
        onDismissed()
    }

    fun showInterstitialAd(
        activity: Activity,
        respectCooldown: Boolean = true,
        onDismissed: () -> Unit = {}
    ) {
        onDismissed()
    }

    fun showRewardedAd(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onDismissed: () -> Unit = {}
    ) {
        onRewardEarned()
        onDismissed()
    }
}
