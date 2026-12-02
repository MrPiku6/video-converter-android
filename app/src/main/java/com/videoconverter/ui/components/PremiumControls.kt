package com.videoconverter.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.videoconverter.ui.theme.LocalThemeIsDark
import com.videoconverter.ui.theme.PrimaryGradient
import com.videoconverter.ui.theme.PurpleGradientStart
import com.videoconverter.ui.theme.TextPrimary
import kotlinx.coroutines.launch

/*
 * Premium control kit shared by badges, chips and small action buttons.
 * Design rules: capsule shapes, surfaces lit from above (brighter hairline on
 * the top edge), accent tints that match the feature they belong to, a soft
 * glow on selected states, and a springy press response.
 */

/** Theme-aware fill for neutral pills and buttons. */
fun premiumSurfaceBrush(isDark: Boolean): Brush =
    if (isDark) {
        Brush.verticalGradient(listOf(Color(0xFF1D2644), Color(0xFF121829)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF2F5F9)))
    }

/** Hairline stroke that catches light at the top edge and fades toward the bottom. */
fun premiumHairlineBrush(isDark: Boolean): Brush =
    if (isDark) {
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.06f)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFE2E8F0), Color(0xFFCFD8E3)))
    }

enum class PremiumBadgeStyle {
    /** Accent-tinted, for feature and status tags. */
    Tinted,

    /** Translucent white, for use on gradient or hero backgrounds. */
    Glass,

    /** Neutral surface with theme text, for informational chips. */
    Neutral
}

private class PremiumBadgePalette(
    val fill: Brush,
    val stroke: Brush,
    val content: Color
)

private fun premiumMix(from: Color, toward: Color, fraction: Float): Color =
    Color(
        red = from.red + (toward.red - from.red) * fraction,
        green = from.green + (toward.green - from.green) * fraction,
        blue = from.blue + (toward.blue - from.blue) * fraction,
        alpha = from.alpha
    )

private fun premiumBadgePalette(
    style: PremiumBadgeStyle,
    accent: Color,
    isDark: Boolean
): PremiumBadgePalette = when (style) {
    PremiumBadgeStyle.Tinted -> PremiumBadgePalette(
        fill = Brush.horizontalGradient(
            listOf(
                accent.copy(alpha = if (isDark) 0.30f else 0.16f),
                accent.copy(alpha = if (isDark) 0.10f else 0.05f)
            )
        ),
        stroke = Brush.linearGradient(
            listOf(
                accent.copy(alpha = if (isDark) 0.70f else 0.45f),
                accent.copy(alpha = 0.12f)
            )
        ),
        content = if (isDark) {
            premiumMix(accent, Color.White, 0.30f)
        } else {
            premiumMix(accent, Color(0xFF0F172A), 0.22f)
        }
    )
    PremiumBadgeStyle.Glass -> PremiumBadgePalette(
        fill = Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.26f), Color.White.copy(alpha = 0.10f))
        ),
        stroke = Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.12f))
        ),
        content = Color.White
    )
    PremiumBadgeStyle.Neutral -> PremiumBadgePalette(
        fill = premiumSurfaceBrush(isDark),
        stroke = premiumHairlineBrush(isDark),
        content = if (isDark) Color.White else Color(0xFF0F172A)
    )
}

/**
 * Small capsule label for feature, format and status tags.
 * Use [compact] for dense rows and thumbnails.
 */
