package com.videoconverter.ui.screens.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.CropPortrait
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.FitScreen
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.StayCurrentPortrait
import androidx.compose.material.icons.filled.Theaters
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.videoconverter.ui.components.PlatformLogoTile
import com.videoconverter.ui.components.PremiumBadgeStyle
import com.videoconverter.ads.ProFeature
import com.videoconverter.ads.ProFeatureManager
import com.videoconverter.ui.components.PremiumChip
import com.videoconverter.ui.components.PremiumBadge
import com.videoconverter.data.model.*
import com.videoconverter.engine.FFmpegCommandBuilder
import com.videoconverter.ui.components.GradientButton
import com.videoconverter.ui.components.GradientCard
import com.videoconverter.ui.components.premiumHairlineBrush
import com.videoconverter.ui.components.premiumSurfaceBrush
import com.videoconverter.ui.theme.*
import java.util.Locale

data class SocialPlatformVisual(
    val iconResId: Int,
    val icon: ImageVector = Icons.Default.AspectRatio,
    val accentColor: Color,
    val secondaryColor: Color = accentColor,
    val ratioBadge: String,
    val platformTitle: String,
    val platformSubtitle: String,
    val platformTag: String = ""
)

fun getSocialPlatformVisual(preset: AspectRatioPreset): SocialPlatformVisual {
    return when (preset) {
        AspectRatioPreset.ORIGINAL -> SocialPlatformVisual(
            iconResId = R.drawable.ic_social_original,
            icon = Icons.Default.AspectRatio,
            accentColor = PurpleGradientStart,
            secondaryColor = Color(0xFF6366F1),
            ratioBadge = "Original",
            platformTitle = "Source Frame",
            platformSubtitle = "Original Frame",
            platformTag = "SOURCE"
        )
        AspectRatioPreset.RATIO_9_16 -> SocialPlatformVisual(
            iconResId = R.drawable.ic_social_tiktok,
            icon = Icons.Default.Smartphone,
            accentColor = Color(0xFFFE2C55),
            secondaryColor = Color(0xFF25F4EE),
            ratioBadge = "9:16",
            platformTitle = "Reels / Shorts",
            platformSubtitle = "TikTok • Reels",
            platformTag = "9:16 VERTICAL"
        )
        AspectRatioPreset.RATIO_16_9 -> SocialPlatformVisual(
            iconResId = R.drawable.ic_social_youtube,
            icon = Icons.Default.SmartDisplay,
            accentColor = Color(0xFFFF0000),
            secondaryColor = Color(0xFFFF4D4D),
            ratioBadge = "16:9",
            platformTitle = "YouTube HD",
            platformSubtitle = "YouTube • 16:9",
            platformTag = "WIDESCREEN"
        )
        AspectRatioPreset.RATIO_1_1 -> SocialPlatformVisual(
            iconResId = R.drawable.ic_social_instagram,
            icon = Icons.Default.CropSquare,
            accentColor = Color(0xFFE1306C),
            secondaryColor = Color(0xFFFD1D1D),
            ratioBadge = "1:1",
            platformTitle = "Instagram 1:1",
            platformSubtitle = "IG • Square Post",
            platformTag = "FEED SQUARE"
        )
        AspectRatioPreset.RATIO_4_5 -> SocialPlatformVisual(
            iconResId = R.drawable.ic_social_ig_feed,
            icon = Icons.Default.CropPortrait,
            accentColor = Color(0xFF00E5FF),
            secondaryColor = Color(0xFF0091EA),
            ratioBadge = "4:5",
            platformTitle = "IG Feed Max",
            platformSubtitle = "IG • Feed Portrait",
            platformTag = "FEED PORTRAIT"
        )
        AspectRatioPreset.RATIO_4_3 -> SocialPlatformVisual(
            iconResId = R.drawable.ic_social_retro_tv,
            icon = Icons.Default.Tv,
            accentColor = Color(0xFFFFB300),
            secondaryColor = Color(0xFFFF8F00),
            ratioBadge = "4:3",
            platformTitle = "Classic TV",
            platformSubtitle = "Retro • 4:3 SD",
            platformTag = "CLASSIC TV"
        )
        AspectRatioPreset.RATIO_21_9 -> SocialPlatformVisual(
            iconResId = R.drawable.ic_social_cinema,
            icon = Icons.Default.Movie,
            accentColor = Color(0xFF00E676),
            secondaryColor = Color(0xFF1DE9B6),
            ratioBadge = "21:9",
            platformTitle = "CinemaScope",
            platformSubtitle = "2.39:1 Cinema",
            platformTag = "ULTRAWIDE"
        )
        AspectRatioPreset.RATIO_3_4 -> SocialPlatformVisual(
            iconResId = R.drawable.ic_social_creator_post,
            icon = Icons.Default.StayCurrentPortrait,
            accentColor = Color(0xFFFF4757),
            secondaryColor = Color(0xFFFF6B81),
            ratioBadge = "3:4",
            platformTitle = "Creator 3:4",
            platformSubtitle = "RedNote • Social",
            platformTag = "PORTRAIT POST"
        )
        AspectRatioPreset.RATIO_2_1 -> SocialPlatformVisual(
            iconResId = R.drawable.ic_social_univisium,
            icon = Icons.Default.Theaters,
            accentColor = Color(0xFF7C4DFF),
            secondaryColor = Color(0xFF536DFE),
            ratioBadge = "2:1",
            platformTitle = "Univisium 2:1",
            platformSubtitle = "Netflix • 18:9",
            platformTag = "MODERN CINEMA"
        )
    }
}

fun getFramingModeIcon(mode: AspectRatioScaleMode): Pair<ImageVector, Color> {
    return when (mode) {
        AspectRatioScaleMode.PAD_BLUR -> Icons.Default.AutoAwesome to Color(0xFFFF4081)
        AspectRatioScaleMode.PAD_BLACK -> Icons.Default.FitScreen to PurpleGradientStart
        AspectRatioScaleMode.PAD_WHITE -> Icons.Default.CropFree to AccentCyan
        AspectRatioScaleMode.CROP_CENTER -> Icons.Default.Crop to AccentGreen
        AspectRatioScaleMode.STRETCH -> Icons.Default.OpenInFull to AccentGold
    }
}

