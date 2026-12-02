package com.videoconverter.engine

import android.util.Log
import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.FFmpegSession
import com.arthenica.ffmpegkit.ReturnCode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean

interface ConversionProgressListener {
    fun onProgress(
        percentage: Int,
        processedDurationMs: Long,
        totalDurationMs: Long,
        elapsedSeconds: Long,
        remainingSeconds: Long,
        speed: String
    )
    fun onLog(message: String)
}

object FFmpegEngine {

    private const val TAG = "FFmpegEngine"
    private var activeSessionId: Long? = null
    private val isCancelled = AtomicBoolean(false)

    var lastErrorMessage: String? = null
        private set

    fun isSessionCancelled(): Boolean = isCancelled.get()

    suspend fun execute(
        commandArgs: List<String>,
        totalDurationMs: Long,
        listener: ConversionProgressListener
    ): Boolean = withContext(Dispatchers.IO) {
        isCancelled.set(false)
        lastErrorMessage = null
        val startTime = System.currentTimeMillis()
        val commandString = FFmpegCommandBuilder.toCommandString(commandArgs)

        Log.d(TAG, "Executing FFmpeg command: $commandString")

        try {
            var executionSuccess = false

            // Run using executeWithArgumentsAsync to preserve exact token boundaries and avoid quoting issues
            val session: FFmpegSession = FFmpegKit.executeWithArgumentsAsync(
                commandArgs.toTypedArray(),
                { completedSession ->
                    try {
                        val returnCode = completedSession.returnCode
                        executionSuccess = ReturnCode.isSuccess(returnCode)
                        Log.d(TAG, "FFmpeg finished with return code: $returnCode (success=$executionSuccess)")
                    } catch (t: Throwable) {
                        Log.e(TAG, "Error in session completion callback", t)
                    }
                },
                { log ->
                    try {
                        log?.message?.let { listener.onLog(it) }
                    } catch (t: Throwable) {
                        // ignore log callback error
                    }
                },
                { statistics ->
                    try {
                        if (isCancelled.get() || statistics == null) return@executeWithArgumentsAsync

                        val timeMs = statistics.time.toLong()
                        val speedVal = statistics.speed
                        val speedStr = String.format(java.util.Locale.US, "%.1fx", if (speedVal > 0) speedVal else 1.0)

                        val percentage = if (totalDurationMs > 0 && timeMs > 0) {
                            ((timeMs.toDouble() / totalDurationMs.toDouble()) * 100).toInt().coerceIn(0, 99)
                        } else {
                            0
                        }

                        val elapsedSec = (System.currentTimeMillis() - startTime) / 1000
                        val remainingSec = if (percentage > 0 && speedVal > 0.05) {
                            val remainingMs = ((totalDurationMs - timeMs) / speedVal).toLong()
                            (remainingMs / 1000).coerceAtLeast(0L)
                        } else if (percentage > 0) {
                            ((elapsedSec * (100 - percentage)) / percentage).coerceAtLeast(0L)
                        } else {
                            0L
                        }

                        listener.onProgress(
                            percentage = percentage,
                            processedDurationMs = timeMs,
                            totalDurationMs = totalDurationMs,
                            elapsedSeconds = elapsedSec,
                            remainingSeconds = remainingSec,
                            speed = speedStr
                        )
                    } catch (t: Throwable) {
                        Log.e(TAG, "Error in statistics callback", t)
                    }
                }
            )

            activeSessionId = session.sessionId

            // Wait for session to finish
            while (session.state == com.arthenica.ffmpegkit.SessionState.CREATED ||
                session.state == com.arthenica.ffmpegkit.SessionState.RUNNING) {
                if (isCancelled.get()) {
                    session.cancel()
                    break
                }
                kotlinx.coroutines.delay(100)
            }

            activeSessionId = null

            if (isCancelled.get()) {
                Log.d(TAG, "FFmpeg session was cancelled by user")
                return@withContext false
            }

            val returnCode = session.returnCode
            val isSuccess = ReturnCode.isSuccess(returnCode)

            if (!isSuccess) {
                val logsList = try { session.logs } catch (t: Throwable) { null }
                val errorLog = logsList?.reversed()?.firstOrNull { log ->
                    val msg = log.message.trim()
                    msg.contains("Unknown encoder", ignoreCase = true) ||
                    msg.contains("Error", ignoreCase = true) ||
                    msg.contains("Invalid", ignoreCase = true) ||
                    msg.contains("Could not", ignoreCase = true) ||
                    msg.contains("not supported", ignoreCase = true) ||
                    msg.contains("Conversion failed", ignoreCase = true) ||
                    msg.contains("Operation not permitted", ignoreCase = true) ||
                    msg.contains("Permission denied", ignoreCase = true) ||
                    msg.contains("No such file", ignoreCase = true)
                }?.message?.trim()

                val failTrace = try { session.failStackTrace } catch (t: Throwable) { null }
                val allLogs = try { session.allLogsAsString } catch (t: Throwable) { null }

                lastErrorMessage = when {
                    !errorLog.isNullOrBlank() -> {
                        // Strip internal memory pointers like [vost#0:0 @ 0xb400007c16aafa00]
                        errorLog.replace("\\[[^\\]]+@[^\\]]+\\]\\s*".toRegex(), "")
                    }
                    !failTrace.isNullOrBlank() -> failTrace
                    !allLogs.isNullOrBlank() -> allLogs.takeLast(200).trim()
                    else -> "FFmpeg exited with error code ${returnCode?.value ?: -1}"
                }
                Log.e(TAG, "FFmpeg failed: $lastErrorMessage")
            }

            return@withContext isSuccess
        } catch (e: Throwable) {
            Log.e(TAG, "Error executing FFmpeg: ${e.message}", e)
            lastErrorMessage = e.message ?: "FFmpeg execution error"
            activeSessionId = null
            return@withContext false
        }
    }

    fun cancelActiveSession() {
        isCancelled.set(true)
        activeSessionId?.let { id ->
            try {
                FFmpegKit.cancel(id)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to cancel session $id: ${e.message}")
            }
        }
        activeSessionId = null
    }

    fun isRunning(): Boolean {
        return activeSessionId != null && !isCancelled.get()
    }
}
