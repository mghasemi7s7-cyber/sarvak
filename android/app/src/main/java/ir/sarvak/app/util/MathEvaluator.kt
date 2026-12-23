package ir.sarvak.app.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.math.pow

data class InlineMathMatch(
    val expression: String,
    val resultFormatted: String,
    val usesPersianDigits: Boolean
)

/**
 * ارزیاب سبک و دقیق عبارات ریاضی داخل خط (مشابه Apple Math Notes)
 * مثال: "125 * 4 =" -> "500"  یا  "۱۲۵ × ۴ =" -> "۵۰۰"
 */
object MathEvaluator {

    private val TRAILING_EXPR_REGEX = Regex("""([0-9۰-۹٠-٩.,\s+\-*/×÷^%()]+)=\s*$""")

    fun detectTrailingMath(text: String): InlineMathMatch? {
        val trimmedEnd = text.trimEnd()
        if (!trimmedEnd.endsWith("=")) return null
        val match = TRAILING_EXPR_REGEX.find(trimmedEnd) ?: return null
        val rawExpr = match.groupValues[1].trim()
        if (rawExpr.isEmpty()) return null
        // باید حداقل یک عملگر ریاضی داشته باشد تا مثلاً "5 =" پیشنهاد بی‌مورد ندهد
        val normalized = normalizeExpression(rawExpr)
        if (!normalized.any { it in "+-*/^%" }) return null
        // اگر فقط عدد منفی ساده بود مثل "-5 ="، ارزیابی نکن
        if (normalized.matches(Regex("""^[+-]?\d+(\.\d+)?$"""))) return null

        val value = evaluate(normalized) ?: return null
        if (!value.isFinite()) return null
        val usesPersian = rawExpr.any { it in '۰'..'۹' }
        val formatted = formatResult(value, usesPersian)
        return InlineMathMatch(rawExpr, formatted, usesPersian)
    }

    fun normalizeExpression(raw: String): String {
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            when (ch) {
                in '۰'..'۹' -> sb.append((ch - '۰').toString())
                in '٠'..'٩' -> sb.append((ch - '٠').toString())
                '×', 'x', 'X' -> sb.append('*')
                '÷' -> sb.append('/')
                '−', '–', '—' -> sb.append('-')
                '٫' -> sb.append('.')
                ',', '٬' -> Unit // نادیده گرفتن جداکننده هزارگان
                else -> sb.append(ch)
            }
        }
        return sb.toString().trim()
    }

    fun evaluate(rawExpr: String): Double? {
        val expr = normalizeExpression(rawExpr)
        if (expr.isEmpty()) return null
        return try {
            val parser = Parser(expr)
            val result = parser.parseExpression()
            if (parser.hasRemaining()) null else result
        } catch (_: Exception) {
            null
        }
    }

    private fun formatResult(value: Double, usePersianDigits: Boolean): String {
        val rounded = if (abs(value - value.toLong().toDouble()) < 1e-9 && abs(value) < 1e15) {
            DecimalFormat("#,###", DecimalFormatSymbols(Locale.US)).format(value.toLong())
        } else {
            DecimalFormat("#,###.######", DecimalFormatSymbols(Locale.US)).format(value)
        }
        return if (usePersianDigits) PersianDate.toPersianDigits(rounded) else rounded
    }

    private class Parser(private val input: String) {
        private var pos = 0

        private fun skipSpaces() {
            while (pos < input.length && input[pos].isWhitespace()) pos++
        }

        fun hasRemaining(): Boolean {
            skipSpaces()
            return pos < input.length
        }

        private fun eat(ch: Char): Boolean {
            skipSpaces()
            if (pos < input.length && input[pos] == ch) {
                pos++
                return true
            }
            return false
        }

        fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                when {
                    eat('+') -> x += parseTerm()
                    eat('-') -> x -= parseTerm()
                    else -> return x
                }
            }
        }

        private fun parseTerm(): Double {
            var x = parsePower()
            while (true) {
                when {
                    eat('*') -> x *= parsePower()
                    eat('/') -> {
                        val d = parsePower()
                        if (d == 0.0) throw ArithmeticException("Division by zero")
                        x /= d
                    }
                    eat('%') -> {
                        val d = parsePower()
                        if (d == 0.0) throw ArithmeticException("Modulo by zero")
                        x %= d
                    }
                    else -> return x
                }
            }
        }

        private fun parsePower(): Double {
            var x = parseFactor()
            if (eat('^')) {
                x = x.pow(parsePower())
            }
            return x
        }

        private fun parseFactor(): Double {
            if (eat('+')) return parseFactor()
            if (eat('-')) return -parseFactor()
            skipSpaces()
            if (eat('(')) {
                val x = parseExpression()
                if (!eat(')')) throw IllegalArgumentException("Missing ')'")
                return x
            }
            val start = pos
            while (pos < input.length && (input[pos].isDigit() || input[pos] == '.')) pos++
            if (pos == start) throw IllegalArgumentException("Unexpected char")
            return input.substring(start, pos).toDouble()
        }
    }
}
