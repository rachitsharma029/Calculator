package com.rachitsharma.calqora

import android.os.Build
import android.os.Bundle
import android.view.Display
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.rachitsharma.calqora.data.AppPreferences
import com.rachitsharma.calqora.data.AppSettings
import com.rachitsharma.calqora.data.CurrencyRepository
import com.rachitsharma.calqora.data.HistoryEntry
import com.rachitsharma.calqora.data.ThemeMode
import com.rachitsharma.calqora.engine.ConverterCategory
import com.rachitsharma.calqora.engine.EvalResult
import com.rachitsharma.calqora.engine.MathEngine
import com.rachitsharma.calqora.ui.components.MainTab
import com.rachitsharma.calqora.ui.components.TopNavBar
import com.rachitsharma.calqora.ui.screens.AboutScreen
import com.rachitsharma.calqora.ui.screens.CalculatorScreen
import com.rachitsharma.calqora.ui.screens.ConverterTabScreen
import com.rachitsharma.calqora.ui.screens.HistorySheet
import com.rachitsharma.calqora.ui.screens.SettingsScreen
import com.rachitsharma.calqora.ui.theme.CalculatorTheme
import com.rachitsharma.calqora.ui.theme.LocalCalcColors
import com.rachitsharma.calqora.ui.theme.ThemeBackdrop
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class AppRoute {
    HOME, SETTINGS, ABOUT
}

class MainActivity : ComponentActivity() {

    private lateinit var prefs: AppPreferences
    private lateinit var currencyRepo: CurrencyRepository
    private var maxSupportedHz = 60
    private var activeHz = 60

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = AppPreferences(this)
        currencyRepo = CurrencyRepository(this)
        val initialSettings = prefs.loadSettings()
        applyRefreshRatePreference(initialSettings.highRefreshRate)
        applyKeepScreenOn(initialSettings.keepScreenOn)

        enableEdgeToEdge()

