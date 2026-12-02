package com.videoconverter.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "conversion_history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val originalFileName: String,
    val outputFileName: String,
    val inputPath: String,
    val outputPath: String,
    val format: String,
    val resolution: String,
    val videoCodec: String,
    val durationMs: Long,
    val inputFileSizeBytes: Long,
    val outputFileSizeBytes: Long,
    val status: String, // COMPLETED, FAILED, CANCELLED
    val errorMessage: String? = null,
    val completedAt: Long = System.currentTimeMillis(),
    val thumbnailUri: String? = null
)
