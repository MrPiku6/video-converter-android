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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.lang.ref.WeakReference

object AdMobManager {
    private const val TAG = "AdMobManager"

    // Official Google AdMob Test Ad Unit IDs (replace with your own for production)
    var interstitialAdUnitId: String = "ca-app-pub-3940256099942544/1033173712"
    var rewardedAdUnitId: String = "ca-app-pub-3940256099942544/5224354917"
    var bannerAdUnitId: String = "ca-app-pub-3940256099942544/9214589741"

    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null

    private var isInterstitialLoading = false
    private var isRewardedLoading = false
    private var isSdkInitializing = false
    @Volatile
    private var isShowingFullScreenAd = false
    private val _isSdkInitialized = MutableStateFlow(false)
    val isSdkInitialized: StateFlow<Boolean> = _isSdkInitialized.asStateFlow()

    private var lastInterstitialTime = 0L
    private var lastRewardedTime = 0L
    private const val INTERSTITIAL_MIN_INTERVAL_MS = 90_000L
    private const val REWARDED_GRACE_PERIOD_MS = 30_000L
    private const val REWARDED_WAIT_TIMEOUT_MS = 8_000L
    private const val REWARDED_RETRY_DELAY_MS = 1_000L

    private class PendingRewardedRequest(
        val activityRef: WeakReference<Activity>,
        val onRewardEarned: () -> Unit,
        val onDismissed: () -> Unit,
        val onNoInternet: () -> Unit,
        val onAdUnavailable: () -> Unit,
        val timeoutRunnable: Runnable,
        var retryRunnable: Runnable? = null,
        var retriesRemaining: Int = 1,
        var isCancelled: Boolean = false
    )

    private var pendingRewardedRequest: PendingRewardedRequest? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    fun init(context: Context) {
        val appContext = context.applicationContext
        try {
            if (!ConsentManager.getInstance(appContext).canRequestAds) return
            if (_isSdkInitialized.value) {
                loadInterstitial(appContext)
                loadRewarded(appContext)
                return
            }
            if (isSdkInitializing) return
            isSdkInitializing = true
            MobileAds.initialize(appContext) { initializationStatus ->
                isSdkInitializing = false
                _isSdkInitialized.value = true
                Log.d(TAG, "AdMob SDK Initialized: $initializationStatus")
                mainHandler.post {
                    loadInterstitial(appContext)
                    loadRewarded(appContext)
                }
            }
        } catch (e: Throwable) {
            isSdkInitializing = false
            Log.e(TAG, "Error initializing MobileAds", e)
        }
    }

