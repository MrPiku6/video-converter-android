package com.videoconverter.engine

import com.videoconverter.data.model.AspectRatioPreset
import com.videoconverter.data.model.AspectRatioScaleMode
import com.videoconverter.data.model.AudioBitDepth
import com.videoconverter.data.model.AudioBitrateMode
import com.videoconverter.data.model.AudioChannelLayout
import com.videoconverter.data.model.AudioCodec
import com.videoconverter.data.model.AudioLanguage
import com.videoconverter.data.model.ConversionConfig
import com.videoconverter.data.model.ForceResolutionPreset
import com.videoconverter.data.model.OutputFormat
import com.videoconverter.data.model.QualityPreset
import com.videoconverter.data.model.VideoCodec
import com.videoconverter.data.model.VideoPixelFormat
import com.videoconverter.data.model.VideoProfile
import com.videoconverter.data.model.VideoResolution
import com.videoconverter.data.model.VideoRotation
import com.videoconverter.data.model.VideoTune
import com.videoconverter.data.model.VpxDeadline
import java.io.File
import java.util.Locale

object FFmpegCommandBuilder {

    // ITU-T H.264 Annex A Level Table (matching Video Converter Bot's _H264_LEVELS)
    private data class H264LevelLimit(val level: String, val maxMbps: Long, val maxFs: Long)

    private val H264_LEVELS = listOf(
        H264LevelLimit("1", 1485L, 99L),
        H264LevelLimit("1.1", 3000L, 396L),
        H264LevelLimit("1.2", 6000L, 396L),
        H264LevelLimit("1.3", 11880L, 396L),
        H264LevelLimit("2", 11880L, 396L),
        H264LevelLimit("2.1", 19800L, 792L),
        H264LevelLimit("2.2", 20250L, 1620L),
        H264LevelLimit("3", 40500L, 1620L),
        H264LevelLimit("3.1", 108000L, 3600L),
        H264LevelLimit("3.2", 216000L, 5120L),
        H264LevelLimit("4", 245760L, 8192L),
        H264LevelLimit("4.1", 245760L, 8192L),
        H264LevelLimit("4.2", 522240L, 8704L),
        H264LevelLimit("5", 589824L, 22080L),
        H264LevelLimit("5.1", 983040L, 36864L),
        H264LevelLimit("5.2", 2073600L, 36864L),
        H264LevelLimit("6", 4177920L, 139264L),
        H264LevelLimit("6.1", 8355840L, 139264L),
        H264LevelLimit("6.2", 16711680L, 139264L)
    )

    fun computeH264Level(outW: Int, outH: Int, outFps: Double = 30.0): String {
        val mbW = ((outW.coerceAtLeast(16) + 15) / 16).toLong()
        val mbH = ((outH.coerceAtLeast(16) + 15) / 16).toLong()
        val fs = mbW * mbH
        val mbps = (fs * outFps.coerceAtLeast(1.0)).toLong()
        for (entry in H264_LEVELS) {
            if (fs <= entry.maxFs && mbps <= entry.maxMbps) {
                return entry.level
            }
        }
        return H264_LEVELS.last().level
    }

    /**
     * Resolves the target (width, height) for Social / Force Resolution mode.
     * Matches Video Converter Bot's FORCE_RESOLUTIONS when forceResolution != OFF.
     */
    fun resolveTargetSocialDimensions(
        config: ConversionConfig,
        inputMetadata: ExtractedVideoMetadata = ExtractedVideoMetadata()
    ): Pair<Int, Int>? {
        if (config.forceResolution != ForceResolutionPreset.OFF &&
            config.forceResolution.width > 0 &&
            config.forceResolution.height > 0
        ) {
            return Pair(config.forceResolution.width, config.forceResolution.height)
        }
        if (config.aspectRatioPreset != AspectRatioPreset.ORIGINAL) {
            val baseShortEdge = when {
                config.resolution != VideoResolution.ORIGINAL && config.resolution.targetHeight > 0 ->
                    config.resolution.targetHeight
                inputMetadata.displayWidth > 0 && inputMetadata.displayHeight > 0 ->
                    minOf(inputMetadata.displayWidth, inputMetadata.displayHeight).coerceIn(360, 2160)
                else -> 1080
            }
            return config.aspectRatioPreset.computeCanvasDimensions(baseShortEdge)
        }
        return null
    }

    /**
     * Builds the FFmpeg video filter string for the active Social Aspect Ratio / Force Resolution.
     * When PAD_BLACK is active (the default), emits the Bot's Lanczos scale + pad filter chain.
     */
    fun buildSocialAspectFilter(
        config: ConversionConfig,
        inputMetadata: ExtractedVideoMetadata = ExtractedVideoMetadata()
    ): String? {
        val dims = resolveTargetSocialDimensions(config, inputMetadata) ?: return null
        val (targetW, targetH) = dims
        return when (config.aspectRatioScaleMode) {
            AspectRatioScaleMode.PAD_BLACK ->
                "scale=${targetW}:${targetH}:force_original_aspect_ratio=decrease:flags=lanczos," +
                    "pad=${targetW}:${targetH}:(ow-iw)/2:(oh-ih)/2," +
                    "pad=ceil(iw/2)*2:ceil(ih/2)*2,setsar=1"
            AspectRatioScaleMode.PAD_WHITE ->
                "scale=${targetW}:${targetH}:force_original_aspect_ratio=decrease:flags=lanczos," +
                    "pad=${targetW}:${targetH}:(ow-iw)/2:(oh-ih)/2:white," +
                    "pad=ceil(iw/2)*2:ceil(ih/2)*2,setsar=1"
            AspectRatioScaleMode.PAD_BLUR ->
                "split=2[bg][fg];" +
                    "[bg]scale=${targetW}:${targetH}:force_original_aspect_ratio=increase:flags=lanczos," +
                    "crop=${targetW}:${targetH},boxblur=20:5[blur];" +
                    "[fg]scale=${targetW}:${targetH}:force_original_aspect_ratio=decrease:flags=lanczos[vid];" +
                    "[blur][vid]overlay=(W-w)/2:(H-h)/2,setsar=1"
            AspectRatioScaleMode.CROP_CENTER ->
                "scale=${targetW}:${targetH}:force_original_aspect_ratio=increase," +
                    "crop=${targetW}:${targetH},setsar=1"
            AspectRatioScaleMode.STRETCH ->
                "scale=${targetW}:${targetH}:flags=lanczos,pad=ceil(iw/2)*2:ceil(ih/2)*2,setsar=1"
        }
    }

