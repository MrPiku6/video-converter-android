package com.videoconverter.ui.components

import android.util.Log
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.videoconverter.ads.AdMobManager
import com.videoconverter.ads.ConsentManager
import com.videoconverter.ui.theme.DividerColor
import com.videoconverter.ui.theme.LocalThemeIsDark
import com.videoconverter.util.NetworkMonitor

private const val BANNER_TAG = "AdaptiveBannerAd"

/**
 * Anchored Adaptive Banner Ad bar adapted for Video Converter's dark/light theme.
 * Remains completely collapsed (0dp height, no blank gap) until an ad loads, then
 * renders at exact pixel-to-dp height without clipping.
 */
@Composable
fun AdaptiveBannerAdBar(
    isMobileAdsInitialized: Boolean,
    applyNavigationBarsPadding: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (LocalInspectionMode.current || !isMobileAdsInitialized) return

    val unitId = AdMobManager.bannerAdUnitId
    if (unitId.isBlank()) return

    val context = LocalContext.current
    val consentManager = remember(context) { ConsentManager.getInstance(context) }
    val canRequestAds by consentManager.canRequestAdsFlow.collectAsState()
    if (!canRequestAds) return

    val isDark = LocalThemeIsDark.current
    val bannerBackground = if (isDark) Color(0xF5090B14) else Color(0xFAFFFFFF)

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val density = LocalDensity.current
        val adWidthDp = maxWidth.value.toInt().coerceAtLeast(320)

        val adSize = remember(context, adWidthDp) {
            AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, adWidthDp)
        }
        val minBannerHeightDp = remember(adSize, density, context) {
            val heightPx = adSize.getHeightInPixels(context)
            if (heightPx > 0) {
                with(density) { heightPx.toDp() }.coerceAtLeast(50.dp)
            } else {
                adSize.height.coerceAtLeast(50).dp
            }
        }

        var isAdLoaded by remember(unitId, adWidthDp) { mutableStateOf(false) }
        var hasFailedToLoad by remember(unitId, adWidthDp) { mutableStateOf(false) }

        val adView = remember(context, unitId, adSize) {
            AdView(context).apply {
                setAdSize(adSize)
                adUnitId = unitId
                adListener = object : AdListener() {
                    override fun onAdLoaded() {
                        Log.d(BANNER_TAG, "Banner ad loaded ($adWidthDp dp)")
                        hasFailedToLoad = false
                        isAdLoaded = true
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.w(BANNER_TAG, "Banner ad failed [${error.code}]: ${error.message}")
                        hasFailedToLoad = true
                        isAdLoaded = false
                    }
                }
            }
        }

        LaunchedEffect(adView) {
            if (consentManager.canRequestAds && NetworkMonitor.isNetworkConnected(context)) {
                hasFailedToLoad = false
                runCatching { adView.loadAd(AdRequest.Builder().build()) }
            } else {
                hasFailedToLoad = true
                isAdLoaded = false
            }
        }

        val lifecycleOwner = LocalLifecycleOwner.current
        DisposableEffect(lifecycleOwner, adView) {
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> runCatching {
                        if ((hasFailedToLoad || !isAdLoaded) &&
                            consentManager.canRequestAds &&
                            NetworkMonitor.isNetworkConnected(context)
                        ) {
                            hasFailedToLoad = false
                            adView.loadAd(AdRequest.Builder().build())
                        }
                        adView.resume()
                    }
                    Lifecycle.Event.ON_PAUSE -> runCatching { adView.pause() }
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
            }
        }

        DisposableEffect(adView) {
            onDispose {
                runCatching { adView.destroy() }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isAdLoaded) {
                        Modifier
                            .background(bannerBackground)
                            .then(if (applyNavigationBarsPadding) Modifier.navigationBarsPadding() else Modifier)
                    } else {
                        Modifier.layout { measurable, constraints ->
                            // Measure AdView at full adaptive size while occupying 0px height until onAdLoaded()
                            measurable.measure(constraints)
                            val width = if (constraints.hasBoundedWidth) constraints.maxWidth else 0
                            layout(width, 0) {}
                        }
                    }
                )
                .testTag("adaptive_banner_ad_bar")
        ) {
            if (isAdLoaded) {
                HorizontalDivider(thickness = 1.dp, color = DividerColor)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 6.dp)
                    .heightIn(min = minBannerHeightDp)
                    .wrapContentHeight(),
                contentAlignment = Alignment.Center
            ) {
                AndroidView(
                    factory = {
                        (adView.parent as? ViewGroup)?.removeView(adView)
                        adView
                    },
                    update = { view ->
                        if (isAdLoaded) {
                            view.requestLayout()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                )
            }
        }
    }
}
