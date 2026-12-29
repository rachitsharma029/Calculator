package com.rachitsharma.calculator.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.rachitsharma.calculator.R
import com.rachitsharma.calculator.data.ThemeMode

data class AppFontOption(
    val id: String,
    val name: String,
    val tag: String,
    val family: FontFamily
)

object AppFonts {
    val options: List<AppFontOption> = listOf(
        AppFontOption(
            id = "inter",
            name = "Inter",
            tag = "Clean Default",
            family = FontFamily(
                Font(R.font.inter_regular, FontWeight.Normal),
                Font(R.font.inter_medium, FontWeight.Medium),
                Font(R.font.inter_bold, FontWeight.Bold)
            )
        ),
        AppFontOption(
            id = "system",
            name = "System Default",
            tag = "Android Sans",
            family = FontFamily.SansSerif
        ),
        AppFontOption(
            id = "space_grotesk",
            name = "Space Grotesk",
            tag = "Geometric Tech",
            family = FontFamily(
                Font(R.font.space_grotesk_regular, FontWeight.Normal),
                Font(R.font.space_grotesk_medium, FontWeight.Medium),
                Font(R.font.space_grotesk_bold, FontWeight.Bold)
            )
        ),
        AppFontOption(
            id = "outfit",
            name = "Outfit",
            tag = "Modern Smooth",
            family = FontFamily(
                Font(R.font.outfit_regular, FontWeight.Normal),
                Font(R.font.outfit_medium, FontWeight.Medium),
                Font(R.font.outfit_bold, FontWeight.Bold)
            )
        ),
        AppFontOption(
            id = "plus_jakarta_sans",
            name = "Plus Jakarta Sans",
            tag = "Sharp UI",
            family = FontFamily(
                Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
                Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
                Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold)
            )
        ),
        AppFontOption(
            id = "barlow",
            name = "Barlow",
            tag = "Compact Digits",
            family = FontFamily(
                Font(R.font.barlow_regular, FontWeight.Normal),
                Font(R.font.barlow_medium, FontWeight.Medium),
                Font(R.font.barlow_bold, FontWeight.Bold)
            )
        ),
        AppFontOption(
            id = "dm_sans",
            name = "DM Sans",
            tag = "Minimal Balanced",
            family = FontFamily(
                Font(R.font.dm_sans_regular, FontWeight.Normal),
                Font(R.font.dm_sans_medium, FontWeight.Medium),
                Font(R.font.dm_sans_bold, FontWeight.Bold)
            )
        ),
        AppFontOption(
            id = "poppins",
            name = "Poppins",
            tag = "Bold Friendly",
            family = FontFamily(
                Font(R.font.poppins_regular, FontWeight.Normal),
                Font(R.font.poppins_medium, FontWeight.Medium),
                Font(R.font.poppins_bold, FontWeight.Bold)
            )
        ),
        AppFontOption(
            id = "sora",
            name = "Sora",
            tag = "Futuristic",
            family = FontFamily(
                Font(R.font.sora_regular, FontWeight.Normal),
                Font(R.font.sora_medium, FontWeight.Medium),
                Font(R.font.sora_bold, FontWeight.Bold)
            )
        ),
        AppFontOption(
            id = "jetbrains_mono",
            name = "JetBrains Mono",
            tag = "Monospace",
            family = FontFamily(
                Font(R.font.jetbrains_mono_regular, FontWeight.Normal),
                Font(R.font.jetbrains_mono_medium, FontWeight.Medium),
                Font(R.font.jetbrains_mono_bold, FontWeight.Bold)
            )
        ),
        AppFontOption(
            id = "fira_code",
            name = "Fira Code",
            tag = "Dev Mono",
            family = FontFamily(
                Font(R.font.fira_code_regular, FontWeight.Normal),
                Font(R.font.fira_code_medium, FontWeight.Medium),
                Font(R.font.fira_code_bold, FontWeight.Bold)
            )
        )
    )

    fun byId(id: String): AppFontOption = options.firstOrNull { it.id == id } ?: options.first()
}

data class AccentPreset(val name: String, val hex: String)

