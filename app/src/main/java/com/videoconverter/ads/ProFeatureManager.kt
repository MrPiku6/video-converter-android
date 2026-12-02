package com.videoconverter.ads

import com.videoconverter.data.model.AspectRatioPreset
import com.videoconverter.data.model.AspectRatioScaleMode
import com.videoconverter.data.model.AudioBitDepth
import com.videoconverter.data.model.AudioChannelLayout
import com.videoconverter.data.model.AudioCodec
import com.videoconverter.data.model.ConversionConfig
import com.videoconverter.data.model.ForceResolutionPreset
import com.videoconverter.data.model.VideoCodec
import com.videoconverter.data.model.VideoPixelFormat
import com.videoconverter.data.model.VideoResolution
import com.videoconverter.data.model.VpxDeadline
import com.videoconverter.data.model.X264Preset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ProFeature(
    val displayName: String,
    val description: String,
    val tag: String
) {
    RES_8K(
        displayName = "8K Ultra HD Master",
        description = "Cinema-grade 7680×4320 / 4320p 8K ultra high-definition resolution master",
        tag = "8K PRO"
    ),
    RES_4K(
        displayName = "4K Ultra HD",
        description = "Cinematic 3840×2160 / 2160p ultra high-definition resolution master",
        tag = "4K RES"
    ),
    RES_2K(
        displayName = "2K QHD",
        description = "Crisp 2560×1440 / 1440p high-density studio display resolution",
        tag = "2K RES"
    ),
    HEVC_CODEC(
        displayName = "HEVC (H.265)",
        description = "Next-gen ultra compression (up to 50% smaller file size at same quality)",
        tag = "CODEC"
    ),
    AV1_CODEC(
        displayName = "AV1 Next-Gen",
        description = "Next-generation royalty-free ultra compression studio codec",
        tag = "CODEC"
    ),
    VP9_CODEC(
        displayName = "VP9 Studio",
        description = "High efficiency Google WebM / 4K optimized video codec",
        tag = "CODEC"
    ),
    FPS_60(
        displayName = "60+ FPS High Frame Rate",
        description = "Ultra-smooth 60 FPS to 120+ FPS high frame rate motion rendering",
        tag = "60 FPS"
    ),
    PIX_FMT_10BIT(
        displayName = "10-Bit HDR & 4:4:4 Chroma",
        description = "Studio 10-bit HDR color precision and full 4:4:4 chroma subsampling",
        tag = "10-BIT"
    ),
    PRESET_MASTERING(
        displayName = "Studio Mastering Preset",
        description = "High-density Slow / Slower / VerySlow archival encoding precision",
        tag = "MASTER"
    ),
    SOCIAL_BLUR_BG(
        displayName = "Social Blur Background",
        description = "Gaussian-blurred ambient canvas backdrop for vertical & square social framing",
        tag = "BLUR BG"
    ),
    AUDIO_LOSSLESS(
        displayName = "Lossless & Dolby Studio Audio",
        description = "Uncompressed & lossless studio audio (FLAC, WAV PCM, ALAC, AIFF, Dolby E-AC3)",
        tag = "LOSSLESS"
    ),
    AUDIO_BITRATE_320K(
        displayName = "320+ kbps Studio Audio",
        description = "Maximum audiophile bitrate (320 kbps to 640 kbps) for crystal-clear sound",
        tag = "320K+"
    ),
    AUDIO_SURROUND_7_1(
        displayName = "7.1 / 6.1 Surround Sound",
        description = "Discrete 7-channel and 8-channel studio surround sound master layout",
        tag = "7.1 CH"
    ),
    AUDIO_SURROUND_5_1(
        displayName = "5.1 Home Theater Surround",
        description = "Discrete 5.0 and 5.1 cinema theater surround sound audio",
        tag = "5.1 CH"
    ),
    AUDIO_SAMPLE_192K(
        displayName = "Hi-Res 96kHz / 192kHz Audio",
        description = "Ultra Hi-Res studio master sampling frequency (96,000 Hz & 192,000 Hz)",
        tag = "HI-RES"
    ),
    AUDIO_BIT_DEPTH_HIRES(
        displayName = "24-Bit / 32-Bit Float Hi-Res",
        description = "Studio master 24-bit and 32-bit floating-point audio dynamic range",
        tag = "24/32-BIT"
    ),
    AUDIO_NORMALIZE_R128(
        displayName = "EBU R128 Loudness Normalization",
        description = "Broadcast-grade -16 LUFS loudness normalization for YouTube & streaming",
        tag = "R128 PRO"
    );

    companion object {
        fun forVideoCodec(codec: VideoCodec): ProFeature? = when (codec) {
            VideoCodec.H265 -> HEVC_CODEC
            VideoCodec.AV1 -> AV1_CODEC
            VideoCodec.VP9 -> VP9_CODEC
            else -> null
        }

        fun forResolution(resolution: VideoResolution): ProFeature? = when (resolution) {
            VideoResolution.R_2160P -> RES_4K
            VideoResolution.R_1440P -> RES_2K
            else -> null
        }

        fun forForceResolution(forceRes: ForceResolutionPreset): ProFeature? {
            if (forceRes == ForceResolutionPreset.OFF) return null
            return when {
                forceRes.shortEdge >= 4320 || forceRes.tierBadge == "8K" -> RES_8K
                forceRes.shortEdge >= 2160 || forceRes.tierBadge == "4K" -> RES_4K
                forceRes.shortEdge >= 1440 || forceRes.tierBadge == "2K" -> RES_2K
                else -> null
            }
        }

        fun forFps(fps: Int): ProFeature? = if (fps >= 60) FPS_60 else null

        fun forPixelFormat(pixFmt: VideoPixelFormat): ProFeature? = when {
            pixFmt.bitDepth >= 10 || pixFmt == VideoPixelFormat.YUV444P -> PIX_FMT_10BIT
            else -> null
        }

        fun forX264Preset(preset: X264Preset): ProFeature? = when (preset) {
            X264Preset.SLOW, X264Preset.SLOWER, X264Preset.VERYSLOW -> PRESET_MASTERING
            else -> null
        }

        fun forVpxDeadline(deadline: VpxDeadline): ProFeature? = when (deadline) {
            VpxDeadline.BEST -> PRESET_MASTERING
            else -> null
        }

        fun forAspectScaleMode(mode: AspectRatioScaleMode): ProFeature? = when (mode) {
            AspectRatioScaleMode.PAD_BLUR -> SOCIAL_BLUR_BG
            else -> null
        }

        fun forAudioCodec(codec: AudioCodec): ProFeature? = when (codec) {
            AudioCodec.FLAC,
            AudioCodec.WAV_PCM,
            AudioCodec.ALAC,
            AudioCodec.AIFF_PCM,
            AudioCodec.EAC3 -> AUDIO_LOSSLESS
            else -> null
        }

        fun forAudioBitrate(kbps: Int): ProFeature? = if (kbps >= 320) AUDIO_BITRATE_320K else null

        fun forAudioChannels(layout: AudioChannelLayout): ProFeature? = when (layout) {
            AudioChannelLayout.SURROUND_7_1,
            AudioChannelLayout.SURROUND_6_1 -> AUDIO_SURROUND_7_1
            AudioChannelLayout.SURROUND_5_1,
            AudioChannelLayout.SURROUND_5_0 -> AUDIO_SURROUND_5_1
            else -> null
        }

        fun forAudioSampleRate(sampleRate: Int): ProFeature? = when {
            sampleRate >= 96000 -> AUDIO_SAMPLE_192K
            else -> null
        }

        fun forAudioBitDepth(bitDepth: AudioBitDepth): ProFeature? = when (bitDepth) {
            AudioBitDepth.BIT_24,
            AudioBitDepth.BIT_32_FLOAT -> AUDIO_BIT_DEPTH_HIRES
            else -> null
        }

        fun forNormalizeAudio(normalize: Boolean): ProFeature? =
            if (normalize) AUDIO_NORMALIZE_R128 else null
    }
}

