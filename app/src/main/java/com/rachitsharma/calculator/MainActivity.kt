package com.rachitsharma.calculator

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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.rachitsharma.calculator.data.AppPreferences
import com.rachitsharma.calculator.data.AppSettings
import com.rachitsharma.calculator.data.CurrencyRepository
import com.rachitsharma.calculator.data.HistoryEntry
import com.rachitsharma.calculator.data.ThemeMode
import com.rachitsharma.calculator.engine.ConverterCategory
import com.rachitsharma.calculator.engine.EvalResult
import com.rachitsharma.calculator.engine.MathEngine
import com.rachitsharma.calculator.ui.components.MainTab
import com.rachitsharma.calculator.ui.components.TopNavBar
import com.rachitsharma.calculator.ui.screens.AboutScreen
import com.rachitsharma.calculator.ui.screens.CalculatorScreen
import com.rachitsharma.calculator.ui.screens.ConverterTabScreen
import com.rachitsharma.calculator.ui.screens.HistorySheet
import com.rachitsharma.calculator.ui.screens.SettingsScreen
import com.rachitsharma.calculator.ui.theme.CalculatorTheme
import com.rachitsharma.calculator.ui.theme.LocalCalcColors
import kotlinx.coroutines.launch

private enum class AppRoute {
    HOME, SETTINGS, ABOUT
}

class MainActivity : ComponentActivity() {

    private lateinit var prefs: AppPreferences
    private lateinit var currencyRepo: CurrencyRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = AppPreferences(this)
        currencyRepo = CurrencyRepository(this)
        val initialSettings = prefs.loadSettings()
        applyOptimalRefreshRate()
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
                applyKeepScreenOn(next.keepScreenOn)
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
                            com.rachitsharma.calculator.engine.NumberFormatStyle.NONE,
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
                accentHex = settings.accentHex,
                fontId = settings.fontId
            ) {
                val colors = LocalCalcColors.current

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.background)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    AnimatedContent(
                        targetState = route,
                        transitionSpec = {
                            if (targetState != AppRoute.HOME) {
                                (slideInHorizontally(tween(190)) { it / 3 } + fadeIn(tween(160))) togetherWith
                                    (slideOutHorizontally(tween(170)) { -it / 4 } + fadeOut(tween(120)))
                            } else {
                                (slideInHorizontally(tween(190)) { -it / 4 } + fadeIn(tween(160))) togetherWith
                                    (slideOutHorizontally(tween(170)) { it / 3 } + fadeOut(tween(120)))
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
                                            fadeIn(tween(130)) togetherWith fadeOut(tween(90))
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

    override fun onResume() {
        super.onResume()
        applyOptimalRefreshRate()
    }

    /** Silently prefers the highest supported display refresh rate at native resolution */
    private fun applyOptimalRefreshRate() {
        val currentDisplay: Display? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            display
        } else {
            @Suppress("DEPRECATION")
            windowManager.defaultDisplay
        }
        val modes = currentDisplay?.supportedModes ?: return
        val activeMode = currentDisplay.mode
        val maxMode = modes
            .filter {
                it.physicalWidth == activeMode.physicalWidth &&
                    it.physicalHeight == activeMode.physicalHeight
            }
            .maxByOrNull { it.refreshRate }
            ?: modes.maxByOrNull { it.refreshRate }
            ?: return

        val attrs = window.attributes
        attrs.preferredDisplayModeId = maxMode.modeId
        attrs.preferredRefreshRate = maxMode.refreshRate
        window.attributes = attrs
    }

    private fun applyKeepScreenOn(keepOn: Boolean) {
        if (keepOn) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
}
