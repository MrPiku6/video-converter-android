package com.videoconverter.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.videoconverter.data.model.AppSettings
import com.videoconverter.data.model.AppTheme
import com.videoconverter.data.model.AspectRatioPreset
import com.videoconverter.data.model.AspectRatioScaleMode
import com.videoconverter.data.model.AudioBitrateMode
import com.videoconverter.data.model.AudioChannelLayout
import com.videoconverter.data.model.AudioCodec
import com.videoconverter.data.model.FileNamingPattern
import com.videoconverter.data.model.ForceResolutionPreset
import com.videoconverter.data.model.OutputFormat
import com.videoconverter.data.model.QualityPreset
import com.videoconverter.data.model.VideoCodec
import com.videoconverter.data.model.VideoFps
import com.videoconverter.data.model.VideoPixelFormat
import com.videoconverter.data.model.VideoResolution
import com.videoconverter.data.model.X264Preset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_settings")

class PreferencesManager(private val context: Context) {

    private object PreferencesKeys {
        // Video Defaults
        val DEFAULT_FORMAT = stringPreferencesKey("default_format")
        val DEFAULT_CODEC = stringPreferencesKey("default_codec")
        val DEFAULT_X264_PRESET = stringPreferencesKey("default_x264_preset")
        val DEFAULT_PIXEL_FORMAT = stringPreferencesKey("default_pixel_format")
        val DEFAULT_RESOLUTION = stringPreferencesKey("default_resolution")
        val DEFAULT_FPS = stringPreferencesKey("default_fps")
        val DEFAULT_QUALITY = stringPreferencesKey("default_quality")
        val DEFAULT_ASPECT_RATIO = stringPreferencesKey("default_aspect_ratio")
        val DEFAULT_ASPECT_SCALE_MODE = stringPreferencesKey("default_aspect_scale_mode")
        val DEFAULT_FORCE_RESOLUTION = stringPreferencesKey("default_force_resolution")

        // Audio Defaults
        val DEFAULT_AUDIO_FORMAT = stringPreferencesKey("default_audio_format")
        val DEFAULT_AUDIO_CODEC = stringPreferencesKey("default_audio_codec")
        val DEFAULT_AUDIO_BITRATE = intPreferencesKey("default_audio_bitrate")
        val DEFAULT_AUDIO_BITRATE_MODE = stringPreferencesKey("default_audio_bitrate_mode")
        val DEFAULT_AUDIO_CHANNELS = stringPreferencesKey("default_audio_channels")
        val DEFAULT_AUDIO_SAMPLE_RATE = intPreferencesKey("default_audio_sample_rate")
        val DEFAULT_NORMALIZE_AUDIO = booleanPreferencesKey("default_normalize_audio")
        val KEEP_AUDIO = booleanPreferencesKey("keep_audio")

        // Engine & Decoder
        val HW_ACCELERATION = booleanPreferencesKey("hw_acceleration")
        val ENABLE_DAV1D_DECODER = booleanPreferencesKey("enable_dav1d_decoder")
        val CPU_THREAD_COUNT = intPreferencesKey("cpu_thread_count")
        val ENABLE_FASTSTART = booleanPreferencesKey("enable_faststart")
        val PRESERVE_METADATA = booleanPreferencesKey("preserve_metadata")

        // Storage & Queue
        val OUTPUT_FOLDER = stringPreferencesKey("output_folder")
        val FILE_NAMING_PATTERN = stringPreferencesKey("file_naming_pattern")
        val OVERWRITE_EXISTING = booleanPreferencesKey("overwrite_existing")
        val AUTO_DELETE_TEMP = booleanPreferencesKey("auto_delete_temp")
        val MAX_CONCURRENT_TASKS = intPreferencesKey("max_concurrent_tasks")

        // Appearance & Notifications
        val APP_THEME = stringPreferencesKey("app_theme")
        val SHOW_NOTIFICATIONS = booleanPreferencesKey("show_notifications")
        val ENABLE_VIBRATION = booleanPreferencesKey("enable_vibration")
    }

