package com.videoconverter.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/*
 * The aspect-ratio frame icons are vector drawables designed for a dark backdrop:
 * a white glyph with coloured accents. On a light surface the white glyph disappears,
 * so every icon sits on a dark tile instead. The tile is the same in both themes,
 * and its ring and soft glow carry the ratio's own accent colour.
 */
@Composable
fun PlatformLogoTile(
    iconResId: Int,
    accentColor: Color,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tileSize: Dp = 34.dp,
    isSelected: Boolean = false
) {
    val shape = RoundedCornerShape(tileSize * 0.3f)
    val ring = if (isSelected) Color.White.copy(alpha = 0.55f) else accentColor.copy(alpha = 0.55f)

    Box(
        modifier = modifier
            .size(tileSize)
            .shadow(
                elevation = 4.dp,
                shape = shape,
                ambientColor = accentColor.copy(alpha = 0.35f),
                spotColor = accentColor.copy(alpha = 0.45f)
            )
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFF1E2640), Color(0xFF0A0E1A))))
            .border(1.dp, ring, shape),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = iconResId),
            contentDescription = contentDescription,
            modifier = Modifier.size(tileSize * 0.64f)
        )
    }
}
