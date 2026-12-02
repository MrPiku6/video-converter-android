package com.videoconverter.ui.screens.merge

import android.app.Application
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.videoconverter.data.model.AudioChannelLayout
import com.videoconverter.data.model.AudioCodec
import com.videoconverter.data.model.AudioSampleRate
import com.videoconverter.data.model.ConversionConfig
import com.videoconverter.data.model.ConversionTask
import com.videoconverter.data.model.MergeInputClip
import com.videoconverter.data.model.OutputFormat
import com.videoconverter.data.model.QualityPreset
import com.videoconverter.data.model.VideoCodec
import com.videoconverter.data.model.VideoItem
import com.videoconverter.data.model.VideoResolution
import com.videoconverter.data.repository.ConversionRepository
import com.videoconverter.data.repository.SettingsRepository
import com.videoconverter.ui.screens.settings.ConversionSettingsViewModel
import com.videoconverter.util.FileUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class MergeMediaViewModel(application: Application) : AndroidViewModel(application) {

    private val conversionRepository = ConversionRepository.getInstance(application)
    private val settingsRepository = SettingsRepository.getInstance(application)

    private val _clips = MutableStateFlow<List<VideoItem>>(emptyList())
    val clips: StateFlow<List<VideoItem>> = _clips.asStateFlow()

    private val _isAudioMerge = MutableStateFlow(false)
    val isAudioMerge: StateFlow<Boolean> = _isAudioMerge.asStateFlow()

    private val _config = MutableStateFlow(ConversionConfig(isMergeMode = true))
    val config: StateFlow<ConversionConfig> = _config.asStateFlow()

    private var initialized = false

    fun init(initialItem: VideoItem, mode: String) {
        if (initialized) return
        initialized = true
        com.videoconverter.ads.ProFeatureManager.consumeUnlockedFeatures()

        val audioMode = mode == "merge_audio"
        _isAudioMerge.value = audioMode

        val pending = ConversionSettingsViewModel.pendingBatchVideos
        ConversionSettingsViewModel.pendingBatchVideos = emptyList()

        val initialClips = if (pending.isNotEmpty()) pending else listOf(initialItem)
        _clips.value = initialClips

        viewModelScope.launch {
            val appSettings = settingsRepository.appSettingsFlow.firstOrNull()
            val defaultHw = appSettings?.enableHardwareAcceleration ?: false
            _config.value = if (audioMode) {
                ConversionConfig(
                    format = OutputFormat.MP3,
                    audioCodec = AudioCodec.MP3,
                    audioBitrateKbps = 192,
                    audioChannelLayout = AudioChannelLayout.STEREO_2_0,
                    audioSampleRateHz = 48000,
                    isAudioExtraction = true,
                    isMergeMode = true,
                    enableHardwareAcceleration = defaultHw
                )
            } else {
                ConversionConfig(
                    format = OutputFormat.MP4,
                    videoCodec = VideoCodec.H264,
                    audioCodec = AudioCodec.AAC,
                    resolution = VideoResolution.R_1080P,
                    quality = QualityPreset.HIGH,
                    frameRate = 30,
                    audioBitrateKbps = 192,
                    isAudioExtraction = false,
                    isMergeMode = true,
                    enableHardwareAcceleration = defaultHw
                )
            }
        }
    }

    fun moveClipUp(index: Int) {
        val current = _clips.value.toMutableList()
        if (index in 1 until current.size) {
            val item = current.removeAt(index)
            current.add(index - 1, item)
            _clips.value = current
        }
    }

    fun moveClipDown(index: Int) {
        val current = _clips.value.toMutableList()
        if (index in 0 until current.size - 1) {
            val item = current.removeAt(index)
            current.add(index + 1, item)
            _clips.value = current
        }
    }

    fun removeClip(index: Int) {
        val current = _clips.value.toMutableList()
        if (index in current.indices && current.size > 1) {
            current.removeAt(index)
            _clips.value = current
        }
    }

    fun addExternalUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        val context = getApplication<Application>()
        viewModelScope.launch {
            val addedItems = withContext(Dispatchers.IO) {
                uris.mapIndexed { idx, uri ->
                    val name = FileUtils.getFileName(context, uri, "Clip_${System.currentTimeMillis()}_$idx")
                    var durationMs = 0L
                    var width = 0
                    var height = 0
                    val retriever = MediaMetadataRetriever()
                    try {
                        retriever.setDataSource(context, uri)
                        durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
                        width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
                        height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
                    } catch (_: Exception) {
                    } finally {
                        try { retriever.release() } catch (_: Exception) {}
                    }
                    val sizeBytes = try {
                        context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { it.length } ?: 0L
                    } catch (_: Exception) {
                        0L
                    }
                    VideoItem(
                        id = System.currentTimeMillis() + idx,
                        uri = uri,
                        path = if (uri.scheme == "file") (uri.path ?: "") else "",
                        displayName = name,
                        durationMs = durationMs,
                        sizeBytes = sizeBytes.coerceAtLeast(0L),
                        width = width,
                        height = height,
                        dateModified = System.currentTimeMillis() / 1000L,
                        mimeType = if (_isAudioMerge.value) "audio/*" else "video/*"
                    )
                }
            }
            _clips.value = _clips.value + addedItems
        }
    }

    fun updateFormat(format: OutputFormat) {
        val current = _config.value
        val supportedAudioCodecs = AudioCodec.supportedCodecsForFormat(format, includeCopy = false)
        val newAudioCodec = if (current.audioCodec in supportedAudioCodecs) {
            current.audioCodec
        } else {
            supportedAudioCodecs.firstOrNull() ?: AudioCodec.AAC
        }
        val newVideoCodec = when (format) {
            OutputFormat.WEBM -> VideoCodec.VP9
            OutputFormat.AVI -> VideoCodec.MPEG4
            else -> if (current.videoCodec == VideoCodec.VP9 || current.videoCodec == VideoCodec.VP8) VideoCodec.H264 else current.videoCodec
        }
        val supportedChannels = AudioChannelLayout.supportedFor(format, newAudioCodec)
        val newChannels = if (current.audioChannelLayout in supportedChannels) current.audioChannelLayout else supportedChannels.first()

        _config.value = current.copy(
            format = format,
            videoCodec = newVideoCodec,
            audioCodec = newAudioCodec,
            audioChannelLayout = newChannels
        )
    }

    fun updateVideoResolution(resolution: VideoResolution) {
        _config.value = _config.value.copy(resolution = resolution)
    }

    fun updateVideoQuality(quality: QualityPreset) {
        _config.value = _config.value.copy(quality = quality)
    }

    fun updateVideoCodec(codec: VideoCodec) {
        _config.value = _config.value.copy(videoCodec = codec)
    }

    fun updateFrameRate(fps: Int) {
        _config.value = _config.value.copy(frameRate = fps)
    }

    fun updateAudioCodec(codec: AudioCodec) {
        val current = _config.value
        val supportedChannels = AudioChannelLayout.supportedFor(current.format, codec)
        val newChannels = if (current.audioChannelLayout in supportedChannels) current.audioChannelLayout else supportedChannels.first()
        _config.value = current.copy(
            audioCodec = codec,
            audioChannelLayout = newChannels
        )
    }

    fun updateAudioBitrate(kbps: Int) {
        _config.value = _config.value.copy(audioBitrateKbps = kbps.coerceIn(32, 640))
    }

    fun updateAudioChannels(channels: AudioChannelLayout) {
        _config.value = _config.value.copy(audioChannelLayout = channels)
    }

    fun updateAudioSampleRate(sampleRate: AudioSampleRate) {
        _config.value = _config.value.copy(audioSampleRateHz = sampleRate.hz)
    }

    fun startMerge(): Boolean {
        val currentClips = _clips.value
        if (currentClips.size < 2) return false

        val mergeClips = currentClips.map { item ->
            MergeInputClip(
                id = item.id.toString(),
                uri = item.uri.toString(),
                path = item.path,
                displayName = item.displayName,
                durationMs = item.durationMs,
                sizeBytes = item.sizeBytes,
                width = item.width,
                height = item.height
            )
        }

        val totalDuration = currentClips.sumOf { it.durationMs }
        val totalSize = currentClips.sumOf { it.sizeBytes }
        val first = currentClips.first()
        val baseTitle = first.displayName.substringBeforeLast(".")
        val mergedDisplayName = "${baseTitle}_Merged_${currentClips.size}clips.${_config.value.format.extension}"

        val finalConfig = _config.value.copy(
            isMergeMode = true,
            isAudioExtraction = _isAudioMerge.value || _config.value.format.isAudioOnly,
            mergeClips = mergeClips
        )

        val task = ConversionTask(
            id = UUID.randomUUID().toString(),
            inputUri = first.uri.toString(),
            inputPath = first.path,
            inputFileName = mergedDisplayName,
            inputResolution = if (_isAudioMerge.value) "Merged Audio (${currentClips.size} tracks)" else "Merged Video (${currentClips.size} clips)",
            inputDurationMs = totalDuration,
            inputFileSizeBytes = totalSize,
            config = finalConfig
        )
        conversionRepository.startConversion(task)
        com.videoconverter.ads.ProFeatureManager.consumeUnlockedFeatures()
        return true
    }
}