    fun build(
        inputPath: String,
        outputPath: String,
        config: ConversionConfig,
        inputMetadata: ExtractedVideoMetadata
    ): List<String> {
        val args = mutableListOf<String>()
        val isAudioMode = config.isAudioExtraction || config.isAudioConverterMode || config.format.isAudioOnly
        val hasVideoSpeedChange = kotlin.math.abs(config.videoSpeed - 1.0f) > 0.01f
        val hasSocialOrForceRes = config.forceResolution != ForceResolutionPreset.OFF ||
            config.aspectRatioPreset != AspectRatioPreset.ORIGINAL
        val hasVideoTransform = config.videoRotation != VideoRotation.ROTATE_0 ||
            config.flipHorizontal || config.flipVertical ||
            hasSocialOrForceRes ||
            config.resolution != VideoResolution.ORIGINAL ||
            config.enableDeinterlace || hasVideoSpeedChange

        // Overwrite output
        args.add("-y")

        // Trimming (Fast seeking before input)
        if (config.trimConfig.isEnabled && config.trimConfig.startMs > 0) {
            val startSeconds = config.trimConfig.startMs / 1000.0
            args.add("-ss")
            args.add(String.format(Locale.US, "%.3f", startSeconds))
        }

        // VideoLAN dav1d AV1 input decoder (when source is AV1 and video is decoded/re-encoded)
        val isStreamCopyOnly = !isAudioMode && config.videoCodec == VideoCodec.COPY && !hasVideoTransform &&
            !(config.subtitleTrackConfig.hasExternalSubtitle && config.subtitleTrackConfig.burnIntoVideo)
        if (!isAudioMode && !isStreamCopyOnly && config.enableDav1dDecoder && inputMetadata.isAv1Source) {
            args.add("-c:v")
            args.add("libdav1d")
        }

        // Input file
        args.add("-i")
        args.add(inputPath)

        var nextInputIndex = 1

        // Optional cover artwork input for audio conversion
        val artworkPath = config.audioMetadata.artworkPath
        val supportsAttachedArtwork = config.format in listOf(
            OutputFormat.MP3, OutputFormat.M4A, OutputFormat.FLAC, OutputFormat.OGG
        )
        val hasValidArtwork = isAudioMode && supportsAttachedArtwork &&
            !artworkPath.isNullOrBlank() && File(artworkPath).exists()

        val artworkInputIdx = if (hasValidArtwork) {
            args.add("-i")
            args.add(artworkPath!!)
            nextInputIndex++
        } else {
            -1
        }

        val externalAudioPath = config.audioTrackConfig.externalAudioPath
        val hasValidExternalAudio = !isAudioMode && !externalAudioPath.isNullOrBlank() && File(externalAudioPath).exists()
        val externalAudioInputIdx = if (hasValidExternalAudio) {
            args.add("-i")
            args.add(externalAudioPath!!)
            nextInputIndex++
        } else {
            -1
        }

        val externalSubtitlePath = config.subtitleTrackConfig.externalSubtitlePath
        val hasValidExternalSubtitle = !isAudioMode && !externalSubtitlePath.isNullOrBlank() && File(externalSubtitlePath).exists()
        val isBurnSubtitles = hasValidExternalSubtitle && config.subtitleTrackConfig.burnIntoVideo

        val externalSubtitleInputIdx = if (hasValidExternalSubtitle && !isBurnSubtitles) {
            args.add("-i")
            args.add(externalSubtitlePath!!)
            nextInputIndex++
        } else {
            -1
        }

        // Trim end point (if enabled)
        if (config.trimConfig.isEnabled && config.trimConfig.endMs > config.trimConfig.startMs) {
            val durationSeconds = (config.trimConfig.endMs - config.trimConfig.startMs) / 1000.0
            args.add("-t")
            args.add(String.format(Locale.US, "%.3f", durationSeconds))
        }

        // Optional CPU Thread Limit
        if (config.cpuThreadCount > 0) {
            args.add("-threads")
            args.add("${config.cpuThreadCount}")
        }

        // Check if Audio-Only conversion / extraction
        if (isAudioMode) {
            val selectedIdx = if (config.audioTrackConfig.selectedAudioTrackIndices.isNotEmpty()) {
                config.audioTrackConfig.selectedAudioTrackIndices.first()
            } else if (config.audioTrackConfig.selectedAudioTrackIndex >= 0) {
                config.audioTrackConfig.selectedAudioTrackIndex
            } else 0

            args.add("-map")
            args.add("0:a:$selectedIdx?")
            args.add("-sn")

            if (artworkInputIdx != -1) {
                args.add("-map")
                args.add("$artworkInputIdx:v:0")
                args.add("-c:v")
                args.add("mjpeg")
                args.add("-disposition:v:0")
                args.add("attached_pic")
                if (config.format == OutputFormat.MP3) {
                    args.add("-id3v2_version")
                    args.add("3")
                }
            } else {
                args.add("-vn")
            }

            val audioFilters = buildAudioFilterChain(config, inputMetadata.durationMs)
            val mustReencodeForFilters = audioFilters.isNotEmpty()

            if (config.audioCodec == AudioCodec.COPY && !mustReencodeForFilters) {
                args.add("-c:a")
                args.add("copy")
            } else {
                val baseCodec = if (config.audioCodec == AudioCodec.COPY) {
                    AudioCodec.defaultCodecForFormat(config.format)
                } else {
                    config.audioCodec
                }
                val resolvedCodec = resolveAudioCodecForFormat(config.format, baseCodec)
                val effectiveEncoderName = resolveAudioEncoderNameWithBitDepth(
                    format = config.format,
                    codec = resolvedCodec,
                    bitDepth = config.audioBitDepth
                )

                args.add("-c:a")
                args.add(effectiveEncoderName)

                // Sample format for FLAC / ALAC bit depth
                val sampleFmt = resolveSampleFmtForBitDepth(resolvedCodec, config.audioBitDepth)
                if (sampleFmt != null) {
                    args.add("-sample_fmt")
                    args.add(sampleFmt)
                }

                // Bitrate / CBR vs VBR
                if (!resolvedCodec.isLossless && resolvedCodec != AudioCodec.COPY) {
                    if (config.audioBitrateMode == AudioBitrateMode.VBR && resolvedCodec.supportsVbr) {
                        when (resolvedCodec) {
                            AudioCodec.MP3 -> {
                                args.add("-q:a")
                                args.add("${config.audioVbrQuality.coerceIn(0, 9)}")
                            }
                            AudioCodec.VORBIS -> {
                                val vorbisQ = (10 - config.audioVbrQuality.coerceIn(0, 9)).coerceIn(1, 10)
                                args.add("-q:a")
                                args.add("$vorbisQ")
                            }
                            AudioCodec.AAC -> {
                                val qVal = (5 - (config.audioVbrQuality.coerceIn(0, 9) / 2)).coerceIn(1, 5)
                                args.add("-q:a")
                                args.add("$qVal")
                            }
                            AudioCodec.OPUS -> {
                                val vbrTargetKbps = when (config.audioVbrQuality) {
                                    0 -> 320
                                    1 -> 256
                                    2 -> 192
                                    3 -> 160
                                    4 -> 128
                                    5 -> 96
                                    else -> 64
                                }
                                args.add("-vbr")
                                args.add("on")
                                args.add("-b:a")
                                args.add("${vbrTargetKbps}k")
                            }
                            else -> {
                                val audioBitrate = if (config.audioBitrateKbps > 0) config.audioBitrateKbps else 192
                                args.add("-b:a")
                                args.add("${audioBitrate}k")
                            }
                        }
                    } else {
                        val audioBitrate = if (config.audioBitrateKbps > 0) config.audioBitrateKbps else 192
                        args.add("-b:a")
                        args.add("${audioBitrate}k")
                        if (resolvedCodec == AudioCodec.OPUS) {
                            args.add("-vbr")
                            args.add("off")
                        }
                    }
                }

                // Sample Rate (Hz)
                if (config.audioSampleRateHz > 0) {
                    args.add("-ar")
                    args.add("${config.audioSampleRateHz}")
                }

                // Channels up to 7.1 Surround (8ch)
                val supportedLayouts = AudioChannelLayout.supportedFor(config.format, resolvedCodec)
                val activeLayout = if (config.audioChannelLayout in supportedLayouts) {
                    config.audioChannelLayout
                } else {
                    AudioChannelLayout.ORIGINAL
                }
                if (activeLayout != AudioChannelLayout.ORIGINAL && activeLayout.channelCount > 0) {
                    args.add("-ac")
                    args.add("${activeLayout.channelCount}")
                    if (activeLayout.ffmpegLayout.isNotBlank()) {
                        args.add("-channel_layout")
                        args.add(activeLayout.ffmpegLayout)
                    }
                }

                // Audio DSP Filters (Speed, Volume, Normalize, Fade)
                if (audioFilters.isNotEmpty()) {
                    args.add("-af")
                    args.add(audioFilters.joinToString(","))
                }
            }

            // Stream language
            val origLang = config.audioTrackConfig.getLanguageForTrack(selectedIdx)
            if (origLang != AudioLanguage.DEFAULT) {
                args.add("-metadata:s:a:0")
                args.add("language=${origLang.code}")
                args.add("-metadata:s:a:0")
                args.add("title=${origLang.displayName}")
            }

            if (!config.preserveMetadata) {
                args.add("-map_metadata")
                args.add("-1")
            }

            // Container Metadata Tags
            appendAudioMetadataArgs(args, config)

            if (config.enableFaststart && config.format == OutputFormat.M4A) {
                args.add("-movflags")
                args.add("+faststart")
            }

            args.add(outputPath)
            return args
        }

        val removeOriginalAudio = config.audioTrackConfig.removeOriginalAudio
        val hasOriginalAudio = inputMetadata.hasAudio && !removeOriginalAudio

        // Stream Mapping (Avoid encoding embedded cover art / thumbnails as video)
        args.add("-map")
        args.add("0:V:0?")

        val mappedAudioIndices = mutableListOf<Int>()
        if (hasOriginalAudio) {
            val audioConfig = config.audioTrackConfig
            val detectedTracks = inputMetadata.audioTracks
            if (audioConfig.selectedAudioTrackIndices.isNotEmpty()) {
                val sorted = audioConfig.selectedAudioTrackIndices.sorted()
                for (idx in sorted) {
                    args.add("-map")
                    args.add("0:a:$idx?")
                    mappedAudioIndices.add(idx)
                }
            } else if (audioConfig.selectedAudioTrackIndex >= 0) {
                args.add("-map")
                args.add("0:a:${audioConfig.selectedAudioTrackIndex}?")
                mappedAudioIndices.add(audioConfig.selectedAudioTrackIndex)
            } else {
                if (detectedTracks.isNotEmpty()) {
                    for (i in detectedTracks.indices) {
                        args.add("-map")
                        args.add("0:a:$i?")
                        mappedAudioIndices.add(i)
                    }
                } else {
                    args.add("-map")
                    args.add("0:a?")
                    mappedAudioIndices.add(0)
                }
            }
        }
        if (hasValidExternalAudio) {
            args.add("-map")
            args.add("$externalAudioInputIdx:a:0?")
        }

        // Subtitle stream mapping
        val removeOriginalSubtitles = config.subtitleTrackConfig.removeOriginalSubtitles
        val hasOriginalSubtitles = !removeOriginalSubtitles && !isBurnSubtitles
        val mappedSubtitleIndices = mutableListOf<Int>()
        if (hasOriginalSubtitles) {
            val subConfig = config.subtitleTrackConfig
            val detectedSubs = inputMetadata.subtitleTracks
            if (subConfig.selectedSubtitleTrackIndices.isNotEmpty()) {
                val sorted = subConfig.selectedSubtitleTrackIndices.sorted()
                for (idx in sorted) {
                    args.add("-map")
                    args.add("0:s:$idx?")
                    mappedSubtitleIndices.add(idx)
                }
            } else if (subConfig.selectedSubtitleTrackIndex >= 0) {
                args.add("-map")
                args.add("0:s:${subConfig.selectedSubtitleTrackIndex}?")
                mappedSubtitleIndices.add(subConfig.selectedSubtitleTrackIndex)
            } else {
                if (detectedSubs.isNotEmpty()) {
                    for (i in detectedSubs.indices) {
                        args.add("-map")
                        args.add("0:s:$i?")
                        mappedSubtitleIndices.add(i)
                    }
                } else {
                    args.add("-map")
                    args.add("0:s?")
                    mappedSubtitleIndices.add(0)
                }
            }
        }
        if (externalSubtitleInputIdx != -1 && !isBurnSubtitles) {
            args.add("-map")
            args.add("$externalSubtitleInputIdx:s:0?")
        }

        // Video Codec, Preset/Speed, Profile, Pixel Format & Filters
        if (config.videoCodec == VideoCodec.COPY && !isBurnSubtitles && !hasVideoTransform) {
            args.add("-c:v")
            args.add("copy")
        } else {
            val activeCodecModel = if (config.videoCodec == VideoCodec.COPY) VideoCodec.H264 else config.videoCodec
            val effectiveCodec = if (
                config.enableHardwareAcceleration &&
                !config.useCustomCrf &&
                activeCodecModel.hwEncoder != null &&
                !isBurnSubtitles &&
                !hasSocialOrForceRes &&
                config.videoPixelFormat != VideoPixelFormat.YUV420P10LE &&
                config.videoPixelFormat != VideoPixelFormat.YUV422P &&
                config.videoPixelFormat != VideoPixelFormat.YUV444P
            ) {
                activeCodecModel.hwEncoder
            } else {
                sanitizeVideoCodec(config.format, activeCodecModel)
            }
            args.add("-c:v")
            args.add(effectiveCodec)

            // Codec-specific Preset / Speed / Deadline / CPU-Used / Macroblock Decision
            when (effectiveCodec) {
                "libx264", "libx265" -> {
                    val presetValue = if (config.x264Preset.ffmpegValue.isNotBlank()) {
                        config.x264Preset.ffmpegValue
                    } else {
                        config.encodingSpeedPreset
                    }
                    args.add("-preset")
                    args.add(presetValue)

                    val supportedTunes = VideoTune.supportedFor(activeCodecModel)
                    if (config.videoTune != VideoTune.NONE && config.videoTune in supportedTunes) {
                        args.add("-tune")
                        args.add(config.videoTune.ffmpegValue)
                    }
                }
                "libvpx-vp9", "libvpx" -> {
                    args.add("-deadline")
                    args.add(config.vpxDeadline.ffmpegValue)
                    val maxCpuUsed = if (config.vpxDeadline == VpxDeadline.REALTIME || effectiveCodec == "libvpx") 8 else 5
                    args.add("-cpu-used")
                    args.add("${config.vpxCpuUsed.coerceIn(0, maxCpuUsed)}")
                    args.add("-row-mt")
                    args.add("1")
                }
                "libaom-av1" -> {
                    args.add("-cpu-used")
                    args.add("${config.av1CpuUsed.coerceIn(0, 8)}")
                    args.add("-row-mt")
                    args.add("1")
                    args.add("-strict")
                    args.add("experimental")
                }
                "mpeg4" -> {
                    args.add("-mbd")
                    args.add(config.mpeg4Mbd.ffmpegValue)
                }
            }

            // Pixel Format (-pix_fmt)
            val supportedPixFmts = VideoPixelFormat.supportedFor(activeCodecModel)
            val chosenPixFmt = if (config.videoPixelFormat in supportedPixFmts && config.videoPixelFormat != VideoPixelFormat.AUTO) {
                config.videoPixelFormat.ffmpegValue
            } else if (config.format in listOf(OutputFormat.MP4, OutputFormat.MOV, OutputFormat.MKV, OutputFormat.WEBM)) {
                "yuv420p"
            } else {
                ""
            }
            if (chosenPixFmt.isNotBlank()) {
                args.add("-pix_fmt")
                args.add(chosenPixFmt)
            }

            // Video Profile (-profile:v) — only when valid for active software encoder & pixel format
            if (!effectiveCodec.endsWith("_mediacodec")) {
                val effectivePixFmtEnum = VideoPixelFormat.entries.firstOrNull { it.ffmpegValue == chosenPixFmt }
                    ?: VideoPixelFormat.YUV420P
                val supportedProfiles = VideoProfile.supportedFor(activeCodecModel, effectivePixFmtEnum)
                if (config.videoProfile != VideoProfile.AUTO && config.videoProfile in supportedProfiles) {
                    args.add("-profile:v")
                    args.add(config.videoProfile.ffmpegValue)
                }
            }

            // Dynamic H.264 level for Force Resolution (matching Bot's get_h264_level, accounting for rotation)
            if (effectiveCodec == "libx264" && config.forceResolution != ForceResolutionPreset.OFF) {
                val isRotated90Or270 = config.videoRotation == VideoRotation.ROTATE_90_CW ||
                    config.videoRotation == VideoRotation.ROTATE_270_CCW
                val effW = if (isRotated90Or270) config.forceResolution.height else config.forceResolution.width
                val effH = if (isRotated90Or270) config.forceResolution.width else config.forceResolution.height
                val levelFps = if (config.frameRate > 0) config.frameRate.toDouble() else 30.0
                val rawLevel = computeH264Level(
                    outW = effW,
                    outH = effH,
                    outFps = levelFps
                )
                val safeLevel = if (rawLevel in listOf("1", "1.1", "1.2", "1.3", "2", "2.1", "2.2", "3", "3.1", "3.2", "4", "4.1")) {
                    "4.2"
                } else {
                    rawLevel
                }
                args.add("-level")
                args.add(safeLevel)
            }

            // Quality / CRF / Bitrate
            val supportsCrf = effectiveCodec in listOf("libx264", "libx265", "libvpx-vp9", "libaom-av1")
            if (supportsCrf) {
                if (config.useCustomCrf) {
                    args.add("-crf")
                    args.add("${config.customCrf}")
                    if (effectiveCodec == "libvpx-vp9" || effectiveCodec == "libaom-av1") {
                        args.add("-b:v")
                        args.add("0")
                    }
                } else if (config.isCompressionMode) {
                    args.add("-crf")
                    args.add("26")
                    if (effectiveCodec == "libvpx-vp9" || effectiveCodec == "libaom-av1") {
                        args.add("-b:v")
                        args.add("0")
                    }
                } else {
                    when (config.quality) {
                        QualityPreset.HIGH -> {
                            args.add("-crf")
                            args.add(if (effectiveCodec == "libaom-av1") "24" else "18")
                            if (effectiveCodec == "libvpx-vp9" || effectiveCodec == "libaom-av1") {
                                args.add("-b:v")
                                args.add("0")
                            }
                        }
                        QualityPreset.MEDIUM -> {
                            args.add("-crf")
                            args.add(if (effectiveCodec == "libaom-av1") "30" else "23")
                            if (effectiveCodec == "libvpx-vp9" || effectiveCodec == "libaom-av1") {
                                args.add("-b:v")
                                args.add("0")
                            }
                        }
                        QualityPreset.LOW -> {
                            args.add("-crf")
                            args.add(if (effectiveCodec == "libaom-av1") "36" else "28")
                            if (effectiveCodec == "libvpx-vp9" || effectiveCodec == "libaom-av1") {
                                args.add("-b:v")
                                args.add("0")
                            }
                        }
                        QualityPreset.CUSTOM -> {
                            if (config.customBitrateKbps > 0) {
                                args.add("-b:v")
                                args.add("${config.customBitrateKbps}k")
                            } else {
                                args.add("-crf")
                                args.add("${config.customCrf}")
                                if (effectiveCodec == "libvpx-vp9" || effectiveCodec == "libaom-av1") {
                                    args.add("-b:v")
                                    args.add("0")
                                }
                            }
                        }
                    }
                }
            } else {
                val targetBitrate = if (config.isCompressionMode) {
                    1500
                } else when (config.quality) {
                    QualityPreset.HIGH -> config.quality.defaultBitrateKbps
                    QualityPreset.MEDIUM -> config.quality.defaultBitrateKbps
                    QualityPreset.LOW -> config.quality.defaultBitrateKbps
                    QualityPreset.CUSTOM -> if (config.customBitrateKbps > 0) config.customBitrateKbps else 4000
                }
                args.add("-b:v")
                args.add("${targetBitrate}k")
            }

            // Video Filter Chain (Deinterlace, Rotation, Flip, Social Aspect Ratio / Force Resolution, Speed, Subtitle Burn-In)
            val videoFilters = mutableListOf<String>()

            // 0. Deinterlace (yadif)
            if (config.enableDeinterlace) {
                videoFilters.add("yadif=0:-1:0")
            }

            // 1. Social Media Aspect Ratio / Force Resolution OR Standard Resolution Scaling (FIRST, matching Video Converter Bot)
            val socialAspectFilter = buildSocialAspectFilter(config, inputMetadata)
            if (socialAspectFilter != null) {
                videoFilters.add(socialAspectFilter)
            } else if (config.resolution != VideoResolution.ORIGINAL) {
                val targetHeight = config.resolution.targetHeight
                videoFilters.add("scale=-2:$targetHeight:flags=lanczos,pad=ceil(iw/2)*2:ceil(ih/2)*2")
            } else if (
                effectiveCodec == "libx264" ||
                effectiveCodec == "libx265" ||
                effectiveCodec == "libaom-av1" ||
                effectiveCodec.endsWith("_mediacodec")
            ) {
                videoFilters.add("scale=trunc(iw/2)*2:trunc(ih/2)*2")
            }

            // 2. Rotation & Flip filters (AFTER scale/pad just like Video Converter Bot, so rotation rotates the framed video cleanly)
            var hasRotationOrFlip = false
            config.videoRotation.ffmpegFilter?.let { rotFilter ->
                videoFilters.add(rotFilter)
                hasRotationOrFlip = true
            }
            if (config.flipHorizontal) {
                videoFilters.add("hflip")
                hasRotationOrFlip = true
            }
            if (config.flipVertical) {
                videoFilters.add("vflip")
                hasRotationOrFlip = true
            }
            if (hasRotationOrFlip) {
                videoFilters.add("setsar=1")
            }

            // 3. Video Playback Speed (setpts)
            val spd = config.videoSpeed.coerceIn(0.25f, 4.0f)
            if (kotlin.math.abs(spd - 1.0f) > 0.01f) {
                val ptsFactor = 1.0f / spd
                videoFilters.add(String.format(Locale.US, "setpts=%.4f*PTS", ptsFactor))
            }

            // 4. Hardsub Burn-in
            if (isBurnSubtitles && !externalSubtitlePath.isNullOrBlank()) {
                val escapedSubPath = externalSubtitlePath
                    .replace("\\", "\\\\")
                    .replace(":", "\\:")
                    .replace("'", "\\'")
                videoFilters.add("subtitles='$escapedSubPath'")
            }

            if (videoFilters.isNotEmpty()) {
                args.add("-vf")
                args.add(videoFilters.joinToString(","))
            }

            // Reset container rotation tag when explicit pixel rotation filter is applied
            if (config.videoRotation != VideoRotation.ROTATE_0) {
                args.add("-metadata:s:v:0")
                args.add("rotate=0")
            }

            if (config.frameRate > 0) {
                args.add("-r")
                args.add("${config.frameRate}")
            }
        }

        // Audio Handling in Video Conversion
        val totalAudioStreams = mappedAudioIndices.size + (if (hasValidExternalAudio) 1 else 0)

        if (totalAudioStreams == 0) {
            args.add("-an")
        } else {
            val videoModeAudioFilters = buildAudioFilterChain(config, inputMetadata.durationMs).toMutableList()
            val mustReencodeAudio = videoModeAudioFilters.isNotEmpty()
            val requestedAudioCodec = if (config.audioCodec == AudioCodec.COPY && mustReencodeAudio) {
                AudioCodec.defaultCodecForFormat(config.format)
            } else {
                config.audioCodec
            }
            val resolvedCodec = resolveAudioCodecForFormat(config.format, requestedAudioCodec)
            val audioCodecName = resolvedCodec.ffmpegName
            args.add("-c:a")
            args.add(audioCodecName)
            if (audioCodecName != "copy" && !resolvedCodec.isLossless) {
                val audioBitrate = if (config.audioBitrateKbps > 0) config.audioBitrateKbps else 192
                args.add("-b:a")
                args.add("${audioBitrate}k")
            }
            if (config.audioSampleRateHz > 0 && audioCodecName != "copy") {
                args.add("-ar")
                args.add("${config.audioSampleRateHz}")
            }

            // Audio Channel Layout (Up to 7.1 Surround / 8ch in Video Conversion)
            if (audioCodecName != "copy") {
                val supportedLayouts = AudioChannelLayout.supportedFor(config.format, resolvedCodec)
                val activeLayout = if (config.audioChannelLayout in supportedLayouts) {
                    config.audioChannelLayout
                } else {
                    AudioChannelLayout.ORIGINAL
                }
                if (activeLayout != AudioChannelLayout.ORIGINAL && activeLayout.channelCount > 0) {
                    args.add("-ac")
                    args.add("${activeLayout.channelCount}")
                    if (activeLayout.ffmpegLayout.isNotBlank()) {
                        args.add("-channel_layout")
                        args.add(activeLayout.ffmpegLayout)
                    }
                } else if (resolvedCodec == AudioCodec.AAC || resolvedCodec == AudioCodec.AC3 || resolvedCodec == AudioCodec.OPUS) {
                    // Remap non-standard surround layouts like 5.1(side) to standard 5.1 so AAC/AC3/Opus encoders never fail
                    videoModeAudioFilters.add("aformat=channel_layouts=7.1|6.1|5.1|5.0|quad|2.1|stereo|mono")
                }
                if (resolvedCodec == AudioCodec.OPUS) {
                    args.add("-mapping_family")
                    args.add("1")
                }

                if (videoModeAudioFilters.isNotEmpty()) {
                    args.add("-af")
                    args.add(videoModeAudioFilters.joinToString(","))
                }
            }

            var audioStreamIdx = 0
            if (hasOriginalAudio) {
                for (origIdx in mappedAudioIndices) {
                    val sourceTrack = inputMetadata.audioTracks.firstOrNull { it.index == origIdx }
                    val lang = config.audioTrackConfig.getLanguageForTrack(origIdx)
                    if (lang != AudioLanguage.DEFAULT) {
                        args.add("-metadata:s:a:$audioStreamIdx")
                        args.add("language=${lang.code}")
                        val preservedTitle = sourceTrack?.title?.takeIf { it.isNotBlank() } ?: lang.displayName
                        args.add("-metadata:s:a:$audioStreamIdx")
                        args.add("title=$preservedTitle")
                    } else if (sourceTrack != null) {
                        if (sourceTrack.language.isNotBlank() && sourceTrack.language != "und") {
                            args.add("-metadata:s:a:$audioStreamIdx")
                            args.add("language=${sourceTrack.language}")
                        }
                        if (!sourceTrack.title.isNullOrBlank()) {
                            args.add("-metadata:s:a:$audioStreamIdx")
                            args.add("title=${sourceTrack.title}")
                        }
                    }
                    audioStreamIdx++
                }
            }
            if (hasValidExternalAudio) {
                val extLang = config.audioTrackConfig.externalAudioLanguage
                if (extLang != AudioLanguage.DEFAULT) {
                    args.add("-metadata:s:a:$audioStreamIdx")
                    args.add("language=${extLang.code}")
                    args.add("-metadata:s:a:$audioStreamIdx")
                    args.add("title=${extLang.displayName}")
                }
                args.add("-shortest")
            }
        }

        // Subtitle Handling
        val totalSubtitleStreams = mappedSubtitleIndices.size + (if (externalSubtitleInputIdx != -1) 1 else 0)
        if (totalSubtitleStreams == 0 || isBurnSubtitles) {
            args.add("-sn")
        } else {
            val subtitleCodec = when (config.format) {
                OutputFormat.MP4, OutputFormat.MOV -> "mov_text"
                OutputFormat.MKV -> "srt"
                OutputFormat.WEBM -> "webvtt"
                else -> "mov_text"
            }
            args.add("-c:s")
            args.add(subtitleCodec)

            var subStreamIdx = 0
            if (hasOriginalSubtitles) {
                for (origSubIdx in mappedSubtitleIndices) {
                    val lang = config.subtitleTrackConfig.getLanguageForSubtitle(origSubIdx)
                    if (lang != AudioLanguage.DEFAULT) {
                        args.add("-metadata:s:s:$subStreamIdx")
                        args.add("language=${lang.code}")
                        args.add("-metadata:s:s:$subStreamIdx")
                        args.add("title=${lang.displayName}")
                    }
                    subStreamIdx++
                }
            }
            if (externalSubtitleInputIdx != -1) {
                val extSubLang = config.subtitleTrackConfig.externalSubtitleLanguage
                if (extSubLang != AudioLanguage.DEFAULT) {
                    args.add("-metadata:s:s:$subStreamIdx")
                    args.add("language=${extSubLang.code}")
                    args.add("-metadata:s:s:$subStreamIdx")
                    args.add("title=${extSubLang.displayName}")
                }
            }
        }

        if (!config.preserveMetadata) {
            args.add("-map_metadata")
            args.add("-1")
        }
        appendAudioMetadataArgs(args, config)

        if (config.enableFaststart && (config.format == OutputFormat.MP4 || config.format == OutputFormat.MOV)) {
            args.add("-movflags")
            args.add("+faststart")
        }

        args.add(outputPath)
        return args
    }

