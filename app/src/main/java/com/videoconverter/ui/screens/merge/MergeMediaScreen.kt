package com.videoconverter.ui.screens.merge

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.CallMerge
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.SurroundSound
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.videoconverter.ads.ProFeature
import com.videoconverter.ads.ProFeatureManager
import com.videoconverter.ui.components.PremiumChip
import com.videoconverter.ui.components.WatchRewardedAdDialog
import com.videoconverter.ui.components.PremiumBadge
import com.videoconverter.data.model.AudioChannelLayout
import com.videoconverter.data.model.AudioCodec
import com.videoconverter.data.model.OutputFormat
import com.videoconverter.data.model.QualityPreset
import com.videoconverter.data.model.VideoItem
import com.videoconverter.data.model.VideoResolution
import com.videoconverter.ui.components.GradientButton
import com.videoconverter.ui.components.GradientCard
import com.videoconverter.ui.components.PremiumFormatTile
import com.videoconverter.ui.components.VideoThumbnail
import com.videoconverter.ui.theme.AccentCyan
import com.videoconverter.ui.theme.AccentGold
import com.videoconverter.ui.theme.AccentGreen
import com.videoconverter.ui.theme.AccentRed
import com.videoconverter.ui.theme.BackgroundDark
import com.videoconverter.ui.theme.BlueGradientEnd
import com.videoconverter.ui.theme.CardBackground
import com.videoconverter.ui.theme.CardBackgroundElevated
import com.videoconverter.ui.theme.CardBorderColor
import com.videoconverter.ui.theme.CardGlassGradient
import com.videoconverter.ui.theme.PrimaryGradient
import com.videoconverter.ui.theme.PurpleGradientStart
import com.videoconverter.ui.theme.TextPrimary
import com.videoconverter.ui.theme.TextSecondary
import com.videoconverter.util.FileUtils
import com.videoconverter.util.TimeUtils