object AccentPresets {
    val list = listOf(
        AccentPreset("Crimson Red", "#E52521"),
        AccentPreset("Blood Red", "#C62828"),
        AccentPreset("Ruby Rose", "#E11D48"),
        AccentPreset("Ember Orange", "#F97316"),
        AccentPreset("Amber Gold", "#F59E0B"),
        AccentPreset("Emerald", "#10B981"),
        AccentPreset("Cyber Cyan", "#06B6D4"),
        AccentPreset("Electric Blue", "#3B82F6"),
        AccentPreset("Royal Violet", "#8B5CF6"),
        AccentPreset("Monochrome", "#E4E4E7")
    )
}

fun parseHexColor(hex: String): Color? {
    val clean = hex.trim().removePrefix("#").uppercase()
    if (clean.length != 6 && clean.length != 8) return null
    return try {
        val value = clean.toLong(16)
        if (clean.length == 6) {
            Color((0xFF000000L or value).toInt())
        } else {
            Color(value.toInt())
        }
    } catch (_: Exception) {
        null
    }
}

fun colorToHex(color: Color): String {
    val r = (color.red * 255f).toInt().coerceIn(0, 255)
    val g = (color.green * 255f).toInt().coerceIn(0, 255)
    val b = (color.blue * 255f).toInt().coerceIn(0, 255)
    return String.format("#%02X%02X%02X", r, g, b)
}

fun contrastOn(color: Color): Color {
    return if (color.luminance() > 0.52f) Color(0xFF0D0D0F) else Color(0xFFFFFFFF)
}

@Immutable
data class CalcColors(
    val isLight: Boolean,
    val isAmoled: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceBorder: Color,
    val divider: Color,
    val pillTrack: Color,
    val pillActive: Color,
    val keyDigit: Color,
    val keyDigitPressed: Color,
    val keyFunc: Color,
    val keyFuncPressed: Color,
    val keyOperator: Color,
    val keyOperatorPressed: Color,
    val keySci: Color,
    val keySciPressed: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accent: Color,
    val accentPressed: Color,
    val onAccent: Color,
    val accentContainer: Color,
    val danger: Color,
    val chaiAccent: Color,
    val chaiContainer: Color
)

val LocalCalcColors = staticCompositionLocalOf {
    buildCalcColors(isLight = false, isAmoled = true, accent = Color(0xFFE52521))
}

fun buildCalcColors(isLight: Boolean, isAmoled: Boolean, accent: Color): CalcColors {
    val onAccent = contrastOn(accent)
    return if (isLight) {
        val bg = Color(0xFFF4F4F6)
        val surf = Color(0xFFFFFFFF)
        val elev = Color(0xFFEAEAEF)
        CalcColors(
            isLight = true,
            isAmoled = false,
            background = bg,
            surface = surf,
            surfaceElevated = elev,
            surfaceBorder = Color(0xFFDDDDE3),
            divider = Color(0xFFE5E5EA),
            pillTrack = Color(0xFFE6E6EC),
            pillActive = Color(0xFFFFFFFF),
            keyDigit = Color(0xFFFFFFFF),
            keyDigitPressed = Color(0xFFE8E8EE),
            keyFunc = Color(0xFFE4E4EB),
            keyFuncPressed = Color(0xFFD4D4DC),
            keyOperator = Color(0xFFEAEAF0),
            keyOperatorPressed = Color(0xFFD8D8E0),
            keySci = Color(0xFFEDEDF2),
            keySciPressed = Color(0xFFDADAE2),
            textPrimary = Color(0xFF111114),
            textSecondary = Color(0xFF61616B),
            textTertiary = Color(0xFF8C8C96),
            accent = accent,
            accentPressed = lerp(accent, Color.Black, 0.16f),
            onAccent = onAccent,
            accentContainer = lerp(surf, accent, 0.13f),
            danger = Color(0xFFD92626),
            chaiAccent = Color(0xFFB45309),
            chaiContainer = Color(0xFFFEF3C7)
        )
    } else if (isAmoled) {
        val bg = Color(0xFF000000)
        val surf = Color(0xFF0B0B0D)
        val elev = Color(0xFF141417)
        CalcColors(
            isLight = false,
            isAmoled = true,
            background = bg,
            surface = surf,
            surfaceElevated = elev,
            surfaceBorder = Color(0xFF1F1F24),
            divider = Color(0xFF1A1A1F),
            pillTrack = Color(0xFF0E0E11),
            pillActive = Color(0xFF232328),
            keyDigit = Color(0xFF202024),
            keyDigitPressed = Color(0xFF303037),
            keyFunc = Color(0xFF131316),
            keyFuncPressed = Color(0xFF222228),
            keyOperator = Color(0xFF161619),
            keyOperatorPressed = Color(0xFF26262C),
            keySci = Color(0xFF111114),
            keySciPressed = Color(0xFF212127),
            textPrimary = Color(0xFFF6F6F8),
            textSecondary = Color(0xFF9C9CA6),
            textTertiary = Color(0xFF6D6D76),
            accent = accent,
            accentPressed = lerp(accent, Color.Black, 0.2f),
            onAccent = onAccent,
            accentContainer = lerp(surf, accent, 0.18f),
            danger = Color(0xFFFF4D4D),
            chaiAccent = Color(0xFFF5B342),
            chaiContainer = Color(0xFF1F1709)
        )
    } else {
        val bg = Color(0xFF0E0E11)
        val surf = Color(0xFF18181C)
        val elev = Color(0xFF222228)
        CalcColors(
            isLight = false,
            isAmoled = false,
            background = bg,
            surface = surf,
            surfaceElevated = elev,
            surfaceBorder = Color(0xFF2C2C34),
            divider = Color(0xFF25252C),
            pillTrack = Color(0xFF16161A),
            pillActive = Color(0xFF2D2D34),
            keyDigit = Color(0xFF2A2A30),
            keyDigitPressed = Color(0xFF3B3B43),
            keyFunc = Color(0xFF1D1D22),
            keyFuncPressed = Color(0xFF2D2D35),
            keyOperator = Color(0xFF1F1F25),
            keyOperatorPressed = Color(0xFF303039),
            keySci = Color(0xFF1A1A1F),
            keySciPressed = Color(0xFF2B2B33),
            textPrimary = Color(0xFFF5F5F7),
            textSecondary = Color(0xFFA0A0AA),
            textTertiary = Color(0xFF72727C),
            accent = accent,
            accentPressed = lerp(accent, Color.Black, 0.2f),
            onAccent = onAccent,
            accentContainer = lerp(surf, accent, 0.18f),
            danger = Color(0xFFFF5252),
            chaiAccent = Color(0xFFF5B342),
            chaiContainer = Color(0xFF281F0E)
        )
    }
}

