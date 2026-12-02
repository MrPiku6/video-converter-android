package com.videoconverter.ui.screens.progress

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.videoconverter.data.model.ConversionStatus
import com.videoconverter.ui.components.CircularProgressBar
import com.videoconverter.ui.components.ConfirmDialog
import com.videoconverter.ui.components.GradientButton
import com.videoconverter.ui.components.GradientCard
import com.videoconverter.ui.components.VideoThumbnail
import com.videoconverter.ui.theme.AccentRed
import com.videoconverter.ui.theme.BackgroundDark
import com.videoconverter.ui.theme.CardBackground
import com.videoconverter.ui.theme.CardBackgroundElevated
import com.videoconverter.ui.theme.CardBorderColor
import com.videoconverter.ui.theme.PurpleGradientMiddle
import com.videoconverter.ui.theme.PurpleGradientStart
import com.videoconverter.ui.theme.TextPrimary
import com.videoconverter.ui.theme.TextSecondary
import com.videoconverter.util.TimeUtils

@Composable
fun ConversionProgressScreen(
    onBack: () -> Unit,
    onConversionCompleted: () -> Unit,
    viewModel: ConversionProgressViewModel = viewModel()
) {
    val activeTask by viewModel.activeTask.collectAsState()
    val isProcessing by viewModel.isProcessing.collectAsState()
    val queuedTasks by viewModel.queuedTasks.collectAsState()
    val batchTotalCount by viewModel.batchTotalCount.collectAsState()
    val batchCurrentIndex by viewModel.batchCurrentIndex.collectAsState()
    val isBatch = batchTotalCount > 1
    var showCancelDialog by remember { mutableStateOf(false) }

    LaunchedEffect(activeTask?.status, isProcessing) {
        if (!isProcessing && activeTask?.status == ConversionStatus.COMPLETED) {
            onConversionCompleted()
        }
    }

    val task = activeTask

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // 1. Top App Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }

                Text(
                    text = if (isBatch) "Converting ($batchCurrentIndex/$batchTotalCount)..." else "Converting...",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Large Circular Progress Gauge (Center 62%)
            CircularProgressBar(
                progressPercentage = task?.progressPercentage ?: 0,
                subtitle = when (task?.status) {
                    ConversionStatus.FAILED -> "Conversion failed"
                    ConversionStatus.CANCELLED -> "Conversion cancelled"
                    ConversionStatus.COMPLETED -> if (isProcessing) "Moving to next video..." else "Conversion Completed!"
                    else -> task?.currentOperation ?: "Converting video..."
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            if (isBatch && isProcessing) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PurpleGradientStart.copy(alpha = 0.2f))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "Batch progress: Video $batchCurrentIndex of $batchTotalCount (${queuedTasks.size} in queue)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PurpleGradientStart
                    )
                }
            }

            if (task?.status == ConversionStatus.FAILED && !task?.errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = task?.errorMessage ?: "",
                    fontSize = 12.sp,
                    color = AccentRed,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // 3. File Info Card
            GradientCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(20.dp),
                backgroundBrush = com.videoconverter.ui.theme.CardGlassGradient
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VideoThumbnail(
                        videoUriOrPath = task?.inputUri,
                        modifier = Modifier.size(width = 68.dp, height = 54.dp),
                        durationMs = task?.inputDurationMs ?: 0L,
                        cornerRadius = 10.dp
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = task?.inputFileName ?: "Video",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        val fmt = task?.config?.format?.displayName ?: "MP4"
                        val res = task?.inputResolution ?: "1080p"
                        val codec = task?.config?.videoCodec?.displayName ?: "H.264"
                        val isAudio = task?.config?.isAudioExtraction == true || task?.config?.format?.isAudioOnly == true
                        val fpsText = if ((task?.config?.frameRate ?: 0) > 0) "${task?.config?.frameRate} FPS" else "Original FPS"
                        val infoText = if (isAudio) "$fmt • Audio" else "$fmt • $res • $fpsText • $codec"
                        Text(
                            text = infoText,
                            fontSize = 12.sp,
                            color = TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 4. Linear Progress Bar & Duration
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                LinearProgressIndicator(
                    progress = (task?.progressPercentage ?: 0) / 100f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = PurpleGradientStart,
                    trackColor = CardBackgroundElevated
                )

                Spacer(modifier = Modifier.height(8.dp))

                val processed = TimeUtils.formatDuration(task?.processedDurationMs ?: 0L)
                val total = TimeUtils.formatDuration(task?.inputDurationMs ?: 0L)
                Text(
                    text = "$processed / $total",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 5. Stats Row: Elapsed & Remaining & Speed
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Elapsed Card
                GradientCard(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    backgroundBrush = com.videoconverter.ui.theme.CardGlassGradient
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = PurpleGradientMiddle,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Elapsed", fontSize = 11.sp, color = TextSecondary)
                            Text(
                                text = TimeUtils.formatSeconds(task?.elapsedSeconds ?: 0L),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                    }
                }

                // Remaining Card
                GradientCard(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    backgroundBrush = com.videoconverter.ui.theme.CardGlassGradient
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.HourglassEmpty,
                            contentDescription = null,
                            tint = PurpleGradientMiddle,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Remaining", fontSize = 11.sp, color = TextSecondary)
                            Text(
                                text = TimeUtils.formatSeconds(task?.remainingSeconds ?: 0L),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 6. Action Button (Cancel when running, Go Back when finished/failed/cancelled)
            val isFinished = !isProcessing && (
                task?.status == ConversionStatus.FAILED ||
                task?.status == ConversionStatus.CANCELLED ||
                task?.status == ConversionStatus.COMPLETED
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                if (isFinished) {
                    GradientButton(
                        text = "Go Back",
                        onClick = onBack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, AccentRed.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                            .clickable { showCancelDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Cancel,
                                contentDescription = "Cancel",
                                tint = AccentRed,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Cancel",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AccentRed
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 7. Tip Card at Bottom
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Lightbulb,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Keep the app open for better performance and stability.",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    lineHeight = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Cancel Confirmation Dialog
        if (showCancelDialog) {
            ConfirmDialog(
                title = "Cancel Conversion?",
                message = "Are you sure you want to stop this conversion? Partially converted files will be discarded.",
                confirmText = "Stop Conversion",
                onConfirm = {
                    showCancelDialog = false
                    viewModel.cancelConversion()
                    onBack()
                },
                onDismiss = { showCancelDialog = false }
            )
        }
    }
}
