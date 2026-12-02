package com.videoconverter.engine

import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.MediaStore
import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.FFmpegKitConfig
import com.arthenica.ffmpegkit.FFprobeKit
import com.arthenica.ffmpegkit.MediaInformation
import org.json.JSONObject
import java.io.File

data class DetectedAudioTrack(
    val index: Int,
    val mimeType: String,
    val language: String = "und",
    val channelCount: Int = 2,
    val sampleRate: Int = 44100,
    val title: String? = null,
    val bitrate: Long = 0L
) {
    val codecShortName: String
        get() = when {
            mimeType.contains("eac3", ignoreCase = true) || mimeType.contains("ec-3", ignoreCase = true) -> "E-AC3 (DD+)"
            mimeType.contains("ac3", ignoreCase = true) || mimeType.contains("ac-3", ignoreCase = true) -> "AC3 (Dolby)"
            mimeType.contains("truehd", ignoreCase = true) -> "TrueHD"
            mimeType.contains("dts", ignoreCase = true) -> "DTS"
            mimeType.contains("flac", ignoreCase = true) -> "FLAC"
            mimeType.contains("alac", ignoreCase = true) -> "ALAC"
            mimeType.contains("opus", ignoreCase = true) -> "OPUS"
            mimeType.contains("vorbis", ignoreCase = true) -> "VORBIS"
            mimeType.contains("mpeg", ignoreCase = true) || mimeType.contains("mp3", ignoreCase = true) -> "MP3"
            mimeType.contains("mp4a", ignoreCase = true) || mimeType.contains("aac", ignoreCase = true) -> "AAC"
            mimeType.contains("pcm", ignoreCase = true) || mimeType.contains("wav", ignoreCase = true) -> "PCM"
            else -> mimeType.removePrefix("audio/").uppercase()
        }

    val displayTitle: String
        get() {
            val langObj = com.videoconverter.data.model.AudioLanguage.fromCode(language)
            val langName = if (langObj != com.videoconverter.data.model.AudioLanguage.DEFAULT) {
                langObj.displayName
            } else if (language.isNotBlank() && !language.equals("und", ignoreCase = true)) {
                language.uppercase()
            } else {
                "Track ${index + 1}"
            }
            val channelsDesc = when (channelCount) {
                1 -> "Mono"
                2 -> "Stereo"
                3 -> "2.1ch"
                4 -> "4.0 Quad"
                5 -> "5.0ch"
                6 -> "5.1 Surround"
                7 -> "6.1 Surround"
                8 -> "7.1 Surround"
                else -> if (channelCount > 0) "${channelCount}ch" else ""
            }
            val details = listOf(codecShortName, channelsDesc).filter { it.isNotBlank() }.joinToString(" • ")
            return if (title.isNullOrBlank()) {
                if (details.isNotBlank()) "$langName ($details)" else langName
            } else {
                val hasLangInTitle = title.contains(langName, ignoreCase = true)
                val prefix = if (hasLangInTitle || langName.startsWith("Track ")) title else "$langName — $title"
                if (details.isNotBlank()) "$prefix ($details)" else prefix
            }
        }
}

data class DetectedSubtitleTrack(
    val index: Int,
    val mimeType: String,
    val language: String = "und",
    val title: String? = null
) {
    val displayTitle: String
        get() {
            val langObj = com.videoconverter.data.model.AudioLanguage.fromCode(language)
            val langName = if (langObj != com.videoconverter.data.model.AudioLanguage.DEFAULT) {
                langObj.displayName
            } else if (language.isNotBlank() && !language.equals("und", ignoreCase = true)) {
                language.uppercase()
            } else {
                "Subtitle ${index + 1}"
            }
            val codecDesc = when {
                mimeType.contains("subrip", ignoreCase = true) || mimeType.contains("srt", ignoreCase = true) -> "SRT"
                mimeType.contains("vtt", ignoreCase = true) -> "VTT"
                mimeType.contains("ass", ignoreCase = true) || mimeType.contains("ssa", ignoreCase = true) -> "ASS"
                mimeType.contains("tx3g", ignoreCase = true) || mimeType.contains("mov_text", ignoreCase = true) -> "MOV_TEXT"
                mimeType.contains("pgs", ignoreCase = true) -> "PGS"
                mimeType.contains("dvd", ignoreCase = true) || mimeType.contains("vobsub", ignoreCase = true) -> "VOBSUB"
                else -> "Subtitle"
            }
            return if (title.isNullOrBlank()) {
                "$langName [$codecDesc]"
            } else if (title.contains(codecDesc, ignoreCase = true)) {
                title
            } else {
                "$title [$codecDesc]"
            }
        }
}

