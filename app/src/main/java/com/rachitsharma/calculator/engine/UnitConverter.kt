package com.rachitsharma.calculator.engine

import java.math.BigInteger

enum class ConverterCategory(
    val id: String,
    val title: String,
    val subtitle: String? = null
) {
    CURRENCY("currency", "Currency", "Check exchange rates and convert currencies."),
    LENGTH("length", "Length"),
    AREA("area", "Area"),
    VOLUME("volume", "Volume"),
    WEIGHT("weight", "Weight"),
    TEMPERATURE("temperature", "Temperature"),
    SPEED("speed", "Speed"),
    PRESSURE("pressure", "Pressure"),
    POWER("power", "Power"),
    NUMBER_SYSTEM("number_system", "Number system", "Convert between binary, octal, decimal and hexadecimal.")
}

data class UnitDef(
    val code: String,
    val name: String,
    val symbol: String,
    /** Factor to convert 1 unit into category base unit (unused for temperature/currency/radix) */
    val toBase: Double = 1.0,
    val flag: String = ""
)

object UnitConverter {

    val lengthUnits = listOf(
        UnitDef("mm", "Millimeter", "mm", 0.001),
        UnitDef("cm", "Centimeter", "cm", 0.01),
        UnitDef("dm", "Decimeter", "dm", 0.1),
        UnitDef("m", "Meter", "m", 1.0),
        UnitDef("km", "Kilometer", "km", 1000.0),
        UnitDef("in", "Inch", "in", 0.0254),
        UnitDef("ft", "Foot", "ft", 0.3048),
        UnitDef("yd", "Yard", "yd", 0.9144),
        UnitDef("mi", "Mile", "mi", 1609.344),
        UnitDef("nmi", "Nautical mile", "nmi", 1852.0)
    )

    val areaUnits = listOf(
        UnitDef("mm2", "Square millimeter", "mm²", 1e-6),
        UnitDef("cm2", "Square centimeter", "cm²", 1e-4),
        UnitDef("m2", "Square meter", "m²", 1.0),
        UnitDef("ha", "Hectare", "ha", 10_000.0),
        UnitDef("km2", "Square kilometer", "km²", 1_000_000.0),
        UnitDef("in2", "Square inch", "in²", 0.00064516),
        UnitDef("ft2", "Square foot", "ft²", 0.09290304),
        UnitDef("yd2", "Square yard", "yd²", 0.83612736),
        UnitDef("acre", "Acre", "ac", 4046.8564224),
        UnitDef("mi2", "Square mile", "mi²", 2_589_988.110336)
    )

    val volumeUnits = listOf(
        UnitDef("ml", "Milliliter", "mL", 0.001),
        UnitDef("cl", "Centiliter", "cL", 0.01),
        UnitDef("l", "Liter", "L", 1.0),
        UnitDef("cm3", "Cubic centimeter", "cm³", 0.001),
        UnitDef("m3", "Cubic meter", "m³", 1000.0),
        UnitDef("tsp", "Teaspoon (US)", "tsp", 0.00492892159375),
        UnitDef("tbsp", "Tablespoon (US)", "tbsp", 0.01478676478125),
        UnitDef("floz", "Fluid ounce (US)", "fl oz", 0.0295735295625),
        UnitDef("cup", "Cup (US)", "cup", 0.2365882365),
        UnitDef("pt", "Pint (US)", "pt", 0.473176473),
        UnitDef("qt", "Quart (US)", "qt", 0.946352946),
        UnitDef("gal_us", "Gallon (US)", "gal", 3.785411784),
        UnitDef("gal_uk", "Gallon (UK)", "gal UK", 4.54609),
        UnitDef("in3", "Cubic inch", "in³", 0.016387064),
        UnitDef("ft3", "Cubic foot", "ft³", 28.316846592)
    )

    val weightUnits = listOf(
        UnitDef("mg", "Milligram", "mg", 1e-6),
        UnitDef("g", "Gram", "g", 0.001),
        UnitDef("kg", "Kilogram", "kg", 1.0),
        UnitDef("q", "Quintal", "q", 100.0),
        UnitDef("t", "Metric ton", "t", 1000.0),
        UnitDef("ct", "Carat", "ct", 0.0002),
        UnitDef("oz", "Ounce", "oz", 0.028349523125),
        UnitDef("lb", "Pound", "lb", 0.45359237),
        UnitDef("st", "Stone", "st", 6.35029318)
    )

    val temperatureUnits = listOf(
        UnitDef("c", "Celsius", "°C"),
        UnitDef("f", "Fahrenheit", "°F"),
        UnitDef("k", "Kelvin", "K"),
        UnitDef("r", "Rankine", "°R")
    )

    val speedUnits = listOf(
        UnitDef("mps", "Meters per second", "m/s", 1.0),
        UnitDef("kmh", "Kilometers per hour", "km/h", 1.0 / 3.6),
        UnitDef("mph", "Miles per hour", "mph", 0.44704),
        UnitDef("kn", "Knot", "kn", 0.5144444444444445),
        UnitDef("fps", "Feet per second", "ft/s", 0.3048),
        UnitDef("mach", "Mach (sea level)", "Ma", 340.29)
    )

