package com.videoconverter.ui.screens.features

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.CallMerge
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.SurroundSound
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.videoconverter.ui.components.GradientCard
import com.videoconverter.ui.theme.BackgroundDark
import com.videoconverter.ui.theme.CardGlassGradient
import com.videoconverter.ui.theme.PurpleGradientStart
import com.videoconverter.ui.theme.TextPrimary
import com.videoconverter.ui.theme.TextSecondary

@Composable
fun FeaturesOverviewScreen(
    onBack: () -> Unit
) {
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
            // Top App Bar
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

            Spacer(modifier = Modifier.height(12.dp))

            // Center App Icon & Branding
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_logo),
                    contentDescription = null,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(20.dp))
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Video Converter",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Ultra-Fast • 7.1 Surround • Studio Engine",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Feature Cards List
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FeatureCard(
                    icon = Icons.Default.VideoFile,
                    title = "Convert to MP4, MKV, AVI, MOV, WEBM",
                    description = "Support for H.264, H.265/HEVC, VP9, MPEG-4 & Lossless Stream Copy"
                )

                FeatureCard(
                    icon = Icons.Default.GraphicEq,
                    title = "Studio Audio Converter (CBR & VBR)",
                    description = "Convert to MP3, M4A, AAC, FLAC, WAV, OPUS, OGG, AC3, E-AC3, AIFF & WMA with 16/24/32-bit depth"
                )

                FeatureCard(
                    icon = Icons.Default.SurroundSound,
                    title = "Up to 7.1 Surround Sound & 192 kHz",
                    description = "Configure Mono, Stereo, Quad, 5.1, 6.1, or 7.1 Surround (8ch) & sample rates up to 192,000 Hz"
                )

                FeatureCard(
                    icon = Icons.Default.Album,
                    title = "Complete Audio Metadata & Cover Art",
                    description = "Edit Title, Artist, Album, Year, Track/Disc No, Genre, Composer, Lyrics & embed cover artwork"
                )

                FeatureCard(
                    icon = Icons.AutoMirrored.Filled.CallMerge,
                    title = "Merge Video & Merge Audio Studio",
                    description = "Combine multiple video clips or audio tracks in custom sequence"
                )

                FeatureCard(
                    icon = Icons.Default.Layers,
                    title = "Compress Videos & CRF Tuning",
                    description = "Save up to 85% space while preserving visual clarity"
                )

                FeatureCard(
                    icon = Icons.Default.Speed,
                    title = "Custom Frame Rate (FPS), Speed & Volume",
                    description = "Convert up to 240 FPS, adjust tempo (0.25x–4.0x), & amplify volume up to 300%"
                )

                FeatureCard(
                    icon = Icons.Default.ContentCut,
                    title = "Precision Trim for Video & Audio",
                    description = "Cut and keep only the exact segment you need"
                )

                FeatureCard(
                    icon = Icons.Default.Audiotrack,
                    title = "Extract Audio from Any Video",
                    description = "Rip lossless FLAC/WAV or high-bitrate MP3/AAC directly from video"
                )

                FeatureCard(
                    icon = Icons.Default.Translate,
                    title = "Multi-Track Audio & Languages",
                    description = "Select specific audio streams, add external audio, & set ISO language tags"
                )

                FeatureCard(
                    icon = Icons.Default.Subtitles,
                    title = "Subtitles & Hardsub Burn-In",
                    description = "Add external subtitles (.srt/.ass), burn into video, or strip tracks"
                )

                FeatureCard(
                    icon = Icons.Default.DynamicFeed,
                    title = "Batch Conversion",
                    description = "Convert multiple video or audio files at once effortlessly"
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Bottom "Powered by FFmpeg" Badge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Memory,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Powered by FFmpeg Studio Engine",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun FeatureCard(
    icon: ImageVector,
    title: String,
    description: String
) {
    GradientCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        backgroundBrush = CardGlassGradient
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x228B5CF6))
                    .border(1.dp, Color(0x358B5CF6), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = PurpleGradientStart,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = description,
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }
    }
}
