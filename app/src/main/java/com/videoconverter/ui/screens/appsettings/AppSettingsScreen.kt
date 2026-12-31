package com.videoconverter.ui.screens.appsettings

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.FindReplace
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.SurroundSound
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.ScrollState
import com.videoconverter.ads.AdMobManager
import com.videoconverter.ads.ConsentManager
import com.videoconverter.ui.components.premiumHairlineBrush
import com.videoconverter.ui.components.premiumSurfaceBrush
import com.videoconverter.ui.theme.LocalThemeIsDark
import com.videoconverter.data.model.AppSettings
import com.videoconverter.data.model.AppTheme
import com.videoconverter.data.model.AspectRatioPreset
import com.videoconverter.data.model.ForceResolutionPreset
import com.videoconverter.data.model.AspectRatioScaleMode
import com.videoconverter.data.model.AudioBitrateMode
import com.videoconverter.data.model.AudioChannelLayout
import com.videoconverter.data.model.AudioCodec
import com.videoconverter.data.model.AudioSampleRate
import com.videoconverter.data.model.FileNamingPattern
import com.videoconverter.data.model.OutputFormat
import com.videoconverter.data.model.QualityPreset
import com.videoconverter.data.model.VideoCodec
import com.videoconverter.data.model.VideoFps
import com.videoconverter.data.model.VideoPixelFormat
import com.videoconverter.data.model.VideoResolution
import com.videoconverter.data.model.X264Preset
import com.videoconverter.ui.components.GradientCard
import com.videoconverter.ui.components.PremiumActionButton
import com.videoconverter.ui.components.PremiumBadge
import com.videoconverter.ui.components.PremiumBadgeStyle
import com.videoconverter.ui.theme.BackgroundDark
import com.videoconverter.ui.theme.BlueGradientEnd
import com.videoconverter.ui.theme.CardBackground
import com.videoconverter.ui.theme.CardBackgroundElevated
import com.videoconverter.ui.theme.CardBorderColor
import com.videoconverter.ui.theme.CardGlassGradient
import com.videoconverter.ui.theme.DividerColor
import com.videoconverter.ui.theme.PurpleGradientMiddle
import com.videoconverter.ui.theme.PurpleGradientStart
import com.videoconverter.ui.theme.TextPrimary
import com.videoconverter.ui.theme.TextSecondary
import kotlinx.coroutines.launch

