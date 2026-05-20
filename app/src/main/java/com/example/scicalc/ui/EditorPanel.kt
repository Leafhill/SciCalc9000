package com.example.scicalc.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scicalc.ui.theme.MaterialThemeExtras
import com.example.scicalc.viewmodel.CalculatorViewModel
import com.example.scicalc.viewmodel.EditorLine
import com.example.scicalc.viewmodel.LineResult
import kotlinx.coroutines.delay

private const val CURSOR_BLINK_MS = 530L

/**
 * Document-style editor: a vertical list of expression rows. Each row owns
 * an inline text field on the left and a right-aligned result column,
 * separated by a vertical divider.
 *
 * The text fields are [BasicTextField]s in `readOnly` mode so the system
 * soft keyboard never appears - all input is dispatched from the on-screen
 * keypad below. Because `readOnly` text fields suppress the built-in caret
 * we draw our own blinking cursor on top of the inner text using the
 * captured [TextLayoutResult].
 */
@Composable
fun EditorPanel(
    lines: List<EditorLine>,
    focusedLineId: Long,
    decimalPlaces: Int,
    onFieldChange: (Long, TextFieldValue) -> Unit,
    onLineFocused: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val extras = MaterialThemeExtras

    LaunchedEffect(lines.size) {
        if (lines.isNotEmpty()) listState.animateScrollToItem(lines.size - 1)
    }

    Box(modifier = modifier.background(extras.editorBackground)) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            items(lines, key = { it.id }) { line ->
                LineRow(
                    line = line,
                    isFocused = line.id == focusedLineId,
                    decimalPlaces = decimalPlaces,
                    onFieldChange = { onFieldChange(line.id, it) },
                    onFocused = { onLineFocused(line.id) },
                )
            }
        }
    }
}

@Composable
private fun LineRow(
    line: EditorLine,
    isFocused: Boolean,
    decimalPlaces: Int,
    onFieldChange: (TextFieldValue) -> Unit,
    onFocused: () -> Unit,
) {
    val extras = MaterialThemeExtras
    val cursorColor = MaterialTheme.colorScheme.primary
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(isFocused) {
        if (isFocused) runCatching { focusRequester.requestFocus() }
    }

    // State driving the manual cursor overlay.
    var textLayout by remember { mutableStateOf<TextLayoutResult?>(null) }
    var cursorVisible by remember { mutableStateOf(true) }
    LaunchedEffect(isFocused, line.field.selection) {
        if (!isFocused) {
            cursorVisible = false
            return@LaunchedEffect
        }
        // Restart blink whenever cursor moves so the caret is solid right after
        // a keystroke, similar to a real text editor.
        cursorVisible = true
        while (true) {
            delay(CURSOR_BLINK_MS)
            cursorVisible = !cursorVisible
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 36.dp)
            .height(IntrinsicSize.Min)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Gutter(isFocused = isFocused, mutedColor = extras.muted)

        BasicTextField(
            value = line.field,
            onValueChange = onFieldChange,
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester)
                .onFocusChanged { if (it.isFocused) onFocused() },
            textStyle = LocalTextStyle.current.merge(
                TextStyle(
                    color = extras.editorOnBackground,
                    fontSize = 18.sp,
                ),
            ),
            cursorBrush = SolidColor(cursorColor),
            readOnly = true,
            singleLine = true,
            onTextLayout = { textLayout = it },
            decorationBox = { inner ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawWithContent {
                            drawContent()
                            if (isFocused && cursorVisible) {
                                drawCursor(
                                    layout = textLayout,
                                    cursorIndex = line.field.selection.start
                                        .coerceIn(0, line.field.text.length),
                                    color = cursorColor,
                                    fallbackHeightPx = 22.sp.toPx(),
                                )
                            }
                        },
                ) {
                    inner()
                }
            },
        )

        Box(
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .width(1.dp)
                .fillMaxHeight()
                .background(extras.divider),
        )

        Box(
            modifier = Modifier
                .widthIn(min = 80.dp, max = 200.dp)
                .fillMaxHeight(),
            contentAlignment = Alignment.CenterEnd,
        ) {
            ResultLabel(result = line.result, decimalPlaces = decimalPlaces)
        }
    }
}

@Composable
private fun Gutter(isFocused: Boolean, mutedColor: Color) {
    Box(
        modifier = Modifier.width(24.dp),
    ) {
        Text(
            text = "\u203A",
            color = if (isFocused) MaterialTheme.colorScheme.primary
            else mutedColor.copy(alpha = 0.4f),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

/**
 * Draws a thin vertical caret on the current DrawScope. Falls back to a
 * left-edge caret at [fallbackHeightPx] when the [TextLayoutResult] hasn't
 * been captured yet (e.g. on the very first frame after the row appears).
 */
private fun androidx.compose.ui.graphics.drawscope.ContentDrawScope.drawCursor(
    layout: TextLayoutResult?,
    cursorIndex: Int,
    color: Color,
    fallbackHeightPx: Float,
) {
    val widthPx = 2.dp.toPx()
    if (layout == null || layout.layoutInput.text.isEmpty()) {
        drawRect(
            color = color,
            topLeft = Offset(0f, 0f),
            size = Size(widthPx, fallbackHeightPx),
        )
        return
    }
    val rect = layout.getCursorRect(cursorIndex)
    drawRect(
        color = color,
        topLeft = Offset(rect.left, rect.top),
        size = Size(widthPx, rect.height),
    )
}

@Composable
private fun ResultLabel(result: LineResult, decimalPlaces: Int) {
    val extras = MaterialThemeExtras
    when (result) {
        is LineResult.Empty -> Unit
        is LineResult.Ok -> Text(
            text = "= " + CalculatorViewModel.formatNumber(result.value, decimalPlaces),
            color = extras.ok,
            textAlign = TextAlign.End,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        is LineResult.Error -> Text(
            text = result.message,
            color = extras.error,
            textAlign = TextAlign.End,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
