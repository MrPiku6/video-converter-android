package com.videoconverter.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.SurroundSound
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.videoconverter.data.model.OutputFormat
import com.videoconverter.ui.theme.AccentCyan
import com.videoconverter.ui.theme.AccentGold
import com.videoconverter.ui.theme.AccentGreen
import com.videoconverter.ui.theme.BlueGradientEnd
import com.videoconverter.ui.theme.CardBackground
import com.videoconverter.ui.theme.CardBackgroundElevated
import com.videoconverter.ui.theme.CardBorderColor
import com.videoconverter.ui.theme.PurpleGradientStart
import com.videoconverter.ui.theme.TextPrimary
import com.videoconverter.ui.theme.TextSecondary

@Composable
fun PremiumFormatTile(
    format: OutputFormat,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accentColor = when (format) {
        OutputFormat.MP4, OutputFormat.M4A -> PurpleGradientStart
        OutputFormat.MKV, OutputFormat.OPUS -> AccentCyan
        OutputFormat.MOV, OutputFormat.AAC -> AccentGold
        OutputFormat.FLAC, OutputFormat.WAV, OutputFormat.AIFF -> AccentGreen
        OutputFormat.AC3, OutputFormat.EAC3 -> Color(0xFF38BDF8)
        OutputFormat.MP3 -> Color(0xFFEC4899)
        else -> BlueGradientEnd
    }

    val badgeLabel = when (format) {
        OutputFormat.MP4 -> "UNIVERSAL"
        OutputFormat.MKV -> "MULTI-TRACK"
        OutputFormat.MOV -> "APPLE PRO"
        OutputFormat.AVI -> "CLASSIC"
        OutputFormat.WEBM -> "WEB HD"
        OutputFormat.MP3 -> "UNIVERSAL"
        OutputFormat.M4A -> "APPLE AAC"
        OutputFormat.AAC -> "7.1CH READY"
        OutputFormat.FLAC -> "LOSSLESS"
        OutputFormat.WAV -> "UNCOMPRESSED"
        OutputFormat.AIFF -> "STUDIO PCM"
        OutputFormat.OPUS -> "ULTRA HI-FI"
        OutputFormat.OGG -> "7.1 VORBIS"
        OutputFormat.AC3 -> "DOLBY 5.1"
        OutputFormat.EAC3 -> "DOLBY+ 7.1"
        OutputFormat.WMA -> "WINDOWS"
    }

    val formatIcon = when {
        format == OutputFormat.FLAC || format == OutputFormat.WAV || format == OutputFormat.AIFF -> Icons.Default.HighQuality
        format == OutputFormat.AC3 || format == OutputFormat.EAC3 -> Icons.Default.SurroundSound
        format == OutputFormat.OPUS || format == OutputFormat.OGG -> Icons.Default.GraphicEq
        format == OutputFormat.M4A || format == OutputFormat.MP3 -> Icons.Default.Album
        format.isAudioOnly -> Icons.Default.Audiotrack
        format == OutputFormat.MKV || format == OutputFormat.MOV -> Icons.Default.Movie
        else -> Icons.Default.VideoFile
    }

    val borderBrush = if (isSelected) {
        Brush.linearGradient(listOf(accentColor, BlueGradientEnd))
    } else {
        Brush.linearGradient(listOf(CardBorderColor, CardBorderColor))
    }

    val bgBrush = if (isSelected) {
        Brush.verticalGradient(
            listOf(
                accentColor.copy(alpha = 0.24f),
                CardBackgroundElevated
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                CardBackgroundElevated.copy(alpha = 0.7f),
                CardBackground
            )
        )
    }

    val titleColor by animateColorAsState(
        targetValue = if (isSelected) TextPrimary else TextPrimary.copy(alpha = 0.9f),
        animationSpec = tween(200),
        label = "FormatTitleColor"
    )

    Box(
        modifier = modifier
            .width(108.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(bgBrush)
            .border(
                width = if (isSelected) 1.8.dp else 1.dp,
                brush = borderBrush,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Row: Custom Emblem + Active Checkmark or Extension Pill
            Row(
                modifier = Modifier.width(84.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(
                            if (isSelected) {
                                Brush.linearGradient(listOf(accentColor, BlueGradientEnd))
                            } else {
                                Brush.linearGradient(
                                    listOf(
                                        accentColor.copy(alpha = 0.16f),
                                        accentColor.copy(alpha = 0.08f)
                                    )
                                )
                            }
                        )
                        .border(
                            1.dp,
                            if (isSelected) Color.White.copy(alpha = 0.35f) else accentColor.copy(alpha = 0.3f),
                            RoundedCornerShape(11.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = formatIcon,
                        contentDescription = format.displayName,
                        tint = if (isSelected) Color.White else accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Selected",
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    PremiumBadge(
                        text = ".${format.extension}",
                        style = PremiumBadgeStyle.Neutral,
                        compact = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Format Name
            Text(
                text = format.displayName,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = titleColor,
                letterSpacing = 0.2.sp,
                maxLines = 1,
                softWrap = false
            )

            Spacer(modifier = Modifier.height(3.dp))

            // Capability Micro-Badge
            PremiumBadge(
                text = badgeLabel,
                accent = if (isSelected) accentColor else TextSecondary,
                compact = true
            )
        }
    }
}