    /**
     * Builds a fast, dedicated FFmpeg command to trim a video or audio segment first.
     * When useStreamCopy is true, performs lightning-fast lossless stream copy (-c copy).
     * When useStreamCopy is false, performs reliable frame-accurate intermediate transcode.
     */
    fun buildTrim(
        inputPath: String,
        outputPath: String,
        startMs: Long,
        endMs: Long,
        isAudio: Boolean,
        useStreamCopy: Boolean = true
    ): List<String> {
        val args = mutableListOf("-y")
        if (startMs > 0) {
            val startSeconds = startMs / 1000.0
            args.add("-ss")
            args.add(String.format(Locale.US, "%.3f", startSeconds))
        }
        args.add("-i")
        args.add(inputPath)
        if (endMs > startMs) {
            val durationSeconds = (endMs - startMs) / 1000.0
            args.add("-t")
            args.add(String.format(Locale.US, "%.3f", durationSeconds))
        }

        if (isAudio) {
            args.add("-map")
            args.add("0:a:0?")
            args.add("-vn")
            if (useStreamCopy) {
                args.add("-c:a")
                args.add("copy")
            } else {
                args.add("-c:a")
                args.add("pcm_s16le")
            }
        } else {
            if (useStreamCopy) {
                args.add("-map")
                args.add("0")
                args.add("-c")
                args.add("copy")
                args.add("-avoid_negative_ts")
                args.add("make_zero")
            } else {
                args.add("-map")
                args.add("0:v:0")
                args.add("-map")
                args.add("0:a?")
                args.add("-c:v")
                args.add("libx264")
                args.add("-preset")
                args.add("ultrafast")
                args.add("-crf")
                args.add("18")
                args.add("-c:a")
                args.add("aac")
            }
        }

        args.add(outputPath)
        return args
    }