    val pressureUnits = listOf(
        UnitDef("pa", "Pascal", "Pa", 1.0),
        UnitDef("kpa", "Kilopascal", "kPa", 1000.0),
        UnitDef("mpa", "Megapascal", "MPa", 1_000_000.0),
        UnitDef("mbar", "Millibar", "mbar", 100.0),
        UnitDef("bar", "Bar", "bar", 100_000.0),
        UnitDef("psi", "Pound per sq inch", "psi", 6894.757293168),
        UnitDef("atm", "Atmosphere", "atm", 101_325.0),
        UnitDef("mmhg", "Millimeter of mercury", "mmHg", 133.322387415),
        UnitDef("torr", "Torr", "Torr", 133.322368421)
    )

    val powerUnits = listOf(
        UnitDef("w", "Watt", "W", 1.0),
        UnitDef("kw", "Kilowatt", "kW", 1000.0),
        UnitDef("mw", "Megawatt", "MW", 1_000_000.0),
        UnitDef("hp", "Horsepower (mech)", "hp", 745.6998715822702),
        UnitDef("ps", "Horsepower (metric)", "PS", 735.49875),
        UnitDef("btuh", "BTU per hour", "BTU/h", 0.2930710701722222),
        UnitDef("cals", "Calorie per second", "cal/s", 4.184),
        UnitDef("ftlbs", "Foot-pound/s", "ft·lbf/s", 1.3558179483314004)
    )

    val currencyUnits = listOf(
        UnitDef("INR", "Indian Rupee", "₹", flag = "🇮🇳"),
        UnitDef("USD", "US Dollar", "$", flag = "🇺🇸"),
        UnitDef("EUR", "Euro", "€", flag = "🇪🇺"),
        UnitDef("GBP", "British Pound", "£", flag = "🇬🇧"),
        UnitDef("JPY", "Japanese Yen", "¥", flag = "🇯🇵"),
        UnitDef("AED", "UAE Dirham", "د.إ", flag = "🇦🇪"),
        UnitDef("SAR", "Saudi Riyal", "﷼", flag = "🇸🇦"),
        UnitDef("CAD", "Canadian Dollar", "C$", flag = "🇨🇦"),
        UnitDef("AUD", "Australian Dollar", "A$", flag = "🇦🇺"),
        UnitDef("CNY", "Chinese Yuan", "¥", flag = "🇨🇳"),
        UnitDef("CHF", "Swiss Franc", "Fr", flag = "🇨🇭"),
        UnitDef("SGD", "Singapore Dollar", "S$", flag = "🇸🇬"),
        UnitDef("HKD", "Hong Kong Dollar", "HK$", flag = "🇭🇰"),
        UnitDef("KRW", "South Korean Won", "₩", flag = "🇰🇷"),
        UnitDef("NZD", "New Zealand Dollar", "NZ$", flag = "🇳🇿"),
        UnitDef("THB", "Thai Baht", "฿", flag = "🇹🇭"),
        UnitDef("MYR", "Malaysian Ringgit", "RM", flag = "🇲🇾"),
        UnitDef("IDR", "Indonesian Rupiah", "Rp", flag = "🇮🇩"),
        UnitDef("PHP", "Philippine Peso", "₱", flag = "🇵🇭"),
        UnitDef("VND", "Vietnamese Dong", "₫", flag = "🇻🇳"),
        UnitDef("BDT", "Bangladeshi Taka", "৳", flag = "🇧🇩"),
        UnitDef("PKR", "Pakistani Rupee", "₨", flag = "🇵🇰"),
        UnitDef("NPR", "Nepalese Rupee", "रू", flag = "🇳🇵"),
        UnitDef("LKR", "Sri Lankan Rupee", "Rs", flag = "🇱🇰"),
        UnitDef("QAR", "Qatari Riyal", "QR", flag = "🇶🇦"),
        UnitDef("KWD", "Kuwaiti Dinar", "KD", flag = "🇰🇼"),
        UnitDef("OMR", "Omani Rial", "OMR", flag = "🇴🇲"),
        UnitDef("BHD", "Bahraini Dinar", "BD", flag = "🇧🇭"),
        UnitDef("RUB", "Russian Ruble", "₽", flag = "🇷🇺"),
        UnitDef("BRL", "Brazilian Real", "R$", flag = "🇧🇷"),
        UnitDef("MXN", "Mexican Peso", "MX$", flag = "🇲🇽"),
        UnitDef("ZAR", "South African Rand", "R", flag = "🇿🇦"),
        UnitDef("TRY", "Turkish Lira", "₺", flag = "🇹🇷"),
        UnitDef("PLN", "Polish Zloty", "zł", flag = "🇵🇱"),
        UnitDef("SEK", "Swedish Krona", "kr", flag = "🇸🇪"),
        UnitDef("NOK", "Norwegian Krone", "kr", flag = "🇳🇴")
    )

