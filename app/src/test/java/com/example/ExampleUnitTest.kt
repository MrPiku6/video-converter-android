package com.example

import com.videoconverter.data.model.AspectRatioPreset
import com.videoconverter.data.model.AspectRatioScaleMode
import com.videoconverter.data.model.AudioBitDepth
import com.videoconverter.data.model.AudioBitrateMode
import com.videoconverter.data.model.AudioChannelLayout
import com.videoconverter.data.model.AudioCodec
import com.videoconverter.data.model.AudioMetadataConfig
import com.videoconverter.data.model.ConversionConfig
import com.videoconverter.data.model.ForceResolutionPreset
import com.videoconverter.data.model.Mpeg4Mbd
import com.videoconverter.data.model.OutputFormat
import com.videoconverter.data.model.TrimConfig
import com.videoconverter.data.model.VideoCodec
import com.videoconverter.data.model.VideoPixelFormat
import com.videoconverter.data.model.VideoProfile
import com.videoconverter.data.model.VideoResolution
import com.videoconverter.data.model.VideoRotation
import com.videoconverter.data.model.VideoTune
import com.videoconverter.data.model.VpxDeadline
import com.videoconverter.data.model.X264Preset
import com.videoconverter.engine.ExtractedVideoMetadata
import com.videoconverter.engine.FFmpegCommandBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun audioCodecAndChannelCapabilities_matchFormatConstraints() {
        // MP3 supports max 2 channels (Stereo)
        val mp3Channels = AudioChannelLayout.supportedFor(OutputFormat.MP3, AudioCodec.MP3)
        assertTrue(mp3Channels.contains(AudioChannelLayout.STEREO_2_0))
        assertFalse(mp3Channels.contains(AudioChannelLayout.SURROUND_5_1))
        assertFalse(mp3Channels.contains(AudioChannelLayout.SURROUND_7_1))

        // AC3 supports up to 5.1 Surround (6ch), not 7.1
        val ac3Channels = AudioChannelLayout.supportedFor(OutputFormat.AC3, AudioCodec.AC3)
        assertTrue(ac3Channels.contains(AudioChannelLayout.SURROUND_5_1))
        assertFalse(ac3Channels.contains(AudioChannelLayout.SURROUND_7_1))

        // E-AC3, FLAC, WAV, AAC, OPUS support up to 7.1 Surround (8ch)
        val flacChannels = AudioChannelLayout.supportedFor(OutputFormat.FLAC, AudioCodec.FLAC)
        assertTrue(flacChannels.contains(AudioChannelLayout.SURROUND_7_1))

        val eac3Channels = AudioChannelLayout.supportedFor(OutputFormat.EAC3, AudioCodec.EAC3)
        assertTrue(eac3Channels.contains(AudioChannelLayout.SURROUND_7_1))

        // Bit depth support for WAV vs MP3
        val wavBitDepths = AudioBitDepth.supportedFor(OutputFormat.WAV, AudioCodec.WAV_PCM)
        assertTrue(wavBitDepths.contains(AudioBitDepth.BIT_24))
        assertTrue(wavBitDepths.contains(AudioBitDepth.BIT_32_FLOAT))

        val mp3BitDepths = AudioBitDepth.supportedFor(OutputFormat.MP3, AudioCodec.MP3)
        assertTrue(mp3BitDepths.isEmpty())
    }

    @Test
    fun ffmpegCommandBuilder_generatesAudioConverterCbrVbrSurroundAndMetadata() {
        val config = ConversionConfig(
            format = OutputFormat.MP3,
            audioCodec = AudioCodec.MP3,
            audioBitrateMode = AudioBitrateMode.VBR,
            audioVbrQuality = 0,
            audioChannelLayout = AudioChannelLayout.STEREO_2_0,
            audioSampleRateHz = 48000,
            audioSpeed = 1.5f,
            audioVolumePercent = 150,
            isAudioExtraction = true,
            isAudioConverterMode = true,
            audioMetadata = AudioMetadataConfig(
                title = "Studio Track",
                artist = "Lead Artist",
                album = "Master Album",
                year = "2026",
                genre = "Electronic",
                lyrics = "Sample lyrics line"
            )
        )

        val args = FFmpegCommandBuilder.build(
            inputPath = "/storage/emulated/0/Music/input.wav",
            outputPath = "/storage/emulated/0/Movies/VideoConverter/output.mp3",
            config = config,
            inputMetadata = ExtractedVideoMetadata(durationMs = 180000L, hasAudio = true)
        )
        val cmd = FFmpegCommandBuilder.toCommandString(args)

        assertTrue(cmd.contains("-c:a libmp3lame"))
        assertTrue(cmd.contains("-q:a 0"))
        assertTrue(cmd.contains("-ar 48000"))
        assertTrue(cmd.contains("-ac 2"))
        assertTrue(cmd.contains("atempo=1.50"))
        assertTrue(cmd.contains("volume=1.50"))
        assertTrue(cmd.contains("title=Studio Track"))
        assertTrue(cmd.contains("artist=Lead Artist"))
    }

    @Test
    fun ffmpegCommandBuilder_generatesMultiClipMergeCommands() {
        val videoMergeConfig = ConversionConfig(
            format = OutputFormat.MP4,
            isMergeMode = true,
            isAudioExtraction = false
        )
        val videoArgs = FFmpegCommandBuilder.buildMerge(
            inputPaths = listOf("/tmp/clip1.mp4", "/tmp/clip2.mp4"),
            outputPath = "/tmp/merged.mp4",
            config = videoMergeConfig
        )
        val videoCmd = FFmpegCommandBuilder.toCommandString(videoArgs)
        assertTrue(videoCmd.contains("concat=n=2:v=1:a=1[outv][outa]"))

        val audioMergeConfig = ConversionConfig(
            format = OutputFormat.FLAC,
            audioCodec = AudioCodec.FLAC,
            audioChannelLayout = AudioChannelLayout.SURROUND_7_1,
            isMergeMode = true,
            isAudioExtraction = true
        )
        val audioArgs = FFmpegCommandBuilder.buildMerge(
            inputPaths = listOf("/tmp/track1.flac", "/tmp/track2.flac", "/tmp/track3.flac"),
            outputPath = "/tmp/merged.flac",
            config = audioMergeConfig
        )
        val audioCmd = FFmpegCommandBuilder.toCommandString(audioArgs)
        assertTrue(audioCmd.contains("concat=n=3:v=0:a=1[outa]"))
        assertTrue(audioCmd.contains("-ac 8"))
    }

    @Test
    fun ffmpegCommandBuilder_generatesCodecPresetsRotationProfilePixelFormatAndDav1d() {
        // 1. H.264 with slow preset, film tune, High10 profile, yuv420p10le, 90° CW rotation + H-Flip, and 5.1 audio channels
        val h264Config = ConversionConfig(
            format = OutputFormat.MKV,
            videoCodec = VideoCodec.H264,
            x264Preset = X264Preset.SLOW,
            videoTune = VideoTune.FILM,
            videoPixelFormat = VideoPixelFormat.YUV420P10LE,
            videoProfile = VideoProfile.H264_HIGH10,
            videoRotation = VideoRotation.ROTATE_90_CW,
            flipHorizontal = true,
            audioCodec = AudioCodec.EAC3,
            audioChannelLayout = AudioChannelLayout.SURROUND_7_1,
            enableDav1dDecoder = true
        )

        val h264Args = FFmpegCommandBuilder.build(
            inputPath = "/storage/emulated/0/Movies/av1_input.mkv",
            outputPath = "/storage/emulated/0/Movies/output.mkv",
            config = h264Config,
            inputMetadata = ExtractedVideoMetadata(
                durationMs = 60000L,
                hasAudio = true,
                videoMimeType = "video/av01"
            )
        )
        val h264Cmd = FFmpegCommandBuilder.toCommandString(h264Args)
        assertTrue(h264Cmd.contains("-c:v libdav1d -i /storage/emulated/0/Movies/av1_input.mkv"))
        assertTrue(h264Cmd.contains("-preset slow"))
        assertTrue(h264Cmd.contains("-tune film"))
        assertTrue(h264Cmd.contains("-pix_fmt yuv420p10le"))
        assertTrue(h264Cmd.contains("-profile:v high10"))
        assertTrue(h264Cmd.contains("transpose=1"))
        assertTrue(h264Cmd.contains("hflip"))
        assertTrue(h264Cmd.contains("-ac 8"))
        assertTrue(h264Cmd.contains("-channel_layout 7.1"))

        // 2. VP9 with deadline + cpu-used
        val vp9Config = ConversionConfig(
            format = OutputFormat.WEBM,
            videoCodec = VideoCodec.VP9,
            vpxDeadline = VpxDeadline.GOOD,
            vpxCpuUsed = 3,
            videoPixelFormat = VideoPixelFormat.YUV420P,
            videoProfile = VideoProfile.VP9_PROFILE_0
        )
        val vp9Cmd = FFmpegCommandBuilder.toCommandString(
            FFmpegCommandBuilder.build(
                inputPath = "/tmp/in.mp4",
                outputPath = "/tmp/out.webm",
                config = vp9Config,
                inputMetadata = ExtractedVideoMetadata(durationMs = 10000L, hasAudio = true)
            )
        )
        assertTrue(vp9Cmd.contains("-c:v libvpx-vp9"))
        assertTrue(vp9Cmd.contains("-deadline good"))
        assertTrue(vp9Cmd.contains("-cpu-used 3"))
        assertTrue(vp9Cmd.contains("-profile:v 0"))

        // 3. AV1 with cpu-used + row-mt
        val av1Config = ConversionConfig(
            format = OutputFormat.MP4,
            videoCodec = VideoCodec.AV1,
            av1CpuUsed = 6,
            videoProfile = VideoProfile.AV1_MAIN
        )
        val av1Cmd = FFmpegCommandBuilder.toCommandString(
            FFmpegCommandBuilder.build(
                inputPath = "/tmp/in.mp4",
                outputPath = "/tmp/out_av1.mp4",
                config = av1Config,
                inputMetadata = ExtractedVideoMetadata(durationMs = 10000L, hasAudio = true)
            )
        )
        assertTrue(av1Cmd.contains("-c:v libaom-av1"))
        assertTrue(av1Cmd.contains("-cpu-used 6"))
        assertTrue(av1Cmd.contains("-row-mt 1"))

        // 4. MPEG-4 with -mbd rd
        val mpeg4Config = ConversionConfig(
            format = OutputFormat.AVI,
            videoCodec = VideoCodec.MPEG4,
            mpeg4Mbd = Mpeg4Mbd.RD
        )
        val mpeg4Cmd = FFmpegCommandBuilder.toCommandString(
            FFmpegCommandBuilder.build(
                inputPath = "/tmp/in.mp4",
                outputPath = "/tmp/out.avi",
                config = mpeg4Config,
                inputMetadata = ExtractedVideoMetadata(durationMs = 10000L, hasAudio = true)
            )
        )
        assertTrue(mpeg4Cmd.contains("-c:v mpeg4"))
        assertTrue(mpeg4Cmd.contains("-mbd rd"))
    }

    @Test
    fun socialMediaAspectRatiosAndProVideoControls_generateValidFfmpegFilters() {
        // 1. Verify even canvas dimensions for 9:16, 16:9, 1:1, 4:5, 21:9
        assertEquals(Pair(1080, 1920), AspectRatioPreset.RATIO_9_16.computeCanvasDimensions(1080))
        assertEquals(Pair(1920, 1080), AspectRatioPreset.RATIO_16_9.computeCanvasDimensions(1080))
        assertEquals(Pair(1080, 1080), AspectRatioPreset.RATIO_1_1.computeCanvasDimensions(1080))
        assertEquals(Pair(1080, 1350), AspectRatioPreset.RATIO_4_5.computeCanvasDimensions(1080))
        assertEquals(Pair(2520, 1080), AspectRatioPreset.RATIO_21_9.computeCanvasDimensions(1080))

        // 2. 9:16 Shorts/Reels with Blurred Background Canvas + 2.0x Speed + Deinterlace + Audio DSP
        val blurShortsConfig = ConversionConfig(
            format = OutputFormat.MP4,
            resolution = VideoResolution.R_1080P,
            videoCodec = VideoCodec.H264,
            aspectRatioPreset = AspectRatioPreset.RATIO_9_16,
            aspectRatioScaleMode = AspectRatioScaleMode.PAD_BLUR,
            videoSpeed = 2.0f,
            enableDeinterlace = true,
            audioCodec = AudioCodec.AAC,
            audioChannelLayout = AudioChannelLayout.SURROUND_5_1,
            audioSampleRateHz = 48000,
            audioVolumePercent = 180,
            normalizeAudio = true,
            cpuThreadCount = 4,
            preserveMetadata = false,
            audioMetadata = AudioMetadataConfig(title = "Viral Reel", artist = "Creator Pro")
        )
        val blurCmd = FFmpegCommandBuilder.toCommandString(
            FFmpegCommandBuilder.build(
                inputPath = "/tmp/source.mp4",
                outputPath = "/tmp/reel_9_16.mp4",
                config = blurShortsConfig,
                inputMetadata = ExtractedVideoMetadata(durationMs = 30000L, hasAudio = true)
            )
        )
        assertTrue(blurCmd.contains("-threads 4"))
        assertTrue(blurCmd.contains("yadif=0:-1:0"))
        assertTrue(blurCmd.contains("boxblur=20:5"))
        assertTrue(blurCmd.contains("overlay=(W-w)/2:(H-h)/2,setsar=1"))
        assertTrue(blurCmd.contains("setpts=0.5000*PTS"))
        assertTrue(blurCmd.contains("atempo=2.00"))
        assertTrue(blurCmd.contains("volume=1.80"))
        assertTrue(blurCmd.contains("loudnorm=I=-16:TP=-1.5:LRA=11"))
        assertTrue(blurCmd.contains("-ac 6"))
        assertTrue(blurCmd.contains("-ar 48000"))
        assertTrue(blurCmd.contains("-map_metadata -1"))
        assertTrue(blurCmd.contains("title=Viral Reel"))

        // 3. 4:5 Instagram Portrait with Center Crop
        val cropConfig = ConversionConfig(
            format = OutputFormat.MP4,
            resolution = VideoResolution.R_1080P,
            videoCodec = VideoCodec.H264,
            aspectRatioPreset = AspectRatioPreset.RATIO_4_5,
            aspectRatioScaleMode = AspectRatioScaleMode.CROP_CENTER
        )
        val cropCmd = FFmpegCommandBuilder.toCommandString(
            FFmpegCommandBuilder.build(
                inputPath = "/tmp/source.mp4",
                outputPath = "/tmp/ig_4_5.mp4",
                config = cropConfig,
                inputMetadata = ExtractedVideoMetadata(durationMs = 15000L, hasAudio = true)
            )
        )
        assertTrue(cropCmd.contains("scale=1080:1350:force_original_aspect_ratio=increase,crop=1080:1350,setsar=1"))

        // 4. Bot-style Force Resolution (e.g. 2160x3840 9:16 Shorts 4K) with Lanczos + pad + H.264 level 5.1
        val forceShorts4kConfig = ConversionConfig(
            format = OutputFormat.MP4,
            videoCodec = VideoCodec.H264,
            aspectRatioPreset = AspectRatioPreset.RATIO_9_16,
            forceResolution = ForceResolutionPreset.RES_2160x3840,
            aspectRatioScaleMode = AspectRatioScaleMode.PAD_BLACK
        )
        val forceShortsCmd = FFmpegCommandBuilder.toCommandString(
            FFmpegCommandBuilder.build(
                inputPath = "/tmp/source.mp4",
                outputPath = "/tmp/shorts_4k.mp4",
                config = forceShorts4kConfig,
                inputMetadata = ExtractedVideoMetadata(durationMs = 15000L, hasAudio = true)
            )
        )
        assertTrue(forceShortsCmd.contains("scale=2160:3840:force_original_aspect_ratio=decrease:flags=lanczos,pad=2160:3840:(ow-iw)/2:(oh-ih)/2"))
        assertTrue(forceShortsCmd.contains("-level 5.1"))

        // 5. Verify multiple framing options per social app & multiple Force Resolutions
        assertTrue(AspectRatioPreset.RATIO_16_9.getAppFramingOptions().size >= 3)
        assertTrue(AspectRatioPreset.RATIO_9_16.getAppFramingOptions().size >= 3)
        assertTrue(AspectRatioPreset.RATIO_1_1.getAppFramingOptions().size >= 3)
        assertEquals(7, ForceResolutionPreset.forAspectRatio(AspectRatioPreset.RATIO_16_9).size)
        assertEquals(7, ForceResolutionPreset.forAspectRatio(AspectRatioPreset.RATIO_9_16).size)
        assertEquals(6, ForceResolutionPreset.forAspectRatio(AspectRatioPreset.RATIO_1_1).size)

        // 6. Verify Force Resolution + Rotation order (scale+pad BEFORE transpose) & Trim + Force Resolution
        val trimRotateSocialConfig = ConversionConfig(
            format = OutputFormat.MP4,
            videoCodec = VideoCodec.H264,
            aspectRatioPreset = AspectRatioPreset.RATIO_16_9,
            forceResolution = ForceResolutionPreset.RES_1920x1080,
            videoRotation = VideoRotation.ROTATE_90_CW,
            trimConfig = TrimConfig(isEnabled = true, startMs = 2000L, endMs = 12000L)
        )
        val trimRotateSocialCmd = FFmpegCommandBuilder.toCommandString(
            FFmpegCommandBuilder.build(
                inputPath = "/tmp/source.mp4",
                outputPath = "/tmp/trim_rotate_social.mp4",
                config = trimRotateSocialConfig,
                inputMetadata = ExtractedVideoMetadata(durationMs = 30000L, hasAudio = true)
            )
        )
        assertTrue(trimRotateSocialCmd.contains("-ss 2.000"))
        assertTrue(trimRotateSocialCmd.contains("-t 10.000"))
        val scaleIdx = trimRotateSocialCmd.indexOf("scale=1920:1080:force_original_aspect_ratio=decrease:flags=lanczos")
        val transposeIdx = trimRotateSocialCmd.indexOf("transpose=1")
        assertTrue(scaleIdx in 0 until transposeIdx)
    }
}
