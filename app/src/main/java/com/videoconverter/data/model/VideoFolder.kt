package com.videoconverter.data.model

data class VideoFolder(
    val id: String,
    val name: String,
    val videoCount: Int,
    val firstVideoPath: String = ""
)