    /**
     * Builds an FFmpeg command to merge multiple video or audio files seamlessly.
     */
    fun buildMerge(
        inputPaths: List<String>,
        outputPath: String,
        config: ConversionConfig
    ): List<String> {
        val args = mutableListOf("-y")
        inputPaths.forEach { path ->
            args.add("-i")
            args.add(path)
        }

        val count = inputPaths.size
        val isAudioMerge = config.format.isAudioOnly || config.isAudioExtraction || config.isAudioConverterMode

        if (isAudioMerge) {
            val filterParts = StringBuilder()
            for (i in 0 until count) {
                filterParts.append("[$i:a:0]")
            }
            filterParts.append("concat=n=$count:v=0:a=1[outa]")
            args.add("-filter_complex")
            args.add(filterParts.toString())
            args.add("-map")
            args.add("[outa]")
            args.add("-vn")

            val baseCodec = if (config.audioCodec == AudioCodec.COPY) {
                AudioCodec.defaultCodecForFormat(config.format)
            } else {
                config.audioCodec
            }
            val resolvedCodec = resolveAudioCodecForFormat(config.format, baseCodec)
            val encoderName = resolveAudioEncoderNameWithBitDepth(config.format, resolvedCodec, config.audioBitDepth)
            args.add("-c:a")
            args.add(encoderName)

            if (!resolvedCodec.isLossless) {
                val audioBitrate = if (config.audioBitrateKbps > 0) config.audioBitrateKbps else 192
                args.add("-b:a")
                args.add("${audioBitrate}k")
            }
            if (config.audioSampleRateHz > 0) {
                args.add("-ar")
                args.add("${config.audioSampleRateHz}")
            }
            if (config.audioChannelLayout != AudioChannelLayout.ORIGINAL && config.audioChannelLayout.channelCount > 0) {
                args.add("-ac")
                args.add("${config.audioChannelLayout.channelCount}")
            }
            appendAudioMetadataArgs(args, config)
            args.add(outputPath)
            return args
        } else {
            val socialDims = resolveTargetSocialDimensions(config)
            val targetW = socialDims?.first
                ?: if (config.resolution != VideoResolution.ORIGINAL && config.resolution.targetWidth > 0) {
                    config.resolution.targetWidth
                } else 1280
            val targetH = socialDims?.second
                ?: if (config.resolution != VideoResolution.ORIGINAL && config.resolution.targetHeight > 0) {
                    config.resolution.targetHeight
                } else 720
            val targetFps = if (config.frameRate > 0) config.frameRate else 30

            val filterBuilder = StringBuilder()
            for (i in 0 until count) {
                filterBuilder.append(
                    "[$i:v:0]scale=$targetW:$targetH:force_original_aspect_ratio=decrease:flags=lanczos," +
                        "pad=$targetW:$targetH:(ow-iw)/2:(oh-ih)/2,setsar=1,fps=$targetFps,format=yuv420p[v$i];"
                )
                filterBuilder.append(
                    "[$i:a:0]aformat=sample_fmts=fltp:sample_rates=44100:channel_layouts=stereo[a$i];"
                )
            }
            for (i in 0 until count) {
                filterBuilder.append("[v$i][a$i]")
            }
            filterBuilder.append("concat=n=$count:v=1:a=1[outv][outa]")

            args.add("-filter_complex")
            args.add(filterBuilder.toString())
            args.add("-map")
            args.add("[outv]")
            args.add("-map")
            args.add("[outa]")

            val effectiveCodec = sanitizeVideoCodec(
                config.format,
                if (config.videoCodec == VideoCodec.COPY) VideoCodec.H264 else config.videoCodec
            )
            args.add("-c:v")
            args.add(effectiveCodec)
            if (effectiveCodec == "libx264" || effectiveCodec == "libx265") {
                args.add("-preset")
                args.add("fast")
                val crf = when (config.quality) {
                    QualityPreset.HIGH -> 18
                    QualityPreset.MEDIUM -> 23
                    QualityPreset.LOW -> 28
                    QualityPreset.CUSTOM -> config.customCrf
                }
                args.add("-crf")
                args.add("$crf")
            } else {
                args.add("-b:v")
                args.add("${config.quality.defaultBitrateKbps}k")
            }

            val resolvedAudio = resolveAudioCodecForFormat(
                config.format,
                if (config.audioCodec == AudioCodec.COPY) AudioCodec.AAC else config.audioCodec
            )
            args.add("-c:a")
            args.add(resolvedAudio.ffmpegName)
            if (!resolvedAudio.isLossless) {
                args.add("-b:a")
                args.add("${if (config.audioBitrateKbps > 0) config.audioBitrateKbps else 192}k")
            }

            if (config.format == OutputFormat.MP4 || config.format == OutputFormat.MOV) {
                args.add("-movflags")
                args.add("+faststart")
            }

            args.add(outputPath)
            return args
        }
    }

