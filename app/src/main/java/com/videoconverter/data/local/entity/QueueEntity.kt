package com.videoconverter.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "conversion_queue")
data class QueueEntity(
    @PrimaryKey
    val id: String,
    val inputUri: String,
    val inputPath: String,
    val inputFileName: String,
    val inputResolution: String,
    val inputDurationMs: Long,
    val inputFileSizeBytes: Long,
    val outputFormat: String,
    val resolution: String,
    val videoCodec: String,
    val qualityPreset: String,
    val customBitrateKbps: Int,
    val audioCodec: String,
    val audioBitrateKbps: Int,
    val frameRate: Int,
    val isHardwareAcceleration: Boolean,
    val customFfmpegArgs: String,
    val trimEnabled: Boolean,
    val trimStartMs: Long,
    val trimEndMs: Long,
    val isAudioExtraction: Boolean,
    val isCompressionMode: Boolean,
    val status: String,
    val progress: Int,
    val outputPath: String,
    val createdAt: Long = System.currentTimeMillis()
)
