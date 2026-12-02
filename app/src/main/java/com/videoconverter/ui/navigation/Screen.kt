package com.videoconverter.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object SelectVideo : Screen("select_video?mode={mode}") {
        fun createRoute(mode: String = "convert") = "select_video?mode=$mode"
    }
    object ConversionSettings : Screen("conversion_settings?videoUri={videoUri}&videoPath={videoPath}&videoName={videoName}&mode={mode}&durationMs={durationMs}&sizeBytes={sizeBytes}&width={width}&height={height}") {
        fun createRoute(
            videoUri: String,
            videoPath: String,
            videoName: String,
            mode: String = "convert",
            durationMs: Long = 0L,
            sizeBytes: Long = 0L,
            width: Int = 0,
            height: Int = 0
        ): String {
            val encodedUri = java.net.URLEncoder.encode(videoUri, "UTF-8")
            val encodedPath = java.net.URLEncoder.encode(videoPath, "UTF-8")
            val encodedName = java.net.URLEncoder.encode(videoName, "UTF-8")
            return "conversion_settings?videoUri=$encodedUri&videoPath=$encodedPath&videoName=$encodedName&mode=$mode&durationMs=$durationMs&sizeBytes=$sizeBytes&width=$width&height=$height"
        }
    }
    object AudioConverter : Screen("audio_converter?videoUri={videoUri}&videoPath={videoPath}&videoName={videoName}&mode={mode}&durationMs={durationMs}&sizeBytes={sizeBytes}") {
        fun createRoute(
            videoUri: String,
            videoPath: String,
            videoName: String,
            mode: String = "audio_converter",
            durationMs: Long = 0L,
            sizeBytes: Long = 0L
        ): String {
            val encodedUri = java.net.URLEncoder.encode(videoUri, "UTF-8")
            val encodedPath = java.net.URLEncoder.encode(videoPath, "UTF-8")
            val encodedName = java.net.URLEncoder.encode(videoName, "UTF-8")
            return "audio_converter?videoUri=$encodedUri&videoPath=$encodedPath&videoName=$encodedName&mode=$mode&durationMs=$durationMs&sizeBytes=$sizeBytes"
        }
    }
    object MergeMedia : Screen("merge_media?videoUri={videoUri}&videoPath={videoPath}&videoName={videoName}&mode={mode}&durationMs={durationMs}&sizeBytes={sizeBytes}&width={width}&height={height}") {
        fun createRoute(
            videoUri: String,
            videoPath: String,
            videoName: String,
            mode: String = "merge_video",
            durationMs: Long = 0L,
            sizeBytes: Long = 0L,
            width: Int = 0,
            height: Int = 0
        ): String {
            val encodedUri = java.net.URLEncoder.encode(videoUri, "UTF-8")
            val encodedPath = java.net.URLEncoder.encode(videoPath, "UTF-8")
            val encodedName = java.net.URLEncoder.encode(videoName, "UTF-8")
            return "merge_media?videoUri=$encodedUri&videoPath=$encodedPath&videoName=$encodedName&mode=$mode&durationMs=$durationMs&sizeBytes=$sizeBytes&width=$width&height=$height"
        }
    }
    object ConversionProgress : Screen("conversion_progress")
    object ConversionCompleted : Screen("conversion_completed")
    object Queue : Screen("queue")
    object History : Screen("history")
    object Settings : Screen("settings")
    object FeaturesOverview : Screen("features_overview")
}
