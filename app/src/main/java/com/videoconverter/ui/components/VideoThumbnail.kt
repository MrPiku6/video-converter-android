package com.videoconverter.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.request.videoFrameMillis
import com.videoconverter.ui.theme.CardBackgroundElevated
import com.videoconverter.ui.theme.PurpleGradientStart
import com.videoconverter.util.TimeUtils

@Composable
fun VideoThumbnail(
    videoUriOrPath: Any?,
    modifier: Modifier = Modifier,
    durationMs: Long? = null,
    isSelected: Boolean = false,
    showSelectionCircle: Boolean = false,
    showPlayOverlay: Boolean = false,
    cornerRadius: Dp = 14.dp
) {
    val context = LocalContext.current

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(CardBackgroundElevated)
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(videoUriOrPath)
                .videoFrameMillis(1000)
                .crossfade(true)
                .build(),
            contentDescription = "Video Thumbnail",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Center play overlay if requested
        if (showPlayOverlay) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.5f))
                    .align(Alignment.Center),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Selection circle at top right
        if (showSelectionCircle) {
            Box(
                modifier = Modifier
                    .padding(8.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) PurpleGradientStart else Color.Black.copy(alpha = 0.4f))
                    .border(1.5.dp, if (isSelected) PurpleGradientStart else Color.White.copy(alpha = 0.8f), CircleShape)
                    .align(Alignment.TopEnd),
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
        }

        // Duration badge at bottom right
        if (durationMs != null && durationMs > 0) {
            Box(
                modifier = Modifier
                    .padding(6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.75f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .align(Alignment.BottomEnd)
            ) {
                Text(
                    text = TimeUtils.formatDuration(durationMs),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
