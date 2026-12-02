package com.videoconverter.data.model

enum class OutputFormat(
    val extension: String,
    val displayName: String,
    val mimeType: String,
    val isAudioOnly: Boolean = false,
    val badgeLabel: String = "Universal",
    val description: String = ""
) {
    MP4("mp4", "MP4", "video/mp4", isAudioOnly = false, badgeLabel = "Universal", description = "Best compatibility across all devices"),
    MKV("mkv", "MKV", "video/x-matroska", isAudioOnly = false, badgeLabel = "Multi-Track", description = "Supports all codecs, audio & subtitle tracks"),
    MOV("mov", "MOV", "video/quicktime", isAudioOnly = false, badgeLabel = "Apple Pro", description = "QuickTime container for high-grade editing"),
    WEBM("webm", "WebM", "video/webm", isAudioOnly = false, badgeLabel = "Web HD", description = "Optimized for modern web streaming (VP9/AV1/Opus)"),
    AVI("avi", "AVI", "video/x-msvideo", isAudioOnly = false, badgeLabel = "Legacy", description = "Classic Windows & hardware player format"),

    MP3("mp3", "MP3", "audio/mpeg", isAudioOnly = true, badgeLabel = "Universal", description = "Universal audio player compatibility"),
    M4A("m4a", "M4A", "audio/mp4", isAudioOnly = true, badgeLabel = "AAC / ALAC", description = "Apple & Android high-efficiency container"),
    AAC("aac", "AAC", "audio/aac", isAudioOnly = true, badgeLabel = "Surround", description = "Advanced Audio Coding up to 7.1 channels"),
    FLAC("flac", "FLAC", "audio/flac", isAudioOnly = true, badgeLabel = "Lossless 7.1", description = "Bit-perfect studio lossless up to 24-bit / 7.1ch"),
    WAV("wav", "WAV", "audio/wav", isAudioOnly = true, badgeLabel = "Uncompressed", description = "Studio PCM master up to 32-bit float / 7.1ch"),
    OPUS("opus", "Opus", "audio/opus", isAudioOnly = true, badgeLabel = "Ultra-Clear", description = "Next-gen codec with up to 7.1 surround"),
    OGG("ogg", "OGG", "audio/ogg", isAudioOnly = true, badgeLabel = "Open Studio", description = "Vorbis / Opus / FLAC open container"),
    AC3("ac3", "AC3", "audio/ac3", isAudioOnly = true, badgeLabel = "Dolby 5.1", description = "Dolby Digital cinema surround up to 5.1ch"),
    EAC3("eac3", "E-AC3", "audio/eac3", isAudioOnly = true, badgeLabel = "Dolby+ 7.1", description = "Dolby Digital Plus home theater up to 7.1ch"),
    AIFF("aiff", "AIFF", "audio/x-aiff", isAudioOnly = true, badgeLabel = "Apple PCM", description = "Uncompressed studio master audio"),
    WMA("wma", "WMA", "audio/x-ms-wma", isAudioOnly = true, badgeLabel = "Windows", description = "Windows Media Audio stereo format");

    companion object {
        val videoFormats: List<OutputFormat>
            get() = listOf(MP4, MKV, MOV, WEBM, AVI)

        val audioFormats: List<OutputFormat>
            get() = listOf(MP3, M4A, AAC, FLAC, WAV, OPUS, OGG, AC3, EAC3, AIFF, WMA)
    }
}

enum class VideoResolution(val label: String, val targetHeight: Int, val targetWidth: Int, val badge: String = "") {
    ORIGINAL("Original", -1, -1, "Source"),
    R_2160P("2160p (4K UHD)", 2160, 3840, "4K"),
    R_1440P("1440p (2K QHD)", 1440, 2560, "2K"),
    R_1080P("1080p (Full HD)", 1080, 1920, "FHD"),
    R_720P("720p (HD)", 720, 1280, "HD"),
    R_480P("480p (SD)", 480, 854, "SD"),
    R_360P("360p (Compact)", 360, 640, "LD")
}

enum class VideoFps(val label: String, val fps: Int, val description: String) {
    ORIGINAL("Original", 0, "Keep original frame rate (Same as source)"),
    FPS_60("60 FPS", 60, "Ultra smooth motion (Gaming & Sports)"),
    FPS_50("50 FPS", 50, "PAL high frame rate standard"),
    FPS_30("30 FPS", 30, "Standard video frame rate (NTSC / Web)"),
    FPS_25("25 FPS", 25, "European broadcast standard (PAL)"),
    FPS_24("24 FPS (Cinematic)", 24, "Classic cinematic movie look"),
    FPS_15("15 FPS", 15, "Low frame rate (Smaller file size)");

    companion object {
        fun fromFps(fps: Int): VideoFps {
            return entries.firstOrNull { it.fps == fps } ?: ORIGINAL
        }
    }
}

enum class VideoCodec(
    val ffmpegName: String,
    val displayName: String,
    val hwEncoder: String? = null,
    val badge: String = ""
) {
    H264("libx264", "H.264 / AVC (Recommended)", "h264_mediacodec", "Universal"),
    H265("libx265", "H.265 / HEVC (High Efficiency)", "hevc_mediacodec", "50% Smaller"),
    AV1("libaom-av1", "AV1 (AOM / VideoLAN dav1d)", "av1_mediacodec", "Next-Gen AV1"),
    VP9("libvpx-vp9", "VP9 (WebM 4K HDR)", null, "Web UHD"),
    VP8("libvpx", "VP8 (WebM Standard)", null, "Web"),
    MPEG4("mpeg4", "MPEG-4 Part 2", null, "Legacy"),
    COPY("copy", "Stream Copy (No Re-encoding)", null, "Instant");

    companion object {
        fun supportedForFormat(format: OutputFormat): List<VideoCodec> {
            return when (format) {
                OutputFormat.WEBM -> listOf(VP9, AV1, VP8, COPY)
                OutputFormat.AVI -> listOf(MPEG4, H264, COPY)
                OutputFormat.MP4 -> listOf(H264, H265, AV1, MPEG4, COPY)
                OutputFormat.MOV -> listOf(H264, H265, MPEG4, COPY)
                OutputFormat.MKV -> listOf(H264, H265, AV1, VP9, VP8, MPEG4, COPY)
                else -> listOf(H264, H265, COPY)
            }
        }
    }
}

enum class VideoRotation(
    val degrees: Int,
    val displayName: String,
    val shortLabel: String,
    val ffmpegFilter: String?,
    val description: String
) {
    ROTATE_0(0, "0° (Original Orientation)", "0° Original", null, "Keep original video orientation"),
    ROTATE_90_CW(90, "90° Clockwise (Right)", "90° CW", "transpose=1", "Rotate video 90° clockwise"),
    ROTATE_180(180, "180° Upside Down", "180°", "hflip,vflip", "Rotate video 180° upside down"),
    ROTATE_270_CCW(270, "270° Counter-Clockwise (Left)", "270° CCW", "transpose=2", "Rotate video 90° counter-clockwise")
}

enum class X264Preset(
    val ffmpegValue: String,
    val displayName: String,
    val shortLabel: String,
    val description: String
) {
    ULTRAFAST("ultrafast", "Ultrafast", "Ultrafast", "Maximum encoding speed, larger file size"),
    SUPERFAST("superfast", "Superfast", "Superfast", "Very fast encoding with low CPU load"),
    VERYFAST("veryfast", "Veryfast", "Veryfast", "Fast encoding with good visual quality"),
    FASTER("faster", "Faster", "Faster", "Above-average speed with solid compression"),
    FAST("fast", "Fast", "Fast", "Great balance of speed and compression"),
    MEDIUM("medium", "Medium (Default)", "Medium", "Standard x264/x265 balanced preset"),
    SLOW("slow", "Slow (Better Compression)", "Slow", "Higher compression efficiency, smaller file"),
    SLOWER("slower", "Slower (Archival)", "Slower", "Deep motion search for archival quality"),
    VERYSLOW("veryslow", "Veryslow (Max Efficiency)", "Veryslow", "Maximum compression efficiency, slowest speed");

    companion object {
        fun fromValue(value: String): X264Preset {
            return entries.firstOrNull { it.ffmpegValue.equals(value, ignoreCase = true) } ?: MEDIUM
        }
    }
}

enum class VideoTune(
    val ffmpegValue: String,
    val displayName: String,
    val description: String
) {
    NONE("", "None (Default)", "Standard psychovisual optimization"),
    FILM("film", "Film (Live Action)", "Preserves fine detail in high-bitrate cinema"),
    ANIMATION("animation", "Animation / 2D", "Optimizes flat areas & sharp cel edges"),
    GRAIN("grain", "Film Grain", "Preserves natural sensor/film grain texture"),
    STILLIMAGE("stillimage", "Slideshow / Still Image", "Maximizes quality for static frames"),
    FASTDECODE("fastdecode", "Fast Decode", "Disables heavy filters for older playback devices"),
    ZEROLATENCY("zerolatency", "Zero Latency", "Eliminates lookahead buffering for instant streaming");

    companion object {
        fun supportedFor(codec: VideoCodec): List<VideoTune> {
            return when (codec) {
                VideoCodec.H264 -> entries.toList()
                VideoCodec.H265 -> listOf(NONE, ANIMATION, GRAIN, FASTDECODE, ZEROLATENCY)
                else -> emptyList()
            }
        }
    }
}

