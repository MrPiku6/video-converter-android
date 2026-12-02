package com.videoconverter.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Primary Gradient Colors (Vibrant Electric Violet to Cyber Cyan)
val PurpleGradientStart = Color(0xFF8B5CF6)
val PurpleGradientMiddle = Color(0xFF6366F1)
val BlueGradientEnd = Color(0xFF06B6D4)

// Signature Multi-Stop Gradients
val PrimaryGradient = Brush.linearGradient(
    listOf(PurpleGradientStart, PurpleGradientMiddle, BlueGradientEnd)
)

val PrimaryGradientVertical = Brush.verticalGradient(
    listOf(PurpleGradientStart, PurpleGradientMiddle, BlueGradientEnd)
)

val HeroCardGradient = Brush.linearGradient(
    listOf(Color(0xFF7C3AED), Color(0xFF4F46E5), Color(0xFF0284C7))
)

// Feature & Tool Gradients
val TrimGradient = Brush.linearGradient(listOf(Color(0xFFF43F5E), Color(0xFFFB7185)))
val CompressGradient = Brush.linearGradient(listOf(Color(0xFF06B6D4), Color(0xFF38BDF8)))
val MergeVideoGradient = Brush.linearGradient(listOf(Color(0xFF10B981), Color(0xFF34D399)))
val BatchGradient = Brush.linearGradient(listOf(Color(0xFFF59E0B), Color(0xFFFB923C)))
val AudioConverterGradient = Brush.linearGradient(listOf(Color(0xFFEC4899), Color(0xFF8B5CF6)))
val AudioGradient = Brush.linearGradient(listOf(Color(0xFF8B5CF6), Color(0xFFA855F7)))
val MergeAudioGradient = Brush.linearGradient(listOf(Color(0xFF3B82F6), Color(0xFF06B6D4)))
val GoldGradient = Brush.linearGradient(listOf(Color(0xFFFFB703), Color(0xFFFB8500)))

// Accents
val AccentGreen = Color(0xFF10B981)
val AccentRed = Color(0xFFF43F5E)
val AccentOrange = Color(0xFFF59E0B)
val AccentCyan = Color(0xFF06B6D4)
val AccentPurple = Color(0xFF8B5CF6)
val AccentGold = Color(0xFFFFB703)

// Static Base Palette for Dark
val BackgroundDarkRaw = Color(0xFF080A12)
val SurfaceDarkRaw = Color(0xFF0E1220)
val CardBackgroundDarkRaw = Color(0xFF13182A)
val CardBackgroundElevatedDarkRaw = Color(0xFF1A223B)
val CardBorderColorDarkRaw = Color(0x30818CF8)
val CardBorderGlowDarkRaw = Color(0x758B5CF6)
val DividerColorDarkRaw = Color(0x1AFFFFFF)
val TextPrimaryDarkRaw = Color(0xFFFFFFFF)
val TextSecondaryDarkRaw = Color(0xFF94A3B8)
val TextTertiaryDarkRaw = Color(0xFF64748B)

// Static Base Palette for Light
val BackgroundLight = Color(0xFFF8FAFC)
val SurfaceLight = Color(0xFFFFFFFF)
val CardBackgroundLight = Color(0xFFFFFFFF)
val CardBackgroundElevatedLight = Color(0xFFF8FAFC)
val TextPrimaryLight = Color(0xFF0F172A)
val TextSecondaryLight = Color(0xFF475569)
val TextTertiaryLight = Color(0xFF64748B)
val CardBorderColorLight = Color(0xFFE2E8F0)
val CardBorderGlowLight = Color(0x308B5CF6)
val DividerColorLight = Color(0x140F172A)

// Theme-Aware Dynamic Gradients
val CardGradient: Brush
    @Composable
    get() = if (LocalThemeIsDark.current) {
        Brush.linearGradient(listOf(Color(0xFF161B2E), Color(0xFF0E1322)))
    } else {
        Brush.linearGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF8FAFC)))
    }

val CardGlassGradient: Brush
    @Composable
    get() = if (LocalThemeIsDark.current) {
        Brush.verticalGradient(
            listOf(Color(0xFF1E2742).copy(alpha = 0.85f), Color(0xFF121728).copy(alpha = 0.95f))
        )
    } else {
        Brush.verticalGradient(
            listOf(Color(0xFFFFFFFF).copy(alpha = 0.98f), Color(0xFFF8FAFC).copy(alpha = 0.98f))
        )
    }

// Theme-Aware Dynamic Colors
val BackgroundDark: Color
    @Composable
    get() = if (LocalThemeIsDark.current) BackgroundDarkRaw else BackgroundLight

val SurfaceDark: Color
    @Composable
    get() = if (LocalThemeIsDark.current) SurfaceDarkRaw else SurfaceLight

val CardBackground: Color
    @Composable
    get() = if (LocalThemeIsDark.current) CardBackgroundDarkRaw else CardBackgroundLight

val CardBackgroundElevated: Color
    @Composable
    get() = if (LocalThemeIsDark.current) CardBackgroundElevatedDarkRaw else CardBackgroundElevatedLight

val CardBorderColor: Color
    @Composable
    get() = if (LocalThemeIsDark.current) CardBorderColorDarkRaw else CardBorderColorLight

val CardBorderGlow: Color
    @Composable
    get() = if (LocalThemeIsDark.current) CardBorderGlowDarkRaw else CardBorderGlowLight

val DividerColor: Color
    @Composable
    get() = if (LocalThemeIsDark.current) DividerColorDarkRaw else DividerColorLight

// Theme-Aware Dynamic Text Colors
val TextPrimary: Color
    @Composable
    get() = if (LocalThemeIsDark.current) TextPrimaryDarkRaw else TextPrimaryLight

val TextSecondary: Color
    @Composable
    get() = if (LocalThemeIsDark.current) TextSecondaryDarkRaw else TextSecondaryLight

val TextTertiary: Color
    @Composable
    get() = if (LocalThemeIsDark.current) TextTertiaryDarkRaw else TextTertiaryLight
