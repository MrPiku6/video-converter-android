package com.videoconverter.ui.screens.audioconverter

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SettingsInputComponent
import androidx.compose.material.icons.filled.SpeakerGroup
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.videoconverter.ads.ProFeature
import com.videoconverter.ads.ProFeatureManager
import com.videoconverter.ui.components.PremiumBadgeStyle
import com.videoconverter.ui.components.WatchRewardedAdDialog
import com.videoconverter.data.model.AudioBitDepth
import com.videoconverter.data.model.AudioBitrateMode
import com.videoconverter.data.model.AudioChannelLayout
import com.videoconverter.data.model.AudioCodec
import com.videoconverter.data.model.AudioSampleRate
import com.videoconverter.data.model.OutputFormat
import com.videoconverter.data.model.VideoItem
import com.videoconverter.ui.components.GradientButton
import com.videoconverter.ui.components.GradientCard
import com.videoconverter.ui.components.PremiumBadge
import com.videoconverter.ui.components.PremiumChip
import com.videoconverter.ui.components.PremiumFormatTile
import com.videoconverter.ui.components.PremiumIconButton
import com.videoconverter.ui.components.TrimTimeFields
import com.videoconverter.ui.theme.AccentCyan
import com.videoconverter.ui.theme.AccentGold
import com.videoconverter.ui.theme.AccentGreen
import com.videoconverter.ui.theme.AudioGradient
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
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AudioConverterScreen(
    sourceItem: VideoItem,
    onBack: () -> Unit,
    onStartConversion: () -> Unit,
    viewModel: AudioConverterViewModel = viewModel()
) {
    val config by viewModel.config.collectAsState()
    val currentSource by viewModel.sourceItem.collectAsState()
    val displayItem = currentSource ?: sourceItem
    val unlockedFeatures by ProFeatureManager.unlockedFeatures.collectAsState()
    var pendingUnlockFeature by remember { mutableStateOf<ProFeature?>(null) }
    var pendingUnlockAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var pendingConvertFeatures by remember { mutableStateOf<List<ProFeature>?>(null) }
    val requestProUnlock: (ProFeature, () -> Unit) -> Unit = { feature, action ->
        pendingUnlockFeature = feature
        pendingUnlockAction = action
    }

    LaunchedEffect(sourceItem) {
        viewModel.init(sourceItem)
    }

    val artworkPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.updateMetadata { it.copy(artworkUri = uri.toString()) }
        }
    }

    val supportedCodecs = remember(config.format) {
        AudioCodec.supportedCodecsForFormat(config.format, includeCopy = true)
    }
    val supportedBitDepths = remember(config.format, config.audioCodec) {
        AudioBitDepth.supportedFor(config.format, config.audioCodec)
    }
    val supportedChannelLayouts = remember(config.format, config.audioCodec) {
        AudioChannelLayout.supportedFor(config.format, config.audioCodec)
    }
    val supportedSampleRates = remember(config.format, config.audioCodec) {
        AudioSampleRate.supportedFor(config.format, config.audioCodec)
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
            // Top Studio Header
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
                        text = "Studio Audio Converter",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Up to 7.1 Surround • Hi-Res Bit Depth • Full Tagging",
                        fontSize = 11.sp,
                        color = AccentCyan
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Source Media Card
                item {
                    GradientCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        backgroundBrush = CardGlassGradient
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(AudioGradient)
                                    .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.GraphicEq,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = displayItem.displayName,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StudioMiniBadge(
                                        text = TimeUtils.formatDuration(displayItem.durationMs),
                                        color = AccentCyan
                                    )
                                    StudioMiniBadge(
                                        text = FileUtils.formatFileSize(displayItem.sizeBytes),
                                        color = PurpleGradientStart
                                    )
                                    StudioMiniBadge(
                                        text = displayItem.displayName.substringAfterLast('.', "AUDIO").uppercase(),
                                        color = AccentGreen
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Output Audio Format (Premium Format Cards)
                item {
                    StudioSectionCard(
                        title = "1. Output Audio Format",
                        subtitle = "Choose target container (filters supported codecs & channels)",
                        icon = Icons.Default.Audiotrack
                    ) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(OutputFormat.audioFormats) { format ->
                                val isSelected = config.format == format
                                PremiumFormatTile(
                                    format = format,
                                    isSelected = isSelected,
                                    onClick = { viewModel.selectFormat(format) }
                                )
                            }
                        }
                    }
                }

                // 3. Supported Audio Codec (Filtered by selected format)
                item {
                    StudioSectionCard(
                        title = "2. Audio Codec (${supportedCodecs.size} Supported)",
                        subtitle = "Only encoders compatible with .${config.format.extension} are shown",
                        icon = Icons.Default.Memory
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            supportedCodecs.forEach { codec ->
                                val isSelected = config.audioCodec == codec
                                val proFeature = ProFeature.forAudioCodec(codec)
                                val isUnlocked = proFeature == null || unlockedFeatures.contains(proFeature)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (isSelected) PurpleGradientStart.copy(alpha = 0.16f)
                                            else CardBackground
                                        )
                                        .border(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) PurpleGradientStart else CardBorderColor,
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .clickable {
                                            if (proFeature != null && !isUnlocked) {
                                                requestProUnlock(proFeature) { viewModel.selectCodec(codec) }
                                            } else {
                                                viewModel.selectCodec(codec)
                                            }
                                        }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = codec.displayName,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) Color.White else TextPrimary
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            if (proFeature != null) {
                                                StudioMiniBadge(
                                                    text = if (isUnlocked) "UNLOCKED" else "PRO • AD",
                                                    color = if (isUnlocked) AccentGreen else PurpleGradientStart
                                                )
                                            } else {
                                                StudioMiniBadge(
                                                    text = codec.badge,
                                                    color = if (codec.isLossless) AccentGreen else AccentCyan
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "Encoder: ${codec.ffmpegName} • Max ${codec.maxChannels}ch",
                                            fontSize = 11.sp,
                                            color = TextSecondary
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) PurpleGradientStart else Color.Transparent)
                                            .border(1.5.dp, if (isSelected) PurpleGradientStart else CardBorderColor, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Text("✓", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Bitrate Mode (CBR / VBR), Quality/Bitrate & Bit Depth
                if (config.audioCodec != AudioCodec.COPY) {
                    item {
                        StudioSectionCard(
                            title = "3. Quality, Bitrate (CBR / VBR) & Bit Depth",
                            subtitle = if (config.audioCodec.isLossless) {
                                "Lossless master encoding with selectable bit depth precision"
                            } else {
                                "Configure Constant (CBR) or Variable (VBR) bitrate encoding"
                            },
                            icon = Icons.Default.HighQuality
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                // CBR vs VBR Selector (for lossy codecs)
                                if (!config.audioCodec.isLossless) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(CardBackground)
                                            .border(1.dp, CardBorderColor, RoundedCornerShape(14.dp))
                                            .padding(4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        AudioBitrateMode.entries.forEach { modeItem ->
                                            val isModeEnabled = modeItem == AudioBitrateMode.CBR || config.audioCodec.supportsVbr
                                            val isSelected = config.audioBitrateMode == modeItem
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(11.dp))
                                                    .background(
                                                        if (isSelected) PrimaryGradient
                                                        else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                                                    )
                                                    .clickable(enabled = isModeEnabled) {
                                                        viewModel.updateBitrateMode(modeItem)
                                                    }
                                                    .padding(vertical = 10.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = if (isModeEnabled) modeItem.displayName else "VBR (N/A for ${config.audioCodec.name})",
                                                    fontSize = 12.sp,
                                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                                    color = when {
                                                        isSelected -> Color.White
                                                        isModeEnabled -> TextPrimary
                                                        else -> TextSecondary.copy(alpha = 0.45f)
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    if (config.audioBitrateMode == AudioBitrateMode.CBR) {
                                        // Premium Custom Bitrate Box with Stepper & Presets
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(CardBackground)
                                                .border(1.dp, CardBorderColor, RoundedCornerShape(16.dp))
                                                .padding(14.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                                    Text(
                                                        text = "Target CBR Bitrate",
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = TextPrimary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "32 kbps – 640 kbps studio range",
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
                                                    StepperIconButton(
                                                        icon = Icons.Default.Remove,
                                                        onClick = { viewModel.updateBitrateKbps((config.audioBitrateKbps - 16).coerceAtLeast(32)) }
                                                    )
                                                    PremiumBadge(
                                                        text = "${config.audioBitrateKbps} kbps",
                                                        style = PremiumBadgeStyle.Glass,
                                                        compact = false
                                                    )
                                                    StepperIconButton(
                                                        icon = Icons.Default.Add,
                                                        onClick = { viewModel.updateBitrateKbps((config.audioBitrateKbps + 16).coerceAtMost(640)) }
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))

                                            Slider(
                                                value = config.audioBitrateKbps.toFloat().coerceIn(32f, 640f),
                                                onValueChange = { raw ->
                                                    val snapped = ((raw.toInt() / 16) * 16).coerceIn(32, 640)
                                                    viewModel.updateBitrateKbps(snapped)
                                                },
                                                valueRange = 32f..640f,
                                                colors = SliderDefaults.colors(
                                                    thumbColor = AccentCyan,
                                                    activeTrackColor = PurpleGradientStart,
                                                    inactiveTrackColor = CardBorderColor
                                                )
                                            )

                                            Spacer(modifier = Modifier.height(6.dp))

                                            val cbrPresets = listOf(64, 96, 128, 160, 192, 256, 320, 448, 640)
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                items(cbrPresets) { preset ->
                                                    val selected = config.audioBitrateKbps == preset
                                                    PresetPillChip(
                                                        label = "$preset kbps",
                                                        isSelected = selected,
                                                        onClick = { viewModel.updateBitrateKbps(preset) }
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        // VBR Quality Level Selector (Q0 Best .. Q9 Compact)
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(CardBackground)
                                                .border(1.dp, CardBorderColor, RoundedCornerShape(16.dp))
                                                .padding(14.dp)
                                        ) {
                                            val vbrBadge = when (config.audioVbrQuality) {
                                                0 -> "V0 • ~245-320k"
                                                1, 2 -> "V${config.audioVbrQuality} • ~190-225k"
                                                3, 4 -> "V${config.audioVbrQuality} • ~150-175k"
                                                5, 6 -> "V${config.audioVbrQuality} • ~115-135k"
                                                else -> "V${config.audioVbrQuality} • ~65-95k"
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "VBR Quality Level",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TextPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                                )
                                                StudioMiniBadge(text = vbrBadge, color = AccentCyan)
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))

                                            Slider(
                                                value = config.audioVbrQuality.toFloat(),
                                                onValueChange = { viewModel.updateVbrQuality(it.toInt()) },
                                                valueRange = 0f..9f,
                                                steps = 8,
                                                colors = SliderDefaults.colors(
                                                    thumbColor = AccentCyan,
                                                    activeTrackColor = PurpleGradientStart,
                                                    inactiveTrackColor = CardBorderColor
                                                )
                                            )

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text("Q0 (Best Quality)", fontSize = 11.sp, color = AccentGreen)
                                                Text("Q4 (Balanced)", fontSize = 11.sp, color = TextSecondary)
                                                Text("Q9 (Smallest)", fontSize = 11.sp, color = TextSecondary)
                                            }
                                        }
                                    }
                                }

                                // Bit Depth Selector (Shown when format/codec supports bit depth)
                                if (supportedBitDepths.isNotEmpty()) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(CardBackground)
                                            .border(1.dp, CardBorderColor, RoundedCornerShape(16.dp))
                                            .padding(14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Bit Depth Precision",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f).padding(end = 8.dp)
                                            )
                                            StudioMiniBadge(
                                                text = config.audioBitDepth.shortLabel,
                                                color = AccentGreen
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            supportedBitDepths.forEach { depth ->
                                                val proFeature = ProFeature.forAudioBitDepth(depth)
                                                val isUnlocked = proFeature == null || unlockedFeatures.contains(proFeature)
                                                val chipLabel = if (proFeature != null && !isUnlocked) {
                                                    "${depth.displayName} • PRO"
                                                } else {
                                                    depth.displayName
                                                }
                                                PresetPillChip(
                                                    label = chipLabel,
                                                    isSelected = config.audioBitDepth == depth,
                                                    onClick = {
                                                        if (proFeature != null && !isUnlocked) {
                                                            requestProUnlock(proFeature) { viewModel.updateBitDepth(depth) }
                                                        } else {
                                                            viewModel.updateBitDepth(depth)
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 5. Audio Channels (Up to 7.1 Surround / 8ch — filtered by format/codec)
                    item {
                        StudioSectionCard(
                            title = "4. Audio Channels (Up to ${supportedChannelLayouts.maxOfOrNull { it.channelCount } ?: 2}ch Supported)",
                            subtitle = "Channel layouts supported by ${config.format.displayName} (${config.audioCodec.displayName})",
                            icon = Icons.Default.SpeakerGroup
                        ) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                supportedChannelLayouts.forEach { layout ->
                                    val isSelected = config.audioChannelLayout == layout
                                    val proFeature = ProFeature.forAudioChannels(layout)
                                    val isUnlocked = proFeature == null || unlockedFeatures.contains(proFeature)
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                if (isSelected) PrimaryGradient
                                                else Brush.linearGradient(listOf(CardBackground, CardBackground))
                                            )
                                            .border(
                                                width = if (isSelected) 1.5.dp else 1.dp,
                                                color = if (isSelected) AccentCyan else CardBorderColor,
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .clickable {
                                                if (proFeature != null && !isUnlocked) {
                                                    requestProUnlock(proFeature) { viewModel.updateChannelLayout(layout) }
                                                } else {
                                                    viewModel.updateChannelLayout(layout)
                                                }
                                            }
                                            .padding(horizontal = 14.dp, vertical = 10.dp)
                                    ) {
                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = layout.displayName,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSelected) Color.White else TextPrimary
                                                )
                                                if (proFeature != null) {
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    StudioMiniBadge(
                                                        text = if (isUnlocked) "UNLOCKED" else "PRO • AD",
                                                        color = if (isUnlocked) AccentGreen else PurpleGradientStart
                                                    )
                                                }
                                            }
                                            Text(
                                                text = layout.description,
                                                fontSize = 10.sp,
                                                color = if (isSelected) Color.White.copy(alpha = 0.85f) else TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 6. Sample Rate (Hz)
                    item {
                        StudioSectionCard(
                            title = "5. Sample Rate (Hz)",
                            subtitle = "Select frequency response up to Hi-Res 192,000 Hz",
                            icon = Icons.Default.Equalizer
                        ) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(supportedSampleRates) { rate ->
                                    val isSelected = config.audioSampleRateHz == rate.hz
                                    val proFeature = ProFeature.forAudioSampleRate(rate.hz)
                                    val isUnlocked = proFeature == null || unlockedFeatures.contains(proFeature)
                                    Column(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (isSelected) PurpleGradientStart.copy(alpha = 0.22f) else CardBackground)
                                            .border(
                                                1.5.dp,
                                                if (isSelected) PurpleGradientStart else CardBorderColor,
                                                RoundedCornerShape(14.dp)
                                            )
                                            .clickable {
                                                if (proFeature != null && !isUnlocked) {
                                                    requestProUnlock(proFeature) { viewModel.updateSampleRate(rate.hz) }
                                                } else {
                                                    viewModel.updateSampleRate(rate.hz)
                                                }
                                            }
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = rate.label,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else TextPrimary
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = if (proFeature != null) (if (isUnlocked) "UNLOCKED" else "PRO • AD") else rate.badge,
                                            fontSize = 10.sp,
                                            fontWeight = if (proFeature != null) FontWeight.Bold else FontWeight.Normal,
                                            color = if (proFeature != null) (if (isUnlocked) AccentGreen else PurpleGradientStart) else if (isSelected) AccentCyan else TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 7. Trim, Speed & Volume DSP Controls
                item {
                    StudioSectionCard(
                        title = "6. Trim, Speed & Volume Mastering",
                        subtitle = "Cut audio range, adjust tempo speed, or boost/normalize loudness",
                        icon = Icons.Default.Tune
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            // Trim Audio Box
                            val maxDuration = displayItem.durationMs.toFloat().coerceAtLeast(1000f)
                            var trimSlider by remember(displayItem.durationMs) {
                                mutableStateOf(0f..maxDuration)
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(CardBackground)
                                    .border(1.dp, CardBorderColor, RoundedCornerShape(16.dp))
                                    .padding(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCut,
                                            contentDescription = null,
                                            tint = AccentCyan,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Trim Audio Segment",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Switch(
                                        checked = config.trimConfig.isEnabled,
                                        onCheckedChange = { enabled ->
                                            viewModel.updateTrim(
                                                enabled = enabled,
                                                startMs = trimSlider.start.toLong(),
                                                endMs = trimSlider.endInclusive.toLong()
                                            )
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color.White,
                                            checkedTrackColor = PurpleGradientStart
                                        )
                                    )
                                }

                                AnimatedVisibility(visible = config.trimConfig.isEnabled) {
                                    Column(modifier = Modifier.padding(top = 8.dp)) {
                                        RangeSlider(
                                            value = trimSlider,
                                            onValueChange = { range ->
                                                trimSlider = range
                                                viewModel.updateTrim(
                                                    enabled = true,
                                                    startMs = range.start.toLong(),
                                                    endMs = range.endInclusive.toLong()
                                                )
                                            },
                                            valueRange = 0f..maxDuration,
                                            colors = SliderDefaults.colors(
                                                thumbColor = AccentCyan,
                                                activeTrackColor = PurpleGradientStart,
                                                inactiveTrackColor = CardBorderColor
                                            )
                                        )
                                        // Type the Start / End time with the keyboard (stays in sync with the seek bar)
                                        TrimTimeFields(
                                            startMs = trimSlider.start.toLong(),
                                            endMs = trimSlider.endInclusive.toLong(),
                                            totalMs = maxDuration.toLong(),
                                            onRangeChange = { newStart, newEnd ->
                                                trimSlider = newStart.toFloat()..newEnd.toFloat()
                                                viewModel.updateTrim(
                                                    enabled = true,
                                                    startMs = newStart,
                                                    endMs = newEnd
                                                )
                                            },
                                            accentColor = AccentCyan
                                        )
                                    }
                                }
                            }

                            // Playback Speed Box
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(CardBackground)
                                    .border(1.dp, CardBorderColor, RoundedCornerShape(16.dp))
                                    .padding(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Speed,
                                            contentDescription = null,
                                            tint = PurpleGradientStart,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Playback Speed (Pitch-Preserved)",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    StudioMiniBadge(
                                        text = String.format(Locale.US, "%.2fx", config.audioSpeed),
                                        color = PurpleGradientStart
                                    )
                                }

                                Slider(
                                    value = config.audioSpeed,
                                    onValueChange = { raw ->
                                        val snapped = (kotlin.math.round(raw * 20f) / 20f).coerceIn(0.25f, 4.0f)
                                        viewModel.updateSpeed(snapped)
                                    },
                                    valueRange = 0.25f..4.0f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = PurpleGradientStart,
                                        activeTrackColor = PurpleGradientStart,
                                        inactiveTrackColor = CardBorderColor
                                    )
                                )

                                val speedPresets = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 3.0f)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(speedPresets) { spd ->
                                        PresetPillChip(
                                            label = "${spd}x",
                                            isSelected = kotlin.math.abs(config.audioSpeed - spd) < 0.02f,
                                            onClick = { viewModel.updateSpeed(spd) }
                                        )
                                    }
                                }
                            }

                            // Volume Gain & Normalization Box
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(CardBackground)
                                    .border(1.dp, CardBorderColor, RoundedCornerShape(16.dp))
                                    .padding(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = null,
                                            tint = AccentGreen,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Volume Gain / Amplifier",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    StudioMiniBadge(
                                        text = "${config.audioVolumePercent}%",
                                        color = if (config.audioVolumePercent > 100) AccentGold else AccentGreen
                                    )
                                }

                                Slider(
                                    value = config.audioVolumePercent.toFloat(),
                                    onValueChange = { viewModel.updateVolumePercent((it.toInt() / 5) * 5) },
                                    valueRange = 0f..300f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = AccentGreen,
                                        activeTrackColor = AccentGreen,
                                        inactiveTrackColor = CardBorderColor
                                    )
                                )

                                val volumePresets = listOf(50, 75, 100, 125, 150, 200, 300)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(volumePresets) { vol ->
                                        PresetPillChip(
                                            label = "$vol%",
                                            isSelected = config.audioVolumePercent == vol,
                                            onClick = { viewModel.updateVolumePercent(vol) }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "EBU R128 Studio Loudness Normalization",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "Balances quiet and loud sections to -16 LUFS broadcast standard",
                                            fontSize = 10.sp,
                                            color = TextSecondary
                                        )
                                    }
                                    Switch(
                                        checked = config.normalizeAudio,
                                        onCheckedChange = { viewModel.updateNormalizeAudio(it) },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color.White,
                                            checkedTrackColor = AccentGreen
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // 8. Complete Metadata & Cover Artwork Studio
                item {
                    val meta = config.audioMetadata
                    StudioSectionCard(
                        title = "7. Metadata & Cover Artwork Studio",
                        subtitle = "Embed ID3v2 / Vorbis / MP4 tags, lyrics & cover art into output file",
                        icon = Icons.Default.Album
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            // Cover Artwork Picker Card
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(CardBackground)
                                    .border(1.dp, CardBorderColor, RoundedCornerShape(16.dp))
                                    .clickable { artworkPickerLauncher.launch("image/*") }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(CardBackgroundElevated)
                                        .border(1.dp, PurpleGradientStart.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (!meta.artworkUri.isNullOrBlank()) {
                                        AsyncImage(
                                            model = Uri.parse(meta.artworkUri),
                                            contentDescription = "Cover Artwork",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Image,
                                            contentDescription = "Select Artwork",
                                            tint = PurpleGradientStart,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (meta.artworkUri != null) "Cover Artwork Selected" else "Add Cover Artwork",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Tap to choose JPG/PNG album cover from gallery",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }

                                if (meta.artworkUri != null) {
                                    IconButton(
                                        onClick = { viewModel.updateMetadata { it.copy(artworkUri = null, artworkPath = null) } }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Remove Artwork",
                                            tint = Color(0xFFF43F5E)
                                        )
                                    }
                                }
                            }

                            // Primary Tags
                            StudioMetadataField(
                                label = "Title",
                                value = meta.title,
                                onValueChange = { v -> viewModel.updateMetadata { it.copy(title = v) } }
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                StudioMetadataField(
                                    label = "Artist",
                                    value = meta.artist,
                                    onValueChange = { v -> viewModel.updateMetadata { it.copy(artist = v) } },
                                    modifier = Modifier.weight(1f)
                                )
                                StudioMetadataField(
                                    label = "Album Artist",
                                    value = meta.albumArtist,
                                    onValueChange = { v -> viewModel.updateMetadata { it.copy(albumArtist = v) } },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                StudioMetadataField(
                                    label = "Album",
                                    value = meta.album,
                                    onValueChange = { v -> viewModel.updateMetadata { it.copy(album = v) } },
                                    modifier = Modifier.weight(1f)
                                )
                                StudioMetadataField(
                                    label = "Year",
                                    value = meta.year,
                                    keyboardType = KeyboardType.Number,
                                    onValueChange = { v -> viewModel.updateMetadata { it.copy(year = v) } },
                                    modifier = Modifier.width(105.dp)
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                StudioMetadataField(
                                    label = "Track No (e.g. 1/12)",
                                    value = meta.trackNumber,
                                    onValueChange = { v -> viewModel.updateMetadata { it.copy(trackNumber = v) } },
                                    modifier = Modifier.weight(1f)
                                )
                                StudioMetadataField(
                                    label = "Disc No (e.g. 1/1)",
                                    value = meta.discNumber,
                                    onValueChange = { v -> viewModel.updateMetadata { it.copy(discNumber = v) } },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                StudioMetadataField(
                                    label = "Genre",
                                    value = meta.genre,
                                    onValueChange = { v -> viewModel.updateMetadata { it.copy(genre = v) } },
                                    modifier = Modifier.weight(1f)
                                )
                                StudioMetadataField(
                                    label = "Composer",
                                    value = meta.composer,
                                    onValueChange = { v -> viewModel.updateMetadata { it.copy(composer = v) } },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            // Quick Genre Pills
                            val quickGenres = listOf("Pop", "Hip-Hop", "Rock", "Electronic", "Classical", "Bollywood", "Lo-Fi", "Podcast", "Soundtrack")
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(quickGenres) { g ->
                                    PresetPillChip(
                                        label = g,
                                        isSelected = meta.genre.equals(g, ignoreCase = true),
                                        onClick = { viewModel.updateMetadata { it.copy(genre = g) } }
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                StudioMetadataField(
                                    label = "Copyright",
                                    value = meta.copyright,
                                    onValueChange = { v -> viewModel.updateMetadata { it.copy(copyright = v) } },
                                    modifier = Modifier.weight(1f)
                                )
                                StudioMetadataField(
                                    label = "Publisher / Label",
                                    value = meta.publisher,
                                    onValueChange = { v -> viewModel.updateMetadata { it.copy(publisher = v) } },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                StudioMetadataField(
                                    label = "BPM (Tempo)",
                                    value = meta.bpm,
                                    keyboardType = KeyboardType.Number,
                                    onValueChange = { v -> viewModel.updateMetadata { it.copy(bpm = v) } },
                                    modifier = Modifier.weight(1f)
                                )
                                StudioMetadataField(
                                    label = "ISRC Code",
                                    value = meta.isrc,
                                    onValueChange = { v -> viewModel.updateMetadata { it.copy(isrc = v) } },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            StudioMetadataField(
                                label = "Comment / Description",
                                value = meta.comment,
                                onValueChange = { v -> viewModel.updateMetadata { it.copy(comment = v) } }
                            )

                            StudioMetadataField(
                                label = "Lyrics (Unsynchronized / LRC)",
                                value = meta.lyrics,
                                singleLine = false,
                                minLines = 3,
                                onValueChange = { v -> viewModel.updateMetadata { it.copy(lyrics = v) } }
                            )
                        }
                    }
                }
            }

            // Bottom Convert Action Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardBackground)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                GradientButton(
                    text = "Convert to ${config.format.displayName} (${config.audioChannelLayout.shortLabel})",
                    icon = Icons.Default.AutoAwesome,
                    onClick = {
                        val locked = ProFeatureManager.getLockedFeaturesInConfig(config)
                        if (locked.isNotEmpty()) {
                            pendingConvertFeatures = locked
                        } else {
                            viewModel.startAudioConversion()
                            onStartConversion()
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    height = 54.dp,
                    gradient = PrimaryGradient,
                    modifier = Modifier.testTag("start_audio_conversion_button")
                )
            }
        }
    }

    pendingUnlockFeature?.let { feature ->
        WatchRewardedAdDialog(
            features = listOf(feature),
            onUnlocked = {
                val action = pendingUnlockAction
                pendingUnlockFeature = null
                pendingUnlockAction = null
                action?.invoke()
            },
            onDismiss = {
                pendingUnlockFeature = null
                pendingUnlockAction = null
            }
        )
    }

    pendingConvertFeatures?.let { features ->
        WatchRewardedAdDialog(
            features = features,
            onUnlocked = {
                pendingConvertFeatures = null
                viewModel.startAudioConversion()
                onStartConversion()
            },
            onDismiss = { pendingConvertFeatures = null }
        )
    }
}

@Composable
fun StudioSectionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    GradientCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        backgroundBrush = CardGlassGradient,
        border = BorderStroke(1.dp, CardBorderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(PurpleGradientStart.copy(alpha = 0.18f))
                        .border(1.dp, PurpleGradientStart.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = PurpleGradientStart,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
fun StudioMiniBadge(
    text: String,
    color: Color
) {
    PremiumBadge(
        text = text,
        accent = color,
        compact = true
    )
}

@Composable
fun PresetPillChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    PremiumChip(
        text = label,
        isSelected = isSelected,
        onClick = onClick,
        compact = true
    )
}

@Composable
fun StepperIconButton(
    icon: ImageVector,
    onClick: () -> Unit
) {
    PremiumIconButton(
        icon = icon,
        onClick = onClick,
        boxSize = 30.dp
    )
}

@Composable
private fun StudioMetadataField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    minLines: Int = 1
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 11.sp) },
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PurpleGradientStart,
            unfocusedBorderColor = CardBorderColor,
            focusedContainerColor = CardBackground,
            unfocusedContainerColor = CardBackground,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            focusedLabelColor = AccentCyan,
            unfocusedLabelColor = TextSecondary,
            cursorColor = AccentCyan
        ),
        modifier = modifier.fillMaxWidth()
    )
}