enum class VpxDeadline(
    val ffmpegValue: String,
    val displayName: String,
    val shortLabel: String,
    val description: String
) {
    GOOD("good", "Good Quality (Recommended)", "Good", "Best balance of VP8/VP9 visual quality and speed"),
    BEST("best", "Best Quality (Mastering)", "Best", "Maximum compression quality (very slow)"),
    REALTIME("realtime", "Realtime (Fastest)", "Realtime", "Ultra-fast encoding for quick exports")
}

enum class Mpeg4Mbd(
    val ffmpegValue: String,
    val displayName: String,
    val shortLabel: String,
    val description: String
) {
    SIMPLE("simple", "Simple (Fastest)", "Simple", "Fast macroblock mode comparison"),
    BITS("bits", "Fewest Bits (Balanced)", "Bits", "Selects macroblock mode using fewest bits"),
    RD("rd", "Rate Distortion Optimal (Best)", "Rate-Distortion", "Highest quality MPEG-4 macroblock decision")
}

enum class VideoPixelFormat(
    val ffmpegValue: String,
    val displayName: String,
    val shortLabel: String,
    val bitDepth: Int,
    val chromaSubsampling: String,
    val description: String
) {
    AUTO("", "Auto (Standard 8-bit 4:2:0)", "Auto (8-bit)", 8, "4:2:0", "Automatically selects universal 8-bit 4:2:0 format"),
    YUV420P("yuv420p", "8-bit 4:2:0 (Universal Standard)", "8-bit 4:2:0", 8, "4:2:0", "Universal compatibility across all players & browsers"),
    YUV420P10LE("yuv420p10le", "10-bit 4:2:0 (HDR / Hi10P)", "10-bit HDR", 10, "4:2:0", "10-bit color depth eliminates banding in gradients"),
    YUV422P("yuv422p", "8-bit 4:2:2 (Pro Broadcast)", "8-bit 4:2:2", 8, "4:2:2", "Double horizontal chroma resolution for pro editing"),
    YUV444P("yuv444p", "8-bit 4:4:4 (Full Chroma Studio)", "8-bit 4:4:4", 8, "4:4:4", "Uncompressed chroma subsampling for crisp text/graphics"),
    NV12("nv12", "8-bit 4:2:0 (Hardware Planar)", "8-bit HW", 8, "4:2:0", "Native Android MediaCodec hardware buffer layout");

    companion object {
        fun supportedFor(codec: VideoCodec): List<VideoPixelFormat> {
            return when (codec) {
                VideoCodec.H264, VideoCodec.H265, VideoCodec.VP9 ->
                    listOf(AUTO, YUV420P, YUV420P10LE, YUV422P, YUV444P, NV12)
                VideoCodec.AV1 ->
                    listOf(AUTO, YUV420P, YUV420P10LE, YUV422P, YUV444P)
                VideoCodec.VP8, VideoCodec.MPEG4 ->
                    listOf(AUTO, YUV420P)
                VideoCodec.COPY -> emptyList()
            }
        }
    }
}

enum class VideoProfile(
    val ffmpegValue: String,
    val displayName: String,
    val shortLabel: String,
    val description: String
) {
    AUTO("", "Auto (Encoder Default)", "Auto", "Automatically matches pixel format and resolution"),

    // H.264 / AVC profiles
    H264_BASELINE("baseline", "Baseline Profile", "Baseline", "Legacy mobile & hardware decoder compatibility (8-bit 4:2:0)"),
    H264_MAIN("main", "Main Profile", "Main", "Standard broadcast & streaming television profile (8-bit 4:2:0)"),
    H264_HIGH("high", "High Profile (Recommended)", "High", "Modern HD/4K Blu-ray & web streaming standard (8-bit 4:2:0)"),
    H264_HIGH10("high10", "High 10 Profile (10-bit)", "High 10", "10-bit color precision for smooth gradients"),
    H264_HIGH422("high422", "High 4:2:2 Profile", "High 4:2:2", "Professional 4:2:2 chroma subsampling profile"),
    H264_HIGH444("high444", "High 4:4:4 Predictive", "High 4:4:4", "Full 4:4:4 chroma & lossless capable profile"),

    // H.265 / HEVC profiles
    HEVC_MAIN("main", "Main Profile (8-bit)", "Main (8-bit)", "Standard 8-bit 4:2:0 HEVC hardware profile"),
    HEVC_MAIN10("main10", "Main 10 Profile (10-bit HDR)", "Main 10", "10-bit UHD / HDR10 color precision profile"),
    HEVC_MAIN444("main444-8", "Main 4:4:4 (8-bit)", "Main 4:4:4", "Full chroma 4:4:4 HEVC encoding profile"),

    // VP9 profiles
    VP9_PROFILE_0("0", "Profile 0 (8-bit 4:2:0)", "Profile 0", "Standard 8-bit 4:2:0 WebM hardware profile"),
    VP9_PROFILE_1("1", "Profile 1 (8-bit 4:2:2 / 4:4:4)", "Profile 1", "8-bit high chroma subsampling profile"),
    VP9_PROFILE_2("2", "Profile 2 (10-bit 4:2:0 HDR)", "Profile 2", "10-bit YouTube 4K HDR VP9 profile"),
    VP9_PROFILE_3("3", "Profile 3 (10-bit 4:2:2 / 4:4:4)", "Profile 3", "10-bit studio chroma VP9 profile"),

    // VP8 bitstream versions (0..3)
    VP8_PROFILE_0("0", "Profile 0 (Full Reconstruction)", "Profile 0", "Highest quality reconstruction filter"),
    VP8_PROFILE_1("1", "Profile 1 (Simple Loop Filter)", "Profile 1", "Faster decoding on mobile devices"),
    VP8_PROFILE_2("2", "Profile 2 (Light Loop Filter)", "Profile 2", "Low-complexity decoding"),
    VP8_PROFILE_3("3", "Profile 3 (Ultra-Fast Decode)", "Profile 3", "Minimal loop filtering for oldest hardware"),

    // AV1 profiles
    AV1_MAIN("0", "Main Profile (8/10-bit 4:2:0)", "Main (0)", "Universal AV1 hardware & browser profile"),
    AV1_HIGH("1", "High Profile (4:4:4 Chroma)", "High (1)", "Full 4:4:4 chroma AV1 profile"),
    AV1_PRO("2", "Professional Profile (4:2:2)", "Pro (2)", "Studio 4:2:2 chroma AV1 profile"),

    // MPEG-4 Part 2 profiles
    MPEG4_SIMPLE("0", "Simple Profile (SP)", "Simple", "Universal legacy hardware player compatibility"),
    MPEG4_ASP("15", "Advanced Simple Profile (ASP)", "ASP", "Supports B-frames & quarter-pixel motion compensation");

    companion object {
        fun supportedFor(codec: VideoCodec, pixFmt: VideoPixelFormat): List<VideoProfile> {
            return when (codec) {
                VideoCodec.H264 -> when (pixFmt) {
                    VideoPixelFormat.YUV420P10LE -> listOf(AUTO, H264_HIGH10, H264_HIGH422, H264_HIGH444)
                    VideoPixelFormat.YUV422P -> listOf(AUTO, H264_HIGH422, H264_HIGH444)
                    VideoPixelFormat.YUV444P -> listOf(AUTO, H264_HIGH444)
                    else -> listOf(AUTO, H264_HIGH, H264_MAIN, H264_BASELINE, H264_HIGH10, H264_HIGH422, H264_HIGH444)
                }
                VideoCodec.H265 -> when (pixFmt) {
                    VideoPixelFormat.YUV420P10LE -> listOf(AUTO, HEVC_MAIN10)
                    VideoPixelFormat.YUV444P, VideoPixelFormat.YUV422P -> listOf(AUTO, HEVC_MAIN444)
                    else -> listOf(AUTO, HEVC_MAIN, HEVC_MAIN10)
                }
                VideoCodec.VP9 -> when (pixFmt) {
                    VideoPixelFormat.YUV420P10LE -> listOf(AUTO, VP9_PROFILE_2, VP9_PROFILE_3)
                    VideoPixelFormat.YUV422P, VideoPixelFormat.YUV444P -> listOf(AUTO, VP9_PROFILE_1, VP9_PROFILE_3)
                    else -> listOf(AUTO, VP9_PROFILE_0, VP9_PROFILE_2)
                }
                VideoCodec.VP8 -> listOf(AUTO, VP8_PROFILE_0, VP8_PROFILE_1, VP8_PROFILE_2, VP8_PROFILE_3)
                VideoCodec.AV1 -> when (pixFmt) {
                    VideoPixelFormat.YUV444P -> listOf(AUTO, AV1_HIGH)
                    VideoPixelFormat.YUV422P -> listOf(AUTO, AV1_PRO)
                    else -> listOf(AUTO, AV1_MAIN)
                }
                VideoCodec.MPEG4 -> listOf(AUTO, MPEG4_ASP, MPEG4_SIMPLE)
                VideoCodec.COPY -> emptyList()
            }
        }
    }
}

