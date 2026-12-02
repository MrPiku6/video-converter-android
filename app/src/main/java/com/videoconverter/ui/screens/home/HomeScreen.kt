package com.videoconverter.ui.screens.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMerge
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.videoconverter.ui.components.GradientCard
import com.videoconverter.ui.components.PremiumBadge
import com.videoconverter.ui.components.PremiumBadgeStyle
import com.videoconverter.ui.components.QuickToolCard
import com.videoconverter.ui.components.SectionHeader
import com.videoconverter.ui.theme.AccentCyan
import com.videoconverter.ui.theme.AccentGold
import com.videoconverter.ui.theme.AccentGreen
import com.videoconverter.ui.theme.AccentOrange
import com.videoconverter.ui.theme.AccentRed
import com.videoconverter.ui.theme.AudioConverterGradient
import com.videoconverter.ui.theme.AudioGradient
import com.videoconverter.ui.theme.BackgroundDark
import com.videoconverter.ui.theme.BatchGradient
import com.videoconverter.ui.theme.CardBackgroundElevated
import com.videoconverter.ui.theme.CardBorderColor
import com.videoconverter.ui.theme.CardGlassGradient
import com.videoconverter.ui.theme.CompressGradient
import com.videoconverter.ui.theme.GoldGradient
import com.videoconverter.ui.theme.HeroCardGradient
import com.videoconverter.ui.theme.LocalThemeIsDark
import com.videoconverter.ui.theme.MergeAudioGradient
import com.videoconverter.ui.theme.MergeVideoGradient
import com.videoconverter.ui.theme.PurpleGradientStart
import com.videoconverter.ui.theme.TextPrimary
import com.videoconverter.ui.theme.TextSecondary
import com.videoconverter.ui.theme.TrimGradient

