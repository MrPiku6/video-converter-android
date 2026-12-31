package com.videoconverter.ui.navigation

import android.net.Uri
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.videoconverter.ads.AdMobManager
import com.videoconverter.data.model.VideoItem
import com.videoconverter.ui.components.AdaptiveBannerAdBar
import com.videoconverter.ui.screens.appsettings.AppSettingsScreen
import com.videoconverter.ui.screens.audioconverter.AudioConverterScreen
import com.videoconverter.ui.screens.completed.ConversionCompletedScreen
import com.videoconverter.ui.screens.features.FeaturesOverviewScreen
import com.videoconverter.ui.screens.history.HistoryScreen
import com.videoconverter.ui.screens.home.HomeScreen
import com.videoconverter.ui.screens.merge.MergeMediaScreen
import com.videoconverter.ui.screens.progress.ConversionProgressScreen
import com.videoconverter.ui.screens.queue.QueueScreen
import com.videoconverter.ui.screens.selectvideo.SelectVideoScreen
import com.videoconverter.ui.screens.settings.ConversionSettingsScreen
import com.videoconverter.ui.screens.settings.ConversionSettingsViewModel
import com.videoconverter.ui.screens.splash.SplashScreen
import com.videoconverter.util.FileUtils

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    sharedMedia: Pair<Long, VideoItem>? = null,
    onSharedMediaConsumed: () -> Unit = {}
) {
    val context = LocalContext.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isMobileAdsInitialized by AdMobManager.isSdkInitialized.collectAsState()
    // Skip Splash when cold-launched via Share Intent so Home stays under Convert and Splash cannot override navigation.
    val initialStartDestination = remember {
        if (sharedMedia != null) Screen.Home.route else Screen.Splash.route
    }

    LaunchedEffect(sharedMedia?.first) {
        val request = sharedMedia ?: return@LaunchedEffect
        val item = request.second
        val isAudio = item.mimeType.startsWith("audio/")

        if (navController.currentBackStackEntry?.destination?.route == Screen.Splash.route) {
            navController.navigate(Screen.Home.route) {
                popUpTo(Screen.Splash.route) { inclusive = true }
                launchSingleTop = true
            }
        }

        // Clear any stale batch selection so the shared file is always the active item.
        ConversionSettingsViewModel.pendingBatchVideos = listOf(item)

        val targetRoute = if (isAudio) {
            Screen.AudioConverter.createRoute(
                videoUri = item.uri.toString(),
                videoPath = item.path,
                videoName = item.displayName,
                mode = "audio_converter",
                durationMs = item.durationMs,
                sizeBytes = item.sizeBytes
            )
        } else {
            Screen.ConversionSettings.createRoute(
                videoUri = item.uri.toString(),
                videoPath = item.path,
                videoName = item.displayName,
                mode = "convert",
                durationMs = item.durationMs,
                sizeBytes = item.sizeBytes,
                width = item.width,
                height = item.height
            )
        }

        navController.navigate(targetRoute) {
            popUpTo(Screen.Home.route)
        }
        onSharedMediaConsumed()
    }

    val bottomBarRoutes = listOf(
        Screen.Home.route,
        Screen.Queue.route,
        Screen.History.route,
        Screen.Settings.route
    )
    val bannerRoutes = bottomBarRoutes + listOf(
        Screen.ConversionProgress.route,
        Screen.ConversionCompleted.route,
        Screen.FeaturesOverview.route
    )
    val shouldShowBottomBar = currentRoute in bottomBarRoutes
    val shouldShowBannerAd = currentRoute in bannerRoutes

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.navigationBars,
        bottomBar = {
            if (shouldShowBottomBar || shouldShowBannerAd) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (shouldShowBannerAd) {
                        AdaptiveBannerAdBar(
                            isMobileAdsInitialized = isMobileAdsInitialized,
                            applyNavigationBarsPadding = !shouldShowBottomBar
                        )
                    }
                    if (shouldShowBottomBar) {
                        BottomNavBar(
                            currentRoute = currentRoute,
                            onNavigate = { route ->
                                if (route == Screen.Home.route) {
                                    val popped = navController.popBackStack(Screen.Home.route, inclusive = false)
                                    if (!popped) {
                                        navController.navigate(Screen.Home.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                } else {
                                    navController.navigate(route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = initialStartDestination,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(280)
                ) + fadeIn(animationSpec = tween(280))
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(280)
                ) + fadeOut(animationSpec = tween(280))
            },
            popEnterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(280)
                ) + fadeIn(animationSpec = tween(280))
            },
            popExitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(280)
                ) + fadeOut(animationSpec = tween(280))
            }
        ) {
            // 0. Animated Splash Screen
            composable(
                route = Screen.Splash.route,
                enterTransition = { fadeIn(animationSpec = tween(300)) },
                exitTransition = { fadeOut(animationSpec = tween(400)) }
            ) {
                SplashScreen(
                    onSplashFinished = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Splash.route) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            // 1. Home
            composable(Screen.Home.route) {
                HomeScreen(
                    onNavigateToSelectVideo = { mode ->
                        navController.navigate(Screen.SelectVideo.createRoute(mode))
                    },
                    onNavigateToSettings = {
                        navController.navigate(Screen.Settings.route)
                    },
                    onNavigateToFeatures = {
                        navController.navigate(Screen.FeaturesOverview.route)
                    }
                )
            }

            // 2. Select Video / Audio
            composable(
                route = Screen.SelectVideo.route,
                arguments = listOf(
                    navArgument("mode") {
                        type = NavType.StringType
                        defaultValue = "convert"
                    }
                )
            ) { backStackEntry ->
                val mode = backStackEntry.arguments?.getString("mode") ?: "convert"
                SelectVideoScreen(
                    mode = mode,
                    onBack = { navController.popBackStack() },
                    onProceedWithVideos = { videos ->
                        if (videos.isNotEmpty()) {
                            ConversionSettingsViewModel.pendingBatchVideos = videos
                            val first = videos.first()
                            when (mode) {
                                "audio_converter" -> {
                                    navController.navigate(
                                        Screen.AudioConverter.createRoute(
                                            videoUri = first.uri.toString(),
                                            videoPath = first.path,
                                            videoName = first.displayName,
                                            mode = mode,
                                            durationMs = first.durationMs,
                                            sizeBytes = first.sizeBytes
                                        )
                                    )
                                }
                                "merge_video", "merge_audio" -> {
                                    navController.navigate(
                                        Screen.MergeMedia.createRoute(
                                            videoUri = first.uri.toString(),
                                            videoPath = first.path,
                                            videoName = first.displayName,
                                            mode = mode,
                                            durationMs = first.durationMs,
                                            sizeBytes = first.sizeBytes,
                                            width = first.width,
                                            height = first.height
                                        )
                                    )
                                }
                                else -> {
                                    navController.navigate(
                                        Screen.ConversionSettings.createRoute(
                                            videoUri = first.uri.toString(),
                                            videoPath = first.path,
                                            videoName = first.displayName,
                                            mode = mode,
                                            durationMs = first.durationMs,
                                            sizeBytes = first.sizeBytes,
                                            width = first.width,
                                            height = first.height
                                        )
                                    )
                                }
                            }
                        }
                    }
                )
            }

            // 3. Conversion Settings (Video Convert, Trim, Compress, Batch, Extract Audio)
            composable(
                route = Screen.ConversionSettings.route,
                arguments = listOf(
                    navArgument("videoUri") { type = NavType.StringType; defaultValue = "" },
                    navArgument("videoPath") { type = NavType.StringType; defaultValue = "" },
                    navArgument("videoName") { type = NavType.StringType; defaultValue = "Video" },
                    navArgument("mode") { type = NavType.StringType; defaultValue = "convert" },
                    navArgument("durationMs") { type = NavType.LongType; defaultValue = 0L },
                    navArgument("sizeBytes") { type = NavType.LongType; defaultValue = 0L },
                    navArgument("width") { type = NavType.IntType; defaultValue = 0 },
                    navArgument("height") { type = NavType.IntType; defaultValue = 0 }
                )
            ) { backStackEntry ->
                val uriStr = backStackEntry.arguments?.getString("videoUri") ?: ""
                val pathStr = backStackEntry.arguments?.getString("videoPath") ?: ""
                val nameStr = backStackEntry.arguments?.getString("videoName") ?: "Video"
                val mode = backStackEntry.arguments?.getString("mode") ?: "convert"
                val durationMs = backStackEntry.arguments?.getLong("durationMs") ?: 0L
                val sizeBytes = backStackEntry.arguments?.getLong("sizeBytes") ?: 0L
                val width = backStackEntry.arguments?.getInt("width") ?: 0
                val height = backStackEntry.arguments?.getInt("height") ?: 0

                val videoItem = remember(uriStr, pathStr, nameStr, mode, durationMs, sizeBytes, width, height) {
                    VideoItem(
                        id = uriStr.hashCode().toLong(),
                        uri = Uri.parse(uriStr),
                        path = pathStr,
                        displayName = nameStr,
                        durationMs = durationMs,
                        sizeBytes = sizeBytes,
                        width = width,
                        height = height,
                        dateModified = 0L,
                        mimeType = if (mode == "audio") "audio/*" else "video/mp4"
                    )
                }

                ConversionSettingsScreen(
                    videoItem = videoItem,
                    mode = mode,
                    onBack = { navController.popBackStack() },
                    onStartConversion = {
                        navController.navigate(Screen.ConversionProgress.route) {
                            popUpTo(Screen.Home.route)
                        }
                        (context as? android.app.Activity)?.let { activity ->
                            AdMobManager.showInterstitialAd(activity)
                        }
                    }
                )
            }

            // 3b. Studio Audio Converter Screen
            composable(
                route = Screen.AudioConverter.route,
                arguments = listOf(
                    navArgument("videoUri") { type = NavType.StringType; defaultValue = "" },
                    navArgument("videoPath") { type = NavType.StringType; defaultValue = "" },
                    navArgument("videoName") { type = NavType.StringType; defaultValue = "Audio" },
                    navArgument("mode") { type = NavType.StringType; defaultValue = "audio_converter" },
                    navArgument("durationMs") { type = NavType.LongType; defaultValue = 0L },
                    navArgument("sizeBytes") { type = NavType.LongType; defaultValue = 0L }
                )
            ) { backStackEntry ->
                val uriStr = backStackEntry.arguments?.getString("videoUri") ?: ""
                val pathStr = backStackEntry.arguments?.getString("videoPath") ?: ""
                val nameStr = backStackEntry.arguments?.getString("videoName") ?: "Audio"
                val mode = backStackEntry.arguments?.getString("mode") ?: "audio_converter"
                val durationMs = backStackEntry.arguments?.getLong("durationMs") ?: 0L
                val sizeBytes = backStackEntry.arguments?.getLong("sizeBytes") ?: 0L

                val mediaItem = remember(uriStr, pathStr, nameStr, durationMs, sizeBytes) {
                    VideoItem(
                        id = uriStr.hashCode().toLong(),
                        uri = Uri.parse(uriStr),
                        path = pathStr,
                        displayName = nameStr,
                        durationMs = durationMs,
                        sizeBytes = sizeBytes,
                        width = 0,
                        height = 0,
                        dateModified = 0L,
                        mimeType = "audio/mpeg"
                    )
                }

                AudioConverterScreen(
                    sourceItem = mediaItem,
                    onBack = { navController.popBackStack() },
                    onStartConversion = {
                        navController.navigate(Screen.ConversionProgress.route) {
                            popUpTo(Screen.Home.route)
                        }
                        (context as? android.app.Activity)?.let { activity ->
                            AdMobManager.showInterstitialAd(activity)
                        }
                    }
                )
            }

            // 3c. Merge Video & Merge Audio Studio Screen
            composable(
                route = Screen.MergeMedia.route,
                arguments = listOf(
                    navArgument("videoUri") { type = NavType.StringType; defaultValue = "" },
                    navArgument("videoPath") { type = NavType.StringType; defaultValue = "" },
                    navArgument("videoName") { type = NavType.StringType; defaultValue = "Clip" },
                    navArgument("mode") { type = NavType.StringType; defaultValue = "merge_video" },
                    navArgument("durationMs") { type = NavType.LongType; defaultValue = 0L },
                    navArgument("sizeBytes") { type = NavType.LongType; defaultValue = 0L },
                    navArgument("width") { type = NavType.IntType; defaultValue = 0 },
                    navArgument("height") { type = NavType.IntType; defaultValue = 0 }
                )
            ) { backStackEntry ->
                val uriStr = backStackEntry.arguments?.getString("videoUri") ?: ""
                val pathStr = backStackEntry.arguments?.getString("videoPath") ?: ""
                val nameStr = backStackEntry.arguments?.getString("videoName") ?: "Clip"
                val mode = backStackEntry.arguments?.getString("mode") ?: "merge_video"
                val durationMs = backStackEntry.arguments?.getLong("durationMs") ?: 0L
                val sizeBytes = backStackEntry.arguments?.getLong("sizeBytes") ?: 0L
                val width = backStackEntry.arguments?.getInt("width") ?: 0
                val height = backStackEntry.arguments?.getInt("height") ?: 0

                val initialClip = VideoItem(
                    id = System.currentTimeMillis(),
                    uri = Uri.parse(uriStr),
                    path = pathStr,
                    displayName = nameStr,
                    durationMs = durationMs,
                    sizeBytes = sizeBytes,
                    width = width,
                    height = height,
                    dateModified = System.currentTimeMillis(),
                    mimeType = if (mode == "merge_audio") "audio/mpeg" else "video/mp4"
                )

                MergeMediaScreen(
                    initialVideoItem = initialClip,
                    mode = mode,
                    onBack = { navController.popBackStack() },
                    onStartConversion = {
                        navController.navigate(Screen.ConversionProgress.route) {
                            popUpTo(Screen.Home.route)
                        }
                        (context as? android.app.Activity)?.let { activity ->
                            AdMobManager.showInterstitialAd(activity)
                        }
                    }
                )
            }

            // 4. Conversion Progress
            composable(Screen.ConversionProgress.route) {
                ConversionProgressScreen(
                    onBack = { navController.navigate(Screen.Home.route) },
                    onConversionCompleted = {
                        com.videoconverter.ads.ProFeatureManager.consumeUnlockedFeatures()
                        navController.navigate(Screen.ConversionCompleted.route) {
                            popUpTo(Screen.Home.route)
                        }
                        (context as? android.app.Activity)?.let { activity ->
                            AdMobManager.showInterstitialAd(activity)
                        }
                    }
                )
            }

            // 5. Conversion Completed
            composable(Screen.ConversionCompleted.route) {
                ConversionCompletedScreen(
                    onBack = { navController.navigate(Screen.Home.route) },
                    onConvertAnother = {
                        navController.navigate(Screen.SelectVideo.createRoute("convert")) {
                            popUpTo(Screen.Home.route)
                        }
                    },
                    onPlayVideo = { uri, title ->
                        FileUtils.playMediaWithExternalApp(context, uri, title)
                    }
                )
            }

            // 6. Queue
            composable(Screen.Queue.route) {
                QueueScreen(
                    onNavigateToProgress = {
                        navController.navigate(Screen.ConversionProgress.route)
                    }
                )
            }

            // 7. History
            composable(Screen.History.route) {
                HistoryScreen(
                    onPlayVideo = { uri, title ->
                        FileUtils.playMediaWithExternalApp(context, uri, title)
                    }
                )
            }

            // 8. Settings
            composable(Screen.Settings.route) {
                AppSettingsScreen(
                    onNavigateToFeatures = {
                        navController.navigate(Screen.FeaturesOverview.route)
                    }
                )
            }

            // 9. Features Overview
            composable(Screen.FeaturesOverview.route) {
                FeaturesOverviewScreen(
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
