package com.videoconverter.ui.screens.settings

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.videoconverter.data.model.AspectRatioPreset
import com.videoconverter.data.model.AspectRatioScaleMode
import com.videoconverter.data.model.AudioBitrateMode
import com.videoconverter.data.model.AudioChannelLayout
import com.videoconverter.data.model.AudioCodec
import com.videoconverter.data.model.AudioLanguage
import com.videoconverter.data.model.AudioMetadataConfig
import com.videoconverter.data.model.AudioTrackConfig
import com.videoconverter.data.model.ConversionConfig
import com.videoconverter.data.model.ConversionTask
import com.videoconverter.data.model.ForceResolutionPreset
import com.videoconverter.data.model.Mpeg4Mbd
import com.videoconverter.data.model.OutputFormat
import com.videoconverter.data.model.QualityPreset
import com.videoconverter.data.model.SubtitleTrackConfig
import com.videoconverter.data.model.TrimConfig
import com.videoconverter.data.model.VideoCodec
import com.videoconverter.data.model.VideoFps
import com.videoconverter.data.model.VideoItem
import com.videoconverter.data.model.VideoPixelFormat
import com.videoconverter.data.model.VideoProfile
import com.videoconverter.data.model.VideoResolution
import com.videoconverter.data.model.VideoRotation
import com.videoconverter.data.model.VideoTune
import com.videoconverter.data.model.VpxDeadline
import com.videoconverter.data.model.X264Preset
import com.videoconverter.data.repository.ConversionRepository
import com.videoconverter.data.repository.SettingsRepository
import com.videoconverter.engine.DetectedAudioTrack
import com.videoconverter.engine.DetectedSubtitleTrack
import com.videoconverter.engine.VideoMetadataHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class ConversionSettingsViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        var pendingBatchVideos: List<VideoItem> = emptyList()
    }

    private val conversionRepository = ConversionRepository.getInstance(application)
    private val settingsRepository = SettingsRepository.getInstance(application)

    private val _config = MutableStateFlow(ConversionConfig())
    val config: StateFlow<ConversionConfig> = _config.asStateFlow()

    private val _videoItem = MutableStateFlow<VideoItem?>(null)
    val videoItem: StateFlow<VideoItem?> = _videoItem.asStateFlow()

    private val _batchVideos = MutableStateFlow<List<VideoItem>>(emptyList())
    val batchVideos: StateFlow<List<VideoItem>> = _batchVideos.asStateFlow()

    private val _isAdvancedExpanded = MutableStateFlow(false)
    val isAdvancedExpanded: StateFlow<Boolean> = _isAdvancedExpanded.asStateFlow()

    private val _detectedAudioTracks = MutableStateFlow<List<DetectedAudioTrack>>(emptyList())
    val detectedAudioTracks: StateFlow<List<DetectedAudioTrack>> = _detectedAudioTracks.asStateFlow()

    private val _detectedSubtitleTracks = MutableStateFlow<List<DetectedSubtitleTrack>>(emptyList())
    val detectedSubtitleTracks: StateFlow<List<DetectedSubtitleTrack>> = _detectedSubtitleTracks.asStateFlow()

    private val _hasSourceAudio = MutableStateFlow(true)
    val hasSourceAudio: StateFlow<Boolean> = _hasSourceAudio.asStateFlow()

    private val _isSourceAv1 = MutableStateFlow(false)
    val isSourceAv1: StateFlow<Boolean> = _isSourceAv1.asStateFlow()

    private val _isProbingTracks = MutableStateFlow(false)
    val isProbingTracks: StateFlow<Boolean> = _isProbingTracks.asStateFlow()

    private var currentMode: String = "convert"
    private var initializedKey: String? = null

    fun init(item: VideoItem, mode: String) {
        val targetKey = "${item.uri}|${item.path}|$mode"
        if (initializedKey == targetKey && _videoItem.value != null) {
            return
        }
        initializedKey = targetKey
        currentMode = mode
        com.videoconverter.ads.ProFeatureManager.consumeUnlockedFeatures()
        _config.value = ConversionConfig()
        _videoItem.value = item
        val batch = pendingBatchVideos
        if (batch.isNotEmpty()) {
            _batchVideos.value = batch
        } else {
            _batchVideos.value = listOf(item)
        }

        viewModelScope.launch {
            _isProbingTracks.value = true
            val (fullItem, meta) = withContext(Dispatchers.IO) {
                val context = getApplication<Application>()
                var dur = item.durationMs
                var w = item.width
                var h = item.height
                var sz = item.sizeBytes
                var name = item.displayName

                if (sz <= 0) {
                    sz = com.videoconverter.util.FileUtils.getFileSize(context, item.uri, item.path)
                }

                if (name.isBlank() || name == "Video") {
                    name = com.videoconverter.util.FileUtils.getFileName(context, item.uri, item.displayName)
                }

                val extractedMeta = if (item.path.isNotBlank() && File(item.path).canRead()) {
                    VideoMetadataHelper.extractMetadata(context, item.uri, item.path)
                } else {
                    VideoMetadataHelper.extractMetadata(context, item.uri, item.path.takeIf { it.isNotBlank() })
                }

                if (dur <= 0) dur = extractedMeta.durationMs
                if (w <= 0) w = extractedMeta.displayWidth
                if (h <= 0) h = extractedMeta.displayHeight

                Pair(
                    item.copy(
                        displayName = name,
                        durationMs = dur,
                        sizeBytes = sz,
                        width = w,
                        height = h
                    ),
                    extractedMeta
                )
            }
            _videoItem.value = fullItem
            _detectedAudioTracks.value = meta.audioTracks
            _detectedSubtitleTracks.value = meta.subtitleTracks
            _hasSourceAudio.value = meta.hasAudio
            _isSourceAv1.value = meta.isAv1Source
            _isProbingTracks.value = false

            applyDefaultConfigForMode(fullItem, mode)
        }
    }

    fun resetConversionConfig() {
        val currentItem = _videoItem.value ?: return
        _config.value = ConversionConfig()
        viewModelScope.launch {
            applyDefaultConfigForMode(currentItem, currentMode)
        }
    }

    private suspend fun applyDefaultConfigForMode(fullItem: VideoItem, mode: String) {
        val appSettings = settingsRepository.appSettingsFlow.firstOrNull()
        val keepAudioByDefault = appSettings?.keepOriginalAudio ?: true
        val hasAudio = _hasSourceAudio.value
        val audioTracks = _detectedAudioTracks.value
        val subtitleTracks = _detectedSubtitleTracks.value
        val initialRemoveAudio = (!hasAudio && audioTracks.isEmpty()) || !keepAudioByDefault
        val allAudioIndices = audioTracks.map { it.index }.toSet()
        val allSubtitleIndices = subtitleTracks.map { it.index }.toSet()
        val detectedAudioLangMap = audioTracks.mapNotNull { track ->
            val lang = AudioLanguage.fromCode(track.language)
            if (lang != AudioLanguage.DEFAULT) track.index to lang else null
        }.toMap()
        val detectedSubLangMap = subtitleTracks.mapNotNull { sub ->
            val lang = AudioLanguage.fromCode(sub.language)
            if (lang != AudioLanguage.DEFAULT) sub.index to lang else null
        }.toMap()
        val initialAudioConfig = AudioTrackConfig(
            removeOriginalAudio = initialRemoveAudio,
            selectedAudioTrackIndices = if (keepAudioByDefault) allAudioIndices else emptySet(),
            trackLanguages = detectedAudioLangMap
        )
        val initialSubtitleConfig = SubtitleTrackConfig(
            selectedSubtitleTrackIndices = allSubtitleIndices,
            subtitleTrackLanguages = detectedSubLangMap
        )

        val defFormat = appSettings?.defaultFormat ?: OutputFormat.MP4
        val supportedAudioForDef = AudioCodec.supportedCodecsForFormat(defFormat, includeCopy = true)
        val defAudioCodec = if (appSettings?.defaultAudioCodec in supportedAudioForDef) {
            appSettings?.defaultAudioCodec ?: AudioCodec.AAC
        } else {
            AudioCodec.defaultCodecForFormat(defFormat)
        }
        val supportedChForDef = AudioChannelLayout.supportedFor(defFormat, defAudioCodec)
        val defAudioCh = if (appSettings?.defaultAudioChannels in supportedChForDef) {
            appSettings?.defaultAudioChannels ?: AudioChannelLayout.ORIGINAL
        } else {
            AudioChannelLayout.ORIGINAL
        }

        val defAspect = appSettings?.defaultAspectRatio ?: AspectRatioPreset.ORIGINAL
        val defRes = appSettings?.defaultResolution ?: VideoResolution.ORIGINAL
        val defForceRes = appSettings?.defaultForceResolution?.let { stored ->
            if (stored != ForceResolutionPreset.OFF) {
                stored
            } else if (defAspect != AspectRatioPreset.ORIGINAL) {
                ForceResolutionPreset.defaultForAspectRatio(defAspect, defRes)
            } else {
                ForceResolutionPreset.OFF
            }
        } ?: if (defAspect != AspectRatioPreset.ORIGINAL) {
            ForceResolutionPreset.defaultForAspectRatio(defAspect, defRes)
        } else {
            ForceResolutionPreset.OFF
        }

        val baseConfig = when (mode) {
            "compress" -> ConversionConfig(
                format = OutputFormat.MP4,
                resolution = VideoResolution.ORIGINAL,
                videoCodec = VideoCodec.H264,
                quality = QualityPreset.MEDIUM,
                isCompressionMode = true,
                enableDav1dDecoder = appSettings?.enableDav1dDecoder ?: true,
                cpuThreadCount = appSettings?.cpuThreadCount ?: 0,
                enableFaststart = appSettings?.enableFaststart ?: true,
                preserveMetadata = appSettings?.preserveMetadata ?: true,
                audioTrackConfig = initialAudioConfig,
                subtitleTrackConfig = initialSubtitleConfig
            )
            "audio" -> {
                val audioFmt = appSettings?.defaultAudioFormat ?: OutputFormat.MP3
                val audioCodec = AudioCodec.defaultCodecForFormat(audioFmt)
                ConversionConfig(
                    format = audioFmt,
                    audioCodec = audioCodec,
                    audioBitrateKbps = appSettings?.defaultAudioBitrateKbps ?: 192,
                    audioBitrateMode = appSettings?.defaultAudioBitrateMode ?: AudioBitrateMode.CBR,
                    audioChannelLayout = appSettings?.defaultAudioChannels ?: AudioChannelLayout.ORIGINAL,
                    audioSampleRateHz = appSettings?.defaultAudioSampleRateHz ?: 0,
                    normalizeAudio = appSettings?.defaultNormalizeAudio ?: false,
                    isAudioExtraction = true,
                    audioTrackConfig = initialAudioConfig,
                    subtitleTrackConfig = initialSubtitleConfig
                )
            }
            "trim" -> ConversionConfig(
                format = defFormat,
                resolution = defRes,
                videoCodec = appSettings?.defaultCodec ?: VideoCodec.H264,
                x264Preset = appSettings?.defaultX264Preset ?: X264Preset.MEDIUM,
                encodingSpeedPreset = (appSettings?.defaultX264Preset ?: X264Preset.MEDIUM).ffmpegValue,
                videoPixelFormat = appSettings?.defaultPixelFormat ?: VideoPixelFormat.AUTO,
                quality = appSettings?.defaultQuality ?: QualityPreset.HIGH,
                frameRate = appSettings?.defaultFps?.fps ?: 0,
                aspectRatioPreset = defAspect,
                aspectRatioScaleMode = appSettings?.defaultAspectScaleMode ?: AspectRatioScaleMode.PAD_BLACK,
                forceResolution = defForceRes,
                selectedSocialApp = defAspect,
                audioCodec = defAudioCodec,
                audioBitrateKbps = appSettings?.defaultAudioBitrateKbps ?: 192,
                audioBitrateMode = appSettings?.defaultAudioBitrateMode ?: AudioBitrateMode.CBR,
                audioChannelLayout = defAudioCh,
                audioSampleRateHz = appSettings?.defaultAudioSampleRateHz ?: 0,
                normalizeAudio = appSettings?.defaultNormalizeAudio ?: false,
                enableHardwareAcceleration = appSettings?.enableHardwareAcceleration ?: false,
                trimConfig = TrimConfig(isEnabled = true, startMs = 0L, endMs = fullItem.durationMs),
                enableDav1dDecoder = appSettings?.enableDav1dDecoder ?: true,
                cpuThreadCount = appSettings?.cpuThreadCount ?: 0,
                enableFaststart = appSettings?.enableFaststart ?: true,
                preserveMetadata = appSettings?.preserveMetadata ?: true,
                audioTrackConfig = initialAudioConfig,
                subtitleTrackConfig = initialSubtitleConfig
            )
            else -> ConversionConfig(
                format = defFormat,
                resolution = defRes,
                videoCodec = appSettings?.defaultCodec ?: VideoCodec.H264,
                x264Preset = appSettings?.defaultX264Preset ?: X264Preset.MEDIUM,
                encodingSpeedPreset = (appSettings?.defaultX264Preset ?: X264Preset.MEDIUM).ffmpegValue,
                videoPixelFormat = appSettings?.defaultPixelFormat ?: VideoPixelFormat.AUTO,
                quality = appSettings?.defaultQuality ?: QualityPreset.HIGH,
                frameRate = appSettings?.defaultFps?.fps ?: 0,
                aspectRatioPreset = defAspect,
                aspectRatioScaleMode = appSettings?.defaultAspectScaleMode ?: AspectRatioScaleMode.PAD_BLACK,
                forceResolution = defForceRes,
                selectedSocialApp = defAspect,
                audioCodec = defAudioCodec,
                audioBitrateKbps = appSettings?.defaultAudioBitrateKbps ?: 192,
                audioBitrateMode = appSettings?.defaultAudioBitrateMode ?: AudioBitrateMode.CBR,
                audioChannelLayout = defAudioCh,
                audioSampleRateHz = appSettings?.defaultAudioSampleRateHz ?: 0,
                normalizeAudio = appSettings?.defaultNormalizeAudio ?: false,
                enableHardwareAcceleration = appSettings?.enableHardwareAcceleration ?: false,
                enableDav1dDecoder = appSettings?.enableDav1dDecoder ?: true,
                cpuThreadCount = appSettings?.cpuThreadCount ?: 0,
                enableFaststart = appSettings?.enableFaststart ?: true,
                preserveMetadata = appSettings?.preserveMetadata ?: true,
                audioTrackConfig = initialAudioConfig,
                subtitleTrackConfig = initialSubtitleConfig
            )
        }
        val prev = _config.value
        val userPickedSocial = prev.forceResolution != ForceResolutionPreset.OFF ||
            prev.aspectRatioPreset != AspectRatioPreset.ORIGINAL
        val userPickedRotation = prev.videoRotation != VideoRotation.ROTATE_0 ||
            prev.flipHorizontal || prev.flipVertical
        val userMovedTrim = prev.trimConfig.isEnabled &&
            (prev.trimConfig.startMs > 0L || (prev.trimConfig.endMs > 0L && prev.trimConfig.endMs != fullItem.durationMs))

        _config.value = baseConfig.copy(
            aspectRatioPreset = if (userPickedSocial) prev.aspectRatioPreset else baseConfig.aspectRatioPreset,
            forceResolution = if (userPickedSocial) prev.forceResolution else baseConfig.forceResolution,
            selectedSocialApp = if (userPickedSocial) prev.selectedSocialApp else baseConfig.selectedSocialApp,
            aspectRatioScaleMode = if (userPickedSocial) prev.aspectRatioScaleMode else baseConfig.aspectRatioScaleMode,
            videoRotation = if (userPickedRotation) prev.videoRotation else baseConfig.videoRotation,
            flipHorizontal = if (userPickedRotation) prev.flipHorizontal else baseConfig.flipHorizontal,
            flipVertical = if (userPickedRotation) prev.flipVertical else baseConfig.flipVertical,
            videoCodec = if ((userPickedSocial || userPickedRotation) && baseConfig.videoCodec == VideoCodec.COPY) {
                VideoCodec.H264
            } else {
                baseConfig.videoCodec
            },
            trimConfig = if (userMovedTrim) {
                prev.trimConfig.copy(
                    isEnabled = true,
                    endMs = if (prev.trimConfig.endMs > prev.trimConfig.startMs) prev.trimConfig.endMs else fullItem.durationMs
                )
            } else {
                baseConfig.trimConfig
            }
        )
    }

    fun updateFormat(format: OutputFormat) {
        val currentCodec = _config.value.videoCodec
        val supportedVideoCodecs = VideoCodec.supportedForFormat(format)
        val newCodec = if (currentCodec in supportedVideoCodecs) {
            currentCodec
        } else {
            supportedVideoCodecs.firstOrNull { it != VideoCodec.COPY } ?: VideoCodec.H264
        }

        val currentAudioCodec = _config.value.audioCodec
        val newAudio = if (currentAudioCodec == AudioCodec.COPY) {
            AudioCodec.COPY
        } else {
            val supported = AudioCodec.supportedCodecsForFormat(format, includeCopy = false)
            if (currentAudioCodec in supported) {
                currentAudioCodec
            } else {
                AudioCodec.defaultCodecForFormat(format)
            }
        }

        val supportedChannels = AudioChannelLayout.supportedFor(format, newAudio)
        val clampedChannel = if (_config.value.audioChannelLayout in supportedChannels) {
            _config.value.audioChannelLayout
        } else {
            AudioChannelLayout.ORIGINAL
        }

        val supportedPixFmts = VideoPixelFormat.supportedFor(newCodec)
        val clampedPixFmt = if (_config.value.videoPixelFormat in supportedPixFmts) {
            _config.value.videoPixelFormat
        } else {
            VideoPixelFormat.AUTO
        }

        val supportedProfiles = VideoProfile.supportedFor(newCodec, clampedPixFmt)
        val clampedProfile = if (_config.value.videoProfile in supportedProfiles) {
            _config.value.videoProfile
        } else {
            VideoProfile.AUTO
        }

        _config.value = _config.value.copy(
            format = format,
            videoCodec = newCodec,
            audioCodec = newAudio,
            audioChannelLayout = clampedChannel,
            videoPixelFormat = clampedPixFmt,
            videoProfile = clampedProfile
        )
    }

    /**
     * Selecting a standard resolution clears Force Resolution (matching Bot's set_res_ behavior).
     */
    fun updateResolution(res: VideoResolution) {
        _config.value = _config.value.copy(
            resolution = res,
            forceResolution = ForceResolutionPreset.OFF
        )
    }

    fun updateCodec(codec: VideoCodec) {
        if (codec == VideoCodec.COPY) {
            _config.value = _config.value.copy(
                videoCodec = codec,
                resolution = VideoResolution.ORIGINAL,
                frameRate = 0,
                videoRotation = VideoRotation.ROTATE_0,
                flipHorizontal = false,
                flipVertical = false,
                aspectRatioPreset = AspectRatioPreset.ORIGINAL,
                forceResolution = ForceResolutionPreset.OFF,
                selectedSocialApp = AspectRatioPreset.ORIGINAL,
                videoSpeed = 1.0f,
                enableDeinterlace = false
            )
        } else {
            val supportedPixFmts = VideoPixelFormat.supportedFor(codec)
            val clampedPixFmt = if (_config.value.videoPixelFormat in supportedPixFmts) {
                _config.value.videoPixelFormat
            } else {
                VideoPixelFormat.AUTO
            }
            val supportedProfiles = VideoProfile.supportedFor(codec, clampedPixFmt)
            val clampedProfile = if (_config.value.videoProfile in supportedProfiles) {
                _config.value.videoProfile
            } else {
                VideoProfile.AUTO
            }
            val supportedTunes = VideoTune.supportedFor(codec)
            val clampedTune = if (_config.value.videoTune in supportedTunes) {
                _config.value.videoTune
            } else {
                VideoTune.NONE
            }
            _config.value = _config.value.copy(
                videoCodec = codec,
                videoPixelFormat = clampedPixFmt,
                videoProfile = clampedProfile,
                videoTune = clampedTune
            )
        }
    }

    fun updateX264Preset(preset: X264Preset) {
        _config.value = _config.value.copy(
            x264Preset = preset,
            encodingSpeedPreset = preset.ffmpegValue
        )
    }

    fun updateVideoTune(tune: VideoTune) {
        _config.value = _config.value.copy(videoTune = tune)
    }

    fun updateVpxDeadline(deadline: VpxDeadline) {
        val maxCpu = if (deadline == VpxDeadline.REALTIME || _config.value.videoCodec == VideoCodec.VP8) 8 else 5
        _config.value = _config.value.copy(
            vpxDeadline = deadline,
            vpxCpuUsed = _config.value.vpxCpuUsed.coerceIn(0, maxCpu)
        )
    }

    fun updateVpxCpuUsed(cpuUsed: Int) {
        val maxCpu = if (_config.value.vpxDeadline == VpxDeadline.REALTIME || _config.value.videoCodec == VideoCodec.VP8) 8 else 5
        _config.value = _config.value.copy(vpxCpuUsed = cpuUsed.coerceIn(0, maxCpu))
    }

    fun updateAv1CpuUsed(cpuUsed: Int) {
        _config.value = _config.value.copy(av1CpuUsed = cpuUsed.coerceIn(0, 8))
    }

    fun updateMpeg4Mbd(mbd: Mpeg4Mbd) {
        _config.value = _config.value.copy(mpeg4Mbd = mbd)
    }

    fun updateVideoPixelFormat(pixFmt: VideoPixelFormat) {
        val supportedProfiles = VideoProfile.supportedFor(_config.value.videoCodec, pixFmt)
        val clampedProfile = if (_config.value.videoProfile in supportedProfiles) {
            _config.value.videoProfile
        } else {
            VideoProfile.AUTO
        }
        _config.value = _config.value.copy(
            videoPixelFormat = pixFmt,
            videoProfile = clampedProfile
        )
    }

    fun updateVideoProfile(profile: VideoProfile) {
        _config.value = _config.value.copy(videoProfile = profile)
    }

    fun updateEnableDav1dDecoder(enabled: Boolean) {
        _config.value = _config.value.copy(enableDav1dDecoder = enabled)
    }

    fun updateVideoRotation(rotation: VideoRotation) {
        val currentCodec = _config.value.videoCodec
        val effectiveCodec = if (currentCodec == VideoCodec.COPY && rotation != VideoRotation.ROTATE_0) {
            VideoCodec.H264
        } else {
            currentCodec
        }
        _config.value = _config.value.copy(
            videoRotation = rotation,
            videoCodec = effectiveCodec
        )
    }

    fun updateFlipHorizontal(flip: Boolean) {
        val currentCodec = _config.value.videoCodec
        val effectiveCodec = if (currentCodec == VideoCodec.COPY && flip) {
            VideoCodec.H264
        } else {
            currentCodec
        }
        _config.value = _config.value.copy(
            flipHorizontal = flip,
            videoCodec = effectiveCodec
        )
    }

    fun updateFlipVertical(flip: Boolean) {
        val currentCodec = _config.value.videoCodec
        val effectiveCodec = if (currentCodec == VideoCodec.COPY && flip) {
            VideoCodec.H264
        } else {
            currentCodec
        }
        _config.value = _config.value.copy(
            flipVertical = flip,
            videoCodec = effectiveCodec
        )
    }

    /**
     * When the user taps a social platform pill (e.g. YouTube, TikTok/Reels, Instagram, IG Feed, etc.),
     * sets the social app context, selects its primary aspect ratio, and sets the default Force Resolution
     * command (matching the Bot's Force Resolution behavior).
     */
    fun updateAspectRatioPreset(preset: AspectRatioPreset, isSocialAppPillClick: Boolean = true) {
        val currentCodec = _config.value.videoCodec
        val effectiveCodec = if (currentCodec == VideoCodec.COPY && preset != AspectRatioPreset.ORIGINAL) {
            VideoCodec.H264
        } else {
            currentCodec
        }
        if (preset == AspectRatioPreset.ORIGINAL) {
            _config.value = _config.value.copy(
                aspectRatioPreset = AspectRatioPreset.ORIGINAL,
                forceResolution = ForceResolutionPreset.OFF,
                selectedSocialApp = AspectRatioPreset.ORIGINAL,
                videoCodec = effectiveCodec
            )
            return
        }

        val currentForce = _config.value.forceResolution
        val preferredShortEdge = if (currentForce != ForceResolutionPreset.OFF && currentForce.shortEdge > 0) {
            currentForce.shortEdge
        } else if (_config.value.resolution != VideoResolution.ORIGINAL && _config.value.resolution.targetHeight > 0) {
            _config.value.resolution.targetHeight
        } else {
            1080
        }
        val candidates = ForceResolutionPreset.forAspectRatio(preset)
        val matchedForceRes = candidates.firstOrNull { it.shortEdge == preferredShortEdge }
            ?: ForceResolutionPreset.defaultForAspectRatio(preset, _config.value.resolution)

        val nextSocialApp = if (isSocialAppPillClick || _config.value.selectedSocialApp == AspectRatioPreset.ORIGINAL) {
            preset
        } else {
            _config.value.selectedSocialApp
        }

        _config.value = _config.value.copy(
            aspectRatioPreset = preset,
            forceResolution = matchedForceRes,
            selectedSocialApp = nextSocialApp,
            videoCodec = effectiveCodec
        )
    }

    /**
     * Switches between multiple framing formats offered by a specific social app
     * (e.g., switching YouTube between 16:9 Video, 9:16 Shorts, and 1:1 Community Square)
     * while keeping that social app active and updating Force Resolution & FFmpeg command.
     */
    fun updateSocialAppFraming(socialApp: AspectRatioPreset, targetFraming: AspectRatioPreset) {
        val currentCodec = _config.value.videoCodec
        val effectiveCodec = if (currentCodec == VideoCodec.COPY && targetFraming != AspectRatioPreset.ORIGINAL) {
            VideoCodec.H264
        } else {
            currentCodec
        }
        val currentForce = _config.value.forceResolution
        val preferredShortEdge = if (currentForce != ForceResolutionPreset.OFF && currentForce.shortEdge > 0) {
            currentForce.shortEdge
        } else if (_config.value.resolution != VideoResolution.ORIGINAL && _config.value.resolution.targetHeight > 0) {
            _config.value.resolution.targetHeight
        } else {
            1080
        }
        val candidates = ForceResolutionPreset.forAspectRatio(targetFraming)
        val matchedForceRes = candidates.firstOrNull { it.shortEdge == preferredShortEdge }
            ?: ForceResolutionPreset.defaultForAspectRatio(targetFraming, _config.value.resolution)

        _config.value = _config.value.copy(
            selectedSocialApp = socialApp,
            aspectRatioPreset = targetFraming,
            forceResolution = matchedForceRes,
            videoCodec = effectiveCodec
        )
    }

    /**
     * Sets an explicit Force Resolution (e.g., 3840×2160 16:9 4K, 1080×1920 9:16 Shorts FHD, 1080×1080 1:1 Square HD)
     * just like set_forceres_ in the Video Converter Bot.
     */
    fun updateForceResolution(forceRes: ForceResolutionPreset) {
        if (forceRes == ForceResolutionPreset.OFF) {
            _config.value = _config.value.copy(
                forceResolution = ForceResolutionPreset.OFF,
                aspectRatioPreset = AspectRatioPreset.ORIGINAL,
                selectedSocialApp = AspectRatioPreset.ORIGINAL
            )
            return
        }
        val currentCodec = _config.value.videoCodec
        val effectiveCodec = if (currentCodec == VideoCodec.COPY) {
            VideoCodec.H264
        } else {
            currentCodec
        }
        val currentApp = _config.value.selectedSocialApp
        val supportedInCurrentApp = currentApp != AspectRatioPreset.ORIGINAL &&
            currentApp.getAppFramingOptions().any { it.preset == forceRes.aspectRatioPreset }

        _config.value = _config.value.copy(
            forceResolution = forceRes,
            aspectRatioPreset = forceRes.aspectRatioPreset,
            selectedSocialApp = if (supportedInCurrentApp) currentApp else forceRes.aspectRatioPreset,
            videoCodec = effectiveCodec
        )
    }

    fun updateAspectRatioScaleMode(mode: AspectRatioScaleMode) {
        _config.value = _config.value.copy(aspectRatioScaleMode = mode)
    }

    fun updateVideoSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.25f, 4.0f)
        val currentCodec = _config.value.videoCodec
        val effectiveCodec = if (currentCodec == VideoCodec.COPY && kotlin.math.abs(clamped - 1.0f) > 0.01f) {
            VideoCodec.H264
        } else {
            currentCodec
        }
        _config.value = _config.value.copy(
            videoSpeed = clamped,
            videoCodec = effectiveCodec
        )
    }

    fun updateEnableDeinterlace(enabled: Boolean) {
        val currentCodec = _config.value.videoCodec
        val effectiveCodec = if (currentCodec == VideoCodec.COPY && enabled) {
            VideoCodec.H264
        } else {
            currentCodec
        }
        _config.value = _config.value.copy(
            enableDeinterlace = enabled,
            videoCodec = effectiveCodec
        )
    }

    fun updateEnableFaststart(enabled: Boolean) {
        _config.value = _config.value.copy(enableFaststart = enabled)
    }

    fun updatePreserveMetadata(preserve: Boolean) {
        _config.value = _config.value.copy(preserveMetadata = preserve)
    }

    fun updateQuality(quality: QualityPreset) {
        _config.value = _config.value.copy(
            quality = quality,
            useCustomCrf = false
        )
    }

    fun updateCustomBitrate(bitrateKbps: Int) {
        _config.value = _config.value.copy(
            quality = QualityPreset.CUSTOM,
            customBitrateKbps = bitrateKbps,
            useCustomCrf = false
        )
    }

    fun updateCustomCrf(crf: Int) {
        _config.value = _config.value.copy(
            customCrf = crf,
            useCustomCrf = true
        )
    }

    fun updateUseCustomCrf(enabled: Boolean) {
        _config.value = _config.value.copy(
            useCustomCrf = enabled
        )
    }

    fun updateAudioCodec(codec: AudioCodec) {
        val supportedChannels = AudioChannelLayout.supportedFor(_config.value.format, codec)
        val clampedChannel = if (_config.value.audioChannelLayout in supportedChannels) {
            _config.value.audioChannelLayout
        } else {
            AudioChannelLayout.ORIGINAL
        }
        _config.value = _config.value.copy(
            audioCodec = codec,
            audioChannelLayout = clampedChannel
        )
    }

    fun updateAudioChannelLayout(layout: AudioChannelLayout) {
        _config.value = _config.value.copy(audioChannelLayout = layout)
    }

    fun updateAudioBitrate(bitrateKbps: Int) {
        _config.value = _config.value.copy(audioBitrateKbps = bitrateKbps)
    }

    fun updateAudioSampleRateHz(hz: Int) {
        _config.value = _config.value.copy(audioSampleRateHz = hz)
    }

    fun updateAudioVolumePercent(percent: Int) {
        _config.value = _config.value.copy(audioVolumePercent = percent.coerceIn(0, 300))
    }

    fun updateNormalizeAudio(normalize: Boolean) {
        _config.value = _config.value.copy(normalizeAudio = normalize)
    }

    fun updateVideoMetadata(
        title: String,
        artist: String,
        album: String,
        year: String,
        genre: String,
        comment: String
    ) {
        _config.value = _config.value.copy(
            audioMetadata = _config.value.audioMetadata.copy(
                title = title,
                artist = artist,
                album = album,
                year = year,
                genre = genre,
                comment = comment
            )
        )
    }

    fun updateRemoveOriginalAudio(remove: Boolean) {
        _config.value = _config.value.copy(
            audioTrackConfig = _config.value.audioTrackConfig.copy(removeOriginalAudio = remove)
        )
    }

    fun updateOriginalAudioLanguage(language: AudioLanguage) {
        _config.value = _config.value.copy(
            audioTrackConfig = _config.value.audioTrackConfig.copy(
                originalAudioLanguage = language,
                trackLanguages = _config.value.audioTrackConfig.trackLanguages + (0 to language)
            )
        )
    }

    fun setExternalAudio(uri: String, name: String?, path: String? = null) {
        _config.value = _config.value.copy(
            audioTrackConfig = _config.value.audioTrackConfig.copy(
                externalAudioUri = uri,
                externalAudioName = name,
                externalAudioPath = path
            )
        )
    }

    fun setExternalAudio(uri: Uri, name: String?, path: String? = null) {
        setExternalAudio(uri.toString(), name, path)
    }

    fun updateExternalAudioLanguage(language: AudioLanguage) {
        _config.value = _config.value.copy(
            audioTrackConfig = _config.value.audioTrackConfig.copy(externalAudioLanguage = language)
        )
    }

    fun selectAudioTrack(index: Int) {
        _config.value = _config.value.copy(
            audioTrackConfig = _config.value.audioTrackConfig.copy(
                selectedAudioTrackIndex = index,
                selectedAudioTrackIndices = if (index >= 0) setOf(index) else emptySet(),
                removeOriginalAudio = false
            )
        )
    }

    fun toggleAudioTrack(index: Int, totalTracks: Int = _detectedAudioTracks.value.size) {
        val total = if (totalTracks > 0) totalTracks else _detectedAudioTracks.value.size
        val allIndices = if (_detectedAudioTracks.value.isNotEmpty()) {
            _detectedAudioTracks.value.map { it.index }.toSet()
        } else if (total > 0) {
            (0 until total).toSet()
        } else {
            emptySet()
        }

        val currentSelected = if (_config.value.audioTrackConfig.selectedAudioTrackIndices.isEmpty()) {
            if (_config.value.audioTrackConfig.selectedAudioTrackIndex >= 0) {
                setOf(_config.value.audioTrackConfig.selectedAudioTrackIndex)
            } else if (_config.value.audioTrackConfig.selectedAudioTrackIndex == -1) {
                allIndices
            } else {
                emptySet()
            }
        } else {
            _config.value.audioTrackConfig.selectedAudioTrackIndices
        }

        val newSelected = if (currentSelected.contains(index)) {
            currentSelected - index
        } else {
            currentSelected + index
        }

        _config.value = _config.value.copy(
            audioTrackConfig = _config.value.audioTrackConfig.copy(
                selectedAudioTrackIndices = newSelected,
                selectedAudioTrackIndex = if (newSelected.size == 1) newSelected.first() else if (newSelected.isEmpty()) -2 else -1,
                removeOriginalAudio = newSelected.isEmpty() && _config.value.audioTrackConfig.externalAudioUri == null
            )
        )
    }

    fun selectAllAudioTracks(selectAll: Boolean = true) {
        val allIndices = if (selectAll) {
            if (_detectedAudioTracks.value.isNotEmpty()) {
                _detectedAudioTracks.value.map { it.index }.toSet()
            } else {
                setOf(0)
            }
        } else {
            emptySet()
        }
        _config.value = _config.value.copy(
            audioTrackConfig = _config.value.audioTrackConfig.copy(
                selectedAudioTrackIndices = allIndices,
                selectedAudioTrackIndex = if (selectAll) -1 else -2,
                removeOriginalAudio = !selectAll && _config.value.audioTrackConfig.externalAudioUri == null
            )
        )
    }

    fun updateAudioTrackLanguage(trackIndex: Int, language: AudioLanguage) {
        val currentMap = _config.value.audioTrackConfig.trackLanguages
        _config.value = _config.value.copy(
            audioTrackConfig = _config.value.audioTrackConfig.copy(
                trackLanguages = currentMap + (trackIndex to language),
                originalAudioLanguage = if (trackIndex == 0) language else _config.value.audioTrackConfig.originalAudioLanguage
            )
        )
    }

    fun removeExternalAudio() {
        _config.value = _config.value.copy(
            audioTrackConfig = _config.value.audioTrackConfig.copy(
                externalAudioUri = null,
                externalAudioPath = null,
                externalAudioName = null,
                externalAudioLanguage = AudioLanguage.DEFAULT
            )
        )
    }

    fun updateRemoveOriginalSubtitles(remove: Boolean) {
        _config.value = _config.value.copy(
            subtitleTrackConfig = _config.value.subtitleTrackConfig.copy(removeOriginalSubtitles = remove)
        )
    }

    fun updateOriginalSubtitleLanguage(language: AudioLanguage) {
        _config.value = _config.value.copy(
            subtitleTrackConfig = _config.value.subtitleTrackConfig.copy(
                originalSubtitleLanguage = language,
                subtitleTrackLanguages = _config.value.subtitleTrackConfig.subtitleTrackLanguages + (0 to language)
            )
        )
    }

    fun setExternalSubtitle(uri: String, name: String?, path: String? = null) {
        _config.value = _config.value.copy(
            subtitleTrackConfig = _config.value.subtitleTrackConfig.copy(
                externalSubtitleUri = uri,
                externalSubtitleName = name,
                externalSubtitlePath = path
            )
        )
    }

    fun setExternalSubtitle(uri: Uri, name: String?, path: String? = null) {
        setExternalSubtitle(uri.toString(), name, path)
    }

    fun updateExternalSubtitleLanguage(language: AudioLanguage) {
        _config.value = _config.value.copy(
            subtitleTrackConfig = _config.value.subtitleTrackConfig.copy(externalSubtitleLanguage = language)
        )
    }

    fun updateBurnSubtitlesIntoVideo(burn: Boolean) {
        _config.value = _config.value.copy(
            subtitleTrackConfig = _config.value.subtitleTrackConfig.copy(burnIntoVideo = burn)
        )
    }

    fun selectSubtitleTrack(index: Int) {
        _config.value = _config.value.copy(
            subtitleTrackConfig = _config.value.subtitleTrackConfig.copy(
                selectedSubtitleTrackIndex = index,
                selectedSubtitleTrackIndices = if (index >= 0) setOf(index) else emptySet(),
                removeOriginalSubtitles = false
            )
        )
    }

    fun toggleSubtitleTrack(index: Int, totalTracks: Int = _detectedSubtitleTracks.value.size) {
        val total = if (totalTracks > 0) totalTracks else _detectedSubtitleTracks.value.size
        val allIndices = if (_detectedSubtitleTracks.value.isNotEmpty()) {
            _detectedSubtitleTracks.value.map { it.index }.toSet()
        } else if (total > 0) {
            (0 until total).toSet()
        } else {
            emptySet()
        }

        val currentSelected = if (_config.value.subtitleTrackConfig.selectedSubtitleTrackIndices.isEmpty()) {
            if (_config.value.subtitleTrackConfig.selectedSubtitleTrackIndex >= 0) {
                setOf(_config.value.subtitleTrackConfig.selectedSubtitleTrackIndex)
            } else if (_config.value.subtitleTrackConfig.selectedSubtitleTrackIndex == -1) {
                allIndices
            } else {
                emptySet()
            }
        } else {
            _config.value.subtitleTrackConfig.selectedSubtitleTrackIndices
        }

        val newSelected = if (currentSelected.contains(index)) {
            currentSelected - index
        } else {
            currentSelected + index
        }

        _config.value = _config.value.copy(
            subtitleTrackConfig = _config.value.subtitleTrackConfig.copy(
                selectedSubtitleTrackIndices = newSelected,
                selectedSubtitleTrackIndex = if (newSelected.size == 1) newSelected.first() else if (newSelected.isEmpty()) -2 else -1,
                removeOriginalSubtitles = newSelected.isEmpty() && _config.value.subtitleTrackConfig.externalSubtitleUri == null
            )
        )
    }

    fun selectAllSubtitleTracks(selectAll: Boolean = true) {
        val allIndices = if (selectAll) {
            if (_detectedSubtitleTracks.value.isNotEmpty()) {
                _detectedSubtitleTracks.value.map { it.index }.toSet()
            } else {
                setOf(0)
            }
        } else {
            emptySet()
        }
        _config.value = _config.value.copy(
            subtitleTrackConfig = _config.value.subtitleTrackConfig.copy(
                selectedSubtitleTrackIndices = allIndices,
                selectedSubtitleTrackIndex = if (selectAll) -1 else -2,
                removeOriginalSubtitles = !selectAll && _config.value.subtitleTrackConfig.externalSubtitleUri == null
            )
        )
    }

    fun updateSubtitleTrackLanguage(trackIndex: Int, language: AudioLanguage) {
        val currentMap = _config.value.subtitleTrackConfig.subtitleTrackLanguages
        _config.value = _config.value.copy(
            subtitleTrackConfig = _config.value.subtitleTrackConfig.copy(
                subtitleTrackLanguages = currentMap + (trackIndex to language),
                originalSubtitleLanguage = if (trackIndex == 0) language else _config.value.subtitleTrackConfig.originalSubtitleLanguage
            )
        )
    }

    fun removeExternalSubtitle() {
        _config.value = _config.value.copy(
            subtitleTrackConfig = _config.value.subtitleTrackConfig.copy(
                externalSubtitleUri = null,
                externalSubtitlePath = null,
                externalSubtitleName = null,
                externalSubtitleLanguage = AudioLanguage.DEFAULT,
                burnIntoVideo = false
            )
        )
    }

    fun updateFrameRate(fps: Int) {
        _config.value = _config.value.copy(frameRate = fps)
    }

    fun updateFps(fps: VideoFps) {
        _config.value = _config.value.copy(frameRate = fps.fps)
    }

    fun updateHwAcceleration(enabled: Boolean) {
        _config.value = _config.value.copy(enableHardwareAcceleration = enabled)
    }

    fun updateTrim(startMs: Long, endMs: Long) {
        val totalDur = _videoItem.value?.durationMs ?: 0L
        val isTrimmed = startMs > 0 || (endMs > 0 && totalDur > 0 && endMs < totalDur)
        _config.value = _config.value.copy(
            trimConfig = TrimConfig(
                isEnabled = isTrimmed || (currentMode == "trim" && endMs > startMs),
                startMs = startMs,
                endMs = endMs
            )
        )
    }

    fun toggleAdvanced() {
        _isAdvancedExpanded.value = !_isAdvancedExpanded.value
    }

    fun startConversion(): List<ConversionTask> {
        val videos = if (_batchVideos.value.isNotEmpty()) _batchVideos.value else listOfNotNull(_videoItem.value)
        if (videos.isEmpty()) return emptyList()

        val tasks = videos.map { video ->
            ConversionTask(
                inputUri = video.uri.toString(),
                inputPath = video.path,
                inputFileName = video.displayName,
                inputResolution = video.resolutionLabel,
                inputDurationMs = video.durationMs,
                inputFileSizeBytes = video.sizeBytes,
                config = _config.value
            )
        }

        if (tasks.size == 1) {
            conversionRepository.startConversion(tasks.first())
        } else {
            conversionRepository.enqueueTasks(tasks)
        }

        // Consume single-use Pro feature unlocks so the next conversion requires a new Rewarded Ad
        com.videoconverter.ads.ProFeatureManager.consumeUnlockedFeatures()
        pendingBatchVideos = emptyList()
        return tasks
    }
}