    fun loadInterstitial(context: Context) {
        if (isInterstitialLoading || interstitialAd != null) return
        if (!ConsentManager.getInstance(context).canRequestAds) return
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
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitialAd = null
                    isInterstitialLoading = false
                    Log.w(TAG, "Interstitial Ad Failed to load: ${error.message}")
                }
            }
        )
    }

    fun loadRewarded(context: Context) {
        if (isRewardedLoading || rewardedAd != null) return
        if (!ConsentManager.getInstance(context).canRequestAds) return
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

                    val pending = pendingRewardedRequest
                    if (pending != null && !pending.isCancelled) {
                        clearPendingRewardedRequest(markCancelled = false)
                        val act = pending.activityRef.get()
                        if (act != null && !act.isFinishing && !act.isDestroyed) {
                            showLoadedRewardedAd(
                                activity = act,
                                ad = ad,
                                onRewardEarned = pending.onRewardEarned,
                                onDismissed = pending.onDismissed,
                                onAdUnavailable = pending.onAdUnavailable
                            )
                        } else {
                            pending.onAdUnavailable()
                        }
                    }
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                    isRewardedLoading = false
                    Log.w(TAG, "Rewarded Ad Failed to load: ${error.message}")

                    val pending = pendingRewardedRequest
                    if (pending != null && !pending.isCancelled) {
                        val act = pending.activityRef.get()
                        if (act != null &&
                            !act.isFinishing &&
                            !act.isDestroyed &&
                            pending.retriesRemaining > 0 &&
                            NetworkMonitor.isNetworkConnected(act)
                        ) {
                            pending.retriesRemaining -= 1
                            val retryTask = Runnable {
                                if (pendingRewardedRequest === pending && !pending.isCancelled) {
                                    loadRewarded(act.applicationContext)
                                }
                            }
                            pending.retryRunnable = retryTask
                            mainHandler.postDelayed(retryTask, REWARDED_RETRY_DELAY_MS)
                        } else {
                            clearPendingRewardedRequest(markCancelled = false)
                            if (act != null && !NetworkMonitor.isNetworkConnected(act)) {
                                pending.onNoInternet()
                            } else {
                                pending.onAdUnavailable()
                            }
                        }
                    }
                }
            }
        )
    }

    private fun showInterstitialInternal(
        activity: Activity,
        ad: InterstitialAd,
        onDismissed: () -> Unit
    ) {
        if (activity.isFinishing || activity.isDestroyed) {
            onDismissed()
            return
        }

        var callbackDispatched = false
        val previousInterstitialTime = lastInterstitialTime
        interstitialAd = null
        isShowingFullScreenAd = true
        lastInterstitialTime = System.currentTimeMillis()

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                isShowingFullScreenAd = false
                lastInterstitialTime = System.currentTimeMillis()
                loadInterstitial(activity.applicationContext)
                if (!callbackDispatched) {
                    callbackDispatched = true
                    onDismissed()
                }
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                isShowingFullScreenAd = false
                lastInterstitialTime = previousInterstitialTime
                loadInterstitial(activity.applicationContext)
                if (!callbackDispatched) {
                    callbackDispatched = true
                    onDismissed()
                }
            }
        }

        try {
            ad.show(activity)
        } catch (t: Throwable) {
            Log.e(TAG, "Error showing Interstitial Ad", t)
            isShowingFullScreenAd = false
            lastInterstitialTime = previousInterstitialTime
            loadInterstitial(activity.applicationContext)
            if (!callbackDispatched) {
                callbackDispatched = true
                onDismissed()
            }
        }
    }

    /**
     * Shows an Interstitial Ad on screen transitions (such as starting a conversion or
     * completing a conversion), respecting a 90-second (1:30) cooldown, preventing overlaps
     * while another full-screen ad is open, and avoiding showing an interstitial right after
     * a Rewarded Ad.
     */
    fun showInterstitialAd(
        activity: Activity,
        respectCooldown: Boolean = true,
        onDismissed: () -> Unit = {}
    ) {
        if (isShowingFullScreenAd) {
            onDismissed()
            return
        }

        if (!ConsentManager.getInstance(activity).canRequestAds) {
            onDismissed()
            return
        }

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

        showInterstitialInternal(activity, ad, onDismissed)
    }

    private fun clearPendingRewardedRequest(markCancelled: Boolean) {
        val pending = pendingRewardedRequest ?: return
        if (markCancelled) {
            pending.isCancelled = true
        }
        mainHandler.removeCallbacks(pending.timeoutRunnable)
        pending.retryRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingRewardedRequest = null
    }

    fun cancelPendingRewardedRequest() {
        clearPendingRewardedRequest(markCancelled = true)
    }

    /**
     * Drops cached ad objects and cancels pending requests when consent is not granted or revoked.
     */
    fun clearCachedAds() {
        clearPendingRewardedRequest(markCancelled = true)
        interstitialAd = null
        rewardedAd = null
    }

    fun showRewardedAd(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onDismissed: () -> Unit = {},
        onNoInternet: () -> Unit = onDismissed,
        onAdUnavailable: () -> Unit = onDismissed
    ) {
        clearPendingRewardedRequest(markCancelled = true)

        if (isShowingFullScreenAd) {
            onAdUnavailable()
            return
        }

        if (!ConsentManager.getInstance(activity).canRequestAds) {
            onAdUnavailable()
            return
        }

        if (!NetworkMonitor.isNetworkConnected(activity)) {
            onNoInternet()
            return
        }

        if (!SecurityGuard.verifyNetworkAndIntegrity(activity)) {
            onAdUnavailable()
            return
        }

        val ad = rewardedAd
        if (ad != null) {
            showLoadedRewardedAd(activity, ad, onRewardEarned, onDismissed, onAdUnavailable)
            return
        }

        val activityRef = WeakReference(activity)
        lateinit var request: PendingRewardedRequest
        val timeoutRunnable = Runnable {
            if (pendingRewardedRequest === request && !request.isCancelled) {
                clearPendingRewardedRequest(markCancelled = true)
                val act = request.activityRef.get()
                if (act != null && !NetworkMonitor.isNetworkConnected(act)) {
                    request.onNoInternet()
                } else {
                    request.onAdUnavailable()
                }
            }
        }
        request = PendingRewardedRequest(
            activityRef = activityRef,
            onRewardEarned = onRewardEarned,
            onDismissed = onDismissed,
            onNoInternet = onNoInternet,
            onAdUnavailable = onAdUnavailable,
            timeoutRunnable = timeoutRunnable
        )
        pendingRewardedRequest = request
        mainHandler.postDelayed(timeoutRunnable, REWARDED_WAIT_TIMEOUT_MS)
        loadRewarded(activity.applicationContext)
    }

    private fun showLoadedRewardedAd(
        activity: Activity,
        ad: RewardedAd,
        onRewardEarned: () -> Unit,
        onDismissed: () -> Unit,
        onAdUnavailable: () -> Unit
    ) {
        if (isShowingFullScreenAd || activity.isFinishing || activity.isDestroyed) {
            onAdUnavailable()
            return
        }

        var rewardGranted = false
        var callbackDispatched = false
        rewardedAd = null
        isShowingFullScreenAd = true

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                isShowingFullScreenAd = false
                lastRewardedTime = System.currentTimeMillis()
                loadRewarded(activity.applicationContext)
                if (callbackDispatched) return
                callbackDispatched = true
                if (rewardGranted) {
                    onRewardEarned()
                } else {
                    onDismissed()
                }
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                isShowingFullScreenAd = false
                loadRewarded(activity.applicationContext)
                if (callbackDispatched) return
                callbackDispatched = true
                onAdUnavailable()
            }
        }

        try {
            ad.show(activity) { _ ->
                rewardGranted = true
                lastRewardedTime = System.currentTimeMillis()
            }
        } catch (t: Throwable) {
            Log.e(TAG, "Error showing Rewarded Ad", t)
            isShowingFullScreenAd = false
            loadRewarded(activity.applicationContext)
            if (!callbackDispatched) {
                callbackDispatched = true
                onAdUnavailable()
            }
        }
    }

    fun isRewardedAdReady(): Boolean = rewardedAd != null
}
