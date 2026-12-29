package com.rachitsharma.calculator.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Tactile calculator key with optically centered vector glyphs for operators (+, −, ×, ÷, =, ., ⌫)
 * so alignment is pixel-exact across every font family.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CalcKey(
    label: String,
    backgroundColor: Color,
    pressedColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    borderColor: Color = Color.Transparent,
    fontSize: TextUnit = 26.sp,
    fontWeight: FontWeight = FontWeight.Medium,
    enabled: Boolean = true,
    hapticsEnabled: Boolean = true,
    isBackspace: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "keyScale"
    )
    val bg by animateColorAsState(
        targetValue = if (isPressed && enabled) pressedColor else backgroundColor,
        animationSpec = tween(durationMillis = 70),
        label = "keyBg"
    )

    val effectiveAlpha = if (enabled) 1f else 0.30f
    val glyphSize = when {
        fontSize.value >= 30f -> 26.dp
        fontSize.value >= 24f -> 22.dp
        fontSize.value >= 19f -> 20.dp
        else -> 18.dp
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = effectiveAlpha
            }
            .clip(CircleShape)
            .background(bg, CircleShape)
            .then(
                if (borderColor != Color.Transparent) {
                    Modifier.border(0.75.dp, borderColor, CircleShape)
                } else Modifier
            )
            .combinedClickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onLongClick = onLongClick?.let { cb ->
                    {
                        if (hapticsEnabled) {
                            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                        }
                        cb()
                    }
                },
                onClick = {
                    if (hapticsEnabled) {
                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    }
                    onClick()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        when {
            isBackspace -> BackspaceGlyph(color = contentColor, size = glyphSize)
            label == "+" -> PlusGlyph(color = contentColor, size = glyphSize)
            label == "−" -> MinusGlyph(color = contentColor, size = glyphSize)
            label == "×" -> TimesGlyph(color = contentColor, size = glyphSize)
            label == "÷" -> DivideGlyph(color = contentColor, size = glyphSize)
            label == "=" -> EqualsGlyph(color = contentColor, size = glyphSize)
            label == "." -> DotGlyph(color = contentColor, size = glyphSize)
            else -> {
                Text(
                    text = label,
                    color = contentColor,
                    fontSize = fontSize,
                    lineHeight = fontSize,
                    fontWeight = fontWeight,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    style = LocalTextStyle.current.copy(
                        fontFeatureSettings = "tnum",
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

@Composable
fun PlusGlyph(color: Color, size: Dp = 24.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val arm = w * 0.36f
        val stroke = w * 0.11f
        drawLine(color, Offset(cx - arm, cy), Offset(cx + arm, cy), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color, Offset(cx, cy - arm), Offset(cx, cy + arm), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

@Composable
fun MinusGlyph(color: Color, size: Dp = 24.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val cy = this.size.height / 2f
        val cx = w / 2f
        val arm = w * 0.36f
        val stroke = w * 0.11f
        drawLine(color, Offset(cx - arm, cy), Offset(cx + arm, cy), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

@Composable
fun TimesGlyph(color: Color, size: Dp = 24.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val arm = w * 0.27f
        val stroke = w * 0.11f
        drawLine(color, Offset(cx - arm, cy - arm), Offset(cx + arm, cy + arm), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color, Offset(cx + arm, cy - arm), Offset(cx - arm, cy + arm), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

@Composable
fun DivideGlyph(color: Color, size: Dp = 24.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val arm = w * 0.36f
        val stroke = w * 0.11f
        val dotR = w * 0.085f
        val dotOff = h * 0.27f
        drawLine(color, Offset(cx - arm, cy), Offset(cx + arm, cy), strokeWidth = stroke, cap = StrokeCap.Round)
        drawCircle(color, radius = dotR, center = Offset(cx, cy - dotOff))
        drawCircle(color, radius = dotR, center = Offset(cx, cy + dotOff))
    }
}

@Composable
fun EqualsGlyph(color: Color, size: Dp = 24.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val arm = w * 0.36f
        val off = h * 0.165f
        val stroke = w * 0.115f
        drawLine(color, Offset(cx - arm, cy - off), Offset(cx + arm, cy - off), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color, Offset(cx - arm, cy + off), Offset(cx + arm, cy + off), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

@Composable
fun DotGlyph(color: Color, size: Dp = 24.dp) {
    Canvas(modifier = Modifier.size(size)) {
        drawCircle(
            color = color,
            radius = this.size.width * 0.105f,
            center = Offset(this.size.width / 2f, this.size.height / 2f)
        )
    }
}

/** Exact pentagon-left backspace glyph with inner X optically centered */
@Composable
fun BackspaceGlyph(color: Color, size: Dp = 24.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = w * 0.09f
        val path = Path().apply {
            moveTo(w * 0.33f, h * 0.21f)
            lineTo(w * 0.90f, h * 0.21f)
            lineTo(w * 0.90f, h * 0.79f)
            lineTo(w * 0.33f, h * 0.79f)
            lineTo(w * 0.10f, h * 0.50f)
            close()
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        val cx = w * 0.58f
        val cy = h * 0.50f
        val r = w * 0.125f
        drawLine(color, Offset(cx - r, cy - r), Offset(cx + r, cy + r), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color, Offset(cx + r, cy - r), Offset(cx - r, cy + r), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

/** Minimal vertical 3 dots icon optically centered */
@Composable
fun MoreDotsGlyph(color: Color, size: Dp = 20.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val cx = this.size.width / 2f
        val r = this.size.width * 0.095f
        drawCircle(color, r, Offset(cx, this.size.height * 0.22f))
        drawCircle(color, r, Offset(cx, this.size.height * 0.50f))
        drawCircle(color, r, Offset(cx, this.size.height * 0.78f))
    }
}