@Composable
fun SocialMediaAspectRatioSection(
    config: ConversionConfig,
    onSelectPreset: (AspectRatioPreset) -> Unit,
    onSelectScaleMode: (AspectRatioScaleMode) -> Unit,
    onOpenFullSheet: () -> Unit,
    onSelectForceResolution: (ForceResolutionPreset) -> Unit = {},
    onSelectSocialAppFraming: (AspectRatioPreset, AspectRatioPreset) -> Unit = { _, preset -> onSelectPreset(preset) }
) {
    val activeSocialApp = if (config.selectedSocialApp != AspectRatioPreset.ORIGINAL) {
        config.selectedSocialApp
    } else {
        config.aspectRatioPreset
    }
    val activeVisual = getSocialPlatformVisual(config.aspectRatioPreset)
    val activeAppVisual = getSocialPlatformVisual(activeSocialApp)
    val baseShort = if (config.resolution != VideoResolution.ORIGINAL && config.resolution.targetHeight > 0) {
        config.resolution.targetHeight
    } else 1080
    val (canvasW, canvasH) = config.resolveSocialCanvasDimensions(baseShort)
    val isSocialActive = config.aspectRatioPreset != AspectRatioPreset.ORIGINAL ||
        config.forceResolution != ForceResolutionPreset.OFF
    val activeForceRes = if (config.forceResolution != ForceResolutionPreset.OFF) {
        config.forceResolution
    } else {
        ForceResolutionPreset.defaultForAspectRatio(config.aspectRatioPreset, config.resolution)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Header: title, live summary and Force Resolution / Framing chip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PlatformLogoTile(
                        iconResId = activeVisual.iconResId,
                        accentColor = activeVisual.accentColor,
                        contentDescription = null,
                        tileSize = 24.dp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Social Aspect Ratio & Framing",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (!isSocialActive) {
                        "Tap social app to set framing • Resolution updates in Select Resolution"
                    } else if (activeForceRes != ForceResolutionPreset.OFF) {
                        "${config.aspectRatioPreset.displayName} • ${activeForceRes.label}"
                    } else {
                        "${config.aspectRatioPreset.displayName} (${canvasW}×${canvasH})"
                    },
                    fontSize = 11.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .background(activeVisual.accentColor.copy(alpha = 0.16f))
                    .border(1.dp, activeVisual.accentColor.copy(alpha = 0.42f), RoundedCornerShape(percent = 50))
                    .clickable(onClick = onOpenFullSheet)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
                    .testTag("open_aspect_ratio_sheet_chip"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = "Select Resolution",
                    tint = activeVisual.accentColor,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (!isSocialActive) config.resolution.label else "${canvasW}×${canvasH}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = activeVisual.accentColor,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        // 1. Social App / Platform pills
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(AspectRatioPreset.entries) { preset ->
                val isSelected = if (preset == AspectRatioPreset.ORIGINAL) {
                    !isSocialActive
                } else {
                    activeSocialApp == preset
                }
                SocialRatioPill(
                    preset = preset,
                    visual = getSocialPlatformVisual(preset),
                    isSelected = isSelected,
                    onClick = { onSelectPreset(preset) }
                )
            }
        }

        // Expanded App-Specific Framing, Multiple Force Resolutions, Canvas Fit Mode & Live Command Preview
        AnimatedVisibility(visible = isSocialActive) {
            val appFramingOptions = remember(activeSocialApp) {
                activeSocialApp.getAppFramingOptions()
            }
            val forceResOptions = remember(config.aspectRatioPreset) {
                ForceResolutionPreset.forAspectRatio(config.aspectRatioPreset)
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                // 2. App-Specific Multiple Framing Options (e.g. YouTube -> 16:9 Video, 9:16 Shorts, 1:1 Square; IG -> 1:1, 4:5, 9:16, 16:9)
                if (appFramingOptions.size > 1) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${activeAppVisual.platformTitle.uppercase(Locale.US)} FRAMING OPTIONS",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary,
                            letterSpacing = 0.8.sp,
                            maxLines = 1
                        )
                        Text(
                            text = "${appFramingOptions.size} App Formats • Active: ${activeVisual.ratioBadge}",
                            fontSize = 10.5.sp,
                            color = activeVisual.accentColor,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(appFramingOptions) { option ->
                            val isOptionSelected = config.aspectRatioPreset == option.preset
                            val optionVisual = getSocialPlatformVisual(option.preset)
                            val defDim = ForceResolutionPreset.defaultForAspectRatio(option.preset, config.resolution)
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isOptionSelected) {
                                            optionVisual.accentColor.copy(alpha = 0.18f)
                                        } else {
                                            CardBackground
                                        }
                                    )
                                    .border(
                                        width = if (isOptionSelected) 1.4.dp else 1.dp,
                                        color = if (isOptionSelected) optionVisual.accentColor else CardBorderColor,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        onSelectSocialAppFraming(activeSocialApp, option.preset)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                    .testTag("social_app_framing_${option.preset.name.lowercase()}")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = option.title,
                                        fontSize = 12.sp,
                                        fontWeight = if (isOptionSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        color = if (isOptionSelected) optionVisual.accentColor else TextPrimary,
                                        maxLines = 1
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    PremiumBadge(
                                        text = option.badge,
                                        accent = optionVisual.accentColor,
                                        compact = true
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${option.subtitle} • ${defDim.width}×${defDim.height}",
                                    fontSize = 10.sp,
                                    color = TextSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }




            }
        }
    }
}

@Composable
private fun SocialRatioPill(
    preset: AspectRatioPreset,
    visual: SocialPlatformVisual,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val pillShape = RoundedCornerShape(percent = 50)
    val isDark = LocalThemeIsDark.current
    Row(
        modifier = Modifier
            .then(
                if (isSelected) {
                    Modifier.shadow(
                        elevation = 8.dp,
                        shape = pillShape,
                        ambientColor = visual.accentColor.copy(alpha = 0.45f),
                        spotColor = visual.accentColor.copy(alpha = 0.60f)
                    )
                } else {
                    Modifier
                }
            )
            .clip(pillShape)
            .background(
                if (isSelected) {
                    Brush.horizontalGradient(listOf(visual.accentColor, visual.secondaryColor))
                } else {
                    premiumSurfaceBrush(isDark)
                }
            )
            .border(
                width = 1.dp,
                brush = if (isSelected) {
                    Brush.linearGradient(listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.10f)))
                } else {
                    premiumHairlineBrush(isDark)
                },
                shape = pillShape
            )
            .clickable(onClick = onClick)
            .padding(start = 8.dp, end = 14.dp, top = 8.dp, bottom = 8.dp)
            .testTag("aspect_ratio_tile_${preset.name.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PlatformLogoTile(
            iconResId = visual.iconResId,
            accentColor = visual.accentColor,
            contentDescription = visual.platformTitle,
            tileSize = 34.dp,
            isSelected = isSelected
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = visual.platformTitle,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isSelected) Color.White else TextPrimary,
                    maxLines = 1,
                    softWrap = false
                )
                Spacer(modifier = Modifier.width(5.dp))
                PremiumBadge(
                    text = if (isSelected) "ACTIVE" else visual.ratioBadge,
                    style = if (isSelected) PremiumBadgeStyle.Glass else PremiumBadgeStyle.Tinted,
                    accent = visual.accentColor,
                    compact = true
                )
            }
            Text(
                text = if (preset == AspectRatioPreset.ORIGINAL) {
                    visual.platformSubtitle
                } else {
                    val count = ForceResolutionPreset.forAspectRatio(preset).size
                    "${visual.platformSubtitle} • ${count} Force Res"
                },
                fontSize = 10.sp,
                color = if (isSelected) Color.White.copy(alpha = 0.85f) else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FramingSegmentedControl(
    selected: AspectRatioScaleMode,
    onSelect: (AspectRatioScaleMode) -> Unit
) {
    val segmentShape = RoundedCornerShape(14.dp)
    val modes = remember {
        listOf(
            AspectRatioScaleMode.PAD_BLACK,
            AspectRatioScaleMode.PAD_BLUR,
            AspectRatioScaleMode.CROP_CENTER,
            AspectRatioScaleMode.PAD_WHITE,
            AspectRatioScaleMode.STRETCH
        )
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CardBackground)
            .border(1.dp, CardBorderColor, RoundedCornerShape(18.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        modes.forEach { mode ->
            val isModeSelected = selected == mode
            val (modeIcon, modeAccent) = getFramingModeIcon(mode)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(segmentShape)
                    .background(if (isModeSelected) CardBackgroundElevated else Color.Transparent)
                    .border(
                        width = 1.dp,
                        color = if (isModeSelected) modeAccent.copy(alpha = 0.55f) else Color.Transparent,
                        shape = segmentShape
                    )
                    .clickable { onSelect(mode) }
                    .padding(vertical = 8.dp, horizontal = 2.dp)
                    .testTag("framing_mode_${mode.name.lowercase()}"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = modeIcon,
                    contentDescription = mode.displayName,
                    tint = modeAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = mode.shortLabel,
                    fontSize = 10.sp,
                    fontWeight = if (isModeSelected) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (isModeSelected) TextPrimary else TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SocialAspectRatioTile(
    preset: AspectRatioPreset,
    visual: SocialPlatformVisual,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val frameW = when (preset) {
        AspectRatioPreset.ORIGINAL -> 30.dp
        AspectRatioPreset.RATIO_9_16 -> 20.dp
        AspectRatioPreset.RATIO_16_9 -> 38.dp
        AspectRatioPreset.RATIO_1_1 -> 26.dp
        AspectRatioPreset.RATIO_4_5 -> 23.dp
        AspectRatioPreset.RATIO_4_3 -> 32.dp
        AspectRatioPreset.RATIO_21_9 -> 44.dp
        AspectRatioPreset.RATIO_3_4 -> 24.dp
        AspectRatioPreset.RATIO_2_1 -> 40.dp
    }
    val frameH = when (preset) {
        AspectRatioPreset.ORIGINAL -> 24.dp
        AspectRatioPreset.RATIO_9_16 -> 34.dp
        AspectRatioPreset.RATIO_16_9 -> 21.dp
        AspectRatioPreset.RATIO_1_1 -> 26.dp
        AspectRatioPreset.RATIO_4_5 -> 29.dp
        AspectRatioPreset.RATIO_4_3 -> 24.dp
        AspectRatioPreset.RATIO_21_9 -> 19.dp
        AspectRatioPreset.RATIO_3_4 -> 30.dp
        AspectRatioPreset.RATIO_2_1 -> 20.dp
    }

    Column(
        modifier = Modifier
            .width(116.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isSelected) {
                    Brush.verticalGradient(
                        listOf(
                            visual.accentColor.copy(alpha = 0.28f),
                            visual.secondaryColor.copy(alpha = 0.12f),
                            CardBackgroundElevated
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(CardBackground, CardBackgroundElevated)
                    )
                }
            )
            .border(
                border = if (isSelected) {
                    BorderStroke(
                        width = 1.6.dp,
                        brush = Brush.verticalGradient(
                            listOf(
                                visual.accentColor,
                                visual.secondaryColor.copy(alpha = 0.6f)
                            )
                        )
                    )
                } else {
                    BorderStroke(1.dp, CardBorderColor)
                },
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag("aspect_ratio_tile_${preset.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Row: SVG Brand Badge + Ratio Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (isSelected) visual.accentColor.copy(alpha = 0.22f)
                        else Color.White.copy(alpha = 0.05f)
                    )
                    .border(
                        width = 1.dp,
                        color = if (isSelected) visual.accentColor.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                PlatformLogoTile(
                    iconResId = visual.iconResId,
                    accentColor = visual.accentColor,
                    contentDescription = visual.platformTitle,
                    tileSize = 28.dp,
                    isSelected = isSelected
                )
            }

            PremiumBadge(
                text = visual.ratioBadge,
                accent = if (isSelected) visual.accentColor else TextPrimary,
                compact = true
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Proportional Visual Frame Box with SVG Graphic
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp),
            contentAlignment = Alignment.Center
        ) {
            val frameShape = RoundedCornerShape(
                when (preset) {
                    AspectRatioPreset.RATIO_9_16 -> 5.dp
                    AspectRatioPreset.RATIO_16_9, AspectRatioPreset.RATIO_21_9, AspectRatioPreset.RATIO_2_1 -> 3.dp
                    else -> 4.dp
                }
            )
            Box(
                modifier = Modifier
                    .size(width = frameW, height = frameH)
                    .clip(frameShape)
                    .background(
                        if (isSelected) {
                            Brush.verticalGradient(
                                listOf(
                                    visual.accentColor.copy(alpha = 0.35f),
                                    visual.secondaryColor.copy(alpha = 0.15f)
                                )
                            )
                        } else {
                            Brush.verticalGradient(
                                listOf(
                                    visual.accentColor.copy(alpha = 0.12f),
                                    Color.White.copy(alpha = 0.03f)
                                )
                            )
                        }
                    )
                    .border(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) visual.accentColor else visual.accentColor.copy(alpha = 0.35f),
                        shape = frameShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(visual.accentColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(9.dp)
                        )
                    }
                } else {
                    PlatformLogoTile(
                        iconResId = visual.iconResId,
                        accentColor = visual.accentColor,
                        contentDescription = null,
                        tileSize = minOf(frameW, frameH) * 0.55f
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(7.dp))

        Text(
            text = visual.platformTitle,
            fontSize = 11.5.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
            color = if (isSelected) Color.White else TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(1.dp))
        Text(
            text = visual.platformSubtitle,
            fontSize = 9.5.sp,
            color = if (isSelected) visual.accentColor else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun CodecPresetBottomSheetContent(
    config: ConversionConfig,
    viewModel: ConversionSettingsViewModel,
    onDismiss: () -> Unit,
    onRequestUnlockProFeature: (ProFeature, () -> Unit) -> Unit = { _, action -> action() }
) {
    when (config.videoCodec) {
        VideoCodec.H264, VideoCodec.H265 -> {
            Text(
                text = "${config.videoCodec.displayName} Preset & Tune",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = "Balance encoding speed vs compression efficiency and visual detail",
                fontSize = 12.sp,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Content Optimization Tune",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(VideoTune.values().toList()) { tune ->
                    val isTuneSelected = config.videoTune == tune
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isTuneSelected) PurpleGradientStart else CardBackground)
                            .border(
                                1.dp,
                                if (isTuneSelected) PurpleGradientStart else CardBorderColor,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { viewModel.updateVideoTune(tune) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = tune.displayName,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isTuneSelected) Color.White else TextPrimary,
                                maxLines = 1,
                                softWrap = false
                            )
                            Text(
                                text = tune.description,
                                fontSize = 9.sp,
                                color = if (isTuneSelected) Color.White.copy(alpha = 0.8f) else TextSecondary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = DividerColor, thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Encoder Speed Preset",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))

            X264Preset.values().forEach { preset ->
                val isSelected = config.x264Preset == preset
                val proFeature = ProFeature.forX264Preset(preset)
                val isUnlocked = proFeature == null || ProFeatureManager.isUnlocked(proFeature)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) CardBackgroundElevated else Color.Transparent)
                        .clickable {
                            if (proFeature != null && !isUnlocked) {
                                onRequestUnlockProFeature(proFeature) {
                                    viewModel.updateX264Preset(preset)
                                    onDismiss()
                                }
                            } else {
                                viewModel.updateX264Preset(preset)
                                onDismiss()
                            }
                        }
                        .padding(vertical = 11.dp, horizontal = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = preset.displayName,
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
                                    text = preset.shortLabel,
                                    accent = PurpleGradientStart,
                                    compact = true
                                )
                            }
                        }
                        Text(preset.description, fontSize = 11.sp, color = TextSecondary)
                    }
                    if (isSelected) Text("✓", color = PurpleGradientStart, fontWeight = FontWeight.Bold)
                }
            }
        }
        VideoCodec.VP9, VideoCodec.VP8 -> {
            Text(
                text = "${config.videoCodec.displayName} Quality & Speed Mode",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = "Select VP8 / VP9 encoding quality mode and multi-core speed level",
                fontSize = 12.sp,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "1. Encoding Quality Mode",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))

            VpxDeadline.values().forEach { deadline ->
                val isSelected = config.vpxDeadline == deadline
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) CardBackgroundElevated else Color.Transparent)
                        .clickable { viewModel.updateVpxDeadline(deadline) }
                        .padding(vertical = 10.dp, horizontal = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = deadline.displayName,
                            color = if (isSelected) PurpleGradientStart else TextPrimary,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                        Text(deadline.description, fontSize = 11.sp, color = TextSecondary)
                    }
                    if (isSelected) Text("✓", color = PurpleGradientStart, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Divider(color = DividerColor, thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(14.dp))

            val maxCpu = if (config.videoCodec == VideoCodec.VP9 && config.vpxDeadline != VpxDeadline.REALTIME) 5 else 8
            val currentCpu = config.vpxCpuUsed.coerceIn(0, maxCpu)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "2. Encoding Speed Level",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                PremiumBadge(
                    text = "Level $currentCpu",
                    accent = PurpleGradientStart,
                    compact = false
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "0 = Slowest & Best Compression • $maxCpu = Fastest Encoding",
                fontSize = 11.sp,
                color = TextSecondary
            )
            Slider(
                value = currentCpu.toFloat(),
                onValueChange = { viewModel.updateVpxCpuUsed(it.toInt()) },
                valueRange = 0f..maxCpu.toFloat(),
                steps = (maxCpu - 1).coerceAtLeast(0),
                colors = SliderDefaults.colors(
                    thumbColor = PurpleGradientStart,
                    activeTrackColor = PurpleGradientStart,
                    inactiveTrackColor = CardBorderColor
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
            GradientButton(
                text = "Apply VPX Settings",
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                height = 46.dp,
                modifier = Modifier.fillMaxWidth()
            )
        }
        VideoCodec.AV1 -> {
            Text(
                text = "AV1 Speed & VideoLAN dav1d",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = "Configure AV1 encoding speed (Level 0 to 8) with multi-threaded row processing",
                fontSize = 12.sp,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(14.dp))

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
                        Text(
                            text = "dav1d AV1 Decoder by VideoLAN",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Accelerates decoding of AV1 source videos with multi-threading",
                            fontSize = 11.sp,
                            color = TextSecondary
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

            Spacer(modifier = Modifier.height(16.dp))

            val av1SpeedDesc = when (config.av1CpuUsed) {
                in 0..2 -> "Reference Master Quality (Very Slow)"
                in 3..4 -> "High Efficiency Archival (Balanced-Slow)"
                in 5..6 -> "Recommended Daily Speed & Quality"
                else -> "Fast Real-Time Mobile Encoding"
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = "AV1 Encoder Speed Level",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(av1SpeedDesc, fontSize = 11.sp, color = TextSecondary)
                }
                PremiumBadge(
                    text = "Level ${config.av1CpuUsed}",
                    accent = PurpleGradientStart,
                    compact = false
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Slider(
                value = config.av1CpuUsed.toFloat().coerceIn(0f, 8f),
                onValueChange = { viewModel.updateAv1CpuUsed(it.toInt()) },
                valueRange = 0f..8f,
                steps = 7,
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
                Text("0 (Best Quality)", fontSize = 10.sp, color = TextSecondary)
                Text("4 (Balanced)", fontSize = 10.sp, color = TextSecondary)
                Text("6 (Default)", fontSize = 10.sp, color = TextSecondary)
                Text("8 (Fastest)", fontSize = 10.sp, color = TextSecondary)
            }

            Spacer(modifier = Modifier.height(14.dp))
            GradientButton(
                text = "Apply AV1 Settings",
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                height = 46.dp,
                modifier = Modifier.fillMaxWidth()
            )
        }
        VideoCodec.MPEG4 -> {
            Text(
                text = "MPEG-4 Quality & Motion Decision",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = "Select macroblock motion precision mode for MPEG-4 Part 2 encoding",
                fontSize = 12.sp,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))
            Mpeg4Mbd.values().forEach { mbd ->
                val isSelected = config.mpeg4Mbd == mbd
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) CardBackgroundElevated else Color.Transparent)
                        .clickable {
                            viewModel.updateMpeg4Mbd(mbd)
                            onDismiss()
                        }
                        .padding(vertical = 12.dp, horizontal = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = mbd.displayName,
                            color = if (isSelected) PurpleGradientStart else TextPrimary,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                        Text(mbd.description, fontSize = 11.sp, color = TextSecondary)
                    }
                    if (isSelected) Text("✓", color = PurpleGradientStart, fontWeight = FontWeight.Bold)
                }
            }
        }
        VideoCodec.COPY -> {}
    }
}

@Composable
fun VideoProfileBottomSheetContent(
    config: ConversionConfig,
    viewModel: ConversionSettingsViewModel,
    onDismiss: () -> Unit
) {
    Text(
        text = "Select ${config.videoCodec.name} Codec Profile",
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
    )
    Text(
        text = "Filtered for ${config.videoCodec.displayName} & ${config.videoPixelFormat.displayName}",
        fontSize = 12.sp,
        color = TextSecondary
    )
    Spacer(modifier = Modifier.height(12.dp))

    val supportedProfiles = VideoProfile.supportedFor(config.videoCodec, config.videoPixelFormat)
    supportedProfiles.forEach { profile ->
        val isSelected = config.videoProfile == profile
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (isSelected) CardBackgroundElevated else Color.Transparent)
                .clickable {
                    viewModel.updateVideoProfile(profile)
                    onDismiss()
                }
                .padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = profile.displayName,
                        color = if (isSelected) PurpleGradientStart else TextPrimary,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    PremiumBadge(
                        text = profile.shortLabel,
                        accent = PurpleGradientStart,
                        compact = true
                    )
                }
                Text(profile.description, fontSize = 11.sp, color = TextSecondary)
            }
            if (isSelected) Text("✓", color = PurpleGradientStart, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun PixelFormatBottomSheetContent(
    config: ConversionConfig,
    viewModel: ConversionSettingsViewModel,
    onDismiss: () -> Unit,
    onRequestUnlockProFeature: (ProFeature, () -> Unit) -> Unit = { _, action -> action() }
) {
    Text(
        text = "Select Pixel Format (Chroma & Bit Depth)",
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
    )
    Text(
        text = "Color chroma subsampling & bit-depth supported by ${config.videoCodec.displayName}",
        fontSize = 12.sp,
        color = TextSecondary
    )
    Spacer(modifier = Modifier.height(12.dp))

    val supportedPixFmts = VideoPixelFormat.supportedFor(config.videoCodec)
    supportedPixFmts.forEach { pixFmt ->
        val isSelected = config.videoPixelFormat == pixFmt
        val proFeature = ProFeature.forPixelFormat(pixFmt)
        val isUnlocked = proFeature == null || ProFeatureManager.isUnlocked(proFeature)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (isSelected) CardBackgroundElevated else Color.Transparent)
                .clickable {
                    if (proFeature != null && !isUnlocked) {
                        onRequestUnlockProFeature(proFeature) {
                            viewModel.updateVideoPixelFormat(pixFmt)
                            onDismiss()
                        }
                    } else {
                        viewModel.updateVideoPixelFormat(pixFmt)
                        onDismiss()
                    }
                }
                .padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = pixFmt.displayName,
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
                            text = "${pixFmt.bitDepth}-bit • ${pixFmt.chromaSubsampling}",
                            accent = AccentCyan,
                            compact = true
                        )
                    }
                }
                Text(pixFmt.description, fontSize = 11.sp, color = TextSecondary)
            }
            if (isSelected) Text("✓", color = PurpleGradientStart, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun VideoRotationBottomSheetContent(
    config: ConversionConfig,
    viewModel: ConversionSettingsViewModel,
    onDismiss: () -> Unit
) {
    Text(
        text = "Video Rotation & Flip",
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
    )
    Text(
        text = "Rotate video orientation or mirror frames horizontally and vertically",
        fontSize = 12.sp,
        color = TextSecondary
    )
    Spacer(modifier = Modifier.height(14.dp))

    Text(
        text = "Rotation Angle",
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
    )
    Spacer(modifier = Modifier.height(8.dp))

    VideoRotation.values().forEach { rot ->
        val isSelected = config.videoRotation == rot
        val rotSub = when (rot) {
            VideoRotation.ROTATE_0 -> "Keep original video orientation"
            VideoRotation.ROTATE_90_CW -> "Rotate 90° clockwise to the right"
            VideoRotation.ROTATE_180 -> "Rotate 180° upside down"
            VideoRotation.ROTATE_270_CCW -> "Rotate 270° clockwise (90° counter-clockwise)"
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (isSelected) CardBackgroundElevated else Color.Transparent)
                .clickable { viewModel.updateVideoRotation(rot) }
                .padding(vertical = 11.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = rot.displayName,
                    color = if (isSelected) PurpleGradientStart else TextPrimary,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                )
                Text(rotSub, fontSize = 11.sp, color = TextSecondary)
            }
            if (isSelected) Text("✓", color = PurpleGradientStart, fontWeight = FontWeight.Bold)
        }
    }

    Spacer(modifier = Modifier.height(12.dp))
    Divider(color = DividerColor, thickness = 0.5.dp)
    Spacer(modifier = Modifier.height(12.dp))

    Text(
        text = "Mirror & Flip Options",
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
    )
    Spacer(modifier = Modifier.height(8.dp))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CardBackground)
            .clickable { viewModel.updateFlipHorizontal(!config.flipHorizontal) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = "Horizontal Flip (Mirror Left ↔ Right)",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Text(
                text = "Mirror video horizontally from left to right",
                fontSize = 11.sp,
                color = TextSecondary
            )
        }
        Switch(
            checked = config.flipHorizontal,
            onCheckedChange = { viewModel.updateFlipHorizontal(it) },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = PurpleGradientStart
            )
        )
    }

    Spacer(modifier = Modifier.height(8.dp))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CardBackground)
            .clickable { viewModel.updateFlipVertical(!config.flipVertical) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = "Vertical Flip (Flip Top ↕ Bottom)",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Text(
                text = "Flip video vertically upside down",
                fontSize = 11.sp,
                color = TextSecondary
            )
        }
        Switch(
            checked = config.flipVertical,
            onCheckedChange = { viewModel.updateFlipVertical(it) },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = PurpleGradientStart
            )
        )
    }

    Spacer(modifier = Modifier.height(16.dp))
    GradientButton(
        text = "Done",
        onClick = onDismiss,
        shape = RoundedCornerShape(12.dp),
        height = 46.dp,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun AspectRatioBottomSheetContent(
    config: ConversionConfig,
    viewModel: ConversionSettingsViewModel,
    onDismiss: () -> Unit,
    onRequestUnlockProFeature: (ProFeature, () -> Unit) -> Unit = { _, action -> action() }
) {
    val isForceOff = config.forceResolution == ForceResolutionPreset.OFF &&
        config.aspectRatioPreset == AspectRatioPreset.ORIGINAL
    val activeForceRes = if (config.forceResolution != ForceResolutionPreset.OFF) {
        config.forceResolution
    } else {
        ForceResolutionPreset.defaultForAspectRatio(config.aspectRatioPreset, config.resolution)
    }

    Text(
        text = "⚡ Force Resolution & Social Framing",
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
    )
    Text(
        text = "Forces exact W×H with Lanczos scaling & letterbox/pillarbox padding (just like Video Converter Bot)",
        fontSize = 12.sp,
        color = TextSecondary
    )
    Spacer(modifier = Modifier.height(12.dp))

    // Current Status Banner
    val currentStatusText = if (isForceOff) {
        "Off (Auto Scale — Source Frame)"
    } else {
        activeForceRes.label
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CardBackground)
            .border(1.dp, PurpleGradientStart.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = "Current Force Resolution: $currentStatusText",
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
    }

    Spacer(modifier = Modifier.height(10.dp))

    // 🚫 Off (Auto Scale) button — matching Bot's set_forceres_off
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isForceOff) CardBackground else Color.Transparent)
            .border(
                1.dp,
                if (isForceOff) PurpleGradientStart else CardBorderColor.copy(alpha = 0.5f),
                RoundedCornerShape(12.dp)
            )
            .clickable {
                viewModel.updateForceResolution(ForceResolutionPreset.OFF)
            }
            .padding(horizontal = 12.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            PlatformLogoTile(
                iconResId = R.drawable.ic_social_original,
                accentColor = PurpleGradientStart,
                contentDescription = "Off (Auto Scale)",
                tileSize = 34.dp,
                isSelected = isForceOff
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "🚫 Off (Auto Scale / Original Aspect)",
                    fontSize = 13.sp,
                    fontWeight = if (isForceOff) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (isForceOff) PurpleGradientStart else TextPrimary
                )
                Text(
                    text = "Keep source aspect ratio and use standard height scaling",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }
        }
        if (isForceOff) {
            Text("✓", color = PurpleGradientStart, fontWeight = FontWeight.ExtraBold)
        }
    }



    Spacer(modifier = Modifier.height(14.dp))
    Divider(color = DividerColor, thickness = 0.5.dp)
    Spacer(modifier = Modifier.height(12.dp))

    // Grouped Force Resolutions per Social Platform / Aspect Ratio (matching Bot's menu_forceres groups)
    val groupedPresets = remember {
        listOf(
            AspectRatioPreset.RATIO_16_9 to "── 📺 Landscape 16:9 (YouTube / Cinema / TV) ──",
            AspectRatioPreset.RATIO_9_16 to "── 📱 Shorts / TikTok / Reels 9:16 (Vertical) ──",
            AspectRatioPreset.RATIO_1_1 to "── ⬛ Square 1:1 (Instagram / Facebook / X) ──",
            AspectRatioPreset.RATIO_4_5 to "── 📸 Feed Portrait 4:5 (Instagram / LinkedIn Max) ──",
            AspectRatioPreset.RATIO_3_4 to "── 📱 Creator Portrait 3:4 (RedNote / Social) ──",
            AspectRatioPreset.RATIO_4_3 to "── 📺 Classic TV 4:3 (Broadcast / Retro / iPad) ──",
            AspectRatioPreset.RATIO_21_9 to "── 🎬 CinemaScope 21:9 (Ultrawide Anamorphic) ──",
            AspectRatioPreset.RATIO_2_1 to "── 🎬 Univisium 2:1 (Netflix / 18:9 Modern Cinema) ──"
        )
    }

    groupedPresets.forEach { (ratioPreset, groupHeader) ->
        val visual = getSocialPlatformVisual(ratioPreset)
        val groupResolutions = ForceResolutionPreset.forAspectRatio(ratioPreset)
        val isRatioActive = config.aspectRatioPreset == ratioPreset && !isForceOff

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(visual.accentColor.copy(alpha = if (isRatioActive) 0.16f else 0.08f))
                .clickable { viewModel.updateAspectRatioPreset(ratioPreset) }
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                PlatformLogoTile(
                    iconResId = visual.iconResId,
                    accentColor = visual.accentColor,
                    contentDescription = visual.platformTitle,
                    tileSize = 24.dp,
                    isSelected = isRatioActive
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = groupHeader,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = visual.accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            PremiumBadge(
                text = "${groupResolutions.size} Res",
                accent = visual.accentColor,
                compact = true
            )
        }
        Spacer(modifier = Modifier.height(6.dp))

        groupResolutions.forEach { forceRes ->
            val isResSelected = !isForceOff && activeForceRes == forceRes
            val proFeature = ProFeature.forForceResolution(forceRes)
            val isUnlocked = proFeature == null || ProFeatureManager.isUnlocked(proFeature)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.5.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(if (isResSelected) CardBackground else Color.Transparent)
                    .border(
                        1.dp,
                        if (isResSelected) visual.accentColor else CardBorderColor.copy(alpha = 0.4f),
                        RoundedCornerShape(11.dp)
                    )
                    .clickable {
                        if (proFeature != null && !isUnlocked) {
                            onRequestUnlockProFeature(proFeature) {
                                viewModel.updateForceResolution(forceRes)
                            }
                        } else {
                            viewModel.updateForceResolution(forceRes)
                        }
                    }
                    .padding(vertical = 9.dp, horizontal = 12.dp)
                    .testTag("sheet_force_res_${forceRes.key}"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${forceRes.iconPrefix} ${forceRes.label}",
                            color = if (isResSelected) visual.accentColor else TextPrimary,
                            fontWeight = if (isResSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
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
                                accent = visual.accentColor,
                                compact = true
                            )
                        }
                    }
                    Text(
                        text = "Exact ${forceRes.width}×${forceRes.height} canvas • ${visual.platformSubtitle}",
                        fontSize = 10.5.sp,
                        color = TextSecondary
                    )
                }
                if (isResSelected) {
                    Text("✓", color = visual.accentColor, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(14.dp))
    GradientButton(
        text = "Apply Force Resolution & Framing",
        onClick = onDismiss,
        shape = RoundedCornerShape(12.dp),
        height = 46.dp,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun VideoSpeedBottomSheetContent(
    config: ConversionConfig,
    viewModel: ConversionSettingsViewModel,
    onDismiss: () -> Unit
) {
    Text(
        text = "Video Playback Speed",
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
    )
    Text(
        text = "Adjust video playback speed with automatic pitch-corrected audio sync",
        fontSize = 12.sp,
        color = TextSecondary
    )
    Spacer(modifier = Modifier.height(14.dp))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardBackground)
            .border(1.dp, CardBorderColor, RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Target Playback Speed",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            PremiumBadge(
                text = String.format(Locale.US, "%.2fx", config.videoSpeed),
                accent = PurpleGradientStart,
                compact = false
            )
        }
        Slider(
            value = config.videoSpeed.coerceIn(0.25f, 4.0f),
            onValueChange = { raw ->
                val snapped = (kotlin.math.round(raw * 20f) / 20f).coerceIn(0.25f, 4.0f)
                viewModel.updateVideoSpeed(snapped)
            },
            valueRange = 0.25f..4.0f,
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
            Text("0.25x (Slow-Mo)", fontSize = 10.sp, color = TextSecondary)
            Text("1.0x (Normal)", fontSize = 10.sp, color = TextSecondary)
            Text("4.0x (Timelapse)", fontSize = 10.sp, color = TextSecondary)
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    val speedPresets = listOf(
        Triple(0.25f, "0.25x Ultra Slow Motion", "4x Longer Duration"),
        Triple(0.5f, "0.50x Half Speed Slow-Mo", "2x Longer Duration"),
        Triple(0.75f, "0.75x Cinematic Slow", "Smooth Slowdown"),
        Triple(1.0f, "1.00x Normal Speed (Original)", "Unchanged Timing"),
        Triple(1.25f, "1.25x Brisk Pace", "20% Faster"),
        Triple(1.5f, "1.50x Fast Creator Cut", "33% Shorter"),
        Triple(2.0f, "2.00x Double Speed", "Half Duration"),
        Triple(3.0f, "3.00x Triple Speed Timelapse", "3x Faster"),
        Triple(4.0f, "4.00x Hyperlapse", "4x Faster")
    )

    speedPresets.forEach { (spdVal, title, desc) ->
        val isSel = kotlin.math.abs(config.videoSpeed - spdVal) < 0.01f
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (isSel) CardBackground else Color.Transparent)
                .clickable {
                    viewModel.updateVideoSpeed(spdVal)
                    onDismiss()
                }
                .padding(vertical = 10.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSel) PurpleGradientStart else TextPrimary
                )
                Text(desc, fontSize = 11.sp, color = TextSecondary)
            }
            if (isSel) Text("✓", color = PurpleGradientStart, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AudioSampleRateBottomSheetContent(
    config: ConversionConfig,
    viewModel: ConversionSettingsViewModel,
    onDismiss: () -> Unit,
    onRequestUnlockProFeature: (ProFeature, () -> Unit) -> Unit = { _, action -> action() }
) {
    val supportedRates = AudioSampleRate.supportedFor(config.format, config.audioCodec)
    Text(
        text = "Select Audio Sample Rate",
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
    )
    Text(
        text = "Supported sampling frequencies for ${config.audioCodec.displayName}",
        fontSize = 12.sp,
        color = TextSecondary
    )
    Spacer(modifier = Modifier.height(12.dp))

    supportedRates.forEach { rate ->
        val isSelected = config.audioSampleRateHz == rate.hz
        val proFeature = ProFeature.forAudioSampleRate(rate.hz)
        val isUnlocked = proFeature == null || ProFeatureManager.isUnlocked(proFeature)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (isSelected) CardBackground else Color.Transparent)
                .clickable {
                    if (proFeature != null && !isUnlocked) {
                        onRequestUnlockProFeature(proFeature) {
                            viewModel.updateAudioSampleRateHz(rate.hz)
                            onDismiss()
                        }
                    } else {
                        viewModel.updateAudioSampleRateHz(rate.hz)
                        onDismiss()
                    }
                }
                .padding(vertical = 11.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = rate.label,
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
                            text = rate.badge,
                            accent = PurpleGradientStart,
                            compact = true
                        )
                    }
                }
                Text(
                    text = if (rate.hz == 0) "Preserve original source sample rate" else "Resample audio stream to ${rate.hz} Hz",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }
            if (isSelected) Text("✓", color = PurpleGradientStart, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AudioDspBottomSheetContent(
    config: ConversionConfig,
    viewModel: ConversionSettingsViewModel,
    onDismiss: () -> Unit,
    onRequestUnlockProFeature: (ProFeature, () -> Unit) -> Unit = { _, action -> action() }
) {
    Text(
        text = "Audio Volume & Loudness Normalization",
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
    )
    Text(
        text = "Boost quiet video audio up to 300% or apply EBU R128 broadcast loudness normalization",
        fontSize = 12.sp,
        color = TextSecondary
    )
    Spacer(modifier = Modifier.height(14.dp))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardBackground)
            .border(1.dp, CardBorderColor, RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Audio Volume Gain",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            PremiumBadge(
                text = "${config.audioVolumePercent}%",
                accent = PurpleGradientStart,
                compact = false
            )
        }

        Slider(
            value = config.audioVolumePercent.toFloat().coerceIn(0f, 300f),
            onValueChange = { raw ->
                val snapped = ((raw / 5f).toInt() * 5).coerceIn(0, 300)
                viewModel.updateAudioVolumePercent(snapped)
            },
            valueRange = 0f..300f,
            steps = 0,
            colors = SliderDefaults.colors(
                thumbColor = PurpleGradientStart,
                activeTrackColor = PurpleGradientStart,
                inactiveTrackColor = CardBorderColor
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(50, 100, 150, 200, 300).forEach { pct ->
                val isSel = config.audioVolumePercent == pct
                PremiumChip(
                    text = "$pct%",
                    isSelected = isSel,
                    onClick = { viewModel.updateAudioVolumePercent(pct) },
                    modifier = Modifier.weight(1f),
                    horizontalPadding = 4.dp,
                    compact = true
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    val r128Feature = ProFeature.AUDIO_NORMALIZE_R128
    val isR128Unlocked = ProFeatureManager.isUnlocked(r128Feature)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardBackground)
            .border(1.dp, CardBorderColor, RoundedCornerShape(14.dp))
            .clickable {
                val target = !config.normalizeAudio
                if (target && !isR128Unlocked) {
                    onRequestUnlockProFeature(r128Feature) {
                        viewModel.updateNormalizeAudio(true)
                    }
                } else {
                    viewModel.updateNormalizeAudio(target)
                }
            }
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "EBU R128 Loudness Normalization",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.width(6.dp))
                PremiumBadge(
                    text = if (isR128Unlocked) "UNLOCKED" else "PRO • AD",
                    accent = if (isR128Unlocked) AccentGreen else PurpleGradientStart,
                    compact = true
                )
            }
            Text(
                text = "Balances audio to -16 LUFS broadcast & YouTube loudness standard",
                fontSize = 11.sp,
                color = TextSecondary
            )
        }
        Switch(
            checked = config.normalizeAudio,
            onCheckedChange = { target ->
                if (target && !isR128Unlocked) {
                    onRequestUnlockProFeature(r128Feature) {
                        viewModel.updateNormalizeAudio(true)
                    }
                } else {
                    viewModel.updateNormalizeAudio(target)
                }
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = PurpleGradientStart
            )
        )
    }

    Spacer(modifier = Modifier.height(16.dp))
    GradientButton(
        text = "Done",
        onClick = onDismiss,
        shape = RoundedCornerShape(12.dp),
        height = 46.dp,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun VideoMetadataBottomSheetContent(
    config: ConversionConfig,
    viewModel: ConversionSettingsViewModel,
    onDismiss: () -> Unit
) {
    val meta = config.audioMetadata
    var titleText by remember(meta.title) { mutableStateOf(meta.title) }
    var artistText by remember(meta.artist) { mutableStateOf(meta.artist) }
    var albumText by remember(meta.album) { mutableStateOf(meta.album) }
    var yearText by remember(meta.year) { mutableStateOf(meta.year) }
    var genreText by remember(meta.genre) { mutableStateOf(meta.genre) }
    var commentText by remember(meta.comment) { mutableStateOf(meta.comment) }

    Text(
        text = "Video Metadata & Container Tags",
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
    )
    Text(
        text = "Embed custom title, creator, copyright & description tags or strip source metadata",
        fontSize = 12.sp,
        color = TextSecondary
    )
    Spacer(modifier = Modifier.height(12.dp))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CardBackground)
            .border(1.dp, CardBorderColor, RoundedCornerShape(12.dp))
            .clickable { viewModel.updatePreserveMetadata(!config.preserveMetadata) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = "Preserve Original Source Metadata",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Text(
                text = if (config.preserveMetadata) "Keeps existing container tags unless overridden below" else "Strips all source metadata, GPS & camera tags for privacy",
                fontSize = 11.sp,
                color = TextSecondary
            )
        }
        Switch(
            checked = config.preserveMetadata,
            onCheckedChange = { viewModel.updatePreserveMetadata(it) },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = PurpleGradientStart
            )
        )
    }

    Spacer(modifier = Modifier.height(12.dp))

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = PurpleGradientStart,
        unfocusedBorderColor = CardBorderColor,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = PurpleGradientStart,
        unfocusedLabelColor = TextSecondary
    )

    OutlinedTextField(
        value = titleText,
        onValueChange = { titleText = it },
        label = { Text("Title") },
        singleLine = true,
        colors = textFieldColors,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = artistText,
        onValueChange = { artistText = it },
        label = { Text("Creator / Artist / Author") },
        singleLine = true,
        colors = textFieldColors,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(8.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = albumText,
            onValueChange = { albumText = it },
            label = { Text("Album / Series") },
            singleLine = true,
            colors = textFieldColors,
            modifier = Modifier.weight(1f)
        )
        OutlinedTextField(
            value = yearText,
            onValueChange = { yearText = it },
            label = { Text("Year") },
            singleLine = true,
            colors = textFieldColors,
            modifier = Modifier.width(105.dp)
        )
    }
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = genreText,
        onValueChange = { genreText = it },
        label = { Text("Genre / Category") },
        singleLine = true,
        colors = textFieldColors,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = commentText,
        onValueChange = { commentText = it },
        label = { Text("Comment / Description") },
        singleLine = true,
        colors = textFieldColors,
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(14.dp))
    GradientButton(
        text = "Save Metadata Tags",
        onClick = {
            viewModel.updateVideoMetadata(
                title = titleText,
                artist = artistText,
                album = albumText,
                year = yearText,
                genre = genreText,
                comment = commentText
            )
            onDismiss()
        },
        shape = RoundedCornerShape(12.dp),
        height = 46.dp,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun AudioChannelsBottomSheetContent(
    config: ConversionConfig,
    viewModel: ConversionSettingsViewModel,
    onDismiss: () -> Unit,
    onRequestUnlockProFeature: (ProFeature, () -> Unit) -> Unit = { _, action -> action() }
) {
    val supportedLayouts = AudioChannelLayout.supportedFor(config.format, config.audioCodec)
    val maxChannels = supportedLayouts.maxOfOrNull { it.channelCount } ?: 2
    Text(
        text = "Select Audio Channels",
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
    )
    Text(
        text = "${config.audioCodec.displayName} in ${config.format.extension.uppercase()} supports up to ${if (maxChannels == 8) "7.1 Surround (8ch)" else if (maxChannels == 6) "5.1 Surround (6ch)" else "${maxChannels} Channels"}",
        fontSize = 12.sp,
        color = TextSecondary
    )
    Spacer(modifier = Modifier.height(12.dp))

    supportedLayouts.forEach { layout ->
        val isSelected = config.audioChannelLayout == layout
        val proFeature = ProFeature.forAudioChannels(layout)
        val isUnlocked = proFeature == null || ProFeatureManager.isUnlocked(proFeature)
        val chDesc = when (layout) {
            AudioChannelLayout.ORIGINAL -> "Preserve original source channel count & speaker layout"
            AudioChannelLayout.MONO_1_0 -> "Single center speaker channel (1.0 Mono)"
            AudioChannelLayout.STEREO_2_0 -> "Standard Left + Right stereo speaker mix (2.0)"
            AudioChannelLayout.SURROUND_2_1 -> "Stereo + Low Frequency Subwoofer (2.1)"
            AudioChannelLayout.QUAD_4_0 -> "Front L/R + Rear L/R quadraphonic surround (4.0)"
            AudioChannelLayout.SURROUND_5_0 -> "Front L/C/R + Rear L/R surround (5.0)"
            AudioChannelLayout.SURROUND_5_1 -> "Home Theater 5.1 Surround Sound (6 Channels)"
            AudioChannelLayout.SURROUND_6_1 -> "Extended 6.1 Surround Sound (7 Channels)"
            AudioChannelLayout.SURROUND_7_1 -> "Cinema Master 7.1 Surround Sound (8 Channels)"
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (isSelected) CardBackgroundElevated else Color.Transparent)
                .clickable {
                    if (proFeature != null && !isUnlocked) {
                        onRequestUnlockProFeature(proFeature) {
                            viewModel.updateAudioChannelLayout(layout)
                            onDismiss()
                        }
                    } else {
                        viewModel.updateAudioChannelLayout(layout)
                        onDismiss()
                    }
                }
                .padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = layout.displayName,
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
                            text = if (layout.channelCount == 0) "AUTO" else "${layout.channelCount}CH",
                            accent = PurpleGradientStart,
                            compact = true
                        )
                    }
                }
                Text(chDesc, fontSize = 11.sp, color = TextSecondary)
            }
            if (isSelected) Text("✓", color = PurpleGradientStart, fontWeight = FontWeight.Bold)
        }
    }
}
