package com.videoconverter.data.model

import com.example.BuildConfig

enum class AppTheme(val displayName: String, val description: String) {
    DARK("Dark Studio (Default)", "Deep OLED-friendly studio dark interface"),
    LIGHT("Light Mode", "High-contrast daylight theme"),
    SYSTEM("Follow System", "Automatically match Android device theme")
}

enum class FileNamingPattern(
    val displayName: String,
    val exampleName: String,
    val description: String
) {
    SUFFIX_CONVERTED(
        "Original + _converted",
        "MyClip_converted.mp4",
        "Appends _converted suffix to the source file name"
    ),
    FORMAT_RES(
        "Original + Format & Resolution",
        "MyClip_MP4_1080p.mp4",
        "Appends output container and resolution tag"
    ),
    TIMESTAMP_PREFIX(
        "Date & Time + Original",
        "20261025_MyClip.mp4",
        "Prefixes timestamp for chronological studio organization"
    ),
    ORIGINAL_CLEAN(
        "Keep Clean Original Name",
        "MyClip.mp4",
        "Uses original file name without extra suffixes"
    )
}

data class AppSettings(
    // 1. Video Defaults & Encoding
    val defaultFormat: OutputFormat = OutputFormat.MP4,
    val defaultCodec: VideoCodec = VideoCodec.H264,
    val defaultX264Preset: X264Preset = X264Preset.MEDIUM,
    val defaultPixelFormat: VideoPixelFormat = VideoPixelFormat.AUTO,
    val defaultResolution: VideoResolution = VideoResolution.ORIGINAL,
    val defaultFps: VideoFps = VideoFps.ORIGINAL,
    val defaultQuality: QualityPreset = QualityPreset.HIGH,
    val defaultAspectRatio: AspectRatioPreset = AspectRatioPreset.ORIGINAL,
    val defaultAspectScaleMode: AspectRatioScaleMode = AspectRatioScaleMode.PAD_BLACK,
    val defaultForceResolution: ForceResolutionPreset = ForceResolutionPreset.OFF,

    // 2. Audio Defaults & Surround
    val defaultAudioFormat: OutputFormat = OutputFormat.MP3,
    val defaultAudioCodec: AudioCodec = AudioCodec.AAC,
    val defaultAudioBitrateKbps: Int = 192,
    val defaultAudioBitrateMode: AudioBitrateMode = AudioBitrateMode.CBR,
    val defaultAudioChannels: AudioChannelLayout = AudioChannelLayout.ORIGINAL,
    val defaultAudioSampleRateHz: Int = 0, // 0 = Original
    val defaultNormalizeAudio: Boolean = false,
    val keepOriginalAudio: Boolean = true,

    // 3. Engine, Hardware & dav1d Decoder
    val enableHardwareAcceleration: Boolean = false,
    val enableDav1dDecoder: Boolean = true,
    val cpuThreadCount: Int = 0, // 0 = Auto (All Cores), 2, 4, 6, 8
    val enableFaststart: Boolean = true,
    val preserveMetadata: Boolean = true,

    // 4. Storage, File Naming & Queue
    val outputFolder: String = "/storage/emulated/0/Movies/VideoConverter",
    val fileNamingPattern: FileNamingPattern = FileNamingPattern.SUFFIX_CONVERTED,
    val overwriteExistingFiles: Boolean = false,
    val autoDeleteTempFiles: Boolean = true,
    val maxConcurrentTasks: Int = 1, // 1, 2, 3

    // 5. Appearance, Notifications & Haptics
    val theme: AppTheme = AppTheme.DARK,
    val showNotifications: Boolean = true,
    val enableVibrationFeedback: Boolean = true,

    // 6. About & Engine Info
    val ffmpegVersion: String = "Studio Core",
    // Always follows versionName from app/build.gradle.kts, so it can't go out of sync again
    val appVersion: String = "v${BuildConfig.VERSION_NAME}"
)