    val appSettingsFlow: Flow<AppSettings> = context.dataStore.data.map { preferences ->
        val formatName = preferences[PreferencesKeys.DEFAULT_FORMAT] ?: OutputFormat.MP4.name
        val codecName = preferences[PreferencesKeys.DEFAULT_CODEC] ?: VideoCodec.H264.name
        val presetName = preferences[PreferencesKeys.DEFAULT_X264_PRESET] ?: X264Preset.MEDIUM.name
        val pixFmtName = preferences[PreferencesKeys.DEFAULT_PIXEL_FORMAT] ?: VideoPixelFormat.AUTO.name
        val resName = preferences[PreferencesKeys.DEFAULT_RESOLUTION] ?: VideoResolution.ORIGINAL.name
        val fpsName = preferences[PreferencesKeys.DEFAULT_FPS] ?: VideoFps.ORIGINAL.name
        val qualityName = preferences[PreferencesKeys.DEFAULT_QUALITY] ?: QualityPreset.HIGH.name
        val aspectName = preferences[PreferencesKeys.DEFAULT_ASPECT_RATIO] ?: AspectRatioPreset.ORIGINAL.name
        val aspectModeName = preferences[PreferencesKeys.DEFAULT_ASPECT_SCALE_MODE] ?: AspectRatioScaleMode.PAD_BLACK.name
        val forceResName = preferences[PreferencesKeys.DEFAULT_FORCE_RESOLUTION] ?: ForceResolutionPreset.OFF.name

        val audioFormatName = preferences[PreferencesKeys.DEFAULT_AUDIO_FORMAT] ?: OutputFormat.MP3.name
        val audioCodecName = preferences[PreferencesKeys.DEFAULT_AUDIO_CODEC] ?: AudioCodec.AAC.name
        val audioBitrate = preferences[PreferencesKeys.DEFAULT_AUDIO_BITRATE] ?: 192
        val audioBitrateModeName = preferences[PreferencesKeys.DEFAULT_AUDIO_BITRATE_MODE] ?: AudioBitrateMode.CBR.name
        val audioChannelsName = preferences[PreferencesKeys.DEFAULT_AUDIO_CHANNELS] ?: AudioChannelLayout.ORIGINAL.name
        val audioSampleRate = preferences[PreferencesKeys.DEFAULT_AUDIO_SAMPLE_RATE] ?: 0
        val normalizeAudio = preferences[PreferencesKeys.DEFAULT_NORMALIZE_AUDIO] ?: false
        val keepAudio = preferences[PreferencesKeys.KEEP_AUDIO] ?: true

        val hwAcc = preferences[PreferencesKeys.HW_ACCELERATION] ?: false
        val dav1d = preferences[PreferencesKeys.ENABLE_DAV1D_DECODER] ?: true
        val threads = preferences[PreferencesKeys.CPU_THREAD_COUNT] ?: 0
        val faststart = preferences[PreferencesKeys.ENABLE_FASTSTART] ?: true
        val preserveMeta = preferences[PreferencesKeys.PRESERVE_METADATA] ?: true

        val folder = preferences[PreferencesKeys.OUTPUT_FOLDER] ?: "/storage/emulated/0/Movies/VideoConverter"
        val namingName = preferences[PreferencesKeys.FILE_NAMING_PATTERN] ?: FileNamingPattern.SUFFIX_CONVERTED.name
        val overwrite = preferences[PreferencesKeys.OVERWRITE_EXISTING] ?: false
        val autoDelete = preferences[PreferencesKeys.AUTO_DELETE_TEMP] ?: true
        val maxConcurrent = preferences[PreferencesKeys.MAX_CONCURRENT_TASKS] ?: 1

        val themeName = preferences[PreferencesKeys.APP_THEME] ?: AppTheme.DARK.name
        val notifications = preferences[PreferencesKeys.SHOW_NOTIFICATIONS] ?: true
        val vibration = preferences[PreferencesKeys.ENABLE_VIBRATION] ?: true

        val parsedAspect = runCatching { AspectRatioPreset.valueOf(aspectName) }.getOrDefault(AspectRatioPreset.ORIGINAL)
        val parsedRes = runCatching { VideoResolution.valueOf(resName) }.getOrDefault(VideoResolution.ORIGINAL)
        val parsedForceRes = ForceResolutionPreset.fromKey(forceResName).let { stored ->
            if (stored == ForceResolutionPreset.OFF && parsedAspect != AspectRatioPreset.ORIGINAL) {
                ForceResolutionPreset.defaultForAspectRatio(parsedAspect, parsedRes)
            } else {
                stored
            }
        }

        AppSettings(
            defaultFormat = runCatching { OutputFormat.valueOf(formatName) }.getOrDefault(OutputFormat.MP4),
            defaultCodec = runCatching { VideoCodec.valueOf(codecName) }.getOrDefault(VideoCodec.H264),
            defaultX264Preset = runCatching { X264Preset.valueOf(presetName) }.getOrDefault(X264Preset.MEDIUM),
            defaultPixelFormat = runCatching { VideoPixelFormat.valueOf(pixFmtName) }.getOrDefault(VideoPixelFormat.AUTO),
            defaultResolution = parsedRes,
            defaultFps = runCatching { VideoFps.valueOf(fpsName) }.getOrDefault(VideoFps.ORIGINAL),
            defaultQuality = runCatching { QualityPreset.valueOf(qualityName) }.getOrDefault(QualityPreset.HIGH),
            defaultAspectRatio = parsedAspect,
            defaultAspectScaleMode = runCatching { AspectRatioScaleMode.valueOf(aspectModeName) }.getOrDefault(AspectRatioScaleMode.PAD_BLACK),
            defaultForceResolution = parsedForceRes,

            defaultAudioFormat = runCatching { OutputFormat.valueOf(audioFormatName) }.getOrDefault(OutputFormat.MP3),
            defaultAudioCodec = runCatching { AudioCodec.valueOf(audioCodecName) }.getOrDefault(AudioCodec.AAC),
            defaultAudioBitrateKbps = audioBitrate,
            defaultAudioBitrateMode = runCatching { AudioBitrateMode.valueOf(audioBitrateModeName) }.getOrDefault(AudioBitrateMode.CBR),
            defaultAudioChannels = runCatching { AudioChannelLayout.valueOf(audioChannelsName) }.getOrDefault(AudioChannelLayout.ORIGINAL),
            defaultAudioSampleRateHz = audioSampleRate,
            defaultNormalizeAudio = normalizeAudio,
            keepOriginalAudio = keepAudio,

            enableHardwareAcceleration = hwAcc,
            enableDav1dDecoder = dav1d,
            cpuThreadCount = threads,
            enableFaststart = faststart,
            preserveMetadata = preserveMeta,

            outputFolder = folder,
            fileNamingPattern = runCatching { FileNamingPattern.valueOf(namingName) }.getOrDefault(FileNamingPattern.SUFFIX_CONVERTED),
            overwriteExistingFiles = overwrite,
            autoDeleteTempFiles = autoDelete,
            maxConcurrentTasks = maxConcurrent.coerceIn(1, 3),

            theme = runCatching { AppTheme.valueOf(themeName) }.getOrDefault(AppTheme.DARK),
            showNotifications = notifications,
            enableVibrationFeedback = vibration
        )
    }

