package com.rachitsharma.calqora.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.DataArray
import androidx.compose.material.icons.rounded.DeviceThermostat
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SquareFoot
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rachitsharma.calqora.data.CurrencyRatesState
import com.rachitsharma.calqora.engine.ConverterCategory
import com.rachitsharma.calqora.engine.EvalResult
import com.rachitsharma.calqora.engine.MathEngine
import com.rachitsharma.calqora.engine.NumberFormatStyle
import com.rachitsharma.calqora.engine.UnitConverter
import com.rachitsharma.calqora.engine.UnitDef
import com.rachitsharma.calqora.ui.components.CalcKey
import com.rachitsharma.calqora.ui.theme.LocalCalcColors
import com.rachitsharma.calqora.ui.theme.themedSurface
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ConverterTabScreen(
    selectedCategory: ConverterCategory?,
    currencyState: CurrencyRatesState,
    isRefreshingRates: Boolean,
    formatStyle: NumberFormatStyle,
    decimalPrecision: Int,
    hapticsEnabled: Boolean,
    onSelectCategory: (ConverterCategory?) -> Unit,
    onRefreshCurrency: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = selectedCategory,
        transitionSpec = {
            if (targetState != null) {
                (slideInHorizontally(tween(180)) { it / 3 } + fadeIn(tween(160))) togetherWith
                    (slideOutHorizontally(tween(160)) { -it / 4 } + fadeOut(tween(120)))
            } else {
                (slideInHorizontally(tween(180)) { -it / 4 } + fadeIn(tween(160))) togetherWith
                    (slideOutHorizontally(tween(160)) { it / 3 } + fadeOut(tween(120)))
            }
        },
        label = "converterNav",
        modifier = modifier.fillMaxSize()
    ) { cat ->
        if (cat == null) {
            ConverterCategoryList(
                hapticsEnabled = hapticsEnabled,
                onSelectCategory = onSelectCategory
            )
        } else if (cat == ConverterCategory.NUMBER_SYSTEM) {
            NumberSystemConverterView(
                hapticsEnabled = hapticsEnabled,
                onBack = { onSelectCategory(null) }
            )
        } else {
            StandardUnitConverterView(
                category = cat,
                currencyState = currencyState,
                isRefreshingRates = isRefreshingRates,
                formatStyle = formatStyle,
                decimalPrecision = decimalPrecision,
                hapticsEnabled = hapticsEnabled,
                onRefreshCurrency = onRefreshCurrency,
                onBack = { onSelectCategory(null) }
            )
        }
    }
}

private fun categoryIcon(cat: ConverterCategory): Pair<ImageVector, Color> = when (cat) {
    ConverterCategory.CURRENCY -> Icons.Rounded.CurrencyExchange to Color(0xFF4F8CFF)
    ConverterCategory.LENGTH -> Icons.Rounded.Straighten to Color(0xFF2DD4BF)
    ConverterCategory.AREA -> Icons.Rounded.SquareFoot to Color(0xFF2DD4BF)
    ConverterCategory.VOLUME -> Icons.Rounded.ViewInAr to Color(0xFF34D399)
    ConverterCategory.WEIGHT -> Icons.Rounded.MonitorWeight to Color(0xFF34D399)
    ConverterCategory.TEMPERATURE -> Icons.Rounded.DeviceThermostat to Color(0xFFF97316)
    ConverterCategory.SPEED -> Icons.Rounded.Speed to Color(0xFFFB923C)
    ConverterCategory.PRESSURE -> Icons.Rounded.Timer to Color(0xFFF59E0B)
    ConverterCategory.POWER -> Icons.Rounded.Bolt to Color(0xFFFBBF24)
    ConverterCategory.NUMBER_SYSTEM -> Icons.Rounded.DataArray to Color(0xFF60A5FA)
}