enum class SettingsCategory(
    val title: String,
    val subtitle: String,
    val badge: String,
    val icon: ImageVector,
    val accentColor: Color
) {
    VIDEO_DEFAULTS(
        title = "Video Defaults & Social Ratio",
        subtitle = "Format, codec, preset, pixel format, resolution, FPS & social aspect ratio",
        badge = "9 Settings",
        icon = Icons.Default.Movie,
        accentColor = Color(0xFF9C6BFF)
    ),
    AUDIO_DEFAULTS(
        title = "Audio Defaults & Surround",
        subtitle = "Audio codec, bitrate, CBR/VBR, 7.1ch surround, sample rate & loudness",
        badge = "8 Settings",
        icon = Icons.Default.Audiotrack,
        accentColor = Color(0xFF00D2FF)
    ),
    ENGINE_DECODER(
        title = "Engine, Hardware & dav1d",
        subtitle = "MediaCodec GPU, VideoLAN dav1d AV1 decoder, CPU threads & faststart",
        badge = "5 Settings",
        icon = Icons.Default.Memory,
        accentColor = Color(0xFF4CAF50)
    ),
    STORAGE_NAMING(
        title = "Storage, File Naming & Queue",
        subtitle = "Output directory, naming pattern, overwrite rule, temp cache & queue limit",
        badge = "5 Settings",
        icon = Icons.Default.Folder,
        accentColor = Color(0xFFFFB300)
    ),
    APPEARANCE_ALERTS(
        title = "Appearance, Alerts & Haptics",
        subtitle = "Studio theme, background conversion notifications & haptic feedback",
        badge = "3 Settings",
        icon = Icons.Default.ColorLens,
        accentColor = Color(0xFFFF5E9E)
    ),
    ABOUT_SPECS(
        title = "About, Codecs & Studio Specs",
        subtitle = "App version, FFmpeg specs, GPL v3.0 open-source license & features",
        badge = "Studio Info",
        icon = Icons.Default.Info,
        accentColor = Color(0xFF7C4DFF)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppSettingsScreen(
    onNavigateToFeatures: () -> Unit,
    viewModel: AppSettingsViewModel = viewModel()
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()
    var selectedCategory by remember { mutableStateOf<SettingsCategory?>(null) }
    var activeSheet by remember { mutableStateOf<String?>(null) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    if (selectedCategory != null) {
        BackHandler {
            selectedCategory = null
        }
    }

    // Hoisted above AnimatedContent so the hub keeps its scroll position when a category opens and closes
    val hubScrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .statusBarsPadding()
    ) {
        AnimatedContent(
            targetState = selectedCategory,
            label = "settings_category_transition"
        ) { currentCategory ->
            if (currentCategory == null) {
                SettingsCategoryHub(
                    settings = settings,
                    scrollState = hubScrollState,
                    onSelectCategory = { selectedCategory = it },
                    onResetDefaults = {
                        showResetConfirmDialog = true
                    }
                )
            } else {
                SettingsCategoryDetailScreen(
                    category = currentCategory,
                    settings = settings,
                    viewModel = viewModel,
                    onBack = { selectedCategory = null },
                    onOpenSheet = { activeSheet = it },
                    onNavigateToFeatures = onNavigateToFeatures
                )
            }
        }

        // Selection Modal Bottom Sheet for Category Items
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
                        "format" -> {
                            SheetHeader(
                                title = "Default Video Output Format",
                                subtitle = "Container pre-selected when opening Video Converter"
                            )
                            OutputFormat.videoFormats.forEach { format ->
                                val isSel = settings.defaultFormat == format
                                SheetOptionRow(
                                    title = format.displayName,
                                    subtitle = format.description,
                                    badge = format.badgeLabel,
                                    isSelected = isSel,
                                    onClick = {
                                        viewModel.setDefaultFormat(format)
                                        scope.launch { sheetState.hide(); activeSheet = null }
                                    }
                                )
                            }
                        }
                        "codec" -> {
                            SheetHeader(
                                title = "Default Video Codec",
                                subtitle = "Primary video encoder for new conversions"
                            )
                            VideoCodec.entries.forEach { codec ->
                                val isSel = settings.defaultCodec == codec
                                SheetOptionRow(
                                    title = codec.displayName,
                                    subtitle = "Studio video encoder (${codec.badge})",
                                    badge = codec.badge,
                                    isSelected = isSel,
                                    onClick = {
                                        viewModel.setDefaultCodec(codec)
                                        scope.launch { sheetState.hide(); activeSheet = null }
                                    }
                                )
                            }
                        }
                        "x264_preset" -> {
                            SheetHeader(
                                title = "Default Encoder Speed Preset",
                                subtitle = "Default speed vs. compression tradeoff for H.264 / H.265"
                            )
                            X264Preset.entries.forEach { preset ->
                                val isSel = settings.defaultX264Preset == preset
                                SheetOptionRow(
                                    title = preset.displayName,
                                    subtitle = preset.description,
                                    badge = preset.shortLabel,
                                    isSelected = isSel,
                                    onClick = {
                                        viewModel.setDefaultX264Preset(preset)
                                        scope.launch { sheetState.hide(); activeSheet = null }
                                    }
                                )
                            }
                        }
                        "pixel_format" -> {
                            SheetHeader(
                                title = "Default Pixel Format (Chroma & Bit Depth)",
                                subtitle = "Color subsampling & bit-depth used when re-encoding video"
                            )
                            VideoPixelFormat.entries.forEach { pixFmt ->
                                val isSel = settings.defaultPixelFormat == pixFmt
                                SheetOptionRow(
                                    title = pixFmt.displayName,
                                    subtitle = pixFmt.description,
                                    badge = "${pixFmt.bitDepth}-bit ${pixFmt.chromaSubsampling}",
                                    isSelected = isSel,
                                    onClick = {
                                        viewModel.setDefaultPixelFormat(pixFmt)
                                        scope.launch { sheetState.hide(); activeSheet = null }
                                    }
                                )
                            }
                        }
                        "resolution" -> {
                            SheetHeader(
                                title = "Default Video Resolution",
                                subtitle = "Target output resolution or keep original source dimensions"
                            )
                            VideoResolution.entries.forEach { res ->
                                val isSel = settings.defaultResolution == res
                                SheetOptionRow(
                                    title = res.label,
                                    subtitle = if (res == VideoResolution.ORIGINAL) "Preserve source width & height" else "${res.targetWidth} × ${res.targetHeight} pixels",
                                    badge = res.badge,
                                    isSelected = isSel,
                                    onClick = {
                                        viewModel.setDefaultResolution(res)
                                        scope.launch { sheetState.hide(); activeSheet = null }
                                    }
                                )
                            }
                        }
                        "fps" -> {
                            SheetHeader(
                                title = "Default Frame Rate (FPS)",
                                subtitle = "Select default frame rate or keep original source FPS"
                            )
                            VideoFps.entries.forEach { fps ->
                                val isSel = settings.defaultFps == fps
                                SheetOptionRow(
                                    title = fps.label,
                                    subtitle = fps.description,
                                    badge = if (fps.fps == 0) "Source" else "${fps.fps}fps",
                                    isSelected = isSel,
                                    onClick = {
                                        viewModel.setDefaultFps(fps)
                                        scope.launch { sheetState.hide(); activeSheet = null }
                                    }
                                )
                            }
                        }
                        "quality" -> {
                            SheetHeader(
                                title = "Default Video Quality",
                                subtitle = "Target CRF / Bitrate quality tier for video encoding"
                            )
                            QualityPreset.entries.forEach { q ->
                                val isSel = settings.defaultQuality == q
                                SheetOptionRow(
                                    title = q.label,
                                    subtitle = "Default CRF ${q.crf} • ~${q.defaultBitrateKbps / 1000} Mbps",
                                    badge = "CRF ${q.crf}",
                                    isSelected = isSel,
                                    onClick = {
                                        viewModel.setDefaultQuality(q)
                                        scope.launch { sheetState.hide(); activeSheet = null }
                                    }
                                )
                            }
                        }
                        "aspect_ratio" -> {
                            SheetHeader(
                                title = "Default Social Media Aspect Ratio & Force Resolution",
                                subtitle = "Pre-selected social platform framing & default Force Resolution (W×H)"
                            )
                            AspectRatioPreset.entries.forEach { ratio ->
                                val isSel = settings.defaultAspectRatio == ratio
                                val defForce = ForceResolutionPreset.defaultForAspectRatio(ratio, settings.defaultResolution)
                                val sub = if (ratio == AspectRatioPreset.ORIGINAL) {
                                    ratio.description
                                } else {
                                    val count = ForceResolutionPreset.forAspectRatio(ratio).size
                                    "${ratio.description} • Default Force: ${defForce.label} ($count W×H presets)"
                                }
                                SheetOptionRow(
                                    title = ratio.displayName,
                                    subtitle = sub,
                                    badge = ratio.platformBadge,
                                    isSelected = isSel,
                                    onClick = {
                                        viewModel.setDefaultAspectRatio(ratio)
                                        scope.launch { sheetState.hide(); activeSheet = null }
                                    }
                                )
                            }
                        }
                        "aspect_scale_mode" -> {
                            SheetHeader(
                                title = "Default Aspect Ratio Framing Mode",
                                subtitle = "How videos are fitted when converting to a social aspect ratio"
                            )
                            AspectRatioScaleMode.entries.forEach { mode ->
                                val isSel = settings.defaultAspectScaleMode == mode
                                SheetOptionRow(
                                    title = mode.displayName,
                                    subtitle = mode.description,
                                    badge = mode.badge,
                                    isSelected = isSel,
                                    onClick = {
                                        viewModel.setDefaultAspectScaleMode(mode)
                                        scope.launch { sheetState.hide(); activeSheet = null }
                                    }
                                )
                            }
                        }
                        "audio_format" -> {
                            SheetHeader(
                                title = "Default Audio Converter Format",
                                subtitle = "Default output format for Audio Converter & Extract Audio"
                            )
                            OutputFormat.audioFormats.forEach { format ->
                                val isSel = settings.defaultAudioFormat == format
                                SheetOptionRow(
                                    title = format.displayName,
                                    subtitle = format.description,
                                    badge = format.badgeLabel,
                                    isSelected = isSel,
                                    onClick = {
                                        viewModel.setDefaultAudioFormat(format)
                                        scope.launch { sheetState.hide(); activeSheet = null }
                                    }
                                )
                            }
                        }
                        "audio_codec" -> {
                            SheetHeader(
                                title = "Default Audio Codec",
                                subtitle = "Default audio encoder for video & audio conversions"
                            )
                            AudioCodec.entries.forEach { codec ->
                                val isSel = settings.defaultAudioCodec == codec
                                SheetOptionRow(
                                    title = codec.displayName,
                                    subtitle = "Studio audio encoder (${codec.badge})",
                                    badge = codec.badge,
                                    isSelected = isSel,
                                    onClick = {
                                        viewModel.setDefaultAudioCodec(codec)
                                        scope.launch { sheetState.hide(); activeSheet = null }
                                    }
                                )
                            }
                        }
                        "audio_bitrate" -> {
                            SheetHeader(
                                title = "Default Audio Bitrate",
                                subtitle = "Target audio bitrate for lossy encoders (AAC, MP3, Opus, AC3)"
                            )
                            val bitrates = listOf(64, 96, 128, 160, 192, 256, 320, 448, 640)
                            bitrates.forEach { kbps ->
                                val isSel = settings.defaultAudioBitrateKbps == kbps
                                val tier = when {
                                    kbps >= 448 -> "Cinema Surround"
                                    kbps >= 256 -> "Studio Hi-Fi"
                                    kbps >= 192 -> "High Quality"
                                    kbps >= 128 -> "Standard"
                                    else -> "Compact Voice"
                                }
                                SheetOptionRow(
                                    title = "$kbps kbps",
                                    subtitle = "$tier audio bitrate preset",
                                    badge = tier,
                                    isSelected = isSel,
                                    onClick = {
                                        viewModel.setDefaultAudioBitrate(kbps)
                                        scope.launch { sheetState.hide(); activeSheet = null }
                                    }
                                )
                            }
                        }
                        "audio_bitrate_mode" -> {
                            SheetHeader(
                                title = "Default Audio Bitrate Mode",
                                subtitle = "Constant Bitrate (CBR) vs Variable Bitrate (VBR)"
                            )
                            AudioBitrateMode.entries.forEach { mode ->
                                val isSel = settings.defaultAudioBitrateMode == mode
                                SheetOptionRow(
                                    title = mode.displayName,
                                    subtitle = mode.description,
                                    badge = mode.shortLabel,
                                    isSelected = isSel,
                                    onClick = {
                                        viewModel.setDefaultAudioBitrateMode(mode)
                                        scope.launch { sheetState.hide(); activeSheet = null }
                                    }
                                )
                            }
                        }
                        "audio_channels" -> {
                            SheetHeader(
                                title = "Default Audio Channels",
                                subtitle = "Default speaker channel layout up to 7.1 Surround (8ch)"
                            )
                            AudioChannelLayout.entries.forEach { layout ->
                                val isSel = settings.defaultAudioChannels == layout
                                SheetOptionRow(
                                    title = layout.displayName,
                                    subtitle = layout.description,
                                    badge = if (layout.channelCount == 0) "AUTO" else "${layout.channelCount}CH",
                                    isSelected = isSel,
                                    onClick = {
                                        viewModel.setDefaultAudioChannels(layout)
                                        scope.launch { sheetState.hide(); activeSheet = null }
                                    }
                                )
                            }
                        }
                        "audio_sample_rate" -> {
                            SheetHeader(
                                title = "Default Audio Sample Rate",
                                subtitle = "Output audio sampling frequency (Hz)"
                            )
                            AudioSampleRate.entries.forEach { rate ->
                                val isSel = settings.defaultAudioSampleRateHz == rate.hz
                                SheetOptionRow(
                                    title = rate.label,
                                    subtitle = if (rate.hz == 0) "Match source audio sample rate" else "${rate.hz} Hz sampling rate",
                                    badge = rate.badge,
                                    isSelected = isSel,
                                    onClick = {
                                        viewModel.setDefaultAudioSampleRate(rate.hz)
                                        scope.launch { sheetState.hide(); activeSheet = null }
                                    }
                                )
                            }
                        }
                        "cpu_threads" -> {
                            SheetHeader(
                                title = "FFmpeg CPU Thread Count",
                                subtitle = "Control multi-core CPU thread allocation during software encoding"
                            )
                            val threadOptions = listOf(
                                Triple(0, "Auto (Use Optimal Cores)", "Recommended"),
                                Triple(2, "2 Threads (Battery Saver)", "Low Thermal"),
                                Triple(4, "4 Threads (Balanced)", "4 Cores"),
                                Triple(6, "6 Threads (High Performance)", "6 Cores"),
                                Triple(8, "8 Threads (Maximum Speed)", "8 Cores")
                            )
                            threadOptions.forEach { (threads, label, badge) ->
                                val isSel = settings.cpuThreadCount == threads
                                SheetOptionRow(
                                    title = label,
                                    subtitle = if (threads == 0) "Automatically scales to available CPU cores" else "Allocates $threads CPU cores during encoding",
                                    badge = badge,
                                    isSelected = isSel,
                                    onClick = {
                                        viewModel.setCpuThreadCount(threads)
                                        scope.launch { sheetState.hide(); activeSheet = null }
                                    }
                                )
                            }
                        }
                        "output_folder" -> {
                            SheetHeader(
                                title = "Select Output Storage Directory",
                                subtitle = "Where converted videos and audio files are saved"
                            )
                            val folders = listOf(
                                Triple("/storage/emulated/0/Movies/VideoConverter", "Movies / VideoConverter", "Default"),
                                Triple("/storage/emulated/0/DCIM/VideoConverter", "DCIM / VideoConverter", "Gallery"),
                                Triple("/storage/emulated/0/Download/VideoConverter", "Download / VideoConverter", "Downloads"),
                                Triple("/storage/emulated/0/Music/VideoConverter", "Music / VideoConverter", "Audio")
                            )
                            folders.forEach { (path, title, badge) ->
                                val isSel = settings.outputFolder == path
                                SheetOptionRow(
                                    title = title,
                                    subtitle = path,
                                    badge = badge,
                                    isSelected = isSel,
                                    onClick = {
                                        viewModel.setOutputFolder(path)
                                        scope.launch { sheetState.hide(); activeSheet = null }
                                    }
                                )
                            }
                        }
                        "file_naming" -> {
                            SheetHeader(
                                title = "Output File Naming Pattern",
                                subtitle = "Automatic naming template for converted media files"
                            )
                            FileNamingPattern.entries.forEach { pattern ->
                                val isSel = settings.fileNamingPattern == pattern
                                SheetOptionRow(
                                    title = pattern.displayName,
                                    subtitle = "${pattern.description} (e.g. ${pattern.exampleName})",
                                    badge = pattern.exampleName,
                                    isSelected = isSel,
                                    onClick = {
                                        viewModel.setFileNamingPattern(pattern)
                                        scope.launch { sheetState.hide(); activeSheet = null }
                                    }
                                )
                            }
                        }
                        "concurrent_tasks" -> {
                            SheetHeader(
                                title = "Max Concurrent Queue Tasks",
                                subtitle = "Number of batch files processed simultaneously"
                            )
                            val queueOptions = listOf(
                                Triple(1, "1 File at a Time (Sequential)", "Stable"),
                                Triple(2, "2 Files in Parallel", "Fast Batch"),
                                Triple(3, "3 Files in Parallel", "Max Throughput")
                            )
                            queueOptions.forEach { (count, title, badge) ->
                                val isSel = settings.maxConcurrentTasks == count
                                SheetOptionRow(
                                    title = title,
                                    subtitle = "Process up to $count conversion tasks concurrently",
                                    badge = badge,
                                    isSelected = isSel,
                                    onClick = {
                                        viewModel.setMaxConcurrentTasks(count)
                                        scope.launch { sheetState.hide(); activeSheet = null }
                                    }
                                )
                            }
                        }
                        "theme" -> {
                            SheetHeader(
                                title = "Select Studio Theme",
                                subtitle = "Customize application color appearance"
                            )
                            AppTheme.entries.forEach { theme ->
                                val isSel = settings.theme == theme
                                SheetOptionRow(
                                    title = theme.displayName,
                                    subtitle = theme.description,
                                    badge = theme.name,
                                    isSelected = isSel,
                                    onClick = {
                                        viewModel.setTheme(theme)
                                        scope.launch { sheetState.hide(); activeSheet = null }
                                    }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }

        if (showResetConfirmDialog) {
            AlertDialog(
                onDismissRequest = { showResetConfirmDialog = false },
                containerColor = CardBackgroundElevated,
                shape = RoundedCornerShape(22.dp),
                icon = {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFF6B6B).copy(alpha = 0.16f))
                            .border(1.dp, Color(0xFFFF6B6B).copy(alpha = 0.45f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.RestartAlt,
                            contentDescription = "Reset Studio Settings",
                            tint = Color(0xFFFF6B6B),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                title = {
                    Text(
                        text = "Reset All Studio Settings?",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                text = {
                    Text(
                        text = "Are you sure you want to restore all default video, audio, social aspect ratio, hardware acceleration, and storage settings back to factory defaults?",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.resetAllToDefaults()
                            showResetConfirmDialog = false
                            Toast.makeText(
                                context,
                                "All settings restored to Studio defaults",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFF5252),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("confirm_reset_app_settings_button")
                    ) {
                        Text(
                            text = "Yes, Reset All",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                },
                dismissButton = {
                    PremiumActionButton(
                        text = "Cancel",
                        onClick = { showResetConfirmDialog = false },
                        modifier = Modifier.testTag("cancel_reset_app_settings_button")
                    )
                }
            )
        }
    }
}

@Composable
private fun SettingsCategoryHub(
    settings: AppSettings,
    scrollState: ScrollState,
    onSelectCategory: (SettingsCategory) -> Unit,
    onResetDefaults: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f).padding(end = 10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PurpleGradientStart.copy(alpha = 0.16f))
                        .border(1.dp, PurpleGradientStart.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = null,
                        tint = PurpleGradientStart,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Studio Settings",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Select a category to configure defaults",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Reset Defaults Pill Button
            PremiumActionButton(
                text = "Reset",
                icon = Icons.Default.RestartAlt,
                onClick = onResetDefaults,
                modifier = Modifier.testTag("reset_settings_button"),
                contentDescription = "Reset Defaults"
            )
        }

        // Active Profile Summary Banner
        GradientCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            shape = RoundedCornerShape(20.dp),
            backgroundBrush = CardGlassGradient,
            border = BorderStroke(
                1.dp,
                Brush.horizontalGradient(listOf(PurpleGradientStart.copy(alpha = 0.55f), BlueGradientEnd.copy(alpha = 0.4f)))
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "Active Default Studio Profile",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Applied automatically to new conversions",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    PremiumBadge(
                        text = "Studio Default",
                        accent = PurpleGradientStart,
                        compact = true
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryChip(
                        label = "${settings.defaultFormat.displayName} • ${settings.defaultCodec.name}",
                        modifier = Modifier.weight(1f)
                    )
                    SummaryChip(
                        label = if (settings.defaultAspectRatio == AspectRatioPreset.ORIGINAL) {
                            settings.defaultResolution.badge.ifBlank { "Orig Res" }
                        } else {
                            settings.defaultAspectRatio.shortLabel
                        },
                        modifier = Modifier.weight(1f)
                    )
                    SummaryChip(
                        label = "${settings.defaultAudioCodec.name} • ${
                            if (settings.defaultAudioChannels == AudioChannelLayout.ORIGINAL) "Auto Ch"
                            else "${settings.defaultAudioChannels.channelCount}ch"
                        }",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "SETTINGS CATEGORIES",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary,
            letterSpacing = 0.8.sp,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
        )

        // Category Cards List
        SettingsCategory.entries.forEach { category ->
            val activeSummary = when (category) {
                SettingsCategory.VIDEO_DEFAULTS ->
                    "${settings.defaultFormat.displayName} • ${settings.defaultCodec.name} • ${settings.defaultX264Preset.shortLabel} • ${settings.defaultAspectRatio.shortLabel}"
                SettingsCategory.AUDIO_DEFAULTS ->
                    "${settings.defaultAudioCodec.name} (${settings.defaultAudioBitrateKbps}k ${settings.defaultAudioBitrateMode.shortLabel}) • ${settings.defaultAudioChannels.shortLabel}"
                SettingsCategory.ENGINE_DECODER ->
                    "dav1d: ${if (settings.enableDav1dDecoder) "ON" else "OFF"} • HW Accel: ${if (settings.enableHardwareAcceleration) "ON" else "OFF"} • Threads: ${if (settings.cpuThreadCount == 0) "Auto" else settings.cpuThreadCount}"
                SettingsCategory.STORAGE_NAMING ->
                    "${settings.fileNamingPattern.displayName} • Queue: ${settings.maxConcurrentTasks}x"
                SettingsCategory.APPEARANCE_ALERTS ->
                    "${settings.theme.displayName} • Alerts: ${if (settings.showNotifications) "ON" else "OFF"}"
                SettingsCategory.ABOUT_SPECS ->
                    "${settings.appVersion} • ${settings.ffmpegVersion}"
            }

            CategoryNavigationCard(
                category = category,
                activeSummary = activeSummary,
                onClick = { onSelectCategory(category) }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun SummaryChip(label: String, modifier: Modifier = Modifier) {
    PremiumBadge(
        text = label,
        modifier = modifier,
        style = PremiumBadgeStyle.Neutral
    )
}

@Composable
private fun CategoryNavigationCard(
    category: SettingsCategory,
    activeSummary: String,
    onClick: () -> Unit
) {
    GradientCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable(onClick = onClick)
            .testTag("settings_category_${category.name.lowercase()}"),
        shape = RoundedCornerShape(20.dp),
        backgroundBrush = CardGlassGradient,
        border = BorderStroke(1.dp, CardBorderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(category.accentColor.copy(alpha = 0.16f))
                        .border(1.dp, category.accentColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = null,
                        tint = category.accentColor,
                        modifier = Modifier.size(23.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = category.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = category.subtitle,
                        fontSize = 11.sp,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = activeSummary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = category.accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                PremiumBadge(
                    text = category.badge,
                    accent = category.accentColor
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(premiumSurfaceBrush(LocalThemeIsDark.current))
                        .border(1.dp, premiumHairlineBrush(LocalThemeIsDark.current), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Open ${category.title}",
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsCategoryDetailScreen(
    category: SettingsCategory,
    settings: AppSettings,
    viewModel: AppSettingsViewModel,
    onBack: () -> Unit,
    onOpenSheet: (String) -> Unit,
    onNavigateToFeatures: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Sub-Screen Top Navigation Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 16.dp, top = 6.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("settings_category_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to Categories",
                    tint = TextPrimary
                )
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(category.accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = category.icon,
                    contentDescription = null,
                    tint = category.accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = category.subtitle,
                    fontSize = 11.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        when (category) {
            SettingsCategory.VIDEO_DEFAULTS -> {
                SettingsSectionHeader(title = "Container & Video Encoder Defaults")
                GradientCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    backgroundBrush = CardGlassGradient
                ) {
                    Column {
                        SettingsRowItem(
                            icon = Icons.Default.VideoFile,
                            title = "Default Output Format",
                            subtitle = "Container format for new video conversions",
                            value = settings.defaultFormat.displayName,
                            onClick = { onOpenSheet("format") }
                        )
                        Divider(color = DividerColor, thickness = 0.5.dp)
                        SettingsRowItem(
                            icon = Icons.Default.Movie,
                            title = "Default Video Codec",
                            subtitle = "H.264, H.265, AV1 (dav1d/AOM), VP9, VP8 or Copy",
                            value = settings.defaultCodec.name,
                            onClick = { onOpenSheet("codec") }
                        )
                        Divider(color = DividerColor, thickness = 0.5.dp)
                        SettingsRowItem(
                            icon = Icons.Default.Tune,
                            title = "Default Encoder Speed Preset",
                            subtitle = "Speed vs. compression efficiency preset",
                            value = settings.defaultX264Preset.shortLabel,
                            onClick = { onOpenSheet("x264_preset") }
                        )
                        Divider(color = DividerColor, thickness = 0.5.dp)
                        SettingsRowItem(
                            icon = Icons.Default.Palette,
                            title = "Default Pixel Format",
                            subtitle = "Chroma subsampling & bit-depth (8-bit / 10-bit)",
                            value = settings.defaultPixelFormat.shortLabel,
                            onClick = { onOpenSheet("pixel_format") }
                        )
                        Divider(color = DividerColor, thickness = 0.5.dp)
                        SettingsRowItem(
                            icon = Icons.Default.HighQuality,
                            title = "Default Quality Tier",
                            subtitle = "Target bitrate & CRF quality preset",
                            value = settings.defaultQuality.label,
                            onClick = { onOpenSheet("quality") }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                SettingsSectionHeader(title = "Resolution, Frame Rate & Social Aspect Ratio")
                GradientCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    backgroundBrush = CardGlassGradient
                ) {
                    Column {
                        SettingsRowItem(
                            icon = Icons.Default.Tv,
                            title = "Default Resolution",
                            subtitle = "Output video resolution up to 4K UHD",
                            value = settings.defaultResolution.label,
                            onClick = { onOpenSheet("resolution") }
                        )
                        Divider(color = DividerColor, thickness = 0.5.dp)
                        SettingsRowItem(
                            icon = Icons.Default.Speed,
                            title = "Default Frame Rate (FPS)",
                            subtitle = "Output frame rate or preserve source FPS",
                            value = settings.defaultFps.label,
                            onClick = { onOpenSheet("fps") }
                        )
                        Divider(color = DividerColor, thickness = 0.5.dp)
                        SettingsRowItem(
                            icon = Icons.Default.AspectRatio,
                            title = "Default Social Media Aspect Ratio",
                            subtitle = "9:16 Shorts/Reels, 16:9 YouTube, 1:1, 4:5, 21:9",
                            value = settings.defaultAspectRatio.shortLabel,
                            onClick = { onOpenSheet("aspect_ratio") }
                        )

                    }
                }
            }

            SettingsCategory.AUDIO_DEFAULTS -> {
                SettingsSectionHeader(title = "Audio Encoder & Bitrate Defaults")
                GradientCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    backgroundBrush = CardGlassGradient
                ) {
                    Column {
                        SettingsRowItem(
                            icon = Icons.Default.MusicNote,
                            title = "Default Audio Converter Format",
                            subtitle = "Default container for Audio Converter & Extract Audio",
                            value = settings.defaultAudioFormat.displayName,
                            onClick = { onOpenSheet("audio_format") }
                        )
                        Divider(color = DividerColor, thickness = 0.5.dp)
                        SettingsRowItem(
                            icon = Icons.Default.Audiotrack,
                            title = "Default Audio Codec",
                            subtitle = "AAC, MP3, Opus, FLAC, PCM WAV, AC-3, E-AC-3, ALAC",
                            value = settings.defaultAudioCodec.name,
                            onClick = { onOpenSheet("audio_codec") }
                        )
                        Divider(color = DividerColor, thickness = 0.5.dp)
                        SettingsRowItem(
                            icon = Icons.Default.HighQuality,
                            title = "Default Audio Bitrate",
                            subtitle = "Default bitrate for lossy audio streams",
                            value = "${settings.defaultAudioBitrateKbps} kbps",
                            onClick = { onOpenSheet("audio_bitrate") }
                        )
                        Divider(color = DividerColor, thickness = 0.5.dp)
                        SettingsRowItem(
                            icon = Icons.Default.GraphicEq,
                            title = "Default Bitrate Mode",
                            subtitle = "Constant Bitrate (CBR) or Variable Bitrate (VBR)",
                            value = settings.defaultAudioBitrateMode.shortLabel,
                            onClick = { onOpenSheet("audio_bitrate_mode") }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                SettingsSectionHeader(title = "Surround Channels, Sample Rate & DSP")
                GradientCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    backgroundBrush = CardGlassGradient
                ) {
                    Column {
                        SettingsRowItem(
                            icon = Icons.Default.SurroundSound,
                            title = "Default Audio Channels",
                            subtitle = "Mono, Stereo, 2.1, Quad, 5.1, 6.1 or 7.1 Surround",
                            value = settings.defaultAudioChannels.shortLabel,
                            onClick = { onOpenSheet("audio_channels") }
                        )
                        Divider(color = DividerColor, thickness = 0.5.dp)
                        val sampleRateLabel = AudioSampleRate.entries.firstOrNull {
                            it.hz == settings.defaultAudioSampleRateHz
                        }?.label ?: "Original"
                        SettingsRowItem(
                            icon = Icons.Default.Equalizer,
                            title = "Default Audio Sample Rate",
                            subtitle = "8 kHz voice up to 192 kHz Ultra Hi-Res studio",
                            value = sampleRateLabel,
                            onClick = { onOpenSheet("audio_sample_rate") }
                        )
                        Divider(color = DividerColor, thickness = 0.5.dp)
                        SettingsSwitchItem(
                            icon = Icons.Default.GraphicEq,
                            title = "EBU R128 Loudness Normalization",
                            subtitle = "Normalize audio loudness (-16 LUFS broadcast standard) by default",
                            checked = settings.defaultNormalizeAudio,
                            onCheckedChange = { viewModel.setDefaultNormalizeAudio(it) }
                        )
                        Divider(color = DividerColor, thickness = 0.5.dp)
                        SettingsSwitchItem(
                            icon = Icons.Default.MusicNote,
                            title = "Keep Original Audio Tracks",
                            subtitle = "Include all source audio tracks by default in video conversions",
                            checked = settings.keepOriginalAudio,
                            onCheckedChange = { viewModel.setKeepOriginalAudio(it) }
                        )
                    }
                }
            }

            SettingsCategory.ENGINE_DECODER -> {
                SettingsSectionHeader(title = "Decoder & Hardware Acceleration")
                GradientCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    backgroundBrush = CardGlassGradient
                ) {
                    Column {
                        SettingsSwitchItem(
                            icon = Icons.Default.Bolt,
                            title = "VideoLAN dav1d AV1 Decoder",
                            subtitle = "Use ultra-fast multi-threaded VideoLAN dav1d decoder for AV1 inputs",
                            checked = settings.enableDav1dDecoder,
                            onCheckedChange = { viewModel.setEnableDav1dDecoder(it) }
                        )
                        Divider(color = DividerColor, thickness = 0.5.dp)
                        SettingsSwitchItem(
                            icon = Icons.Default.Memory,
                            title = "MediaCodec Hardware Acceleration",
                            subtitle = "Use Android GPU hardware encoder for H.264 / HEVC / AV1 when supported",
                            checked = settings.enableHardwareAcceleration,
                            onCheckedChange = { viewModel.setHwAcceleration(it) }
                        )
                        Divider(color = DividerColor, thickness = 0.5.dp)
                        SettingsRowItem(
                            icon = Icons.Default.Speed,
                            title = "CPU Encoding Threads",
                            subtitle = "Number of CPU threads allocated to software video encoders",
                            value = if (settings.cpuThreadCount == 0) "Auto (All Cores)" else "${settings.cpuThreadCount} Threads",
                            onClick = { onOpenSheet("cpu_threads") }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                SettingsSectionHeader(title = "Container & Stream Optimization")
                GradientCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    backgroundBrush = CardGlassGradient
                ) {
                    Column {
                        SettingsSwitchItem(
                            icon = Icons.Default.Bolt,
                            title = "MP4 / MOV Web Faststart",
                            subtitle = "Optimizes MP4 & MOV files for instant web and social media streaming",
                            checked = settings.enableFaststart,
                            onCheckedChange = { viewModel.setEnableFaststart(it) }
                        )
                        Divider(color = DividerColor, thickness = 0.5.dp)
                        SettingsSwitchItem(
                            icon = Icons.Default.Description,
                            title = "Preserve Source Metadata Tags",
                            subtitle = "Retain title, artist, creation date & camera tags from source file",
                            checked = settings.preserveMetadata,
                            onCheckedChange = { viewModel.setPreserveMetadata(it) }
                        )
                    }
                }
            }

            SettingsCategory.STORAGE_NAMING -> {
                SettingsSectionHeader(title = "Output Location & File Naming")
                GradientCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    backgroundBrush = CardGlassGradient
                ) {
                    Column {
                        SettingsRowItem(
                            icon = Icons.Default.Folder,
                            title = "Output Folder",
                            subtitle = settings.outputFolder,
                            value = "Change",
                            onClick = { onOpenSheet("output_folder") }
                        )
                        Divider(color = DividerColor, thickness = 0.5.dp)
                        SettingsRowItem(
                            icon = Icons.Default.DriveFileRenameOutline,
                            title = "Output File Naming Pattern",
                            subtitle = "Example: ${settings.fileNamingPattern.exampleName}",
                            value = settings.fileNamingPattern.displayName,
                            onClick = { onOpenSheet("file_naming") }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                SettingsSectionHeader(title = "Queue & Cache Management")
                GradientCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    backgroundBrush = CardGlassGradient
                ) {
                    Column {
                        SettingsRowItem(
                            icon = Icons.Default.Layers,
                            title = "Max Concurrent Queue Tasks",
                            subtitle = "Simultaneous batch conversions allowed",
                            value = "${settings.maxConcurrentTasks} Task${if (settings.maxConcurrentTasks > 1) "s" else ""}",
                            onClick = { onOpenSheet("concurrent_tasks") }
                        )
                        Divider(color = DividerColor, thickness = 0.5.dp)
                        SettingsSwitchItem(
                            icon = Icons.Default.FindReplace,
                            title = "Overwrite Existing Output Files",
                            subtitle = "Replace target file if an identical output filename already exists",
                            checked = settings.overwriteExistingFiles,
                            onCheckedChange = { viewModel.setOverwriteExistingFiles(it) }
                        )
                        Divider(color = DividerColor, thickness = 0.5.dp)
                        SettingsSwitchItem(
                            icon = Icons.Default.Delete,
                            title = "Auto-Delete Temporary Cache Files",
                            subtitle = "Automatically clean up intermediate FFmpeg cache after conversion",
                            checked = settings.autoDeleteTempFiles,
                            onCheckedChange = { viewModel.setAutoDeleteTemp(it) }
                        )
                    }
                }
            }

            SettingsCategory.APPEARANCE_ALERTS -> {
                SettingsSectionHeader(title = "Theme, Notifications & Haptics")
                GradientCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    backgroundBrush = CardGlassGradient
                ) {
                    Column {
                        SettingsRowItem(
                            icon = Icons.Default.ColorLens,
                            title = "App Theme",
                            subtitle = settings.theme.description,
                            value = settings.theme.displayName,
                            onClick = { onOpenSheet("theme") }
                        )
                        Divider(color = DividerColor, thickness = 0.5.dp)
                        SettingsSwitchItem(
                            icon = Icons.Default.Notifications,
                            title = "Conversion Progress Notifications",
                            subtitle = "Show real-time progress & completion alerts in system notification bar",
                            checked = settings.showNotifications,
                            onCheckedChange = { viewModel.setShowNotifications(it) }
                        )
                        Divider(color = DividerColor, thickness = 0.5.dp)
                        SettingsSwitchItem(
                            icon = Icons.Default.Vibration,
                            title = "Haptic Vibration Feedback",
                            subtitle = "Subtle tactile vibration when conversions finish or controls snap",
                            checked = settings.enableVibrationFeedback,
                            onCheckedChange = { viewModel.setEnableVibration(it) }
                        )
                    }
                }
            }

            SettingsCategory.ABOUT_SPECS -> {
                val detailContext = LocalContext.current
                val uriHandler = LocalUriHandler.current
                val sourceCodeUrl = "https://github.com/MrPiku6/video-converter-android"
                val privacyPolicyUrl = "https://piku-dev.pages.dev/VideoConverter"
                val consentManager = remember(detailContext) { ConsentManager.getInstance(detailContext) }
                val isPrivacyOptionsRequired by consentManager.isPrivacyOptionsRequired.collectAsState()

                SettingsSectionHeader(title = "Application & FFmpeg Engine Info")
                GradientCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    backgroundBrush = CardGlassGradient
                ) {
                    Column {
                        SettingsRowItem(
                            icon = Icons.Default.Info,
                            title = "App Version",
                            subtitle = "Pro Video & Audio Studio",
                            value = settings.appVersion,
                            showChevron = false,
                            onClick = {}
                        )
                        Divider(color = DividerColor, thickness = 0.5.dp)
                        SettingsRowItem(
                            icon = Icons.Default.Code,
                            title = "FFmpeg & AV1 Engine",
                            subtitle = "VideoLAN dav1d, H.264, HEVC, VP9, AV1 & Opus studio codecs",
                            value = settings.ffmpegVersion,
                            showChevron = false,
                            onClick = {}
                        )
                        Divider(color = DividerColor, thickness = 0.5.dp)
                        SettingsRowItem(
                            icon = Icons.Default.Stars,
                            title = "Studio Features Overview",
                            subtitle = "Browse all supported video, audio, surround & social creator features",
                            value = "View All",
                            onClick = onNavigateToFeatures
                        )
                        Divider(color = DividerColor, thickness = 0.5.dp)
                        SettingsRowItem(
                            icon = Icons.Default.Description,
                            title = "Privacy Policy",
                            subtitle = "Read how data, media & ads are handled",
                            value = "Open",
                            onClick = {
                                runCatching {
                                    uriHandler.openUri(privacyPolicyUrl)
                                }.onFailure {
                                    Toast.makeText(
                                        detailContext,
                                        "Unable to open browser",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        )
                        if (isPrivacyOptionsRequired) {
                            Divider(color = DividerColor, thickness = 0.5.dp)
                            SettingsRowItem(
                                icon = Icons.Default.PrivacyTip,
                                title = "Ad Privacy Choices",
                                subtitle = "Manage your GDPR & personalized ad consent preferences",
                                value = "Manage",
                                onClick = {
                                    val activity = detailContext.findActivity()
                                    if (activity != null) {
                                        consentManager.showPrivacyOptionsForm(activity) { formError ->
                                            if (formError != null) {
                                                Toast.makeText(
                                                    detailContext,
                                                    "Unable to open privacy options right now.",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            } else if (consentManager.canRequestAds) {
                                                AdMobManager.init(activity.applicationContext)
                                            } else {
                                                AdMobManager.clearCachedAds()
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                SettingsSectionHeader(title = "Open Source & License")
                GradientCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    backgroundBrush = CardGlassGradient
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    PurpleGradientStart.copy(alpha = 0.22f),
                                                    BlueGradientEnd.copy(alpha = 0.16f)
                                                )
                                            )
                                        )
                                        .border(
                                            1.dp,
                                            BlueGradientEnd.copy(alpha = 0.4f),
                                            RoundedCornerShape(11.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Description,
                                        contentDescription = null,
                                        tint = BlueGradientEnd,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Open Source License",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "GNU General Public License v3.0",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                            PremiumBadge(
                                text = "GPL v3.0",
                                accent = BlueGradientEnd
                            )
                        }

                        Text(
                            text = "Powered by FFmpeg & FFmpegKit. This app is open-source software — complete source code is publicly available on GitHub.",
                            fontSize = 12.5.sp,
                            color = TextSecondary,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
                        )

                        Divider(color = DividerColor, thickness = 0.5.dp)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    runCatching {
                                        uriHandler.openUri(sourceCodeUrl)
                                    }.onFailure {
                                        Toast.makeText(
                                            detailContext,
                                            "Unable to open browser",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Code,
                                    contentDescription = null,
                                    tint = BlueGradientEnd,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "View Source Code on GitHub",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = BlueGradientEnd,
                                    textDecoration = TextDecoration.Underline
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = "Open GitHub Repository",
                                tint = BlueGradientEnd,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(36.dp))
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
private fun SheetHeader(title: String, subtitle: String) {
    Text(
        text = title,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
        text = subtitle,
        fontSize = 12.sp,
        color = TextSecondary
    )
    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
private fun SheetOptionRow(
    title: String,
    subtitle: String,
    badge: String = "",
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) CardBackground else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp, horizontal = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    color = if (isSelected) PurpleGradientStart else TextPrimary,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (badge.isNotBlank()) {
                    Spacer(modifier = Modifier.width(6.dp))
                    PremiumBadge(
                        text = badge,
                        accent = PurpleGradientStart,
                        compact = true
                    )
                }
            }
            if (subtitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (isSelected) {
            Text(
                text = "✓",
                color = PurpleGradientStart,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextSecondary,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
    )
}

@Composable
private fun SettingsRowItem(
    icon: ImageVector,
    title: String,
    value: String? = null,
    subtitle: String? = null,
    showChevron: Boolean = true,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PurpleGradientMiddle,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (!value.isNullOrBlank() || showChevron) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                if (!value.isNullOrBlank()) {
                    PremiumBadge(
                        text = value,
                        accent = PurpleGradientStart,
                        compact = false
                    )
                }
                if (showChevron) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PurpleGradientMiddle,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = PurpleGradientStart
            )
        )
    }
}