@Composable
fun HomeScreen(
    onNavigateToSelectVideo: (mode: String) -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToFeatures: () -> Unit
) {
    // Ambient pulsing animation for the hero card action button
    val infiniteTransition = rememberInfiniteTransition(label = "HeroButtonPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.32f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "PulseScale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.38f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "PulseAlpha"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .statusBarsPadding()
    ) {
        // 1. Header Bar: Logo, Title, Luxury PRO Badge, Settings
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.5.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_logo),
                            contentDescription = "Logo",
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = "Video Converter",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                            letterSpacing = (-0.3).sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Ultra-Fast • 7.1 Surround",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Golden Luxury PRO Badge
                    Box(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(RoundedCornerShape(17.dp))
                            .background(GoldGradient)
                            .clickable { onNavigateToFeatures() }
                            .padding(horizontal = 10.dp)
                            .testTag("pro_features_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = "Pro",
                                tint = Color(0xFF3E1A00),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "PRO",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF3E1A00),
                                letterSpacing = 0.5.sp
                            )
                        }
                    }

                    // Luxury Circular Settings Icon Button
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(CardBackgroundElevated)
                            .border(1.dp, CardBorderColor, CircleShape)
                            .clickable { onNavigateToSettings() }
                            .testTag("home_settings_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // 2. Compact Ultra-Premium "Select Video to Convert" Hero Card
        item {
            Spacer(modifier = Modifier.height(2.dp))
            GradientCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("hero_select_video_card"),
                shape = RoundedCornerShape(22.dp),
                backgroundBrush = HeroCardGradient,
                border = BorderStroke(
                    1.2.dp,
                    Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.45f),
                            Color.White.copy(alpha = 0.12f),
                            Color(0x6006B6D4)
                        )
                    )
                ),
                onClick = { onNavigateToSelectVideo("convert") }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                    ) {
                        // Glass chip with hardware acceleration status
                        PremiumBadge(
                            text = "GPU & FFmpeg • 4K UHD",
                            style = PremiumBadgeStyle.Glass,
                            icon = Icons.Default.Bolt,
                            iconTint = AccentGold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Select Video to Convert",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            letterSpacing = (-0.3).sp
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = "Convert format, codec, resolution & bitrate",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Format pills row
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf("MP4", "MKV", "MOV", "AVI", "WEBM").forEach { fmt ->
                                PremiumBadge(
                                    text = fmt,
                                    style = PremiumBadgeStyle.Glass,
                                    compact = true
                                )
                            }
                        }
                    }

                    // Glowing Pulsing Action Button on the right
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(62.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .scale(pulseScale)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = pulseAlpha))
                        )

                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Select Video",
                                    tint = PurpleGradientStart,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Video Tools Section Header
        item {
            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader(
                title = "Video Tools",
                actionText = "All Features",
                onActionClick = onNavigateToFeatures
            )
        }

        // 4. Video Tools 2x2 Grid (Trim Video, Compress, Merge Video, Batch Convert)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    QuickToolCard(
                        title = "Trim Video",
                        subtitle = "Cut & crop unwanted parts",
                        icon = Icons.Default.ContentCut,
                        iconGradient = TrimGradient,
                        badgeText = "Fast",
                        badgeAccent = AccentRed,
                        onClick = { onNavigateToSelectVideo("trim") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_trim_video")
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    QuickToolCard(
                        title = "Compress",
                        subtitle = "Reduce size up to 85%",
                        icon = Icons.Default.Layers,
                        iconGradient = CompressGradient,
                        badgeText = "Save MB",
                        badgeAccent = AccentCyan,
                        onClick = { onNavigateToSelectVideo("compress") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_compress_video")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    QuickToolCard(
                        title = "Merge Video",
                        subtitle = "Combine multiple clips",
                        icon = Icons.AutoMirrored.Filled.CallMerge,
                        iconGradient = MergeVideoGradient,
                        badgeText = "Join",
                        badgeAccent = AccentGreen,
                        onClick = { onNavigateToSelectVideo("merge_video") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_merge_video")
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    QuickToolCard(
                        title = "Batch Convert",
                        subtitle = "Process multiple files",
                        icon = Icons.Default.DynamicFeed,
                        iconGradient = BatchGradient,
                        badgeText = "Multi",
                        badgeAccent = AccentOrange,
                        onClick = { onNavigateToSelectVideo("batch") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_batch_convert")
                    )
                }
            }
        }

        // 5. Audio Tools Section Header (Below Video Tools)
        item {
            Spacer(modifier = Modifier.height(18.dp))
            SectionHeader(
                title = "Audio Tools",
                actionText = "7.1 Surround • Studio",
                onActionClick = { onNavigateToSelectVideo("audio_converter") }
            )
        }

        // 6. Audio Tools Grid (Audio Converter Featured + Extract Audio & Merge Audio)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                // Featured Studio Audio Converter Banner Card
                val isDark = LocalThemeIsDark.current
                GradientCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tool_audio_converter"),
                    shape = RoundedCornerShape(20.dp),
                    backgroundBrush = CardGlassGradient,
                    onClick = { onNavigateToSelectVideo("audio_converter") }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(15.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(AudioConverterGradient)
                                    .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.GraphicEq,
                                    contentDescription = "Audio Converter",
                                    tint = Color.White,
                                    modifier = Modifier.size(25.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Audio Converter",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    PremiumBadge(
                                        text = "7.1Ch • Hi-Res",
                                        accent = PurpleGradientStart,
                                        compact = true
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "Format, Codec, CBR/VBR, 7.1Ch, Sample Rate, Speed, Volume & Tags",
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (isDark) Color.White.copy(alpha = 0.06f) else Color(0x0A000000)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Open Audio Converter",
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Extract Audio & Merge Audio side-by-side
                Row(modifier = Modifier.fillMaxWidth()) {
                    QuickToolCard(
                        title = "Extract Audio",
                        subtitle = "Rip MP3, FLAC, WAV from video",
                        icon = Icons.Default.Audiotrack,
                        iconGradient = AudioGradient,
                        badgeText = "High-Res",
                        onClick = { onNavigateToSelectVideo("audio") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_extract_audio")
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    QuickToolCard(
                        title = "Merge Audio",
                        subtitle = "Join multiple audio tracks",
                        icon = Icons.AutoMirrored.Filled.CallMerge,
                        iconGradient = MergeAudioGradient,
                        badgeText = "Multi-Track",
                        onClick = { onNavigateToSelectVideo("merge_audio") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_merge_audio")
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
