package com.rachitsharma.calculator.data

import android.content.Context
import com.rachitsharma.calculator.engine.UnitConverter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class CurrencyRatesState(
    val ratesUsd: Map<String, Double>,
    val lastUpdatedMillis: Long,
    val isLive: Boolean
)

class CurrencyRepository(context: Context) {
    private val prefs = context.getSharedPreferences("currency_cache", Context.MODE_PRIVATE)

    fun loadCached(): CurrencyRatesState {
        val json = prefs.getString(KEY_RATES_JSON, null)
        val ts = prefs.getLong(KEY_UPDATED_AT, 0L)
        if (json != null) {
            try {
                val obj = JSONObject(json)
                val map = UnitConverter.defaultCurrencyRatesUsd.toMutableMap()
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    map[k] = obj.getDouble(k)
                }
                return CurrencyRatesState(map, ts, isLive = true)
            } catch (_: Exception) {
                // fallback
            }
        }
        return CurrencyRatesState(UnitConverter.defaultCurrencyRatesUsd, 0L, isLive = false)
    }

    suspend fun refreshRates(): Result<CurrencyRatesState> = withContext(Dispatchers.IO) {
        try {
            val url = URL("https://open.er-api.com/v6/latest/USD")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/json")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                return@withContext Result.failure(RuntimeException("HTTP $code"))
            }
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()

            val root = JSONObject(text)
            if (root.optString("result") != "success") {
                return@withContext Result.failure(RuntimeException("API unavailable"))
            }
            val ratesObj = root.getJSONObject("rates")
            val map = mutableMapOf<String, Double>()
            val saveObj = JSONObject()
            for (unit in UnitConverter.currencyUnits) {
                if (ratesObj.has(unit.code)) {
                    val v = ratesObj.getDouble(unit.code)
                    map[unit.code] = v
                    saveObj.put(unit.code, v)
                }
            }
            if (map.isEmpty()) return@withContext Result.failure(RuntimeException("Empty rates"))

            val now = System.currentTimeMillis()
            prefs.edit()
                .putString(KEY_RATES_JSON, saveObj.toString())
                .putLong(KEY_UPDATED_AT, now)
                .apply()

            Result.success(CurrencyRatesState(map, now, isLive = true))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private companion object {
        const val KEY_RATES_JSON = "rates_usd_json"
        const val KEY_UPDATED_AT = "updated_at_ms"
    }
}