object ProFeatureManager {
    private val _unlockedFeatures = MutableStateFlow<Set<ProFeature>>(emptySet())
    val unlockedFeatures: StateFlow<Set<ProFeature>> = _unlockedFeatures.asStateFlow()

    fun isUnlocked(feature: ProFeature): Boolean {
        return _unlockedFeatures.value.contains(feature)
    }

    fun unlockFeature(feature: ProFeature) {
        _unlockedFeatures.value = _unlockedFeatures.value + feature
    }

    fun unlockFeatures(features: Collection<ProFeature>) {
        _unlockedFeatures.value = _unlockedFeatures.value + features
    }

    /**
     * Consumes and resets all unlocked Pro features after 1 conversion starts
     * (or when starting a new conversion session), so each Rewarded Ad unlock
     * is valid for 1 conversion only.
     */
    fun consumeUnlockedFeatures() {
        _unlockedFeatures.value = emptySet()
    }

    fun getLockedFeaturesInConfig(config: ConversionConfig): List<ProFeature> {
        val lockedList = mutableListOf<ProFeature>()
        val isAudioOnly = config.isAudioExtraction || config.format.isAudioOnly

        if (!isAudioOnly && config.videoCodec != VideoCodec.COPY) {
            ProFeature.forVideoCodec(config.videoCodec)?.let {
                if (!isUnlocked(it)) lockedList.add(it)
            }

            if (config.aspectRatioPreset != AspectRatioPreset.ORIGINAL ||
                config.forceResolution != ForceResolutionPreset.OFF
            ) {
                val activeForce = if (config.forceResolution != ForceResolutionPreset.OFF) {
                    config.forceResolution
                } else {
                    ForceResolutionPreset.defaultForAspectRatio(config.aspectRatioPreset, config.resolution)
                }
                ProFeature.forForceResolution(activeForce)?.let {
                    if (!isUnlocked(it)) lockedList.add(it)
                }
                ProFeature.forAspectScaleMode(config.aspectRatioScaleMode)?.let {
                    if (!isUnlocked(it)) lockedList.add(it)
                }
            } else {
                ProFeature.forResolution(config.resolution)?.let {
                    if (!isUnlocked(it)) lockedList.add(it)
                }
            }

            ProFeature.forFps(config.frameRate)?.let {
                if (!isUnlocked(it)) lockedList.add(it)
            }

            ProFeature.forPixelFormat(config.videoPixelFormat)?.let {
                if (!isUnlocked(it)) lockedList.add(it)
            }

            if (config.videoCodec == VideoCodec.H264 || config.videoCodec == VideoCodec.H265) {
                ProFeature.forX264Preset(config.x264Preset)?.let {
                    if (!isUnlocked(it)) lockedList.add(it)
                }
            } else if (config.videoCodec == VideoCodec.VP9 || config.videoCodec == VideoCodec.VP8) {
                ProFeature.forVpxDeadline(config.vpxDeadline)?.let {
                    if (!isUnlocked(it)) lockedList.add(it)
                }
            }
        }

        val isMuted = !isAudioOnly && config.audioTrackConfig.removeOriginalAudio
        if (!isMuted && config.audioCodec != AudioCodec.COPY) {
            ProFeature.forAudioCodec(config.audioCodec)?.let {
                if (!isUnlocked(it)) lockedList.add(it)
            }

            if (!config.audioCodec.isLossless) {
                ProFeature.forAudioBitrate(config.audioBitrateKbps)?.let {
                    if (!isUnlocked(it)) lockedList.add(it)
                }
            }

            ProFeature.forAudioChannels(config.audioChannelLayout)?.let {
                if (!isUnlocked(it)) lockedList.add(it)
            }

            ProFeature.forAudioSampleRate(config.audioSampleRateHz)?.let {
                if (!isUnlocked(it)) lockedList.add(it)
            }

            ProFeature.forAudioBitDepth(config.audioBitDepth)?.let {
                if (!isUnlocked(it)) lockedList.add(it)
            }

            ProFeature.forNormalizeAudio(config.normalizeAudio)?.let {
                if (!isUnlocked(it)) lockedList.add(it)
            }
        }

        return lockedList.distinct()
    }
}
