package com.example.scicalc.math

internal enum class TokenType {
    NUMBER, IDENT,
    PLUS, MINUS, STAR, SLASH, PERCENT, CARET,
    LPAREN, RPAREN, COMMA,
    EOF
}

internal data class Token(
    val type: TokenType,
    val text: String,
    val pos: Int,
    val number: Double = 0.0,
)

/**
 * Lexer for the calculator expression language.
 *
 * Recognises: decimal numbers (incl. scientific notation), identifiers
 * (function / constant names), and the operator + grouping symbols
 * declared in [TokenType].
 */
internal class Tokenizer(private val src: String) {
    private var i = 0

    fun tokenize(): List<Token> {
        val out = mutableListOf<Token>()
        while (i < src.length) {
            val c = src[i]
            when {
                c.isWhitespace() -> i++
                c.isDigit() || (c == '.' && i + 1 < src.length && src[i + 1].isDigit()) ->
                    out += readNumber()
                c.isLetter() || c == '_' -> out += readIdent()
                else -> out += readSymbol()
            }
        }
        out += Token(TokenType.EOF, "", i)
        return out
    }

    private fun readNumber(): Token {
        val start = i
        while (i < src.length && src[i].isDigit()) i++
        if (i < src.length && src[i] == '.') {
            i++
            while (i < src.length && src[i].isDigit()) i++
        }
        if (i < src.length && (src[i] == 'e' || src[i] == 'E')) {
            i++
            if (i < src.length && (src[i] == '+' || src[i] == '-')) i++
            if (i >= src.length || !src[i].isDigit()) {
                throw EvalException("Malformed exponent", start)
            }
            while (i < src.length && src[i].isDigit()) i++
        }
        val text = src.substring(start, i)
        val value = text.toDoubleOrNull()
            ?: throw EvalException("Invalid number '$text'", start)
        return Token(TokenType.NUMBER, text, start, value)
    }

    private fun readIdent(): Token {
        val start = i
        while (i < src.length && (src[i].isLetterOrDigit() || src[i] == '_')) i++
        return Token(TokenType.IDENT, src.substring(start, i), start)
    }

    private fun readSymbol(): Token {
        val start = i
        val c = src[i++]
        val type = when (c) {
            '+' -> TokenType.PLUS
            '-' -> TokenType.MINUS
            '*' -> TokenType.STAR
            '/' -> TokenType.SLASH
            '%' -> TokenType.PERCENT
            '^' -> TokenType.CARET
            '(' -> TokenType.LPAREN
            ')' -> TokenType.RPAREN
            ',' -> TokenType.COMMA
            else -> throw EvalException("Unexpected character '$c'", start)
        }
        return Token(type, c.toString(), start)
    }
}