@Composable
private fun ConverterCategoryList(
    hapticsEnabled: Boolean,
    onSelectCategory: (ConverterCategory) -> Unit
) {
    val colors = LocalCalcColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ConverterGroupCard(
            items = listOf(ConverterCategory.CURRENCY),
            hapticsEnabled = hapticsEnabled,
            onSelect = onSelectCategory
        )
        ConverterGroupCard(
            items = listOf(
                ConverterCategory.LENGTH,
                ConverterCategory.AREA,
                ConverterCategory.VOLUME,
                ConverterCategory.WEIGHT
            ),
            hapticsEnabled = hapticsEnabled,
            onSelect = onSelectCategory
        )
        ConverterGroupCard(
            items = listOf(
                ConverterCategory.TEMPERATURE,
                ConverterCategory.SPEED,
                ConverterCategory.PRESSURE,
                ConverterCategory.POWER
            ),
            hapticsEnabled = hapticsEnabled,
            onSelect = onSelectCategory
        )
        ConverterGroupCard(
            items = listOf(ConverterCategory.NUMBER_SYSTEM),
            hapticsEnabled = hapticsEnabled,
            onSelect = onSelectCategory
        )
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ConverterGroupCard(
    items: List<ConverterCategory>,
    hapticsEnabled: Boolean,
    onSelect: (ConverterCategory) -> Unit
) {
    val colors = LocalCalcColors.current
    val view = LocalView.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .themedSurface(colors = colors, shape = RoundedCornerShape(colors.cardRadiusDp.dp))
    ) {
        items.forEachIndexed { idx, cat ->
            val (icon, tint) = categoryIcon(cat)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        onSelect(cat)
                    }
                    .padding(horizontal = 18.dp, vertical = if (cat.subtitle != null) 16.dp else 17.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = cat.title,
                        tint = if (colors.isLight) colors.accent else tint,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = cat.title,
                        color = colors.textPrimary,
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (cat.subtitle != null) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = cat.subtitle,
                            color = colors.textSecondary,
                            fontSize = 13.sp,
                            lineHeight = 17.sp
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = colors.textTertiary,
                    modifier = Modifier.size(22.dp)
                )
            }
            if (idx < items.lastIndex) {
                HorizontalDivider(
                    color = colors.divider,
                    thickness = 0.75.dp,
                    modifier = Modifier.padding(start = 70.dp, end = 18.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StandardUnitConverterView(
    category: ConverterCategory,
    currencyState: CurrencyRatesState,
    isRefreshingRates: Boolean,
    formatStyle: NumberFormatStyle,
    decimalPrecision: Int,
    hapticsEnabled: Boolean,
    onRefreshCurrency: () -> Unit,
    onBack: () -> Unit
) {
    val colors = LocalCalcColors.current
    val context = LocalContext.current
    val units = remember(category) { UnitConverter.unitsFor(category) }
    val defaults = remember(category) { UnitConverter.defaultPair(category) }

    var fromCode by remember(category) { mutableStateOf(defaults.first) }
    var toCode by remember(category) { mutableStateOf(defaults.second) }
    var inputExpr by remember(category) { mutableStateOf("1") }
    var pickingForFrom by remember { mutableStateOf<Boolean?>(null) }

    val fromUnit = units.firstOrNull { it.code == fromCode } ?: units.first()
    val toUnit = units.firstOrNull { it.code == toCode } ?: units.last()

    val evalInput = remember(inputExpr) {
        MathEngine.evaluate(inputExpr, formatStyle = NumberFormatStyle.NONE)
    }
    val numericInput = when (evalInput) {
        is EvalResult.Success -> evalInput.rawValue
        else -> 0.0
    }
    val convertedValue = remember(category, numericInput, fromCode, toCode, currencyState.ratesUsd) {
        UnitConverter.convert(category, numericInput, fromCode, toCode, currencyState.ratesUsd)
    }
    val convertedFormatted = remember(convertedValue, formatStyle, decimalPrecision) {
        if (inputExpr.isEmpty()) "0"
        else MathEngine.formatDouble(
            convertedValue,
            formatStyle,
            if (category == ConverterCategory.CURRENCY && decimalPrecision == 0) 4 else decimalPrecision
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(bottom = 12.dp)
    ) {
        // Sub-screen header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.surface)
                    .border(0.75.dp, colors.surfaceBorder, CircleShape)
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.ArrowBackIosNew, contentDescription = "Back", tint = colors.textPrimary, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = category.title,
                color = colors.textPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            if (category == ConverterCategory.CURRENCY) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(colors.surface)
                        .border(0.75.dp, colors.surfaceBorder, CircleShape)
                        .clickable(enabled = !isRefreshingRates) { onRefreshCurrency() },
                    contentAlignment = Alignment.Center
                ) {
                    if (isRefreshingRates) {
                        CircularProgressIndicator(
                            color = colors.accent,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh rates", tint = colors.accent, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        if (category == ConverterCategory.CURRENCY) {
            val statusText = if (currencyState.isLive && currencyState.lastUpdatedMillis > 0L) {
                val fmt = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                "Live rates • Updated ${fmt.format(Date(currencyState.lastUpdatedMillis))}"
            } else {
                "Offline reference rates • Tap refresh for live"
            }
            Text(
                text = statusText,
                color = colors.textSecondary,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
            )
        }

        // Conversion cards
        UnitValueCard(
            unit = fromUnit,
            valueText = inputExpr.ifEmpty { "0" },
            isInput = true,
            subtitle = if (inputExpr.any { it in "+−×÷" } && evalInput is EvalResult.Success) "= ${evalInput.formatted}" else null,
            onPickUnit = { pickingForFrom = true },
            onCopy = {
                val clip = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clip.setPrimaryClip(ClipData.newPlainText(fromUnit.code, inputExpr))
                Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
            }
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.accentContainer)
                    .border(0.75.dp, colors.accent, CircleShape)
                    .clickable {
                        val tmp = fromCode
                        fromCode = toCode
                        toCode = tmp
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.SwapVert, contentDescription = "Swap units", tint = colors.accent, modifier = Modifier.size(22.dp))
            }
        }

        UnitValueCard(
            unit = toUnit,
            valueText = convertedFormatted,
            isInput = false,
            subtitle = if (category == ConverterCategory.CURRENCY) {
                val oneUnit = UnitConverter.convert(category, 1.0, fromCode, toCode, currencyState.ratesUsd)
                "1 ${fromUnit.code} = ${MathEngine.formatDouble(oneUnit, formatStyle, 4)} ${toUnit.code}"
            } else null,
            onPickUnit = { pickingForFrom = false },
            onCopy = {
                val clip = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clip.setPrimaryClip(ClipData.newPlainText(toUnit.code, convertedFormatted))
                Toast.makeText(context, "Copied $convertedFormatted ${toUnit.symbol}", Toast.LENGTH_SHORT).show()
            }
        )

        Spacer(Modifier.height(14.dp))

        // Embedded converter arithmetic keypad
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val gap = 10.dp
            val cols = 4
            val rows = 5
            val cellW = (maxWidth - gap * (cols - 1)) / cols
            val cellH = (maxHeight - gap * (rows - 1)) / rows
            val keyH = minOf(cellH, cellW * 0.88f)
            val vGap = ((maxHeight - keyH * rows) / (rows - 1)).coerceAtLeast(6.dp)

            val spec = listOf(
                listOf("AC", "BS", "⇅", "÷"),
                listOf("7", "8", "9", "×"),
                listOf("4", "5", "6", "−"),
                listOf("1", "2", "3", "+"),
                listOf("00", "0", ".", "=")
            )

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(vGap, Alignment.Bottom)
            ) {
                spec.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        row.forEach { key ->
                            val isEq = key == "="
                            val isFunc = key in listOf("AC", "BS", "⇅")
                            val isOp = key in listOf("÷", "×", "−", "+")
                            CalcKey(
                                label = key,
                                backgroundColor = when {
                                    isEq -> colors.keyEq
                                    isFunc -> colors.keyFunc
                                    isOp -> colors.keyOperator
                                    else -> colors.keyDigit
                                },
                                pressedColor = when {
                                    isEq -> colors.keyEqPressed
                                    isFunc -> colors.keyFuncPressed
                                    isOp -> colors.keyOperatorPressed
                                    else -> colors.keyDigitPressed
                                },
                                contentColor = when {
                                    isEq -> colors.keyEqText
                                    isFunc -> colors.keyFuncText
                                    isOp -> colors.keyOperatorText
                                    else -> colors.textPrimary
                                },
                                shape = colors.keyShape(isOperator = isOp, isEquals = isEq),
                                borderColor = when {
                                    isEq -> if (colors.isCyber) colors.accent else if (colors.isGlass) Color.White.copy(alpha = 0.45f) else Color.Transparent
                                    isFunc -> colors.keyFuncBorder
                                    isOp -> colors.keyOperatorBorder
                                    else -> colors.keyDigitBorder
                                },
                                isGlass = colors.isGlass,
                                isLight = colors.isLight,
                                isRetro = colors.isRetro,
                                isCyberGlow = colors.isCyber && (isOp || isEq || isFunc),
                                fontSize = when {
                                    key == "AC" -> 19.sp
                                    isOp || isEq -> 28.sp
                                    else -> 24.sp
                                },
                                hapticsEnabled = hapticsEnabled,
                                isBackspace = key == "BS",
                                modifier = Modifier.size(width = cellW, height = keyH),
                                onClick = {
                                    when (key) {
                                        "AC" -> inputExpr = ""
                                        "BS" -> if (inputExpr.isNotEmpty()) inputExpr = inputExpr.dropLast(1)
                                        "⇅" -> {
                                            val tmp = fromCode; fromCode = toCode; toCode = tmp
                                        }
                                        "=" -> {
                                            if (evalInput is EvalResult.Success) {
                                                inputExpr = MathEngine.formatDouble(evalInput.rawValue, NumberFormatStyle.NONE, 8)
                                            }
                                        }
                                        "÷", "×", "−", "+" -> {
                                            if (inputExpr.isEmpty()) return@CalcKey
                                            val last = inputExpr.last().toString()
                                            inputExpr = if (last in listOf("÷", "×", "−", "+")) {
                                                inputExpr.dropLast(1) + key
                                            } else inputExpr + key
                                        }
                                        "." -> {
                                            val tail = inputExpr.takeLastWhile { it.isDigit() || it == '.' }
                                            if (!tail.contains('.')) {
                                                inputExpr = if (inputExpr.isEmpty() || inputExpr.last() in "÷×−+") {
                                                    inputExpr + "0."
                                                } else "$inputExpr."
                                            }
                                        }
                                        else -> {
                                            if (inputExpr == "0" && (key == "0" || key == "00")) return@CalcKey
                                            if (inputExpr == "0") inputExpr = key
                                            else if (inputExpr.length < 24) inputExpr += key
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (pickingForFrom != null) {
        UnitPickerSheet(
            title = if (pickingForFrom == true) "Select source unit" else "Select target unit",
            units = units,
            selectedCode = if (pickingForFrom == true) fromCode else toCode,
            isCurrency = category == ConverterCategory.CURRENCY,
            onDismiss = { pickingForFrom = null },
            onSelect = { u ->
                if (pickingForFrom == true) fromCode = u.code else toCode = u.code
                pickingForFrom = null
            }
        )
    }
}

@Composable
private fun UnitValueCard(
    unit: UnitDef,
    valueText: String,
    isInput: Boolean,
    subtitle: String?,
    onPickUnit: () -> Unit,
    onCopy: () -> Unit
) {
    val colors = LocalCalcColors.current
    val cardShape = RoundedCornerShape(colors.cardRadiusDp.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .themedSurface(colors = colors, shape = cardShape)
            .then(
                if (isInput && !colors.isGlass) {
                    Modifier.border(width = 1.dp, color = colors.accent, shape = cardShape)
                } else Modifier
            )
            .clickable { onCopy() }
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surfaceElevated)
                    .clickable { onPickUnit() }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (unit.flag.isNotEmpty()) {
                    Text(unit.flag, fontSize = 16.sp)
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    text = if (unit.flag.isNotEmpty()) unit.code else "${unit.name} (${unit.symbol})",
                    color = colors.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(18.dp))
            }

            if (unit.flag.isNotEmpty()) {
                Text(
                    text = unit.symbol,
                    color = colors.accent,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = valueText,
            color = if (isInput) colors.textPrimary else colors.accent,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum"),
            modifier = Modifier.fillMaxWidth()
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                color = colors.textSecondary,
                fontSize = 12.sp,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UnitPickerSheet(
    title: String,
    units: List<UnitDef>,
    selectedCode: String,
    isCurrency: Boolean,
    onDismiss: () -> Unit,
    onSelect: (UnitDef) -> Unit
) {
    val colors = LocalCalcColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }

    val filtered = remember(units, query) {
        if (query.isBlank()) units
        else units.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.code.contains(query, ignoreCase = true) ||
                it.symbol.contains(query, ignoreCase = true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = colors.menuBg,
        contentColor = colors.textPrimary,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                Icon(
                    Icons.Rounded.Close,
                    contentDescription = "Close",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(22.dp).clickable { onDismiss() }
                )
            }

            if (isCurrency || units.size > 8) {
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search unit or code...", color = colors.textTertiary) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.textSecondary) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.accent,
                        unfocusedBorderColor = colors.surfaceBorder,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary,
                        focusedContainerColor = colors.surfaceElevated,
                        unfocusedContainerColor = colors.surfaceElevated
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(10.dp))
            LazyColumn(modifier = Modifier.fillMaxWidth().height(360.dp)) {
                items(filtered, key = { it.code }) { u ->
                    val selected = u.code == selectedCode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) colors.accentContainer else Color.Transparent)
                            .clickable { onSelect(u) }
                            .padding(horizontal = 12.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (u.flag.isNotEmpty()) {
                            Text(u.flag, fontSize = 20.sp)
                            Spacer(Modifier.width(12.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = u.name,
                                color = if (selected) colors.accent else colors.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                            Text(u.code.uppercase(), color = colors.textTertiary, fontSize = 12.sp)
                        }
                        Text(
                            text = u.symbol,
                            color = if (selected) colors.accent else colors.textSecondary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NumberSystemConverterView(
    hapticsEnabled: Boolean,
    onBack: () -> Unit
) {
    val colors = LocalCalcColors.current
    val context = LocalContext.current
    var activeBase by remember { mutableIntStateOf(10) }
    var inputText by remember { mutableStateOf("255") }

    val result = remember(inputText, activeBase) {
        UnitConverter.convertNumberSystem(inputText, activeBase)
    }

    val bases = listOf(
        Triple(2, "BIN", result?.bin ?: "Invalid"),
        Triple(8, "OCT", result?.oct ?: "Invalid"),
        Triple(10, "DEC", result?.dec ?: "Invalid"),
        Triple(16, "HEX", result?.hex ?: "Invalid")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(bottom = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.surface)
                    .border(0.75.dp, colors.surfaceBorder, CircleShape)
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.ArrowBackIosNew, contentDescription = "Back", tint = colors.textPrimary, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.width(12.dp))
            Text("Number system", color = colors.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            bases.forEach { (base, label, valueText) ->
                val active = base == activeBase
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (active) colors.accentContainer else colors.surface)
                        .border(if (active) 1.dp else 0.75.dp, if (active) colors.accent else colors.surfaceBorder, RoundedCornerShape(16.dp))
                        .clickable {
                            if (active) {
                                val clip = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clip.setPrimaryClip(ClipData.newPlainText(label, valueText))
                                Toast.makeText(context, "Copied $label", Toast.LENGTH_SHORT).show()
                            } else {
                                activeBase = base
                                inputText = if (valueText == "Invalid") "" else valueText
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = label,
                        color = if (active) colors.accent else colors.textSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(46.dp)
                    )
                    Text(
                        text = valueText.ifEmpty { "0" },
                        color = colors.textPrimary,
                        fontSize = 19.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        textAlign = TextAlign.End,
                        maxLines = 2,
                        style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum"),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        BoxWithConstraints(modifier = Modifier.fillMaxWidth().weight(1f)) {
            val gap = 9.dp
            val cols = 4
            val rows = 5
            val cellW = (maxWidth - gap * (cols - 1)) / cols
            val cellH = (maxHeight - gap * (rows - 1)) / rows
            val keyH = minOf(cellH, cellW * 0.90f)
            val vGap = ((maxHeight - keyH * rows) / (rows - 1)).coerceAtLeast(6.dp)

            val pad = listOf(
                listOf("A", "B", "AC", "BS"),
                listOf("C", "D", "7", "8"),
                listOf("E", "F", "9", "4"),
                listOf("5", "6", "1", "2"),
                listOf("3", "0", "00", "CP")
            )
            // Keep clean intuitive layout:
            val grid = listOf(
                listOf("D", "E", "F", "AC"),
                listOf("A", "B", "C", "BS"),
                listOf("7", "8", "9", "00"),
                listOf("4", "5", "6", "1"),
                listOf("2", "3", "0", "CP")
            )

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(vGap, Alignment.Bottom)
            ) {
                grid.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        row.forEach { key ->
                            val isDigitValid = when (key) {
                                "AC", "BS", "CP" -> true
                                "00" -> activeBase >= 2
                                else -> {
                                    val digitVal = key.toIntOrNull(16)
                                    digitVal != null && digitVal < activeBase
                                }
                            }
                            val isAction = key in listOf("AC", "BS", "CP")
                            val isHex = key in listOf("A", "B", "C", "D", "E", "F")
                            CalcKey(
                                label = if (key == "CP") "Copy" else key,
                                backgroundColor = when {
                                    key == "CP" -> colors.keyEq
                                    isAction -> colors.keyFunc
                                    isHex -> colors.keyOperator
                                    else -> colors.keyDigit
                                },
                                pressedColor = when {
                                    key == "CP" -> colors.keyEqPressed
                                    isAction -> colors.keyFuncPressed
                                    isHex -> colors.keyOperatorPressed
                                    else -> colors.keyDigitPressed
                                },
                                contentColor = when {
                                    key == "CP" -> colors.keyEqText
                                    isAction -> colors.keyFuncText
                                    isHex -> colors.keyOperatorText
                                    else -> colors.textPrimary
                                },
                                shape = colors.keyShape(isOperator = isHex, isEquals = key == "CP"),
                                borderColor = when {
                                    key == "CP" -> if (colors.isCyber) colors.accent else if (colors.isGlass) Color.White.copy(alpha = 0.45f) else Color.Transparent
                                    isAction -> colors.keyFuncBorder
                                    isHex -> colors.keyOperatorBorder
                                    else -> colors.keyDigitBorder
                                },
                                isGlass = colors.isGlass,
                                isLight = colors.isLight,
                                isRetro = colors.isRetro,
                                isCyberGlow = colors.isCyber && (isHex || key == "CP"),
                                fontSize = if (key == "CP" || key == "AC") 17.sp else 21.sp,
                                enabled = isDigitValid,
                                hapticsEnabled = hapticsEnabled,
                                isBackspace = key == "BS",
                                modifier = Modifier.size(width = cellW, height = keyH),
                                onClick = {
                                    when (key) {
                                        "AC" -> inputText = ""
                                        "BS" -> if (inputText.isNotEmpty()) inputText = inputText.dropLast(1)
                                        "CP" -> {
                                            val curVal = bases.firstOrNull { it.first == activeBase }?.third ?: ""
                                            val clip = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            clip.setPrimaryClip(ClipData.newPlainText("NumberSystem", curVal))
                                            Toast.makeText(context, "Copied $curVal", Toast.LENGTH_SHORT).show()
                                        }
                                        else -> {
                                            if (inputText == "0" && (key == "0" || key == "00")) return@CalcKey
                                            if (inputText.length < 32) {
                                                inputText = if (inputText == "0") key else inputText + key
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
