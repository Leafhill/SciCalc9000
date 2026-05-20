package com.example.scicalc.viewmodel

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import com.example.scicalc.math.AngleMode
import com.example.scicalc.math.EvalException
import com.example.scicalc.math.Evaluator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Result of evaluating a single editor line. */
sealed interface LineResult {
    data object Empty : LineResult
    data class Ok(val value: Double) : LineResult
    data class Error(val message: String) : LineResult
}

data class EditorLine(
    val id: Long,
    val field: TextFieldValue,
    val result: LineResult,
)

data class EditorState(
    val lines: List<EditorLine>,
    val focusedLineId: Long,
    val angleMode: AngleMode,
    val decimalPlaces: Int = DEFAULT_DECIMAL_PLACES,
) {
    companion object {
        const val DEFAULT_DECIMAL_PLACES = 4
        const val MIN_DECIMAL_PLACES = 0
        const val MAX_DECIMAL_PLACES = 10
    }
}

/**
 * Owns the document for the line-oriented calculator editor.
 *
 * Each line is an independent expression that is re-evaluated whenever its
 * text changes. The view layer drives the model through [onLineChanged],
 * [onLineFocused] and the keypad commands ([insertText], [backspace],
 * [newLine], [clearAll], [setAngleMode]).
 */
class CalculatorViewModel : ViewModel() {

    private val evaluator = Evaluator()
    private var nextId = 0L

    private val _state = MutableStateFlow(initialState())
    val state: StateFlow<EditorState> = _state.asStateFlow()

    private fun initialState(): EditorState {
        val first = freshLine()
        return EditorState(
            lines = listOf(first),
            focusedLineId = first.id,
            angleMode = AngleMode.RADIANS,
        )
    }

    private fun freshLine(text: String = ""): EditorLine {
        val tfv = TextFieldValue(text, TextRange(text.length))
        return EditorLine(
            id = nextId++,
            field = tfv,
            result = evaluate(text),
        )
    }

    private fun evaluate(text: String): LineResult {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return LineResult.Empty
        return try {
            LineResult.Ok(evaluator.evaluate(trimmed))
        } catch (e: EvalException) {
            LineResult.Error(e.message ?: "Error")
        } catch (e: ArithmeticException) {
            LineResult.Error(e.message ?: "Arithmetic error")
        }
    }

    // region View events

    fun onLineFocused(id: Long) {
        _state.value = _state.value.copy(focusedLineId = id)
    }

    fun onLineChanged(id: Long, value: TextFieldValue) {
        _state.update { current ->
            current.copy(
                lines = current.lines.map { line ->
                    if (line.id == id) {
                        line.copy(field = value, result = evaluate(value.text))
                    } else line
                },
                focusedLineId = id,
            )
        }
    }

    // endregion

    // region Keypad commands

    /**
     * Inserts [text] at the current selection of the focused line. If the
     * snippet contains a `|` character, the cursor is placed where the pipe
     * was (useful for tokens like `sin(|)`). Otherwise the cursor moves to
     * just after the inserted text.
     */
    fun insertText(text: String) {
        val pipeIndex = text.indexOf('|')
        val cleanText = if (pipeIndex >= 0) text.removeRange(pipeIndex, pipeIndex + 1) else text
        mutateFocused { line ->
            val tfv = line.field
            val sel = tfv.selection
            val before = tfv.text.substring(0, sel.min)
            val after = tfv.text.substring(sel.max)
            val newText = before + cleanText + after
            val cursor = if (pipeIndex >= 0) sel.min + pipeIndex else sel.min + cleanText.length
            line.copy(
                field = TextFieldValue(newText, TextRange(cursor)),
                result = evaluate(newText),
            )
        }
    }

    fun backspace() {
        val current = _state.value
        val idx = current.lines.indexOfFirst { it.id == current.focusedLineId }
        if (idx < 0) return
        val line = current.lines[idx]
        val sel = line.field.selection
        if (sel.min == 0 && sel.max == 0) {
            if (idx == 0) return
            val previous = current.lines[idx - 1]
            val mergedText = previous.field.text + line.field.text
            val merged = previous.copy(
                field = TextFieldValue(
                    mergedText,
                    TextRange(previous.field.text.length),
                ),
                result = evaluate(mergedText),
            )
            val newLines = current.lines.toMutableList().apply {
                set(idx - 1, merged)
                removeAt(idx)
            }
            _state.value = current.copy(lines = newLines, focusedLineId = merged.id)
            return
        }
        val text = line.field.text
        val (newText, newCursor) = if (sel.min == sel.max) {
            text.removeRange(sel.min - 1, sel.min) to (sel.min - 1)
        } else {
            text.removeRange(sel.min, sel.max) to sel.min
        }
        mutateFocused { l ->
            l.copy(
                field = TextFieldValue(newText, TextRange(newCursor)),
                result = evaluate(newText),
            )
        }
    }

