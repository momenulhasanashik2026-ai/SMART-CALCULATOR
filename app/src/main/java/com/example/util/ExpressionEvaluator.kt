package com.example.util

class ExpressionEvaluator {
    fun evaluate(expression: String): Double {
        val cleanExpr = expression.replace("×", "*").replace("÷", "/")
        return Parser(cleanExpr).parse()
    }

    private inner class Parser(private val cleanExpr: String) {
        private var pos = -1
        private var ch = 0

        fun parse(): Double {
            nextChar()
            val x = parseExpression()
            if (pos < cleanExpr.length) throw IllegalArgumentException("Unexpected character after expression: " + ch.toChar())
            return x
        }

        private fun nextChar() {
            ch = if (++pos < cleanExpr.length) cleanExpr[pos].code else -1
        }

        private fun eat(charToEat: Int): Boolean {
            while (ch == ' '.code) nextChar()
            if (ch == charToEat) {
                nextChar()
                return true
            }
            return false
        }

        private fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                if (eat('+'.code)) x += parseTerm()
                else if (eat('-'.code)) x -= parseTerm()
                else return x
            }
        }

        private fun parseTerm(): Double {
            var x = parseFactor()
            while (true) {
                if (eat('*'.code)) x *= parseFactor()
                else if (eat('/'.code)) {
                    val divisor = parseFactor()
                    if (divisor == 0.0) throw ArithmeticException("Division by zero")
                    x /= divisor
                }
                else return x
            }
        }

        private fun parseFactor(): Double {
            if (eat('+'.code)) return parseFactor()
            if (eat('-'.code)) return -parseFactor()

            var x: Double
            val startPos = pos
            if (eat('('.code)) {
                x = parseExpression()
                if (!eat(')'.code)) throw IllegalArgumentException("Missing closing parenthesis")
            } else if ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) {
                while ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) nextChar()
                val subStr = cleanExpr.substring(startPos, pos)
                x = subStr.toDoubleOrNull() ?: throw IllegalArgumentException("Invalid number: $subStr")
            } else {
                throw IllegalArgumentException("Unexpected character: " + ch.toChar())
            }

            return x
        }
    }

    fun formatResult(value: Double): String {
        if (value.isInfinite() || value.isNaN()) {
            return "Error"
        }
        return if (value % 1 == 0.0) {
            if (value > Long.MAX_VALUE.toDouble() || value < Long.MIN_VALUE.toDouble()) {
                value.toString()
            } else {
                value.toLong().toString()
            }
        } else {
            val formatted = String.format(java.util.Locale.US, "%.10f", value)
            formatted.replace(Regex("0+$"), "").replace(Regex("\\.$"), "")
        }
    }
}
