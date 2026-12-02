package com.videoconverter.ads

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.videoconverter.security.SecurityGuard
import com.videoconverter.util.NetworkMonitor
import java.lang.ref.WeakReference

object AdMobManager {
    private const val TAG = "AdMobManager"

    var interstitialAdUnitId: String = "ca-app-pub-3940256099942544/1033173712"
    var rewardedAdUnitId: String = "ca-app-pub-3940256099942544/5224354917"

    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null

    private var isInterstitialLoading = false
    private var isRewardedLoading = false
    private var isSdkInitialized = false

    private var lastInterstitialTime = 0L
    private var lastRewardedTime = 0L
    private const val INTERSTITIAL_MIN_INTERVAL_MS = 25_000L
    private const val REWARDED_GRACE_PERIOD_MS = 12_000L
    private const val SPLASH_LATE_SHOW_WINDOW_MS = 8_000L

    private var pendingSplashActivityRef: WeakReference<Activity>? = null
    private var pendingSplashRequestedAtMs: Long = 0L
    private val mainHandler = Handler(Looper.getMainLooper())

    fun init(context: Context) {
        val appContext = context.applicationContext
        try {
            if (isSdkInitialized) {
                loadInterstitial(appContext)
                loadRewarded(appContext)
                return
            }
            MobileAds.initialize(appContext) { initializationStatus ->
                isSdkInitialized = true
                Log.d(TAG, "AdMob SDK Initialized: $initializationStatus")
                mainHandler.post {
                    loadInterstitial(appContext)
                    loadRewarded(appContext)
                }
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Error initializing MobileAds", e)
        }
    }

    fun isInterstitialReady(): Boolean = interstitialAd != null

    fun isInterstitialCurrentlyLoading(): Boolean = isInterstitialLoading

    fun loadInterstitial(context: Context) {
        if (isInterstitialLoading || interstitialAd != null) return
        if (!NetworkMonitor.isNetworkConnected(context)) return

        isInterstitialLoading = true
        val appContext = context.applicationContext
        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(
            appContext,
            interstitialAdUnitId,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    isInterstitialLoading = false
                    Log.d(TAG, "Interstitial Ad Loaded successfully")

                    // If splash finished while the interstitial was still loading, show it now
                    val pendingActivity = pendingSplashActivityRef?.get()
                    val elapsedSinceSplash = System.currentTimeMillis() - pendingSplashRequestedAtMs
                    if (pendingActivity != null &&
                        !pendingActivity.isFinishing &&
                        !pendingActivity.isDestroyed &&
                        elapsedSinceSplash in 0..SPLASH_LATE_SHOW_WINDOW_MS
                    ) {
                        pendingSplashActivityRef = null
                        pendingSplashRequestedAtMs = 0L
                        showInterstitialInternal(pendingActivity, ad) {}
                    } else {
                        pendingSplashActivityRef = null
                    }
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitialAd = null
                    isInterstitialLoading = false
                    pendingSplashActivityRef = null
                    Log.w(TAG, "Interstitial Ad Failed to load: ${error.message}")
                }
            }
        )
    }

    fun loadRewarded(context: Context) {
        if (isRewardedLoading || rewardedAd != null) return
        if (!NetworkMonitor.isNetworkConnected(context)) return

        isRewardedLoading = true
        val appContext = context.applicationContext
        val adRequest = AdRequest.Builder().build()
        RewardedAd.load(
            appContext,
            rewardedAdUnitId,
            adRequest,
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    isRewardedLoading = false
                    Log.d(TAG, "Rewarded Ad Loaded successfully")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                    isRewardedLoading = false
                    Log.w(TAG, "Rewarded Ad Failed to load: ${error.message}")
                }
            }
        )
    }

    private fun showInterstitialInternal(
        activity: Activity,
        ad: InterstitialAd,
        onDismissed: () -> Unit
    ) {
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                lastInterstitialTime = System.currentTimeMillis()
                loadInterstitial(activity.applicationContext)
                onDismissed()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                interstitialAd = null
                loadInterstitial(activity.applicationContext)
                onDismissed()
            }
        }
        ad.show(activity)
    }

    fun showInterstitialAfterSplash(activity: Activity, onDismissed: () -> Unit = {}) {
        if (!SecurityGuard.verifyNetworkAndIntegrity(activity)) {
            onDismissed()
            return
        }

        val ad = interstitialAd
        if (ad == null) {
            pendingSplashActivityRef = WeakReference(activity)
            pendingSplashRequestedAtMs = System.currentTimeMillis()
            loadInterstitial(activity.applicationContext)
            onDismissed()
            return
        }

        pendingSplashActivityRef = null
        pendingSplashRequestedAtMs = 0L
        showInterstitialInternal(activity, ad, onDismissed)
    }

    /**
     * Shows an Interstitial Ad on screen transitions (such as starting a conversion or
     * completing a conversion), respecting a reasonable cooldown and avoiding showing
     * an interstitial right after the user just watched a Rewarded Ad.
     */
    fun showInterstitialAd(
        activity: Activity,
        respectCooldown: Boolean = true,
        onDismissed: () -> Unit = {}
    ) {
        if (!SecurityGuard.verifyNetworkAndIntegrity(activity)) {
            onDismissed()
            return
        }

        val now = System.currentTimeMillis()
        if (respectCooldown) {
            if (now - lastInterstitialTime < INTERSTITIAL_MIN_INTERVAL_MS) {
                loadInterstitial(activity.applicationContext)
                onDismissed()
                return
            }
            if (now - lastRewardedTime < REWARDED_GRACE_PERIOD_MS) {
                loadInterstitial(activity.applicationContext)
                onDismissed()
                return
            }
        }

        val ad = interstitialAd
        if (ad == null) {
            loadInterstitial(activity.applicationContext)
            onDismissed()
            return
        }

        pendingSplashActivityRef = null
        showInterstitialInternal(activity, ad, onDismissed)
    }

    fun showRewardedAd(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onDismissed: () -> Unit = {}
    ) {
        if (!SecurityGuard.verifyNetworkAndIntegrity(activity)) {
            onDismissed()
            return
        }

        val ad = rewardedAd
        if (ad == null) {
            loadRewarded(activity.applicationContext)
            // If ad hasn't finished loading yet, retry loading and allow fallback if needed
            onDismissed()
            return
        }

        var rewardGranted = false

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                lastRewardedTime = System.currentTimeMillis()
                loadRewarded(activity.applicationContext)
                if (rewardGranted) {
                    onRewardEarned()
                }
                onDismissed()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                rewardedAd = null
                loadRewarded(activity.applicationContext)
                onDismissed()
            }
        }

        ad.show(activity) { _ ->
            rewardGranted = true
            lastRewardedTime = System.currentTimeMillis()
        }
    }

    fun isRewardedAdReady(): Boolean = rewardedAd != null
}
