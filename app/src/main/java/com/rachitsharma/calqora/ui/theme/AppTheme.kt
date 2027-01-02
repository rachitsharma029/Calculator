package com.rachitsharma.calqora.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rachitsharma.calqora.R
import com.rachitsharma.calqora.data.AppStyle
import com.rachitsharma.calqora.data.ThemeMode

data class AppFontOption(
    val id: String,
    val name: String,
    val tag: String,
    val family: FontFamily,
    val bodyFamily: FontFamily = family
)

object AppFonts {
    val options: List<AppFontOption> = listOf(
        AppFontOption(
            id = "inter",
            name = "Inter",
            tag = "Calqora • iOS Clean",
            family = FontFamily(
                Font(R.font.inter_regular, FontWeight.Normal),
                Font(R.font.inter_medium, FontWeight.Medium),
                Font(R.font.inter_bold, FontWeight.Bold)
            )
        ),
        AppFontOption(
            id = "manrope",
            name = "Manrope",
            tag = "iOS Liquid Glass",
            family = FontFamily(
                Font(R.font.manrope_regular, FontWeight.Normal),
                Font(R.font.manrope_medium, FontWeight.Medium),
                Font(R.font.manrope_bold, FontWeight.Bold)
            )
        ),
        AppFontOption(
            id = "doto",
            name = "Doto",
            tag = "Nothing OS Dot Matrix",
            family = FontFamily(
                Font(R.font.doto_regular, FontWeight.Normal),
                Font(R.font.doto_medium, FontWeight.Medium),
                Font(R.font.doto_bold, FontWeight.Bold)
            ),
            bodyFamily = FontFamily(
                Font(R.font.space_mono_regular, FontWeight.Normal),
                Font(R.font.space_mono_regular, FontWeight.Medium),
                Font(R.font.space_mono_bold, FontWeight.Bold)
            )
        ),
        AppFontOption(
            id = "rubik",
            name = "Rubik",
            tag = "Galaxy OS One UI",
            family = FontFamily(
                Font(R.font.rubik_regular, FontWeight.Normal),
                Font(R.font.rubik_medium, FontWeight.Medium),
                Font(R.font.rubik_bold, FontWeight.Bold)
            )
        ),
        AppFontOption(
            id = "albert_sans",
            name = "Albert Sans",
            tag = "Pixel Material",
            family = FontFamily(
                Font(R.font.albert_sans_regular, FontWeight.Normal),
                Font(R.font.albert_sans_medium, FontWeight.Medium),
                Font(R.font.albert_sans_bold, FontWeight.Bold)
            )
        ),
        AppFontOption(
            id = "chakra_petch",
            name = "Chakra Petch",
            tag = "Cyber Neon",
            family = FontFamily(
                Font(R.font.chakra_petch_regular, FontWeight.Normal),
                Font(R.font.chakra_petch_medium, FontWeight.Medium),
                Font(R.font.chakra_petch_bold, FontWeight.Bold)
            )
        ),
        AppFontOption(
            id = "share_tech_mono",
            name = "Share Tech Mono",
            tag = "Retro Casio LCD",
            family = FontFamily(
                Font(R.font.share_tech_mono_regular, FontWeight.Normal),
                Font(R.font.share_tech_mono_regular, FontWeight.Medium),
                Font(R.font.share_tech_mono_regular, FontWeight.Bold)
            )
        ),
        AppFontOption(
            id = "space_mono",
            name = "Space Mono",
            tag = "Industrial Mono",
            family = FontFamily(
                Font(R.font.space_mono_regular, FontWeight.Normal),
                Font(R.font.space_mono_regular, FontWeight.Medium),
                Font(R.font.space_mono_bold, FontWeight.Bold)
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
            tag = "Code Mono",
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
        AccentPreset("iOS Orange", "#FF9F0A"),
        AccentPreset("Galaxy Blue", "#3E7BFA"),
        AccentPreset("Ruby Rose", "#E11D48"),
        AccentPreset("Nothing Red", "#D71921"),
        AccentPreset("Emerald", "#10B981"),
        AccentPreset("Cyber Cyan", "#00F0FF"),
        AccentPreset("Pixel Blue", "#7CACF8"),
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
    val lum = color.luminance()
    val whiteContrast = (1.0f + 0.05f) / (lum + 0.05f)
    val darkLum = Color(0xFF0D0D0F).luminance()
    val darkContrast = (lum + 0.05f) / (darkLum + 0.05f)
    return if (darkContrast > whiteContrast) Color(0xFF0D0D0F) else Color(0xFFFFFFFF)
}

@Immutable
data class CalcColors(
    val isLight: Boolean,
    val isAmoled: Boolean,
    val style: AppStyle,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceBorder: Color,
    val divider: Color,
    val pillTrack: Color,
    val pillActive: Color,
    val keyDigit: Color,
    val keyDigitPressed: Color,
    val keyDigitBorder: Color,
    val keyFunc: Color,
    val keyFuncPressed: Color,
    val keyFuncText: Color,
    val keyFuncBorder: Color,
    val keyOperator: Color,
    val keyOperatorPressed: Color,
    val keyOperatorText: Color,
    val keyOperatorBorder: Color,
    val keySci: Color,
    val keySciPressed: Color,
    val keySciText: Color,
    val keyEq: Color,
    val keyEqPressed: Color,
    val keyEqText: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accent: Color,
    val accentPressed: Color,
    val onAccent: Color,
    val accentContainer: Color,
    val danger: Color,
    val chaiAccent: Color,
    val chaiContainer: Color,
    val displayCardBg: Color,
    val displayCardBorder: Color,
    val menuBg: Color,
    val isGlass: Boolean = false,
    val isNothing: Boolean = false,
    val isCyber: Boolean = false,
    val isRetro: Boolean = false
) {
    fun keyShape(isOperator: Boolean = false, isEquals: Boolean = false): Shape = when (style) {
        AppStyle.GALAXY_OS -> RoundedCornerShape(percent = 31)
        AppStyle.PIXEL_EXPRESSIVE -> if (isEquals) CircleShape else if (isOperator) RoundedCornerShape(percent = 36) else CircleShape
        AppStyle.CYBERPUNK -> RoundedCornerShape(16.dp)
        AppStyle.RETRO_LCD -> RoundedCornerShape(12.dp)
        else -> CircleShape
    }

    val cardRadiusDp: Int
        get() = when (style) {
            AppStyle.GALAXY_OS -> 26
            AppStyle.PIXEL_EXPRESSIVE -> 28
            AppStyle.CYBERPUNK -> 16
            AppStyle.RETRO_LCD -> 14
            AppStyle.IOS_LIQUID_GLASS -> 26
            else -> 24
        }
}

val LocalCalcColors = staticCompositionLocalOf {
    buildCalcColors(isLight = false, isAmoled = true, style = AppStyle.CALQORA, accent = Color(0xFFE52521))
}

val LocalAnimationsEnabled = staticCompositionLocalOf { true }

val LocalDisplayFontFamily = staticCompositionLocalOf<FontFamily> { FontFamily.SansSerif }

fun buildCalcColors(
    isLight: Boolean,
    isAmoled: Boolean,
    style: AppStyle,
    accent: Color
): CalcColors {
    val onAccent = contrastOn(accent)
    val accentDark = lerp(accent, Color.Black, 0.2f)
    val accentLightDark = lerp(accent, Color.Black, 0.14f)

    val baseBg = when {
        isLight -> Color(0xFFF4F4F6)
        isAmoled -> Color(0xFF000000)
        else -> Color(0xFF0E0E11)
    }
    val baseSurf = when {
        isLight -> Color(0xFFFFFFFF)
        isAmoled -> Color(0xFF0B0B0D)
        else -> Color(0xFF18181C)
    }
    val baseElev = when {
        isLight -> Color(0xFFEAEAEF)
        isAmoled -> Color(0xFF141417)
        else -> Color(0xFF222228)
    }
    val baseBorder = when {
        isLight -> Color(0xFFDDDDE3)
        isAmoled -> Color(0xFF1F1F24)
        else -> Color(0xFF2C2C34)
    }
    val baseDivider = when {
        isLight -> Color(0xFFE5E5EA)
        isAmoled -> Color(0xFF1A1A1F)
        else -> Color(0xFF25252C)
    }
    val textMain = if (isLight) Color(0xFF111114) else Color(0xFFF6F6F8)
    val textSub = if (isLight) Color(0xFF61616B) else Color(0xFF9C9CA6)
    val textTert = if (isLight) Color(0xFF8C8C96) else Color(0xFF6D6D76)
    val chaiFg = if (isLight) Color(0xFFB45309) else Color(0xFFF5B342)
    val chaiBg = if (isLight) Color(0xFFFEF3C7) else if (isAmoled) Color(0xFF1F1709) else Color(0xFF281F0E)
    val dangerCol = if (isLight) Color(0xFFD92626) else Color(0xFFFF4D4D)

    return when (style) {
        AppStyle.CALQORA -> {
            val digit = if (isLight) Color.White else if (isAmoled) Color(0xFF202024) else Color(0xFF2A2A30)
            val digitP = if (isLight) Color(0xFFE8E8EE) else if (isAmoled) Color(0xFF303037) else Color(0xFF3B3B43)
            val func = if (isLight) Color(0xFFE4E4EB) else if (isAmoled) Color(0xFF131316) else Color(0xFF1D1D22)
            val funcP = if (isLight) Color(0xFFD4D4DC) else if (isAmoled) Color(0xFF222228) else Color(0xFF2D2D35)
            val op = if (isLight) Color(0xFFEAEAF0) else if (isAmoled) Color(0xFF161619) else Color(0xFF1F1F25)
            val opP = if (isLight) Color(0xFFD8D8E0) else if (isAmoled) Color(0xFF26262C) else Color(0xFF303039)
            val sci = if (isLight) Color(0xFFEDEDF2) else if (isAmoled) Color(0xFF111114) else Color(0xFF1A1A1F)
            val sciP = if (isLight) Color(0xFFDADAE2) else if (isAmoled) Color(0xFF212127) else Color(0xFF2B2B33)
            val bdr = if (isLight) baseBorder else Color.Transparent
            CalcColors(
                isLight = isLight, isAmoled = isAmoled, style = style,
                background = baseBg, surface = baseSurf, surfaceElevated = baseElev,
                surfaceBorder = baseBorder, divider = baseDivider,
                pillTrack = if (isLight) Color(0xFFE6E6EC) else if (isAmoled) Color(0xFF0E0E11) else Color(0xFF16161A),
                pillActive = if (isLight) Color.White else if (isAmoled) Color(0xFF232328) else Color(0xFF2D2D34),
                keyDigit = digit, keyDigitPressed = digitP, keyDigitBorder = bdr,
                keyFunc = func, keyFuncPressed = funcP, keyFuncText = textMain, keyFuncBorder = bdr,
                keyOperator = op, keyOperatorPressed = opP, keyOperatorText = textMain, keyOperatorBorder = bdr,
                keySci = sci, keySciPressed = sciP, keySciText = textSub,
                keyEq = accent, keyEqPressed = if (isLight) accentLightDark else accentDark, keyEqText = onAccent,
                textPrimary = textMain, textSecondary = textSub, textTertiary = textTert,
                accent = accent, accentPressed = if (isLight) accentLightDark else accentDark, onAccent = onAccent,
                accentContainer = lerp(baseSurf, accent, if (isLight) 0.13f else 0.18f),
                danger = dangerCol, chaiAccent = chaiFg, chaiContainer = chaiBg,
                displayCardBg = Color.Transparent, displayCardBorder = Color.Transparent,
                menuBg = if (isAmoled) Color(0xFF070709) else baseSurf
            )
        }

        AppStyle.IOS_LIQUID_GLASS -> {
            val glassBg = if (isLight) Color(0xFFEEF2FA) else if (isAmoled) Color(0xFF03040A) else Color(0xFF0B0E18)
            val glassSurf = if (isLight) Color(0xB8FFFFFF) else Color(0x1EFFFFFF)
            val glassElev = if (isLight) Color(0xD8FFFFFF) else Color(0x28FFFFFF)
            val glassRim = if (isLight) Color(0xCCFFFFFF) else Color(0x47FFFFFF)
            val digit = if (isLight) Color(0xB3FFFFFF) else Color(0x24FFFFFF)
            val digitP = if (isLight) Color(0xE6FFFFFF) else Color(0x3DFFFFFF)
            val func = if (isLight) Color(0x99DDE3F0) else Color(0x33C8D2E8)
            val funcP = if (isLight) Color(0xCCD0D8E8) else Color(0x4DC8D2E8)
            val opGlass = accent.copy(alpha = if (isLight) 0.85f else 0.72f)
            val opGlassP = accent.copy(alpha = 0.96f)
            val sci = if (isLight) Color(0x88E8ECF6) else Color(0x18FFFFFF)
            val sciP = if (isLight) Color(0xBBD8DFEE) else Color(0x30FFFFFF)
            CalcColors(
                isLight = isLight, isAmoled = isAmoled, style = style,
                background = glassBg, surface = glassSurf, surfaceElevated = glassElev,
                surfaceBorder = glassRim, divider = if (isLight) Color(0x26000000) else Color(0x24FFFFFF),
                pillTrack = if (isLight) Color(0x88FFFFFF) else Color(0x1FFFFFFF),
                pillActive = if (isLight) Color(0xE6FFFFFF) else Color(0x38FFFFFF),
                keyDigit = digit, keyDigitPressed = digitP, keyDigitBorder = glassRim,
                keyFunc = func, keyFuncPressed = funcP,
                keyFuncText = if (isLight) Color(0xFF141824) else Color(0xFFF6F8FF),
                keyFuncBorder = glassRim,
                keyOperator = opGlass, keyOperatorPressed = opGlassP,
                keyOperatorText = onAccent,
                keyOperatorBorder = Color.White.copy(alpha = 0.45f),
                keySci = sci, keySciPressed = sciP, keySciText = if (isLight) Color(0xFF2B3245) else Color(0xFFE2E7F5),
                keyEq = accent.copy(alpha = 0.90f), keyEqPressed = accent, keyEqText = onAccent,
                textPrimary = if (isLight) Color(0xFF0E121E) else Color(0xFFFFFFFF),
                textSecondary = if (isLight) Color(0xFF4A5368) else Color(0xFFC2C9DC),
                textTertiary = if (isLight) Color(0xFF7B859C) else Color(0xFF8C95AD),
                accent = accent, accentPressed = accentDark, onAccent = onAccent,
                accentContainer = accent.copy(alpha = if (isLight) 0.16f else 0.24f),
                danger = dangerCol, chaiAccent = chaiFg,
                chaiContainer = if (isLight) Color(0xCCFEF3C7) else Color(0x33F5B342),
                displayCardBg = Color.Transparent, displayCardBorder = Color.Transparent,
                menuBg = if (isLight) Color(0xE6F4F7FC) else Color(0xE6141824),
                isGlass = true
            )
        }

        AppStyle.IOS_CLASSIC -> {
            val iosBg = if (isLight) Color(0xFFF2F2F7) else Color(0xFF000000)
            val iosSurf = if (isLight) Color.White else if (isAmoled) Color(0xFF0D0D0D) else Color(0xFF1C1C1E)
            val iosElev = if (isLight) Color(0xFFE5E5EA) else Color(0xFF2C2C2E)
            val digit = if (isLight) Color.White else Color(0xFF333333)
            val digitP = if (isLight) Color(0xFFDCDCE1) else Color(0xFF737373)
            val func = if (isLight) Color(0xFFD1D1D6) else Color(0xFFA5A5A5)
            val funcP = if (isLight) Color(0xFFB8B8C0) else Color(0xFFD9D9D9)
            val sci = if (isLight) Color(0xFFE5E5EA) else Color(0xFF212121)
            val sciP = if (isLight) Color(0xFFCCCCD4) else Color(0xFF424242)
            CalcColors(
                isLight = isLight, isAmoled = isAmoled, style = style,
                background = iosBg, surface = iosSurf, surfaceElevated = iosElev,
                surfaceBorder = if (isLight) Color(0xFFD1D1D6) else Color(0xFF2C2C2E),
                divider = if (isLight) Color(0xFFE5E5EA) else Color(0xFF2C2C2E),
                pillTrack = if (isLight) Color(0xFFE3E3E8) else Color(0xFF1C1C1E),
                pillActive = if (isLight) Color.White else Color(0xFF3A3A3C),
                keyDigit = digit, keyDigitPressed = digitP,
                keyDigitBorder = if (isLight) Color(0xFFDCDCE2) else Color.Transparent,
                keyFunc = func, keyFuncPressed = funcP,
                keyFuncText = Color(0xFF0D0D0F), keyFuncBorder = Color.Transparent,
                keyOperator = accent, keyOperatorPressed = lerp(accent, Color.White, 0.28f),
                keyOperatorText = onAccent, keyOperatorBorder = Color.Transparent,
                keySci = sci, keySciPressed = sciP, keySciText = textMain,
                keyEq = accent, keyEqPressed = lerp(accent, Color.White, 0.28f), keyEqText = onAccent,
                textPrimary = if (isLight) Color(0xFF000000) else Color(0xFFFFFFFF),
                textSecondary = if (isLight) Color(0xFF636366) else Color(0xFFA0A0A5),
                textTertiary = if (isLight) Color(0xFF8E8E93) else Color(0xFF6E6E73),
                accent = accent, accentPressed = accentDark, onAccent = onAccent,
                accentContainer = lerp(iosSurf, accent, if (isLight) 0.14f else 0.20f),
                danger = Color(0xFFFF453A), chaiAccent = chaiFg, chaiContainer = chaiBg,
                displayCardBg = Color.Transparent, displayCardBorder = Color.Transparent,
                menuBg = if (isAmoled) Color(0xFF0B0B0C) else iosSurf
            )
        }

        AppStyle.NOTHING_OS -> {
            val nBg = if (isLight) Color(0xFFF3F3F1) else Color(0xFF000000)
            val nSurf = if (isLight) Color(0xFFFFFFFF) else Color(0xFF090909)
            val nElev = if (isLight) Color(0xFFE7E7E4) else Color(0xFF141414)
            val nBdr = if (isLight) Color(0xFFCCCCCC) else Color(0xFF2D2D2D)
            val nDigit = if (isLight) Color(0xFFFFFFFF) else Color(0xFF0F0F0F)
            val nDigitP = if (isLight) Color(0xFFE2E2DF) else Color(0xFF242424)
            val nFunc = if (isLight) Color(0xFFE4E4E0) else Color(0xFF1A1A1A)
            val nFuncP = if (isLight) Color(0xFFD0D0CB) else Color(0xFF2C2C2C)
            val nOp = if (isLight) Color(0xFF111111) else Color(0xFFEDEDEB)
            val nOpP = if (isLight) Color(0xFF333333) else Color(0xFFCCCCCC)
            val nOpFg = if (isLight) Color(0xFFFFFFFF) else Color(0xFF0A0A0A)
            CalcColors(
                isLight = isLight, isAmoled = isAmoled, style = style,
                background = nBg, surface = nSurf, surfaceElevated = nElev,
                surfaceBorder = nBdr, divider = if (isLight) Color(0xFFDCDCD8) else Color(0xFF222222),
                pillTrack = nSurf, pillActive = if (isLight) Color(0xFF111111) else Color(0xFF262626),
                keyDigit = nDigit, keyDigitPressed = nDigitP, keyDigitBorder = nBdr,
                keyFunc = nFunc, keyFuncPressed = nFuncP, keyFuncText = textMain, keyFuncBorder = nBdr,
                keyOperator = nOp, keyOperatorPressed = nOpP, keyOperatorText = nOpFg, keyOperatorBorder = Color.Transparent,
                keySci = nDigit, keySciPressed = nDigitP, keySciText = textSub,
                keyEq = accent, keyEqPressed = accentDark, keyEqText = onAccent,
                textPrimary = if (isLight) Color(0xFF0D0D0D) else Color(0xFFF5F5F3),
                textSecondary = if (isLight) Color(0xFF5A5A58) else Color(0xFF999996),
                textTertiary = if (isLight) Color(0xFF888884) else Color(0xFF666664),
                accent = accent, accentPressed = accentDark, onAccent = onAccent,
                accentContainer = lerp(nSurf, accent, if (isLight) 0.14f else 0.22f),
                danger = Color(0xFFD71921), chaiAccent = chaiFg, chaiContainer = chaiBg,
                displayCardBg = Color.Transparent, displayCardBorder = Color.Transparent,
                menuBg = if (isLight) Color.White else Color(0xFF060606),
                isNothing = true
            )
        }

        AppStyle.GALAXY_OS -> {
            val gBg = if (isLight) Color(0xFFF2F3F7) else if (isAmoled) Color(0xFF000000) else Color(0xFF010101)
            val gSurf = if (isLight) Color.White else if (isAmoled) Color(0xFF121316) else Color(0xFF17181C)
            val gElev = if (isLight) Color(0xFFE6E8EF) else Color(0xFF1E2026)
            val gDigit = if (isLight) Color.White else Color(0xFF1B1C20)
            val gDigitP = if (isLight) Color(0xFFDDE1EB) else Color(0xFF2D2F36)
            val gFunc = if (isLight) Color(0xFFE4E7F0) else Color(0xFF16171B)
            val gFuncP = if (isLight) Color(0xFFD2D7E4) else Color(0xFF272930)
            CalcColors(
                isLight = isLight, isAmoled = isAmoled, style = style,
                background = gBg, surface = gSurf, surfaceElevated = gElev,
                surfaceBorder = if (isLight) Color(0xFFD8DCE6) else Color(0xFF25272E),
                divider = if (isLight) Color(0xFFE2E6F0) else Color(0xFF22242B),
                pillTrack = if (isLight) Color(0xFFE5E8F0) else Color(0xFF141519),
                pillActive = if (isLight) Color.White else Color(0xFF292B33),
                keyDigit = gDigit, keyDigitPressed = gDigitP,
                keyDigitBorder = if (isLight) Color(0xFFDCE0EA) else Color(0xFF22242A),
                keyFunc = gFunc, keyFuncPressed = gFuncP, keyFuncText = Color(0xFFFF5E57), keyFuncBorder = Color.Transparent,
                keyOperator = gFunc, keyOperatorPressed = gFuncP, keyOperatorText = accent, keyOperatorBorder = Color.Transparent,
                keySci = gFunc, keySciPressed = gFuncP, keySciText = textSub,
                keyEq = accent, keyEqPressed = accentDark, keyEqText = onAccent,
                textPrimary = if (isLight) Color(0xFF14161D) else Color(0xFFF3F5FA),
                textSecondary = if (isLight) Color(0xFF5D6270) else Color(0xFF9499A8),
                textTertiary = if (isLight) Color(0xFF8C92A3) else Color(0xFF666B7A),
                accent = accent, accentPressed = accentDark, onAccent = onAccent,
                accentContainer = lerp(gSurf, accent, if (isLight) 0.14f else 0.20f),
                danger = Color(0xFFFF5E57), chaiAccent = chaiFg, chaiContainer = chaiBg,
                displayCardBg = Color.Transparent, displayCardBorder = Color.Transparent,
                menuBg = if (isAmoled) Color(0xFF0A0B0E) else gSurf
            )
        }

        AppStyle.PIXEL_EXPRESSIVE -> {
            val pBg = if (isLight) Color(0xFFF6F7FC) else if (isAmoled) Color(0xFF000000) else Color(0xFF111318)
            val pSurf = if (isLight) Color.White else if (isAmoled) Color(0xFF101218) else Color(0xFF1B1E25)
            val pElev = if (isLight) Color(0xFFE7EAF4) else Color(0xFF252934)
            val tonalOp = lerp(pSurf, accent, if (isLight) 0.22f else 0.30f)
            val tonalOpP = lerp(pSurf, accent, if (isLight) 0.34f else 0.44f)
            val tonalFunc = if (isLight) Color(0xFFDDE3F2) else Color(0xFF2E3340)
            val tonalFuncP = if (isLight) Color(0xFFC9D2E8) else Color(0xFF3E4455)
            val pDigit = if (isLight) Color(0xFFEAEEF8) else Color(0xFF1E222B)
            val pDigitP = if (isLight) Color(0xFFD5DCF0) else Color(0xFF2F3542)
            CalcColors(
                isLight = isLight, isAmoled = isAmoled, style = style,
                background = pBg, surface = pSurf, surfaceElevated = pElev,
                surfaceBorder = if (isLight) Color(0xFFD6DCEB) else Color(0xFF2B303C),
                divider = if (isLight) Color(0xFFE1E5F2) else Color(0xFF252934),
                pillTrack = pElev, pillActive = if (isLight) Color.White else Color(0xFF373D4D),
                keyDigit = pDigit, keyDigitPressed = pDigitP, keyDigitBorder = Color.Transparent,
                keyFunc = tonalFunc, keyFuncPressed = tonalFuncP,
                keyFuncText = if (isLight) Color(0xFF151924) else Color(0xFFE8EDFA),
                keyFuncBorder = Color.Transparent,
                keyOperator = tonalOp, keyOperatorPressed = tonalOpP,
                keyOperatorText = if (isLight) lerp(accent, Color.Black, 0.38f) else Color(0xFFFFFFFF),
                keyOperatorBorder = Color.Transparent,
                keySci = pDigit, keySciPressed = pDigitP, keySciText = if (isLight) Color(0xFF3C4354) else Color(0xFFC4CAE0),
                keyEq = accent, keyEqPressed = accentDark, keyEqText = onAccent,
                textPrimary = if (isLight) Color(0xFF141720) else Color(0xFFECEFF8),
                textSecondary = if (isLight) Color(0xFF5C6375) else Color(0xFFA0A7BC),
                textTertiary = if (isLight) Color(0xFF8890A4) else Color(0xFF6E758A),
                accent = accent, accentPressed = accentDark, onAccent = onAccent,
                accentContainer = tonalOp,
                danger = Color(0xFFFF6B6B), chaiAccent = chaiFg, chaiContainer = chaiBg,
                displayCardBg = Color.Transparent, displayCardBorder = Color.Transparent,
                menuBg = if (isAmoled) Color(0xFF0A0C11) else pSurf
            )
        }

        AppStyle.CYBERPUNK -> {
            val cBg = if (isLight) Color(0xFFF0F4FA) else if (isAmoled) Color(0xFF020208) else Color(0xFF070816)
            val cSurf = if (isLight) Color.White else Color(0xFF0E1026)
            val cElev = if (isLight) Color(0xFFE2E9F7) else Color(0xFF171A38)
            val cBdr = if (isLight) accent.copy(alpha = 0.45f) else accent.copy(alpha = 0.40f)
            val cDigit = if (isLight) Color.White else Color(0xFF11132B)
            val cDigitP = if (isLight) Color(0xFFDCE6F7) else Color(0xFF1E224A)
            val cOp = if (isLight) accent.copy(alpha = 0.14f) else Color(0xFF161333)
            val cOpP = if (isLight) accent.copy(alpha = 0.28f) else accent.copy(alpha = 0.26f)
            CalcColors(
                isLight = isLight, isAmoled = isAmoled, style = style,
                background = cBg, surface = cSurf, surfaceElevated = cElev,
                surfaceBorder = if (isLight) Color(0xFFC5D0E6) else Color(0xFF262A56),
                divider = if (isLight) Color(0xFFD8E0F0) else Color(0xFF20244B),
                pillTrack = cSurf, pillActive = accent.copy(alpha = if (isLight) 0.2f else 0.24f),
                keyDigit = cDigit, keyDigitPressed = cDigitP,
                keyDigitBorder = if (isLight) Color(0xFFC8D4EA) else Color(0xFF242852),
                keyFunc = cElev, keyFuncPressed = cDigitP,
                keyFuncText = Color(0xFFFF2E93), keyFuncBorder = Color(0xFFFF2E93).copy(alpha = 0.45f),
                keyOperator = cOp, keyOperatorPressed = cOpP,
                keyOperatorText = accent, keyOperatorBorder = cBdr,
                keySci = cDigit, keySciPressed = cDigitP, keySciText = if (isLight) Color(0xFF424B6B) else Color(0xFF9EA6D4),
                keyEq = accent, keyEqPressed = accentDark, keyEqText = onAccent,
                textPrimary = if (isLight) Color(0xFF0E1328) else Color(0xFFF2F6FF),
                textSecondary = if (isLight) Color(0xFF4F597A) else Color(0xFF8F99C9),
                textTertiary = if (isLight) Color(0xFF7D87A6) else Color(0xFF5F6894),
                accent = accent, accentPressed = accentDark, onAccent = onAccent,
                accentContainer = accent.copy(alpha = if (isLight) 0.14f else 0.20f),
                danger = Color(0xFFFF2E93), chaiAccent = chaiFg, chaiContainer = chaiBg,
                displayCardBg = Color.Transparent, displayCardBorder = Color.Transparent,
                menuBg = if (isLight) Color.White else Color(0xFF090B1C),
                isCyber = true
            )
        }

        AppStyle.RETRO_LCD -> {
            val rBg = if (isLight) Color(0xFFDCDFD8) else if (isAmoled) Color(0xFF050706) else Color(0xFF141816)
            val rSurf = if (isLight) Color(0xFFE7EAE3) else Color(0xFF1A1F1C)
            val rElev = if (isLight) Color(0xFFD0D4CB) else Color(0xFF232925)
            val lcdBg = if (isLight) Color(0xFFB4C2A6) else Color(0xFF101C15)
            val lcdBdr = if (isLight) Color(0xFF859479) else Color(0xFF284233)
            val rDigit = if (isLight) Color(0xFFF2F4EE) else Color(0xFF262D29)
            val rDigitP = if (isLight) Color(0xFFDADED4) else Color(0xFF353E39)
            val rFunc = if (isLight) Color(0xFF4A4E49) else Color(0xFF1F2522)
            val rFuncP = if (isLight) Color(0xFF626860) else Color(0xFF2F3733)
            CalcColors(
                isLight = isLight, isAmoled = isAmoled, style = style,
                background = rBg, surface = rSurf, surfaceElevated = rElev,
                surfaceBorder = if (isLight) Color(0xFFB2B8AC) else Color(0xFF2E3832),
                divider = if (isLight) Color(0xFFC2C8BC) else Color(0xFF28302B),
                pillTrack = rElev, pillActive = rDigit,
                keyDigit = rDigit, keyDigitPressed = rDigitP,
                keyDigitBorder = if (isLight) Color(0xFFB5BCAD) else Color(0xFF36403A),
                keyFunc = rFunc, keyFuncPressed = rFuncP,
                keyFuncText = if (isLight) Color(0xFFF5F6F2) else Color(0xFFE4ECE6),
                keyFuncBorder = if (isLight) Color(0xFF3A3E39) else Color(0xFF2C3530),
                keyOperator = rElev, keyOperatorPressed = rDigitP,
                keyOperatorText = if (isLight) Color(0xFF19241B) else accent,
                keyOperatorBorder = if (isLight) Color(0xFFAAB2A3) else Color(0xFF313B35),
                keySci = rFunc, keySciPressed = rFuncP,
                keySciText = if (isLight) Color(0xFFE5E8E2) else Color(0xFF9FB2A5),
                keyEq = accent, keyEqPressed = accentDark, keyEqText = onAccent,
                textPrimary = if (isLight) Color(0xFF1B231C) else Color(0xFFEDF5EF),
                textSecondary = if (isLight) Color(0xFF4A544C) else Color(0xFF8FA395),
                textTertiary = if (isLight) Color(0xFF727C73) else Color(0xFF617366),
                accent = accent, accentPressed = accentDark, onAccent = onAccent,
                accentContainer = lerp(rSurf, accent, if (isLight) 0.16f else 0.22f),
                danger = Color(0xFFDC2626), chaiAccent = chaiFg, chaiContainer = chaiBg,
                displayCardBg = lcdBg, displayCardBorder = lcdBdr,
                menuBg = if (isAmoled) Color(0xFF0C100E) else rSurf,
                isRetro = true
            )
        }
    }
}

@Composable
private fun animateCalcColors(target: CalcColors, enabled: Boolean): CalcColors {
    if (!enabled) return target
    val spec = tween<Color>(
        durationMillis = 180,
        easing = androidx.compose.animation.core.FastOutSlowInEasing
    )
    val bg by animateColorAsState(target.background, spec, label = "tBg")
    val surf by animateColorAsState(target.surface, spec, label = "tSurf")
    val elev by animateColorAsState(target.surfaceElevated, spec, label = "tElev")
    val bdr by animateColorAsState(target.surfaceBorder, spec, label = "tBdr")
    val accent by animateColorAsState(target.accent, spec, label = "tAcc")
    val accCont by animateColorAsState(target.accentContainer, spec, label = "tAccC")
    val pillT by animateColorAsState(target.pillTrack, spec, label = "tPillT")
    val pillA by animateColorAsState(target.pillActive, spec, label = "tPillA")
    val keyD by animateColorAsState(target.keyDigit, spec, label = "tKeyD")
    val keyF by animateColorAsState(target.keyFunc, spec, label = "tKeyF")
    val keyO by animateColorAsState(target.keyOperator, spec, label = "tKeyO")
    val keyE by animateColorAsState(target.keyEq, spec, label = "tKeyE")
    val txtP by animateColorAsState(target.textPrimary, spec, label = "tTxtP")
    val txtS by animateColorAsState(target.textSecondary, spec, label = "tTxtS")
    return target.copy(
        background = bg, surface = surf, surfaceElevated = elev, surfaceBorder = bdr,
        accent = accent, accentContainer = accCont,
        pillTrack = pillT, pillActive = pillA,
        keyDigit = keyD, keyFunc = keyF, keyOperator = keyO, keyEq = keyE,
        textPrimary = txtP, textSecondary = txtS
    )
}

private fun buildTypography(displayFamily: FontFamily, bodyFamily: FontFamily): Typography = Typography(
    displayLarge = TextStyle(fontFamily = displayFamily, fontWeight = FontWeight.Medium, fontSize = 52.sp),
    displayMedium = TextStyle(fontFamily = displayFamily, fontWeight = FontWeight.Medium, fontSize = 36.sp),
    headlineSmall = TextStyle(fontFamily = displayFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp),
    titleLarge = TextStyle(fontFamily = displayFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp),
    titleMedium = TextStyle(fontFamily = bodyFamily, fontWeight = FontWeight.Medium, fontSize = 16.sp),
    bodyLarge = TextStyle(fontFamily = bodyFamily, fontWeight = FontWeight.Normal, fontSize = 15.sp),
    bodyMedium = TextStyle(fontFamily = bodyFamily, fontWeight = FontWeight.Normal, fontSize = 13.sp),
    labelLarge = TextStyle(fontFamily = bodyFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp),
    labelMedium = TextStyle(fontFamily = bodyFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp),
    labelSmall = TextStyle(fontFamily = bodyFamily, fontWeight = FontWeight.Normal, fontSize = 11.sp)
)

@Composable
fun CalculatorTheme(
    themeMode: ThemeMode,
    appStyle: AppStyle = AppStyle.CALQORA,
    accentHex: String,
    fontId: String,
    animationsEnabled: Boolean = true,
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
    val rawColors = buildCalcColors(
        isLight = isLight,
        isAmoled = isAmoled,
        style = appStyle,
        accent = accent
    )
    val calcColors = animateCalcColors(rawColors, enabled = animationsEnabled)
    val fontOpt = AppFonts.byId(fontId)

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

    CompositionLocalProvider(
        LocalCalcColors provides calcColors,
        LocalAnimationsEnabled provides animationsEnabled,
        LocalDisplayFontFamily provides fontOpt.family
    ) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = buildTypography(fontOpt.family, fontOpt.bodyFamily),
            content = content
        )
    }
}