    private fun buildAudioFilterChain(config: ConversionConfig, sourceDurationMs: Long): List<String> {
        val filters = mutableListOf<String>()
        val isAudioMode = config.isAudioExtraction || config.isAudioConverterMode || config.format.isAudioOnly
        val rawSpeed = if (!isAudioMode && kotlin.math.abs(config.videoSpeed - 1.0f) > 0.01f) {
            config.videoSpeed
        } else {
            config.audioSpeed
        }
        val spd = rawSpeed.coerceIn(0.25f, 4.0f)
        if (kotlin.math.abs(spd - 1.0f) > 0.01f) {
            when {
                spd < 0.5f -> {
                    val second = (spd / 0.5f).coerceIn(0.5f, 2.0f)
                    filters.add("atempo=0.5")
                    filters.add(String.format(Locale.US, "atempo=%.2f", second))
                }
                spd > 2.0f -> {
                    val second = (spd / 2.0f).coerceIn(0.5f, 2.0f)
                    filters.add("atempo=2.0")
                    filters.add(String.format(Locale.US, "atempo=%.2f", second))
                }
                else -> {
                    filters.add(String.format(Locale.US, "atempo=%.2f", spd))
                }
            }
        }

        if (config.audioVolumePercent != 100) {
            val volFactor = (config.audioVolumePercent.coerceIn(0, 400) / 100.0)
            filters.add(String.format(Locale.US, "volume=%.2f", volFactor))
        }

        if (config.normalizeAudio) {
            filters.add("loudnorm=I=-16:TP=-1.5:LRA=11")
        }

        if (config.audioFadeInMs > 0) {
            val fadeInSec = config.audioFadeInMs / 1000.0
            filters.add(String.format(Locale.US, "afade=t=in:st=0:d=%.2f", fadeInSec))
        }
        if (config.audioFadeOutMs > 0) {
            val effectiveDurMs = if (config.trimConfig.isEnabled && config.trimConfig.endMs > config.trimConfig.startMs) {
                config.trimConfig.endMs - config.trimConfig.startMs
            } else {
                sourceDurationMs
            }
            if (effectiveDurMs > config.audioFadeOutMs) {
                val startSec = (effectiveDurMs - config.audioFadeOutMs) / 1000.0
                val fadeOutSec = config.audioFadeOutMs / 1000.0
                filters.add(String.format(Locale.US, "afade=t=out:st=%.2f:d=%.2f", startSec, fadeOutSec))
            }
        }

        return filters
    }

