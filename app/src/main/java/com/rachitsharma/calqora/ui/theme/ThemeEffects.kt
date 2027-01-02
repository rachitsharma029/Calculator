package com.rachitsharma.calqora.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Lightweight, GPU-friendly ambient theme backdrop drawn behind the whole app.
 * Provides authentic refractive color orbs for iOS Liquid Glass, dot-matrix grid
 * for Nothing OS, and subtle tech grid for Cyber Neon — silky smooth on high-Hz screens.
 */
@Composable
fun ThemeBackdrop(
    colors: CalcColors,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        when {
            colors.isGlass -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    // Ambient refractive orbs so translucent glass cards & keys shine with depth
                    val orb1 = if (colors.isLight) Color(0x557CC4FF) else Color(0x4A2B4DFF)
                    val orb2 = if (colors.isLight) Color(0x50FFB3D9) else colors.accent.copy(alpha = 0.28f)
                    val orb3 = if (colors.isLight) Color(0x48FFD89A) else Color(0x3D9B2CFF)

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(orb1, Color.Transparent),
                            center = Offset(w * 0.16f, h * 0.18f),
                            radius = w * 0.72f
                        ),
                        radius = w * 0.72f,
                        center = Offset(w * 0.16f, h * 0.18f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(orb2, Color.Transparent),
                            center = Offset(w * 0.86f, h * 0.56f),
                            radius = w * 0.78f
                        ),
                        radius = w * 0.78f,
                        center = Offset(w * 0.86f, h * 0.56f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(orb3, Color.Transparent),
                            center = Offset(w * 0.22f, h * 0.84f),
                            radius = w * 0.65f
                        ),
                        radius = w * 0.65f,
                        center = Offset(w * 0.22f, h * 0.84f)
                    )
                }
            }

            colors.isNothing -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val dotColor = if (colors.isLight) Color(0x1D000000) else Color(0x18FFFFFF)
                    val step = 22.dp.toPx()
                    val radius = 1.25.dp.toPx()
                    var y = step / 2f
                    while (y < size.height) {
                        var x = step / 2f
                        while (x < size.width) {
                            drawCircle(color = dotColor, radius = radius, center = Offset(x, y))
                            x += step
                        }
                        y += step
                    }
                }
            }

            colors.isCyber -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val lineColor = colors.accent.copy(alpha = if (colors.isLight) 0.08f else 0.07f)
                    val step = 36.dp.toPx()
                    val stroke = 0.75.dp.toPx()
                    var x = 0f
                    while (x <= size.width) {
                        drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = stroke)
                        x += step
                    }
                    var y = 0f
                    while (y <= size.height) {
                        drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeWidth = stroke)
                        y += step
                    }
                    // Subtle corner glow
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(colors.accent.copy(alpha = 0.14f), Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.14f),
                            radius = size.width * 0.65f
                        ),
                        radius = size.width * 0.65f,
                        center = Offset(size.width * 0.85f, size.height * 0.14f)
                    )
                }
            }
        }
        content()
    }
}

/** Applies glass specular rim or crisp matte border depending on the active AppStyle */
fun Modifier.themedSurface(
    colors: CalcColors,
    shape: Shape = RoundedCornerShape(colors.cardRadiusDp.dp),
    fill: Color = colors.surface
): Modifier = if (colors.isGlass) {
    this
        .clip(shape)
        .background(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (colors.isLight) 0.72f else 0.18f),
                    fill,
                    Color.White.copy(alpha = if (colors.isLight) 0.36f else 0.06f)
                )
            ),
            shape = shape
        )
        .border(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (colors.isLight) 0.90f else 0.45f),
                    Color.White.copy(alpha = if (colors.isLight) 0.28f else 0.08f),
                    Color.White.copy(alpha = if (colors.isLight) 0.62f else 0.24f)
                )
            ),
            shape = shape
        )
} else {
    this
        .clip(shape)
        .background(fill, shape)
        .border(0.75.dp, colors.surfaceBorder, shape)
}
