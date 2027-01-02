package com.rachitsharma.calqora.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rachitsharma.calqora.engine.AngleUnit
import com.rachitsharma.calqora.engine.MathEngine
import com.rachitsharma.calqora.engine.NumberFormatStyle
import com.rachitsharma.calqora.ui.components.CalcKey
import com.rachitsharma.calqora.ui.theme.LocalCalcColors

@Composable
fun CalculatorScreen(
    expression: String,
    previewText: String,
    isError: Boolean,
    justEvaluated: Boolean,
    isScientific: Boolean,
    angleUnit: AngleUnit,
    inverseMode: Boolean,
    formatStyle: NumberFormatStyle,
    hapticsEnabled: Boolean,
    onAppend: (String) -> Unit,
    onOperator: (String) -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onEquals: () -> Unit,
    onSelectAngle: (AngleUnit) -> Unit,
    onToggleInverse: () -> Unit,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalcColors.current
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val formattedExpr = MathEngine.formatExpressionWithGrouping(expression, formatStyle).ifEmpty { "" }

    LaunchedEffect(formattedExpr) {
        if (scrollState.maxValue > 0) {
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(bottom = 16.dp)
    ) {
        // Display area (framed LCD screen in Retro Casio mode!)
        val hasDisplayFrame = colors.displayCardBg != Color.Transparent
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(if (isScientific) 0.30f else 0.36f)
                .then(
                    if (hasDisplayFrame) {
                        Modifier
                            .padding(top = 6.dp, bottom = 10.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.displayCardBg, RoundedCornerShape(16.dp))
                            .border(1.5.dp, colors.displayCardBorder, RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp)
                    } else Modifier
                )
                .pointerInput(Unit) {
                    var dragSum = 0f
                    detectVerticalDragGestures(
                        onDragEnd = {
                            if (dragSum > 70f) onOpenHistory()
                            dragSum = 0f
                        },
                        onDragCancel = { dragSum = 0f },
                        onVerticalDrag = { _, dragAmount ->
                            if (dragAmount > 0f) dragSum += dragAmount
                        }
                    )
                }
                .clickable(enabled = formattedExpr.isNotEmpty()) {
                    val clip = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clip.setPrimaryClip(ClipData.newPlainText("Calqora", formattedExpr))
                    Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                },
            contentAlignment = Alignment.BottomEnd
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Bottom
            ) {
                if (isScientific) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(colors.pillTrack)
                                .border(0.75.dp, colors.surfaceBorder, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = angleUnit.label.uppercase(),
                                color = colors.accent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (inverseMode) {
                            Spacer(Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(colors.accentContainer)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "INV",
                                    color = colors.accent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                val exprFontSize = when {
                    formattedExpr.length <= 9 -> if (isScientific) 48.sp else 58.sp
                    formattedExpr.length <= 13 -> if (isScientific) 40.sp else 46.sp
                    formattedExpr.length <= 18 -> if (isScientific) 32.sp else 36.sp
                    else -> 28.sp
                }

                val animEnabled = com.rachitsharma.calqora.ui.theme.LocalAnimationsEnabled.current
                val displayFont = com.rachitsharma.calqora.ui.theme.LocalDisplayFontFamily.current

                val exprScale = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(1f) }
                LaunchedEffect(justEvaluated, formattedExpr) {
                    if (justEvaluated && animEnabled) {
                        exprScale.snapTo(0.91f)
                        exprScale.animateTo(
                            targetValue = 1f,
                            animationSpec = androidx.compose.animation.core.spring(
                                dampingRatio = androidx.compose.animation.core.Spring.DampingRatioMediumBouncy,
                                stiffness = androidx.compose.animation.core.Spring.StiffnessMedium
                            )
                        )
                    } else {
                        exprScale.snapTo(1f)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(scrollState),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Text(
                        text = formattedExpr.ifEmpty { " " },
                        color = if (justEvaluated && isError) colors.danger else colors.textPrimary,
                        fontSize = exprFontSize,
                        lineHeight = exprFontSize * 1.15f,
                        fontWeight = FontWeight.Medium,
                        fontFamily = displayFont,
                        maxLines = 1,
                        textAlign = TextAlign.End,
                        modifier = Modifier.graphicsLayer {
                            scaleX = exprScale.value
                            scaleY = exprScale.value
                            transformOrigin = TransformOrigin(1f, 0.5f)
                        },
                        style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")
                    )
                }

                Spacer(Modifier.height(6.dp))

                AnimatedContent(
                    targetState = previewText,
                    transitionSpec = {
                        if (animEnabled) {
                            (androidx.compose.animation.slideInVertically(tween(150)) { it / 2 } + fadeIn(tween(130))) togetherWith
                                (androidx.compose.animation.slideOutVertically(tween(120)) { -it / 2 } + fadeOut(tween(100)))
                        } else {
                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        }
                    },
                    label = "previewAnim"
                ) { preview ->
                    Text(
                        text = preview.ifEmpty { " " },
                        color = if (isError) colors.danger else colors.textSecondary,
                        fontSize = if (isScientific) 22.sp else 26.sp,
                        fontWeight = FontWeight.Normal,
                        fontFamily = displayFont,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End,
                        style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")
                    )
                }
            }
        }

        // Subtle drag handle for History
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (colors.isGlass) Color.White.copy(alpha = 0.28f) else colors.surfaceBorder)
                    .clickable { onOpenHistory() }
            )
        }

        // Keypad grid
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(if (isScientific) 0.70f else 0.64f)
        ) {
            if (isScientific) {
                ScientificKeypad(
                    maxWidth = maxWidth,
                    maxHeight = maxHeight,
                    angleUnit = angleUnit,
                    inverseMode = inverseMode,
                    hapticsEnabled = hapticsEnabled,
                    onAppend = onAppend,
                    onOperator = onOperator,
                    onClear = onClear,
                    onBackspace = onBackspace,
                    onEquals = onEquals,
                    onSelectAngle = onSelectAngle,
                    onToggleInverse = onToggleInverse
                )
            } else {
                BasicKeypad(
                    maxWidth = maxWidth,
                    maxHeight = maxHeight,
                    hapticsEnabled = hapticsEnabled,
                    onAppend = onAppend,
                    onOperator = onOperator,
                    onClear = onClear,
                    onBackspace = onBackspace,
                    onEquals = onEquals
                )
            }
        }
    }
}

