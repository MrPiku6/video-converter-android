package com.videoconverter.ui.screens.completed

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.videoconverter.ui.components.GradientButton
import com.videoconverter.ui.components.GradientCard
import com.videoconverter.ui.components.VideoThumbnail
import com.videoconverter.ui.theme.AccentCyan
import com.videoconverter.ui.theme.AccentGreen
import com.videoconverter.ui.theme.BackgroundDark
import com.videoconverter.ui.theme.CardBackground
import com.videoconverter.ui.theme.CardBackgroundElevated
import com.videoconverter.ui.theme.CardBorderColor
import com.videoconverter.ui.theme.PrimaryGradient
import com.videoconverter.ui.theme.PurpleGradientStart
import com.videoconverter.ui.theme.TextPrimary
import com.videoconverter.ui.theme.TextSecondary
import com.videoconverter.util.FileUtils
import java.io.File

@Composable
fun ConversionCompletedScreen(
    onBack: () -> Unit,
    onConvertAnother: () -> Unit,
    onPlayVideo: (uri: String, title: String) -> Unit,
    viewModel: ConversionCompletedViewModel = viewModel()
) {
    val context = LocalContext.current
    val task by viewModel.completedTask.collectAsState()
    val batchTotalCount by viewModel.batchTotalCount.collectAsState()
    val batchSuccessCount by viewModel.batchSuccessCount.collectAsState()
    val displayCount = if (batchSuccessCount > 0) batchSuccessCount else batchTotalCount
    val isBatch = displayCount > 1

    var animatedIn by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { animatedIn = true }

    val scale by animateFloatAsState(
        targetValue = if (animatedIn) 1f else 0.4f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "SuccessScale"
    )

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
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Success Animation Graphic (Glowing Mint Checkmark with Stars)
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .scale(scale)
            ) {
                // Outer Glow ring
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(AccentCyan.copy(alpha = 0.15f))
                        .align(Alignment.Center)
                )

                // Middle Circle
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(AccentCyan.copy(alpha = 0.35f))
                        .align(Alignment.Center)
                )

                // Inner Teal Circle with Checkmark
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2DD4BF))
                        .align(Alignment.Center),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Success",
                        tint = BackgroundDark,
                        modifier = Modifier.size(34.dp)
                    )
                }

                // Star sparkle top right
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Color(0xFF67E8F9),
                    modifier = Modifier
                        .size(20.dp)
                        .align(Alignment.TopEnd)
                )
                // Star sparkle bottom left
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Color(0xFF67E8F9),
                    modifier = Modifier
                        .size(16.dp)
                        .align(Alignment.BottomStart)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 3. Title
            Text(
                text = if (isBatch) "Batch Conversion Completed!" else "Conversion Completed!",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            if (isBatch) {
                Spacer(modifier = Modifier.height(4.dp))
                val summaryText = if (batchSuccessCount in 1 until batchTotalCount) {
                    "$batchSuccessCount of $batchTotalCount files converted successfully"
                } else {
                    "All $displayCount files converted successfully"
                }
                Text(
                    text = summaryText,
                    fontSize = 14.sp,
                    color = TextSecondary,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // 4. Output Summary Card
            val outputFileName = File(task?.outputPath ?: "").name.ifEmpty { task?.inputFileName ?: "Output Video" }
            val outputSize = FileUtils.formatFileSize(task?.outputSizeBytes ?: 0L)
            val fmt = task?.config?.format?.displayName ?: "MP4"
            val res = task?.inputResolution ?: "1080p"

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
                        videoUriOrPath = task?.outputPath?.ifEmpty { task?.inputUri },
                        modifier = Modifier.size(width = 72.dp, height = 56.dp),
                        durationMs = task?.inputDurationMs ?: 0L,
                        cornerRadius = 10.dp
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = outputFileName,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        val fpsText = if ((task?.config?.frameRate ?: 0) > 0) "${task?.config?.frameRate} FPS" else ""
                        val isAudio = task?.config?.isAudioExtraction == true || task?.config?.format?.isAudioOnly == true
                        val summaryText = if (isAudio) {
                            "$fmt • Audio • $outputSize"
                        } else if (fpsText.isNotEmpty()) {
                            "$fmt • $res • $fpsText • $outputSize"
                        } else {
                            "$fmt • $res • $outputSize"
                        }
                        Text(
                            text = summaryText,
                            fontSize = 13.sp,
                            color = TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 5. Play Primary Gradient Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                GradientButton(
                    text = "Play",
                    icon = Icons.Default.PlayArrow,
                    onClick = {
                        val path = task?.outputPath ?: ""
                        onPlayVideo(path, outputFileName)
                    },
                    shape = RoundedCornerShape(16.dp),
                    height = 54.dp,
                    gradient = PrimaryGradient
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 6. Action Buttons Row: Open Folder & Share
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Open Folder
                GradientCard(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    backgroundColor = CardBackgroundElevated,
                    onClick = {
                        task?.outputPath?.let { FileUtils.openFolder(context, it) }
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Folder,
                            contentDescription = null,
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Open Folder",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    }
                }

                // Share
                GradientCard(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    backgroundColor = CardBackgroundElevated,
                    onClick = {
                        task?.outputPath?.let { FileUtils.shareFile(context, it) }
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Share",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 7. Saved Path Card with Copy Icon
            val isAudio = task?.config?.isAudioExtraction == true || task?.config?.format?.isAudioOnly == true
            val defaultPath = if (isAudio) "/storage/emulated/0/Music/VideoConverter" else "/storage/emulated/0/Movies/VideoConverter"
            val outputPath = task?.outputPath?.ifBlank { defaultPath } ?: defaultPath
            GradientCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(16.dp),
                backgroundBrush = com.videoconverter.ui.theme.CardGlassGradient
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Saved to", fontSize = 11.sp, color = TextSecondary)
                            Text(
                                text = outputPath,
                                fontSize = 12.sp,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("File Path", outputPath))
                            Toast.makeText(context, "Path copied to clipboard", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy Path",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 8. Convert Another Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, CardBorderColor, RoundedCornerShape(16.dp))
                        .clickable { onConvertAnother() },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Convert Another",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