enum class QualityPreset(val label: String, val defaultBitrateKbps: Int, val crf: Int) {
    HIGH("High (8 Mbps)", 8000, 18),
    MEDIUM("Medium (4 Mbps)", 4000, 23),
    LOW("Low (2 Mbps)", 2000, 28),
    CUSTOM("Custom Bitrate", 4000, 23)
}

enum class AudioCodec(
    val ffmpegName: String,
    val displayName: String,
    val isLossless: Boolean = false,
    val maxChannels: Int = 2,
    val supportsVbr: Boolean = false,
    val supportsBitDepth: Boolean = false,
    val badge: String = ""
) {
    COPY("copy", "Copy Original Stream", isLossless = true, maxChannels = 8, supportsVbr = false, supportsBitDepth = false, badge = "Direct Copy"),
    AAC("aac", "AAC-LC (Advanced Audio)", isLossless = false, maxChannels = 8, supportsVbr = true, supportsBitDepth = false, badge = "Up to 7.1ch"),
    MP3("libmp3lame", "MP3 (LAME Studio)", isLossless = false, maxChannels = 2, supportsVbr = true, supportsBitDepth = false, badge = "Stereo"),
    OPUS("libopus", "Opus (Hi-Fi Low Latency)", isLossless = false, maxChannels = 8, supportsVbr = true, supportsBitDepth = false, badge = "Up to 7.1ch"),
    FLAC("flac", "FLAC (Lossless Master)", isLossless = true, maxChannels = 8, supportsVbr = false, supportsBitDepth = true, badge = "Lossless 7.1"),
    WAV_PCM("pcm_s16le", "PCM Uncompressed (WAV)", isLossless = true, maxChannels = 8, supportsVbr = false, supportsBitDepth = true, badge = "Uncompressed 7.1"),
    AIFF_PCM("pcm_s16be", "PCM Big-Endian (AIFF)", isLossless = true, maxChannels = 8, supportsVbr = false, supportsBitDepth = true, badge = "Master 7.1"),
    VORBIS("libvorbis", "Ogg Vorbis", isLossless = false, maxChannels = 8, supportsVbr = true, supportsBitDepth = false, badge = "Up to 7.1ch"),
    AC3("ac3", "AC-3 (Dolby Digital)", isLossless = false, maxChannels = 6, supportsVbr = false, supportsBitDepth = false, badge = "Up to 5.1ch"),
    EAC3("eac3", "E-AC-3 (Dolby Digital Plus)", isLossless = false, maxChannels = 8, supportsVbr = false, supportsBitDepth = false, badge = "Up to 7.1ch"),
    ALAC("alac", "ALAC (Apple Lossless)", isLossless = true, maxChannels = 8, supportsVbr = false, supportsBitDepth = true, badge = "Apple Lossless"),
    WMA("wmav2", "WMA v2 (Windows Audio)", isLossless = false, maxChannels = 2, supportsVbr = false, supportsBitDepth = false, badge = "Stereo");

    companion object {
        fun supportedCodecsForFormat(format: OutputFormat, includeCopy: Boolean = true): List<AudioCodec> {
            val base = when (format) {
                OutputFormat.MP3 -> listOf(MP3)
                OutputFormat.AAC -> listOf(AAC)
                OutputFormat.M4A -> listOf(AAC, ALAC, AC3, EAC3)
                OutputFormat.OPUS -> listOf(OPUS)
                OutputFormat.FLAC -> listOf(FLAC)
                OutputFormat.WAV -> listOf(WAV_PCM)
                OutputFormat.AIFF -> listOf(AIFF_PCM)
                OutputFormat.OGG -> listOf(VORBIS, OPUS, FLAC)
                OutputFormat.AC3 -> listOf(AC3)
                OutputFormat.EAC3 -> listOf(EAC3, AC3)
                OutputFormat.WMA -> listOf(WMA)
                OutputFormat.WEBM -> listOf(OPUS, VORBIS)
                OutputFormat.AVI -> listOf(MP3, AC3, WAV_PCM, WMA)
                OutputFormat.MP4, OutputFormat.MOV -> listOf(AAC, MP3, AC3, EAC3, ALAC, FLAC)
                OutputFormat.MKV -> listOf(AAC, OPUS, FLAC, VORBIS, AC3, EAC3, MP3, WAV_PCM, ALAC)
            }
            return if (includeCopy) base + COPY else base
        }

        fun defaultCodecForFormat(format: OutputFormat): AudioCodec {
            return supportedCodecsForFormat(format, includeCopy = false).firstOrNull() ?: AAC
        }
    }
}

enum class AudioBitrateMode(val displayName: String, val shortLabel: String, val description: String) {
    CBR("Constant Bitrate (CBR)", "CBR", "Fixed bitrate throughout the track for predictable file size & broadcast compatibility"),
    VBR("Variable Bitrate (VBR)", "VBR", "Dynamically allocates higher bitrate to complex passages for optimal quality-to-size ratio")
}

enum class AudioBitDepth(
    val displayName: String,
    val shortLabel: String,
    val bits: Int,
    val description: String
) {
    AUTO("Auto (Format Default)", "Auto", 0, "Automatically match source or standard bit depth"),
    BIT_16("16-Bit Integer (CD Standard)", "16-bit", 16, "Standard 96 dB dynamic range for universal playback"),
    BIT_24("24-Bit Integer (Studio Hi-Res)", "24-bit", 24, "144 dB studio mastering dynamic range"),
    BIT_32("32-Bit Integer (Extreme Archive)", "32-bit Int", 32, "Maximum integer precision for archival audio"),
    BIT_32_FLOAT("32-Bit Float (Mastering IEEE)", "32-bit Float", 32, "Headroom-free floating point studio bus format");

    companion object {
        fun supportedFor(format: OutputFormat, codec: AudioCodec): List<AudioBitDepth> {
            if (!codec.supportsBitDepth || codec == AudioCodec.COPY) return emptyList()
            return when {
                format == OutputFormat.WAV || codec == AudioCodec.WAV_PCM ->
                    listOf(AUTO, BIT_16, BIT_24, BIT_32, BIT_32_FLOAT)
                format == OutputFormat.AIFF || codec == AudioCodec.AIFF_PCM ->
                    listOf(AUTO, BIT_16, BIT_24, BIT_32)
                format == OutputFormat.FLAC || codec == AudioCodec.FLAC ->
                    listOf(AUTO, BIT_16, BIT_24)
                codec == AudioCodec.ALAC ->
                    listOf(AUTO, BIT_16, BIT_24)
                else -> emptyList()
            }
        }
    }
}

enum class AudioChannelLayout(
    val displayName: String,
    val shortLabel: String,
    val channelCount: Int,
    val ffmpegLayout: String,
    val description: String
) {
    ORIGINAL("Original Channels", "Original", 0, "", "Keep original source channel configuration"),
    MONO_1_0("Mono (1.0)", "1.0 Mono", 1, "mono", "Single center channel (1ch)"),
    STEREO_2_0("Stereo (2.0)", "2.0 Stereo", 2, "stereo", "Standard Left + Right stereo (2ch)"),
    SURROUND_2_1("2.1 Surround (3ch)", "2.1 (3ch)", 3, "2.1", "Left, Right + Subwoofer LFE (3ch)"),
    QUAD_4_0("4.0 Quadraphonic (4ch)", "4.0 Quad", 4, "quad", "Front L/R + Rear L/R surround (4ch)"),
    SURROUND_5_0("5.0 Surround (5ch)", "5.0 (5ch)", 5, "5.0", "Front L/C/R + Surround L/R (5ch)"),
    SURROUND_5_1("5.1 Surround (6ch)", "5.1 (6ch)", 6, "5.1", "Home Theater 5.1 Surround + LFE (6ch)"),
    SURROUND_6_1("6.1 Surround (7ch)", "6.1 (7ch)", 7, "6.1", "Discrete 6.1 Surround + Back Center (7ch)"),
    SURROUND_7_1("7.1 Surround (8ch)", "7.1 (8ch)", 8, "7.1", "Full 8-Channel Studio Cinema Surround (8ch)");

    companion object {
        fun supportedFor(format: OutputFormat, codec: AudioCodec): List<AudioChannelLayout> {
            if (codec == AudioCodec.COPY) return listOf(ORIGINAL)
            val maxCh = when (format) {
                OutputFormat.MP3, OutputFormat.WMA -> 2
                OutputFormat.AC3 -> minOf(codec.maxChannels, 6)
                else -> codec.maxChannels
            }
            return entries.filter { it.channelCount <= maxCh }
        }
    }
}

