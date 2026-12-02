package com.videoconverter.ui.screens.settings

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.SurroundSound
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.testTag
import android.widget.Toast
import com.videoconverter.ui.components.PremiumChip
import com.videoconverter.ui.components.PremiumBadge
import com.videoconverter.data.model.AspectRatioPreset
import com.videoconverter.data.model.ForceResolutionPreset
import com.videoconverter.data.model.AspectRatioScaleMode
import com.videoconverter.data.model.AudioChannelLayout
import com.videoconverter.data.model.AudioCodec
import com.videoconverter.data.model.AudioLanguage
import com.videoconverter.data.model.AudioSampleRate
import com.videoconverter.data.model.AudioTrackConfig
import com.videoconverter.data.model.ConversionConfig
import com.videoconverter.data.model.Mpeg4Mbd
import com.videoconverter.data.model.OutputFormat
import com.videoconverter.data.model.QualityPreset
import com.videoconverter.data.model.SubtitleTrackConfig
import com.videoconverter.data.model.TrimConfig
import com.videoconverter.data.model.VideoCodec
import com.videoconverter.data.model.VideoFps
import com.videoconverter.data.model.VideoItem
import com.videoconverter.data.model.VideoPixelFormat
import com.videoconverter.data.model.VideoProfile
import com.videoconverter.data.model.VideoResolution
import com.videoconverter.data.model.VideoRotation
import com.videoconverter.data.model.VideoTune
import com.videoconverter.data.model.VpxDeadline
import com.videoconverter.data.model.X264Preset
import com.videoconverter.engine.DetectedAudioTrack
import com.videoconverter.engine.DetectedSubtitleTrack
import com.videoconverter.ui.components.GradientButton
import com.videoconverter.ui.components.GradientCard
import com.videoconverter.ui.components.OptionSelectorCard
import com.videoconverter.ui.components.PremiumActionButton
import com.videoconverter.ui.components.PremiumFormatTile
import com.videoconverter.ui.components.TrimTimeFields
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
import com.videoconverter.ui.theme.DividerColor
import com.videoconverter.ui.theme.PrimaryGradient
import com.videoconverter.ui.theme.PurpleGradientStart
import com.videoconverter.ui.theme.TextPrimary
import com.videoconverter.ui.theme.TextSecondary
import com.videoconverter.ads.ProFeature
import com.videoconverter.ads.ProFeatureManager
import com.videoconverter.ui.components.WatchRewardedAdDialog
import com.videoconverter.util.FileUtils
import com.videoconverter.util.TimeUtils
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.Brush
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversionSettingsScreen(
    videoItem: VideoItem,
    mode: String,
    onBack: () -> Unit,
    onStartConversion: () -> Unit,
    viewModel: ConversionSettingsViewModel = viewModel()
) {
    val config by viewModel.config.collectAsState()
    val isAdvancedExpanded by viewModel.isAdvancedExpanded.collectAsState()
    val currentVideoItem by viewModel.videoItem.collectAsState()
    val batchVideos by viewModel.batchVideos.collectAsState()
    val detectedAudioTracks by viewModel.detectedAudioTracks.collectAsState()
    val detectedSubtitleTracks by viewModel.detectedSubtitleTracks.collectAsState()
    val hasSourceAudio by viewModel.hasSourceAudio.collectAsState()
    val isSourceAv1 by viewModel.isSourceAv1.collectAsState()
    val isProbingTracks by viewModel.isProbingTracks.collectAsState()
    val isBatch = batchVideos.size > 1
    val displayItem = currentVideoItem ?: videoItem
    val context = LocalContext.current

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { selectedUri ->
            val fileName = FileUtils.getFileName(context, selectedUri, "Audio_Track")
            val directPath = if (selectedUri.scheme == "file") selectedUri.path else null
            viewModel.setExternalAudio(selectedUri, fileName, directPath)
        }
    }

    val subtitlePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { selectedUri ->
            val fileName = FileUtils.getFileName(context, selectedUri, "Subtitles.srt")
            val directPath = if (selectedUri.scheme == "file") selectedUri.path else null
            viewModel.setExternalSubtitle(selectedUri, fileName, directPath)
        }
    }

    var activeSheet by remember { mutableStateOf<String?>(null) }
    var previousSheet by remember { mutableStateOf<String?>(null) }
    var targetTrackIndexForLanguage by remember { mutableStateOf(0) }
    var targetSubtitleIndexForLanguage by remember { mutableStateOf(0) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    val unlockedFeatures by ProFeatureManager.unlockedFeatures.collectAsState()
    var pendingUnlockFeature by remember { mutableStateOf<ProFeature?>(null) }
    var pendingUnlockOnSuccess by remember { mutableStateOf<(() -> Unit)?>(null) }
    var pendingConvertFeatures by remember { mutableStateOf<List<ProFeature>?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val requestProFeatureUnlock: (ProFeature, () -> Unit) -> Unit = { feature, onGranted ->
        pendingUnlockFeature = feature
        pendingUnlockOnSuccess = onGranted
    }

    LaunchedEffect(videoItem.uri.toString(), videoItem.path, mode) {
        viewModel.init(videoItem, mode)
    }

    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            containerColor = CardBackgroundElevated,
            icon = {
                Icon(
                    imageVector = Icons.Default.RestartAlt,
                    contentDescription = null,
                    tint = PurpleGradientStart,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = "Reset Conversion Settings?",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to reset all conversion settings for this video back to your default studio settings?",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            },
            confirmButton = {
                PremiumActionButton(
                    text = "Reset Settings",
                    onClick = {
                        showResetConfirmDialog = false
                        viewModel.resetConversionConfig()
                        Toast.makeText(context, "Conversion settings reset to defaults", Toast.LENGTH_SHORT).show()
                    },
                    accent = PurpleGradientStart,
                    modifier = Modifier.testTag("confirm_reset_conversion_button")
                )
            },
            dismissButton = {
                PremiumActionButton(
                    text = "Cancel",
                    onClick = { showResetConfirmDialog = false },
                    modifier = Modifier.testTag("cancel_reset_conversion_button")
                )
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .statusBarsPadding()
            // Lift the screen above the keyboard so the typed Start / End time box stays visible
            .windowInsetsPadding(WindowInsets.ime.exclude(WindowInsets.navigationBars))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Top App Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 6.dp, end = 14.dp, top = 4.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Text(
                        text = if (isBatch) "Batch Conversion Settings" else "Conversion Settings",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                PremiumActionButton(
                    text = "Reset",
                    icon = Icons.Default.RestartAlt,
                    onClick = { showResetConfirmDialog = true },
                    modifier = Modifier.testTag("reset_conversion_settings_button"),
                    contentDescription = "Reset Conversion Settings"
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                // 2. Video Preview / Batch Info Card
                if (isBatch) {
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        GradientCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            backgroundColor = CardBackground
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        PremiumBadge(
                                            text = "BATCH MODE",
                                            accent = PurpleGradientStart,
                                            compact = false
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "${batchVideos.size} Videos Selected",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary
                                        )
                                    }

                                    val totalBytes = batchVideos.sumOf { it.sizeBytes }
                                    Text(
                                        text = FileUtils.formatFileSize(totalBytes),
                                        fontSize = 12.sp,
                                        color = TextSecondary
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(batchVideos) { video ->
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(CardBackgroundElevated)
                                                .padding(end = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            VideoThumbnail(
                                                videoUriOrPath = video.uri,
                                                modifier = Modifier.size(width = 36.dp, height = 36.dp),
                                                durationMs = video.durationMs,
                                                cornerRadius = 8.dp
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = video.displayName,
                                                fontSize = 11.sp,
                                                color = TextPrimary,
                                                maxLines = 1,
                                                modifier = Modifier.widthIn(max = 110.dp),
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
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
                                VideoThumbnail(
                                    videoUriOrPath = displayItem.uri,
                                    modifier = Modifier.size(width = 68.dp, height = 54.dp),
                                    durationMs = displayItem.durationMs,
                                    cornerRadius = 10.dp
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = displayItem.displayName,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    val sizeStr = FileUtils.formatFileSize(displayItem.sizeBytes)
                                    val durStr = TimeUtils.formatDuration(displayItem.durationMs)
                                    val resStr = if (displayItem.width > 0 && displayItem.height > 0) {
                                        "${displayItem.width}×${displayItem.height}"
                                    } else if (config.isAudioExtraction || displayItem.mimeType.startsWith("audio/")) {
                                        "Audio"
                                    } else {
                                        displayItem.resolutionLabel
                                    }
                                    Text(
                                        text = "$resStr • $durStr • $sizeStr",
                                        fontSize = 12.sp,
                                        color = TextSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                val isAudioOnlyMode = config.isAudioExtraction || config.format.isAudioOnly
                val isVideoCopy = config.videoCodec == VideoCodec.COPY
                val isAudioCopy = config.audioCodec == AudioCodec.COPY

                // 2b. Social Media Aspect Ratio & Framing Section (Directly ABOVE Output Format)
                if (!isAudioOnlyMode) {
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        SocialMediaAspectRatioSection(
                            config = config,
                            onSelectPreset = { preset -> viewModel.updateAspectRatioPreset(preset) },
                            onSelectScaleMode = { scaleMode -> viewModel.updateAspectRatioScaleMode(scaleMode) },
                            onOpenFullSheet = { activeSheet = "resolution" },
                            onSelectForceResolution = { forceRes -> viewModel.updateForceResolution(forceRes) },
                            onSelectSocialAppFraming = { app, target -> viewModel.updateSocialAppFraming(app, target) }
                        )
                    }
                }

                // 3. Output Format Section (Upgraded with PremiumFormatTile)
                item {
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Output Format",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = config.format.description,
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                        PremiumBadge(
                            text = ".${config.format.extension.uppercase()}",
                            accent = PurpleGradientStart,
                            compact = false
                        )
                    }

                    val availableFormats = if (config.isAudioExtraction) {
                        OutputFormat.audioFormats
                    } else {
                        OutputFormat.videoFormats
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(availableFormats) { format ->
                            PremiumFormatTile(
                                format = format,
                                isSelected = config.format == format,
                                onClick = { viewModel.updateFormat(format) }
                            )
                        }
                    }
                }

                // 4. Video Settings (Hidden if audio extraction / audio-only format)
                if (!isAudioOnlyMode) {
                    // Video Codec
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        OptionSelectorCard(
                            title = "Video Codec",
                            selectedValue = config.videoCodec.displayName,
                            icon = Icons.Default.Movie,
                            badgeText = if (config.enableDav1dDecoder && (isSourceAv1 || config.videoCodec == VideoCodec.AV1)) "dav1d ON" else null,
                            onClick = { activeSheet = "codec" }
                        )
                    }

                    if (isVideoCopy) {
                        // When Video Codec is Copy, video stream is directly copied without re-encoding.
                        // Resolution and Video Quality/Bitrate have no effect, so show stream copy banner.
                        item {
                            Spacer(modifier = Modifier.height(12.dp))
                            GradientCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                backgroundColor = CardBackground
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Speed,
                                        contentDescription = null,
                                        tint = PurpleGradientStart,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "Stream Copy Active (Lossless)",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "Original video is copied directly without re-encoding. Quality, bitrate, resolution, and frame rate remain unchanged.",
                                            fontSize = 11.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // Codec-Specific Preset / Speed / Tune / Deadline / Speed Level (Directly below Video Codec)
                        item {
                            Spacer(modifier = Modifier.height(14.dp))
                            val (presetTitle, presetVal, presetBadge) = when (config.videoCodec) {
                                VideoCodec.H264, VideoCodec.H265 -> {
                                    val tuneSuffix = if (config.videoTune != VideoTune.NONE) " • Tune: ${config.videoTune.displayName}" else ""
                                    Triple(
                                        "Encoder Preset & Tune",
                                        "${config.x264Preset.displayName}$tuneSuffix",
                                        if (config.videoCodec == VideoCodec.H264) "AVC" else "HEVC"
                                    )
                                }
                                VideoCodec.VP9, VideoCodec.VP8 -> {
                                    Triple(
                                        "VPX Quality & Speed Mode",
                                        "${config.vpxDeadline.displayName} • Speed Level ${config.vpxCpuUsed}",
                                        "VP8 / VP9"
                                    )
                                }
                                VideoCodec.AV1 -> {
                                    Triple(
                                        "AV1 Speed & dav1d Decoder",
                                        "Speed Level ${config.av1CpuUsed} (0–8) • dav1d ${if (config.enableDav1dDecoder) "Active" else "Off"}",
                                        "AV1 / dav1d"
                                    )
                                }
                                VideoCodec.MPEG4 -> {
                                    Triple(
                                        "MPEG-4 Quality Mode",
                                        config.mpeg4Mbd.displayName,
                                        "MPEG-4"
                                    )
                                }
                                VideoCodec.COPY -> Triple("Encoder Preset", "Stream Copy", null)
                            }
                            OptionSelectorCard(
                                title = presetTitle,
                                selectedValue = presetVal,
                                icon = Icons.Default.Tune,
                                badgeText = presetBadge,
                                onClick = { activeSheet = "codec_preset" }
                            )
                        }

                        // Codec Profile & Pixel Format (Directly below Preset)
                        item {
                            Spacer(modifier = Modifier.height(14.dp))
                            OptionSelectorCard(
                                title = "Codec Profile",
                                selectedValue = config.videoProfile.displayName,
                                icon = Icons.Default.HighQuality,
                                badgeText = config.videoCodec.name,
                                onClick = { activeSheet = "video_profile" }
                            )
                        }

                        item {
                            Spacer(modifier = Modifier.height(14.dp))
                            OptionSelectorCard(
                                title = "Pixel Format (Chroma & Bit Depth)",
                                selectedValue = config.videoPixelFormat.displayName,
                                icon = Icons.Default.Palette,
                                badgeText = "${config.videoPixelFormat.bitDepth}-bit ${config.videoPixelFormat.chromaSubsampling}",
                                onClick = { activeSheet = "pixel_format" }
                            )
                        }

                        // Video Rotation & Flip
                        item {
                            Spacer(modifier = Modifier.height(14.dp))
                            val flipParts = mutableListOf<String>()
                            if (config.flipHorizontal) flipParts.add("H-Flip")
                            if (config.flipVertical) flipParts.add("V-Flip")
                            val rotationSummary = if (flipParts.isEmpty()) {
                                config.videoRotation.displayName
                            } else {
                                "${config.videoRotation.shortLabel} + ${flipParts.joinToString(" & ")}"
                            }
                            val isTransformActive = config.videoRotation != VideoRotation.ROTATE_0 || config.flipHorizontal || config.flipVertical
                            OptionSelectorCard(
                                title = "Video Rotation & Flip",
                                selectedValue = rotationSummary,
                                icon = Icons.Default.RotateRight,
                                badgeText = if (isTransformActive) "Modified" else "0°",
                                onClick = { activeSheet = "rotation" }
                            )
                        }

                        // Resolution (Only shown if video is being re-encoded)
                        item {
                            Spacer(modifier = Modifier.height(14.dp))
                            val isSocialFramingActive = config.aspectRatioPreset != AspectRatioPreset.ORIGINAL
                            val activeSocialForceRes = if (config.forceResolution != ForceResolutionPreset.OFF &&
                                config.forceResolution.aspectRatioPreset == config.aspectRatioPreset
                            ) {
                                config.forceResolution
                            } else if (isSocialFramingActive) {
                                ForceResolutionPreset.defaultForAspectRatio(config.aspectRatioPreset, config.resolution)
                            } else {
                                ForceResolutionPreset.OFF
                            }
                            val resSelectedLabel = if (isSocialFramingActive && activeSocialForceRes != ForceResolutionPreset.OFF) {
                                "${activeSocialForceRes.iconPrefix} ${activeSocialForceRes.label}"
                            } else if (config.forceResolution != ForceResolutionPreset.OFF) {
                                "${config.forceResolution.iconPrefix} ${config.forceResolution.label}"
                            } else {
                                config.resolution.label
                            }
                            val resBadgeText = if (isSocialFramingActive && activeSocialForceRes != ForceResolutionPreset.OFF) {
                                "${config.aspectRatioPreset.shortLabel} • ${activeSocialForceRes.tierBadge}"
                            } else if (config.forceResolution != ForceResolutionPreset.OFF) {
                                config.forceResolution.tierBadge
                            } else if (config.resolution != VideoResolution.ORIGINAL) {
                                config.resolution.badge
                            } else {
                                null
                            }
                            OptionSelectorCard(
                                title = if (isSocialFramingActive) "Select Resolution (${config.aspectRatioPreset.shortLabel})" else "Select Resolution",
                                selectedValue = resSelectedLabel,
                                icon = Icons.Default.Tv,
                                badgeText = resBadgeText,
                                onClick = { activeSheet = "resolution" }
                            )
                        }

                        // Frame Rate (FPS) (Only shown if video is being re-encoded)
                        item {
                            Spacer(modifier = Modifier.height(14.dp))
                            val fpsLabel = if (config.frameRate == 0) {
                                "Original"
                            } else {
                                val preset = VideoFps.fromFps(config.frameRate)
                                if (preset == VideoFps.ORIGINAL) "${config.frameRate} FPS (Custom)" else preset.label
                            }
                            OptionSelectorCard(
                                title = "Frame Rate (FPS)",
                                selectedValue = fpsLabel,
                                icon = Icons.Default.Speed,
                                onClick = { activeSheet = "fps" }
                            )
                        }

                        // Video Playback Speed (0.25x - 4.0x)
                        item {
                            Spacer(modifier = Modifier.height(14.dp))
                            val isNormalSpeed = kotlin.math.abs(config.videoSpeed - 1.0f) < 0.01f
                            val speedLabel = if (isNormalSpeed) {
                                "1.0x Normal Speed (Original)"
                            } else {
                                val speedTag = when {
                                    config.videoSpeed < 1.0f -> "Slow Motion"
                                    config.videoSpeed > 1.0f -> "Fast / Timelapse"
                                    else -> "Normal"
                                }
                                String.format(Locale.US, "%.2fx (%s • Audio Synced)", config.videoSpeed, speedTag)
                            }
                            OptionSelectorCard(
                                title = "Video Playback Speed",
                                selectedValue = speedLabel,
                                icon = Icons.Default.Speed,
                                badgeText = String.format(Locale.US, "%.2fx", config.videoSpeed),
                                onClick = { activeSheet = "video_speed" }
                            )
                        }

                        // Video Quality / Bitrate (Only shown if video is being re-encoded)
                        item {
                            Spacer(modifier = Modifier.height(14.dp))
                            val qualityText = if (config.useCustomCrf) {
                                val crfDesc = when (config.customCrf) {
                                    0 -> "Lossless"
                                    in 1..17 -> "Ultra Quality"
                                    in 18..22 -> "Visually Lossless"
                                    23 -> "Balanced"
                                    in 24..28 -> "Small Size"
                                    else -> "High Compression"
                                }
                                "CRF ${config.customCrf} ($crfDesc)"
                            } else if (config.quality == QualityPreset.CUSTOM) {
                                "Custom (${formatBitrate(config.customBitrateKbps)})"
                            } else {
                                config.quality.label
                            }

                            OptionSelectorCard(
                                title = "Video Quality / Bitrate",
                                selectedValue = qualityText,
                                icon = Icons.Default.HighQuality,
                                onClick = { activeSheet = "quality" }
                            )
                        }

                        // Inline Custom Bitrate adjustment card if Custom is selected (Responsive single-line layout)
                        if (!config.useCustomCrf && config.quality == QualityPreset.CUSTOM) {
                            item {
                                Spacer(modifier = Modifier.height(10.dp))
                                GradientCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp),
                                    backgroundBrush = CardGlassGradient,
                                    border = BorderStroke(
                                        1.2.dp,
                                        Brush.horizontalGradient(listOf(PurpleGradientStart, BlueGradientEnd))
                                    )
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(end = 10.dp)
                                            ) {
                                                Text(
                                                    text = "Custom Video Bitrate",
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TextPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "Studio bitrate control (500 kbps – 30 Mbps)",
                                                    fontSize = 11.sp,
                                                    color = TextSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                // Step Down (-250 kbps)
                                                Box(
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(CardBackgroundElevated)
                                                        .border(1.dp, CardBorderColor, RoundedCornerShape(8.dp))
                                                        .clickable {
                                                            val next = (config.customBitrateKbps - 250).coerceAtLeast(500)
                                                            viewModel.updateCustomBitrate(next)
                                                        },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "−",
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = TextPrimary,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                }

                                                // Non-wrapping Bitrate Pill Badge
                                                PremiumBadge(
                                                    text = formatBitrate(config.customBitrateKbps),
                                                    accent = PurpleGradientStart,
                                                    compact = false
                                                )

                                                // Step Up (+250 kbps)
                                                Box(
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(CardBackgroundElevated)
                                                        .border(1.dp, CardBorderColor, RoundedCornerShape(8.dp))
                                                        .clickable {
                                                            val next = (config.customBitrateKbps + 250).coerceAtMost(30000)
                                                            viewModel.updateCustomBitrate(next)
                                                        },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "+",
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = TextPrimary,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Smooth continuous track without 58 tick dots
                                        Slider(
                                            value = config.customBitrateKbps.toFloat().coerceIn(500f, 30000f),
                                            onValueChange = { newVal ->
                                                val snapped = ((newVal / 100f).toInt() * 100).coerceIn(500, 30000)
                                                viewModel.updateCustomBitrate(snapped)
                                            },
                                            valueRange = 500f..30000f,
                                            steps = 0,
                                            colors = SliderDefaults.colors(
                                                thumbColor = PurpleGradientStart,
                                                activeTrackColor = PurpleGradientStart,
                                                inactiveTrackColor = CardBorderColor
                                            )
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("500 kbps", fontSize = 10.sp, color = TextSecondary, maxLines = 1, softWrap = false)
                                            Text("${config.customBitrateKbps} kbps", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = PurpleGradientStart, maxLines = 1, softWrap = false)
                                            Text("30 Mbps", fontSize = 10.sp, color = TextSecondary, maxLines = 1, softWrap = false)
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        // Quick Bitrate Preset Chips
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            val quickBitrates = listOf(
                                                1000 to "1M",
                                                2500 to "2.5M",
                                                4000 to "4M",
                                                8000 to "8M",
                                                12000 to "12M",
                                                20000 to "20M",
                                                30000 to "30M"
                                            )
                                            quickBitrates.forEach { (kbpsVal, chipLabel) ->
                                                val isChipSel = config.customBitrateKbps == kbpsVal
                                                PremiumChip(
                                                    text = chipLabel,
                                                    isSelected = isChipSel,
                                                    onClick = { viewModel.updateCustomBitrate(kbpsVal) },
                                                    modifier = Modifier.weight(1f),
                                                    horizontalPadding = 4.dp,
                                                    compact = true
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 5. Audio Codec, Audio Bitrate, Audio Channels, Sample Rate & Volume/Normalization
                val isAudioMuted = !isAudioOnlyMode && config.audioTrackConfig.removeOriginalAudio

                if (!isAudioMuted) {
                    item {
                        Spacer(modifier = Modifier.height(14.dp))
                        OptionSelectorCard(
                            title = "Audio Codec",
                            selectedValue = config.audioCodec.displayName,
                            icon = Icons.Default.Audiotrack,
                            badgeText = config.audioCodec.badge,
                            onClick = { activeSheet = "audio_codec" }
                        )
                    }

                    // 6. Audio Bitrate
                    if (isAudioCopy) {
                        item {
                            Spacer(modifier = Modifier.height(10.dp))
                            GradientCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                backgroundColor = CardBackground
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Speed,
                                        contentDescription = null,
                                        tint = PurpleGradientStart,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "Audio Stream Copy Active (Lossless)",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "Audio stream is copied directly from source without re-encoding. Select an encoder above to customize channels, bitrate, or sample rate.",
                                            fontSize = 11.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    } else if (config.audioCodec.isLossless) {
                        item {
                            Spacer(modifier = Modifier.height(10.dp))
                            GradientCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                backgroundColor = CardBackground
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.HighQuality,
                                        contentDescription = null,
                                        tint = AccentCyan,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "Lossless Audio Active (${config.audioCodec.displayName})",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "Full original acoustic fidelity is preserved without lossy compression. Bitrate setting is not applicable.",
                                            fontSize = 11.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        item {
                            Spacer(modifier = Modifier.height(14.dp))
                            OptionSelectorCard(
                                title = "Audio Bitrate",
                                selectedValue = "${config.audioBitrateKbps} kbps",
                                icon = Icons.Default.HighQuality,
                                onClick = { activeSheet = "audio_bitrate" }
                            )
                        }
                    }

                    // 6b. Audio Channels (Mono / Stereo / 2.1 / Quad / 5.0 / 5.1 / 6.1 / 7.1 Surround)
                    if (!isAudioCopy) {
                        item {
                            Spacer(modifier = Modifier.height(14.dp))
                            val supportedLayouts = AudioChannelLayout.supportedFor(config.format, config.audioCodec)
                            val maxChannels = supportedLayouts.maxOfOrNull { it.channelCount } ?: 2
                            val chBadge = if (config.audioChannelLayout == AudioChannelLayout.ORIGINAL) {
                                "Max ${maxChannels}ch"
                            } else {
                                "${config.audioChannelLayout.channelCount}ch"
                            }
                            OptionSelectorCard(
                                title = "Audio Channels",
                                selectedValue = config.audioChannelLayout.displayName,
                                icon = Icons.Default.SurroundSound,
                                badgeText = chBadge,
                                onClick = { activeSheet = "audio_channels" }
                            )
                        }

                        // 6c. Audio Sample Rate (Hz)
                        item {
                            Spacer(modifier = Modifier.height(14.dp))
                            val activeSampleRate = AudioSampleRate.entries.firstOrNull {
                                it.hz == config.audioSampleRateHz
                            } ?: AudioSampleRate.ORIGINAL
                            OptionSelectorCard(
                                title = "Audio Sample Rate",
                                selectedValue = activeSampleRate.label,
                                icon = Icons.Default.Equalizer,
                                badgeText = activeSampleRate.badge,
                                onClick = { activeSheet = "audio_sample_rate" }
                            )
                        }

                        // 6d. Audio Volume Boost & Loudness Normalization
                        item {
                            Spacer(modifier = Modifier.height(14.dp))
                            val dspSummary = buildString {
                                append("Volume: ${config.audioVolumePercent}%")
                                if (config.normalizeAudio) {
                                    append(" • EBU R128 Normalized")
                                }
                            }
                            val dspBadge = if (config.normalizeAudio) "R128" else "${config.audioVolumePercent}%"
                            OptionSelectorCard(
                                title = "Audio Volume & Normalization",
                                selectedValue = dspSummary,
                                icon = Icons.Default.VolumeUp,
                                badgeText = dspBadge,
                                onClick = { activeSheet = "audio_dsp" }
                            )
                        }
                    }
                }

                // 7. Audio Tracks & Language
                if (!isAudioOnlyMode) {
                    item {
                        Spacer(modifier = Modifier.height(14.dp))
                        val audioSummary = when {
                            isProbingTracks -> "Scanning audio tracks..."
                            !hasSourceAudio && !config.audioTrackConfig.hasExternalAudio -> "No Audio in Video"
                            config.audioTrackConfig.removeOriginalAudio && !config.audioTrackConfig.hasExternalAudio -> "Muted / Audio Removed"
                            config.audioTrackConfig.hasExternalAudio && config.audioTrackConfig.removeOriginalAudio -> "External: ${config.audioTrackConfig.externalAudioName ?: "Audio File"}"
                            config.audioTrackConfig.hasExternalAudio -> "${if (detectedAudioTracks.isNotEmpty()) "${detectedAudioTracks.size} Video Tracks" else "Original"} + External"
                            detectedAudioTracks.size > 1 -> {
                                val selectedIndices = config.audioTrackConfig.selectedAudioTrackIndices
                                val selectedIdx = config.audioTrackConfig.selectedAudioTrackIndex
                                if (selectedIndices.isNotEmpty() && selectedIndices.size < detectedAudioTracks.size) {
                                    "${selectedIndices.size} of ${detectedAudioTracks.size} Tracks Selected"
                                } else if (selectedIdx in detectedAudioTracks.indices) {
                                    "${detectedAudioTracks.size} Tracks (${detectedAudioTracks[selectedIdx].displayTitle})"
                                } else {
                                    "${detectedAudioTracks.size} Tracks (All Kept)"
                                }
                            }
                            detectedAudioTracks.size == 1 -> detectedAudioTracks[0].displayTitle
                            else -> if (hasSourceAudio) "Original Video Audio" else "No Audio"
                        }

                        OptionSelectorCard(
                            title = "Audio Tracks & Language",
                            selectedValue = audioSummary,
                            icon = Icons.Default.Audiotrack,
                            onClick = { activeSheet = "audio_tracks" }
                        )
                    }
                }

                // 8. Subtitles & Hardsub
                if (!isAudioOnlyMode) {
                    item {
                        Spacer(modifier = Modifier.height(14.dp))
                        val subSummary = when {
                            isProbingTracks -> "Scanning subtitles..."
                            config.subtitleTrackConfig.burnIntoVideo -> {
                                if (config.subtitleTrackConfig.hasExternalSubtitle) {
                                    "Hardsub (Burn-in ${config.subtitleTrackConfig.externalSubtitleName ?: "File"})"
                                } else {
                                    "Hardsub (Burn-in Embedded)"
                                }
                            }
                            config.subtitleTrackConfig.hasExternalSubtitle -> "External: ${config.subtitleTrackConfig.externalSubtitleName ?: "Subtitle File"}"
                            config.subtitleTrackConfig.removeOriginalSubtitles -> "Subtitles Stripped / Off"
                            detectedSubtitleTracks.size > 1 -> {
                                val selectedIndices = config.subtitleTrackConfig.selectedSubtitleTrackIndices
                                val selectedIdx = config.subtitleTrackConfig.selectedSubtitleTrackIndex
                                if (selectedIndices.isNotEmpty() && selectedIndices.size < detectedSubtitleTracks.size) {
                                    "${selectedIndices.size} of ${detectedSubtitleTracks.size} Subtitles Selected"
                                } else if (selectedIdx in detectedSubtitleTracks.indices) {
                                    "${detectedSubtitleTracks.size} Tracks (${detectedSubtitleTracks[selectedIdx].displayTitle})"
                                } else {
                                    "${detectedSubtitleTracks.size} Subtitle Streams (All Kept)"
                                }
                            }
                            detectedSubtitleTracks.size == 1 -> detectedSubtitleTracks[0].displayTitle
                            else -> "No Subtitles Detected"
                        }

                        OptionSelectorCard(
                            title = "Subtitles & Hardsub",
                            selectedValue = subSummary,
                            icon = Icons.Default.Subtitles,
                            onClick = { activeSheet = "subtitles" }
                        )
                    }

                    // 8b. Video Metadata & Tags
                    item {
                        Spacer(modifier = Modifier.height(14.dp))
                        val meta = config.audioMetadata
                        val metaSummary = when {
                            meta.title.isNotBlank() && meta.artist.isNotBlank() -> "${meta.title} • ${meta.artist}"
                            meta.title.isNotBlank() -> "Title: ${meta.title}"
                            meta.hasAnyMetadata -> "Custom Tags Configured"
                            !config.preserveMetadata -> "Strip All Source Metadata"
                            else -> "Keep Original Source Metadata"
                        }
                        val metaBadge = when {
                            meta.hasAnyMetadata -> "Tagged"
                            !config.preserveMetadata -> "Stripped"
                            else -> "Source"
                        }
                        OptionSelectorCard(
                            title = "Video Metadata & Tags",
                            selectedValue = metaSummary,
                            icon = Icons.Default.Description,
                            badgeText = metaBadge,
                            onClick = { activeSheet = "video_metadata" }
                        )
                    }
                }

                // 8. Trimming Controls (if trim mode or enabled for single video)
                if (!isBatch && (config.trimConfig.isEnabled || mode == "trim")) {
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        GradientCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            backgroundColor = CardBackground
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Trim Video",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.height(6.dp))

                                val maxDuration = displayItem.durationMs.toFloat().coerceAtLeast(1000f)
                                var sliderRange by remember(displayItem.durationMs) {
                                    mutableStateOf(0f..maxDuration)
                                }

                                RangeSlider(
                                    value = sliderRange,
                                    onValueChange = { range ->
                                        sliderRange = range
                                        viewModel.updateTrim(range.start.toLong(), range.endInclusive.toLong())
                                    },
                                    valueRange = 0f..maxDuration
                                )

                                // Type the Start / End time with the keyboard (stays in sync with the seek bar)
                                TrimTimeFields(
                                    startMs = sliderRange.start.toLong(),
                                    endMs = sliderRange.endInclusive.toLong(),
                                    totalMs = maxDuration.toLong(),
                                    onRangeChange = { newStart, newEnd ->
                                        sliderRange = newStart.toFloat()..newEnd.toFloat()
                                        viewModel.updateTrim(newStart, newEnd)
                                    },
                                    accentColor = PurpleGradientStart
                                )
                            }
                        }
                    }
                }

                // 8. Advanced Settings Accordion
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    GradientCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        backgroundColor = CardBackground
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.toggleAdvanced() },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = null,
                                        tint = PurpleGradientStart,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Advanced Settings",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary
                                    )
                                }

                                Icon(
                                    imageVector = if (isAdvancedExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            AnimatedVisibility(visible = isAdvancedExpanded) {
                                Column(modifier = Modifier.padding(top = 14.dp)) {
                                    Divider(color = DividerColor, thickness = 0.5.dp)
                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Hardware Acceleration Switch
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                            Text("Hardware Acceleration", fontSize = 13.sp, color = TextPrimary, fontWeight = FontWeight.Medium)
                                            Text("Use MediaCodec hardware encoder", fontSize = 11.sp, color = TextSecondary)
                                        }
                                        Switch(
                                            checked = config.enableHardwareAcceleration,
                                            onCheckedChange = { viewModel.updateHwAcceleration(it) },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = Color.White,
                                                checkedTrackColor = PurpleGradientStart
                                            )
                                        )
                                    }

                                    // Deinterlace Switch
                                    if (!isAudioOnlyMode && !isVideoCopy) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Divider(color = DividerColor, thickness = 0.5.dp)
                                        Spacer(modifier = Modifier.height(12.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                                Text("Deinterlace Video", fontSize = 13.sp, color = TextPrimary, fontWeight = FontWeight.Medium)
                                                Text("Convert interlaced 1080i/576i broadcast video to progressive scan", fontSize = 11.sp, color = TextSecondary)
                                            }
                                            Switch(
                                                checked = config.enableDeinterlace,
                                                onCheckedChange = { viewModel.updateEnableDeinterlace(it) },
                                                colors = SwitchDefaults.colors(
                                                    checkedThumbColor = Color.White,
                                                    checkedTrackColor = PurpleGradientStart
                                                )
                                            )
                                        }
                                    }

                                    // MP4 / MOV Faststart Switch
                                    if (config.format == OutputFormat.MP4 || config.format == OutputFormat.MOV) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Divider(color = DividerColor, thickness = 0.5.dp)
                                        Spacer(modifier = Modifier.height(12.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                                Text("Web Streaming Faststart", fontSize = 13.sp, color = TextPrimary, fontWeight = FontWeight.Medium)
                                                Text("Optimizes MP4/MOV header for instant social & web playback", fontSize = 11.sp, color = TextSecondary)
                                            }
                                            Switch(
                                                checked = config.enableFaststart,
                                                onCheckedChange = { viewModel.updateEnableFaststart(it) },
                                                colors = SwitchDefaults.colors(
                                                    checkedThumbColor = Color.White,
                                                    checkedTrackColor = PurpleGradientStart
                                                )
                                            )
                                        }
                                    }

                                    // CRF (Constant Rate Factor) - only if video re-encoding
                                    if (!isAudioOnlyMode && !isVideoCopy) {
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Divider(color = DividerColor, thickness = 0.5.dp)
                                        Spacer(modifier = Modifier.height(14.dp))

                                        // CRF Toggle Switch Row
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = "CRF (Constant Rate Factor)",
                                                        fontSize = 13.sp,
                                                        color = TextPrimary,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    PremiumBadge(
                                                        text = "NEW",
                                                        accent = PurpleGradientStart,
                                                        compact = true
                                                    )
                                                }
                                                Text(
                                                    text = "Fine-tune visual quality & compression",
                                                    fontSize = 11.sp,
                                                    color = TextSecondary
                                                )
                                            }
                                            Switch(
                                                checked = config.useCustomCrf,
                                                onCheckedChange = { viewModel.updateUseCustomCrf(it) },
                                                colors = SwitchDefaults.colors(
                                                    checkedThumbColor = Color.White,
                                                    checkedTrackColor = PurpleGradientStart
                                                )
                                            )
                                        }

                                        // Detailed CRF Controls (Slider, Presets, Explanation)
                                        AnimatedVisibility(visible = config.useCustomCrf) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = 12.dp)
                                                    .background(CardBackgroundElevated, RoundedCornerShape(12.dp))
                                                    .border(1.dp, CardBorderColor, RoundedCornerShape(12.dp))
                                                    .padding(12.dp)
                                            ) {
                                                // Value & Quality badge
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text(
                                                            text = "CRF Value: ",
                                                            fontSize = 13.sp,
                                                            color = TextSecondary
                                                        )
                                                        Text(
                                                            text = "${config.customCrf}",
                                                            fontSize = 16.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = PurpleGradientStart
                                                        )
                                                    }

                                                    val crfLabel = when (config.customCrf) {
                                                        0 -> "0 (Lossless)"
                                                        in 1..17 -> "Ultra Quality"
                                                        in 18..22 -> "Visually Lossless"
                                                        23 -> "Default / Balanced"
                                                        in 24..28 -> "Small File Size"
                                                        in 29..35 -> "High Compression"
                                                        else -> "Low Quality"
                                                    }
                                                    val crfBadgeColor = when (config.customCrf) {
                                                        in 0..17 -> Color(0xFF4CAF50)
                                                        in 18..23 -> PurpleGradientStart
                                                        in 24..28 -> Color(0xFF2196F3)
                                                        in 29..35 -> Color(0xFFFF9800)
                                                        else -> Color(0xFFE91E63)
                                                    }

                                                    PremiumBadge(
                                                        text = crfLabel,
                                                        accent = crfBadgeColor,
                                                        compact = false
                                                    )
                                                }

                                                Spacer(modifier = Modifier.height(8.dp))

                                                // Slider
                                                Slider(
                                                    value = config.customCrf.toFloat().coerceIn(0f, 51f),
                                                    onValueChange = { newVal ->
                                                        viewModel.updateCustomCrf(newVal.toInt())
                                                    },
                                                    valueRange = 0f..51f,
                                                    steps = 50,
                                                    colors = SliderDefaults.colors(
                                                        thumbColor = PurpleGradientStart,
                                                        activeTrackColor = PurpleGradientStart,
                                                        inactiveTrackColor = CardBorderColor
                                                    )
                                                )

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text("0 (Best)", fontSize = 10.sp, color = TextSecondary)
                                                    Text("18 (High)", fontSize = 10.sp, color = TextSecondary)
                                                    Text("23 (Std)", fontSize = 10.sp, color = TextSecondary)
                                                    Text("28 (Low)", fontSize = 10.sp, color = TextSecondary)
                                                    Text("51 (Worst)", fontSize = 10.sp, color = TextSecondary)
                                                }

                                                Spacer(modifier = Modifier.height(10.dp))

                                                // Quick Presets
                                                Text(
                                                    text = "Quick Presets:",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = TextSecondary
                                                )
                                                Spacer(modifier = Modifier.height(6.dp))

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    val presets = listOf(
                                                        18 to "18 (High)",
                                                        23 to "23 (Default)",
                                                        28 to "28 (Small)",
                                                        32 to "32 (Max)"
                                                    )
                                                    presets.forEach { (crfVal, label) ->
                                                        val isSelected = config.customCrf == crfVal
                                                        PremiumChip(
                                                            text = label,
                                                            isSelected = isSelected,
                                                            onClick = { viewModel.updateCustomCrf(crfVal) },
                                                            modifier = Modifier.weight(1f),
                                                            horizontalPadding = 4.dp,
                                                            compact = true
                                                        )
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(10.dp))

                                                // Info Note
                                                Text(
                                                    text = "💡 Lower CRF = Better visual clarity & larger size. Higher CRF = Smaller file size & lower quality.",
                                                    fontSize = 10.sp,
                                                    color = TextSecondary,
                                                    lineHeight = 14.sp
                                                )
                                            }
                                        }
                                    }

                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(28.dp))
                }
            }

            // 9. Bottom Convert Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardBackground)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                GradientButton(
                    text = if (isBatch) "Convert All (${batchVideos.size} Videos)" else "Convert",
                    onClick = {
                        val locked = ProFeatureManager.getLockedFeaturesInConfig(config)
                        if (locked.isNotEmpty()) {
                            pendingConvertFeatures = locked
                        } else {
                            viewModel.startConversion()
                            onStartConversion()
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    height = 54.dp,
                    gradient = PrimaryGradient
                )
            }
        }

        // Bottom Sheets for Resolution, Codec, Audio Codec, Quality
        if (activeSheet != null) {
            ModalBottomSheet(
                onDismissRequest = { activeSheet = null },
                sheetState = sheetState,
                containerColor = CardBackgroundElevated
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    when (activeSheet) {
                        "resolution" -> {
                            val isSocialFramingActive = config.aspectRatioPreset != AspectRatioPreset.ORIGINAL
                            if (isSocialFramingActive) {
                                val socialResolutions = ForceResolutionPreset.forAspectRatio(config.aspectRatioPreset)
                                val activeForceRes = if (config.forceResolution != ForceResolutionPreset.OFF &&
                                    config.forceResolution.aspectRatioPreset == config.aspectRatioPreset
                                ) {
                                    config.forceResolution
                                } else {
                                    ForceResolutionPreset.defaultForAspectRatio(config.aspectRatioPreset, config.resolution)
                                }

                                Text(
                                    text = "Select Resolution (${config.aspectRatioPreset.shortLabel})",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${config.aspectRatioPreset.displayName} • Active: ${activeForceRes.label}",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(12.dp))

                                socialResolutions.forEach { forceRes ->
                                    val isSelected = activeForceRes == forceRes
                                    val proFeature = ProFeature.forForceResolution(forceRes)
                                    val isUnlocked = proFeature == null || unlockedFeatures.contains(proFeature)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isSelected) CardBackground else Color.Transparent)
                                            .clickable {
                                                if (proFeature != null && !isUnlocked) {
                                                    requestProFeatureUnlock(proFeature) {
                                                        viewModel.updateForceResolution(forceRes)
                                                        scope.launch { sheetState.hide(); activeSheet = null }
                                                    }
                                                } else {
                                                    viewModel.updateForceResolution(forceRes)
                                                    scope.launch { sheetState.hide(); activeSheet = null }
                                                }
                                            }
                                            .padding(vertical = 11.dp, horizontal = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = "${forceRes.iconPrefix} ${forceRes.label}",
                                                    color = if (isSelected) PurpleGradientStart else TextPrimary,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    fontSize = 14.sp
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                if (proFeature != null) {
                                                    PremiumBadge(
                                                        text = if (isUnlocked) "UNLOCKED" else "PRO • AD",
                                                        accent = if (isUnlocked) AccentGreen else PurpleGradientStart,
                                                        compact = true
                                                    )
                                                } else {
                                                    PremiumBadge(
                                                        text = forceRes.tierBadge,
                                                        accent = PurpleGradientStart,
                                                        compact = true
                                                    )
                                                }
                                            }
                                            Text(
                                                text = "Target canvas: ${forceRes.width}×${forceRes.height} (${config.aspectRatioPreset.shortLabel})",
                                                fontSize = 11.sp,
                                                color = TextSecondary
                                            )
                                        }
                                        if (isSelected) Text("✓", color = PurpleGradientStart, fontWeight = FontWeight.Bold)
                                    }
                                }
                            } else {
                                Text("Select Resolution", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                Text(
                                    text = "Current: ${config.resolution.label} • Standard video resolution",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                VideoResolution.values().forEach { res ->
                                    val isSelected = config.resolution == res && config.forceResolution == ForceResolutionPreset.OFF
                                    val proFeature = ProFeature.forResolution(res)
                                    val isUnlocked = proFeature == null || unlockedFeatures.contains(proFeature)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isSelected) CardBackground else Color.Transparent)
                                            .clickable {
                                                if (proFeature != null && !isUnlocked) {
                                                    requestProFeatureUnlock(proFeature) {
                                                        viewModel.updateResolution(res)
                                                        scope.launch { sheetState.hide(); activeSheet = null }
                                                    }
                                                } else {
                                                    viewModel.updateResolution(res)
                                                    scope.launch { sheetState.hide(); activeSheet = null }
                                                }
                                            }
                                            .padding(vertical = 12.dp, horizontal = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = res.label,
                                                color = if (isSelected) PurpleGradientStart else TextPrimary,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            )
                                            if (proFeature != null) {
                                                Spacer(modifier = Modifier.width(8.dp))
                                                PremiumBadge(
                                                    text = if (isUnlocked) "UNLOCKED" else "PRO • AD",
                                                    accent = if (isUnlocked) AccentGreen else PurpleGradientStart,
                                                    compact = true
                                                )
                                            }
                                        }
                                        if (isSelected) Text("✓", color = PurpleGradientStart, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        "fps" -> {
                            Text("Select Frame Rate (FPS)", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text("Choose output frame rate or keep original", fontSize = 12.sp, color = TextSecondary)
                            Spacer(modifier = Modifier.height(12.dp))

                            VideoFps.values().forEach { fpsPreset ->
                                val isSelected = config.frameRate == fpsPreset.fps
                                val proFeature = ProFeature.forFps(fpsPreset.fps)
                                val isUnlocked = proFeature == null || unlockedFeatures.contains(proFeature)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            if (proFeature != null && !isUnlocked) {
                                                requestProFeatureUnlock(proFeature) {
                                                    viewModel.updateFrameRate(fpsPreset.fps)
                                                    scope.launch { sheetState.hide(); activeSheet = null }
                                                }
                                            } else {
                                                viewModel.updateFrameRate(fpsPreset.fps)
                                                scope.launch { sheetState.hide(); activeSheet = null }
                                            }
                                        }
                                        .padding(vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = fpsPreset.label,
                                                color = if (isSelected) PurpleGradientStart else TextPrimary,
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                            )
                                            if (proFeature != null) {
                                                Spacer(modifier = Modifier.width(8.dp))
                                                PremiumBadge(
                                                    text = if (isUnlocked) "UNLOCKED" else "PRO • AD",
                                                    accent = if (isUnlocked) AccentGreen else PurpleGradientStart,
                                                    compact = true
                                                )
                                            }
                                        }
                                        Text(fpsPreset.description, fontSize = 11.sp, color = TextSecondary)
                                    }
                                    if (isSelected) Text("✓", color = PurpleGradientStart, fontWeight = FontWeight.Bold)
                                }
                            }

                            val isCustomActive = config.frameRate > 0 && VideoFps.values().none { it.fps == config.frameRate }
                            var isCustomExpanded by remember { mutableStateOf(isCustomActive) }
                            var customFpsText by remember { mutableStateOf(if (config.frameRate > 0) config.frameRate.toString() else "30") }

                            Spacer(modifier = Modifier.height(4.dp))
                            Divider(color = DividerColor, thickness = 0.5.dp)
                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isCustomExpanded = !isCustomExpanded }
                                    .padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = if (isCustomActive) "Custom FPS (${config.frameRate} FPS)" else "Custom FPS",
                                        color = if (isCustomActive) PurpleGradientStart else TextPrimary,
                                        fontWeight = if (isCustomActive) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                    Text("Enter or slide to set any custom frame rate (1 - 120 FPS)", fontSize = 11.sp, color = TextSecondary)
                                }
                                if (isCustomActive) {
                                    Text("✓", color = PurpleGradientStart, fontWeight = FontWeight.Bold)
                                } else {
                                    Icon(
                                        imageVector = if (isCustomExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = TextSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            AnimatedVisibility(visible = isCustomExpanded) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                        .background(CardBackground, RoundedCornerShape(16.dp))
                                        .border(1.dp, CardBorderColor, RoundedCornerShape(16.dp))
                                        .padding(16.dp)
                                ) {
                                    val currentFps = (customFpsText.toIntOrNull() ?: if (config.frameRate > 0) config.frameRate else 30).coerceIn(1, 120)

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Target Frame Rate",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary
                                        )
                                        PremiumBadge(
                                            text = "$currentFps FPS",
                                            accent = PurpleGradientStart,
                                            compact = false
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Slider(
                                        value = currentFps.toFloat().coerceIn(1f, 120f),
                                        onValueChange = { newFps ->
                                            customFpsText = newFps.toInt().toString()
                                            viewModel.updateFrameRate(newFps.toInt())
                                        },
                                        valueRange = 1f..120f,
                                        steps = 0,
                                        colors = SliderDefaults.colors(
                                            thumbColor = PurpleGradientStart,
                                            activeTrackColor = PurpleGradientStart,
                                            inactiveTrackColor = CardBorderColor
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("1 FPS", fontSize = 11.sp, color = TextSecondary)
                                        Text("30 FPS", fontSize = 11.sp, color = TextSecondary)
                                        Text("60 FPS", fontSize = 11.sp, color = TextSecondary)
                                        Text("120 FPS", fontSize = 11.sp, color = TextSecondary)
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Text(
                                        text = "Quick Presets",
                                        fontSize = 12.sp,
                                        color = TextSecondary,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    val quickFpsList = listOf(15, 24, 30, 48, 60, 90, 120)
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        items(quickFpsList) { fpsVal ->
                                            val isChipSelected = (customFpsText.toIntOrNull() == fpsVal)
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isChipSelected) PurpleGradientStart else CardBackgroundElevated)
                                                    .border(
                                                        1.dp,
                                                        if (isChipSelected) PurpleGradientStart else CardBorderColor,
                                                        RoundedCornerShape(8.dp)
                                                    )
                                                    .clickable {
                                                        customFpsText = fpsVal.toString()
                                                        viewModel.updateFrameRate(fpsVal)
                                                    }
                                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                            ) {
                                                Text(
                                                    text = "$fpsVal FPS",
                                                    fontSize = 12.sp,
                                                    color = if (isChipSelected) Color.White else TextPrimary,
                                                    fontWeight = if (isChipSelected) FontWeight.Bold else FontWeight.Normal
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    OutlinedTextField(
                                        value = customFpsText,
                                        onValueChange = { input ->
                                            val filtered = input.filter { it.isDigit() }.take(3)
                                            customFpsText = filtered
                                            filtered.toIntOrNull()?.let { fpsNum ->
                                                if (fpsNum in 1..240) {
                                                    viewModel.updateFrameRate(fpsNum)
                                                }
                                            }
                                        },
                                        label = { Text("Exact Frame Rate (1-240 FPS)", fontSize = 12.sp) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Number,
                                            imeAction = ImeAction.Done
                                        ),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = PurpleGradientStart,
                                            unfocusedBorderColor = CardBorderColor,
                                            focusedTextColor = TextPrimary,
                                            unfocusedTextColor = TextPrimary,
                                            cursorColor = PurpleGradientStart
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))

                                    GradientButton(
                                        text = "Apply Custom FPS",
                                        onClick = {
                                            customFpsText.toIntOrNull()?.let { fpsNum ->
                                                if (fpsNum > 0) {
                                                    viewModel.updateFrameRate(fpsNum)
                                                }
                                            }
                                            scope.launch {
                                                sheetState.hide()
                                                activeSheet = null
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        height = 46.dp,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                        "codec" -> {
                            Text("Select Video Codec", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text("Choose compression codec or direct stream copy", fontSize = 12.sp, color = TextSecondary)
                            Spacer(modifier = Modifier.height(12.dp))

                            // VideoLAN dav1d AV1 Input Decoder Toggle Banner
                            GradientCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                backgroundColor = CardBackground
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "dav1d AV1 Decoder",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            PremiumBadge(
                                                text = "by VideoLAN",
                                                accent = AccentCyan,
                                                compact = true
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = if (isSourceAv1) {
                                                "AV1 source video detected — uses ultra-fast VideoLAN dav1d decoder"
                                            } else {
                                                "Use VideoLAN dav1d decoder automatically when decoding AV1 input videos"
                                            },
                                            fontSize = 11.sp,
                                            color = if (isSourceAv1) AccentGreen else TextSecondary
                                        )
                                    }
                                    Switch(
                                        checked = config.enableDav1dDecoder,
                                        onCheckedChange = { viewModel.updateEnableDav1dDecoder(it) },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color.White,
                                            checkedTrackColor = PurpleGradientStart
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            val availableCodecs = VideoCodec.supportedForFormat(config.format)
                            availableCodecs.forEach { codec ->
                                val isSelected = config.videoCodec == codec
                                val subtitle = when (codec) {
                                    VideoCodec.H264 -> "Best universal device compatibility (AVC)"
                                    VideoCodec.H265 -> "High efficiency, up to 50% smaller file size (HEVC)"
                                    VideoCodec.AV1 -> "Next-gen royalty-free ultra compression (AV1 + dav1d)"
                                    VideoCodec.VP9 -> "High quality WebM / 4K YouTube standard"
                                    VideoCodec.VP8 -> "Fast WebM streaming video"
                                    VideoCodec.MPEG4 -> "Legacy hardware & AVI/MP4 compatibility"
                                    VideoCodec.COPY -> "Direct stream copy (No re-encoding, instant & lossless)"
                                }
                                val codecBadge = when (codec) {
                                    VideoCodec.H264 -> "AVC"
                                    VideoCodec.H265 -> "HEVC"
                                    VideoCodec.AV1 -> "AV1 • NEW"
                                    VideoCodec.VP9 -> "VP9"
                                    VideoCodec.VP8 -> "VP8"
                                    VideoCodec.MPEG4 -> "MPEG-4"
                                    VideoCodec.COPY -> "LOSSLESS"
                                }
                                val proFeature = ProFeature.forVideoCodec(codec)
                                val isUnlocked = proFeature == null || unlockedFeatures.contains(proFeature)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) CardBackgroundElevated else Color.Transparent)
                                        .clickable {
                                            if (proFeature != null && !isUnlocked) {
                                                requestProFeatureUnlock(proFeature) {
                                                    viewModel.updateCodec(codec)
                                                    scope.launch { sheetState.hide(); activeSheet = null }
                                                }
                                            } else {
                                                viewModel.updateCodec(codec)
                                                scope.launch { sheetState.hide(); activeSheet = null }
                                            }
                                        }
                                        .padding(vertical = 12.dp, horizontal = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = codec.displayName,
                                                color = if (isSelected) PurpleGradientStart else TextPrimary,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            if (proFeature != null) {
                                                PremiumBadge(
                                                    text = if (isUnlocked) "UNLOCKED" else "PRO • AD",
                                                    accent = if (isUnlocked) AccentGreen else PurpleGradientStart,
                                                    compact = true
                                                )
                                            } else {
                                                PremiumBadge(
                                                    text = codecBadge,
                                                    accent = PurpleGradientStart,
                                                    compact = true
                                                )
                                            }
                                        }
                                        Text(subtitle, fontSize = 11.sp, color = TextSecondary)
                                    }
                                    if (isSelected) Text("✓", color = PurpleGradientStart, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        "codec_preset" -> {
                            CodecPresetBottomSheetContent(
                                config = config,
                                viewModel = viewModel,
                                onDismiss = { scope.launch { sheetState.hide(); activeSheet = null } },
                                onRequestUnlockProFeature = requestProFeatureUnlock
                            )
                        }
                        "video_profile" -> {
                            VideoProfileBottomSheetContent(
                                config = config,
                                viewModel = viewModel,
                                onDismiss = { scope.launch { sheetState.hide(); activeSheet = null } }
                            )
                        }
                        "pixel_format" -> {
                            PixelFormatBottomSheetContent(
                                config = config,
                                viewModel = viewModel,
                                onDismiss = { scope.launch { sheetState.hide(); activeSheet = null } },
                                onRequestUnlockProFeature = requestProFeatureUnlock
                            )
                        }
                        "rotation" -> {
                            VideoRotationBottomSheetContent(
                                config = config,
                                viewModel = viewModel,
                                onDismiss = { scope.launch { sheetState.hide(); activeSheet = null } }
                            )
                        }
                        "aspect_ratio" -> {
                            AspectRatioBottomSheetContent(
                                config = config,
                                viewModel = viewModel,
                                onDismiss = { scope.launch { sheetState.hide(); activeSheet = null } },
                                onRequestUnlockProFeature = requestProFeatureUnlock
                            )
                        }
                        "video_speed" -> {
                            VideoSpeedBottomSheetContent(
                                config = config,
                                viewModel = viewModel,
                                onDismiss = { scope.launch { sheetState.hide(); activeSheet = null } }
                            )
                        }
                        "audio_sample_rate" -> {
                            AudioSampleRateBottomSheetContent(
                                config = config,
                                viewModel = viewModel,
                                onDismiss = { scope.launch { sheetState.hide(); activeSheet = null } },
                                onRequestUnlockProFeature = requestProFeatureUnlock
                            )
                        }
                        "audio_dsp" -> {
                            AudioDspBottomSheetContent(
                                config = config,
                                viewModel = viewModel,
                                onDismiss = { scope.launch { sheetState.hide(); activeSheet = null } },
                                onRequestUnlockProFeature = requestProFeatureUnlock
                            )
                        }
                        "video_metadata" -> {
                            VideoMetadataBottomSheetContent(
                                config = config,
                                viewModel = viewModel,
                                onDismiss = { scope.launch { sheetState.hide(); activeSheet = null } }
                            )
                        }
                        "audio_channels" -> {
                            AudioChannelsBottomSheetContent(
                                config = config,
                                viewModel = viewModel,
                                onDismiss = { scope.launch { sheetState.hide(); activeSheet = null } },
                                onRequestUnlockProFeature = requestProFeatureUnlock
                            )
                        }
                        "audio_codec" -> {
                            Text("Select Audio Codec", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text("Choose audio compression format or copy original track", fontSize = 12.sp, color = TextSecondary)
                            Spacer(modifier = Modifier.height(12.dp))
                            val availableAudioCodecs = AudioCodec.supportedCodecsForFormat(config.format, includeCopy = true)
                            availableAudioCodecs.forEach { codec ->
                                val isSelected = config.audioCodec == codec
                                val subtitle = when (codec) {
                                    AudioCodec.AAC -> "High quality & wide compatibility (AAC-LC up to 7.1ch)"
                                    AudioCodec.MP3 -> "Universal MP3 audio standard"
                                    AudioCodec.OPUS -> "Modern low-bitrate high-fidelity (up to 7.1ch)"
                                    AudioCodec.FLAC -> "Lossless compression (Full studio quality up to 7.1ch)"
                                    AudioCodec.WAV_PCM -> "Uncompressed PCM studio master audio"
                                    AudioCodec.AIFF_PCM -> "Apple Uncompressed Big-Endian PCM"
                                    AudioCodec.VORBIS -> "Ogg Vorbis audio standard (up to 7.1ch)"
                                    AudioCodec.AC3 -> "Dolby Digital surround sound (AC-3 up to 5.1ch)"
                                    AudioCodec.EAC3 -> "Enhanced Dolby Digital Plus (E-AC-3 up to 7.1ch)"
                                    AudioCodec.ALAC -> "Apple Lossless Audio Codec (up to 7.1ch)"
                                    AudioCodec.WMA -> "Windows Media Audio v2"
                                    AudioCodec.COPY -> "Direct stream copy (No re-encoding, ultra-fast)"
                                }
                                val proFeature = ProFeature.forAudioCodec(codec)
                                val isUnlocked = proFeature == null || unlockedFeatures.contains(proFeature)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) CardBackgroundElevated else Color.Transparent)
                                        .clickable {
                                            if (proFeature != null && !isUnlocked) {
                                                requestProFeatureUnlock(proFeature) {
                                                    viewModel.updateAudioCodec(codec)
                                                    scope.launch { sheetState.hide(); activeSheet = null }
                                                }
                                            } else {
                                                viewModel.updateAudioCodec(codec)
                                                scope.launch { sheetState.hide(); activeSheet = null }
                                            }
                                        }
                                        .padding(vertical = 12.dp, horizontal = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = codec.displayName,
                                                color = if (isSelected) PurpleGradientStart else TextPrimary,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            if (proFeature != null) {
                                                PremiumBadge(
                                                    text = if (isUnlocked) "UNLOCKED" else "PRO • AD",
                                                    accent = if (isUnlocked) AccentGreen else PurpleGradientStart,
                                                    compact = true
                                                )
                                            } else {
                                                PremiumBadge(
                                                    text = codec.badge,
                                                    accent = PurpleGradientStart,
                                                    compact = true
                                                )
                                            }
                                        }
                                        Text(subtitle, fontSize = 11.sp, color = TextSecondary)
                                    }
                                    if (isSelected) Text("✓", color = PurpleGradientStart, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        "audio_bitrate" -> {
                            Text("Select Audio Bitrate", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text("Higher bitrate delivers clearer audio, lower bitrate saves file size", fontSize = 12.sp, color = TextSecondary)
                            Spacer(modifier = Modifier.height(14.dp))

                            val audioBitratePresets = listOf(
                                320 to "Maximum Quality (Studio standard, pristine clarity)",
                                256 to "Very High Quality (Audiophile / high fidelity)",
                                192 to "High Quality (Recommended for movies & music)",
                                160 to "Standard Quality (Balanced sound & size)",
                                128 to "Good Quality (Default for web streaming)",
                                96 to "Voice & Podcast (Efficient compression)",
                                64 to "Low Bitrate (Maximum space saving)"
                            )

                            audioBitratePresets.forEach { (bitrate, desc) ->
                                val isSelected = config.audioBitrateKbps == bitrate
                                val proFeature = ProFeature.forAudioBitrate(bitrate)
                                val isUnlocked = proFeature == null || unlockedFeatures.contains(proFeature)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) CardBackgroundElevated else Color.Transparent)
                                        .clickable {
                                            if (proFeature != null && !isUnlocked) {
                                                requestProFeatureUnlock(proFeature) {
                                                    viewModel.updateAudioBitrate(bitrate)
                                                    scope.launch { sheetState.hide(); activeSheet = null }
                                                }
                                            } else {
                                                viewModel.updateAudioBitrate(bitrate)
                                                scope.launch { sheetState.hide(); activeSheet = null }
                                            }
                                        }
                                        .padding(vertical = 12.dp, horizontal = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "$bitrate kbps",
                                                fontSize = 15.sp,
                                                color = if (isSelected) PurpleGradientStart else TextPrimary,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            )
                                            if (proFeature != null) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                PremiumBadge(
                                                    text = if (isUnlocked) "UNLOCKED" else "PRO • AD",
                                                    accent = if (isUnlocked) AccentGreen else PurpleGradientStart,
                                                    compact = true
                                                )
                                            }
                                        }
                                        Text(desc, fontSize = 11.sp, color = TextSecondary)
                                    }
                                    if (isSelected) Text("✓", color = PurpleGradientStart, fontWeight = FontWeight.Bold)
                                }
                            }

                            val isCustomBitrateActive = audioBitratePresets.none { it.first == config.audioBitrateKbps }
                            var isCustomAudioBitrateExpanded by remember { mutableStateOf(isCustomBitrateActive) }
                            var customAudioBitrateText by remember { mutableStateOf(config.audioBitrateKbps.toString()) }

                            Spacer(modifier = Modifier.height(6.dp))
                            Divider(color = DividerColor, thickness = 0.5.dp)
                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isCustomAudioBitrateExpanded = !isCustomAudioBitrateExpanded }
                                    .padding(vertical = 12.dp, horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = if (isCustomBitrateActive) "Custom Bitrate (${config.audioBitrateKbps} kbps)" else "Custom Audio Bitrate",
                                        color = if (isCustomBitrateActive) PurpleGradientStart else TextPrimary,
                                        fontWeight = if (isCustomBitrateActive) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                    Text("Adjust target bitrate with slider or exact kbps (32 - 512 kbps)", fontSize = 11.sp, color = TextSecondary)
                                }
                                if (isCustomBitrateActive) {
                                    Text("✓", color = PurpleGradientStart, fontWeight = FontWeight.Bold)
                                } else {
                                    Icon(
                                        imageVector = if (isCustomAudioBitrateExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = TextSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            AnimatedVisibility(visible = isCustomAudioBitrateExpanded) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                        .background(CardBackground, RoundedCornerShape(16.dp))
                                        .border(1.dp, CardBorderColor, RoundedCornerShape(16.dp))
                                        .padding(16.dp)
                                ) {
                                    val currentBitrate = (customAudioBitrateText.toIntOrNull() ?: config.audioBitrateKbps).coerceIn(32, 512)

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Target Audio Bitrate",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary
                                        )
                                        PremiumBadge(
                                            text = "$currentBitrate kbps",
                                            accent = PurpleGradientStart,
                                            compact = false
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Slider(
                                        value = currentBitrate.toFloat().coerceIn(32f, 512f),
                                        onValueChange = { newBitrate ->
                                            val rounded = (newBitrate.toInt() / 16) * 16
                                            val finalVal = rounded.coerceIn(32, 512)
                                            customAudioBitrateText = finalVal.toString()
                                            viewModel.updateAudioBitrate(finalVal)
                                        },
                                        valueRange = 32f..512f,
                                        steps = 0,
                                        colors = SliderDefaults.colors(
                                            thumbColor = PurpleGradientStart,
                                            activeTrackColor = PurpleGradientStart,
                                            inactiveTrackColor = CardBorderColor
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("32 kbps", fontSize = 11.sp, color = TextSecondary)
                                        Text("192 kbps", fontSize = 11.sp, color = TextSecondary)
                                        Text("320 kbps", fontSize = 11.sp, color = TextSecondary)
                                        Text("512 kbps", fontSize = 11.sp, color = TextSecondary)
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Text("Quick Presets", fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
                                    Spacer(modifier = Modifier.height(8.dp))

                                    val quickBitrateList = listOf(64, 96, 128, 160, 192, 224, 256, 320, 384, 448, 512)
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        items(quickBitrateList) { bVal ->
                                            val isChipSelected = (customAudioBitrateText.toIntOrNull() == bVal)
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isChipSelected) PurpleGradientStart else CardBackgroundElevated)
                                                    .border(
                                                        1.dp,
                                                        if (isChipSelected) PurpleGradientStart else CardBorderColor,
                                                        RoundedCornerShape(8.dp)
                                                    )
                                                    .clickable {
                                                        customAudioBitrateText = bVal.toString()
                                                        viewModel.updateAudioBitrate(bVal)
                                                    }
                                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                            ) {
                                                Text(
                                                    text = "$bVal k",
                                                    fontSize = 12.sp,
                                                    color = if (isChipSelected) Color.White else TextPrimary,
                                                    fontWeight = if (isChipSelected) FontWeight.Bold else FontWeight.Normal
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    OutlinedTextField(
                                        value = customAudioBitrateText,
                                        onValueChange = { input ->
                                            val filtered = input.filter { it.isDigit() }.take(4)
                                            customAudioBitrateText = filtered
                                            filtered.toIntOrNull()?.let { bNum ->
                                                if (bNum in 32..512) {
                                                    viewModel.updateAudioBitrate(bNum)
                                                }
                                            }
                                        },
                                        label = { Text("Exact Audio Bitrate (32-512 kbps)", fontSize = 12.sp) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Number,
                                            imeAction = ImeAction.Done
                                        ),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = PurpleGradientStart,
                                            unfocusedBorderColor = CardBorderColor,
                                            focusedTextColor = TextPrimary,
                                            unfocusedTextColor = TextPrimary,
                                            cursorColor = PurpleGradientStart
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))

                                    GradientButton(
                                        text = "Apply Audio Bitrate",
                                        onClick = {
                                            customAudioBitrateText.toIntOrNull()?.let { bNum ->
                                                if (bNum > 0) {
                                                    viewModel.updateAudioBitrate(bNum)
                                                }
                                            }
                                            scope.launch {
                                                sheetState.hide()
                                                activeSheet = null
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        height = 46.dp,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                        "quality" -> {
                            Text("Select Video Quality / Bitrate", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text("Controls video compression, visual clarity and file size", fontSize = 12.sp, color = TextSecondary)
                            Spacer(modifier = Modifier.height(12.dp))

                                if (config.useCustomCrf) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(CardBackgroundElevated)
                                            .border(1.dp, PurpleGradientStart, RoundedCornerShape(10.dp))
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                            Text(
                                                text = "CRF Mode Active (CRF ${config.customCrf})",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = PurpleGradientStart
                                            )
                                            Text(
                                                text = "Constant Rate Factor set in Advanced Settings. Tap any preset below to switch to bitrate mode.",
                                                fontSize = 11.sp,
                                                color = TextSecondary
                                            )
                                        }
                                        Text("✓", color = PurpleGradientStart, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                }

                                QualityPreset.values().forEach { q ->
                                    val isSelected = config.quality == q && !config.useCustomCrf
                                    val isCustom = q == QualityPreset.CUSTOM

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (isSelected && !isCustom) CardBackgroundElevated else Color.Transparent)
                                                .clickable {
                                                    if (isCustom) {
                                                        viewModel.updateQuality(QualityPreset.CUSTOM)
                                                    } else {
                                                        viewModel.updateQuality(q)
                                                        scope.launch { sheetState.hide(); activeSheet = null }
                                                    }
                                                }
                                                .padding(vertical = 12.dp, horizontal = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = if (isCustom && isSelected) {
                                                        "Custom (${formatBitrate(config.customBitrateKbps)})"
                                                    } else {
                                                        q.label
                                                    },
                                                    fontSize = 15.sp,
                                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                                    color = if (isSelected) PurpleGradientStart else TextPrimary
                                                )
                                                if (isCustom) {
                                                    Text(
                                                        text = if (isSelected) "Tap below to adjust custom bitrate" else "Set custom video bitrate (500 kbps - 30 Mbps)",
                                                        fontSize = 11.sp,
                                                        color = TextSecondary
                                                    )
                                                }
                                            }
                                            if (isSelected) {
                                                Text("✓", color = PurpleGradientStart, fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        AnimatedVisibility(visible = isCustom && isSelected) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 4.dp, vertical = 6.dp)
                                                    .background(CardBackground, RoundedCornerShape(14.dp))
                                                    .border(1.dp, CardBorderColor, RoundedCornerShape(14.dp))
                                                    .padding(14.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                                        Text(
                                                            text = "Target Bitrate",
                                                            fontSize = 13.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = TextPrimary,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = "${config.customBitrateKbps} kbps exact",
                                                            fontSize = 11.sp,
                                                            color = TextSecondary,
                                                            maxLines = 1
                                                        )
                                                    }
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(30.dp)
                                                                .clip(RoundedCornerShape(8.dp))
                                                                .background(CardBackgroundElevated)
                                                                .border(1.dp, CardBorderColor, RoundedCornerShape(8.dp))
                                                                .clickable {
                                                                    val stepped = (config.customBitrateKbps - 250).coerceIn(500, 30000)
                                                                    viewModel.updateCustomBitrate(stepped)
                                                                },
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text("−", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                                        }
                                                        PremiumBadge(
                                                            text = formatBitrate(config.customBitrateKbps),
                                                            accent = PurpleGradientStart,
                                                            compact = false
                                                        )
                                                        Box(
                                                            modifier = Modifier
                                                                .size(30.dp)
                                                                .clip(RoundedCornerShape(8.dp))
                                                                .background(CardBackgroundElevated)
                                                                .border(1.dp, CardBorderColor, RoundedCornerShape(8.dp))
                                                                .clickable {
                                                                    val stepped = (config.customBitrateKbps + 250).coerceIn(500, 30000)
                                                                    viewModel.updateCustomBitrate(stepped)
                                                                },
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text("+", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                                        }
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(6.dp))

                                                Slider(
                                                    value = config.customBitrateKbps.toFloat().coerceIn(500f, 30000f),
                                                    onValueChange = { newBitrate ->
                                                        val snapped = ((newBitrate.toInt() + 50) / 100) * 100
                                                        viewModel.updateCustomBitrate(snapped.coerceIn(500, 30000))
                                                    },
                                                    valueRange = 500f..30000f,
                                                    steps = 0,
                                                    colors = SliderDefaults.colors(
                                                        thumbColor = PurpleGradientStart,
                                                        activeTrackColor = PurpleGradientStart,
                                                        inactiveTrackColor = CardBorderColor
                                                    )
                                                )

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text("500 kbps", fontSize = 11.sp, color = TextSecondary)
                                                    Text("15 Mbps", fontSize = 11.sp, color = TextSecondary)
                                                    Text("30 Mbps", fontSize = 11.sp, color = TextSecondary)
                                                }

                                                Spacer(modifier = Modifier.height(10.dp))

                                                Text(
                                                    text = "Quick Presets",
                                                    fontSize = 12.sp,
                                                    color = TextSecondary,
                                                    fontWeight = FontWeight.Medium
                                                )
                                                Spacer(modifier = Modifier.height(6.dp))

                                                val quickBitrates = listOf(
                                                    1000 to "1 Mbps",
                                                    2500 to "2.5 Mbps",
                                                    4000 to "4 Mbps",
                                                    6000 to "6 Mbps",
                                                    8000 to "8 Mbps",
                                                    12000 to "12 Mbps",
                                                    16000 to "16 Mbps",
                                                    20000 to "20 Mbps"
                                                )

                                                LazyRow(
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    items(quickBitrates) { (kbpsVal, label) ->
                                                        val isChipSelected = (config.customBitrateKbps in (kbpsVal - 100)..(kbpsVal + 100))
                                                        Box(
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(8.dp))
                                                                .background(if (isChipSelected) PurpleGradientStart else CardBackgroundElevated)
                                                                .border(
                                                                    1.dp,
                                                                    if (isChipSelected) PurpleGradientStart else CardBorderColor,
                                                                    RoundedCornerShape(8.dp)
                                                                )
                                                                .clickable {
                                                                    viewModel.updateCustomBitrate(kbpsVal)
                                                                }
                                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                                        ) {
                                                            Text(
                                                                text = label,
                                                                fontSize = 12.sp,
                                                                color = if (isChipSelected) Color.White else TextPrimary,
                                                                fontWeight = if (isChipSelected) FontWeight.Bold else FontWeight.Normal,
                                                                maxLines = 1,
                                                                softWrap = false
                                                            )
                                                        }
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(12.dp))

                                                var exactInput by remember {
                                                    mutableStateOf(config.customBitrateKbps.toString())
                                                }
                                                LaunchedEffect(config.customBitrateKbps) {
                                                    if (exactInput.toIntOrNull() != config.customBitrateKbps) {
                                                        exactInput = config.customBitrateKbps.toString()
                                                    }
                                                }

                                                OutlinedTextField(
                                                    value = exactInput,
                                                    onValueChange = { input ->
                                                        val filtered = input.filter { it.isDigit() }.take(6)
                                                        exactInput = filtered
                                                        filtered.toIntOrNull()?.let { kbps ->
                                                            if (kbps in 100..100000) {
                                                                viewModel.updateCustomBitrate(kbps)
                                                            }
                                                        }
                                                    },
                                                    label = { Text("Exact Bitrate (kbps)", fontSize = 12.sp) },
                                                    singleLine = true,
                                                    keyboardOptions = KeyboardOptions(
                                                        keyboardType = KeyboardType.Number,
                                                        imeAction = ImeAction.Done
                                                    ),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedBorderColor = PurpleGradientStart,
                                                        unfocusedBorderColor = CardBorderColor,
                                                        focusedTextColor = TextPrimary,
                                                        unfocusedTextColor = TextPrimary,
                                                        cursorColor = PurpleGradientStart
                                                    ),
                                                    modifier = Modifier.fillMaxWidth()
                                                )

                                                Spacer(modifier = Modifier.height(12.dp))

                                                GradientButton(
                                                    text = "Apply Custom Bitrate",
                                                    onClick = {
                                                        exactInput.toIntOrNull()?.let { kbps ->
                                                            if (kbps > 0) {
                                                                viewModel.updateCustomBitrate(kbps)
                                                            }
                                                        }
                                                        scope.launch {
                                                            sheetState.hide()
                                                            activeSheet = null
                                                        }
                                                    },
                                                    shape = RoundedCornerShape(12.dp),
                                                    height = 46.dp,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                        }
                                    }
                                }
                        }
                        "audio_tracks" -> {
                            AudioTracksSheet(
                                config = config,
                                detectedAudioTracks = detectedAudioTracks,
                                hasSourceAudio = hasSourceAudio,
                                isProbing = isProbingTracks,
                                onToggleTrack = { idx -> viewModel.toggleAudioTrack(idx) },
                                onSelectAllTracks = { selectAll -> viewModel.selectAllAudioTracks(selectAll) },
                                onChangeTrackLanguage = { idx ->
                                    targetTrackIndexForLanguage = idx
                                    previousSheet = "audio_tracks"
                                    activeSheet = "lang_track"
                                },
                                onToggleMute = { mute -> viewModel.updateRemoveOriginalAudio(mute) },
                                onChangeLangOriginal = {
                                    previousSheet = "audio_tracks"
                                    activeSheet = "lang_original"
                                },
                                onAddExternalAudio = { audioPickerLauncher.launch("audio/*") },
                                onRemoveExternalAudio = { viewModel.removeExternalAudio() },
                                onChangeLangExternal = {
                                    previousSheet = "audio_tracks"
                                    activeSheet = "lang_external"
                                },
                                onDone = {
                                    scope.launch { sheetState.hide(); activeSheet = null; previousSheet = null }
                                }
                            )
                        }
                        "subtitles" -> {
                            SubtitlesSheet(
                                config = config,
                                detectedSubtitleTracks = detectedSubtitleTracks,
                                isProbing = isProbingTracks,
                                onToggleSubtitleTrack = { idx -> viewModel.toggleSubtitleTrack(idx) },
                                onSelectAllSubtitleTracks = { selectAll -> viewModel.selectAllSubtitleTracks(selectAll) },
                                onChangeSubtitleLanguage = { idx ->
                                    targetSubtitleIndexForLanguage = idx
                                    previousSheet = "subtitles"
                                    activeSheet = "lang_sub_track"
                                },
                                onToggleRemoveSubtitles = { remove -> viewModel.updateRemoveOriginalSubtitles(remove) },
                                onChangeLangOriginal = {
                                    previousSheet = "subtitles"
                                    activeSheet = "lang_sub_original"
                                },
                                onAddExternalSubtitle = { subtitlePickerLauncher.launch("*/*") },
                                onRemoveExternalSubtitle = { viewModel.removeExternalSubtitle() },
                                onChangeLangExternal = {
                                    previousSheet = "subtitles"
                                    activeSheet = "lang_sub_external"
                                },
                                onToggleBurnIn = { burn -> viewModel.updateBurnSubtitlesIntoVideo(burn) },
                                onDone = {
                                    scope.launch { sheetState.hide(); activeSheet = null; previousSheet = null }
                                }
                            )
                        }
                        "lang_track" -> {
                            val currentLang = config.audioTrackConfig.getLanguageForTrack(targetTrackIndexForLanguage)
                            val trackLabel = detectedAudioTracks.find { it.index == targetTrackIndexForLanguage }?.displayTitle
                                ?: "Track ${targetTrackIndexForLanguage + 1}"
                            AudioLanguageSheet(
                                title = "$trackLabel Language",
                                subtitle = "Choose language metadata tag for this audio stream",
                                selectedLanguage = currentLang,
                                onSelect = { lang ->
                                    viewModel.updateAudioTrackLanguage(targetTrackIndexForLanguage, lang)
                                    if (previousSheet != null) {
                                        activeSheet = previousSheet
                                        previousSheet = null
                                    } else {
                                        scope.launch { sheetState.hide(); activeSheet = null }
                                    }
                                }
                            )
                        }
                        "lang_sub_track" -> {
                            val currentLang = config.subtitleTrackConfig.getLanguageForSubtitle(targetSubtitleIndexForLanguage)
                            val subLabel = detectedSubtitleTracks.find { it.index == targetSubtitleIndexForLanguage }?.displayTitle
                                ?: "Subtitle ${targetSubtitleIndexForLanguage + 1}"
                            AudioLanguageSheet(
                                title = "$subLabel Language",
                                subtitle = "Choose language metadata tag for this subtitle stream",
                                selectedLanguage = currentLang,
                                onSelect = { lang ->
                                    viewModel.updateSubtitleTrackLanguage(targetSubtitleIndexForLanguage, lang)
                                    if (previousSheet != null) {
                                        activeSheet = previousSheet
                                        previousSheet = null
                                    } else {
                                        scope.launch { sheetState.hide(); activeSheet = null }
                                    }
                                }
                            )
                        }
                        "lang_original" -> {
                            AudioLanguageSheet(
                                title = "Original Audio Language",
                                subtitle = "Choose language metadata tag for original audio track",
                                selectedLanguage = config.audioTrackConfig.originalAudioLanguage,
                                onSelect = { lang ->
                                    viewModel.updateOriginalAudioLanguage(lang)
                                    if (previousSheet != null) {
                                        activeSheet = previousSheet
                                        previousSheet = null
                                    } else {
                                        scope.launch { sheetState.hide(); activeSheet = null }
                                    }
                                }
                            )
                        }
                        "lang_external" -> {
                            AudioLanguageSheet(
                                title = "External Audio Language",
                                subtitle = "Choose language metadata tag for added external audio track",
                                selectedLanguage = config.audioTrackConfig.externalAudioLanguage,
                                onSelect = { lang ->
                                    viewModel.updateExternalAudioLanguage(lang)
                                    if (previousSheet != null) {
                                        activeSheet = previousSheet
                                        previousSheet = null
                                    } else {
                                        scope.launch { sheetState.hide(); activeSheet = null }
                                    }
                                }
                            )
                        }
                        "lang_sub_original" -> {
                            AudioLanguageSheet(
                                title = "Original Subtitle Language",
                                subtitle = "Choose language metadata tag for original subtitle track",
                                selectedLanguage = config.subtitleTrackConfig.originalSubtitleLanguage,
                                onSelect = { lang ->
                                    viewModel.updateOriginalSubtitleLanguage(lang)
                                    if (previousSheet != null) {
                                        activeSheet = previousSheet
                                        previousSheet = null
                                    } else {
                                        scope.launch { sheetState.hide(); activeSheet = null }
                                    }
                                }
                            )
                        }
                        "lang_sub_external" -> {
                            AudioLanguageSheet(
                                title = "External Subtitle Language",
                                subtitle = "Choose language metadata tag for added external subtitle track",
                                selectedLanguage = config.subtitleTrackConfig.externalSubtitleLanguage,
                                onSelect = { lang ->
                                    viewModel.updateExternalSubtitleLanguage(lang)
                                    if (previousSheet != null) {
                                        activeSheet = previousSheet
                                        previousSheet = null
                                    } else {
                                        scope.launch { sheetState.hide(); activeSheet = null }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    pendingUnlockFeature?.let { feature ->
        WatchRewardedAdDialog(
            features = listOf(feature),
            onUnlocked = {
                val callback = pendingUnlockOnSuccess
                pendingUnlockFeature = null
                pendingUnlockOnSuccess = null
                if (callback != null) {
                    callback.invoke()
                } else {
                    when (feature) {
                        ProFeature.HEVC_CODEC -> viewModel.updateCodec(VideoCodec.H265)
                        ProFeature.AV1_CODEC -> viewModel.updateCodec(VideoCodec.AV1)
                        ProFeature.VP9_CODEC -> viewModel.updateCodec(VideoCodec.VP9)
                        ProFeature.RES_8K -> {}
                        ProFeature.RES_4K -> viewModel.updateResolution(VideoResolution.R_2160P)
                        ProFeature.RES_2K -> viewModel.updateResolution(VideoResolution.R_1440P)
                        ProFeature.FPS_60 -> viewModel.updateFrameRate(60)
                        ProFeature.PIX_FMT_10BIT -> viewModel.updateVideoPixelFormat(VideoPixelFormat.YUV420P10LE)
                        ProFeature.PRESET_MASTERING -> viewModel.updateX264Preset(X264Preset.SLOW)
                        ProFeature.SOCIAL_BLUR_BG -> viewModel.updateAspectRatioScaleMode(AspectRatioScaleMode.PAD_BLUR)
                        ProFeature.AUDIO_LOSSLESS -> viewModel.updateAudioCodec(AudioCodec.FLAC)
                        ProFeature.AUDIO_BITRATE_320K -> viewModel.updateAudioBitrate(320)
                        ProFeature.AUDIO_SURROUND_7_1 -> viewModel.updateAudioChannelLayout(AudioChannelLayout.SURROUND_7_1)
                        ProFeature.AUDIO_SURROUND_5_1 -> viewModel.updateAudioChannelLayout(AudioChannelLayout.SURROUND_5_1)
                        ProFeature.AUDIO_SAMPLE_192K -> viewModel.updateAudioSampleRateHz(192000)
                        ProFeature.AUDIO_BIT_DEPTH_HIRES -> {}
                        ProFeature.AUDIO_NORMALIZE_R128 -> viewModel.updateNormalizeAudio(true)
                    }
                    scope.launch { sheetState.hide(); activeSheet = null }
                }
            },
            onDismiss = {
                pendingUnlockFeature = null
                pendingUnlockOnSuccess = null
            }
        )
    }

    pendingConvertFeatures?.let { features ->
        WatchRewardedAdDialog(
            features = features,
            onUnlocked = {
                pendingConvertFeatures = null
                viewModel.startConversion()
                onStartConversion()
            },
            onDismiss = { pendingConvertFeatures = null }
        )
    }
}

private fun formatBitrate(kbps: Int): String {
    return if (kbps >= 1000) {
        val mbps = kbps / 1000.0
        if (kbps % 1000 == 0) {
            "${kbps / 1000} Mbps"
        } else {
            String.format(Locale.US, "%.1f Mbps", mbps)
        }
    } else {
        "$kbps kbps"
    }
}

@Composable
private fun AudioLanguageSheet(
    title: String,
    subtitle: String,
    selectedLanguage: AudioLanguage,
    onSelect: (AudioLanguage) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredLanguages = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            AudioLanguage.values().toList()
        } else {
            val q = searchQuery.trim().lowercase()
            AudioLanguage.values().filter {
                it.displayName.lowercase().contains(q) ||
                it.nativeName.lowercase().contains(q) ||
                it.isoCode.lowercase().contains(q)
            }
        }
    }

    Text(
        text = title,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
    )
    Text(
        text = subtitle,
        fontSize = 12.sp,
        color = TextSecondary
    )
    Spacer(modifier = Modifier.height(12.dp))

    OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = { Text("Search language (e.g. English, Spanish, French)...", fontSize = 12.sp, color = TextSecondary) },
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PurpleGradientStart,
            unfocusedBorderColor = CardBorderColor,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = PurpleGradientStart
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(10.dp))

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .height(340.dp)
    ) {
        items(filteredLanguages) { lang ->
            val isSelected = lang == selectedLanguage
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) CardBackground else Color.Transparent)
                    .clickable { onSelect(lang) }
                    .padding(vertical = 10.dp, horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = lang.displayName,
                            color = if (isSelected) PurpleGradientStart else TextPrimary,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            fontSize = 14.sp
                        )
                        if (lang.code != "und") {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "[${lang.code.uppercase()}]",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Text(
                        text = "ISO 639-2: ${lang.isoCode}",
                        fontSize = 11.sp,
                        color = TextSecondary.copy(alpha = 0.7f)
                    )
                }
                if (isSelected) {
                    Text(
                        text = "✓",
                        color = PurpleGradientStart,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}


@Composable
private fun AudioTracksSheet(
    config: ConversionConfig,
    detectedAudioTracks: List<DetectedAudioTrack>,
    hasSourceAudio: Boolean,
    isProbing: Boolean,
    onToggleTrack: (Int) -> Unit,
    onSelectAllTracks: (Boolean) -> Unit,
    onChangeTrackLanguage: (Int) -> Unit,
    onToggleMute: (Boolean) -> Unit,
    onChangeLangOriginal: () -> Unit,
    onAddExternalAudio: () -> Unit,
    onRemoveExternalAudio: () -> Unit,
    onChangeLangExternal: () -> Unit,
    onDone: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Audiotrack,
                contentDescription = null,
                tint = PurpleGradientStart,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Audio Tracks & Language",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Select multiple audio streams & set independent languages",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // SECTION 1: Source Video Audio Streams
        Text(
            text = "VIDEO AUDIO STREAMS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = PurpleGradientStart,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (isProbing) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CardBackground)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = PurpleGradientStart,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Scanning audio streams in video...",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
        } else if (!hasSourceAudio && detectedAudioTracks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CardBackground)
                    .border(1.dp, CardBorderColor, RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.VolumeOff,
                        contentDescription = null,
                        tint = AccentRed,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "No Audio Detected in Video",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Text(
                            text = "This video contains no audio stream. You can attach an external audio file below.",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            // Video has audio
            val isMuted = config.audioTrackConfig.removeOriginalAudio

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CardBackground)
                    .border(1.dp, CardBorderColor, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(modifier = Modifier.weight(1f).padding(end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                        contentDescription = null,
                        tint = if (isMuted) AccentRed else PurpleGradientStart,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Original Audio Stream",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Text(
                            text = if (isMuted) "Muted (Audio removed from output video)" else "Audio enabled in output video",
                            fontSize = 11.sp,
                            color = if (isMuted) AccentRed.copy(alpha = 0.85f) else TextSecondary
                        )
                    }
                }
                Switch(
                    checked = !isMuted,
                    onCheckedChange = { keep -> onToggleMute(!keep) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = PurpleGradientStart,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = CardBorderColor
                    )
                )
            }

            if (!isMuted) {
                Spacer(modifier = Modifier.height(10.dp))

                if (detectedAudioTracks.size > 1) {
                    val allIndices = detectedAudioTracks.map { it.index }.toSet()
                    val selectedIndices = config.audioTrackConfig.selectedAudioTrackIndices
                    val isAllSelected = selectedIndices.containsAll(allIndices)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Select Tracks to Keep (${selectedIndices.size} of ${detectedAudioTracks.size} Selected):",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextSecondary
                        )
                        Text(
                            text = if (isAllSelected) "Deselect All" else "Select All",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PurpleGradientStart,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { onSelectAllTracks(!isAllSelected) }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))

                    // Keep All toggle row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isAllSelected) PurpleGradientStart.copy(alpha = 0.12f) else CardBackgroundElevated)
                            .border(1.dp, if (isAllSelected) PurpleGradientStart else CardBorderColor, RoundedCornerShape(10.dp))
                            .clickable { onSelectAllTracks(!isAllSelected) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = isAllSelected,
                                onCheckedChange = { onSelectAllTracks(it) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = PurpleGradientStart,
                                    uncheckedColor = TextSecondary,
                                    checkmarkColor = Color.White
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = "Keep All Detected Audio Tracks",
                                    fontSize = 13.sp,
                                    fontWeight = if (isAllSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isAllSelected) PurpleGradientStart else TextPrimary
                                )
                                Text(
                                    text = "Preserve all ${detectedAudioTracks.size} audio streams in converted video",
                                    fontSize = 10.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    detectedAudioTracks.forEach { track ->
                        val isTrackSelected = config.audioTrackConfig.isTrackSelected(track.index)
                        val trackLang = config.audioTrackConfig.getLanguageForTrack(track.index)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isTrackSelected) PurpleGradientStart.copy(alpha = 0.12f) else CardBackgroundElevated)
                                .border(1.dp, if (isTrackSelected) PurpleGradientStart else CardBorderColor, RoundedCornerShape(10.dp))
                                .clickable { onToggleTrack(track.index) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(modifier = Modifier.weight(1f).padding(end = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = isTrackSelected,
                                    onCheckedChange = { onToggleTrack(track.index) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = PurpleGradientStart,
                                        uncheckedColor = TextSecondary,
                                        checkmarkColor = Color.White
                                    )
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Column {
                                    Text(
                                        text = "Track ${track.index + 1}: ${track.displayTitle}",
                                        fontSize = 13.sp,
                                        fontWeight = if (isTrackSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isTrackSelected) PurpleGradientStart else TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val bitrateInfo = if (track.bitrate >= 1000L) " • ${track.bitrate / 1000L} kbps" else ""
                                    Text(
                                        text = "Codec: ${track.codecShortName} • ${track.channelCount}ch • ${track.sampleRate} Hz$bitrateInfo",
                                        fontSize = 10.sp,
                                        color = TextSecondary
                                    )
                                }
                            }

                            // Per-track Language Chip
                            val langLabel = if (trackLang == AudioLanguage.DEFAULT) "Default" else "${trackLang.displayName} [${trackLang.code.uppercase()}]"
                            PremiumChip(
                                text = langLabel,
                                isSelected = isTrackSelected,
                                onClick = { onChangeTrackLanguage(track.index) },
                                leadingIcon = Icons.Default.Translate,
                                compact = true
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                } else if (detectedAudioTracks.size == 1) {
                    val track = detectedAudioTracks[0]
                    val trackLang = config.audioTrackConfig.getLanguageForTrack(track.index)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CardBackgroundElevated)
                            .border(1.dp, CardBorderColor, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                            Text(
                                text = "Detected Stream: ${track.displayTitle}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            val bitrateInfo = if (track.bitrate >= 1000L) " • ${track.bitrate / 1000L} kbps" else ""
                            Text(
                                text = "Codec: ${track.codecShortName} • ${track.channelCount}ch • ${track.sampleRate} Hz$bitrateInfo",
                                fontSize = 10.sp,
                                color = TextSecondary
                            )
                        }
                        // Per-track Language Chip
                        val langLabel = if (trackLang == AudioLanguage.DEFAULT) "Default" else "${trackLang.displayName} [${trackLang.code.uppercase()}]"
                        PremiumActionButton(
                            text = langLabel,
                            onClick = { onChangeTrackLanguage(track.index) },
                            accent = PurpleGradientStart,
                            icon = Icons.Default.Translate,
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CardBackgroundElevated)
                            .border(1.dp, CardBorderColor, RoundedCornerShape(10.dp))
                            .clickable { onChangeLangOriginal() }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Translate,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Audio Language Tag",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val lang = config.audioTrackConfig.originalAudioLanguage
                            val label = if (lang == AudioLanguage.DEFAULT) "Default / Original" else "${lang.displayName} [${lang.code.uppercase()}]"
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PurpleGradientStart
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Divider(color = DividerColor, thickness = 0.5.dp)
        Spacer(modifier = Modifier.height(16.dp))

        // SECTION 2: External Audio Track
        Text(
            text = "EXTERNAL AUDIO FILE",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = AccentCyan,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (!config.audioTrackConfig.hasExternalAudio) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, PurpleGradientStart.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .background(PurpleGradientStart.copy(alpha = 0.08f))
                    .clickable { onAddExternalAudio() }
                    .padding(vertical = 12.dp, horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AddCircleOutline,
                    contentDescription = null,
                    tint = PurpleGradientStart,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Add External Audio (.mp3, .aac, .m4a, .wav)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PurpleGradientStart
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CardBackgroundElevated)
                    .border(1.dp, CardBorderColor, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Audiotrack,
                            contentDescription = null,
                            tint = AccentCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = config.audioTrackConfig.externalAudioName ?: "External Audio Track",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Attached Audio File",
                                fontSize = 10.sp,
                                color = AccentCyan
                            )
                        }
                    }

                    IconButton(
                        onClick = onRemoveExternalAudio,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Remove external audio",
                            tint = AccentRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(CardBackground)
                        .clickable { onChangeLangExternal() }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "External Track Language",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val extLang = config.audioTrackConfig.externalAudioLanguage
                        val label = if (extLang == AudioLanguage.DEFAULT) "Default" else "${extLang.displayName} [${extLang.code.uppercase()}]"
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AccentCyan
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        GradientButton(
            text = "Done",
            onClick = onDone,
            shape = RoundedCornerShape(12.dp),
            height = 48.dp,
            gradient = PrimaryGradient
        )
        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun SubtitlesSheet(
    config: ConversionConfig,
    detectedSubtitleTracks: List<DetectedSubtitleTrack>,
    isProbing: Boolean,
    onToggleSubtitleTrack: (Int) -> Unit,
    onSelectAllSubtitleTracks: (Boolean) -> Unit,
    onChangeSubtitleLanguage: (Int) -> Unit,
    onToggleRemoveSubtitles: (Boolean) -> Unit,
    onChangeLangOriginal: () -> Unit,
    onAddExternalSubtitle: () -> Unit,
    onRemoveExternalSubtitle: () -> Unit,
    onChangeLangExternal: () -> Unit,
    onToggleBurnIn: (Boolean) -> Unit,
    onDone: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Subtitles,
                contentDescription = null,
                tint = PurpleGradientStart,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Subtitles & Hardsub",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Embedded subtitles, hardsub burn-in & external .srt files",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // SECTION 1: Embedded Subtitle Streams
        Text(
            text = "EMBEDDED SUBTITLE STREAMS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = PurpleGradientStart,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (isProbing) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CardBackground)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = PurpleGradientStart,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Scanning for embedded subtitles...",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
        } else if (detectedSubtitleTracks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CardBackground)
                    .border(1.dp, CardBorderColor, RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Subtitles,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "No Embedded Subtitles Detected",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Source video has no embedded subtitle tracks. You can attach an external subtitle file (.srt, .vtt) below.",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            // Video has embedded subtitles
            val isStripped = config.subtitleTrackConfig.removeOriginalSubtitles

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CardBackground)
                    .border(1.dp, CardBorderColor, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = "Embedded Subtitle Streams",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Text(
                        text = if (isStripped) "Subtitles stripped / excluded from output" else "Keep embedded subtitle streams",
                        fontSize = 11.sp,
                        color = if (isStripped) AccentRed.copy(alpha = 0.85f) else TextSecondary
                    )
                }
                Switch(
                    checked = !isStripped,
                    onCheckedChange = { keep -> onToggleRemoveSubtitles(!keep) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = PurpleGradientStart,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = CardBorderColor
                    )
                )
            }

            if (!isStripped) {
                Spacer(modifier = Modifier.height(10.dp))

                if (detectedSubtitleTracks.size > 1) {
                    val allIndices = detectedSubtitleTracks.map { it.index }.toSet()
                    val selectedIndices = config.subtitleTrackConfig.selectedSubtitleTrackIndices
                    val isAllSelected = selectedIndices.containsAll(allIndices)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Select Tracks to Keep (${selectedIndices.size} of ${detectedSubtitleTracks.size} Selected):",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextSecondary
                        )
                        Text(
                            text = if (isAllSelected) "Deselect All" else "Select All",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PurpleGradientStart,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { onSelectAllSubtitleTracks(!isAllSelected) }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))

                    // Keep All toggle row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isAllSelected) PurpleGradientStart.copy(alpha = 0.12f) else CardBackgroundElevated)
                            .border(1.dp, if (isAllSelected) PurpleGradientStart else CardBorderColor, RoundedCornerShape(10.dp))
                            .clickable { onSelectAllSubtitleTracks(!isAllSelected) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = isAllSelected,
                                onCheckedChange = { onSelectAllSubtitleTracks(it) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = PurpleGradientStart,
                                    uncheckedColor = TextSecondary,
                                    checkmarkColor = Color.White
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = "Keep All Embedded Subtitle Tracks",
                                    fontSize = 13.sp,
                                    fontWeight = if (isAllSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isAllSelected) PurpleGradientStart else TextPrimary
                                )
                                Text(
                                    text = "Preserve all ${detectedSubtitleTracks.size} subtitle streams in converted container",
                                    fontSize = 10.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    detectedSubtitleTracks.forEach { sub ->
                        val isSubSelected = config.subtitleTrackConfig.isSubtitleSelected(sub.index)
                        val subLang = config.subtitleTrackConfig.getLanguageForSubtitle(sub.index)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSubSelected) PurpleGradientStart.copy(alpha = 0.12f) else CardBackgroundElevated)
                                .border(1.dp, if (isSubSelected) PurpleGradientStart else CardBorderColor, RoundedCornerShape(10.dp))
                                .clickable { onToggleSubtitleTrack(sub.index) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(modifier = Modifier.weight(1f).padding(end = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = isSubSelected,
                                    onCheckedChange = { onToggleSubtitleTrack(sub.index) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = PurpleGradientStart,
                                        uncheckedColor = TextSecondary,
                                        checkmarkColor = Color.White
                                    )
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Column {
                                    Text(
                                        text = sub.displayTitle,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSubSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSubSelected) PurpleGradientStart else TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Format: ${sub.mimeType}",
                                        fontSize = 10.sp,
                                        color = TextSecondary
                                    )
                                }
                            }

                            // Per-subtitle Language Chip
                            val langLabel = if (subLang == AudioLanguage.DEFAULT) "Default" else "${subLang.displayName} [${subLang.code.uppercase()}]"
                            PremiumChip(
                                text = langLabel,
                                isSelected = isSubSelected,
                                onClick = { onChangeSubtitleLanguage(sub.index) },
                                leadingIcon = Icons.Default.Translate,
                                compact = true
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                } else if (detectedSubtitleTracks.size == 1) {
                    val sub = detectedSubtitleTracks[0]
                    val subLang = config.subtitleTrackConfig.getLanguageForSubtitle(sub.index)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CardBackgroundElevated)
                            .border(1.dp, CardBorderColor, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                            Text(
                                text = "Detected: ${sub.displayTitle}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Format: ${sub.mimeType}",
                                fontSize = 10.sp,
                                color = TextSecondary
                            )
                        }
                        // Language Chip
                        val langLabel = if (subLang == AudioLanguage.DEFAULT) "Default" else "${subLang.displayName} [${subLang.code.uppercase()}]"
                        PremiumActionButton(
                            text = langLabel,
                            onClick = { onChangeSubtitleLanguage(sub.index) },
                            accent = PurpleGradientStart,
                            icon = Icons.Default.Translate,
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CardBackgroundElevated)
                            .border(1.dp, CardBorderColor, RoundedCornerShape(10.dp))
                            .clickable { onChangeLangOriginal() }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Translate,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Original Subtitle Language",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val lang = config.subtitleTrackConfig.originalSubtitleLanguage
                            val label = if (lang == AudioLanguage.DEFAULT) "Default / Original" else "${lang.displayName} [${lang.code.uppercase()}]"
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PurpleGradientStart
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Divider(color = DividerColor, thickness = 0.5.dp)
        Spacer(modifier = Modifier.height(16.dp))

        // SECTION 2: External Subtitle File
        Text(
            text = "EXTERNAL SUBTITLE FILE",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = AccentCyan,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (!config.subtitleTrackConfig.hasExternalSubtitle) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, PurpleGradientStart.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .background(PurpleGradientStart.copy(alpha = 0.08f))
                    .clickable { onAddExternalSubtitle() }
                    .padding(vertical = 12.dp, horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AddCircleOutline,
                    contentDescription = null,
                    tint = PurpleGradientStart,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Add External Subtitles (.srt, .vtt, .ass)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PurpleGradientStart
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CardBackgroundElevated)
                    .border(1.dp, CardBorderColor, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Subtitles,
                            contentDescription = null,
                            tint = AccentCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = config.subtitleTrackConfig.externalSubtitleName ?: "External Subtitle File",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Attached Subtitle File",
                                fontSize = 10.sp,
                                color = AccentCyan
                            )
                        }
                    }

                    IconButton(
                        onClick = onRemoveExternalSubtitle,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Remove external subtitle",
                            tint = AccentRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(CardBackground)
                        .clickable { onChangeLangExternal() }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Subtitle Language",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val extSubLang = config.subtitleTrackConfig.externalSubtitleLanguage
                        val label = if (extSubLang == AudioLanguage.DEFAULT) "Default" else "${extSubLang.displayName} [${extSubLang.code.uppercase()}]"
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AccentCyan
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Divider(color = DividerColor, thickness = 0.5.dp)
        Spacer(modifier = Modifier.height(16.dp))

        // SECTION 3: Hardsub (Burn-in) Switch
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CardBackground)
                .border(1.dp, CardBorderColor, RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = "Burn Subtitles into Video (Hardsub)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Text(
                    text = if (config.subtitleTrackConfig.burnIntoVideo) {
                        "Permanently burned into video pixels (Displays on all screens & media players)"
                    } else {
                        "Soft subtitles (Toggleable in video player)"
                    },
                    fontSize = 11.sp,
                    color = if (config.subtitleTrackConfig.burnIntoVideo) AccentGold else TextSecondary
                )
            }
            Switch(
                checked = config.subtitleTrackConfig.burnIntoVideo,
                onCheckedChange = { onToggleBurnIn(it) },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = PurpleGradientStart,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = CardBorderColor
                )
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        GradientButton(
            text = "Done",
            onClick = onDone,
            shape = RoundedCornerShape(12.dp),
            height = 48.dp,
            gradient = PrimaryGradient
        )
        Spacer(modifier = Modifier.height(10.dp))
    }
}
