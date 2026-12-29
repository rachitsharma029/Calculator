package com.rachitsharma.calculator.ui.screens

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.rachitsharma.calculator.data.AppSettings
import com.rachitsharma.calculator.ui.theme.LocalCalcColors
import com.rachitsharma.calculator.ui.theme.colorToHex
import com.rachitsharma.calculator.ui.theme.contrastOn
import com.rachitsharma.calculator.ui.theme.parseHexColor

@Composable
fun HexColorPickerDialog(
    initialHex: String,
    onDismiss: () -> Unit,
    onApply: (String) -> Unit
) {
    val colors = LocalCalcColors.current
    val initialColor = parseHexColor(initialHex) ?: Color(0xFFE52521)
    val initialHsv = remember(initialHex) {
        val arr = FloatArray(3)
        AndroidColor.colorToHSV(initialColor.toArgb(), arr)
        arr
    }

    var hue by remember { mutableFloatStateOf(initialHsv[0]) }
    var sat by remember { mutableFloatStateOf(initialHsv[1]) }
    var value by remember { mutableFloatStateOf(initialHsv[2]) }
    var hexInput by remember { mutableStateOf(colorToHex(initialColor)) }
    var hexError by remember { mutableStateOf(false) }

    val activeColor = remember(hue, sat, value) {
        Color(AndroidColor.HSVToColor(floatArrayOf(hue, sat, value)))
    }

    fun syncHexFromHsv() {
        hexInput = colorToHex(Color(AndroidColor.HSVToColor(floatArrayOf(hue, sat, value))))
        hexError = false
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(if (colors.isAmoled) Color(0xFF08080A) else colors.surface)
                .border(1.dp, colors.surfaceBorder, RoundedCornerShape(28.dp))
                .padding(20.dp)
        ) {
            Text(
                text = "Custom Accent Color",
                color = colors.textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Pick on the pad or enter any 6-digit hex code",
                color = colors.textSecondary,
                fontSize = 12.5.sp,
                modifier = Modifier.padding(top = 2.dp, bottom = 14.dp)
            )

            // Saturation / Value 2D pad
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(0.75.dp, colors.surfaceBorder, RoundedCornerShape(14.dp))
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            sat = (offset.x / size.width).coerceIn(0f, 1f)
                            value = 1f - (offset.y / size.height).coerceIn(0f, 1f)
                            syncHexFromHsv()
                        }
                    }
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            sat = (change.position.x / size.width).coerceIn(0f, 1f)
                            value = 1f - (change.position.y / size.height).coerceIn(0f, 1f)
                            syncHexFromHsv()
                        }
                    }
            ) {
                val baseHue = Color(AndroidColor.HSVToColor(floatArrayOf(hue, 1f, 1f)))
                drawRect(Brush.horizontalGradient(listOf(Color.White, baseHue)))
                drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))

                val cx = sat * size.width
                val cy = (1f - value) * size.height
                drawCircle(Color.Black, radius = 11.dp.toPx(), center = Offset(cx, cy), style = Stroke(width = 4.dp.toPx()))
                drawCircle(Color.White, radius = 9.dp.toPx(), center = Offset(cx, cy), style = Stroke(width = 2.5.dp.toPx()))
            }

            Spacer(Modifier.height(14.dp))

            // Hue slider bar
            val hueStops = remember {
                listOf(
                    Color(0xFFFF0000),
                    Color(0xFFFFFF00),
                    Color(0xFF00FF00),
                    Color(0xFF00FFFF),
                    Color(0xFF0000FF),
                    Color(0xFFFF00FF),
                    Color(0xFFFF0000)
                )
            }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .border(0.75.dp, colors.surfaceBorder, RoundedCornerShape(13.dp))
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            hue = (offset.x / size.width).coerceIn(0f, 1f) * 360f
                            syncHexFromHsv()
                        }
                    }
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            hue = (change.position.x / size.width).coerceIn(0f, 1f) * 360f
                            syncHexFromHsv()
                        }
                    }
            ) {
                drawRect(Brush.horizontalGradient(hueStops))
                val tx = (hue / 360f) * size.width
                drawCircle(Color.White, radius = 10.dp.toPx(), center = Offset(tx, size.height / 2f), style = Stroke(width = 3.dp.toPx()))
            }

            Spacer(Modifier.height(14.dp))

            // Hex input + Live swatch preview
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(activeColor)
                        .border(1.dp, colors.surfaceBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "=",
                        color = contrastOn(activeColor),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(12.dp))
                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { raw ->
                        val cleaned = raw.uppercase().filter { it == '#' || it in '0'..'9' || it in 'A'..'F' }.take(7)
                        hexInput = cleaned
                        val parsed = parseHexColor(cleaned)
                        if (parsed != null && cleaned.removePrefix("#").length == 6) {
                            val hsv = FloatArray(3)
                            AndroidColor.colorToHSV(parsed.toArgb(), hsv)
                            hue = hsv[0]; sat = hsv[1]; value = hsv[2]
                            hexError = false
                        } else {
                            hexError = true
                        }
                    },
                    label = { Text("Hex Code", color = colors.textSecondary) },
                    isError = hexError,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = activeColor,
                        unfocusedBorderColor = colors.surfaceBorder,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary,
                        focusedContainerColor = colors.surfaceElevated,
                        unfocusedContainerColor = colors.surfaceElevated
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Reset Red",
                    color = colors.textSecondary,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            val def = parseHexColor(AppSettings.DEFAULT_ACCENT_HEX)!!
                            val hsv = FloatArray(3)
                            AndroidColor.colorToHSV(def.toArgb(), hsv)
                            hue = hsv[0]; sat = hsv[1]; value = hsv[2]
                            hexInput = AppSettings.DEFAULT_ACCENT_HEX
                            hexError = false
                        }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surfaceElevated)
                            .clickable { onDismiss() }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text("Cancel", color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(activeColor)
                            .clickable {
                                val finalHex = colorToHex(activeColor)
                                onApply(finalHex)
                            }
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        Text("Apply", color = contrastOn(activeColor), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