enum class AudioSampleRate(val hz: Int, val label: String, val badge: String) {
    ORIGINAL(0, "Original", "Source"),
    HZ_8000(8000, "8,000 Hz", "Voice"),
    HZ_11025(11025, "11,025 Hz", "AM"),
    HZ_16000(16000, "16,000 Hz", "Wideband"),
    HZ_22050(22050, "22,050 Hz", "FM"),
    HZ_32000(32000, "32,000 Hz", "Broadcast"),
    HZ_44100(44100, "44,100 Hz", "CD Standard"),
    HZ_48000(48000, "48,000 Hz", "DVD / Studio"),
    HZ_88200(88200, "88,200 Hz", "2x CD Hi-Res"),
    HZ_96000(96000, "96,000 Hz", "Hi-Res Master"),
    HZ_176400(176400, "176,400 Hz", "4x CD"),
    HZ_192000(192000, "192,000 Hz", "Ultra Hi-Res");

    companion object {
        fun supportedFor(format: OutputFormat, codec: AudioCodec): List<AudioSampleRate> {
            if (codec == AudioCodec.COPY) return listOf(ORIGINAL)
            return when (codec) {
                AudioCodec.OPUS -> listOf(ORIGINAL, HZ_8000, HZ_16000, HZ_22050, HZ_48000)
                AudioCodec.MP3 -> listOf(ORIGINAL, HZ_8000, HZ_11025, HZ_16000, HZ_22050, HZ_32000, HZ_44100, HZ_48000)
                AudioCodec.AC3, AudioCodec.EAC3 -> listOf(ORIGINAL, HZ_32000, HZ_44100, HZ_48000)
                AudioCodec.WMA -> listOf(ORIGINAL, HZ_22050, HZ_32000, HZ_44100, HZ_48000)
                else -> entries.toList()
            }
        }
    }
}

data class AudioMetadataConfig(
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val albumArtist: String = "",
    val year: String = "",
    val trackNumber: String = "",
    val discNumber: String = "",
    val genre: String = "",
    val comment: String = "",
    val composer: String = "",
    val copyright: String = "",
    val publisher: String = "",
    val bpm: String = "",
    val isrc: String = "",
    val lyrics: String = "",
    val artworkUri: String? = null,
    val artworkPath: String? = null
) {
    val hasAnyMetadata: Boolean
        get() = title.isNotBlank() || artist.isNotBlank() || album.isNotBlank() ||
            albumArtist.isNotBlank() || year.isNotBlank() || trackNumber.isNotBlank() ||
            discNumber.isNotBlank() || genre.isNotBlank() || comment.isNotBlank() ||
            composer.isNotBlank() || copyright.isNotBlank() || publisher.isNotBlank() ||
            bpm.isNotBlank() || isrc.isNotBlank() || lyrics.isNotBlank() ||
            !artworkUri.isNullOrBlank() || !artworkPath.isNullOrBlank()
}

data class MergeInputClip(
    val id: String,
    val uri: String,
    val path: String,
    val displayName: String,
    val durationMs: Long,
    val sizeBytes: Long,
    val width: Int = 0,
    val height: Int = 0
)

enum class AudioLanguage(val code: String, val displayName: String, val nativeName: String) {
    DEFAULT("und", "Default / Unspecified", "Default"),
    HINDI("hin", "Hindi", "Hindi"),
    ENGLISH("eng", "English", "English"),
    SPANISH("spa", "Spanish", "Espanol"),
    FRENCH("fra", "French", "Francais"),
    GERMAN("deu", "German", "Deutsch"),
    ITALIAN("ita", "Italian", "Italiano"),
    PORTUGUESE("por", "Portuguese", "Portugues"),
    RUSSIAN("rus", "Russian", "Russian"),
    JAPANESE("jpn", "Japanese", "Japanese"),
    KOREAN("kor", "Korean", "Korean"),
    CHINESE("zho", "Chinese", "Chinese"),
    ARABIC("ara", "Arabic", "Arabic"),
    BENGALI("ben", "Bengali", "Bengali"),
    TAMIL("tam", "Tamil", "Tamil"),
    TELUGU("tel", "Telugu", "Telugu"),
    MARATHI("mar", "Marathi", "Marathi"),
    URDU("urd", "Urdu", "Urdu"),
    PUNJABI("pan", "Punjabi", "Punjabi"),
    GUJARATI("guj", "Gujarati", "Gujarati"),
    MALAYALAM("mal", "Malayalam", "Malayalam"),
    KANNADA("kan", "Kannada", "Kannada"),
    TURKISH("tur", "Turkish", "Turkce"),
    INDONESIAN("ind", "Indonesian", "Bahasa Indonesia"),
    VIETNAMESE("vie", "Vietnamese", "Tieng Viet"),
    THAI("tha", "Thai", "Thai");

    val isoCode: String get() = code

    companion object {
        fun fromCode(code: String): AudioLanguage {
            val clean = code.trim().lowercase()
            if (clean.isBlank() || clean == "und" || clean == "unk") return DEFAULT
            entries.firstOrNull {
                it.code.equals(clean, ignoreCase = true) ||
                    it.displayName.equals(clean, ignoreCase = true) ||
                    it.nativeName.equals(clean, ignoreCase = true)
            }?.let { return it }

            return when (clean) {
                "hi", "hin", "hindi" -> HINDI
                "en", "eng", "english", "en-us", "en-gb" -> ENGLISH
                "es", "spa", "esp" -> SPANISH
                "fr", "fra", "fre" -> FRENCH
                "de", "deu", "ger" -> GERMAN
                "it", "ita" -> ITALIAN
                "pt", "por" -> PORTUGUESE
                "ru", "rus" -> RUSSIAN
                "ja", "jpn" -> JAPANESE
                "ko", "kor" -> KOREAN
                "zh", "zho", "chi", "cmn" -> CHINESE
                "ar", "ara" -> ARABIC
                "bn", "ben" -> BENGALI
                "ta", "tam" -> TAMIL
                "te", "tel" -> TELUGU
                "mr", "mar" -> MARATHI
                "ur", "urd" -> URDU
                "pa", "pan" -> PUNJABI
                "gu", "guj" -> GUJARATI
                "ml", "mal" -> MALAYALAM
                "kn", "kan" -> KANNADA
                "tr", "tur" -> TURKISH
                "id", "ind" -> INDONESIAN
                "vi", "vie" -> VIETNAMESE
                "th", "tha" -> THAI
                else -> DEFAULT
            }
        }
    }
}

data class AudioTrackConfig(
    val removeOriginalAudio: Boolean = false,
    val selectedAudioTrackIndex: Int = -1,
    val selectedAudioTrackIndices: Set<Int> = emptySet(),
    val originalAudioLanguage: AudioLanguage = AudioLanguage.DEFAULT,
    val trackLanguages: Map<Int, AudioLanguage> = emptyMap(),
    val externalAudioUri: String? = null,
    val externalAudioPath: String? = null,
    val externalAudioName: String? = null,
    val externalAudioLanguage: AudioLanguage = AudioLanguage.DEFAULT
) {
    val hasExternalAudio: Boolean
        get() = !externalAudioUri.isNullOrBlank() || !externalAudioPath.isNullOrBlank()

    fun isTrackSelected(index: Int, totalTracks: Int = 0): Boolean {
        if (removeOriginalAudio) return false
        if (selectedAudioTrackIndices.isEmpty()) {
            return selectedAudioTrackIndex == -1 || selectedAudioTrackIndex == index
        }
        return selectedAudioTrackIndices.contains(index)
    }

    fun getLanguageForTrack(index: Int): AudioLanguage {
        return trackLanguages[index] ?: originalAudioLanguage
    }
}

data class SubtitleTrackConfig(
    val removeOriginalSubtitles: Boolean = false,
    val selectedSubtitleTrackIndex: Int = -1,
    val selectedSubtitleTrackIndices: Set<Int> = emptySet(),
    val originalSubtitleLanguage: AudioLanguage = AudioLanguage.DEFAULT,
    val subtitleTrackLanguages: Map<Int, AudioLanguage> = emptyMap(),
    val externalSubtitleUri: String? = null,
    val externalSubtitlePath: String? = null,
    val externalSubtitleName: String? = null,
    val externalSubtitleLanguage: AudioLanguage = AudioLanguage.DEFAULT,
    val burnIntoVideo: Boolean = false
) {
    val hasExternalSubtitle: Boolean
        get() = !externalSubtitleUri.isNullOrBlank() || !externalSubtitlePath.isNullOrBlank()

    fun isSubtitleSelected(index: Int, totalTracks: Int = 0): Boolean {
        if (removeOriginalSubtitles) return false
        if (selectedSubtitleTrackIndices.isEmpty()) {
            return selectedSubtitleTrackIndex == -1 || selectedSubtitleTrackIndex == index
        }
        return selectedSubtitleTrackIndices.contains(index)
    }

    fun getLanguageForSubtitle(index: Int): AudioLanguage {
        return subtitleTrackLanguages[index] ?: originalSubtitleLanguage
    }
}