        setContent {
            var settings by remember { mutableStateOf(initialSettings) }
            var history by remember { mutableStateOf(prefs.loadHistory()) }
            var activeTab by remember { mutableStateOf(MainTab.BASIC) }
            var route by remember { mutableStateOf(AppRoute.HOME) }
            var selectedConverter by remember { mutableStateOf<ConverterCategory?>(null) }

            var expression by remember { mutableStateOf("") }
            var justEvaluated by remember { mutableStateOf(false) }
            var errorMsg by remember { mutableStateOf<String?>(null) }
            var angleUnit by remember { mutableStateOf(initialSettings.defaultAngleUnit) }
            var inverseMode by remember { mutableStateOf(false) }

            var showHistory by remember { mutableStateOf(false) }
            var currentActiveHz by remember { mutableIntStateOf(activeHz) }
            var currentMaxHz by remember { mutableIntStateOf(maxSupportedHz) }

            var currencyState by remember { mutableStateOf(currencyRepo.loadCached()) }
            var isRefreshingRates by remember { mutableStateOf(false) }
            val scope = rememberCoroutineScope()

            val systemDark = isSystemInDarkTheme()
            val isLight = when (settings.themeMode) {
                ThemeMode.LIGHT -> true
                ThemeMode.DARK, ThemeMode.AMOLED -> false
                ThemeMode.SYSTEM -> !systemDark
            }

            DisposableEffect(isLight) {
                enableEdgeToEdge(
                    statusBarStyle = if (isLight) {
                        SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb())
                    } else {
                        SystemBarStyle.dark(Color.Transparent.toArgb())
                    },
                    navigationBarStyle = if (isLight) {
                        SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb())
                    } else {
                        SystemBarStyle.dark(Color.Transparent.toArgb())
                    }
                )
                onDispose {}
            }

            LaunchedEffect(activeTab) {
                if (activeTab == MainTab.CONVERTER) {
                    val age = System.currentTimeMillis() - currencyState.lastUpdatedMillis
                    if (currencyState.lastUpdatedMillis == 0L || age > 12L * 3600L * 1000L) {
                        isRefreshingRates = true
                        currencyRepo.refreshRates().onSuccess { currencyState = it }
                        isRefreshingRates = false
                    }
                }
            }

            fun updateSettings(next: AppSettings) {
                settings = next
                prefs.saveSettings(next)
                applyRefreshRatePreference(next.highRefreshRate)
                applyKeepScreenOn(next.keepScreenOn)
                currentActiveHz = activeHz
                currentMaxHz = maxSupportedHz
            }

            fun refreshCurrencyManually() {
                if (isRefreshingRates) return
                scope.launch {
                    isRefreshingRates = true
                    currencyRepo.refreshRates()
                        .onSuccess {
                            currencyState = it
                            Toast.makeText(this@MainActivity, "Exchange rates updated", Toast.LENGTH_SHORT).show()
                        }
                        .onFailure {
                            Toast.makeText(this@MainActivity, "Offline — using cached rates", Toast.LENGTH_SHORT).show()
                        }
                    isRefreshingRates = false
                }
            }

            val previewEval = remember(expression, angleUnit, settings.numberFormat, settings.decimalPrecision) {
                if (justEvaluated || !MathEngine.canShowPreview(expression)) {
                    EvalResult.Empty
                } else {
                    MathEngine.evaluate(expression, angleUnit, settings.numberFormat, settings.decimalPrecision)
                }
            }
            val previewText = when {
                errorMsg != null -> errorMsg!!
                previewEval is EvalResult.Success -> previewEval.formatted
                else -> ""
            }
            val isErrorState = errorMsg != null

            fun appendToken(tok: String) {
                errorMsg = null
                if (justEvaluated) {
                    expression = if (tok in listOf("00", ".", "%", "!", "^", "²")) {
                        expression + tok
                    } else {
                        tok
                    }
                    justEvaluated = false
                    return
                }
                if (tok == ".") {
                    val tail = expression.takeLastWhile { it.isDigit() || it == '.' }
                    if (tail.contains('.')) return
                    if (expression.isEmpty() || expression.last() in "+−×÷(^√") {
                        expression += "0."
                        return
                    }
                }
                if (expression == "0" && tok in listOf("0", "00")) return
                if (expression == "0" && tok.length == 1 && tok[0].isDigit()) {
                    expression = tok
                    return
                }
                if (expression.length < 120) {
                    expression += tok
                }
            }

            fun appendOperator(op: String) {
                if (errorMsg != null) {
                    errorMsg = null
                    justEvaluated = false
                    expression = if (op == "−") "−" else ""
                    return
                }
                justEvaluated = false
                if (expression.isEmpty()) {
                    if (op == "−") expression = "−"
                    return
                }
                val last = expression.last().toString()
                if (last in listOf("+", "−", "×", "÷")) {
                    if (op == "−" && last in listOf("×", "÷")) {
                        expression += op
                    } else {
                        expression = expression.dropLast(1) + op
                    }
                } else if (last == "(" && op != "−") {
                    return
                } else {
                    expression += op
                }
            }

            fun handleEquals() {
                if (expression.isEmpty()) return
                val res = MathEngine.evaluate(expression, angleUnit, settings.numberFormat, settings.decimalPrecision)
                when (res) {
                    is EvalResult.Success -> {
                        val savedExpr = MathEngine.formatExpressionWithGrouping(expression, settings.numberFormat)
                        val entry = HistoryEntry(
                            id = System.nanoTime(),
                            expression = savedExpr,
                            result = res.formatted,
                            timestamp = System.currentTimeMillis()
                        )
                        history = (listOf(entry) + history).take(200)
                        prefs.saveHistory(history)

                        expression = MathEngine.formatDouble(
                            res.rawValue,
                            com.rachitsharma.calqora.engine.NumberFormatStyle.NONE,
                            settings.decimalPrecision
                        ).replace("−", "-")
                        errorMsg = null
                        justEvaluated = true
                    }
                    is EvalResult.Error -> {
                        errorMsg = res.message
                        justEvaluated = true
                    }
                    EvalResult.Empty -> Unit
                }
            }

            fun handleBackspace() {
                errorMsg = null
                if (expression.isEmpty()) return
                val funcTokens = listOf("sin⁻¹(", "cos⁻¹(", "tan⁻¹(", "sin(", "cos(", "tan(", "log(", "ln(", "10^(", "e^(", "1÷(", "√(")
                val matched = funcTokens.firstOrNull { expression.endsWith(it) }
                expression = if (matched != null) {
                    expression.dropLast(matched.length)
                } else {
                    expression.dropLast(1)
                }
                justEvaluated = false
            }

            BackHandler(enabled = route != AppRoute.HOME || selectedConverter != null) {
                when {
                    route == AppRoute.ABOUT -> route = AppRoute.HOME
                    route == AppRoute.SETTINGS -> route = AppRoute.HOME
                    selectedConverter != null -> selectedConverter = null
                }
            }

            CalculatorTheme(
                themeMode = settings.themeMode,
                appStyle = settings.appStyle,
                accentHex = settings.accentHex,
                fontId = settings.fontId,
                animationsEnabled = settings.animationsEnabled
            ) {
                val colors = LocalCalcColors.current
                val animOn = settings.animationsEnabled

                ThemeBackdrop(
                    colors = colors,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        AnimatedContent(
                            targetState = route,
                            transitionSpec = {
                                if (!animOn) {
                                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                } else if (targetState != AppRoute.HOME) {
                                    (slideInHorizontally(spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMedium)) { it / 2 } +
                                        fadeIn(tween(180)) + scaleIn(initialScale = 0.96f, animationSpec = tween(180))) togetherWith
                                        (slideOutHorizontally(tween(170)) { -it / 4 } + fadeOut(tween(130)))
                                } else {
                                    (slideInHorizontally(tween(190)) { -it / 4 } + fadeIn(tween(160))) togetherWith
                                        (slideOutHorizontally(tween(170)) { it / 2 } + fadeOut(tween(130)) + scaleOut(targetScale = 0.96f))
                                }
                            },
                            label = "routeAnim"
                        ) { currentRoute ->
                            when (currentRoute) {
                                AppRoute.HOME -> {
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        TopNavBar(
                                            activeTab = activeTab,
                                            hapticsEnabled = settings.hapticsEnabled,
                                            onSelectTab = {
                                                activeTab = it
                                                if (it != MainTab.CONVERTER) selectedConverter = null
                                            },
                                            onHistoryClick = { showHistory = true },
                                            onSettingsClick = { route = AppRoute.SETTINGS },
                                            onAboutClick = { route = AppRoute.ABOUT }
                                        )

                                        AnimatedContent(
                                            targetState = activeTab,
                                            transitionSpec = {
                                                if (!animOn) {
                                                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                                } else {
                                                    val forward = targetState.ordinal >= initialState.ordinal
                                                    val inOffset = if (forward) { w: Int -> w / 3 } else { w: Int -> -w / 3 }
                                                    val outOffset = if (forward) { w: Int -> -w / 4 } else { w: Int -> w / 4 }
                                                    (slideInHorizontally(spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMediumLow), inOffset) +
                                                        fadeIn(tween(170)) +
                                                        scaleIn(initialScale = 0.97f, animationSpec = tween(170))) togetherWith
                                                        (slideOutHorizontally(tween(140), outOffset) + fadeOut(tween(110)))
                                                }
                                            },
                                            label = "tabAnim",
                                            modifier = Modifier.weight(1f)
                                        ) { tab ->
                                            when (tab) {
                                                MainTab.BASIC, MainTab.SCIENTIFIC -> {
                                                    CalculatorScreen(
                                                        expression = expression,
                                                        previewText = previewText,
                                                        isError = isErrorState,
                                                        justEvaluated = justEvaluated,
                                                        isScientific = tab == MainTab.SCIENTIFIC,
                                                        angleUnit = angleUnit,
                                                        inverseMode = inverseMode,
                                                        formatStyle = settings.numberFormat,
                                                        hapticsEnabled = settings.hapticsEnabled,
                                                        onAppend = ::appendToken,
                                                        onOperator = ::appendOperator,
                                                        onClear = {
                                                            expression = ""
                                                            errorMsg = null
                                                            justEvaluated = false
                                                        },
                                                        onBackspace = ::handleBackspace,
                                                        onEquals = ::handleEquals,
                                                        onSelectAngle = { angleUnit = it },
                                                        onToggleInverse = { inverseMode = !inverseMode },
                                                        onOpenHistory = { showHistory = true }
                                                    )
                                                }
                                                MainTab.CONVERTER -> {
                                                    ConverterTabScreen(
                                                        selectedCategory = selectedConverter,
                                                        currencyState = currencyState,
                                                        isRefreshingRates = isRefreshingRates,
                                                        formatStyle = settings.numberFormat,
                                                        decimalPrecision = settings.decimalPrecision,
                                                        hapticsEnabled = settings.hapticsEnabled,
                                                        onSelectCategory = { selectedConverter = it },
                                                        onRefreshCurrency = ::refreshCurrencyManually
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                AppRoute.SETTINGS -> {
                                    SettingsScreen(
                                        settings = settings,
                                        maxRefreshRateHz = currentMaxHz,
                                        activeRefreshRateHz = currentActiveHz,
                                        onUpdateSettings = ::updateSettings,
                                        onOpenAbout = { route = AppRoute.ABOUT },
                                        onBack = { route = AppRoute.HOME }
                                    )
                                }
                                AppRoute.ABOUT -> {
                                    AboutScreen(
                                        onBack = { route = AppRoute.HOME }
                                    )
                                }
                            }
                        }

                        if (showHistory) {
                            HistorySheet(
                                history = history,
                                onSelectResult = { entry ->
                                    val cleanRes = entry.result.replace(",", "").replace("−", "-")
                                    expression = cleanRes
                                    justEvaluated = false
                                    errorMsg = null
                                    if (activeTab == MainTab.CONVERTER) activeTab = MainTab.BASIC
                                },
                                onDeleteItem = { id ->
                                    history = history.filterNot { it.id == id }
                                    prefs.saveHistory(history)
                                },
                                onClearAll = {
                                    history = emptyList()
                                    prefs.saveHistory(history)
                                },
                                onDismiss = { showHistory = false }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::prefs.isInitialized) {
            applyRefreshRatePreference(prefs.loadSettings().highRefreshRate)
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus && ::prefs.isInitialized) {
            applyRefreshRatePreference(prefs.loadSettings().highRefreshRate)
        }
    }

    /** Actively locks highest supported display refresh rate (90/120/144Hz) at native resolution */
    private fun applyRefreshRatePreference(enableHighHz: Boolean) {
        try {
            val currentDisplay: Display? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                display
            } else {
                @Suppress("DEPRECATION")
                windowManager.defaultDisplay
            }
            val modes = currentDisplay?.supportedModes ?: return
            val activeMode = currentDisplay.mode
            val sameResModes = modes.filter {
                it.physicalWidth == activeMode.physicalWidth &&
                    it.physicalHeight == activeMode.physicalHeight
            }.ifEmpty { modes.toList() }

            val maxMode = sameResModes.maxByOrNull { it.refreshRate } ?: return
            maxSupportedHz = maxMode.refreshRate.roundToInt()

            val attrs = window.attributes
            val targetModeId: Int
            val targetRefresh: Float
            if (enableHighHz) {
                targetModeId = maxMode.modeId
                targetRefresh = maxMode.refreshRate
                activeHz = maxSupportedHz
            } else {
                val stdMode = sameResModes.minByOrNull { abs(it.refreshRate - 60f) }
                targetModeId = stdMode?.modeId ?: 0
                targetRefresh = 0f
                activeHz = stdMode?.refreshRate?.roundToInt() ?: 60
            }
            if (attrs.preferredDisplayModeId != targetModeId || attrs.preferredRefreshRate != targetRefresh) {
                attrs.preferredDisplayModeId = targetModeId
                attrs.preferredRefreshRate = targetRefresh
                window.attributes = attrs
            }
        } catch (_: Exception) {
            // Leave system refresh rate untouched on unsupported OEM configurations
        }
    }

    private fun applyKeepScreenOn(keepOn: Boolean) {
        if (keepOn) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
}
