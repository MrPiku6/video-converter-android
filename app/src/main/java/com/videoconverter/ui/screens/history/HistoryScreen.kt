package com.videoconverter.ui.screens.history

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.videoconverter.ui.components.ConfirmDialog
import com.videoconverter.ui.components.GradientCard
import com.videoconverter.ui.components.HistoryItemCard
import com.videoconverter.ui.components.PremiumChip
import com.videoconverter.ui.theme.BackgroundDark
import com.videoconverter.ui.theme.CardBackground
import com.videoconverter.ui.theme.CardBackgroundElevated
import com.videoconverter.ui.theme.CardBorderColor
import com.videoconverter.ui.theme.LocalThemeIsDark
import com.videoconverter.ui.theme.PrimaryGradient
import com.videoconverter.ui.theme.PurpleGradientStart
import com.videoconverter.ui.theme.TextPrimary
import com.videoconverter.ui.theme.TextSecondary
import com.videoconverter.util.FileUtils

@Composable
fun HistoryScreen(
    onPlayVideo: (uri: String, title: String) -> Unit,
    viewModel: HistoryViewModel = viewModel()
) {
    val context = LocalContext.current
    val historyItems by viewModel.historyItems.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()
    var showClearDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Top App Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = PurpleGradientStart,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "History",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                if (historyItems.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .clickable { showClearDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Clear History",
                            tint = TextSecondary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // 2. Filter Chips (All, Completed, Processing, Failed)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HistoryFilterChip(
                    text = "All",
                    isSelected = selectedFilter == HistoryFilter.ALL,
                    onClick = { viewModel.setFilter(HistoryFilter.ALL) }
                )
                HistoryFilterChip(
                    text = "Completed",
                    isSelected = selectedFilter == HistoryFilter.COMPLETED,
                    onClick = { viewModel.setFilter(HistoryFilter.COMPLETED) }
                )
                HistoryFilterChip(
                    text = "Processing",
                    isSelected = selectedFilter == HistoryFilter.PROCESSING,
                    onClick = { viewModel.setFilter(HistoryFilter.PROCESSING) }
                )
                HistoryFilterChip(
                    text = "Failed",
                    isSelected = selectedFilter == HistoryFilter.FAILED,
                    onClick = { viewModel.setFilter(HistoryFilter.FAILED) }
                )
            }

            // 3. History List
            if (historyItems.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No history found",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Converted videos will be listed here",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    items(historyItems, key = { it.id }) { item ->
                        HistoryItemCard(
                            item = item,
                            onPlay = { onPlayVideo(item.outputPath, item.outputFileName) },
                            onShare = { FileUtils.shareFile(context, item.outputPath) },
                            onOpenFolder = { FileUtils.openFolder(context, item.outputPath) },
                            onDelete = { viewModel.deleteItem(item) },
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }
        }

        if (showClearDialog) {
            ConfirmDialog(
                title = "Clear History?",
                message = "Are you sure you want to remove all entries from history? Converted files on disk will not be deleted.",
                confirmText = "Clear All",
                onConfirm = {
                    showClearDialog = false
                    viewModel.clearAllHistory()
                },
                onDismiss = { showClearDialog = false }
            )
        }
    }
}

@Composable
private fun HistoryFilterChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    PremiumChip(
        text = text,
        isSelected = isSelected,
        onClick = onClick
    )
}
