package com.videoconverter.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.videoconverter.ui.theme.BlueGradientEnd
import com.videoconverter.ui.theme.CardBackgroundElevated
import com.videoconverter.ui.theme.PurpleGradientMiddle
import com.videoconverter.ui.theme.PurpleGradientStart
import com.videoconverter.ui.theme.TextPrimary
import com.videoconverter.ui.theme.TextSecondary

@Composable
fun CircularProgressBar(
    progressPercentage: Int,
    subtitle: String = "Converting video...",
    size: Dp = 200.dp,
    strokeWidth: Dp = 14.dp,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progressPercentage.coerceIn(0, 100) / 100f,
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "CircularProgress"
    )

    // Subtle breathing pulse for center
    val infiniteTransition = rememberInfiniteTransition(label = "ProgressPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseScale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        val trackColor = CardBackgroundElevated.copy(alpha = 0.7f)

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(size)
        ) {
            Canvas(modifier = Modifier.size(size)) {
                val strokePx = strokeWidth.toPx()
                val radius = (this.size.minDimension - strokePx) / 2
                val centerOffset = Offset(this.size.width / 2, this.size.height / 2)
                val arcSize = Size(radius * 2, radius * 2)
                val topLeft = Offset(centerOffset.x - radius, centerOffset.y - radius)

                // Background Track with subtle bevel
                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )

                // Foreground Glowing Gradient Arc
                if (animatedProgress > 0f) {
                    val sweepAngle = 360f * animatedProgress

                    // Soft ambient glow under arc
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(
                                PurpleGradientStart.copy(alpha = 0.35f),
                                PurpleGradientMiddle.copy(alpha = 0.35f),
                                BlueGradientEnd.copy(alpha = 0.35f),
                                PurpleGradientStart.copy(alpha = 0.35f)
                            )
                        ),
                        startAngle = -90f,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx + 8.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Sharp primary arc
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(
                                PurpleGradientStart,
                                PurpleGradientMiddle,
                                BlueGradientEnd,
                                PurpleGradientStart
                            )
                        ),
                        startAngle = -90f,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                }
            }

            // Center Content
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.scale(pulseScale)
            ) {
                Text(
                    text = "$progressPercentage%",
                    fontSize = 44.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    letterSpacing = (-1).sp
                )

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0x228B5CF6))
                        .border(1.dp, Color(0x358B5CF6), CircleShape)
                        .padding(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (progressPercentage >= 100) "Completed" else "Processing",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (progressPercentage >= 100) BlueGradientEnd else PurpleGradientStart
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = subtitle,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = TextSecondary
        )
    }
}