    suspend fun updateDefaultFormat(format: OutputFormat) {
        context.dataStore.edit { it[PreferencesKeys.DEFAULT_FORMAT] = format.name }
    }

    suspend fun updateDefaultCodec(codec: VideoCodec) {
        context.dataStore.edit { it[PreferencesKeys.DEFAULT_CODEC] = codec.name }
    }

    suspend fun updateDefaultX264Preset(preset: X264Preset) {
        context.dataStore.edit { it[PreferencesKeys.DEFAULT_X264_PRESET] = preset.name }
    }

    suspend fun updateDefaultPixelFormat(pixelFormat: VideoPixelFormat) {
        context.dataStore.edit { it[PreferencesKeys.DEFAULT_PIXEL_FORMAT] = pixelFormat.name }
    }

    suspend fun updateDefaultResolution(resolution: VideoResolution) {
        context.dataStore.edit { it[PreferencesKeys.DEFAULT_RESOLUTION] = resolution.name }
    }

    suspend fun updateDefaultFps(fps: VideoFps) {
        context.dataStore.edit { it[PreferencesKeys.DEFAULT_FPS] = fps.name }
    }

    suspend fun updateDefaultQuality(quality: QualityPreset) {
        context.dataStore.edit { it[PreferencesKeys.DEFAULT_QUALITY] = quality.name }
    }

