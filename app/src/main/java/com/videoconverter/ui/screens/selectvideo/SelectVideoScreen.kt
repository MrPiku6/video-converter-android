package com.videoconverter.ui.screens.selectvideo

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.CallMerge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.videoconverter.data.model.VideoItem
import com.videoconverter.engine.VideoMetadataHelper
import com.videoconverter.ui.components.GradientButton
import com.videoconverter.ui.components.GradientCard
import com.videoconverter.ui.components.PremiumBadge
import com.videoconverter.ui.components.PremiumChip
import com.videoconverter.ui.components.VideoThumbnail
import com.videoconverter.ui.theme.AccentCyan
import com.videoconverter.ui.theme.AudioGradient
import com.videoconverter.ui.theme.BackgroundDark
import com.videoconverter.ui.theme.CardBackground
import com.videoconverter.ui.theme.CardBorderColor
import com.videoconverter.ui.theme.LocalThemeIsDark
import com.videoconverter.ui.theme.PrimaryGradient
import com.videoconverter.ui.theme.PurpleGradientMiddle
import com.videoconverter.ui.theme.PurpleGradientStart
import com.videoconverter.ui.theme.TextPrimary
import com.videoconverter.ui.theme.TextSecondary
import com.videoconverter.util.FileUtils
import com.videoconverter.util.PermissionHelper
import com.videoconverter.util.TimeUtils