data class SocialAppFramingOption(
    val preset: AspectRatioPreset,
    val title: String,
    val subtitle: String,
    val badge: String
)

enum class AspectRatioPreset(
    val displayName: String,
    val shortLabel: String,
    val platformBadge: String,
    val aspectW: Int,
    val aspectH: Int,
    val description: String,
    val appDisplayName: String = displayName
) {
    ORIGINAL(
        "Original Aspect Ratio",
        "Original",
        "Source",
        0,
        0,
        "Keep original source frame dimensions and aspect ratio",
        "Source Frame"
    ),
    RATIO_9_16(
        "9:16 Vertical (Reels / Shorts / TikTok)",
        "9:16 Vertical",
        "Shorts / Reels",
        9,
        16,
        "Full-screen vertical video for YouTube Shorts, Instagram Reels & TikTok",
        "TikTok / Reels / Shorts"
    ),
    RATIO_16_9(
        "16:9 Widescreen (YouTube / TV)",
        "16:9 Wide",
        "YouTube HD",
        16,
        9,
        "Standard HD/4K horizontal landscape for YouTube, Smart TV & Desktop",
        "YouTube"
    ),
    RATIO_1_1(
        "1:1 Square (Instagram / Facebook / X)",
        "1:1 Square",
        "Feed Square",
        1,
        1,
        "Universal 1:1 square format for social feeds & carousels",
        "Instagram"
    ),
    RATIO_4_5(
        "4:5 Portrait (Instagram / LinkedIn Feed)",
        "4:5 Portrait",
        "IG Feed Max",
        4,
        5,
        "Taller portrait post that maximizes vertical screen space in feeds",
        "IG / LinkedIn Feed"
    ),
    RATIO_4_3(
        "4:3 Classic (Vintage / Broadcast / iPad)",
        "4:3 Classic",
        "Classic TV",
        4,
        3,
        "Classic 4:3 broadcast television & retro camcorder aspect ratio",
        "Classic TV / iPad"
    ),
    RATIO_21_9(
        "21:9 Ultrawide (CinemaScope / Anamorphic)",
        "21:9 Cinema",
        "CinemaScope",
        21,
        9,
        "Cinematic 2.35:1 / 21:9 widescreen theatrical aspect ratio",
        "CinemaScope"
    ),
    RATIO_3_4(
        "3:4 Vertical Portrait (Creator / RedNote)",
        "3:4 Portrait",
        "3:4 Social",
        3,
        4,
        "3:4 vertical portrait frame for creator posts & photography",
        "Creator / RedNote"
    ),
    RATIO_2_1(
        "2:1 Univisium (Netflix / Modern Cinema)",
        "2:1 Cinema",
        "Univisium",
        2,
        1,
        "Modern 18:9 / 2:1 streaming & smartphone full-vision cinema ratio",
        "Netflix / Univisium"
    );

    /**
     * Returns the app-specific multiple framing options for this social platform.
     * For example, clicking YouTube offers 16:9 Landscape Video, 9:16 YouTube Shorts, and 1:1 Square;
     * clicking Instagram offers 1:1 Square Post, 4:5 Feed Portrait, 9:16 Reels/Story, and 16:9 Video;
     * clicking TikTok/Reels offers 9:16 Full Vertical, 4:5 Feed Crop, 1:1 Square, and 16:9 Horizontal.
     */
    fun getAppFramingOptions(): List<SocialAppFramingOption> {
        return when (this) {
            ORIGINAL -> emptyList()
            RATIO_9_16 -> listOf(
                SocialAppFramingOption(RATIO_9_16, "9:16 Full Vertical", "TikTok • Reels • Shorts", "9:16"),
                SocialAppFramingOption(RATIO_4_5, "4:5 Portrait Feed", "TikTok / IG Feed Crop", "4:5"),
                SocialAppFramingOption(RATIO_1_1, "1:1 Square Feed", "Square Post / Carousel", "1:1"),
                SocialAppFramingOption(RATIO_16_9, "16:9 Landscape", "TikTok Horizontal Fullscreen", "16:9")
            )
            RATIO_16_9 -> listOf(
                SocialAppFramingOption(RATIO_16_9, "16:9 YouTube Video", "Standard Landscape (360p–8K)", "16:9"),
                SocialAppFramingOption(RATIO_9_16, "9:16 YouTube Shorts", "Vertical Shorts Feed (360p–8K)", "9:16"),
                SocialAppFramingOption(RATIO_1_1, "1:1 Community Square", "YouTube Community / Square", "1:1"),
                SocialAppFramingOption(RATIO_21_9, "21:9 Cinema Ultrawide", "Theatrical YouTube Widescreen", "21:9")
            )
            RATIO_1_1 -> listOf(
                SocialAppFramingOption(RATIO_1_1, "1:1 IG Square Post", "Instagram Square & Carousel", "1:1"),
                SocialAppFramingOption(RATIO_4_5, "4:5 IG Feed Portrait", "Tall Instagram Feed Post", "4:5"),
                SocialAppFramingOption(RATIO_9_16, "9:16 IG Reels & Story", "Full-Screen Reels / Stories", "9:16"),
                SocialAppFramingOption(RATIO_16_9, "16:9 IG Landscape", "Horizontal Video Post", "16:9")
            )
            RATIO_4_5 -> listOf(
                SocialAppFramingOption(RATIO_4_5, "4:5 Feed Portrait Max", "Instagram & LinkedIn Feed", "4:5"),
                SocialAppFramingOption(RATIO_1_1, "1:1 Square Carousel", "Universal Feed Square", "1:1"),
                SocialAppFramingOption(RATIO_9_16, "9:16 Vertical Reels", "Full-Screen Vertical", "9:16"),
                SocialAppFramingOption(RATIO_3_4, "3:4 Creator Grid", "Profile Grid Portrait", "3:4")
            )
            RATIO_4_3 -> listOf(
                SocialAppFramingOption(RATIO_4_3, "4:3 Classic TV / iPad", "Retro Broadcast & Camcorder", "4:3"),
                SocialAppFramingOption(RATIO_16_9, "16:9 Widescreen TV", "Modern HDTV Landscape", "16:9"),
                SocialAppFramingOption(RATIO_1_1, "1:1 Classic Square", "Vintage Square Frame", "1:1")
            )
            RATIO_21_9 -> listOf(
                SocialAppFramingOption(RATIO_21_9, "21:9 CinemaScope", "Anamorphic 2.35:1 Widescreen", "21:9"),
                SocialAppFramingOption(RATIO_2_1, "2:1 Univisium", "Modern 18:9 Cinema", "2:1"),
                SocialAppFramingOption(RATIO_16_9, "16:9 Standard HD", "16:9 Theatrical Flat", "16:9")
            )
            RATIO_3_4 -> listOf(
                SocialAppFramingOption(RATIO_3_4, "3:4 RedNote Portrait", "Creator & Photography Post", "3:4"),
                SocialAppFramingOption(RATIO_9_16, "9:16 Vertical Note", "Full-Screen Creator Video", "9:16"),
                SocialAppFramingOption(RATIO_1_1, "1:1 Square Post", "Square Note Card", "1:1"),
                SocialAppFramingOption(RATIO_4_3, "4:3 Landscape Note", "Horizontal Creator Post", "4:3")
            )
            RATIO_2_1 -> listOf(
                SocialAppFramingOption(RATIO_2_1, "2:1 Univisium (18:9)", "Netflix & Modern Cinema", "2:1"),
                SocialAppFramingOption(RATIO_21_9, "21:9 CinemaScope", "Ultrawide Theatrical", "21:9"),
                SocialAppFramingOption(RATIO_16_9, "16:9 UHD Streaming", "Standard Smart TV 16:9", "16:9")
            )
        }
    }

    /**
     * Computes guaranteed even (width, height) canvas dimensions for the given base short-edge resolution.
     * For example, with baseShortEdge = 1080:
     * - 9:16 -> 1080x1920
     * - 16:9 -> 1920x1080
     * - 1:1 -> 1080x1080
     * - 4:5 -> 1080x1350
     * - 4:3 -> 1440x1080
     * - 21:9 -> 2520x1080
     * - 3:4 -> 1080x1440
     * - 2:1 -> 2160x1080
     */
    fun computeCanvasDimensions(baseShortEdge: Int = 1080): Pair<Int, Int> {
        val cleanBase = (baseShortEdge.coerceAtLeast(240) / 2) * 2
        if (this == ORIGINAL || aspectW <= 0 || aspectH <= 0) {
            return Pair(cleanBase, cleanBase)
        }
        val rawW: Int
        val rawH: Int
        if (aspectW >= aspectH) {
            rawH = cleanBase
            rawW = ((cleanBase.toDouble() * aspectW) / aspectH).toInt()
        } else {
            rawW = cleanBase
            rawH = ((cleanBase.toDouble() * aspectH) / aspectW).toInt()
        }
        val evenW = ((rawW + 1) / 2) * 2
        val evenH = ((rawH + 1) / 2) * 2
        return Pair(evenW.coerceAtLeast(2), evenH.coerceAtLeast(2))
    }
}

