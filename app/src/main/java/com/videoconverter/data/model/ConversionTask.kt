package com.videoconverter.data.model

import java.util.UUID

data class ConversionTask(
    val id: String = UUID.randomUUID().toString(),
    val inputUri: String,
    val inputPath: String,
    val inputFileName: String,
    val inputResolution: String,
    val inputDurationMs: Long,
    val inputFileSizeBytes: Long,
    val config: ConversionConfig,
    val status: ConversionStatus = ConversionStatus.PENDING,
    val progressPercentage: Int = 0,
    val currentOperation: String = "Queued",
    val processedDurationMs: Long = 0L,
    val elapsedSeconds: Long = 0L,
    val remainingSeconds: Long = 0L,
    val speed: String = "1.0x",
    val outputPath: String = "",
    val outputSizeBytes: Long = 0L,
    val errorMessage: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
)