    fun newLine() {
        val current = _state.value
        val idx = current.lines.indexOfFirst { it.id == current.focusedLineId }
        if (idx < 0) return
        val line = current.lines[idx]
        val text = line.field.text
        val sel = line.field.selection
        val left = text.substring(0, sel.min)
        val right = text.substring(sel.max)
        val updatedCurrent = line.copy(
            field = TextFieldValue(left, TextRange(left.length)),
            result = evaluate(left),
        )
        val newLine = EditorLine(
            id = nextId++,
            field = TextFieldValue(right, TextRange(0)),
            result = evaluate(right),
        )
        val newLines = current.lines.toMutableList().apply {
            set(idx, updatedCurrent)
            add(idx + 1, newLine)
        }
        _state.value = current.copy(lines = newLines, focusedLineId = newLine.id)
    }

    fun clearAll() {
        val first = freshLine()
        _state.value = EditorState(
            lines = listOf(first),
            focusedLineId = first.id,
            angleMode = _state.value.angleMode,
        )
    }

    fun insertLastResult() {
        val current = _state.value
        val idx = current.lines.indexOfFirst { it.id == current.focusedLineId }
        if (idx <= 0) return
        val previousResult = current.lines[idx - 1].result
        if (previousResult is LineResult.Ok) {
            insertText(formatNumber(previousResult.value, current.decimalPlaces))
        }
    }

    fun setAngleMode(mode: AngleMode) {
        evaluator.angleMode = mode
        _state.update { current ->
            current.copy(
                angleMode = mode,
                lines = current.lines.map { it.copy(result = evaluate(it.field.text)) },
            )
        }
    }

    fun setDecimalPlaces(n: Int) {
        _state.update { current ->
            current.copy(
                decimalPlaces = n.coerceIn(
                    EditorState.MIN_DECIMAL_PLACES,
                    EditorState.MAX_DECIMAL_PLACES,
                ),
            )
        }
    }

    // endregion

    private inline fun mutateFocused(crossinline transform: (EditorLine) -> EditorLine) {
        _state.update { current ->
            current.copy(
                lines = current.lines.map { line ->
                    if (line.id == current.focusedLineId) transform(line) else line
                },
            )
        }
    }

    private fun MutableStateFlow<EditorState>.update(transform: (EditorState) -> EditorState) {
        value = transform(value)
    }

    companion object {
        /**
         * Render a [Double] the way calculator UIs expect.
         *
         * - Always uses [java.util.Locale.ROOT] so the decimal separator is
         *   `.` regardless of the device locale.
         * - Strips trailing zeros so `7.0000` becomes `7` and `7.1230` becomes
         *   `7.123`.
         * - Falls back to scientific notation (`1.234e+15`, `5e-08`) for
         *   numbers that would either round to `0` at the requested precision
         *   or grow too large for fixed-point display.
         *
         * @param decimalPlaces max digits after the decimal point in
         *     fixed-point mode (and `decimalPlaces` significant digits after
         *     the leading one in scientific mode). Clamped to `0..12`.
         */
        fun formatNumber(value: Double, decimalPlaces: Int = 4): String {
            if (value.isNaN()) return "NaN"
            if (value.isInfinite()) return if (value > 0) "\u221e" else "-\u221e"
            if (value == 0.0) return "0"
            val dp = decimalPlaces.coerceIn(0, 12)
            val absVal = kotlin.math.abs(value)
            val roundTo0Threshold = if (dp == 0) 0.5 else 0.5 * pow10(-dp)
            return if (absVal < roundTo0Threshold || absVal >= 1e12) {
                String.format(java.util.Locale.ROOT, "%.${dp}e", value).trimZeros()
            } else {
                String.format(java.util.Locale.ROOT, "%.${dp}f", value).trimZeros()
            }
        }

        private fun pow10(exp: Int): Double {
            var v = 1.0
            val a = kotlin.math.abs(exp)
            repeat(a) { v *= 10.0 }
            return if (exp < 0) 1.0 / v else v
        }

        private fun String.trimZeros(): String {
            if (!contains('.') && !contains('e') && !contains('E')) return this
            val parts = split('e', 'E')
            val mantissa = parts[0].trimEnd('0').trimEnd('.')
            val result = if (parts.size > 1) "${mantissa}e${parts[1]}" else mantissa
            return result.ifEmpty { "0" }
        }
    }
}