    suspend fun updateDefaultAspectRatio(preset: AspectRatioPreset) {
        context.dataStore.edit {
            it[PreferencesKeys.DEFAULT_ASPECT_RATIO] = preset.name
            val nextForce = if (preset == AspectRatioPreset.ORIGINAL) {
                ForceResolutionPreset.OFF
            } else {
                ForceResolutionPreset.defaultForAspectRatio(preset)
            }
            it[PreferencesKeys.DEFAULT_FORCE_RESOLUTION] = nextForce.name
        }
    }

    suspend fun updateDefaultAspectScaleMode(mode: AspectRatioScaleMode) {
        context.dataStore.edit { it[PreferencesKeys.DEFAULT_ASPECT_SCALE_MODE] = mode.name }
    }

    suspend fun updateDefaultForceResolution(forceRes: ForceResolutionPreset) {
        context.dataStore.edit {
            it[PreferencesKeys.DEFAULT_FORCE_RESOLUTION] = forceRes.name
            it[PreferencesKeys.DEFAULT_ASPECT_RATIO] = forceRes.aspectRatioPreset.name
        }
    }

    suspend fun updateDefaultAudioFormat(format: OutputFormat) {
        context.dataStore.edit { it[PreferencesKeys.DEFAULT_AUDIO_FORMAT] = format.name }
    }

    suspend fun updateDefaultAudioCodec(codec: AudioCodec) {
        context.dataStore.edit { it[PreferencesKeys.DEFAULT_AUDIO_CODEC] = codec.name }
    }

    suspend fun updateDefaultAudioBitrate(kbps: Int) {
        context.dataStore.edit { it[PreferencesKeys.DEFAULT_AUDIO_BITRATE] = kbps }
    }

    suspend fun updateDefaultAudioBitrateMode(mode: AudioBitrateMode) {
        context.dataStore.edit { it[PreferencesKeys.DEFAULT_AUDIO_BITRATE_MODE] = mode.name }
    }

    suspend fun updateDefaultAudioChannels(layout: AudioChannelLayout) {
        context.dataStore.edit { it[PreferencesKeys.DEFAULT_AUDIO_CHANNELS] = layout.name }
    }

    suspend fun updateDefaultAudioSampleRate(hz: Int) {
        context.dataStore.edit { it[PreferencesKeys.DEFAULT_AUDIO_SAMPLE_RATE] = hz }
    }

    suspend fun updateDefaultNormalizeAudio(normalize: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.DEFAULT_NORMALIZE_AUDIO] = normalize }
    }

    suspend fun updateKeepOriginalAudio(keep: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.KEEP_AUDIO] = keep }
    }

    suspend fun updateHardwareAcceleration(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.HW_ACCELERATION] = enabled }
    }

    suspend fun updateEnableDav1dDecoder(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.ENABLE_DAV1D_DECODER] = enabled }
    }

    suspend fun updateCpuThreadCount(threads: Int) {
        context.dataStore.edit { it[PreferencesKeys.CPU_THREAD_COUNT] = threads }
    }

    suspend fun updateEnableFaststart(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.ENABLE_FASTSTART] = enabled }
    }

    suspend fun updatePreserveMetadata(preserve: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.PRESERVE_METADATA] = preserve }
    }

    suspend fun updateOutputFolder(folder: String) {
        context.dataStore.edit { it[PreferencesKeys.OUTPUT_FOLDER] = folder }
    }

    suspend fun updateFileNamingPattern(pattern: FileNamingPattern) {
        context.dataStore.edit { it[PreferencesKeys.FILE_NAMING_PATTERN] = pattern.name }
    }

    suspend fun updateOverwriteExistingFiles(overwrite: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.OVERWRITE_EXISTING] = overwrite }
    }

    suspend fun updateAutoDeleteTemp(autoDelete: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.AUTO_DELETE_TEMP] = autoDelete }
    }

    suspend fun updateMaxConcurrentTasks(count: Int) {
        context.dataStore.edit { it[PreferencesKeys.MAX_CONCURRENT_TASKS] = count.coerceIn(1, 3) }
    }

    suspend fun updateAppTheme(theme: AppTheme) {
        context.dataStore.edit { it[PreferencesKeys.APP_THEME] = theme.name }
    }

    suspend fun updateShowNotifications(show: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.SHOW_NOTIFICATIONS] = show }
    }

    suspend fun updateEnableVibration(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.ENABLE_VIBRATION] = enabled }
    }

    suspend fun resetAllToDefaults() {
        context.dataStore.edit { it.clear() }
    }
}
