package com.videoconverter.ui.components

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.videoconverter.ads.AdMobManager
import com.videoconverter.ads.ProFeature
import com.videoconverter.ads.ProFeatureManager
import com.videoconverter.ui.theme.AccentCyan
import com.videoconverter.ui.theme.PrimaryGradient
import com.videoconverter.ui.theme.PurpleGradientStart

@Composable
fun WatchRewardedAdDialog(
    features: List<ProFeature>,
    onUnlocked: () -> Unit,
    onDismiss: () -> Unit
) {
    var isHandlingAd by remember { mutableStateOf(false) }
    var resultDispatched by remember { mutableStateOf(false) }

    val dispatchUnlockOnce: () -> Unit = {
        if (!resultDispatched) {
            resultDispatched = true
            isHandlingAd = false
            ProFeatureManager.unlockFeatures(features)
            onUnlocked()
        }
    }

    val dispatchDismissOnce: () -> Unit = {
        if (!resultDispatched) {
            resultDispatched = true
            isHandlingAd = false
            AdMobManager.cancelPendingRewardedRequest()
            onDismiss()
        }
    }

    val context = LocalContext.current
    var activeToast by remember { mutableStateOf<Toast?>(null) }

    val showToast: (String) -> Unit = { message ->
        activeToast?.cancel()
        activeToast = Toast.makeText(context, message, Toast.LENGTH_LONG).also { it.show() }
    }

    if (features.isEmpty()) {
        LaunchedEffect(Unit) {
            dispatchUnlockOnce()
        }
        return
    }

    LaunchedEffect(Unit) {
        AdMobManager.loadRewarded(context)
    }

    DisposableEffect(Unit) {
        onDispose {
            AdMobManager.cancelPendingRewardedRequest()
        }
    }

    val primaryFeature = features.first()

    Dialog(onDismissRequest = { if (!resultDispatched) dispatchDismissOnce() }) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .clip(RoundedCornerShape(26.dp))
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(
                        listOf(PurpleGradientStart, AccentCyan)
                    ),
                    shape = RoundedCornerShape(26.dp)
                ),
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFF131726),
            tonalElevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Icon Container
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF2A1B4E), Color(0xFF142442))
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                listOf(PurpleGradientStart, AccentCyan)
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Stars,
                        contentDescription = "Pro Feature",
                        tint = AccentCyan,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Unlock Studio Feature",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Feature Pill Chip
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E2640))
                        .border(0.5.dp, PurpleGradientStart.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = PurpleGradientStart,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (features.size == 1) primaryFeature.displayName else "${primaryFeature.displayName} + ${features.size - 1} more",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFE2E8F0)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = primaryFeature.description,
                    fontSize = 12.5.sp,
                    color = Color(0xFF94A3B8),
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Watch a short sponsored video to unlock this studio feature for 1 conversion.",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Primary Button: Watch Ad
                Button(
                    enabled = !isHandlingAd,
                    onClick = {
                        if (isHandlingAd || resultDispatched) return@Button
                        isHandlingAd = true
                        val activity = context as? Activity
                        if (activity != null) {
                            AdMobManager.showRewardedAd(
                                activity = activity,
                                onRewardEarned = {
                                    dispatchUnlockOnce()
                                },
                                onDismissed = {
                                    dispatchDismissOnce()
                                },
                                onNoInternet = {
                                    isHandlingAd = false
                                    showToast("No internet connection. Please turn on Mobile Data or Wi-Fi to watch an ad.")
                                },
                                onAdUnavailable = {
                                    isHandlingAd = false
                                    showToast("Ad is not available right now. Please try again in a moment.")
                                }
                            )
                        } else {
                            dispatchUnlockOnce()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(PrimaryGradient),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        disabledContentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (isHandlingAd) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Loading Ad...",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.PlayCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Watch Ad to Unlock",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Secondary Cancel Button
                OutlinedButton(
                    enabled = !resultDispatched,
                    onClick = { dispatchDismissOnce() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "Cancel",
                        fontSize = 13.5.sp,
                        color = Color(0xFF94A3B8),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
