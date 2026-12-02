package com.videoconverter.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.videoconverter.data.local.entity.HistoryEntity
import com.videoconverter.ui.theme.AccentGreen
import com.videoconverter.ui.theme.AccentRed
import com.videoconverter.ui.theme.CardBackgroundElevated
import com.videoconverter.ui.theme.CardBorderColor
import com.videoconverter.ui.theme.CardGlassGradient
import com.videoconverter.ui.theme.LocalThemeIsDark
import com.videoconverter.ui.theme.PurpleGradientStart
import com.videoconverter.ui.theme.TextPrimary
import com.videoconverter.ui.theme.TextSecondary
import com.videoconverter.util.FileUtils
import com.videoconverter.util.TimeUtils

@Composable
fun HistoryItemCard(
    item: HistoryEntity,
    onPlay: () -> Unit,
    onShare: () -> Unit,
    onOpenFolder: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showMenu by remember { mutableStateOf(false) }

    GradientCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        backgroundBrush = CardGlassGradient,
        onClick = onPlay
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Thumbnail with status indicator
            Box {
                VideoThumbnail(
                    videoUriOrPath = item.outputPath.ifEmpty { item.thumbnailUri },
                    modifier = Modifier.size(width = 72.dp, height = 56.dp),
                    durationMs = item.durationMs,
                    showPlayOverlay = true,
                    cornerRadius = 12.dp
                )

                // Status indicator pill
                val isSuccess = item.status == "COMPLETED"
                val dotColor = if (isSuccess) AccentGreen else AccentRed
                Box(
                    modifier = Modifier
                        .padding(5.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                        .border(1.5.dp, Color.Black, CircleShape)
                        .align(Alignment.BottomStart)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Details Column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = item.outputFileName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(3.dp))

                val sizeText = FileUtils.formatFileSize(item.outputFileSizeBytes)
                val isDark = LocalThemeIsDark.current
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PremiumBadge(
                        text = item.format.uppercase(),
                        accent = PurpleGradientStart,
                        compact = true
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = "${item.resolution} • $sizeText",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.height(3.dp))

                val relativeTime = TimeUtils.formatRelativeTime(item.completedAt)
                Text(
                    text = "${item.status.lowercase().replaceFirstChar { it.uppercase() }} • $relativeTime",
                    fontSize = 11.sp,
                    color = if (item.status == "COMPLETED") AccentGreen else AccentRed,
                    maxLines = 1
                )
            }

            // 3-dots overflow menu
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Options",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    modifier = Modifier
                        .background(CardBackgroundElevated)
                        .border(1.dp, CardBorderColor, RoundedCornerShape(12.dp))
                ) {
                    DropdownMenuItem(
                        text = { Text("Play", color = TextPrimary) },
                        leadingIcon = { Icon(Icons.Default.PlayArrow, null, tint = TextPrimary) },
                        onClick = {
                            showMenu = false
                            onPlay()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Share", color = TextPrimary) },
                        leadingIcon = { Icon(Icons.Default.Share, null, tint = TextPrimary) },
                        onClick = {
                            showMenu = false
                            onShare()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Open Location", color = TextPrimary) },
                        leadingIcon = { Icon(Icons.Default.Folder, null, tint = TextPrimary) },
                        onClick = {
                            showMenu = false
                            onOpenFolder()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete", color = AccentRed) },
                        leadingIcon = { Icon(Icons.Default.Delete, null, tint = AccentRed) },
                        onClick = {
                            showMenu = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}