data class ExtractedVideoMetadata(
    val durationMs: Long = 0L,
    val width: Int = 0,
    val height: Int = 0,
    val rotation: Int = 0,
    val bitrate: Long = 0L,
    val hasAudio: Boolean = true,
    val mimeType: String = "video/mp4",
    val videoMimeType: String = "video/avc",
    val audioTracks: List<DetectedAudioTrack> = emptyList(),
    val subtitleTracks: List<DetectedSubtitleTrack> = emptyList()
) {
    val displayWidth: Int
        get() = if (rotation == 90 || rotation == 270) height else width

    val displayHeight: Int
        get() = if (rotation == 90 || rotation == 270) width else height

    val resolutionLabel: String
        get() = if (displayWidth > 0 && displayHeight > 0) "${displayWidth}×${displayHeight}" else "Unknown"

    val isAv1Source: Boolean
        get() = videoMimeType.contains("av01", ignoreCase = true) ||
            videoMimeType.contains("av1", ignoreCase = true)
}

object VideoMetadataHelper {

    data class TrackProbeData(
        val audioTracks: List<DetectedAudioTrack>,
        val subtitleTracks: List<DetectedSubtitleTrack>,
        val videoMimeType: String = "video/avc",
        val durationMs: Long = 0L,
        val width: Int = 0,
        val height: Int = 0,
        val rotation: Int = 0,
        val bitrate: Long = 0L
    )

    fun extractTracks(context: Context, uri: Uri): Pair<List<DetectedAudioTrack>, List<DetectedSubtitleTrack>> {
        val probe = extractTracksWithVideoMime(context, uri, null)
        return Pair(probe.audioTracks, probe.subtitleTracks)
    }

    fun extractTracks(filePath: String): Pair<List<DetectedAudioTrack>, List<DetectedSubtitleTrack>> {
        val probe = extractTracksWithVideoMime(filePath)
        return Pair(probe.audioTracks, probe.subtitleTracks)
    }