    private fun resolveAudioEncoderNameWithBitDepth(
        format: OutputFormat,
        codec: AudioCodec,
        bitDepth: AudioBitDepth
    ): String {
        if (format == OutputFormat.WAV || codec == AudioCodec.WAV_PCM) {
            return when (bitDepth) {
                AudioBitDepth.BIT_24 -> "pcm_s24le"
                AudioBitDepth.BIT_32 -> "pcm_s32le"
                AudioBitDepth.BIT_32_FLOAT -> "pcm_f32le"
                else -> "pcm_s16le"
            }
        }
        if (format == OutputFormat.AIFF || codec == AudioCodec.AIFF_PCM) {
            return when (bitDepth) {
                AudioBitDepth.BIT_24 -> "pcm_s24be"
                AudioBitDepth.BIT_32 -> "pcm_s32be"
                else -> "pcm_s16be"
            }
        }
        return codec.ffmpegName
    }

    private fun resolveSampleFmtForBitDepth(codec: AudioCodec, bitDepth: AudioBitDepth): String? {
        if (bitDepth == AudioBitDepth.AUTO) return null
        return when (codec) {
            AudioCodec.FLAC -> when (bitDepth) {
                AudioBitDepth.BIT_16 -> "s16"
                AudioBitDepth.BIT_24, AudioBitDepth.BIT_32 -> "s32"
                else -> null
            }
            AudioCodec.ALAC -> when (bitDepth) {
                AudioBitDepth.BIT_16 -> "s16p"
                AudioBitDepth.BIT_24, AudioBitDepth.BIT_32 -> "s32p"
                else -> null
            }
            else -> null
        }
    }