@Composable
fun PremiumBadge(
    text: String,
    modifier: Modifier = Modifier,
    accent: Color = PurpleGradientStart,
    style: PremiumBadgeStyle = PremiumBadgeStyle.Tinted,
    icon: ImageVector? = null,
    iconTint: Color? = null,
    compact: Boolean = false
) {
    val isDark = LocalThemeIsDark.current
    val palette = premiumBadgePalette(style = style, accent = accent, isDark = isDark)
    val shape = RoundedCornerShape(percent = 50)

    Row(
        modifier = modifier
            .clip(shape)
            .background(palette.fill)
            .border(1.dp, palette.stroke, shape)
            .padding(
                horizontal = if (compact) 6.dp else 9.dp,
                vertical = if (compact) 2.dp else 4.dp
            ),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint ?: palette.content,
                modifier = Modifier.size(if (compact) 10.dp else 12.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
        }
        Text(
            text = text,
            fontSize = if (compact) 10.sp else 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.content,
            letterSpacing = 0.1.sp,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Selectable capsule chip for filters, presets and segmented choices.
 * The selected state uses the brand gradient with a soft violet glow.
 */
@Composable
fun PremiumChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    leadingIcon: ImageVector? = null,
    horizontalPadding: Dp? = null
) {
    val isDark = LocalThemeIsDark.current
    val shape = RoundedCornerShape(percent = 50)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "PremiumChipPress"
    )

    val fill: Brush = if (isSelected) PrimaryGradient else premiumSurfaceBrush(isDark)
    val strokeBrush: Brush = if (isSelected) {
        Brush.linearGradient(listOf(Color.White.copy(alpha = 0.50f), Color.White.copy(alpha = 0.10f)))
    } else {
        premiumHairlineBrush(isDark)
    }
    val lift: Modifier = when {
        isSelected -> Modifier.shadow(
            elevation = 10.dp,
            shape = shape,
            ambientColor = PurpleGradientStart.copy(alpha = 0.45f),
            spotColor = PurpleGradientStart.copy(alpha = 0.60f)
        )
        !isDark -> Modifier.shadow(
            elevation = 2.dp,
            shape = shape,
            ambientColor = Color(0x140F172A),
            spotColor = Color(0x1F0F172A)
        )
        else -> Modifier
    }
    val contentColor = if (isSelected) Color.White else TextPrimary

    Box(
        modifier = modifier
            .scale(pressScale)
            .then(lift)
            .clip(shape)
            .background(fill)
            .border(1.dp, strokeBrush, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .height(if (compact) 30.dp else 36.dp)
            .padding(horizontal = horizontalPadding ?: if (compact) 12.dp else 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(if (compact) 12.dp else 14.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = text,
                fontSize = if (compact) 11.sp else 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = contentColor,
                letterSpacing = 0.1.sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Pill button with a leading icon, for secondary actions such as Reset.
 * The icon makes one full turn on tap, so the reset reads as an action.
 */
@Composable
fun PremiumActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    accent: Color? = null,
    contentDescription: String? = null
) {
    val isDark = LocalThemeIsDark.current
    val shape = RoundedCornerShape(percent = 50)
    val scope = rememberCoroutineScope()
    val spin = remember { Animatable(0f) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "PremiumActionPress"
    )

    if (accent != null) {
        val palette = premiumBadgePalette(style = PremiumBadgeStyle.Tinted, accent = accent, isDark = isDark)
        Row(
            modifier = modifier
                .scale(pressScale)
                .clip(shape)
                .background(palette.fill)
                .border(1.dp, palette.stroke, shape)
                .height(34.dp)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
                .padding(start = 11.dp, end = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = palette.content,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDark) Color.White else Color(0xFF0F172A),
                letterSpacing = 0.1.sp,
                maxLines = 1,
                softWrap = false
            )
            if (trailingIcon != null) {
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = palette.content,
                    modifier = Modifier.size(11.dp)
                )
            }
        }
    } else {
        Row(
            modifier = modifier
                .scale(pressScale)
                .then(
                    if (isDark) {
                        Modifier
                    } else {
                        Modifier.shadow(
                            elevation = 2.dp,
                            shape = shape,
                            ambientColor = Color(0x140F172A),
                            spotColor = Color(0x1F0F172A)
                        )
                    }
                )
                .clip(shape)
                .background(premiumSurfaceBrush(isDark))
                .border(1.dp, premiumHairlineBrush(isDark), shape)
                .height(34.dp)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = {
                        if (icon != null) {
                            scope.launch {
                                spin.animateTo(
                                    targetValue = spin.value + 360f,
                                    animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
                                )
                            }
                        }
                        onClick()
                    }
                )
                .padding(start = if (icon != null) 6.dp else 13.dp, end = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(
                            if (isDark) Color.White.copy(alpha = 0.10f) else PurpleGradientStart.copy(alpha = 0.12f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = contentDescription,
                        tint = if (isDark) Color.White.copy(alpha = 0.85f) else PurpleGradientStart,
                        modifier = Modifier
                            .size(13.dp)
                            .graphicsLayer { rotationZ = spin.value }
                    )
                }
                Spacer(modifier = Modifier.width(7.dp))
            }
            Text(
                text = text,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isDark) Color.White.copy(alpha = 0.92f) else Color(0xFF334155),
                letterSpacing = 0.1.sp,
                maxLines = 1,
                softWrap = false
            )
            if (trailingIcon != null) {
                Spacer(modifier = Modifier.width(7.dp))
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = if (isDark) Color.White.copy(alpha = 0.6f) else Color(0xFF64748B),
                    modifier = Modifier.size(11.dp)
                )
            }
        }
    }
}

/** Square icon button with the same surface, hairline and press response. */
@Composable
fun PremiumIconButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    boxSize: Dp = 32.dp,
    contentDescription: String? = null
) {
    val isDark = LocalThemeIsDark.current
    val shape = RoundedCornerShape(11.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "PremiumIconPress"
    )

    Box(
        modifier = modifier
            .size(boxSize)
            .scale(pressScale)
            .clip(shape)
            .background(premiumSurfaceBrush(isDark))
            .border(1.dp, premiumHairlineBrush(isDark), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isDark) Color.White else Color(0xFF0F172A),
            modifier = Modifier.size(16.dp)
        )
    }
}
