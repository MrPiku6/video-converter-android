package com.videoconverter.ui.screens.appsettings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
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
import com.videoconverter.data.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppSettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository.getInstance(application)

    val settings: StateFlow<AppSettings> = settingsRepository.appSettingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppSettings()
        )

    // 1. Video Defaults
    fun setDefaultFormat(format: OutputFormat) {
        viewModelScope.launch { settingsRepository.updateDefaultFormat(format) }
    }

    fun setDefaultCodec(codec: VideoCodec) {
        viewModelScope.launch { settingsRepository.updateDefaultCodec(codec) }
    }

    fun setDefaultX264Preset(preset: X264Preset) {
        viewModelScope.launch { settingsRepository.updateDefaultX264Preset(preset) }
    }

    fun setDefaultPixelFormat(pixelFormat: VideoPixelFormat) {
        viewModelScope.launch { settingsRepository.updateDefaultPixelFormat(pixelFormat) }
    }

    fun setDefaultResolution(res: VideoResolution) {
        viewModelScope.launch { settingsRepository.updateDefaultResolution(res) }
    }

    fun setDefaultFps(fps: VideoFps) {
        viewModelScope.launch { settingsRepository.updateDefaultFps(fps) }
    }

    fun setDefaultQuality(quality: QualityPreset) {
        viewModelScope.launch { settingsRepository.updateDefaultQuality(quality) }
    }

    fun setDefaultAspectRatio(preset: AspectRatioPreset) {
        viewModelScope.launch { settingsRepository.updateDefaultAspectRatio(preset) }
    }

    fun setDefaultAspectScaleMode(mode: AspectRatioScaleMode) {
        viewModelScope.launch { settingsRepository.updateDefaultAspectScaleMode(mode) }
    }

    fun setDefaultForceResolution(forceRes: ForceResolutionPreset) {
        viewModelScope.launch { settingsRepository.updateDefaultForceResolution(forceRes) }
    }

    // 2. Audio Defaults
    fun setDefaultAudioFormat(format: OutputFormat) {
        viewModelScope.launch { settingsRepository.updateDefaultAudioFormat(format) }
    }

    fun setDefaultAudioCodec(codec: AudioCodec) {
        viewModelScope.launch { settingsRepository.updateDefaultAudioCodec(codec) }
    }

    fun setDefaultAudioBitrate(kbps: Int) {
        viewModelScope.launch { settingsRepository.updateDefaultAudioBitrate(kbps) }
    }

    fun setDefaultAudioBitrateMode(mode: AudioBitrateMode) {
        viewModelScope.launch { settingsRepository.updateDefaultAudioBitrateMode(mode) }
    }

    fun setDefaultAudioChannels(layout: AudioChannelLayout) {
        viewModelScope.launch { settingsRepository.updateDefaultAudioChannels(layout) }
    }

    fun setDefaultAudioSampleRate(hz: Int) {
        viewModelScope.launch { settingsRepository.updateDefaultAudioSampleRate(hz) }
    }

    fun setDefaultNormalizeAudio(normalize: Boolean) {
        viewModelScope.launch { settingsRepository.updateDefaultNormalizeAudio(normalize) }
    }

    fun setKeepOriginalAudio(keep: Boolean) {
        viewModelScope.launch { settingsRepository.updateKeepOriginalAudio(keep) }
    }

    // 3. Engine & Decoder
    fun setHwAcceleration(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.updateHardwareAcceleration(enabled) }
    }

    fun setEnableDav1dDecoder(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.updateEnableDav1dDecoder(enabled) }
    }

    fun setCpuThreadCount(threads: Int) {
        viewModelScope.launch { settingsRepository.updateCpuThreadCount(threads) }
    }

    fun setEnableFaststart(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.updateEnableFaststart(enabled) }
    }

    fun setPreserveMetadata(preserve: Boolean) {
        viewModelScope.launch { settingsRepository.updatePreserveMetadata(preserve) }
    }

    // 4. Storage & Queue
    fun setOutputFolder(folder: String) {
        viewModelScope.launch { settingsRepository.updateOutputFolder(folder) }
    }

    fun setFileNamingPattern(pattern: FileNamingPattern) {
        viewModelScope.launch { settingsRepository.updateFileNamingPattern(pattern) }
    }

    fun setOverwriteExistingFiles(overwrite: Boolean) {
        viewModelScope.launch { settingsRepository.updateOverwriteExistingFiles(overwrite) }
    }

    fun setAutoDeleteTemp(autoDelete: Boolean) {
        viewModelScope.launch { settingsRepository.updateAutoDeleteTemp(autoDelete) }
    }

    fun setMaxConcurrentTasks(count: Int) {
        viewModelScope.launch { settingsRepository.updateMaxConcurrentTasks(count) }
    }

    // 5. Appearance & Notifications
    fun setTheme(theme: AppTheme) {
        viewModelScope.launch { settingsRepository.updateAppTheme(theme) }
    }

    fun setShowNotifications(show: Boolean) {
        viewModelScope.launch { settingsRepository.updateShowNotifications(show) }
    }

    fun setEnableVibration(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.updateEnableVibration(enabled) }
    }

    fun resetAllToDefaults() {
        viewModelScope.launch { settingsRepository.resetAllToDefaults() }
    }
}