@Composable
fun SelectVideoScreen(
    mode: String,
    onBack: () -> Unit,
    onProceedWithVideos: (List<VideoItem>) -> Unit,
    viewModel: SelectVideoViewModel = viewModel()
) {
    val context = LocalContext.current
    val allVideos by viewModel.allVideos.collectAsState()
    val allAudios by viewModel.allAudios.collectAsState()
    val folders by viewModel.folders.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()
    val selectedFolderId by viewModel.selectedFolderId.collectAsState()
    val selectedVideos by viewModel.selectedVideos.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val isAudioToolMode = mode == "audio_converter" || mode == "merge_audio"
    val isMergeMode = mode == "merge_video" || mode == "merge_audio"
    val isMultiSelectMode = mode == "batch" || isMergeMode

    // SAF system file picker
    val safPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            val items = uris.map { uri ->
                val meta = VideoMetadataHelper.extractMetadata(context, uri)
                val size = FileUtils.getFileSize(context, uri)
                val name = FileUtils.getFileName(context, uri, if (isAudioToolMode) "Audio" else "Video")
                VideoItem(
                    id = System.currentTimeMillis() + (0..99999).random(),
                    uri = uri,
                    path = uri.path ?: "",
                    displayName = name,
                    durationMs = meta.durationMs,
                    sizeBytes = size,
                    width = meta.displayWidth,
                    height = meta.displayHeight,
                    dateModified = System.currentTimeMillis(),
                    mimeType = meta.mimeType
                )
            }
            viewModel.addVideosFromUri(items, isMultiSelectMode = isMultiSelectMode)
            if (!isMultiSelectMode && items.isNotEmpty()) {
                onProceedWithVideos(listOf(items.first()))
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.loadMedia(isAudioPreferredMode = isAudioToolMode)
    }

    LaunchedEffect(mode) {
        if (PermissionHelper.hasMediaPermissions(context)) {
            viewModel.loadMedia(isAudioPreferredMode = isAudioToolMode)
        } else {
            permissionLauncher.launch(PermissionHelper.getRequiredMediaPermissions())
        }
    }

    val displayedItems = when (selectedFilter) {
        SelectFilter.ALL -> if (isAudioToolMode) allAudios + allVideos else allVideos
        SelectFilter.AUDIOS -> {
            if (selectedFolderId != null) {
                allAudios.filter { it.bucketId == selectedFolderId }
            } else {
                allAudios
            }
        }
        SelectFilter.VIDEOS -> {
            if (selectedFolderId != null) {
                allVideos.filter { it.bucketId == selectedFolderId }
            } else {
                allVideos
            }
        }
        SelectFilter.FOLDERS -> emptyList()
    }

    val screenTitle = when (mode) {
        "audio_converter" -> "Select Audio or Video"
        "merge_audio" -> "Select Audio Clips to Merge"
        "merge_video" -> "Select Videos to Merge"
        "audio" -> "Select Video to Extract Audio"
        "trim" -> "Select Video to Trim"
        "compress" -> "Select Video to Compress"
        "batch" -> "Select Videos for Batch"
        else -> "Select Video"
    }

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

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = screenTitle,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isMergeMode) {
                        Text(
                            text = "Select 2 or more files in the order you want to merge",
                            fontSize = 11.sp,
                            color = AccentCyan
                        )
                    }
                }

                IconButton(
                    onClick = {
                        safPickerLauncher.launch(if (isAudioToolMode) "*/*" else "video/*")
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = "Browse Files",
                        tint = PurpleGradientMiddle
                    )
                }
            }

            // 2. Filter Tabs (Horizontally Scrollable so tabs never wrap or clip)
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isAudioToolMode) {
                    item {
                        FilterTabChip(
                            text = "Audio (${allAudios.size})",
                            isSelected = selectedFilter == SelectFilter.AUDIOS,
                            onClick = { viewModel.setFilter(SelectFilter.AUDIOS) }
                        )
                    }
                    item {
                        FilterTabChip(
                            text = "Videos (${allVideos.size})",
                            isSelected = selectedFilter == SelectFilter.VIDEOS,
                            onClick = { viewModel.setFilter(SelectFilter.VIDEOS) }
                        )
                    }
                    item {
                        FilterTabChip(
                            text = "All",
                            isSelected = selectedFilter == SelectFilter.ALL,
                            onClick = { viewModel.setFilter(SelectFilter.ALL) }
                        )
                    }
                } else {
                    item {
                        FilterTabChip(
                            text = "All",
                            isSelected = selectedFilter == SelectFilter.ALL,
                            onClick = { viewModel.setFilter(SelectFilter.ALL) }
                        )
                    }
                    item {
                        FilterTabChip(
                            text = "Videos (${allVideos.size})",
                            isSelected = selectedFilter == SelectFilter.VIDEOS,
                            onClick = { viewModel.setFilter(SelectFilter.VIDEOS) }
                        )
                    }
                }
                item {
                    FilterTabChip(
                        text = "Folders",
                        isSelected = selectedFilter == SelectFilter.FOLDERS,
                        onClick = { viewModel.setFilter(SelectFilter.FOLDERS) }
                    )
                }
            }

            // 3. Content Grid
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PurpleGradientStart)
                }
            } else if (selectedFilter == SelectFilter.FOLDERS) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 96.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(folders, key = { it.id }) { folder ->
                        GradientCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.selectFolder(folder.id) },
                            shape = RoundedCornerShape(16.dp),
                            backgroundColor = CardBackground
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Folder,
                                    contentDescription = null,
                                    tint = PurpleGradientMiddle,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = folder.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${folder.videoCount} items",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            } else {
                if (displayedItems.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(PurpleGradientStart.copy(alpha = 0.14f))
                                    .border(1.dp, PurpleGradientStart.copy(alpha = 0.35f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isAudioToolMode) Icons.Default.Audiotrack else Icons.Default.FolderOpen,
                                    contentDescription = null,
                                    tint = PurpleGradientStart,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = if (isAudioToolMode) "No audio or video files found" else "No videos found",
                                fontSize = 16.sp,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Tap the folder icon at the top right to pick files directly from storage",
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 104.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(displayedItems, key = { "${it.id}_${it.uri}" }) { item ->
                            val selectionOrder = selectedVideos.indexOfFirst { it.uri == item.uri && it.id == item.id }
                            val isSelected = selectionOrder >= 0
                            val isAudioItem = item.mimeType.startsWith("audio/") || (item.width == 0 && item.height == 0)

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.toggleVideoSelection(item, isMultiSelectMode = isMultiSelectMode)
                                    }
                            ) {
                                if (isAudioItem) {
                                    AudioTileThumbnail(
                                        displayName = item.displayName,
                                        durationMs = item.durationMs,
                                        isSelected = isSelected,
                                        selectionNumber = if (isMergeMode && isSelected) selectionOrder + 1 else null,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1.25f)
                                    )
                                } else {
                                    Box {
                                        VideoThumbnail(
                                            videoUriOrPath = item.uri,
                                            durationMs = item.durationMs,
                                            isSelected = isSelected,
                                            showSelectionCircle = true,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .aspectRatio(1.25f)
                                        )
                                        if (isMergeMode && isSelected) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(8.dp)
                                                    .clip(RoundedCornerShape(percent = 50))
                                                    .background(PrimaryGradient)
                                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                            ) {
                                                Text(
                                                    text = "#${selectionOrder + 1}",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = item.displayName,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(modifier = Modifier.height(2.dp))

                                val sizeText = FileUtils.formatFileSize(item.sizeBytes)
                                val durationText = TimeUtils.formatDuration(item.durationMs)
                                Text(
                                    text = "$durationText • $sizeText",
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Bottom Floating Pill Button
        AnimatedVisibility(
            visible = selectedVideos.isNotEmpty(),
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp, start = 24.dp, end = 24.dp)
        ) {
            val buttonLabel = when {
                isMergeMode && selectedVideos.size < 2 -> "Select at least 2 files (${selectedVideos.size}/2)"
                isMergeMode -> "Merge ${selectedVideos.size} Clips"
                else -> "Selected (${selectedVideos.size})"
            }
            GradientButton(
                text = buttonLabel,
                icon = if (isMergeMode) Icons.Default.CallMerge else Icons.Default.ChevronRight,
                onClick = {
                    if (isMergeMode && selectedVideos.size < 2) {
                        Toast.makeText(context, "Please select at least 2 files to merge", Toast.LENGTH_SHORT).show()
                    } else {
                        onProceedWithVideos(selectedVideos)
                    }
                },
                shape = RoundedCornerShape(28.dp),
                height = 52.dp,
                gradient = PrimaryGradient
            )
        }
    }
}

@Composable
private fun AudioTileThumbnail(
    displayName: String,
    durationMs: Long,
    isSelected: Boolean,
    selectionNumber: Int?,
    modifier: Modifier = Modifier
) {
    val ext = displayName.substringAfterLast('.', "AUDIO").uppercase()
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF1E1B4B), Color(0xFF0F172A), Color(0xFF132A3E))
                )
            )
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                brush = if (isSelected) PrimaryGradient else Brush.linearGradient(listOf(CardBorderColor, CardBorderColor)),
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        // Center waveform emblem
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(AudioGradient),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.GraphicEq,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            PremiumBadge(
                text = ext.take(5),
                accent = AccentCyan,
                compact = true
            )
        }

        if (selectionNumber != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(PrimaryGradient)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "#$selectionNumber",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        }

        // Selection circle at top right
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .size(24.dp)
                .clip(CircleShape)
                .background(if (isSelected) PurpleGradientStart else Color.Black.copy(alpha = 0.45f))
                .border(1.5.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        // Duration pill at bottom right
        if (durationMs > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.72f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = TimeUtils.formatDuration(durationMs),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun FilterTabChip(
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
