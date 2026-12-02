package com.videoconverter.ui.screens.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.videoconverter.ui.theme.AccentCyan
import com.videoconverter.ui.theme.AccentGreen
import com.videoconverter.ui.theme.BackgroundDarkRaw
import com.videoconverter.ui.theme.BlueGradientEnd
import com.videoconverter.ui.theme.PurpleGradientStart
import com.videoconverter.ui.theme.TextPrimaryDarkRaw
import com.videoconverter.ui.theme.TextSecondaryDarkRaw
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    var isVisible by remember { mutableStateOf(false) }

    // Entrance Animations
    val logoScale by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0.45f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "logoScale"
    )

    val logoAlpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "logoAlpha"
    )

    val titleAlpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 600, delayMillis = 200, easing = FastOutSlowInEasing),
        label = "titleAlpha"
    )

    val titleOffsetY by animateFloatAsState(
        targetValue = if (isVisible) 0f else 28f,
        animationSpec = tween(durationMillis = 600, delayMillis = 200, easing = FastOutSlowInEasing),
        label = "titleOffsetY"
    )

    val subtitleAlpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 600, delayMillis = 350, easing = FastOutSlowInEasing),
        label = "subtitleAlpha"
    )

    val badgeAlpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 600, delayMillis = 500, easing = FastOutSlowInEasing),
        label = "badgeAlpha"
    )

    val bottomAlpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 600, delayMillis = 650, easing = FastOutSlowInEasing),
        label = "bottomAlpha"
    )

    // Continuous Ambient Pulse Animations
    val infiniteTransition = rememberInfiniteTransition(label = "infinite")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    // Three-dot wave animation for loading indicator
    val dot1Alpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, delayMillis = 0, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot1"
    )
    val dot2Alpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, delayMillis = 200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot2"
    )
    val dot3Alpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, delayMillis = 400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot3"
    )

    LaunchedEffect(Unit) {
        isVisible = true
        // Allow user to experience the premium animated splash for 1.9 seconds
        delay(1900L)
        var extraWaitMs = 0L
        while (!com.videoconverter.ads.AdMobManager.isInterstitialReady() &&
            com.videoconverter.ads.AdMobManager.isInterstitialCurrentlyLoading() &&
            extraWaitMs < 1800L
        ) {
            delay(200L)
            extraWaitMs += 200L
        }
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDarkRaw)
    ) {
        // 1. Ambient Background Glow
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerOffset = Offset(size.width / 2f, size.height * 0.42f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF7C3AED).copy(alpha = 0.32f * pulseAlpha),
                        Color(0xFF3B82F6).copy(alpha = 0.18f * pulseAlpha),
                        Color.Transparent
                    ),
                    center = centerOffset,
                    radius = size.minDimension * 0.85f * pulseScale
                )
            )
        }

        // 2. Central Content (Logo, Title, Tagline, Studio Badge)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Animated Logo with Ambient Glowing Ring
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(136.dp)
                    .scale(logoScale)
                    .alpha(logoAlpha)
            ) {
                // Outer Pulsing Glow Aura
                Box(
                    modifier = Modifier
                        .size(118.dp)
                        .scale(pulseScale)
                        .alpha(pulseAlpha)
                        .clip(RoundedCornerShape(36.dp))
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    PurpleGradientStart.copy(alpha = 0.6f),
                                    BlueGradientEnd.copy(alpha = 0.3f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // High-End Card Container with Gradient Border
                Box(
                    modifier = Modifier
                        .size(108.dp)
                        .clip(RoundedCornerShape(30.dp))
                        .background(Color(0xFF12172A))
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    PurpleGradientStart,
                                    BlueGradientEnd.copy(alpha = 0.85f)
                                )
                            ),
                            shape = RoundedCornerShape(30.dp)
                        )
                        .padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_logo),
                        contentDescription = "Video Converter Logo",
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Animated App Name
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .alpha(titleAlpha)
                    .offset { IntOffset(x = 0, y = titleOffsetY.dp.roundToPx()) }
            ) {
                Text(
                    text = "Video Converter",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimaryDarkRaw,
                    letterSpacing = (-0.5).sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Ultra-Fast • 7.1 Surround • Studio Engine",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondaryDarkRaw,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.alpha(subtitleAlpha)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Studio Edition Pill Badge
            Box(
                modifier = Modifier
                    .alpha(badgeAlpha)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF161F36))
                    .border(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(
                            listOf(
                                PurpleGradientStart.copy(alpha = 0.5f),
                                AccentCyan.copy(alpha = 0.5f)
                            )
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    // Pulsing Emerald Live Indicator
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(AccentGreen)
                    )

                    Spacer(modifier = Modifier.width(7.dp))

                    Text(
                        text = "STUDIO PRO ENGINE",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE2E8F0),
                        letterSpacing = 1.2.sp
                    )
                }
            }
        }

        // 3. Bottom Animated Loader & Version
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 28.dp)
                .alpha(bottomAlpha),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Three Glowing Dots in Wave
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .alpha(dot1Alpha)
                        .clip(CircleShape)
                        .background(PurpleGradientStart)
                )
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .alpha(dot2Alpha)
                        .clip(CircleShape)
                        .background(Color(0xFF6366F1))
                )
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .alpha(dot3Alpha)
                        .clip(CircleShape)
                        .background(AccentCyan)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Starting Studio Engine...",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondaryDarkRaw.copy(alpha = 0.75f),
                letterSpacing = 0.4.sp
            )
        }
    }
}
