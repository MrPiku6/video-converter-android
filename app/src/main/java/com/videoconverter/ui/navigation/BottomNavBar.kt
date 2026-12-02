package com.videoconverter.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.videoconverter.ui.theme.BlueGradientEnd
import com.videoconverter.ui.theme.CardBorderColor
import com.videoconverter.ui.theme.LocalThemeIsDark
import com.videoconverter.ui.theme.PurpleGradientStart
import com.videoconverter.ui.theme.TextSecondary

sealed class NavItem(
    val route: String,
    val title: String,
    val unselectedIcon: ImageVector,
    val selectedIcon: ImageVector
) {
    object Convert : NavItem(Screen.Home.route, "Studio", Icons.Outlined.Sync, Icons.Filled.Sync)
    object Queue : NavItem(Screen.Queue.route, "Queue", Icons.Outlined.List, Icons.Filled.List)
    object History : NavItem(Screen.History.route, "History", Icons.Outlined.History, Icons.Filled.History)
    object Settings : NavItem(Screen.Settings.route, "Settings", Icons.Outlined.Settings, Icons.Filled.Settings)
}

@Composable
fun BottomNavBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        NavItem.Convert,
        NavItem.Queue,
        NavItem.History,
        NavItem.Settings
    )

    val isDark = LocalThemeIsDark.current
    val navBackground = if (isDark) Color(0xF5090B14) else Color(0xFAFFFFFF)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(navBackground)
            .navigationBarsPadding()
    ) {
        // Subtle luminous top hairline
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            CardBorderColor.copy(alpha = if (isDark) 0.55f else 0.35f),
                            PurpleGradientStart.copy(alpha = 0.35f),
                            CardBorderColor.copy(alpha = if (isDark) 0.55f else 0.35f),
                            Color.Transparent
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val isSelected = currentRoute == item.route ||
                    (item.route == Screen.Home.route && currentRoute == null)

                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) (if (isDark) Color.White else PurpleGradientStart) else TextSecondary,
                    animationSpec = tween(220),
                    label = "NavColor"
                )

                val iconTint by animateColorAsState(
                    targetValue = if (isSelected) PurpleGradientStart else TextSecondary,
                    animationSpec = tween(220),
                    label = "NavIconTint"
                )

                val iconScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.16f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "NavIconScale"
                )

                val indicatorWidth by animateDpAsState(
                    targetValue = if (isSelected) 26.dp else 0.dp,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "IndicatorWidth"
                )

                // Sleek box-free navigation item (no pill box or border around active tab)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (currentRoute != item.route) {
                                onNavigate(item.route)
                            }
                        }
                        .testTag("nav_tab_${item.route}"),
                    contentAlignment = Alignment.Center
                ) {
                    // Top glowing indicator bar flush with the top edge
                    if (indicatorWidth > 0.dp) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .width(indicatorWidth)
                                .height(3.dp)
                                .clip(RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(PurpleGradientStart, BlueGradientEnd)
                                    )
                                )
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Icon(
                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.title,
                            tint = iconTint,
                            modifier = Modifier
                                .scale(iconScale)
                                .size(23.dp)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = item.title,
                            color = contentColor,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                            letterSpacing = 0.2.sp
                        )

                    }
                }
            }
        }
    }
}
