package com.rachitsharma.calculator.engine

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

enum class AngleUnit(val label: String) {
    DEG("deg"),
    RAD("rad")
}

enum class NumberFormatStyle(val label: String, val example: String) {
    INTERNATIONAL("International", "1,234,567.89"),
    INDIAN("Indian", "12,34,567.89"),
    NONE("None", "1234567.89")
}

sealed class EvalResult {
    data class Success(val rawValue: Double, val exactDecimal: BigDecimal?, val formatted: String) : EvalResult()
    data class Error(val message: String) : EvalResult()
    data object Empty : EvalResult()
}

object MathEngine {

    private val MC = MathContext(16, RoundingMode.HALF_UP)

    private sealed class Token {
        data class Num(val text: String) : Token()
        data class Const(val name: String) : Token()
        data class Func(val name: String) : Token()
        data class Op(val symbol: Char) : Token()
        data object LParen : Token()
        data object RParen : Token()
        data object Percent : Token()
        data object Factorial : Token()
    }

    fun evaluate(
        expression: String,
        angleUnit: AngleUnit = AngleUnit.DEG,
        formatStyle: NumberFormatStyle = NumberFormatStyle.INTERNATIONAL,
        decimalPrecision: Int = 0
    ): EvalResult {
        val cleaned = expression.trim()
        if (cleaned.isEmpty()) return EvalResult.Empty

        return try {
            val normalized = normalizeInput(cleaned)
            val rawTokens = tokenize(normalized)
            if (rawTokens.isEmpty()) return EvalResult.Empty

            val balancedTokens = autoCloseParentheses(rawTokens)
            val tokens = insertImplicitMultiplication(balancedTokens)

            // Fast exact BigDecimal evaluation for pure arithmetic expressions
            val exact = tryEvalExactBigDecimal(tokens)
            if (exact != null) {
                val stripped = exact.stripTrailingZeros()
                val finalDec = if (stripped.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else stripped
                val formatted = formatBigDecimal(finalDec, formatStyle, decimalPrecision)
                return EvalResult.Success(finalDec.toDouble(), finalDec, formatted)
            }

            // Full scientific parser using Double with domain checks & trig snapping
            val parser = DoubleParser(tokens, angleUnit)
            val result = parser.parseExpression()
            if (!parser.isAtEnd()) return EvalResult.Error("Invalid expression")
            if (result.isNaN()) return EvalResult.Error("Out of domain")
            if (result.isInfinite()) return EvalResult.Error("Overflow")

            val snapped = snapNearZeroOrInt(result)
            val formatted = formatDouble(snapped, formatStyle, decimalPrecision)
            EvalResult.Success(snapped, null, formatted)
        } catch (e: ArithmeticException) {
            EvalResult.Error(e.message ?: "Can't divide by 0")
        } catch (e: DomainException) {
            EvalResult.Error(e.message ?: "Out of domain")
        } catch (_: Exception) {
            EvalResult.Error("Invalid expression")
        }
    }

    fun formatDisplayExpression(expression: String): String = expression

    fun canShowPreview(expression: String): Boolean {
        val t = expression.trim()
        if (t.isEmpty()) return false
        val stripped = t.replace(",", "")
        // Hide preview if it's just a plain number or constant without operators/functions
        if (stripped.matches(Regex("^[+-]?\\d*(\\.\\d+)?$"))) return false
        return true
    }

    private fun normalizeInput(input: String): String {
        return input
            .replace(",", "")
            .replace(" ", "")
            .replace("−", "-")
            .replace("–", "-")
            .replace("×", "*")
            .replace("÷", "/")
            .replace("²", "^2")
            .replace("³", "^3")
            .replace("sin⁻¹", "asin")
            .replace("cos⁻¹", "acos")
            .replace("tan⁻¹", "atan")
    }

    private fun tokenize(s: String): List<Token> {
        val out = mutableListOf<Token>()
        var i = 0
        while (i < s.length) {
            val c = s[i]
            when {
                c.isDigit() || c == '.' -> {
                    val start = i
                    var hasDot = false
                    while (i < s.length && (s[i].isDigit() || s[i] == '.')) {
                        if (s[i] == '.') {
                            if (hasDot) throw IllegalArgumentException("Invalid number")
                            hasDot = true
                        }
                        i++
                    }
                    // Scientific notation like 1.2E-5
                    if (i < s.length && s[i] == 'E') {
                        val eIdx = i
                        i++
                        if (i < s.length && (s[i] == '+' || s[i] == '-')) i++
                        val expStart = i
                        while (i < s.length && s[i].isDigit()) i++
                        if (i == expStart) {
                            i = eIdx
                        }
                    }
                    val numStr = s.substring(start, i)
                    if (numStr == ".") throw IllegalArgumentException("Invalid number")
                    out.add(Token.Num(numStr))
                }
                c == '(' -> {
                    out.add(Token.LParen); i++
                }
                c == ')' -> {
                    out.add(Token.RParen); i++
                }
                c == '+' || c == '-' || c == '*' || c == '/' || c == '^' -> {
                    out.add(Token.Op(c)); i++
                }
                c == '%' -> {
                    out.add(Token.Percent); i++
                }
                c == '!' -> {
                    out.add(Token.Factorial); i++
                }
                c == 'π' -> {
                    out.add(Token.Const("pi")); i++
                }
                c == '√' -> {
                    out.add(Token.Func("sqrt")); i++
                }
                c == '∛' -> {
                    out.add(Token.Func("cbrt")); i++
                }
                c == 'e' -> {
                    out.add(Token.Const("e")); i++
                }
                c.isLetter() -> {
                    val start = i
                    while (i < s.length && s[i].isLetter()) i++
                    val word = s.substring(start, i).lowercase()
                    when (word) {
                        "sin", "cos", "tan", "asin", "acos", "atan",
                        "log", "ln", "sqrt", "cbrt", "abs", "exp", "tenpow" -> out.add(Token.Func(word))
                        "pi" -> out.add(Token.Const("pi"))
                        else -> throw IllegalArgumentException("Unknown token: $word")
                    }
                }
                else -> throw IllegalArgumentException("Unexpected char: $c")
            }
        }
        return out
    }

    private fun autoCloseParentheses(tokens: List<Token>): List<Token> {
        var balance = 0
        for (t in tokens) {
            if (t is Token.LParen) balance++
            else if (t is Token.RParen) balance--
        }
        if (balance <= 0) return tokens
        val out = tokens.toMutableList()
        repeat(balance) { out.add(Token.RParen) }
        return out
    }

    private fun isValueEnd(t: Token): Boolean =
        t is Token.Num || t is Token.Const || t is Token.RParen || t is Token.Percent || t is Token.Factorial

    private fun isValueStart(t: Token): Boolean =
        t is Token.Num || t is Token.Const || t is Token.Func || t is Token.LParen

    private fun insertImplicitMultiplication(tokens: List<Token>): List<Token> {
        if (tokens.size < 2) return tokens
        val out = mutableListOf<Token>()
        for (i in tokens.indices) {
            val cur = tokens[i]
            if (i > 0) {
                val prev = tokens[i - 1]
                if (isValueEnd(prev) && isValueStart(cur)) {
                    out.add(Token.Op('*'))
                }
            }
            out.add(cur)
        }
        return out
    }

    // Exact BigDecimal evaluator only if no scientific functions/constants/power/factorial exist
    private fun tryEvalExactBigDecimal(tokens: List<Token>): BigDecimal? {
        if (tokens.any { it is Token.Func || it is Token.Const || it is Token.Factorial || (it is Token.Op && it.symbol == '^') }) {
            return null
        }
        return try {
            val p = BigDecimalParser(tokens)
            val v = p.parseExpression()
            if (!p.isAtEnd()) null else v
        } catch (e: ArithmeticException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    private class DomainException(message: String) : RuntimeException(message)

    private class BigDecimalParser(private val tokens: List<Token>) {
        private var pos = 0

        fun isAtEnd(): Boolean = pos >= tokens.size
        private fun peek(): Token? = tokens.getOrNull(pos)
        private fun consume(): Token = tokens[pos++]

        fun parseExpression(): BigDecimal {
            var left = parseTerm()
            while (true) {
                val t = peek()
                if (t is Token.Op && (t.symbol == '+' || t.symbol == '-')) {
                    consume()
                    val rightTokIdx = pos
                    val right = parseTerm()
                    // Check if the term right after +/- ended with a standalone percent (e.g. 100 + 10%)
                    val isSimplePercent = isSimplePercentSpan(rightTokIdx, pos)
                    val effectiveRight = if (isSimplePercent) {
                        // right is already divided by 100 in parsePostfix, so multiply by left
                        left.multiply(right, MC)
                    } else {
                        right
                    }
                    left = if (t.symbol == '+') {
                        left.add(effectiveRight, MC)
                    } else {
                        left.subtract(effectiveRight, MC)
                    }
                } else break
            }
            return left
        }

        private fun isSimplePercentSpan(startIdx: Int, endIdx: Int): Boolean {
            if (endIdx - startIdx == 2) {
                val a = tokens[startIdx]
                val b = tokens[startIdx + 1]
                return a is Token.Num && b is Token.Percent
            }
            return false
        }

        private fun parseTerm(): BigDecimal {
            var left = parseUnary()
            while (true) {
                val t = peek()
                if (t is Token.Op && (t.symbol == '*' || t.symbol == '/')) {
                    consume()
                    val right = parseUnary()
                    left = if (t.symbol == '*') {
                        left.multiply(right, MC)
                    } else {
                        if (right.compareTo(BigDecimal.ZERO) == 0) {
                            throw ArithmeticException("Can't divide by 0")
                        }
                        left.divide(right, MC)
                    }
                } else break
            }
            return left
        }

        private fun parseUnary(): BigDecimal {
            val t = peek()
            if (t is Token.Op && t.symbol == '-') {
                consume()
                return parseUnary().negate()
            }
            if (t is Token.Op && t.symbol == '+') {
                consume()
                return parseUnary()
            }
            return parsePostfix()
        }

        private fun parsePostfix(): BigDecimal {
            var v = parsePrimary()
            while (peek() is Token.Percent) {
                consume()
                v = v.divide(BigDecimal.valueOf(100), MC)
            }
            return v
        }

        private fun parsePrimary(): BigDecimal {
            return when (val t = peek()) {
                is Token.Num -> {
                    consume()
                    BigDecimal(t.text, MC)
                }
                is Token.LParen -> {
                    consume()
                    val v = parseExpression()
                    if (peek() is Token.RParen) consume()
                    v
                }
                else -> throw IllegalArgumentException("Expected primary")
            }
        }
    }

    private class DoubleParser(
        private val tokens: List<Token>,
        private val angleUnit: AngleUnit
    ) {
        private var pos = 0

        fun isAtEnd(): Boolean = pos >= tokens.size
        private fun peek(): Token? = tokens.getOrNull(pos)
        private fun consume(): Token = tokens[pos++]

        fun parseExpression(): Double {
            var left = parseTerm()
            while (true) {
                val t = peek()
                if (t is Token.Op && (t.symbol == '+' || t.symbol == '-')) {
                    consume()
                    val rightStart = pos
                    val right = parseTerm()
                    val isSimplePct = (pos - rightStart == 2) &&
                        tokens[rightStart] is Token.Num &&
                        tokens[rightStart + 1] is Token.Percent
                    val effRight = if (isSimplePct) left * right else right
                    left = if (t.symbol == '+') left + effRight else left - effRight
                } else break
            }
            return left
        }

        private fun parseTerm(): Double {
            var left = parseUnary()
            while (true) {
                val t = peek()
                if (t is Token.Op && (t.symbol == '*' || t.symbol == '/')) {
                    consume()
                    val right = parseUnary()
                    left = if (t.symbol == '*') {
                        left * right
                    } else {
                        if (right == 0.0) throw ArithmeticException("Can't divide by 0")
                        left / right
                    }
                } else break
            }
            return left
        }

        private fun parseUnary(): Double {
            val t = peek()
            if (t is Token.Op && t.symbol == '-') {
                consume()
                return -parseUnary()
            }
            if (t is Token.Op && t.symbol == '+') {
                consume()
                return parseUnary()
            }
            return parsePower()
        }

        private fun parsePower(): Double {
            val base = parsePostfix()
            val t = peek()
            if (t is Token.Op && t.symbol == '^') {
                consume()
                val exponent = parseUnary()
                val res = base.pow(exponent)
                if (res.isNaN()) throw DomainException("Out of domain")
                if (res.isInfinite()) throw DomainException("Overflow")
                return res
            }
            return base
        }

        private fun parsePostfix(): Double {
            var v = parsePrimary()
            while (true) {
                when (peek()) {
                    is Token.Percent -> {
                        consume()
                        v /= 100.0
                    }
                    is Token.Factorial -> {
                        consume()
                        v = factorial(v)
                    }
                    else -> break
                }
            }
            return v
        }

        private fun parsePrimary(): Double {
            return when (val t = peek()) {
                is Token.Num -> {
                    consume()
                    t.text.toDouble()
                }
                is Token.Const -> {
                    consume()
                    if (t.name == "pi") Math.PI else Math.E
                }
                is Token.Func -> {
                    consume()
                    val arg = if (peek() is Token.LParen) {
                        consume()
                        val inner = parseExpression()
                        if (peek() is Token.RParen) consume()
                        inner
                    } else {
                        parseUnary()
                    }
                    applyFunction(t.name, arg)
                }
                is Token.LParen -> {
                    consume()
                    val inner = parseExpression()
                    if (peek() is Token.RParen) consume()
                    inner
                }
                else -> throw IllegalArgumentException("Invalid expression")
            }
        }

        private fun toRad(v: Double): Double =
            if (angleUnit == AngleUnit.DEG) Math.toRadians(v) else v

        private fun fromRad(v: Double): Double =
            if (angleUnit == AngleUnit.DEG) Math.toDegrees(v) else v

        private fun applyFunction(name: String, x: Double): Double {
            return when (name) {
                "sin" -> {
                    val r = sin(toRad(x))
                    if (abs(r) < 1e-13) 0.0 else r
                }
                "cos" -> {
                    val r = cos(toRad(x))
                    if (abs(r) < 1e-13) 0.0 else r
                }
                "tan" -> {
                    val rad = toRad(x)
                    if (abs(cos(rad)) < 1e-13) throw DomainException("Undefined")
                    val r = tan(rad)
                    if (abs(r) < 1e-13) 0.0 else r
                }
                "asin" -> {
                    if (x < -1.0 || x > 1.0) throw DomainException("Out of domain")
                    fromRad(asin(x))
                }
                "acos" -> {
                    if (x < -1.0 || x > 1.0) throw DomainException("Out of domain")
                    fromRad(acos(x))
                }
                "atan" -> fromRad(atan(x))
                "log" -> {
                    if (x <= 0.0) throw DomainException("Out of domain")
                    log10(x)
                }
                "ln" -> {
                    if (x <= 0.0) throw DomainException("Out of domain")
                    ln(x)
                }
                "sqrt" -> {
                    if (x < 0.0) throw DomainException("Out of domain")
                    sqrt(x)
                }
                "cbrt" -> cbrt(x)
                "abs" -> abs(x)
                "exp" -> exp(x)
                "tenpow" -> 10.0.pow(x)
                else -> throw IllegalArgumentException("Unknown function: $name")
            }
        }

        private fun factorial(x: Double): Double {
            if (x < 0.0 || floor(x) != x) throw DomainException("Out of domain")
            if (x > 170.0) throw DomainException("Overflow")
            var res = 1.0
            var i = 2
            val n = x.toInt()
            while (i <= n) {
                res *= i
                i++
            }
            return res
        }
    }

    private fun snapNearZeroOrInt(v: Double): Double {
        if (abs(v) < 1e-14) return 0.0
        val nearest = kotlin.math.round(v)
        if (abs(v) > 1e-9 && abs(v) < 1e12 && abs(v - nearest) < 1e-12 * maxOf(1.0, abs(nearest))) {
            return nearest
        }
        return v
    }

    fun formatBigDecimal(
        value: BigDecimal,
        style: NumberFormatStyle,
        decimalPrecision: Int
    ): String {
        val absVal = value.abs()
        if (absVal.compareTo(BigDecimal.ZERO) == 0) return "0"
        if (absVal >= BigDecimal("1E14") || absVal < BigDecimal("1E-9")) {
            return formatScientific(value.toDouble())
        }
        val rounded = if (decimalPrecision in 1..10) {
            value.setScale(decimalPrecision, RoundingMode.HALF_UP).stripTrailingZeros()
        } else {
            value.setScale(10, RoundingMode.HALF_UP).stripTrailingZeros()
        }
        val plain = rounded.toPlainString()
        return applyGrouping(plain, style)
    }

    fun formatDouble(
        value: Double,
        style: NumberFormatStyle,
        decimalPrecision: Int
    ): String {
        if (value == 0.0 || value == -0.0) return "0"
        if (value.isNaN()) return "Out of domain"
        if (value.isInfinite()) return "Overflow"
        val absVal = abs(value)
        if (absVal >= 1e14 || absVal < 1e-9) {
            return formatScientific(value)
        }
        val scale = if (decimalPrecision in 1..10) decimalPrecision else 10
        val bd = BigDecimal.valueOf(value)
            .setScale(scale, RoundingMode.HALF_UP)
            .stripTrailingZeros()
        if (bd.compareTo(BigDecimal.ZERO) == 0) return "0"
        return applyGrouping(bd.toPlainString(), style)
    }

    private fun formatScientific(v: Double): String {
        val s = String.format(java.util.Locale.US, "%.8E", v)
        val parts = s.split("E")
        val mantissa = parts[0].trimEnd('0').trimEnd('.')
        val exp = parts[1].toInt()
        return "${mantissa}×10^$exp"
    }

    fun applyGrouping(plain: String, style: NumberFormatStyle): String {
        if (style == NumberFormatStyle.NONE) return plain
        val neg = plain.startsWith("-")
        val body = if (neg) plain.substring(1) else plain
        val dotIdx = body.indexOf('.')
        val intPart = if (dotIdx >= 0) body.substring(0, dotIdx) else body
        val fracPart = if (dotIdx >= 0) body.substring(dotIdx) else ""

        if (intPart.length <= 3) return (if (neg) "−" else "") + intPart + fracPart

        val grouped = when (style) {
            NumberFormatStyle.INTERNATIONAL -> {
                val sb = StringBuilder()
                val len = intPart.length
                for (i in 0 until len) {
                    sb.append(intPart[i])
                    val rem = len - 1 - i
                    if (rem > 0 && rem % 3 == 0) sb.append(',')
                }
                sb.toString()
            }
            NumberFormatStyle.INDIAN -> {
                val last3 = intPart.takeLast(3)
                var rest = intPart.dropLast(3)
                val chunks = mutableListOf<String>()
                while (rest.length > 2) {
                    chunks.add(0, rest.takeLast(2))
                    rest = rest.dropLast(2)
                }
                if (rest.isNotEmpty()) chunks.add(0, rest)
                chunks.joinToString(",") + "," + last3
            }
            NumberFormatStyle.NONE -> intPart
        }

        return (if (neg) "−" else "") + grouped + fracPart
    }

    /** Formats numeric expression live by adding grouping commas to integer portions without shifting logic */
    fun formatExpressionWithGrouping(expr: String, style: NumberFormatStyle): String {
        if (style == NumberFormatStyle.NONE || expr.isEmpty()) return expr
        val sb = StringBuilder()
        var i = 0
        while (i < expr.length) {
            val c = expr[i]
            if (c.isDigit()) {
                val start = i
                while (i < expr.length && expr[i].isDigit()) i++
                val digits = expr.substring(start, i)
                // Don't group digits after a decimal point
                val afterDot = start > 0 && expr[start - 1] == '.'
                sb.append(if (afterDot) digits else applyGrouping(digits, style))
            } else {
                sb.append(c)
                i++
            }
        }
        return sb.toString()
    }
}