/**
 * Exact Force Resolutions matching Video Converter Bot's FORCE_RESOLUTIONS
 * (plus complete multi-resolution ladders for all social aspect ratios).
 * Forces exact W×H dimensions with Lanczos scaling and letterbox/pillarbox framing.
 */
enum class ForceResolutionPreset(
    val key: String,
    val width: Int,
    val height: Int,
    val label: String,
    val shortLabel: String,
    val tierBadge: String,
    val aspectRatioPreset: AspectRatioPreset,
    val iconPrefix: String = "⚡"
) {
    OFF(
        key = "off",
        width = 0,
        height = 0,
        label = "Off (Auto Scale)",
        shortLabel = "Off (Auto)",
        tierBadge = "AUTO",
        aspectRatioPreset = AspectRatioPreset.ORIGINAL,
        iconPrefix = "🚫"
    ),

    // ── Landscape (16:9 — YouTube / TV / Cinema) ─────────────────────────────
    RES_7680x4320(
        key = "7680x4320",
        width = 7680,
        height = 4320,
        label = "7680×4320 (16:9 8K UHD)",
        shortLabel = "7680×4320 (8K)",
        tierBadge = "8K UHD",
        aspectRatioPreset = AspectRatioPreset.RATIO_16_9,
        iconPrefix = "⚡"
    ),
    RES_3840x2160(
        key = "3840x2160",
        width = 3840,
        height = 2160,
        label = "3840×2160 (16:9 4K UHD)",
        shortLabel = "3840×2160 (4K)",
        tierBadge = "4K UHD",
        aspectRatioPreset = AspectRatioPreset.RATIO_16_9,
        iconPrefix = "⚡"
    ),
    RES_2560x1440(
        key = "2560x1440",
        width = 2560,
        height = 1440,
        label = "2560×1440 (16:9 2K/QHD)",
        shortLabel = "2560×1440 (2K)",
        tierBadge = "2K QHD",
        aspectRatioPreset = AspectRatioPreset.RATIO_16_9,
        iconPrefix = "⚡"
    ),
    RES_1920x1080(
        key = "1920x1080",
        width = 1920,
        height = 1080,
        label = "1920×1080 (16:9 FHD)",
        shortLabel = "1920×1080 (FHD)",
        tierBadge = "1080p FHD",
        aspectRatioPreset = AspectRatioPreset.RATIO_16_9,
        iconPrefix = "⚡"
    ),
    RES_1280x720(
        key = "1280x720",
        width = 1280,
        height = 720,
        label = "1280×720 (16:9 HD)",
        shortLabel = "1280×720 (HD)",
        tierBadge = "720p HD",
        aspectRatioPreset = AspectRatioPreset.RATIO_16_9,
        iconPrefix = "⚡"
    ),
    RES_854x480(
        key = "854x480",
        width = 854,
        height = 480,
        label = "854×480 (16:9 SD)",
        shortLabel = "854×480 (SD)",
        tierBadge = "480p SD",
        aspectRatioPreset = AspectRatioPreset.RATIO_16_9,
        iconPrefix = "⚡"
    ),
    RES_640x360(
        key = "640x360",
        width = 640,
        height = 360,
        label = "640×360 (16:9)",
        shortLabel = "640×360 (360p)",
        tierBadge = "360p",
        aspectRatioPreset = AspectRatioPreset.RATIO_16_9,
        iconPrefix = "⚡"
    ),

    // ── YouTube Shorts / TikTok / Reels (9:16 Vertical) ──────────────────────
    RES_4320x7680(
        key = "4320x7680",
        width = 4320,
        height = 7680,
        label = "4320×7680 (9:16 Shorts 8K)",
        shortLabel = "4320×7680 (8K)",
        tierBadge = "Shorts 8K",
        aspectRatioPreset = AspectRatioPreset.RATIO_9_16,
        iconPrefix = "📱"
    ),
    RES_2160x3840(
        key = "2160x3840",
        width = 2160,
        height = 3840,
        label = "2160×3840 (9:16 Shorts 4K)",
        shortLabel = "2160×3840 (4K)",
        tierBadge = "Shorts 4K",
        aspectRatioPreset = AspectRatioPreset.RATIO_9_16,
        iconPrefix = "📱"
    ),
    RES_1440x2560(
        key = "1440x2560",
        width = 1440,
        height = 2560,
        label = "1440×2560 (9:16 Shorts 2K)",
        shortLabel = "1440×2560 (2K)",
        tierBadge = "Shorts 2K",
        aspectRatioPreset = AspectRatioPreset.RATIO_9_16,
        iconPrefix = "📱"
    ),
    RES_1080x1920(
        key = "1080x1920",
        width = 1080,
        height = 1920,
        label = "1080×1920 (9:16 Shorts FHD)",
        shortLabel = "1080×1920 (FHD)",
        tierBadge = "Shorts FHD",
        aspectRatioPreset = AspectRatioPreset.RATIO_9_16,
        iconPrefix = "📱"
    ),
    RES_720x1280(
        key = "720x1280",
        width = 720,
        height = 1280,
        label = "720×1280 (9:16 Shorts HD)",
        shortLabel = "720×1280 (HD)",
        tierBadge = "Shorts HD",
        aspectRatioPreset = AspectRatioPreset.RATIO_9_16,
        iconPrefix = "📱"
    ),
    RES_480x854(
        key = "480x854",
        width = 480,
        height = 854,
        label = "480×854 (9:16 Shorts SD)",
        shortLabel = "480×854 (SD)",
        tierBadge = "Shorts SD",
        aspectRatioPreset = AspectRatioPreset.RATIO_9_16,
        iconPrefix = "📱"
    ),
    RES_360x640(
        key = "360x640",
        width = 360,
        height = 640,
        label = "360×640 (9:16 Shorts)",
        shortLabel = "360×640 (360p)",
        tierBadge = "Shorts 360p",
        aspectRatioPreset = AspectRatioPreset.RATIO_9_16,
        iconPrefix = "📱"
    ),

    // ── Square (1:1 — Instagram / Facebook / X) ──────────────────────────────
    RES_4320x4320(
        key = "4320x4320",
        width = 4320,
        height = 4320,
        label = "4320×4320 (1:1 Square 8K)",
        shortLabel = "4320×4320 (8K)",
        tierBadge = "Square 8K",
        aspectRatioPreset = AspectRatioPreset.RATIO_1_1,
        iconPrefix = "⬛"
    ),
    RES_2160x2160(
        key = "2160x2160",
        width = 2160,
        height = 2160,
        label = "2160×2160 (1:1 Square 4K)",
        shortLabel = "2160×2160 (4K)",
        tierBadge = "Square 4K",
        aspectRatioPreset = AspectRatioPreset.RATIO_1_1,
        iconPrefix = "⬛"
    ),
    RES_1440x1440(
        key = "1440x1440",
        width = 1440,
        height = 1440,
        label = "1440×1440 (1:1 Square 2K)",
        shortLabel = "1440×1440 (2K)",
        tierBadge = "Square 2K",
        aspectRatioPreset = AspectRatioPreset.RATIO_1_1,
        iconPrefix = "⬛"
    ),
    RES_1080x1080(
        key = "1080x1080",
        width = 1080,
        height = 1080,
        label = "1080×1080 (1:1 Square HD)",
        shortLabel = "1080×1080 (HD)",
        tierBadge = "Square HD",
        aspectRatioPreset = AspectRatioPreset.RATIO_1_1,
        iconPrefix = "⬛"
    ),
    RES_720x720(
        key = "720x720",
        width = 720,
        height = 720,
        label = "720×720 (1:1 Square)",
        shortLabel = "720×720",
        tierBadge = "Square 720p",
        aspectRatioPreset = AspectRatioPreset.RATIO_1_1,
        iconPrefix = "⬛"
    ),
    RES_480x480(
        key = "480x480",
        width = 480,
        height = 480,
        label = "480×480 (1:1 Square SD)",
        shortLabel = "480×480 (SD)",
        tierBadge = "Square SD",
        aspectRatioPreset = AspectRatioPreset.RATIO_1_1,
        iconPrefix = "⬛"
    ),

    // ── Portrait (4:5 — Instagram / LinkedIn Feed Max) ───────────────────────
    RES_3456x4320(
        key = "3456x4320",
        width = 3456,
        height = 4320,
        label = "3456×4320 (4:5 Feed 8K)",
        shortLabel = "3456×4320 (8K)",
        tierBadge = "Feed 8K",
        aspectRatioPreset = AspectRatioPreset.RATIO_4_5,
        iconPrefix = "📸"
    ),
    RES_1728x2160(
        key = "1728x2160",
        width = 1728,
        height = 2160,
        label = "1728×2160 (4:5 Feed 4K)",
        shortLabel = "1728×2160 (4K)",
        tierBadge = "Feed 4K",
        aspectRatioPreset = AspectRatioPreset.RATIO_4_5,
        iconPrefix = "📸"
    ),
    RES_1440x1800(
        key = "1440x1800",
        width = 1440,
        height = 1800,
        label = "1440×1800 (4:5 Feed 2K)",
        shortLabel = "1440×1800 (2K)",
        tierBadge = "Feed 2K",
        aspectRatioPreset = AspectRatioPreset.RATIO_4_5,
        iconPrefix = "📸"
    ),
    RES_1080x1350(
        key = "1080x1350",
        width = 1080,
        height = 1350,
        label = "1080×1350 (4:5 Feed FHD)",
        shortLabel = "1080×1350 (FHD)",
        tierBadge = "Feed FHD",
        aspectRatioPreset = AspectRatioPreset.RATIO_4_5,
        iconPrefix = "📸"
    ),
    RES_864x1080(
        key = "864x1080",
        width = 864,
        height = 1080,
        label = "864×1080 (4:5 Feed HD+)",
        shortLabel = "864×1080 (HD+)",
        tierBadge = "Feed HD+",
        aspectRatioPreset = AspectRatioPreset.RATIO_4_5,
        iconPrefix = "📸"
    ),
    RES_720x900(
        key = "720x900",
        width = 720,
        height = 900,
        label = "720×900 (4:5 Feed HD)",
        shortLabel = "720×900 (HD)",
        tierBadge = "Feed HD",
        aspectRatioPreset = AspectRatioPreset.RATIO_4_5,
        iconPrefix = "📸"
    ),
    RES_480x600(
        key = "480x600",
        width = 480,
        height = 600,
        label = "480×600 (4:5 Feed SD)",
        shortLabel = "480×600 (SD)",
        tierBadge = "Feed SD",
        aspectRatioPreset = AspectRatioPreset.RATIO_4_5,
        iconPrefix = "📸"
    ),

    // ── Classic TV (4:3 — Broadcast / Retro / iPad) ──────────────────────────
    RES_5760x4320(
        key = "5760x4320",
        width = 5760,
        height = 4320,
        label = "5760×4320 (4:3 Classic 8K)",
        shortLabel = "5760×4320 (8K)",
        tierBadge = "4:3 8K",
        aspectRatioPreset = AspectRatioPreset.RATIO_4_3,
        iconPrefix = "📺"
    ),
    RES_2880x2160(
        key = "2880x2160",
        width = 2880,
        height = 2160,
        label = "2880×2160 (4:3 Classic 4K)",
        shortLabel = "2880×2160 (4K)",
        tierBadge = "4:3 4K",
        aspectRatioPreset = AspectRatioPreset.RATIO_4_3,
        iconPrefix = "📺"
    ),
    RES_1920x1440(
        key = "1920x1440",
        width = 1920,
        height = 1440,
        label = "1920×1440 (4:3 Classic 2K)",
        shortLabel = "1920×1440 (2K)",
        tierBadge = "4:3 2K",
        aspectRatioPreset = AspectRatioPreset.RATIO_4_3,
        iconPrefix = "📺"
    ),
    RES_1440x1080(
        key = "1440x1080",
        width = 1440,
        height = 1080,
        label = "1440×1080 (4:3 Classic FHD)",
        shortLabel = "1440×1080 (FHD)",
        tierBadge = "4:3 FHD",
        aspectRatioPreset = AspectRatioPreset.RATIO_4_3,
        iconPrefix = "📺"
    ),
    RES_960x720(
        key = "960x720",
        width = 960,
        height = 720,
        label = "960×720 (4:3 Classic HD)",
        shortLabel = "960×720 (HD)",
        tierBadge = "4:3 HD",
        aspectRatioPreset = AspectRatioPreset.RATIO_4_3,
        iconPrefix = "📺"
    ),
    RES_640x480(
        key = "640x480",
        width = 640,
        height = 480,
        label = "640×480 (4:3 Classic SD)",
        shortLabel = "640×480 (SD)",
        tierBadge = "4:3 SD",
        aspectRatioPreset = AspectRatioPreset.RATIO_4_3,
        iconPrefix = "📺"
    ),
    RES_480x360(
        key = "480x360",
        width = 480,
        height = 360,
        label = "480×360 (4:3 Classic)",
        shortLabel = "480×360 (360p)",
        tierBadge = "4:3 360p",
        aspectRatioPreset = AspectRatioPreset.RATIO_4_3,
        iconPrefix = "📺"
    ),

    // ── CinemaScope (21:9 — Ultrawide Anamorphic) ────────────────────────────
    RES_5040x2160(
        key = "5040x2160",
        width = 5040,
        height = 2160,
        label = "5040×2160 (21:9 Cinema 4K)",
        shortLabel = "5040×2160 (4K)",
        tierBadge = "Cinema 4K",
        aspectRatioPreset = AspectRatioPreset.RATIO_21_9,
        iconPrefix = "🎬"
    ),
    RES_3440x1440(
        key = "3440x1440",
        width = 3440,
        height = 1440,
        label = "3440×1440 (21:9 Cinema 2K)",
        shortLabel = "3440×1440 (2K)",
        tierBadge = "Cinema 2K",
        aspectRatioPreset = AspectRatioPreset.RATIO_21_9,
        iconPrefix = "🎬"
    ),
    RES_2520x1080(
        key = "2520x1080",
        width = 2520,
        height = 1080,
        label = "2520×1080 (21:9 Cinema FHD)",
        shortLabel = "2520×1080 (FHD)",
        tierBadge = "Cinema FHD",
        aspectRatioPreset = AspectRatioPreset.RATIO_21_9,
        iconPrefix = "🎬"
    ),
    RES_1680x720(
        key = "1680x720",
        width = 1680,
        height = 720,
        label = "1680×720 (21:9 Cinema HD)",
        shortLabel = "1680×720 (HD)",
        tierBadge = "Cinema HD",
        aspectRatioPreset = AspectRatioPreset.RATIO_21_9,
        iconPrefix = "🎬"
    ),
    RES_1120x480(
        key = "1120x480",
        width = 1120,
        height = 480,
        label = "1120×480 (21:9 Cinema SD)",
        shortLabel = "1120×480 (SD)",
        tierBadge = "Cinema SD",
        aspectRatioPreset = AspectRatioPreset.RATIO_21_9,
        iconPrefix = "🎬"
    ),

    // ── Creator Portrait (3:4 — RedNote / Social) ────────────────────────────
    RES_3240x4320(
        key = "3240x4320",
        width = 3240,
        height = 4320,
        label = "3240×4320 (3:4 Portrait 8K)",
        shortLabel = "3240×4320 (8K)",
        tierBadge = "3:4 8K",
        aspectRatioPreset = AspectRatioPreset.RATIO_3_4,
        iconPrefix = "📱"
    ),
    RES_1620x2160(
        key = "1620x2160",
        width = 1620,
        height = 2160,
        label = "1620×2160 (3:4 Portrait 4K)",
        shortLabel = "1620×2160 (4K)",
        tierBadge = "3:4 4K",
        aspectRatioPreset = AspectRatioPreset.RATIO_3_4,
        iconPrefix = "📱"
    ),
    RES_1440x1920(
        key = "1440x1920",
        width = 1440,
        height = 1920,
        label = "1440×1920 (3:4 Portrait 2K)",
        shortLabel = "1440×1920 (2K)",
        tierBadge = "3:4 2K",
        aspectRatioPreset = AspectRatioPreset.RATIO_3_4,
        iconPrefix = "📱"
    ),
    RES_1080x1440(
        key = "1080x1440",
        width = 1080,
        height = 1440,
        label = "1080×1440 (3:4 Portrait FHD)",
        shortLabel = "1080×1440 (FHD)",
        tierBadge = "3:4 FHD",
        aspectRatioPreset = AspectRatioPreset.RATIO_3_4,
        iconPrefix = "📱"
    ),
    RES_720x960(
        key = "720x960",
        width = 720,
        height = 960,
        label = "720×960 (3:4 Portrait HD)",
        shortLabel = "720×960 (HD)",
        tierBadge = "3:4 HD",
        aspectRatioPreset = AspectRatioPreset.RATIO_3_4,
        iconPrefix = "📱"
    ),
    RES_480x640(
        key = "480x640",
        width = 480,
        height = 640,
        label = "480×640 (3:4 Portrait SD)",
        shortLabel = "480×640 (SD)",
        tierBadge = "3:4 SD",
        aspectRatioPreset = AspectRatioPreset.RATIO_3_4,
        iconPrefix = "📱"
    ),

    // ── Univisium (2:1 — Netflix / 18:9 Modern Cinema) ───────────────────────
    RES_4320x2160(
        key = "4320x2160",
        width = 4320,
        height = 2160,
        label = "4320×2160 (2:1 Univisium 4K)",
        shortLabel = "4320×2160 (4K)",
        tierBadge = "2:1 4K",
        aspectRatioPreset = AspectRatioPreset.RATIO_2_1,
        iconPrefix = "🎬"
    ),
    RES_2880x1440(
        key = "2880x1440",
        width = 2880,
        height = 1440,
        label = "2880×1440 (2:1 Univisium 2K)",
        shortLabel = "2880×1440 (2K)",
        tierBadge = "2:1 2K",
        aspectRatioPreset = AspectRatioPreset.RATIO_2_1,
        iconPrefix = "🎬"
    ),
    RES_2160x1080(
        key = "2160x1080",
        width = 2160,
        height = 1080,
        label = "2160×1080 (2:1 Univisium FHD)",
        shortLabel = "2160×1080 (FHD)",
        tierBadge = "2:1 FHD",
        aspectRatioPreset = AspectRatioPreset.RATIO_2_1,
        iconPrefix = "🎬"
    ),
    RES_1440x720(
        key = "1440x720",
        width = 1440,
        height = 720,
        label = "1440×720 (2:1 Univisium HD)",
        shortLabel = "1440×720 (HD)",
        tierBadge = "2:1 HD",
        aspectRatioPreset = AspectRatioPreset.RATIO_2_1,
        iconPrefix = "🎬"
    ),
    RES_960x480(
        key = "960x480",
        width = 960,
        height = 480,
        label = "960×480 (2:1 Univisium SD)",
        shortLabel = "960×480 (SD)",
        tierBadge = "2:1 SD",
        aspectRatioPreset = AspectRatioPreset.RATIO_2_1,
        iconPrefix = "🎬"
    );

    val shortEdge: Int
        get() = if (width > 0 && height > 0) minOf(width, height) else 0

    companion object {
        fun forAspectRatio(preset: AspectRatioPreset): List<ForceResolutionPreset> {
            if (preset == AspectRatioPreset.ORIGINAL) return emptyList()
            return entries.filter { it != OFF && it.aspectRatioPreset == preset }
        }

        fun defaultForAspectRatio(
            preset: AspectRatioPreset,
            currentResolution: VideoResolution = VideoResolution.ORIGINAL
        ): ForceResolutionPreset {
            if (preset == AspectRatioPreset.ORIGINAL) return OFF
            val candidates = forAspectRatio(preset)
            if (candidates.isEmpty()) return OFF
            val desiredShortEdge = if (currentResolution != VideoResolution.ORIGINAL && currentResolution.targetHeight > 0) {
                currentResolution.targetHeight
            } else {
                1080
            }
            return candidates.firstOrNull { it.shortEdge == desiredShortEdge }
                ?: candidates.firstOrNull { it.shortEdge == 1080 }
                ?: candidates.first()
        }

        fun fromKey(keyOrName: String?): ForceResolutionPreset {
            if (keyOrName.isNullOrBlank()) return OFF
            return entries.firstOrNull {
                it.key.equals(keyOrName, ignoreCase = true) ||
                    it.name.equals(keyOrName, ignoreCase = true)
            } ?: OFF
        }
    }
}

