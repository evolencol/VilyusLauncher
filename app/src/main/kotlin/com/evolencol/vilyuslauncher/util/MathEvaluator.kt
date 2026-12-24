package com.evolencol.vilyuslauncher.util

import java.text.DecimalFormat
import kotlin.math.pow

/**
 * Lightweight, safe arithmetic expression evaluator for Spotlight instant calculator results.
 * Supports +, -, *, /, ^, %, parentheses, decimals, and unicode operators (×, ÷, −).
 */
object MathEvaluator {
    private val df = DecimalFormat("#.######")

    fun evaluate(rawInput: String): String? {
        val expr = rawInput.trim()
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace(",", ".")
            .replace(" ", "")
        if (expr.length < 2) return null
        if (!expr.any { it in "+-*/^%" }) return null
        if (!expr.all { it.isDigit() || it in "+-*/^%.()" }) return null
        return try {
            val result = Parser(expr).parse()
            if (result.isNaN() || result.isInfinite()) null
            else df.format(result)
        } catch (_: Exception) {
            null
        }
    }

    private class Parser(private val s: String) {
        private var pos = 0

        fun parse(): Double {
            val value = parseExpression()
            if (pos < s.length) throw IllegalArgumentException("Unexpected char")
            return value
        }

        private fun parseExpression(): Double {
            var x = parseTerm()
            while (pos < s.length) {
                when (s[pos]) {
                    '+' -> { pos++; x += parseTerm() }
                    '-' -> { pos++; x -= parseTerm() }
                    else -> return x
                }
            }
            return x
        }

        private fun parseTerm(): Double {
            var x = parseFactor()
            while (pos < s.length) {
                when (s[pos]) {
                    '*' -> { pos++; x *= parseFactor() }
                    '/' -> { pos++; x /= parseFactor() }
                    '%' -> { pos++; x %= parseFactor() }
                    else -> return x
                }
            }
            return x
        }

        private fun parseFactor(): Double {
            if (pos < s.length && s[pos] == '+') { pos++; return parseFactor() }
            if (pos < s.length && s[pos] == '-') { pos++; return -parseFactor() }
            val start = pos
            var x = when {
                pos < s.length && s[pos] == '(' -> {
                    pos++
                    val inner = parseExpression()
                    if (pos >= s.length || s[pos] != ')') throw IllegalArgumentException("Missing )")
                    pos++
                    inner
                }
                pos < s.length && (s[pos].isDigit() || s[pos] == '.') -> {
                    while (pos < s.length && (s[pos].isDigit() || s[pos] == '.')) pos++
                    s.substring(start, pos).toDouble()
                }
                else -> throw IllegalArgumentException("Unexpected token")
            }
            if (pos < s.length && s[pos] == '^') {
                pos++
                x = x.pow(parseFactor())
            }
            return x
        }
    }
}