    val defaultCurrencyRatesUsd: Map<String, Double> = mapOf(
        "USD" to 1.0,
        "INR" to 85.40,
        "EUR" to 0.952,
        "GBP" to 0.793,
        "JPY" to 154.8,
        "AED" to 3.6725,
        "SAR" to 3.75,
        "CAD" to 1.435,
        "AUD" to 1.602,
        "CNY" to 7.29,
        "CHF" to 0.896,
        "SGD" to 1.358,
        "HKD" to 7.77,
        "KRW" to 1455.0,
        "NZD" to 1.772,
        "THB" to 34.4,
        "MYR" to 4.49,
        "IDR" to 16180.0,
        "PHP" to 58.6,
        "VND" to 25450.0,
        "BDT" to 119.5,
        "PKR" to 278.4,
        "NPR" to 136.6,
        "LKR" to 292.5,
        "QAR" to 3.64,
        "KWD" to 0.308,
        "OMR" to 0.385,
        "BHD" to 0.376,
        "RUB" to 101.5,
        "BRL" to 6.18,
        "MXN" to 20.35,
        "ZAR" to 18.65,
        "TRY" to 35.15,
        "PLN" to 4.08,
        "SEK" to 11.02,
        "NOK" to 11.35
    )

    fun unitsFor(category: ConverterCategory): List<UnitDef> = when (category) {
        ConverterCategory.CURRENCY -> currencyUnits
        ConverterCategory.LENGTH -> lengthUnits
        ConverterCategory.AREA -> areaUnits
        ConverterCategory.VOLUME -> volumeUnits
        ConverterCategory.WEIGHT -> weightUnits
        ConverterCategory.TEMPERATURE -> temperatureUnits
        ConverterCategory.SPEED -> speedUnits
        ConverterCategory.PRESSURE -> pressureUnits
        ConverterCategory.POWER -> powerUnits
        ConverterCategory.NUMBER_SYSTEM -> emptyList()
    }

    fun defaultPair(category: ConverterCategory): Pair<String, String> = when (category) {
        ConverterCategory.CURRENCY -> "USD" to "INR"
        ConverterCategory.LENGTH -> "m" to "cm"
        ConverterCategory.AREA -> "m2" to "ft2"
        ConverterCategory.VOLUME -> "l" to "ml"
        ConverterCategory.WEIGHT -> "kg" to "lb"
        ConverterCategory.TEMPERATURE -> "c" to "f"
        ConverterCategory.SPEED -> "kmh" to "mph"
        ConverterCategory.PRESSURE -> "bar" to "psi"
        ConverterCategory.POWER -> "kw" to "hp"
        ConverterCategory.NUMBER_SYSTEM -> "dec" to "bin"
    }

    fun convert(
        category: ConverterCategory,
        value: Double,
        fromCode: String,
        toCode: String,
        currencyRatesUsd: Map<String, Double> = defaultCurrencyRatesUsd
    ): Double {
        if (fromCode == toCode) return value
        return when (category) {
            ConverterCategory.TEMPERATURE -> convertTemperature(value, fromCode, toCode)
            ConverterCategory.CURRENCY -> {
                val fromRate = currencyRatesUsd[fromCode] ?: return Double.NaN
                val toRate = currencyRatesUsd[toCode] ?: return Double.NaN
                (value / fromRate) * toRate
            }
            ConverterCategory.NUMBER_SYSTEM -> value
            else -> {
                val list = unitsFor(category)
                val from = list.firstOrNull { it.code == fromCode } ?: return Double.NaN
                val to = list.firstOrNull { it.code == toCode } ?: return Double.NaN
                (value * from.toBase) / to.toBase
            }
        }
    }

    private fun convertTemperature(value: Double, fromCode: String, toCode: String): Double {
        val celsius = when (fromCode) {
            "c" -> value
            "f" -> (value - 32.0) * 5.0 / 9.0
            "k" -> value - 273.15
            "r" -> (value - 491.67) * 5.0 / 9.0
            else -> return Double.NaN
        }
        return when (toCode) {
            "c" -> celsius
            "f" -> celsius * 9.0 / 5.0 + 32.0
            "k" -> celsius + 273.15
            "r" -> (celsius + 273.15) * 9.0 / 5.0
            else -> Double.NaN
        }
    }

    fun convertNumberSystem(input: String, fromBase: Int): NumberSystemResult? {
        val cleaned = input.trim().uppercase()
        if (cleaned.isEmpty()) return NumberSystemResult("", "", "", "")
        return try {
            val value = BigInteger(cleaned, fromBase)
            NumberSystemResult(
                bin = value.toString(2),
                oct = value.toString(8),
                dec = value.toString(10),
                hex = value.toString(16).uppercase()
            )
        } catch (_: Exception) {
            null
        }
    }

    data class NumberSystemResult(
        val bin: String,
        val oct: String,
        val dec: String,
        val hex: String
    )
}
