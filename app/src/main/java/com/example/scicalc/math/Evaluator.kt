package com.example.scicalc.math

import kotlin.math.PI
import kotlin.math.E
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.acosh
import kotlin.math.asin
import kotlin.math.asinh
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.atanh
import kotlin.math.cbrt
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log
import kotlin.math.log10
import kotlin.math.log2
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh

class EvalException(message: String, val position: Int = -1) : RuntimeException(message)

enum class AngleMode { RADIANS, DEGREES }

/**
 * Evaluates a single line of input. The grammar is intentionally small:
 *
 *     expression := term (('+' | '-') term)*
 *     term       := unary (('*' | '/' | '%') unary)*
 *     unary      := ('+' | '-') unary | power
 *     power      := primary ('^' unary)?           // right-associative
 *     primary    := NUMBER
 *                 | IDENT ('(' expression (',' expression)* ')')?
 *                 | '(' expression ')'
 *
 * Unary minus is parsed *above* `^` so that `-2^2 == -4` (matching Python,
 * Wolfram Alpha and most calculators).
 *
 * The evaluator is stateless aside from the configured [angleMode] so the
 * UI can share one instance across all editor lines.
 */
class Evaluator(var angleMode: AngleMode = AngleMode.RADIANS) {

    fun evaluate(expression: String): Double {
        val trimmed = expression.trim()
        if (trimmed.isEmpty()) throw EvalException("Empty expression")
        val tokens = Tokenizer(trimmed).tokenize()
        val parser = Parser(tokens)
        val value = parser.parseExpression()
        parser.expectEof()
        if (value.isNaN()) throw EvalException("Result is NaN")
        return value
    }

    private inner class Parser(private val tokens: List<Token>) {
        private var pos = 0
        private fun peek() = tokens[pos]
        private fun consume(): Token = tokens[pos++]
        private fun match(type: TokenType): Boolean {
            if (peek().type == type) { pos++; return true }
            return false
        }

        fun expectEof() {
            if (peek().type != TokenType.EOF) {
                throw EvalException("Unexpected '${peek().text}'", peek().pos)
            }
        }

        fun parseExpression(): Double {
            var left = parseTerm()
            while (true) {
                val t = peek()
                when (t.type) {
                    TokenType.PLUS -> { consume(); left += parseTerm() }
                    TokenType.MINUS -> { consume(); left -= parseTerm() }
                    else -> return left
                }
            }
        }

        private fun parseTerm(): Double {
            var left = parseUnary()
            while (true) {
                val t = peek()
                when (t.type) {
                    TokenType.STAR -> { consume(); left *= parseUnary() }
                    TokenType.SLASH -> {
                        consume()
                        val r = parseUnary()
                        if (r == 0.0) throw EvalException("Division by zero", t.pos)
                        left /= r
                    }
                    TokenType.PERCENT -> {
                        consume()
                        val r = parseUnary()
                        if (r == 0.0) throw EvalException("Modulo by zero", t.pos)
                        left %= r
                    }
                    else -> return left
                }
            }
        }

        private fun parseUnary(): Double {
            val t = peek()
            return when (t.type) {
                TokenType.PLUS -> { consume(); parseUnary() }
                TokenType.MINUS -> { consume(); -parseUnary() }
                else -> parsePower()
            }
        }

        private fun parsePower(): Double {
            val base = parsePrimary()
            return if (match(TokenType.CARET)) base.pow(parseUnary()) else base
        }

        private fun parsePrimary(): Double {
            val t = consume()
            return when (t.type) {
                TokenType.NUMBER -> t.number
                TokenType.LPAREN -> {
                    val v = parseExpression()
                    if (!match(TokenType.RPAREN)) {
                        throw EvalException("Missing ')'", peek().pos)
                    }
                    v
                }
                TokenType.IDENT -> resolveIdent(t)
                else -> throw EvalException("Unexpected '${t.text}'", t.pos)
            }
        }

        private fun resolveIdent(t: Token): Double {
            val name = t.text.lowercase()
            if (!match(TokenType.LPAREN)) {
                return constants[name]
                    ?: throw EvalException("Unknown name '${t.text}'", t.pos)
            }
            val args = mutableListOf<Double>()
            if (peek().type != TokenType.RPAREN) {
                args += parseExpression()
                while (match(TokenType.COMMA)) {
                    args += parseExpression()
                }
            }
            if (!match(TokenType.RPAREN)) {
                throw EvalException("Missing ')' in call to '${t.text}'", peek().pos)
            }
            return applyFunction(name, args, t.pos)
        }
    }

    private fun applyFunction(name: String, args: List<Double>, pos: Int): Double {
        fun arity(n: Int) {
            if (args.size != n) {
                throw EvalException("'$name' expects $n argument(s), got ${args.size}", pos)
            }
        }

        fun toRad(x: Double) = if (angleMode == AngleMode.DEGREES) Math.toRadians(x) else x
        fun fromRad(x: Double) = if (angleMode == AngleMode.DEGREES) Math.toDegrees(x) else x

        return when (name) {
            "sin" -> { arity(1); sin(toRad(args[0])) }
            "cos" -> { arity(1); cos(toRad(args[0])) }
            "tan" -> { arity(1); tan(toRad(args[0])) }
            "asin" -> { arity(1); fromRad(asin(args[0])) }
            "acos" -> { arity(1); fromRad(acos(args[0])) }
            "atan" -> { arity(1); fromRad(atan(args[0])) }
            "atan2" -> { arity(2); fromRad(atan2(args[0], args[1])) }
            "sinh" -> { arity(1); sinh(args[0]) }
            "cosh" -> { arity(1); cosh(args[0]) }
            "tanh" -> { arity(1); tanh(args[0]) }
            "asinh" -> { arity(1); asinh(args[0]) }
            "acosh" -> { arity(1); acosh(args[0]) }
            "atanh" -> { arity(1); atanh(args[0]) }
            "ln" -> { arity(1); ln(args[0]) }
            "log" -> when (args.size) {
                1 -> log10(args[0])
                2 -> log(args[1], args[0])
                else -> throw EvalException("'log' expects 1 or 2 arguments", pos)
            }
            "log2" -> { arity(1); log2(args[0]) }
            "log10" -> { arity(1); log10(args[0]) }
            "exp" -> { arity(1); exp(args[0]) }
            "sqrt" -> { arity(1); sqrt(args[0]) }
            "cbrt" -> { arity(1); cbrt(args[0]) }
            "abs" -> { arity(1); abs(args[0]) }
            "floor" -> { arity(1); floor(args[0]) }
            "ceil" -> { arity(1); ceil(args[0]) }
            "round" -> { arity(1); round(args[0]) }
            "pow" -> { arity(2); args[0].pow(args[1]) }
            "max" -> {
                if (args.isEmpty()) throw EvalException("'max' needs >=1 argument", pos)
                args.max()
            }
            "min" -> {
                if (args.isEmpty()) throw EvalException("'min' needs >=1 argument", pos)
                args.min()
            }
            else -> throw EvalException("Unknown function '$name'", pos)
        }
    }

    companion object {
        private val constants = mapOf(
            "pi" to PI,
            "\u03c0" to PI,
            "e" to E,
            "tau" to PI * 2,
            "inf" to Double.POSITIVE_INFINITY,
        )
    }
}
