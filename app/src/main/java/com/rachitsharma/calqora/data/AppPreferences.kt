package com.rachitsharma.calqora.data

import android.content.Context
import com.rachitsharma.calqora.engine.AngleUnit
import com.rachitsharma.calqora.engine.NumberFormatStyle
import org.json.JSONArray
import org.json.JSONObject

enum class ThemeMode(val label: String, val subtitle: String) {
    SYSTEM("System", "Follow device theme"),
    LIGHT("Light", "Clean bright"),
    DARK("Dark", "Deep charcoal"),
    AMOLED("AMOLED", "True pitch black")
}

enum class AppStyle(
    val label: String,
    val tag: String,
    val defaultAccentHex: String,
    val defaultFontId: String
) {
    CALQORA("Calqora", "Red & Black", "#E52521", "inter"),
    IOS_LIQUID_GLASS("iOS Liquid Glass", "Frosted", "#FF9F0A", "manrope"),
    IOS_CLASSIC("iOS Classic", "Apple", "#FF9F0A", "inter"),
    NOTHING_OS("Nothing OS", "Dot Matrix", "#D71921", "doto"),
    GALAXY_OS("Galaxy OS", "One UI", "#3E7BFA", "rubik"),
    PIXEL_EXPRESSIVE("Pixel Material", "Tonal", "#7CACF8", "albert_sans"),
    CYBERPUNK("Cyber Neon", "Futuristic", "#00F0FF", "chakra_petch"),
    RETRO_LCD("Retro Casio", "Classic LCD", "#22C55E", "share_tech_mono")
}

data class HistoryEntry(
    val id: Long,
    val expression: String,
    val result: String,
    val timestamp: Long
)

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.AMOLED,
    val appStyle: AppStyle = AppStyle.CALQORA,
    val accentHex: String = DEFAULT_ACCENT_HEX,
    val fontId: String = "inter",
    val numberFormat: NumberFormatStyle = NumberFormatStyle.INTERNATIONAL,
    val decimalPrecision: Int = 0, // 0 = Auto
    val hapticsEnabled: Boolean = true,
    val keepScreenOn: Boolean = false,
    val highRefreshRate: Boolean = true,
    val animationsEnabled: Boolean = true,
    val defaultAngleUnit: AngleUnit = AngleUnit.DEG
) {
    companion object {
        const val DEFAULT_ACCENT_HEX = "#E52521"
        const val GITHUB_REPO_URL = "https://github.com/rachitsharma029/Calqora"
        const val GITHUB_RELEASES_URL = "https://github.com/rachitsharma029/Calqora/releases"
        const val GITHUB_PROFILE_URL = "https://github.com/rachitsharma029"
        const val GITHUB_USERNAME = "rachitsharma029"
        const val DEVELOPER_NAME = "Rachit Sharma"
        const val INSTAGRAM_URL = "https://instagram.com/rachitsharma029"
        const val BUY_ME_A_CHAI_URL = "https://buymeachai.ezee.li/rachitsharma029"
    }
}

class AppPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("calqora_prefs", Context.MODE_PRIVATE)

    fun loadSettings(): AppSettings {
        val themeName = prefs.getString(KEY_THEME, ThemeMode.AMOLED.name) ?: ThemeMode.AMOLED.name
        val styleName = prefs.getString(KEY_APP_STYLE, AppStyle.CALQORA.name) ?: AppStyle.CALQORA.name
        val formatName = prefs.getString(KEY_NUM_FORMAT, NumberFormatStyle.INTERNATIONAL.name)
            ?: NumberFormatStyle.INTERNATIONAL.name
        val angleName = prefs.getString(KEY_ANGLE_UNIT, AngleUnit.DEG.name) ?: AngleUnit.DEG.name

        return AppSettings(
            themeMode = runCatching { ThemeMode.valueOf(themeName) }.getOrDefault(ThemeMode.AMOLED),
            appStyle = runCatching { AppStyle.valueOf(styleName) }.getOrDefault(AppStyle.CALQORA),
            accentHex = prefs.getString(KEY_ACCENT_HEX, AppSettings.DEFAULT_ACCENT_HEX)
                ?: AppSettings.DEFAULT_ACCENT_HEX,
            fontId = prefs.getString(KEY_FONT_ID, "inter") ?: "inter",
            numberFormat = runCatching { NumberFormatStyle.valueOf(formatName) }
                .getOrDefault(NumberFormatStyle.INTERNATIONAL),
            decimalPrecision = prefs.getInt(KEY_PRECISION, 0).coerceIn(0, 10),
            hapticsEnabled = prefs.getBoolean(KEY_HAPTICS, true),
            keepScreenOn = prefs.getBoolean(KEY_KEEP_SCREEN_ON, false),
            highRefreshRate = prefs.getBoolean(KEY_HIGH_REFRESH, true),
            animationsEnabled = prefs.getBoolean(KEY_ANIMATIONS, true),
            defaultAngleUnit = runCatching { AngleUnit.valueOf(angleName) }.getOrDefault(AngleUnit.DEG)
        )
    }

    fun saveSettings(s: AppSettings) {
        prefs.edit()
            .putString(KEY_THEME, s.themeMode.name)
            .putString(KEY_APP_STYLE, s.appStyle.name)
            .putString(KEY_ACCENT_HEX, s.accentHex)
            .putString(KEY_FONT_ID, s.fontId)
            .putString(KEY_NUM_FORMAT, s.numberFormat.name)
            .putInt(KEY_PRECISION, s.decimalPrecision)
            .putBoolean(KEY_HAPTICS, s.hapticsEnabled)
            .putBoolean(KEY_KEEP_SCREEN_ON, s.keepScreenOn)
            .putBoolean(KEY_HIGH_REFRESH, s.highRefreshRate)
            .putBoolean(KEY_ANIMATIONS, s.animationsEnabled)
            .putString(KEY_ANGLE_UNIT, s.defaultAngleUnit.name)
            .apply()
    }

    fun loadHistory(): List<HistoryEntry> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        HistoryEntry(
                            id = o.getLong("id"),
                            expression = o.getString("expr"),
                            result = o.getString("res"),
                            timestamp = o.getLong("ts")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveHistory(list: List<HistoryEntry>) {
        val capped = list.take(200)
        val arr = JSONArray()
        for (h in capped) {
            arr.put(
                JSONObject().apply {
                    put("id", h.id)
                    put("expr", h.expression)
                    put("res", h.result)
                    put("ts", h.timestamp)
                }
            )
        }
        prefs.edit().putString(KEY_HISTORY, arr.toString()).apply()
    }

    private companion object {
        const val KEY_THEME = "theme_mode"
        const val KEY_APP_STYLE = "app_style"
        const val KEY_ACCENT_HEX = "accent_hex"
        const val KEY_FONT_ID = "font_id"
        const val KEY_NUM_FORMAT = "num_format"
        const val KEY_PRECISION = "decimal_precision"
        const val KEY_HAPTICS = "haptics_enabled"
        const val KEY_KEEP_SCREEN_ON = "keep_screen_on"
        const val KEY_HIGH_REFRESH = "high_refresh_rate"
        const val KEY_ANIMATIONS = "animations_enabled"
        const val KEY_ANGLE_UNIT = "default_angle_unit"
        const val KEY_HISTORY = "calc_history_json"
    }
}