@Composable
fun MergeMediaScreen(
    initialVideoItem: VideoItem,
    mode: String,
    onBack: () -> Unit,
    onStartConversion: () -> Unit,
    viewModel: MergeMediaViewModel = viewModel()
) {
    val clips by viewModel.clips.collectAsState()
    val isAudioMerge by viewModel.isAudioMerge.collectAsState()
    val config by viewModel.config.collectAsState()
    var pendingMergeFeatures by remember { mutableStateOf<List<ProFeature>?>(null) }

    LaunchedEffect(initialVideoItem, mode) {
        viewModel.init(initialVideoItem, mode)
    }

    val addClipsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            viewModel.addExternalUris(uris)
        }
    }

    val totalDurationMs = clips.sumOf { it.durationMs }
    val totalSizeBytes = clips.sumOf { it.sizeBytes }
    val canMerge = clips.size >= 2

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 6.dp, end = 16.dp, top = 4.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("merge_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAudioMerge) "Merge Audio Studio" else "Merge Video Studio",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isAudioMerge) {
                                "Join multiple audio tracks seamlessly"
                            } else {
                                "Combine multiple video clips in custom sequence"
                            },
                            fontSize = 11.sp,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Add More Button
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.horizontalGradient(listOf(PurpleGradientStart, BlueGradientEnd)))
                        .clickable {
                            addClipsLauncher.launch(if (isAudioMerge) "audio/*" else "video/*")
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("merge_add_clips_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Clips",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Add Clips",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Summary Header Card
                item {
                    GradientCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        backgroundBrush = CardGlassGradient
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f).padding(end = 8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(PurpleGradientStart, BlueGradientEnd)
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.CallMerge,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${clips.size} ${if (isAudioMerge) "Audio Tracks" else "Video Clips"} in Timeline",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "Total Duration: ${TimeUtils.formatDuration(totalDurationMs)} • ${FileUtils.formatFileSize(totalSizeBytes)}",
                                        fontSize = 12.sp,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            PremiumBadge(
                                text = if (canMerge) "READY" else "NEED 2+",
                                accent = if (canMerge) AccentGreen else AccentGold,
                                compact = true
                            )
                        }
                    }
                }

                // 2. Clips Sequence Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Merge Sequence (Use ↑↓ to Reorder)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "${clips.size} items",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PurpleGradientStart
                        )
                    }
                }

                // 3. Reorderable Clips List
                itemsIndexed(clips, key = { index, item -> "${item.id}_$index" }) { index, clip ->
                    GradientCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        backgroundColor = CardBackground
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Sequence Number Badge
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(PurpleGradientStart, BlueGradientEnd)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            if (isAudioMerge || clip.mimeType.startsWith("audio/")) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 52.dp, height = 44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(PurpleGradientStart.copy(alpha = 0.18f))
                                        .border(1.dp, PurpleGradientStart.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Audiotrack,
                                        contentDescription = null,
                                        tint = AccentCyan,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            } else {
                                VideoThumbnail(
                                    videoUriOrPath = clip.uri,
                                    modifier = Modifier.size(width = 56.dp, height = 44.dp),
                                    durationMs = clip.durationMs,
                                    cornerRadius = 10.dp
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = clip.displayName,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "${TimeUtils.formatDuration(clip.durationMs)} • ${FileUtils.formatFileSize(clip.sizeBytes)}",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }

                            // Reorder Up / Down & Remove buttons
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(CardBackgroundElevated)
                                        .border(1.dp, CardBorderColor, RoundedCornerShape(8.dp))
                                        .clickable(enabled = index > 0) {
                                            viewModel.moveClipUp(index)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowUp,
                                        contentDescription = "Move Up",
                                        tint = if (index > 0) TextPrimary else TextSecondary.copy(alpha = 0.3f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(CardBackgroundElevated)
                                        .border(1.dp, CardBorderColor, RoundedCornerShape(8.dp))
                                        .clickable(enabled = index < clips.size - 1) {
                                            viewModel.moveClipDown(index)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Move Down",
                                        tint = if (index < clips.size - 1) TextPrimary else TextSecondary.copy(alpha = 0.3f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                if (clips.size > 1) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(AccentRed.copy(alpha = 0.12f))
                                            .border(1.dp, AccentRed.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                            .clickable {
                                                viewModel.removeClip(index)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "Remove Clip",
                                            tint = AccentRed,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Output Format Section
                item {
                    Column {
                        Text(
                            text = "Merged Output Format",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = if (isAudioMerge) "Choose target audio container format" else "Choose target video container format",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        val formats = if (isAudioMerge) {
                            OutputFormat.audioFormats
                        } else {
                            OutputFormat.videoFormats
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(formats) { fmt ->
                                PremiumFormatTile(
                                    format = fmt,
                                    isSelected = config.format == fmt,
                                    onClick = { viewModel.updateFormat(fmt) }
                                )
                            }
                        }
                    }
                }

                // 5. Video or Audio Specific Merge Settings
                if (!isAudioMerge) {
                    // Video Resolution & Codec & Quality Card
                    item {
                        GradientCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            backgroundColor = CardBackground
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Tv,
                                        contentDescription = null,
                                        tint = PurpleGradientStart,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Output Video Resolution & Quality",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                }
                                Text(
                                    text = "All clips are automatically scaled & letterboxed to match",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                val resolutions = listOf(
                                    VideoResolution.R_1080P,
                                    VideoResolution.R_720P,
                                    VideoResolution.R_2160P,
                                    VideoResolution.R_480P
                                )

                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(resolutions) { res ->
                                        val isSelected = config.resolution == res
                                        PremiumChip(
                                            text = res.label,
                                            isSelected = isSelected,
                                            onClick = { viewModel.updateVideoResolution(res) },
                                            compact = true
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Text(
                                    text = "Video Quality & Frame Rate",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        QualityPreset.HIGH to "High Quality",
                                        QualityPreset.MEDIUM to "Balanced",
                                        QualityPreset.LOW to "Compact"
                                    ).forEach { (preset, label) ->
                                        val isSelected = config.quality == preset
                                        PremiumChip(
                                            text = label,
                                            isSelected = isSelected,
                                            onClick = { viewModel.updateVideoQuality(preset) },
                                            modifier = Modifier.weight(1f),
                                            horizontalPadding = 4.dp,
                                            compact = true
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(24, 30, 60).forEach { fps ->
                                        val isSelected = config.frameRate == fps
                                        PremiumChip(
                                            text = "$fps FPS",
                                            isSelected = isSelected,
                                            onClick = { viewModel.updateFrameRate(fps) },
                                            modifier = Modifier.weight(1f),
                                            horizontalPadding = 4.dp,
                                            compact = true
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Audio Merge Settings: Codec, Bitrate, Channels
                    item {
                        val supportedCodecs = AudioCodec.supportedCodecsForFormat(config.format, includeCopy = false)
                        val supportedChannels = AudioChannelLayout.supportedFor(config.format, config.audioCodec)

                        GradientCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            backgroundColor = CardBackground
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.GraphicEq,
                                        contentDescription = null,
                                        tint = PurpleGradientStart,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Merged Audio Codec & Quality",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(supportedCodecs) { codec ->
                                        val isSelected = config.audioCodec == codec
                                        PremiumChip(
                                            text = codec.displayName,
                                            isSelected = isSelected,
                                            onClick = { viewModel.updateAudioCodec(codec) },
                                            compact = true
                                        )
                                    }
                                }

                                if (!config.audioCodec.isLossless) {
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = "Target Bitrate",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        items(listOf(128, 192, 256, 320)) { kbps ->
                                            val isSelected = config.audioBitrateKbps == kbps
                                            PremiumChip(
                                                text = "$kbps kbps",
                                                isSelected = isSelected,
                                                onClick = { viewModel.updateAudioBitrate(kbps) },
                                                compact = true
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.SurroundSound,
                                        contentDescription = null,
                                        tint = AccentCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Output Channels (Up to ${config.audioCodec.maxChannels}ch)",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextSecondary
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))

                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(supportedChannels) { ch ->
                                        val isSelected = config.audioChannelLayout == ch
                                        PremiumChip(
                                            text = ch.shortLabel,
                                            isSelected = isSelected,
                                            onClick = { viewModel.updateAudioChannels(ch) },
                                            compact = true
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Action Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardBackground)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                GradientButton(
                    text = if (canMerge) {
                        "Merge ${clips.size} ${if (isAudioMerge) "Audio Files" else "Videos"} (.${config.format.extension.uppercase()})"
                    } else {
                        "Add at least 2 files to Merge"
                    },
                    onClick = {
                        if (canMerge) {
                            val locked = ProFeatureManager.getLockedFeaturesInConfig(config)
                            if (locked.isNotEmpty()) {
                                pendingMergeFeatures = locked
                            } else if (viewModel.startMerge()) {
                                onStartConversion()
                            }
                        } else {
                            addClipsLauncher.launch(if (isAudioMerge) "audio/*" else "video/*")
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    height = 54.dp,
                    gradient = PrimaryGradient,
                    modifier = Modifier.testTag("start_merge_button")
                )
            }
        }
    }

    pendingMergeFeatures?.let { features ->
        WatchRewardedAdDialog(
            features = features,
            onUnlocked = {
                pendingMergeFeatures = null
                if (viewModel.startMerge()) {
                    onStartConversion()
                }
            },
            onDismiss = { pendingMergeFeatures = null }
        )
    }
}
