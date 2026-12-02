package com.videoconverter.ui.screens.queue

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.videoconverter.data.model.ConversionStatus
import com.videoconverter.data.model.ConversionTask
import com.videoconverter.ui.components.ConfirmDialog
import com.videoconverter.ui.components.GradientCard
import com.videoconverter.ui.components.VideoThumbnail
import com.videoconverter.ui.theme.AccentRed
import com.videoconverter.ui.theme.BackgroundDark
import com.videoconverter.ui.theme.CardBackground
import com.videoconverter.ui.theme.CardBackgroundElevated
import com.videoconverter.ui.theme.PurpleGradientMiddle
import com.videoconverter.ui.theme.PurpleGradientStart
import com.videoconverter.ui.theme.TextPrimary
import com.videoconverter.ui.theme.TextSecondary
import com.videoconverter.util.FileUtils

@Composable
fun QueueScreen(
    onNavigateToProgress: () -> Unit,
    viewModel: QueueViewModel = viewModel()
) {
    val activeTask by viewModel.activeTask.collectAsState()
    val queue by viewModel.queuedTasks.collectAsState()
    var taskToRemove by remember { mutableStateOf<ConversionTask?>(null) }
    var showCancelActiveDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .statusBarsPadding()
    ) {
        // 1. Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Sync,
                contentDescription = null,
                tint = PurpleGradientStart,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Conversion Queue",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            // Active task section
            if (activeTask != null && activeTask?.status == ConversionStatus.RUNNING) {
                item {
                    Text(
                        text = "Active Conversion",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PurpleGradientStart,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    val task = activeTask!!
                    GradientCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToProgress() },
                        shape = RoundedCornerShape(18.dp),
                        backgroundBrush = com.videoconverter.ui.theme.CardGlassGradient
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                VideoThumbnail(
                                    videoUriOrPath = task.inputUri,
                                    modifier = Modifier.size(width = 60.dp, height = 48.dp),
                                    cornerRadius = 10.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.inputFileName,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "${task.config.format.displayName} • ${task.progressPercentage}%",
                                        fontSize = 12.sp,
                                        color = PurpleGradientMiddle
                                    )
                                }
                                IconButton(onClick = { showCancelActiveDialog = true }) {
                                    Icon(Icons.Default.Cancel, "Cancel", tint = AccentRed)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = task.progressPercentage / 100f,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = PurpleGradientStart,
                                trackColor = CardBackgroundElevated
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                }
            }

            // Pending Queue Items
            item {
                Text(
                    text = "Upcoming Tasks (${queue.size})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            if (queue.isEmpty()) {
                item {
                    GradientCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        shape = RoundedCornerShape(18.dp),
                        backgroundBrush = com.videoconverter.ui.theme.CardGlassGradient
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.HourglassTop,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Queue is empty",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Added batch conversions will appear here",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            } else {
                items(queue, key = { it.id }) { task ->
                    GradientCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(16.dp),
                        backgroundBrush = com.videoconverter.ui.theme.CardGlassGradient
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            VideoThumbnail(
                                videoUriOrPath = task.inputUri,
                                modifier = Modifier.size(width = 54.dp, height = 44.dp),
                                cornerRadius = 8.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = task.inputFileName,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${task.config.format.displayName} • ${FileUtils.formatFileSize(task.inputFileSizeBytes)}",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                            IconButton(onClick = { taskToRemove = task }) {
                                Icon(Icons.Default.Close, "Remove", tint = TextSecondary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }

        // Dialog: Confirm remove queued task
        taskToRemove?.let { task ->
            ConfirmDialog(
                title = "Remove from Queue?",
                message = "Are you sure you want to remove \"${task.inputFileName}\" from the conversion queue?",
                confirmText = "Remove",
                dismissText = "Cancel",
                confirmColor = AccentRed,
                onConfirm = {
                    viewModel.removeQueuedTask(task.id)
                    taskToRemove = null
                },
                onDismiss = {
                    taskToRemove = null
                }
            )
        }

        // Dialog: Confirm cancel active conversion
        if (showCancelActiveDialog && activeTask != null) {
            ConfirmDialog(
                title = "Cancel Active Conversion?",
                message = "Are you sure you want to stop converting \"${activeTask?.inputFileName}\"?${if (queue.isNotEmpty()) " The next queued video will start automatically." else ""}",
                confirmText = "Stop Conversion",
                dismissText = "Keep Converting",
                confirmColor = AccentRed,
                onConfirm = {
                    showCancelActiveDialog = false
                    viewModel.cancelActiveTask()
                },
                onDismiss = {
                    showCancelActiveDialog = false
                }
            )
        }
    }
}