    private fun resolveReadablePathFromUri(context: Context, uri: Uri, hintPath: String?): String? {
        if (!hintPath.isNullOrBlank()) {
            val f = File(hintPath)
            if (f.exists() && f.canRead()) return f.absolutePath
        }
        if (uri.scheme == "file" || uri.scheme == null) {
            val p = uri.path
            if (!p.isNullOrBlank()) {
                val f = File(p)
                if (f.exists() && f.canRead()) return f.absolutePath
            }
        }
        if (uri.scheme == "content") {
            try {
                context.contentResolver.query(
                    uri,
                    arrayOf(MediaStore.MediaColumns.DATA),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(MediaStore.MediaColumns.DATA)
                        if (idx >= 0) {
                            val dataPath = cursor.getString(idx)
                            if (!dataPath.isNullOrBlank()) {
                                val f = File(dataPath)
                                if (f.exists() && f.canRead()) return f.absolutePath
                            }
                        }
                    }
                }
            } catch (_: Throwable) {}
        }
        return null
    }

    private fun isGenericHandlerTitle(title: String): Boolean {
        val t = title.trim()
        if (t.isEmpty()) return true
        val genericNames = listOf(
            "SoundHandler",
            "VideoHandler",
            "SubtitleHandler",
            "GPAC ISO Audio Handler",
            "GPAC ISO Video Handler",
            "ISO Media file produced by Google Inc.",
            "Core Media Audio",
            "Core Media Video"
        )
        return genericNames.any { t.equals(it, ignoreCase = true) }
    }

    private fun getTagIgnoreCase(tags: JSONObject?, key: String): String? {
        if (tags == null) return null
        val keys = tags.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            if (k.equals(key, ignoreCase = true) || k.startsWith("${key}-", ignoreCase = true)) {
                val v = tags.optString(k, "").trim()
                if (v.isNotBlank()) return v
            }
        }
        return null
    }

    private fun parseChannelsFromLayout(layout: String?): Int? {
        if (layout.isNullOrBlank()) return null
        val l = layout.lowercase().trim()
        return when {
            l.contains("7.1") || l.contains("octagonal") || l == "8 channels" -> 8
            l.contains("6.1") || l == "7 channels" -> 7
            l.contains("5.1") || l.contains("hexagonal") || l == "6 channels" -> 6
            l.contains("5.0") || l == "5 channels" -> 5
            l.contains("4.0") || l.contains("quad") || l.contains("3.1") || l == "4 channels" -> 4
            l.contains("2.1") || l.contains("3.0") || l == "3 channels" -> 3
            l.contains("stereo") || l.contains("downmix") || l == "2 channels" -> 2
            l.contains("mono") || l == "1 channel" -> 1
            else -> null
        }
    }

    private fun codecToAudioMime(codec: String): String {
        val c = codec.lowercase().trim()
        return when {
            c.contains("eac3") || c.contains("ec-3") -> "audio/eac3"
            c.contains("ac3") || c.contains("ac-3") -> "audio/ac3"
            c.contains("truehd") || c.contains("mlp") -> "audio/truehd"
            c.contains("dts") || c.contains("dca") -> "audio/dts"
            c.contains("flac") -> "audio/flac"
            c.contains("alac") -> "audio/alac"
            c.contains("opus") -> "audio/opus"
            c.contains("vorbis") -> "audio/vorbis"
            c.contains("mp3") || c.contains("mp2") || c.contains("mp1") -> "audio/mpeg"
            c.contains("aac") -> "audio/aac"
            c.contains("pcm") || c.contains("wav") -> "audio/pcm"
            c.contains("wmav") || c.contains("wma") -> "audio/x-ms-wma"
            c.isNotBlank() -> "audio/$c"
            else -> "audio/aac"
        }
    }

    private fun codecToSubtitleMime(codec: String): String {
        val c = codec.lowercase().trim()
        return when {
            c.contains("subrip") || c.contains("srt") || c == "text" || c.contains("utf8") -> "application/x-subrip"
            c.contains("ass") || c.contains("ssa") -> "text/x-ssa"
            c.contains("vtt") || c.contains("webvtt") -> "text/vtt"
            c.contains("mov_text") || c.contains("tx3g") -> "application/x-quicktime-tx3g"
            c.contains("pgs") || c.contains("hdmv") -> "application/pgs"
            c.contains("dvd_subtitle") || c.contains("vobsub") || c.contains("dvdsub") -> "application/vobsub"
            c.isNotBlank() -> "text/$c"
            else -> "application/x-subrip"
        }
    }

    private fun codecToVideoMime(codec: String): String {
        val c = codec.lowercase().trim()
        return when {
            c.contains("hevc") || c.contains("h265") -> "video/hevc"
            c.contains("av1") || c.contains("av01") -> "video/av01"
            c.contains("vp9") -> "video/x-vnd.on2.vp9"
            c.contains("vp8") -> "video/x-vnd.on2.vp8"
            c.contains("mpeg4") -> "video/mp4v-es"
            else -> "video/avc"
        }
    }

    /**
     * Primary track & stream inspector using FFprobeKit (libavformat).
     * Reads all Matroska (.mkv), MP4, MOV, WebM, AVI, TS streams including E-AC-3, AC-3, DTS,
     * TrueHD, HE-AAC, FLAC, Opus, and embedded SRT/ASS/PGS subtitles.
     */
    private fun probeWithFFprobe(probePath: String): TrackProbeData? {
        return try {
            val session = FFprobeKit.getMediaInformation(probePath)
            val info: MediaInformation = session?.mediaInformation ?: return null
            parseMediaInformation(info)
        } catch (_: Throwable) {
            null
        }
    }

    private fun parseMediaInformation(info: MediaInformation): TrackProbeData {
        val audioTracks = mutableListOf<DetectedAudioTrack>()
        val subtitleTracks = mutableListOf<DetectedSubtitleTrack>()
        var detectedVideoMime = "video/avc"
        var videoWidth = 0
        var videoHeight = 0
        var videoRotation = 0

        val durationMs = info.duration?.toDoubleOrNull()?.let { (it * 1000.0).toLong() } ?: 0L
        val overallBitrate = info.bitrate?.toLongOrNull() ?: 0L

        val streams = info.streams ?: emptyList()
        for (stream in streams) {
            val type = stream.type?.lowercase()?.trim() ?: ""
            val codec = stream.codec?.lowercase()?.trim() ?: ""
            val props = stream.allProperties
            val tags = props?.optJSONObject("tags")
            val disposition = props?.optJSONObject("disposition")

            val rawLang = (getTagIgnoreCase(tags, "language")
                ?: getTagIgnoreCase(tags, "lang")
                ?: "und").trim()
            val rawTitle = getTagIgnoreCase(tags, "title")?.takeIf { !isGenericHandlerTitle(it) }

            when (type) {
                "video" -> {
                    val isAttachedPic = disposition?.optInt("attached_pic", 0) == 1
                    if (!isAttachedPic && videoWidth <= 0) {
                        videoWidth = stream.width?.toInt() ?: props?.optInt("width", 0) ?: 0
                        videoHeight = stream.height?.toInt() ?: props?.optInt("height", 0) ?: 0
                        detectedVideoMime = codecToVideoMime(codec)
                        val rotStr = getTagIgnoreCase(tags, "rotate")
                        if (!rotStr.isNullOrBlank()) {
                            videoRotation = ((rotStr.toIntOrNull() ?: 0) % 360 + 360) % 360
                        }
                    }
                }
                "audio" -> {
                    val chFromProps = props?.optInt("channels", 0)?.takeIf { it > 0 }
                    val chFromLayout = parseChannelsFromLayout(stream.channelLayout)
                    val channels = chFromProps ?: chFromLayout ?: 2
                    val sampleRate = stream.sampleRate?.toIntOrNull()
                        ?: props?.optString("sample_rate")?.toIntOrNull()
                        ?: 48000
                    val streamBitrate = stream.bitrate?.toLongOrNull()
                        ?: props?.optString("bit_rate")?.toLongOrNull()
                        ?: getTagIgnoreCase(tags, "BPS")?.toLongOrNull()
                        ?: 0L
                    audioTracks.add(
                        DetectedAudioTrack(
                            index = audioTracks.size,
                            mimeType = codecToAudioMime(codec),
                            language = rawLang,
                            channelCount = channels,
                            sampleRate = sampleRate,
                            title = rawTitle,
                            bitrate = streamBitrate
                        )
                    )
                }
                "subtitle" -> {
                    subtitleTracks.add(
                        DetectedSubtitleTrack(
                            index = subtitleTracks.size,
                            mimeType = codecToSubtitleMime(codec),
                            language = rawLang,
                            title = rawTitle
                        )
                    )
                }
            }
        }

        return TrackProbeData(
            audioTracks = audioTracks,
            subtitleTracks = subtitleTracks,
            videoMimeType = detectedVideoMime,
            durationMs = durationMs,
            width = videoWidth,
            height = videoHeight,
            rotation = videoRotation,
            bitrate = overallBitrate
        )
    }

    /**
     * Secondary stream inspector that parses FFmpeg `-hide_banner -i <input>` console output.
     * Useful if FFprobe JSON parsing ever fails on non-standard Matroska tags.
     */
    private fun probeWithFFmpegHeaderLogs(probePath: String): TrackProbeData? {
        return try {
            val session = FFmpegKit.executeWithArguments(arrayOf("-hide_banner", "-i", probePath))
            val logs = session?.allLogsAsString ?: return null
            if (!logs.contains("Stream #0:")) return null

            val audioTracks = mutableListOf<DetectedAudioTrack>()
            val subtitleTracks = mutableListOf<DetectedSubtitleTrack>()
            var detectedVideoMime = "video/avc"
            var videoWidth = 0
            var videoHeight = 0
            var durationMs = 0L

            val durMatch = Regex("""Duration:\s*(\d+):(\d+):(\d+(?:\.\d+)?)""").find(logs)
            if (durMatch != null) {
                val hrs = durMatch.groupValues[1].toLongOrNull() ?: 0L
                val mins = durMatch.groupValues[2].toLongOrNull() ?: 0L
                val secs = durMatch.groupValues[3].toDoubleOrNull() ?: 0.0
                durationMs = ((hrs * 3600 + mins * 60) * 1000L) + (secs * 1000.0).toLong()
            }

            val streamRegex = Regex("""Stream #0:\d+(?:\(([a-zA-Z0-9_-]+)\))?(?:\[[^\]]+\])?:\s*(Video|Audio|Subtitle):\s*([^\r\n]+)""")
            val lines = logs.lines()
            var i = 0
            while (i < lines.size) {
                val line = lines[i]
                val m = streamRegex.find(line)
                if (m != null) {
                    val lang = m.groupValues[1].ifBlank { "und" }
                    val streamKind = m.groupValues[2]
                    val desc = m.groupValues[3]
                    val codecToken = desc.substringBefore(",").substringBefore(" ").trim().lowercase()

                    var title: String? = null
                    var j = i + 1
                    while (j < lines.size) {
                        val nextLine = lines[j]
                        if (nextLine.contains("Stream #0:") || (nextLine.isNotBlank() && !nextLine.startsWith(" "))) {
                            break
                        }
                        val titleMatch = Regex("""^\s*title\s*:\s*(.+)$""", RegexOption.IGNORE_CASE).find(nextLine)
                        if (titleMatch != null && title == null) {
                            val candidate = titleMatch.groupValues[1].trim()
                            if (!isGenericHandlerTitle(candidate)) {
                                title = candidate
                            }
                        }
                        j++
                    }

                    when (streamKind) {
                        "Video" -> {
                            if (!desc.contains("attached pic", ignoreCase = true) && videoWidth <= 0) {
                                detectedVideoMime = codecToVideoMime(codecToken)
                                val dimMatch = Regex("""(\d{2,5})x(\d{2,5})""").find(desc)
                                if (dimMatch != null) {
                                    videoWidth = dimMatch.groupValues[1].toIntOrNull() ?: 0
                                    videoHeight = dimMatch.groupValues[2].toIntOrNull() ?: 0
                                }
                            }
                        }
                        "Audio" -> {
                            val hzMatch = Regex("""(\d+)\s*Hz""").find(desc)
                            val sampleRate = hzMatch?.groupValues?.get(1)?.toIntOrNull() ?: 48000
                            val kbpsMatch = Regex("""(\d+)\s*kb/s""").find(desc)
                            val bitrate = (kbpsMatch?.groupValues?.get(1)?.toLongOrNull() ?: 0L) * 1000L
                            val channels = parseChannelsFromLayout(desc) ?: 2
                            audioTracks.add(
                                DetectedAudioTrack(
                                    index = audioTracks.size,
                                    mimeType = codecToAudioMime(codecToken),
                                    language = lang,
                                    channelCount = channels,
                                    sampleRate = sampleRate,
                                    title = title,
                                    bitrate = bitrate
                                )
                            )
                        }
                        "Subtitle" -> {
                            subtitleTracks.add(
                                DetectedSubtitleTrack(
                                    index = subtitleTracks.size,
                                    mimeType = codecToSubtitleMime(codecToken),
                                    language = lang,
                                    title = title
                                )
                            )
                        }
                    }
                    i = j
                } else {
                    i++
                }
            }

            if (audioTracks.isEmpty() && subtitleTracks.isEmpty() && videoWidth <= 0) null
            else TrackProbeData(
                audioTracks = audioTracks,
                subtitleTracks = subtitleTracks,
                videoMimeType = detectedVideoMime,
                durationMs = durationMs,
                width = videoWidth,
                height = videoHeight
            )
        } catch (_: Throwable) {
            null
        }
    }

    private fun probeTargetWithFFmpegSuite(probeTarget: String): TrackProbeData? {
        val ffprobeResult = probeWithFFprobe(probeTarget)
        if (ffprobeResult != null && (ffprobeResult.audioTracks.isNotEmpty() || ffprobeResult.width > 0)) {
            return ffprobeResult
        }
        val ffmpegLogResult = probeWithFFmpegHeaderLogs(probeTarget)
        if (ffmpegLogResult != null && (ffmpegLogResult.audioTracks.isNotEmpty() || ffmpegLogResult.width > 0)) {
            return ffmpegLogResult
        }
        return ffprobeResult ?: ffmpegLogResult
    }

    private fun extractTracksWithVideoMime(
        context: Context,
        uri: Uri,
        filePathHint: String? = null
    ): TrackProbeData {
        // 1. Try direct readable file path first with FFprobeKit / FFmpegKit
        val directPath = resolveReadablePathFromUri(context, uri, filePathHint)
        if (!directPath.isNullOrBlank()) {
            val probed = probeTargetWithFFmpegSuite(directPath)
            if (probed != null && (probed.audioTracks.isNotEmpty() || probed.subtitleTracks.isNotEmpty())) {
                return probed
            }
        }

        // 2. Try SAF protocol URL via FFmpegKitConfig for content:// URIs
        if (uri.scheme == "content") {
            try {
                val safUrl = FFmpegKitConfig.getSafParameterForRead(context, uri)
                if (!safUrl.isNullOrBlank()) {
                    val probedSaf = probeTargetWithFFmpegSuite(safUrl)
                    if (probedSaf != null && (probedSaf.audioTracks.isNotEmpty() || probedSaf.subtitleTracks.isNotEmpty())) {
                        return probedSaf
                    }
                }
            } catch (_: Throwable) {}

            // 3. Try /proc/self/fd/<fd> while holding ParcelFileDescriptor open
            try {
                context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                    val fdPath = "/proc/self/fd/${pfd.fd}"
                    val probedFd = probeTargetWithFFmpegSuite(fdPath)
                    if (probedFd != null && (probedFd.audioTracks.isNotEmpty() || probedFd.subtitleTracks.isNotEmpty())) {
                        return probedFd
                    }
                }
            } catch (_: Throwable) {}
        }

        // 4. Fallback to Android MediaExtractor
        return extractWithMediaExtractor(context, uri, directPath)
    }

    private fun extractTracksWithVideoMime(filePath: String): TrackProbeData {
        val file = File(filePath)
        if (!file.exists()) return TrackProbeData(emptyList(), emptyList())

        // 1. Primary: FFprobeKit / FFmpegKit
        val probed = probeTargetWithFFmpegSuite(filePath)
        if (probed != null && (probed.audioTracks.isNotEmpty() || probed.subtitleTracks.isNotEmpty() || probed.width > 0)) {
            return probed
        }

        // 2. Fallback: Android MediaExtractor
        return extractWithMediaExtractorFromFile(filePath)
    }

    private fun extractWithMediaExtractor(
        context: Context,
        uri: Uri,
        directPath: String?
    ): TrackProbeData {
        val audioTracks = mutableListOf<DetectedAudioTrack>()
        val subtitleTracks = mutableListOf<DetectedSubtitleTrack>()
        var detectedVideoMime = "video/avc"
        val extractor = MediaExtractor()
        try {
            var dataSourceSet = false
            if (!directPath.isNullOrBlank() && File(directPath).exists()) {
                try {
                    extractor.setDataSource(directPath)
                    dataSourceSet = true
                } catch (_: Exception) {}
            }
            if (!dataSourceSet && uri.scheme == "content") {
                try {
                    extractor.setDataSource(context, uri, null)
                    dataSourceSet = true
                } catch (_: Exception) {
                    try {
                        context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                            extractor.setDataSource(pfd.fileDescriptor)
                            dataSourceSet = true
                        }
                    } catch (_: Exception) {}
                }
            }
            if (!dataSourceSet) {
                extractor.setDataSource(context, uri, null)
            }
            readExtractorTracks(extractor, audioTracks, subtitleTracks)?.let { detectedVideoMime = it }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            try { extractor.release() } catch (_: Exception) {}
        }
        return TrackProbeData(audioTracks, subtitleTracks, detectedVideoMime)
    }

    private fun extractWithMediaExtractorFromFile(filePath: String): TrackProbeData {
        val audioTracks = mutableListOf<DetectedAudioTrack>()
        val subtitleTracks = mutableListOf<DetectedSubtitleTrack>()
        var detectedVideoMime = "video/avc"
        val extractor = MediaExtractor()
        try {
            extractor.setDataSource(filePath)
            readExtractorTracks(extractor, audioTracks, subtitleTracks)?.let { detectedVideoMime = it }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            try { extractor.release() } catch (_: Exception) {}
        }
        return TrackProbeData(audioTracks, subtitleTracks, detectedVideoMime)
    }

    private fun readExtractorTracks(
        extractor: MediaExtractor,
        audioTracks: MutableList<DetectedAudioTrack>,
        subtitleTracks: MutableList<DetectedSubtitleTrack>
    ): String? {
        var detectedVideoMime: String? = null
        val trackCount = extractor.trackCount
        for (i in 0 until trackCount) {
            val format = extractor.getTrackFormat(i)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: ""
            val lang = if (format.containsKey(MediaFormat.KEY_LANGUAGE)) {
                format.getString(MediaFormat.KEY_LANGUAGE) ?: "und"
            } else "und"
            val title = if (format.containsKey("title")) {
                try { format.getString("title") } catch (_: Exception) { null }
            } else null

            if (mime.startsWith("video/")) {
                detectedVideoMime = mime
            } else if (mime.startsWith("audio/")) {
                val channels = if (format.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                    format.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                } else 2
                val sampleRate = if (format.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                    format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                } else 44100
                audioTracks.add(
                    DetectedAudioTrack(
                        index = audioTracks.size,
                        mimeType = mime,
                        language = lang,
                        channelCount = channels,
                        sampleRate = sampleRate,
                        title = title
                    )
                )
            } else if (mime.startsWith("text/") ||
                mime.contains("subtitle", ignoreCase = true) ||
                mime.contains("subrip", ignoreCase = true) ||
                mime.contains("vtt", ignoreCase = true) ||
                mime.contains("tx3g", ignoreCase = true) ||
                mime.contains("cea-", ignoreCase = true) ||
                mime.contains("x-subrip", ignoreCase = true)
            ) {
                subtitleTracks.add(
                    DetectedSubtitleTrack(
                        index = subtitleTracks.size,
                        mimeType = mime,
                        language = lang,
                        title = title
                    )
                )
            }
        }
        return detectedVideoMime
    }

    fun extractMetadata(context: Context, uri: Uri, filePathHint: String? = null): ExtractedVideoMetadata {
        val probe = extractTracksWithVideoMime(context, uri, filePathHint)
        val tracksAudio = probe.audioTracks
        val tracksSubtitles = probe.subtitleTracks
        val retriever = MediaMetadataRetriever()
        return try {
            var dataSourceSet = false
            val resolvedPath = resolveReadablePathFromUri(context, uri, filePathHint)
            if (!resolvedPath.isNullOrBlank()) {
                try {
                    retriever.setDataSource(resolvedPath)
                    dataSourceSet = true
                } catch (_: Exception) {}
            }

            if (!dataSourceSet && uri.scheme == "content") {
                try {
                    retriever.setDataSource(context, uri)
                    dataSourceSet = true
                } catch (_: Exception) {
                    try {
                        context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                            retriever.setDataSource(pfd.fileDescriptor)
                            dataSourceSet = true
                        }
                    } catch (e2: Exception) {
                        e2.printStackTrace()
                    }
                }
            } else if (!dataSourceSet && (uri.scheme == "file" || uri.scheme == null)) {
                val path = uri.path ?: uri.toString()
                if (File(path).exists()) {
                    retriever.setDataSource(path)
                    dataSourceSet = true
                }
            }

            if (!dataSourceSet) {
                retriever.setDataSource(context, uri)
            }

            val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            val widthStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
            val heightStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
            val rotationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)
            val bitrateStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)
            val hasAudioStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO)
            val mimeType = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE) ?: "video/mp4"

            val computedHasAudio = if (tracksAudio.isNotEmpty()) {
                true
            } else {
                hasAudioStr?.equals("no", ignoreCase = true) != true && hasAudioStr != null
            }

            val finalDuration = durationStr?.toLongOrNull()?.takeIf { it > 0 } ?: probe.durationMs
            val finalWidth = widthStr?.toIntOrNull()?.takeIf { it > 0 } ?: probe.width
            val finalHeight = heightStr?.toIntOrNull()?.takeIf { it > 0 } ?: probe.height
            val finalRotation = rotationStr?.toIntOrNull() ?: probe.rotation
            val finalBitrate = bitrateStr?.toLongOrNull()?.takeIf { it > 0 } ?: probe.bitrate

            ExtractedVideoMetadata(
                durationMs = finalDuration,
                width = finalWidth,
                height = finalHeight,
                rotation = finalRotation,
                bitrate = finalBitrate,
                hasAudio = computedHasAudio,
                mimeType = mimeType,
                videoMimeType = probe.videoMimeType,
                audioTracks = tracksAudio,
                subtitleTracks = tracksSubtitles
            )
        } catch (e: Exception) {
            e.printStackTrace()
            ExtractedVideoMetadata(
                durationMs = probe.durationMs,
                width = probe.width,
                height = probe.height,
                rotation = probe.rotation,
                bitrate = probe.bitrate,
                audioTracks = tracksAudio,
                subtitleTracks = tracksSubtitles,
                videoMimeType = probe.videoMimeType,
                hasAudio = tracksAudio.isNotEmpty()
            )
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {}
        }
    }

    fun extractMetadata(filePath: String): ExtractedVideoMetadata {
        val file = File(filePath)
        if (!file.exists()) return ExtractedVideoMetadata()
        val probe = extractTracksWithVideoMime(filePath)
        val tracksAudio = probe.audioTracks
        val tracksSubtitles = probe.subtitleTracks
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(filePath)
            val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            val widthStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
            val heightStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
            val rotationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)
            val bitrateStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)
            val hasAudioStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO)
            val mimeType = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE) ?: "video/mp4"

            val computedHasAudio = if (tracksAudio.isNotEmpty()) {
                true
            } else {
                hasAudioStr?.equals("no", ignoreCase = true) != true && hasAudioStr != null
            }

            val finalDuration = durationStr?.toLongOrNull()?.takeIf { it > 0 } ?: probe.durationMs
            val finalWidth = widthStr?.toIntOrNull()?.takeIf { it > 0 } ?: probe.width
            val finalHeight = heightStr?.toIntOrNull()?.takeIf { it > 0 } ?: probe.height
            val finalRotation = rotationStr?.toIntOrNull() ?: probe.rotation
            val finalBitrate = bitrateStr?.toLongOrNull()?.takeIf { it > 0 } ?: probe.bitrate

            ExtractedVideoMetadata(
                durationMs = finalDuration,
                width = finalWidth,
                height = finalHeight,
                rotation = finalRotation,
                bitrate = finalBitrate,
                hasAudio = computedHasAudio,
                mimeType = mimeType,
                videoMimeType = probe.videoMimeType,
                audioTracks = tracksAudio,
                subtitleTracks = tracksSubtitles
            )
        } catch (e: Exception) {
            e.printStackTrace()
            ExtractedVideoMetadata(
                durationMs = probe.durationMs,
                width = probe.width,
                height = probe.height,
                rotation = probe.rotation,
                bitrate = probe.bitrate,
                audioTracks = tracksAudio,
                subtitleTracks = tracksSubtitles,
                videoMimeType = probe.videoMimeType,
                hasAudio = tracksAudio.isNotEmpty()
            )
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {}
        }
    }
}
