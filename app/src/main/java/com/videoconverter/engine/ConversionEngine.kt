package com.videoconverter.engine

import android.content.Context
import android.net.Uri
import com.videoconverter.data.local.AppDatabase
import com.videoconverter.data.local.entity.HistoryEntity
import com.videoconverter.data.model.ConversionStatus
import com.videoconverter.data.model.ConversionTask
import com.videoconverter.util.FileUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object ConversionEngine {

    suspend fun runConversion(
        context: Context,
        task: ConversionTask,
        onProgressUpdate: (ConversionTask) -> Unit
    ): ConversionTask = withContext(Dispatchers.IO) {
        var currentTask = task.copy(status = ConversionStatus.RUNNING, currentOperation = "Preparing files...")
        onProgressUpdate(currentTask)

        var tempInputFile: File? = null
        var tempTrimmedFile: File? = null
        val tempMergeFiles = mutableListOf<File>()
        var tempAudioFile: File? = null
        var tempSubtitleFile: File? = null
        var tempArtworkFile: File? = null
        var stagingFile: File? = null
        var finalOutputFile: File? = null

        try {
            // Strict Runtime Security Integrity Verification
            com.videoconverter.security.SecurityGuard.verifyOrThrow(context)

            val isAudio = task.config.isAudioExtraction || task.config.isAudioConverterMode || task.config.format.isAudioOnly
            val isMerge = task.config.isMergeMode && task.config.mergeClips.size >= 2
            val trimCfg = task.config.trimConfig
            val isTrimRequested = !isMerge && trimCfg.isEnabled &&
                (trimCfg.startMs > 0 || (trimCfg.endMs > 0 && trimCfg.endMs > trimCfg.startMs))

            val outputSuffix = when {
                isMerge -> "merged"
                isTrimRequested && task.config.isCompressionMode -> "trimmed_compressed"
                isTrimRequested && task.config.isAudioConverterMode -> "trimmed_master"
                isTrimRequested && isAudio -> "trimmed_audio"
                isTrimRequested -> "trimmed"
                task.config.isCompressionMode -> "compressed"
                task.config.isAudioConverterMode -> "master"
                isAudio -> "audio"
                else -> "converted"
            }

            // Prepare staging output file in app-private cache
            val stagingDir = File(context.cacheDir, "conversion_staging").apply {
                if (!exists()) mkdirs()
            }
            stagingFile = File(stagingDir, "staging_${System.currentTimeMillis()}_${task.id.take(8)}.${task.config.format.extension}")

            val targetPublicDir = FileUtils.getOutputDirectory(context, isAudio = isAudio)
            val candidateFile = FileUtils.generateOutputFile(
                outputDir = targetPublicDir,
                baseName = task.inputFileName,
                extension = task.config.format.extension,
                suffix = outputSuffix
            )

            // Resolve cover artwork if attached in Audio Converter
            var effectiveConfig = task.config
            val artworkUriStr = task.config.audioMetadata.artworkUri
            if (!artworkUriStr.isNullOrBlank()) {
                val artUri = Uri.parse(artworkUriStr)
                tempArtworkFile = FileUtils.copyUriToTempFile(context, artUri, "cover_artwork.jpg")
                if (tempArtworkFile != null && tempArtworkFile.exists()) {
                    effectiveConfig = effectiveConfig.copy(
                        audioMetadata = effectiveConfig.audioMetadata.copy(
                            artworkPath = tempArtworkFile.absolutePath
                        )
                    )
                }
            }

            val commandArgs: List<String>
            var durationMs: Long
            val resolution: String
            val primaryInputPathForHistory: String

            if (isMerge) {
                currentTask = currentTask.copy(
                    outputPath = candidateFile.absolutePath,
                    currentOperation = "Preparing ${task.config.mergeClips.size} clips for merge..."
                )
                onProgressUpdate(currentTask)

                val resolvedClipPaths = mutableListOf<String>()
                var totalClipDuration = 0L

                for ((index, clip) in task.config.mergeClips.withIndex()) {
                    val clipUri = Uri.parse(clip.uri)
                    val isDirect = clip.path.isNotBlank() &&
                        !clip.path.startsWith("/storage/emulated") &&
                        File(clip.path).canRead()

                    val localPath = if (isDirect) {
                        clip.path
                    } else {
                        val copied = FileUtils.copyUriToTempFile(context, clipUri, "merge_${index}_${clip.displayName}")
                        if (copied != null) {
                            tempMergeFiles.add(copied)
                            copied.absolutePath
                        } else {
                            return@withContext currentTask.copy(
                                status = ConversionStatus.FAILED,
                                errorMessage = "Failed to read clip: ${clip.displayName}"
                            ).also { onProgressUpdate(it) }
                        }
                    }
                    resolvedClipPaths.add(localPath)
                    totalClipDuration += if (clip.durationMs > 0) clip.durationMs else 5000L
                }

                durationMs = if (totalClipDuration > 0) totalClipDuration else task.inputDurationMs
                resolution = if (isAudio) "Audio Merge" else task.inputResolution
                primaryInputPathForHistory = resolvedClipPaths.firstOrNull() ?: task.inputPath

                commandArgs = FFmpegCommandBuilder.buildMerge(
                    inputPaths = resolvedClipPaths,
                    outputPath = stagingFile.absolutePath,
                    config = effectiveConfig
                )
            } else {
                // Single / Batch item conversion
                val inputUri = Uri.parse(task.inputUri)
                var metadata = if (inputUri.scheme == "content" || task.inputPath.isNotBlank()) {
                    VideoMetadataHelper.extractMetadata(context, inputUri, task.inputPath)
                } else {
                    ExtractedVideoMetadata()
                }

                durationMs = if (task.inputDurationMs > 0) task.inputDurationMs else metadata.durationMs
                resolution = if (task.inputResolution.isNotBlank() && task.inputResolution != "Unknown") {
                    task.inputResolution
                } else {
                    metadata.resolutionLabel
                }

                currentTask = currentTask.copy(
                    inputDurationMs = durationMs,
                    inputResolution = resolution,
                    currentOperation = "Preparing input file..."
                )
                onProgressUpdate(currentTask)

                val isDirectlyReadable = task.inputPath.isNotBlank() &&
                    !task.inputPath.startsWith("/storage/emulated") &&
                    File(task.inputPath).canRead()

                val inputPath = if (isDirectlyReadable) {
                    task.inputPath
                } else {
                    tempInputFile = FileUtils.copyUriToTempFile(context, inputUri, task.inputFileName)
                    tempInputFile?.absolutePath ?: run {
                        return@withContext currentTask.copy(
                            status = ConversionStatus.FAILED,
                            errorMessage = "Failed to access media file from storage"
                        ).also { onProgressUpdate(it) }
                    }
                }
                if (metadata.audioTracks.isEmpty() && File(inputPath).canRead()) {
                    val localMeta = VideoMetadataHelper.extractMetadata(inputPath)
                    if (localMeta.audioTracks.isNotEmpty() || localMeta.width > 0) {
                        metadata = localMeta
                    }
                }
                primaryInputPathForHistory = inputPath

                currentTask = currentTask.copy(
                    outputPath = candidateFile.absolutePath,
                    currentOperation = if (isAudio) "Converting audio..." else "Converting video..."
                )
                onProgressUpdate(currentTask)

                // Resolve external audio track if added
                val externalAudioUriStr = task.config.audioTrackConfig.externalAudioUri
                val resolvedAudioPath = if (!externalAudioUriStr.isNullOrBlank()) {
                    val audioUri = Uri.parse(externalAudioUriStr)
                    if (audioUri.scheme == "content") {
                        tempAudioFile = FileUtils.copyUriToTempFile(
                            context,
                            audioUri,
                            task.config.audioTrackConfig.externalAudioName ?: "external_audio_track"
                        )
                        tempAudioFile?.absolutePath
                    } else if (task.config.audioTrackConfig.externalAudioPath?.isNotBlank() == true && File(task.config.audioTrackConfig.externalAudioPath).canRead()) {
                        task.config.audioTrackConfig.externalAudioPath
                    } else {
                        tempAudioFile = FileUtils.copyUriToTempFile(
                            context,
                            audioUri,
                            task.config.audioTrackConfig.externalAudioName ?: "external_audio_track"
                        )
                        tempAudioFile?.absolutePath
                    }
                } else if (!task.config.audioTrackConfig.externalAudioPath.isNullOrBlank() && File(task.config.audioTrackConfig.externalAudioPath).canRead()) {
                    task.config.audioTrackConfig.externalAudioPath
                } else {
                    null
                }

                // Resolve external subtitle track if added
                val externalSubUriStr = task.config.subtitleTrackConfig.externalSubtitleUri
                val resolvedSubtitlePath = if (!externalSubUriStr.isNullOrBlank()) {
                    val subUri = Uri.parse(externalSubUriStr)
                    if (subUri.scheme == "content") {
                        tempSubtitleFile = FileUtils.copyUriToTempFile(
                            context,
                            subUri,
                            task.config.subtitleTrackConfig.externalSubtitleName ?: "subtitle_track.srt"
                        )
                        tempSubtitleFile?.absolutePath
                    } else if (task.config.subtitleTrackConfig.externalSubtitlePath?.isNotBlank() == true && File(task.config.subtitleTrackConfig.externalSubtitlePath).canRead()) {
                        task.config.subtitleTrackConfig.externalSubtitlePath
                    } else {
                        tempSubtitleFile = FileUtils.copyUriToTempFile(
                            context,
                            subUri,
                            task.config.subtitleTrackConfig.externalSubtitleName ?: "subtitle_track.srt"
                        )
                        tempSubtitleFile?.absolutePath
                    }
                } else if (!task.config.subtitleTrackConfig.externalSubtitlePath.isNullOrBlank() && File(task.config.subtitleTrackConfig.externalSubtitlePath).canRead()) {
                    task.config.subtitleTrackConfig.externalSubtitlePath
                } else {
                    null
                }

                if (resolvedAudioPath != null) {
                    effectiveConfig = effectiveConfig.copy(
                        audioTrackConfig = effectiveConfig.audioTrackConfig.copy(externalAudioPath = resolvedAudioPath)
                    )
                }
                if (resolvedSubtitlePath != null) {
                    effectiveConfig = effectiveConfig.copy(
                        subtitleTrackConfig = effectiveConfig.subtitleTrackConfig.copy(externalSubtitlePath = resolvedSubtitlePath)
                    )
                }

                var effectiveInputPath = inputPath
                var effectiveDurationMs = durationMs
                var effectiveMetadata = metadata

                // Check whether video filters / re-encoding (Social Aspect Ratio, Force Resolution, Rotation, Flip, Resolution, Speed, Deinterlace, Burn Subtitles) are active
                val hasVideoFiltersOrReencode = !isAudio && (
                    effectiveConfig.forceResolution != com.videoconverter.data.model.ForceResolutionPreset.OFF ||
                        effectiveConfig.aspectRatioPreset != com.videoconverter.data.model.AspectRatioPreset.ORIGINAL ||
                        effectiveConfig.videoRotation != com.videoconverter.data.model.VideoRotation.ROTATE_0 ||
                        effectiveConfig.flipHorizontal ||
                        effectiveConfig.flipVertical ||
                        effectiveConfig.resolution != com.videoconverter.data.model.VideoResolution.ORIGINAL ||
                        effectiveConfig.enableDeinterlace ||
                        kotlin.math.abs(effectiveConfig.videoSpeed - 1.0f) > 0.01f ||
                        (effectiveConfig.subtitleTrackConfig.hasExternalSubtitle && effectiveConfig.subtitleTrackConfig.burnIntoVideo) ||
                        effectiveConfig.videoCodec != com.videoconverter.data.model.VideoCodec.COPY
                    )

                // When video filters / Force Resolution / Rotation / re-encoding are active, perform single-pass trim + filter + encode
                // directly in FFmpegCommandBuilder.build (matching Video Converter Bot's build_ffmpeg_cmd), avoiding stream-copy keyframe loss!
                if (isTrimRequested && hasVideoFiltersOrReencode) {
                    val trimStartMs = trimCfg.startMs.coerceAtLeast(0L)
                    val trimEndMs = if (trimCfg.endMs > trimStartMs) trimCfg.endMs else durationMs
                    val trimmedDurationMs = (trimEndMs - trimStartMs).coerceAtLeast(500L)
                    effectiveDurationMs = trimmedDurationMs
                    effectiveMetadata = effectiveMetadata.copy(durationMs = trimmedDurationMs)
                    effectiveConfig = effectiveConfig.copy(
                        trimConfig = trimCfg.copy(
                            isEnabled = true,
                            startMs = trimStartMs,
                            endMs = trimEndMs
                        )
                    )
                } else if (isTrimRequested) {
                    val trimStartMs = trimCfg.startMs.coerceAtLeast(0L)
                    val trimEndMs = if (trimCfg.endMs > trimStartMs) trimCfg.endMs else durationMs
                    val trimmedDurationMs = (trimEndMs - trimStartMs).coerceAtLeast(500L)

                    currentTask = currentTask.copy(
                        inputDurationMs = trimmedDurationMs,
                        currentOperation = if (isAudio) "Trimming audio segment..." else "Trimming video segment...",
                        progressPercentage = 0
                    )
                    onProgressUpdate(currentTask)

                    val sourceExt = inputPath.substringAfterLast('.', if (isAudio) "m4a" else "mp4").lowercase()
                    val intermediateExt = if (isAudio) {
                        when (sourceExt) {
                            "mp3", "m4a", "flac", "wav", "ogg", "aac", "opus" -> sourceExt
                            else -> "m4a"
                        }
                    } else {
                        when (sourceExt) {
                            "mp4", "mkv", "mov", "avi", "webm" -> sourceExt
                            else -> "mp4"
                        }
                    }

                    var trimmedSegmentFile = File(
                        stagingDir,
                        "pre_trim_${System.currentTimeMillis()}_${task.id.take(6)}.$intermediateExt"
                    )

                    // 1. Fast lossless stream-copy trim attempt
                    val trimCmd = FFmpegCommandBuilder.buildTrim(
                        inputPath = inputPath,
                        outputPath = trimmedSegmentFile.absolutePath,
                        startMs = trimStartMs,
                        endMs = trimEndMs,
                        isAudio = isAudio,
                        useStreamCopy = true
                    )

                    var trimSuccess = FFmpegEngine.execute(
                        commandArgs = trimCmd,
                        totalDurationMs = trimmedDurationMs,
                        listener = object : ConversionProgressListener {
                            override fun onProgress(
                                percentage: Int,
                                processedDurationMs: Long,
                                totalDurationMs: Long,
                                elapsedSeconds: Long,
                                remainingSeconds: Long,
                                speed: String
                            ) {
                                val label = if (isAudio) "Trimming audio ($percentage%)..." else "Trimming video ($percentage%)..."
                                currentTask = currentTask.copy(
                                    progressPercentage = (percentage / 2).coerceIn(0, 49),
                                    currentOperation = label,
                                    speed = speed
                                )
                                onProgressUpdate(currentTask)
                            }
                            override fun onLog(message: String) {}
                        }
                    )

                    if (FFmpegEngine.isSessionCancelled()) {
                        try { trimmedSegmentFile.delete() } catch (ignored: Throwable) {}
                        return@withContext currentTask.copy(
                            status = ConversionStatus.CANCELLED,
                            errorMessage = "Trim cancelled",
                            currentOperation = "Conversion cancelled"
                        ).also { onProgressUpdate(it) }
                    }

                    // 2. Fallback to accurate universal intermediate trim if stream-copy failed
                    if (!trimSuccess || !trimmedSegmentFile.exists() || trimmedSegmentFile.length() == 0L) {
                        try { trimmedSegmentFile.delete() } catch (ignored: Throwable) {}
                        val fallbackExt = if (isAudio) "wav" else "mp4"
                        trimmedSegmentFile = File(
                            stagingDir,
                            "pre_trim_fb_${System.currentTimeMillis()}_${task.id.take(6)}.$fallbackExt"
                        )

                        val fallbackTrimCmd = FFmpegCommandBuilder.buildTrim(
                            inputPath = inputPath,
                            outputPath = trimmedSegmentFile.absolutePath,
                            startMs = trimStartMs,
                            endMs = trimEndMs,
                            isAudio = isAudio,
                            useStreamCopy = false
                        )

                        trimSuccess = FFmpegEngine.execute(
                            commandArgs = fallbackTrimCmd,
                            totalDurationMs = trimmedDurationMs,
                            listener = object : ConversionProgressListener {
                                override fun onProgress(
                                    percentage: Int,
                                    processedDurationMs: Long,
                                    totalDurationMs: Long,
                                    elapsedSeconds: Long,
                                    remainingSeconds: Long,
                                    speed: String
                                ) {
                                    val label = if (isAudio) "Trimming audio ($percentage%)..." else "Trimming video ($percentage%)..."
                                    currentTask = currentTask.copy(
                                        progressPercentage = (percentage / 2).coerceIn(0, 49),
                                        currentOperation = label,
                                        speed = speed
                                    )
                                    onProgressUpdate(currentTask)
                                }
                                override fun onLog(message: String) {}
                            }
                        )
                    }

                    if (FFmpegEngine.isSessionCancelled()) {
                        try { trimmedSegmentFile.delete() } catch (ignored: Throwable) {}
                        return@withContext currentTask.copy(
                            status = ConversionStatus.CANCELLED,
                            errorMessage = "Trim cancelled",
                            currentOperation = "Conversion cancelled"
                        ).also { onProgressUpdate(it) }
                    }

                    if (!trimSuccess || !trimmedSegmentFile.exists() || trimmedSegmentFile.length() == 0L) {
                        try { trimmedSegmentFile.delete() } catch (ignored: Throwable) {}
                        val err = FFmpegEngine.lastErrorMessage ?: "Failed to trim media segment"
                        return@withContext currentTask.copy(
                            status = ConversionStatus.FAILED,
                            errorMessage = err,
                            currentOperation = "Trim failed"
                        ).also { onProgressUpdate(it) }
                    }

                    tempTrimmedFile = trimmedSegmentFile
                    effectiveInputPath = trimmedSegmentFile.absolutePath
                    effectiveDurationMs = trimmedDurationMs

                    val probedTrimmed = VideoMetadataHelper.extractMetadata(effectiveInputPath)
                    effectiveMetadata = if (probedTrimmed.width > 0 || probedTrimmed.hasAudio) {
                        probedTrimmed.copy(
                            durationMs = if (probedTrimmed.durationMs > 0) probedTrimmed.durationMs else trimmedDurationMs
                        )
                    } else {
                        metadata.copy(durationMs = trimmedDurationMs)
                    }

                    // Disable trimConfig for Step 2 so conversion operates on the already-trimmed media
                    effectiveConfig = effectiveConfig.copy(
                        trimConfig = trimCfg.copy(isEnabled = false)
                    )
                }

                currentTask = currentTask.copy(
                    outputPath = candidateFile.absolutePath,
                    inputDurationMs = effectiveDurationMs,
                    currentOperation = if (isAudio) "Converting audio..." else "Converting video..."
                )
                onProgressUpdate(currentTask)

                commandArgs = FFmpegCommandBuilder.build(
                    inputPath = effectiveInputPath,
                    outputPath = stagingFile.absolutePath,
                    config = effectiveConfig,
                    inputMetadata = effectiveMetadata
                )
                durationMs = effectiveDurationMs
            }

            // Execute conversion
            val success = FFmpegEngine.execute(
                commandArgs = commandArgs,
                totalDurationMs = durationMs,
                listener = object : ConversionProgressListener {
                    override fun onProgress(
                        percentage: Int,
                        processedDurationMs: Long,
                        totalDurationMs: Long,
                        elapsedSeconds: Long,
                        remainingSeconds: Long,
                        speed: String
                    ) {
                        val actionLabel = when {
                            isMerge && isAudio -> "Merging audio ($percentage%)..."
                            isMerge -> "Merging videos ($percentage%)..."
                            isAudio -> "Converting audio ($percentage%)..."
                            else -> "Converting video ($percentage%)..."
                        }
                        currentTask = currentTask.copy(
                            progressPercentage = percentage,
                            processedDurationMs = processedDurationMs,
                            elapsedSeconds = elapsedSeconds,
                            remainingSeconds = remainingSeconds,
                            speed = speed,
                            currentOperation = actionLabel
                        )
                        onProgressUpdate(currentTask)
                    }

                    override fun onLog(message: String) {}
                }
            )

            if (success && stagingFile.exists() && stagingFile.length() > 0) {
                finalOutputFile = FileUtils.exportStagingFileToPublicStorage(
                    context = context,
                    stagingFile = stagingFile,
                    baseName = task.inputFileName,
                    extension = task.config.format.extension,
                    mimeType = task.config.format.mimeType,
                    isAudio = isAudio,
                    suffix = outputSuffix
                )

                val outputSizeBytes = if (finalOutputFile.exists() && finalOutputFile.length() > 0) {
                    finalOutputFile.length()
                } else {
                    stagingFile.length()
                }

                try { stagingFile.delete() } catch (ignored: Throwable) {}

                val historyItem = HistoryEntity(
                    originalFileName = task.inputFileName,
                    outputFileName = finalOutputFile.name,
                    inputPath = primaryInputPathForHistory,
                    outputPath = finalOutputFile.absolutePath,
                    format = task.config.format.displayName,
                    resolution = if (isAudio) {
                        if (task.config.audioChannelLayout.channelCount > 0) {
                            "Audio • ${task.config.audioChannelLayout.shortLabel}"
                        } else "Audio"
                    } else resolution,
                    videoCodec = if (isAudio) task.config.audioCodec.displayName else task.config.videoCodec.displayName,
                    durationMs = durationMs,
                    inputFileSizeBytes = task.inputFileSizeBytes,
                    outputFileSizeBytes = outputSizeBytes,
                    status = "COMPLETED",
                    thumbnailUri = task.inputUri
                )
                AppDatabase.getInstance(context).historyDao().insertHistory(historyItem)

                currentTask = currentTask.copy(
                    status = ConversionStatus.COMPLETED,
                    outputPath = finalOutputFile.absolutePath,
                    progressPercentage = 100,
                    outputSizeBytes = outputSizeBytes,
                    currentOperation = "Conversion Completed!",
                    completedAt = System.currentTimeMillis()
                )
            } else {
                try { stagingFile.delete() } catch (ignored: Throwable) {}
                val wasCancelled = FFmpegEngine.isSessionCancelled()
                val errorMsg = if (wasCancelled) {
                    "Conversion cancelled"
                } else {
                    FFmpegEngine.lastErrorMessage ?: "Conversion failed. Please try a different codec or quality preset."
                }
                val finalStatus = if (wasCancelled) ConversionStatus.CANCELLED else ConversionStatus.FAILED
                currentTask = currentTask.copy(
                    status = finalStatus,
                    errorMessage = errorMsg,
                    currentOperation = if (wasCancelled) "Conversion cancelled" else "Conversion failed"
                )
            }
        } catch (e: Throwable) {
            e.printStackTrace()
            try { stagingFile?.delete() } catch (ignored: Throwable) {}
            currentTask = currentTask.copy(
                status = ConversionStatus.FAILED,
                errorMessage = e.localizedMessage ?: e.message ?: "Unknown conversion error",
                currentOperation = "Failed"
            )
        } finally {
            try { tempInputFile?.delete() } catch (ignored: Throwable) {}
            try { tempTrimmedFile?.delete() } catch (ignored: Throwable) {}
            tempMergeFiles.forEach { try { it.delete() } catch (ignored: Throwable) {} }
            try { tempAudioFile?.delete() } catch (ignored: Throwable) {}
            try { tempSubtitleFile?.delete() } catch (ignored: Throwable) {}
            try { tempArtworkFile?.delete() } catch (ignored: Throwable) {}
            try { stagingFile?.delete() } catch (ignored: Throwable) {}
        }

        onProgressUpdate(currentTask)
        return@withContext currentTask
    }

    fun cancel() {
        FFmpegEngine.cancelActiveSession()
    }
}