    private fun appendAudioMetadataArgs(args: MutableList<String>, config: ConversionConfig) {
        val meta = config.audioMetadata
        fun addTag(key: String, value: String) {
            if (value.isNotBlank()) {
                args.add("-metadata")
                args.add("$key=${value.trim()}")
            }
        }
        addTag("title", meta.title)
        addTag("artist", meta.artist)
        addTag("album", meta.album)
        addTag("album_artist", meta.albumArtist)
        addTag("date", meta.year)
        addTag("track", meta.trackNumber)
        addTag("disc", meta.discNumber)
        addTag("genre", meta.genre)
        addTag("comment", meta.comment)
        addTag("composer", meta.composer)
        addTag("copyright", meta.copyright)
        addTag("publisher", meta.publisher)
        addTag("TBPM", meta.bpm)
        addTag("TSRC", meta.isrc)
        addTag("lyrics", meta.lyrics)
    }

    private fun sanitizeVideoCodec(format: OutputFormat, codec: VideoCodec): String {
        val raw = when (codec.ffmpegName) {
            "libsvtav1" -> "libaom-av1"
            else -> codec.ffmpegName
        }
        return when (format) {
            OutputFormat.WEBM -> {
                if (raw == "libvpx" || raw == "libvpx-vp9" || raw == "libaom-av1") raw else "libvpx-vp9"
            }
            OutputFormat.AVI -> {
                if (raw == "mpeg4" || raw == "libx264" || raw == "copy") raw else "mpeg4"
            }
            OutputFormat.MOV -> {
                if (raw == "libvpx" || raw == "libvpx-vp9" || raw == "libaom-av1") "libx264" else raw
            }
            OutputFormat.MP4 -> {
                if (raw == "libvpx" || raw == "libvpx-vp9") "libx264" else raw
            }
            else -> raw
        }
    }

    fun resolveAudioCodecForFormat(format: OutputFormat, codec: AudioCodec): AudioCodec {
        if (codec == AudioCodec.COPY) {
            return AudioCodec.COPY
        }
        val supported = AudioCodec.supportedCodecsForFormat(format, includeCopy = false)
        return if (codec in supported) codec else supported.firstOrNull() ?: AudioCodec.AAC
    }

    fun toCommandString(args: List<String>): String {
        return args.joinToString(" ") { token ->
            if (token.contains(" ") || token.contains("\"")) {
                "\"${token.replace("\"", "\\\"")}\""
            } else {
                token
            }
        }
    }
}
