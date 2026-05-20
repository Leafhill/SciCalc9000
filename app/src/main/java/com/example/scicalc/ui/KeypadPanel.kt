package com.example.scicalc.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scicalc.math.AngleMode
import com.example.scicalc.ui.theme.MaterialThemeExtras

/** A single physical action a key can dispatch. */
sealed interface KeyAction {
    /** Insert literal text. A `|` inside [text] marks the cursor target. */
    data class Insert(val text: String) : KeyAction
    data object Backspace : KeyAction
    data object Enter : KeyAction
    data object Clear : KeyAction
    data object Ans : KeyAction
    data object ToggleAngleMode : KeyAction
}

/** Visual emphasis level for a key. */
enum class KeyStyle { Normal, Emphasis, Accent, Muted }

data class Key(
    val label: String,
    val action: KeyAction,
    val style: KeyStyle = KeyStyle.Normal,
    val weight: Float = 1f,
)

data class KeypadPage(
    val title: String,
    val rows: List<List<Key>>,
)

/**
 * Build the default set of keypads. The list order is the swipe order.
 *
 * Pages are intentionally kept hand-tuned (rather than data-driven from a
 * config file) so the layout can be iterated on quickly.
 */
fun defaultKeypads(angleMode: AngleMode): List<KeypadPage> = listOf(
    KeypadPage(
        title = "123",
        rows = listOf(
            listOf(
                Key("C", KeyAction.Clear, KeyStyle.Muted),
                Key("(", KeyAction.Insert("(")),
                Key(")", KeyAction.Insert(")")),
                Key("\u232B", KeyAction.Backspace, KeyStyle.Muted),
            ),
            listOf(
                Key("7", KeyAction.Insert("7")),
                Key("8", KeyAction.Insert("8")),
                Key("9", KeyAction.Insert("9")),
                Key("\u00f7", KeyAction.Insert("/"), KeyStyle.Emphasis),
            ),
            listOf(
                Key("4", KeyAction.Insert("4")),
                Key("5", KeyAction.Insert("5")),
                Key("6", KeyAction.Insert("6")),
                Key("\u00d7", KeyAction.Insert("*"), KeyStyle.Emphasis),
            ),
            listOf(
                Key("1", KeyAction.Insert("1")),
                Key("2", KeyAction.Insert("2")),
                Key("3", KeyAction.Insert("3")),
                Key("\u2212", KeyAction.Insert("-"), KeyStyle.Emphasis),
            ),
            listOf(
                Key("0", KeyAction.Insert("0"), weight = 1f),
                Key(".", KeyAction.Insert(".")),
                Key("Ans", KeyAction.Ans, KeyStyle.Emphasis),
                Key("+", KeyAction.Insert("+"), KeyStyle.Emphasis),
            ),
            listOf(
                Key(if (angleMode == AngleMode.RADIANS) "RAD" else "DEG",
                    KeyAction.ToggleAngleMode, KeyStyle.Muted),
                Key(",", KeyAction.Insert(",")),
                Key("\u23ce", KeyAction.Enter, KeyStyle.Accent, weight = 2f),
            ),
        ),
    ),
    KeypadPage(
        title = "f(x)",
        rows = listOf(
            listOf(
                Key("sin", KeyAction.Insert("sin(|)")),
                Key("cos", KeyAction.Insert("cos(|)")),
                Key("tan", KeyAction.Insert("tan(|)")),
                Key("\u232B", KeyAction.Backspace, KeyStyle.Muted),
            ),
            listOf(
                Key("asin", KeyAction.Insert("asin(|)")),
                Key("acos", KeyAction.Insert("acos(|)")),
                Key("atan", KeyAction.Insert("atan(|)")),
                Key("(", KeyAction.Insert("(")),
            ),
            listOf(
                Key("ln", KeyAction.Insert("ln(|)")),
                Key("log", KeyAction.Insert("log(|)")),
                Key("eˣ", KeyAction.Insert("exp(|)")),
                Key(")", KeyAction.Insert(")")),
            ),
            listOf(
                Key("\u221a", KeyAction.Insert("sqrt(|)")),
                Key("x²", KeyAction.Insert("^2")),
                Key("xʸ", KeyAction.Insert("^")),
                Key("\u00f7", KeyAction.Insert("/"), KeyStyle.Emphasis),
            ),
            listOf(
                Key("\u03c0", KeyAction.Insert("pi")),
                Key("e", KeyAction.Insert("e")),
                Key("\u00d7", KeyAction.Insert("*"), KeyStyle.Emphasis),
                Key("\u2212", KeyAction.Insert("-"), KeyStyle.Emphasis),
            ),
            listOf(
                Key(if (angleMode == AngleMode.RADIANS) "RAD" else "DEG",
                    KeyAction.ToggleAngleMode, KeyStyle.Muted),
                Key("Ans", KeyAction.Ans, KeyStyle.Emphasis),
                Key("\u23ce", KeyAction.Enter, KeyStyle.Accent, weight = 2f),
            ),
        ),
    ),
    KeypadPage(
        title = "more",
        rows = listOf(
            listOf(
                Key("sinh", KeyAction.Insert("sinh(|)")),
                Key("cosh", KeyAction.Insert("cosh(|)")),
                Key("tanh", KeyAction.Insert("tanh(|)")),
                Key("\u232B", KeyAction.Backspace, KeyStyle.Muted),
            ),
            listOf(
                Key("asinh", KeyAction.Insert("asinh(|)")),
                Key("acosh", KeyAction.Insert("acosh(|)")),
                Key("atanh", KeyAction.Insert("atanh(|)")),
                Key("abs", KeyAction.Insert("abs(|)")),
            ),
            listOf(
                Key("log2", KeyAction.Insert("log2(|)")),
                Key("log10", KeyAction.Insert("log10(|)")),
                Key("cbrt", KeyAction.Insert("cbrt(|)")),
                Key("mod", KeyAction.Insert("%"), KeyStyle.Emphasis),
            ),
            listOf(
                Key("floor", KeyAction.Insert("floor(|)")),
                Key("ceil", KeyAction.Insert("ceil(|)")),
                Key("round", KeyAction.Insert("round(|)")),
                Key("atan2", KeyAction.Insert("atan2(|,)")),
            ),
            listOf(
                Key("min", KeyAction.Insert("min(|,)")),
                Key("max", KeyAction.Insert("max(|,)")),
                Key("pow", KeyAction.Insert("pow(|,)")),
                Key("tau", KeyAction.Insert("tau")),
            ),
            listOf(
                Key(if (angleMode == AngleMode.RADIANS) "RAD" else "DEG",
                    KeyAction.ToggleAngleMode, KeyStyle.Muted),
                Key("Ans", KeyAction.Ans, KeyStyle.Emphasis),
                Key("\u23ce", KeyAction.Enter, KeyStyle.Accent, weight = 2f),
            ),
        ),
    ),
)

