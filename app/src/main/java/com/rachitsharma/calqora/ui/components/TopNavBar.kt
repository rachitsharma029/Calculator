package com.rachitsharma.calqora.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rachitsharma.calqora.ui.theme.LocalCalcColors
import com.rachitsharma.calqora.ui.theme.themedSurface

enum class MainTab(val title: String) {
    BASIC("Basic"),
    SCIENTIFIC("Scientific"),
    CONVERTER("Converter")
}

@Composable
fun TopNavBar(
    activeTab: MainTab,
    hapticsEnabled: Boolean,
    onSelectTab: (MainTab) -> Unit,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAboutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalcColors.current
    val view = LocalView.current
    var menuExpanded by remember { mutableStateOf(false) }

    val pillOuterShape = RoundedCornerShape(if (colors.isCyber || colors.isRetro) 16.dp else 22.dp)
    val pillInnerShape = RoundedCornerShape(if (colors.isCyber || colors.isRetro) 12.dp else 19.dp)
    val btnShape = if (colors.isCyber || colors.isRetro) RoundedCornerShape(14.dp) else CircleShape

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left History button
        Box(
            modifier = Modifier
                .size(44.dp)
                .themedSurface(colors = colors, shape = btnShape, fill = colors.pillTrack)
                .clickable {
                    if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    onHistoryClick()
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.History,
                contentDescription = "History",
                tint = colors.textPrimary,
                modifier = Modifier.size(21.dp)
            )
        }

        // Center segmented pill switcher
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 10.dp)
                .height(44.dp)
                .themedSurface(colors = colors, shape = pillOuterShape, fill = colors.pillTrack)
                .padding(3.dp)
        ) {
            val weights = listOf(0.92f, 1.12f, 1.14f)
            val totalWeight = weights.sum()
            val tabWidths = weights.map { maxWidth * (it / totalWeight) }
            val idx = activeTab.ordinal
            val targetOffset = tabWidths.take(idx).fold(0.dp) { acc, w -> acc + w }
            val targetWidth = tabWidths[idx]

            val animatedOffset by animateDpAsState(
                targetValue = targetOffset,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "pillOffset"
            )
            val animatedWidth by animateDpAsState(
                targetValue = targetWidth,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "pillWidth"
            )

            Box(
                modifier = Modifier
                    .offset(x = animatedOffset)
                    .width(animatedWidth)
                    .fillMaxHeight()
                    .clip(pillInnerShape)
                    .background(colors.pillActive, pillInnerShape)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
            ) {
                MainTab.entries.forEachIndexed { i, tab ->
                    val selected = tab == activeTab
                    val selectedTextColor = when {
                        colors.isNothing && colors.isLight -> Color.White
                        colors.isCyber -> colors.accent
                        else -> colors.textPrimary
                    }
                    val textColor by animateColorAsState(
                        targetValue = if (selected) selectedTextColor else colors.textSecondary,
                        animationSpec = tween(120),
                        label = "tabText"
                    )
                    Box(
                        modifier = Modifier
                            .width(tabWidths[i])
                            .fillMaxHeight()
                            .clip(pillInnerShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                if (hapticsEnabled) {
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                }
                                onSelectTab(tab)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (selected && colors.isNothing) {
                                Box(
                                    modifier = Modifier
                                        .padding(end = 3.dp)
                                        .size(4.5.dp)
                                        .clip(CircleShape)
                                        .background(colors.accent)
                                )
                            }
                            Text(
                                text = tab.title,
                                color = textColor,
                                fontSize = 13.sp,
                                lineHeight = 14.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Clip,
                                style = LocalTextStyle.current.copy(
                                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                                    lineHeightStyle = LineHeightStyle(
                                        alignment = LineHeightStyle.Alignment.Center,
                                        trim = LineHeightStyle.Trim.Both
                                    )
                                )
                            )
                        }
                    }
                }
            }
        }

        // Right circular button — Rounded themed overflow menu
        Box {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .themedSurface(colors = colors, shape = btnShape, fill = colors.pillTrack)
                    .clickable {
                        if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        menuExpanded = true
                    },
                contentAlignment = Alignment.Center
            ) {
                MoreDotsGlyph(color = colors.textPrimary, size = 20.dp)
            }

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                shape = RoundedCornerShape(22.dp),
                containerColor = colors.menuBg,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                border = BorderStroke(1.dp, colors.surfaceBorder),
                modifier = Modifier.width(192.dp)
            ) {
                DropdownMenuItem(
                    text = {
                        Text("History", color = colors.textPrimary, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                    },
                    leadingIcon = {
                        Icon(Icons.Rounded.History, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(20.dp))
                    },
                    onClick = {
                        menuExpanded = false
                        onHistoryClick()
                    }
                )
                HorizontalDivider(
                    color = colors.divider,
                    thickness = 0.75.dp,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
                DropdownMenuItem(
                    text = {
                        Text("Settings", color = colors.textPrimary, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                    },
                    leadingIcon = {
                        Icon(Icons.Rounded.Settings, contentDescription = null, tint = colors.accent, modifier = Modifier.size(20.dp))
                    },
                    onClick = {
                        menuExpanded = false
                        onSettingsClick()
                    }
                )
                DropdownMenuItem(
                    text = {
                        Text("About", color = colors.textPrimary, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                    },
                    leadingIcon = {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(20.dp))
                    },
                    onClick = {
                        menuExpanded = false
                        onAboutClick()
                    }
                )
            }
        }
    }
}