enum class AspectRatioScaleMode(
    val displayName: String,
    val shortLabel: String,
    val badge: String,
    val description: String
) {
    PAD_BLACK(
        "Fit with Black Bars (Letterbox / Pillarbox)",
        "Black Bars",
        "Safe Fit",
        "Fit entire video inside frame with studio black bars (zero cropping)"
    ),
    PAD_WHITE(
        "Fit with White Bars (Clean Minimalist)",
        "White Bars",
        "Minimal",
        "Fit entire video inside frame with clean white bars (zero cropping)"
    ),
    PAD_BLUR(
        "Fit with Blurred Background Canvas",
        "Blurred Canvas",
        "Creator Pro",
        "Fill background with Gaussian-blurred video & center crisp foreground"
    ),
    CROP_CENTER(
        "Center Crop to Fill (No Bars)",
        "Center Crop",
        "Full Frame",
        "Zoom & center-crop video to completely fill target aspect ratio"
    ),
    STRETCH(
        "Stretch to Fill (Anamorphic Stretch)",
        "Stretch",
        "Direct Scale",
        "Stretch video dimensions directly to target canvas without cropping or bars"
    )
}

data class TrimConfig(
    val isEnabled: Boolean = false,
    val startMs: Long = 0L,
    val endMs: Long = 0L
)

