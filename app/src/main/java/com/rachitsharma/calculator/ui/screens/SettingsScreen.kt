package com.rachitsharma.calculator.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rachitsharma.calculator.R
import com.rachitsharma.calculator.data.AppSettings
import com.rachitsharma.calculator.data.ThemeMode
import com.rachitsharma.calculator.engine.AngleUnit
import com.rachitsharma.calculator.engine.NumberFormatStyle
import com.rachitsharma.calculator.ui.theme.AccentPresets
import com.rachitsharma.calculator.ui.theme.AppFonts
import com.rachitsharma.calculator.ui.theme.LocalCalcColors
import com.rachitsharma.calculator.ui.theme.contrastOn
import com.rachitsharma.calculator.ui.theme.parseHexColor

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onUpdateSettings: (AppSettings) -> Unit,
    onOpenAbout: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalcColors.current
    var showHexPicker by remember { mutableStateOf(false) }
    var showFontSheet by remember { mutableStateOf(false) }

    val currentFont = remember(settings.fontId) { AppFonts.byId(settings.fontId) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(colors.surface)
                    .border(0.75.dp, colors.surfaceBorder, CircleShape)
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.ArrowBackIosNew,
                    contentDescription = "Back",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Text(
                text = "Settings",
                color = colors.textPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // === APPEARANCE ===
            SettingsSectionHeader("APPEARANCE")

            SettingsCard {
                Text(
                    text = "Theme",
                    color = colors.textPrimary,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Default Red & Black theme",
                    color = colors.textSecondary,
                    fontSize = 12.5.sp,
                    modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        val selected = settings.themeMode == mode
                        val previewBg = when (mode) {
                            ThemeMode.LIGHT -> Color(0xFFF4F4F6)
                            ThemeMode.DARK -> Color(0xFF141418)
                            ThemeMode.AMOLED -> Color(0xFF000000)
                            ThemeMode.SYSTEM -> colors.surfaceElevated
                        }
                        val previewFg = when (mode) {
                            ThemeMode.LIGHT -> Color(0xFF111114)
                            ThemeMode.DARK, ThemeMode.AMOLED -> Color(0xFFF5F5F7)
                            ThemeMode.SYSTEM -> colors.textPrimary
                        }
                        val icon = when (mode) {
                            ThemeMode.SYSTEM -> Icons.Rounded.PhoneAndroid
                            ThemeMode.LIGHT -> Icons.Rounded.LightMode
                            ThemeMode.DARK -> Icons.Rounded.DarkMode
                            ThemeMode.AMOLED -> Icons.Rounded.DarkMode
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (selected) colors.accentContainer else colors.surfaceElevated)
                                .border(
                                    width = if (selected) 1.5.dp else 0.75.dp,
                                    color = if (selected) colors.accent else colors.surfaceBorder,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { onUpdateSettings(settings.copy(themeMode = mode)) }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(previewBg)
                                    .border(0.75.dp, if (selected) colors.accent else colors.surfaceBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    icon,
                                    contentDescription = null,
                                    tint = if (selected) colors.accent else previewFg,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = mode.label,
                                color = if (selected) colors.accent else colors.textPrimary,
                                fontSize = 11.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Accent Color + Custom Hex Picker
            SettingsCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Accent Color",
                            color = colors.textPrimary,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Hex: ${settings.accentHex.uppercase()}",
                            color = colors.textSecondary,
                            fontSize = 12.5.sp
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.accentContainer)
                            .border(0.75.dp, colors.accent, RoundedCornerShape(14.dp))
                            .clickable { showHexPicker = true }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Colorize, contentDescription = null, tint = colors.accent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Custom Hex", color = colors.accent, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AccentPresets.list.forEach { preset ->
                        val swatchColor = parseHexColor(preset.hex) ?: colors.accent
                        val selected = settings.accentHex.equals(preset.hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(swatchColor)
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) colors.textPrimary else colors.surfaceBorder,
                                    shape = CircleShape
                                )
                                .clickable { onUpdateSettings(settings.copy(accentHex = preset.hex)) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = preset.name,
                                    tint = contrastOn(swatchColor),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Font Family Selector (11 offline bundled fonts)
            SettingsCard(onClick = { showFontSheet = true }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.accentContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.TextFields, contentDescription = null, tint = colors.accent, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Font Style", color = colors.textPrimary, fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${currentFont.name} • ${currentFont.tag}",
                            color = colors.textSecondary,
                            fontSize = 12.5.sp
                        )
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.textTertiary)
                }
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.surfaceElevated)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "1,234.56 + 789 = 2,023.56",
                        color = colors.textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = currentFont.family
                    )
                }
            }

            // === PREFERENCES ===
            SettingsSectionHeader("PREFERENCES")

            SettingsCard {
                SettingsSwitchRow(
                    title = "Haptic Feedback",
                    subtitle = "Tactile vibration on key taps",
                    checked = settings.hapticsEnabled,
                    onCheckedChange = { onUpdateSettings(settings.copy(hapticsEnabled = it)) }
                )
                HorizontalDivider(color = colors.divider, thickness = 0.75.dp, modifier = Modifier.padding(vertical = 10.dp))
                SettingsSwitchRow(
                    title = "Keep Screen On",
                    subtitle = "Prevent sleep while calculating",
                    checked = settings.keepScreenOn,
                    onCheckedChange = { onUpdateSettings(settings.copy(keepScreenOn = it)) }
                )
            }

            // === CALCULATOR ===
            SettingsSectionHeader("CALCULATOR")

            SettingsCard {
                Text("Number Format", color = colors.textPrimary, fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NumberFormatStyle.entries.forEach { style ->
                        val selected = settings.numberFormat == style
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) colors.accentContainer else colors.surfaceElevated)
                                .border(
                                    width = if (selected) 1.dp else 0.75.dp,
                                    color = if (selected) colors.accent else colors.surfaceBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { onUpdateSettings(settings.copy(numberFormat = style)) }
                                .padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = style.label,
                                color = if (selected) colors.accent else colors.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = style.example.take(9),
                                color = colors.textSecondary,
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                        }
                    }
                }

                HorizontalDivider(color = colors.divider, thickness = 0.75.dp, modifier = Modifier.padding(vertical = 14.dp))

                val precLabel = if (settings.decimalPrecision == 0) "Auto (up to 10)" else "${settings.decimalPrecision} decimals"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Decimal Precision", color = colors.textPrimary, fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
                    Text(precLabel, color = colors.accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = settings.decimalPrecision.toFloat(),
                    onValueChange = {
                        val v = it.toInt()
                        val mapped = if (v == 1) 2 else v
                        onUpdateSettings(settings.copy(decimalPrecision = mapped))
                    },
                    valueRange = 0f..10f,
                    steps = 9,
                    colors = SliderDefaults.colors(
                        thumbColor = colors.accent,
                        activeTrackColor = colors.accent,
                        inactiveTrackColor = colors.surfaceElevated
                    )
                )

                HorizontalDivider(color = colors.divider, thickness = 0.75.dp, modifier = Modifier.padding(vertical = 10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Default Angle Unit", color = colors.textPrimary, fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
                        Text("Used on startup in Scientific mode", color = colors.textSecondary, fontSize = 12.5.sp)
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surfaceElevated)
                            .border(0.75.dp, colors.surfaceBorder, RoundedCornerShape(12.dp))
                            .padding(3.dp)
                    ) {
                        AngleUnit.entries.forEach { u ->
                            val active = settings.defaultAngleUnit == u
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (active) colors.accent else Color.Transparent)
                                    .clickable { onUpdateSettings(settings.copy(defaultAngleUnit = u)) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = u.label.uppercase(),
                                    color = if (active) colors.onAccent else colors.textSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // === ABOUT PREVIEW CARD ===
            SettingsSectionHeader("ABOUT & SUPPORT")

            SettingsCard(onClick = onOpenAbout) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.developer_avatar),
                        contentDescription = AppSettings.DEVELOPER_NAME,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, colors.accent, CircleShape)
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AppSettings.DEVELOPER_NAME,
                            color = colors.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "@${AppSettings.GITHUB_USERNAME} • Updates, GitHub & Chai",
                            color = colors.textSecondary,
                            fontSize = 12.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.accent)
                }
            }
        }
    }

    if (showHexPicker) {
        HexColorPickerDialog(
            initialHex = settings.accentHex,
            onDismiss = { showHexPicker = false },
            onApply = { hex ->
                onUpdateSettings(settings.copy(accentHex = hex))
                showHexPicker = false
            }
        )
    }

    if (showFontSheet) {
        FontPickerSheet(
            selectedId = settings.fontId,
            onSelect = { id ->
                onUpdateSettings(settings.copy(fontId = id))
                showFontSheet = false
            },
            onDismiss = { showFontSheet = false }
        )
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    val colors = LocalCalcColors.current
    Text(
        text = title,
        color = colors.accent,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(start = 6.dp)
    )
}