private fun buildTypography(family: FontFamily): Typography = Typography(
    displayLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 52.sp),
    displayMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 36.sp),
    headlineSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 22.sp),
    titleLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 18.sp),
    titleMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 16.sp),
    bodyLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 15.sp),
    bodyMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 13.sp),
    labelLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 14.sp),
    labelMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 12.sp),
    labelSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 11.sp)
)

@Composable
fun CalculatorTheme(
    themeMode: ThemeMode,
    accentHex: String,
    fontId: String,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isLight = when (themeMode) {
        ThemeMode.LIGHT -> true
        ThemeMode.DARK, ThemeMode.AMOLED -> false
        ThemeMode.SYSTEM -> !systemDark
    }
    val isAmoled = themeMode == ThemeMode.AMOLED
    val accent = parseHexColor(accentHex) ?: Color(0xFFE52521)
    val calcColors = buildCalcColors(isLight = isLight, isAmoled = isAmoled, accent = accent)
    val fontFamily = AppFonts.byId(fontId).family

    val m3Scheme = if (isLight) {
        lightColorScheme(
            primary = calcColors.accent,
            onPrimary = calcColors.onAccent,
            primaryContainer = calcColors.accentContainer,
            background = calcColors.background,
            surface = calcColors.surface,
            surfaceVariant = calcColors.surfaceElevated,
            onBackground = calcColors.textPrimary,
            onSurface = calcColors.textPrimary,
            onSurfaceVariant = calcColors.textSecondary,
            outline = calcColors.surfaceBorder
        )
    } else {
        darkColorScheme(
            primary = calcColors.accent,
            onPrimary = calcColors.onAccent,
            primaryContainer = calcColors.accentContainer,
            background = calcColors.background,
            surface = calcColors.surface,
            surfaceVariant = calcColors.surfaceElevated,
            onBackground = calcColors.textPrimary,
            onSurface = calcColors.textPrimary,
            onSurfaceVariant = calcColors.textSecondary,
            outline = calcColors.surfaceBorder
        )
    }

    CompositionLocalProvider(LocalCalcColors provides calcColors) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = buildTypography(fontFamily),
            content = content
        )
    }
}