data class ConversionConfig(
    val format: OutputFormat = OutputFormat.MP4,
    val resolution: VideoResolution = VideoResolution.ORIGINAL,
    val videoCodec: VideoCodec = VideoCodec.H264,
    val quality: QualityPreset = QualityPreset.HIGH,
    val customBitrateKbps: Int = 4000,
    val customCrf: Int = 23,
    val useCustomCrf: Boolean = false,
    // Codec-Specific Preset / Speed / Profile / Pixel Format & dav1d Settings
    val x264Preset: X264Preset = X264Preset.MEDIUM,
    val videoTune: VideoTune = VideoTune.NONE,
    val vpxDeadline: VpxDeadline = VpxDeadline.GOOD,
    val vpxCpuUsed: Int = 2, // 0..5 for good/best, 0..8 for realtime
    val av1CpuUsed: Int = 6, // 0 (slowest/best) .. 8 (fastest) for libaom-av1
    val mpeg4Mbd: Mpeg4Mbd = Mpeg4Mbd.RD,
    val videoPixelFormat: VideoPixelFormat = VideoPixelFormat.AUTO,
    val videoProfile: VideoProfile = VideoProfile.AUTO,
    val enableDav1dDecoder: Boolean = true, // Use VideoLAN libdav1d for AV1 input decoding
    // Video Rotation & Flip Settings
    val videoRotation: VideoRotation = VideoRotation.ROTATE_0,
    val flipHorizontal: Boolean = false,
    val flipVertical: Boolean = false,
    // Social Media Aspect Ratio, Platform Framing & Force Resolution Settings
    val aspectRatioPreset: AspectRatioPreset = AspectRatioPreset.ORIGINAL,
    val aspectRatioScaleMode: AspectRatioScaleMode = AspectRatioScaleMode.PAD_BLACK,
    val forceResolution: ForceResolutionPreset = ForceResolutionPreset.OFF,
    val selectedSocialApp: AspectRatioPreset = AspectRatioPreset.ORIGINAL,
    // Pro Video Speed, Deinterlace & Container Optimization
    val videoSpeed: Float = 1.0f, // 0.25f .. 4.0f
    val enableDeinterlace: Boolean = false, // Apply FFmpeg yadif deinterlacing filter
    val enableFaststart: Boolean = true, // Apply -movflags +faststart for MP4/MOV/M4A web streaming
    val preserveMetadata: Boolean = true, // Preserve source container tags unless stripped
    val cpuThreadCount: Int = 0, // 0 = Auto, 2, 4, 6, 8
    // Audio Settings
    val audioCodec: AudioCodec = AudioCodec.AAC,
    val audioBitrateMode: AudioBitrateMode = AudioBitrateMode.CBR,
    val audioBitrateKbps: Int = 192,
    val audioVbrQuality: Int = 2, // 0 (Best) to 9 (Smallest)
    val audioBitDepth: AudioBitDepth = AudioBitDepth.AUTO,
    val audioChannelLayout: AudioChannelLayout = AudioChannelLayout.ORIGINAL,
    val audioSampleRateHz: Int = 0, // 0 = original
    val audioSpeed: Float = 1.0f, // 0.25f .. 4.0f
    val audioVolumePercent: Int = 100, // 0 .. 300
    val normalizeAudio: Boolean = false,
    val audioFadeInMs: Long = 0L,
    val audioFadeOutMs: Long = 0L,
    val audioMetadata: AudioMetadataConfig = AudioMetadataConfig(),
    val frameRate: Int = 0, // 0 = original
    val encodingSpeedPreset: String = "medium",
    val enableHardwareAcceleration: Boolean = false,
    val customFfmpegArgs: String = "",
    val trimConfig: TrimConfig = TrimConfig(),
    val audioTrackConfig: AudioTrackConfig = AudioTrackConfig(),
    val subtitleTrackConfig: SubtitleTrackConfig = SubtitleTrackConfig(),
    val isAudioExtraction: Boolean = false,
    val isAudioConverterMode: Boolean = false,
    val isCompressionMode: Boolean = false,
    val isMergeMode: Boolean = false,
    val mergeClips: List<MergeInputClip> = emptyList()
) {
    /**
     * Resolves the effective output canvas (width, height) when a Force Resolution
     * or Social Aspect Ratio preset is active.
     */
    fun resolveSocialCanvasDimensions(baseShortEdge: Int = 1080): Pair<Int, Int> {
        if (forceResolution != ForceResolutionPreset.OFF && forceResolution.width > 0 && forceResolution.height > 0) {
            return Pair(forceResolution.width, forceResolution.height)
        }
        return aspectRatioPreset.computeCanvasDimensions(baseShortEdge)
    }
}