@Composable
private fun SettingsCard(
    onClick: (() -> Unit)? = null,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val colors = LocalCalcColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(colors.surface)
            .border(0.75.dp, colors.surfaceBorder, RoundedCornerShape(24.dp))
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(16.dp),
        content = content
    )
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = LocalCalcColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, color = colors.textPrimary, fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = colors.textSecondary, fontSize = 12.5.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.onAccent,
                checkedTrackColor = colors.accent,
                uncheckedThumbColor = colors.textSecondary,
                uncheckedTrackColor = colors.surfaceElevated,
                uncheckedBorderColor = colors.surfaceBorder
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FontPickerSheet(
    selectedId: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalCalcColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = if (colors.isAmoled) Color(0xFF070709) else colors.surface,
        contentColor = colors.textPrimary,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 26.dp)
        ) {
            Text("Choose Font", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
            Text(
                "All 11 fonts work 100% offline",
                color = colors.textSecondary,
                fontSize = 12.5.sp,
                modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(AppFonts.options, key = { it.id }) { font ->
                    val selected = font.id == selectedId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (selected) colors.accentContainer else colors.surfaceElevated)
                            .border(
                                width = if (selected) 1.25.dp else 0.75.dp,
                                color = if (selected) colors.accent else colors.surfaceBorder,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable { onSelect(font.id) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = font.name,
                                    color = if (selected) colors.accent else colors.textPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = font.family
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = font.tag,
                                    color = colors.textTertiary,
                                    fontSize = 11.sp
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "0123456789  + − × ÷  = 9,876.54",
                                color = colors.textSecondary,
                                fontSize = 14.sp,
                                fontFamily = font.family
                            )
                        }
                        if (selected) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = colors.accent, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }
}
