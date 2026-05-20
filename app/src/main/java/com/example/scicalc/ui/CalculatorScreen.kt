package com.example.scicalc.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.scicalc.math.AngleMode
import com.example.scicalc.ui.theme.ThemeMode
import com.example.scicalc.viewmodel.CalculatorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    viewModel: CalculatorViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()
    var showSettings by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SciCalc") },
                actions = {
                    IconButton(onClick = { showSettings = true }) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Settings",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.onBackground,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { inner ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                EditorPanel(
                    lines = state.lines,
                    focusedLineId = state.focusedLineId,
                    decimalPlaces = state.decimalPlaces,
                    onFieldChange = viewModel::onLineChanged,
                    onLineFocused = viewModel::onLineFocused,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
                KeypadPanel(
                    angleMode = state.angleMode,
                    onAction = { action -> handleAction(action, viewModel) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
            }
        }
    }

    if (showSettings) {
        SettingsDialog(
            themeMode = themeMode,
            onThemeModeChange = onThemeModeChange,
            decimalPlaces = state.decimalPlaces,
            onDecimalPlacesChange = viewModel::setDecimalPlaces,
            onDismiss = { showSettings = false },
        )
    }
}

private fun handleAction(action: KeyAction, vm: CalculatorViewModel) {
    when (action) {
        is KeyAction.Insert -> vm.insertText(action.text)
        KeyAction.Backspace -> vm.backspace()
        KeyAction.Enter -> vm.newLine()
        KeyAction.Clear -> vm.clearAll()
        KeyAction.Ans -> vm.insertLastResult()
        KeyAction.ToggleAngleMode -> vm.setAngleMode(
            if (vm.state.value.angleMode == AngleMode.RADIANS) AngleMode.DEGREES
            else AngleMode.RADIANS,
        )
    }
}