@Composable
private fun BasicKeypad(
    maxWidth: Dp,
    maxHeight: Dp,
    hapticsEnabled: Boolean,
    onAppend: (String) -> Unit,
    onOperator: (String) -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onEquals: () -> Unit
) {
    val colors = LocalCalcColors.current
    val gap = 12.dp
    val cols = 4
    val rows = 5
    val cellW = (maxWidth - gap * (cols - 1)) / cols
    val cellH = (maxHeight - gap * (rows - 1)) / rows
    val keySize = minOf(cellW, cellH)
    val verticalGap = ((maxHeight - keySize * rows) / (rows - 1)).coerceAtLeast(8.dp)

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(verticalGap, Alignment.Bottom)
    ) {
        val rowSpecs = listOf(
            listOf("AC", "%", "BS", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "−"),
            listOf("1", "2", "3", "+"),
            listOf("00", "0", ".", "=")
        )
        rowSpecs.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                row.forEach { key ->
                    val isEq = key == "="
                    val isFunc = key in listOf("AC", "%", "BS")
                    val isOp = key in listOf("÷", "×", "−", "+")
                    val bg = when {
                        isEq -> colors.keyEq
                        isFunc -> colors.keyFunc
                        isOp -> colors.keyOperator
                        else -> colors.keyDigit
                    }
                    val pressed = when {
                        isEq -> colors.keyEqPressed
                        isFunc -> colors.keyFuncPressed
                        isOp -> colors.keyOperatorPressed
                        else -> colors.keyDigitPressed
                    }
                    val fg = when {
                        isEq -> colors.keyEqText
                        isFunc -> colors.keyFuncText
                        isOp -> colors.keyOperatorText
                        else -> colors.textPrimary
                    }
                    val bdr = when {
                        isEq -> if (colors.isCyber) colors.accent else if (colors.isGlass) Color.White.copy(alpha = 0.5f) else Color.Transparent
                        isFunc -> colors.keyFuncBorder
                        isOp -> colors.keyOperatorBorder
                        else -> colors.keyDigitBorder
                    }
                    val fontSize = when {
                        key == "AC" -> 22.sp
                        key == "00" -> 24.sp
                        isOp || isEq -> 32.sp
                        else -> 28.sp
                    }

                    CalcKey(
                        label = key,
                        backgroundColor = bg,
                        pressedColor = pressed,
                        contentColor = fg,
                        shape = colors.keyShape(isOperator = isOp, isEquals = isEq),
                        borderColor = bdr,
                        isGlass = colors.isGlass,
                        isLight = colors.isLight,
                        isRetro = colors.isRetro,
                        isCyberGlow = colors.isCyber && (isOp || isEq || isFunc),
                        fontSize = fontSize,
                        fontWeight = if (isEq && colors.isRetro) FontWeight.Bold else FontWeight.Medium,
                        hapticsEnabled = hapticsEnabled,
                        isBackspace = key == "BS",
                        modifier = Modifier.size(keySize),
                        onLongClick = if (key == "BS") onClear else null,
                        onClick = {
                            when (key) {
                                "AC" -> onClear()
                                "BS" -> onBackspace()
                                "=" -> onEquals()
                                "÷", "×", "−", "+" -> onOperator(key)
                                else -> onAppend(key)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ScientificKeypad(
    maxWidth: Dp,
    maxHeight: Dp,
    angleUnit: AngleUnit,
    inverseMode: Boolean,
    hapticsEnabled: Boolean,
    onAppend: (String) -> Unit,
    onOperator: (String) -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onEquals: () -> Unit,
    onSelectAngle: (AngleUnit) -> Unit,
    onToggleInverse: () -> Unit
) {
    val colors = LocalCalcColors.current
    val gap = 9.dp
    val cols = 5
    val rows = 7
    val cellW = (maxWidth - gap * (cols - 1)) / cols
    val cellH = (maxHeight - gap * (rows - 1)) / rows
    val keySize = minOf(cellW, cellH)
    val verticalGap = ((maxHeight - keySize * rows) / (rows - 1)).coerceAtLeast(6.dp)

    val rowSpecs = listOf(
        listOf(if (inverseMode) "sin⁻¹" else "sin", if (inverseMode) "cos⁻¹" else "cos", if (inverseMode) "tan⁻¹" else "tan", "rad", "deg"),
        listOf(if (inverseMode) "10^" else "log", if (inverseMode) "e^" else "ln", "(", ")", "inv"),
        listOf(if (inverseMode) "1/x" else "!", "AC", "%", "BS", "÷"),
        listOf("^", "7", "8", "9", "×"),
        listOf(if (inverseMode) "x²" else "√", "4", "5", "6", "−"),
        listOf("π", "1", "2", "3", "+"),
        listOf("e", "00", "0", ".", "=")
    )

    val digits = setOf("0", "00", "1", "2", "3", "4", "5", "6", "7", "8", "9", ".")
    val ops = setOf("÷", "×", "−", "+")
    val topFunc = setOf("AC", "%", "BS")

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(verticalGap, Alignment.Bottom)
    ) {
        rowSpecs.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                row.forEach { key ->
                    val isEq = key == "="
                    val isDigit = key in digits
                    val isOp = key in ops
                    val isFunc = key in topFunc
                    val isActiveRad = key == "rad" && angleUnit == AngleUnit.RAD
                    val isActiveDeg = key == "deg" && angleUnit == AngleUnit.DEG
                    val isActiveInv = key == "inv" && inverseMode
                    val isHighlighted = isActiveRad || isActiveDeg || isActiveInv

                    val bg = when {
                        isEq -> colors.keyEq
                        isDigit -> colors.keyDigit
                        isOp -> colors.keyOperator
                        isFunc -> colors.keyFunc
                        else -> colors.keySci
                    }
                    val pressed = when {
                        isEq -> colors.keyEqPressed
                        isDigit -> colors.keyDigitPressed
                        isOp -> colors.keyOperatorPressed
                        isFunc -> colors.keyFuncPressed
                        else -> colors.keySciPressed
                    }
                    val fg = when {
                        isEq -> colors.keyEqText
                        isHighlighted -> colors.accent
                        isFunc -> colors.keyFuncText
                        isOp -> colors.keyOperatorText
                        isDigit -> colors.textPrimary
                        else -> colors.keySciText
                    }
                    val bdr = when {
                        isEq -> if (colors.isCyber) colors.accent else if (colors.isGlass) Color.White.copy(alpha = 0.45f) else Color.Transparent
                        isFunc -> colors.keyFuncBorder
                        isOp -> colors.keyOperatorBorder
                        else -> colors.keyDigitBorder
                    }
                    val fontSize = when {
                        key in listOf("sin⁻¹", "cos⁻¹", "tan⁻¹") -> 13.5.sp
                        key.length >= 3 -> 16.5.sp
                        isEq || isOp -> 26.sp
                        isDigit -> 22.sp
                        else -> 19.sp
                    }

                    CalcKey(
                        label = key,
                        backgroundColor = bg,
                        pressedColor = pressed,
                        contentColor = fg,
                        shape = colors.keyShape(isOperator = isOp, isEquals = isEq),
                        borderColor = bdr,
                        isGlass = colors.isGlass,
                        isLight = colors.isLight,
                        isRetro = colors.isRetro,
                        isCyberGlow = colors.isCyber && (isOp || isEq),
                        fontSize = fontSize,
                        fontWeight = if (isHighlighted || isEq) FontWeight.Bold else FontWeight.Medium,
                        hapticsEnabled = hapticsEnabled,
                        isBackspace = key == "BS",
                        modifier = Modifier.size(keySize),
                        onLongClick = if (key == "BS") onClear else null,
                        onClick = {
                            when (key) {
                                "AC" -> onClear()
                                "BS" -> onBackspace()
                                "=" -> onEquals()
                                "rad" -> onSelectAngle(AngleUnit.RAD)
                                "deg" -> onSelectAngle(AngleUnit.DEG)
                                "inv" -> onToggleInverse()
                                "sin", "cos", "tan", "log", "ln" -> onAppend("$key(")
                                "sin⁻¹", "cos⁻¹", "tan⁻¹" -> onAppend("$key(")
                                "10^" -> onAppend("10^(")
                                "e^" -> onAppend("e^(")
                                "1/x" -> onAppend("1÷(")
                                "x²" -> onAppend("²")
                                "√" -> onAppend("√(")
                                "÷", "×", "−", "+" -> onOperator(key)
                                else -> onAppend(key)
                            }
                        }
                    )
                }
            }
        }
    }
}
