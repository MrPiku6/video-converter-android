package com.videoconverter.data.repository

import android.content.Context
import com.videoconverter.data.local.PreferencesManager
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

class SettingsRepository(private val preferencesManager: PreferencesManager) {

    val appSettingsFlow: Flow<AppSettings> = preferencesManager.appSettingsFlow

    // 1. Video Defaults
    suspend fun updateDefaultFormat(format: OutputFormat) = preferencesManager.updateDefaultFormat(format)
    suspend fun updateDefaultCodec(codec: VideoCodec) = preferencesManager.updateDefaultCodec(codec)
    suspend fun updateDefaultX264Preset(preset: X264Preset) = preferencesManager.updateDefaultX264Preset(preset)
    suspend fun updateDefaultPixelFormat(pixelFormat: VideoPixelFormat) = preferencesManager.updateDefaultPixelFormat(pixelFormat)
    suspend fun updateDefaultResolution(resolution: VideoResolution) = preferencesManager.updateDefaultResolution(resolution)
    suspend fun updateDefaultFps(fps: VideoFps) = preferencesManager.updateDefaultFps(fps)
    suspend fun updateDefaultQuality(quality: QualityPreset) = preferencesManager.updateDefaultQuality(quality)
    suspend fun updateDefaultAspectRatio(preset: AspectRatioPreset) = preferencesManager.updateDefaultAspectRatio(preset)
    suspend fun updateDefaultAspectScaleMode(mode: AspectRatioScaleMode) = preferencesManager.updateDefaultAspectScaleMode(mode)
    suspend fun updateDefaultForceResolution(forceRes: ForceResolutionPreset) = preferencesManager.updateDefaultForceResolution(forceRes)

    // 2. Audio Defaults
    suspend fun updateDefaultAudioFormat(format: OutputFormat) = preferencesManager.updateDefaultAudioFormat(format)
    suspend fun updateDefaultAudioCodec(codec: AudioCodec) = preferencesManager.updateDefaultAudioCodec(codec)
    suspend fun updateDefaultAudioBitrate(kbps: Int) = preferencesManager.updateDefaultAudioBitrate(kbps)
    suspend fun updateDefaultAudioBitrateMode(mode: AudioBitrateMode) = preferencesManager.updateDefaultAudioBitrateMode(mode)
    suspend fun updateDefaultAudioChannels(layout: AudioChannelLayout) = preferencesManager.updateDefaultAudioChannels(layout)
    suspend fun updateDefaultAudioSampleRate(hz: Int) = preferencesManager.updateDefaultAudioSampleRate(hz)
    suspend fun updateDefaultNormalizeAudio(normalize: Boolean) = preferencesManager.updateDefaultNormalizeAudio(normalize)
    suspend fun updateKeepOriginalAudio(keep: Boolean) = preferencesManager.updateKeepOriginalAudio(keep)

    // 3. Engine & Decoder
    suspend fun updateHardwareAcceleration(enabled: Boolean) = preferencesManager.updateHardwareAcceleration(enabled)
    suspend fun updateEnableDav1dDecoder(enabled: Boolean) = preferencesManager.updateEnableDav1dDecoder(enabled)
    suspend fun updateCpuThreadCount(threads: Int) = preferencesManager.updateCpuThreadCount(threads)
    suspend fun updateEnableFaststart(enabled: Boolean) = preferencesManager.updateEnableFaststart(enabled)
    suspend fun updatePreserveMetadata(preserve: Boolean) = preferencesManager.updatePreserveMetadata(preserve)

    // 4. Storage & Queue
    suspend fun updateOutputFolder(folder: String) = preferencesManager.updateOutputFolder(folder)
    suspend fun updateFileNamingPattern(pattern: FileNamingPattern) = preferencesManager.updateFileNamingPattern(pattern)
    suspend fun updateOverwriteExistingFiles(overwrite: Boolean) = preferencesManager.updateOverwriteExistingFiles(overwrite)
    suspend fun updateAutoDeleteTemp(autoDelete: Boolean) = preferencesManager.updateAutoDeleteTemp(autoDelete)
    suspend fun updateMaxConcurrentTasks(count: Int) = preferencesManager.updateMaxConcurrentTasks(count)

    // 5. Appearance & Notifications
    suspend fun updateAppTheme(theme: AppTheme) = preferencesManager.updateAppTheme(theme)
    suspend fun updateShowNotifications(show: Boolean) = preferencesManager.updateShowNotifications(show)
    suspend fun updateEnableVibration(enabled: Boolean) = preferencesManager.updateEnableVibration(enabled)

    suspend fun resetAllToDefaults() = preferencesManager.resetAllToDefaults()

    companion object {
        @Volatile
        private var INSTANCE: SettingsRepository? = null

        fun getInstance(context: Context): SettingsRepository {
            return INSTANCE ?: synchronized(this) {
                val pref = PreferencesManager(context.applicationContext)
                val repo = SettingsRepository(pref)
                INSTANCE = repo
                repo
            }
        }
    }
}
