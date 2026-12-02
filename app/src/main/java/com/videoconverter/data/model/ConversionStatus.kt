package com.videoconverter.data.model

enum class ConversionStatus {
    IDLE,
    PENDING,
    RUNNING,
    PAUSED,
    COMPLETED,
    FAILED,
    CANCELLED
}