@Composable
fun KeypadPanel(
    angleMode: AngleMode,
    onAction: (KeyAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pages = remember(angleMode) { defaultKeypads(angleMode) }
    val pagerState = rememberPagerState(pageCount = { pages.size })

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.background,
        tonalElevation = 0.dp,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            PageIndicator(
                count = pages.size,
                selected = pagerState.currentPage,
                titles = pages.map { it.title },
            )
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                pageSpacing = 0.dp,
            ) { pageIndex ->
                KeypadGrid(page = pages[pageIndex], onAction = onAction)
            }
        }
    }
}

@Composable
private fun PageIndicator(
    count: Int,
    selected: Int,
    titles: List<String>,
) {
    val extras = MaterialThemeExtras
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(count) { i ->
            val active = i == selected
            Surface(
                color = if (active) extras.keypadKeyAccent else extras.keypadKey,
                shape = RoundedCornerShape(50),
                modifier = Modifier.heightIn(min = 24.dp),
            ) {
                Text(
                    text = titles[i],
                    color = if (active) extras.keypadKeyAccentText else extras.muted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun KeypadGrid(page: KeypadPage, onAction: (KeyAction) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        page.rows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                row.forEach { key ->
                    KeyButton(
                        key = key,
                        onAction = onAction,
                        modifier = Modifier
                            .weight(key.weight)
                            .fillMaxSize(),
                    )
                }
            }
        }
        Spacer(Modifier.size(2.dp))
    }
}

@Composable
private fun KeyButton(
    key: Key,
    onAction: (KeyAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = MaterialThemeExtras
    val onSurface = MaterialTheme.colorScheme.onSurface
    val bg = when (key.style) {
        KeyStyle.Normal -> extras.keypadKey
        KeyStyle.Emphasis -> extras.keypadKeyEmphasis
        KeyStyle.Accent -> extras.keypadKeyAccent
        KeyStyle.Muted -> extras.keypadKey.copy(alpha = 0.55f)
    }
    val fg = when (key.style) {
        KeyStyle.Accent -> extras.keypadKeyAccentText
        KeyStyle.Muted -> extras.muted
        else -> onSurface
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(14.dp),
        onClick = { onAction(key.action) },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = key.label,
                color = fg,
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.SansSerif,
                fontSize = 18.sp,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}
