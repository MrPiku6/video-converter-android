package com.videoconverter.data.model

import android.net.Uri

data class VideoItem(
    val id: Long,
    val uri: Uri,
    val path: String,
    val displayName: String,
    val durationMs: Long,
    val sizeBytes: Long,
    val width: Int,
    val height: Int,
    val dateModified: Long,
    val mimeType: String,
    val bucketName: String = "",
    val bucketId: String = ""
) {
    val resolutionLabel: String
        get() = if (width > 0 && height > 0) "${width}×${height}" else "Unknown"

    val isPortrait: Boolean
        get() = height > width
}
