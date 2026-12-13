package com.videoconverter.ui.screens.audioconverter

import android.app.Application
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.videoconverter.data.model.AudioBitDepth
import com.videoconverter.data.model.AudioBitrateMode
import com.videoconverter.data.model.AudioChannelLayout
import com.videoconverter.data.model.AudioCodec
import com.videoconverter.data.model.AudioMetadataConfig
import com.videoconverter.data.model.AudioSampleRate
import com.videoconverter.data.model.ConversionConfig
import com.videoconverter.data.model.ConversionTask
import com.videoconverter.data.model.OutputFormat
import com.videoconverter.data.model.TrimConfig
import com.videoconverter.data.model.VideoItem
import com.videoconverter.data.repository.ConversionRepository
import com.videoconverter.engine.VideoMetadataHelper
import com.videoconverter.util.FileUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class AudioConverterViewModel(application: Application) : AndroidViewModel(application) {

    private val conversionRepository = ConversionRepository.getInstance(application)

    private val _sourceItem = MutableStateFlow<VideoItem?>(null)
    val sourceItem: StateFlow<VideoItem?> = _sourceItem.asStateFlow()

    private val _config = MutableStateFlow(
        ConversionConfig(
            format = OutputFormat.MP3,
            audioCodec = AudioCodec.MP3,
            audioBitrateMode = AudioBitrateMode.CBR,
            audioBitrateKbps = 192,
            audioVbrQuality = 0,
            audioBitDepth = AudioBitDepth.AUTO,
            audioChannelLayout = AudioChannelLayout.ORIGINAL,
            audioSampleRateHz = 44100,
            isAudioExtraction = true,
            isAudioConverterMode = true
        )
    )
    val config: StateFlow<ConversionConfig> = _config.asStateFlow()

    private var initializedKey: String? = null

    fun init(item: VideoItem) {
        val targetKey = "${item.uri}|${item.path}"
        if (initializedKey == targetKey && _sourceItem.value != null) {
            return
        }
        initializedKey = targetKey
        com.videoconverter.ads.ProFeatureManager.consumeUnlockedFeatures()
        _sourceItem.value = item
        viewModelScope.launch {
            val enriched = withContext(Dispatchers.IO) {
                val context = getApplication<Application>()
                val meta = VideoMetadataHelper.extractMetadata(context, item.uri)
                val dur = if (item.durationMs > 0) item.durationMs else meta.durationMs
                val size = if (item.sizeBytes > 0) item.sizeBytes else FileUtils.getFileSize(context, item.uri, item.path)
                val name = if (item.displayName.isNotBlank()) item.displayName else FileUtils.getFileName(context, item.uri, "Audio")

                // Extract existing ID3/audio tags if present
                val existingTags = extractExistingAudioTags(context, item.uri, item.path, name)

                Pair(
                    item.copy(
                        displayName = name,
                        durationMs = dur,
                        sizeBytes = size
                    ),
                    existingTags
                )
            }
            _sourceItem.value = enriched.first
            _config.value = _config.value.copy(
                trimConfig = TrimConfig(isEnabled = false, startMs = 0L, endMs = enriched.first.durationMs),
                audioMetadata = enriched.second
            )
        }
    }

    private fun extractExistingAudioTags(
        context: Application,
        uri: Uri,
        path: String,
        fallbackName: String
    ): AudioMetadataConfig {
        val retriever = MediaMetadataRetriever()
        return try {
            if (uri.scheme == "content") {
                retriever.setDataSource(context, uri)
            } else if (path.isNotBlank() && File(path).exists()) {
                retriever.setDataSource(path)
            } else {
                retriever.setDataSource(context, uri)
            }
            val defaultTitle = fallbackName.substringBeforeLast('.')
            AudioMetadataConfig(
                title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE) ?: defaultTitle,
                artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST) ?: "",
                album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM) ?: "",
                albumArtist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUMARTIST) ?: "",
                year = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_YEAR) ?: "",
                trackNumber = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_CD_TRACK_NUMBER) ?: "",
                discNumber = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DISC_NUMBER) ?: "",
                genre = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_GENRE) ?: "",
                composer = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_COMPOSER) ?: ""
            )
        } catch (e: Exception) {
            AudioMetadataConfig(title = fallbackName.substringBeforeLast('.'))
        } finally {
            try { retriever.release() } catch (ignored: Exception) {}
        }
    }

    fun selectFormat(format: OutputFormat) {
        val supportedCodecs = AudioCodec.supportedCodecsForFormat(format, includeCopy = true)
        val currentCodec = _config.value.audioCodec
        val nextCodec = if (currentCodec in supportedCodecs && currentCodec != AudioCodec.COPY) {
            currentCodec
        } else {
            AudioCodec.defaultCodecForFormat(format)
        }
        applyCodecAndClampCapabilities(format, nextCodec)
    }

    fun selectCodec(codec: AudioCodec) {
        applyCodecAndClampCapabilities(_config.value.format, codec)
    }

    private fun applyCodecAndClampCapabilities(format: OutputFormat, codec: AudioCodec) {
        val supportedChannels = AudioChannelLayout.supportedFor(format, codec)
        val clampedChannel = if (_config.value.audioChannelLayout in supportedChannels) {
            _config.value.audioChannelLayout
        } else {
            supportedChannels.lastOrNull() ?: AudioChannelLayout.ORIGINAL
        }

        val supportedBitDepths = AudioBitDepth.supportedFor(format, codec)
        val clampedBitDepth = if (_config.value.audioBitDepth in supportedBitDepths) {
            _config.value.audioBitDepth
        } else {
            AudioBitDepth.AUTO
        }

        val supportedSampleRates = AudioSampleRate.supportedFor(format, codec)
        val clampedSampleRate = if (supportedSampleRates.any { it.hz == _config.value.audioSampleRateHz }) {
            _config.value.audioSampleRateHz
        } else {
            supportedSampleRates.firstOrNull { it.hz == 48000 }?.hz ?: 0
        }

        val clampedBitrateMode = if (codec.supportsVbr) {
            _config.value.audioBitrateMode
        } else {
            AudioBitrateMode.CBR
        }

        _config.value = _config.value.copy(
            format = format,
            audioCodec = codec,
            audioChannelLayout = clampedChannel,
            audioBitDepth = clampedBitDepth,
            audioSampleRateHz = clampedSampleRate,
            audioBitrateMode = clampedBitrateMode
        )
    }

    fun updateBitrateMode(mode: AudioBitrateMode) {
        _config.value = _config.value.copy(audioBitrateMode = mode)
    }

    fun updateBitrateKbps(kbps: Int) {
        _config.value = _config.value.copy(audioBitrateKbps = kbps.coerceIn(32, 1536))
    }

    fun updateVbrQuality(quality: Int) {
        _config.value = _config.value.copy(audioVbrQuality = quality.coerceIn(0, 9))
    }

    fun updateBitDepth(bitDepth: AudioBitDepth) {
        _config.value = _config.value.copy(audioBitDepth = bitDepth)
    }

    fun updateChannelLayout(layout: AudioChannelLayout) {
        _config.value = _config.value.copy(audioChannelLayout = layout)
    }

    fun updateSampleRate(hz: Int) {
        _config.value = _config.value.copy(audioSampleRateHz = hz)
    }

    fun updateTrim(enabled: Boolean, startMs: Long, endMs: Long) {
        _config.value = _config.value.copy(
            trimConfig = TrimConfig(isEnabled = enabled, startMs = startMs, endMs = endMs)
        )
    }

    fun updateSpeed(speed: Float) {
        _config.value = _config.value.copy(audioSpeed = speed.coerceIn(0.25f, 4.0f))
    }

    fun updateVolumePercent(percent: Int) {
        _config.value = _config.value.copy(audioVolumePercent = percent.coerceIn(0, 300))
    }

    fun updateNormalizeAudio(normalize: Boolean) {
        _config.value = _config.value.copy(normalizeAudio = normalize)
    }

    fun updateFade(fadeInMs: Long, fadeOutMs: Long) {
        _config.value = _config.value.copy(audioFadeInMs = fadeInMs, audioFadeOutMs = fadeOutMs)
    }

    fun updateMetadata(updater: (AudioMetadataConfig) -> AudioMetadataConfig) {
        _config.value = _config.value.copy(
            audioMetadata = updater(_config.value.audioMetadata)
        )
    }

    fun startAudioConversion(): ConversionTask? {
        val item = _sourceItem.value ?: return null
        val task = ConversionTask(
            inputUri = item.uri.toString(),
            inputPath = item.path,
            inputFileName = item.displayName,
            inputResolution = "Audio • ${_config.value.audioChannelLayout.shortLabel}",
            inputDurationMs = item.durationMs,
            inputFileSizeBytes = item.sizeBytes,
            config = _config.value
        )
        conversionRepository.startConversion(task)
        com.videoconverter.ads.ProFeatureManager.consumeUnlockedFeatures()
        return task
    }
}
