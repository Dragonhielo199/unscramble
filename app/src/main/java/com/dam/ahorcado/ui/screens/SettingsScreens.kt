package com.dam.ahorcado.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.dam.ahorcado.R
import com.dam.ahorcado.ui.theme.UnscrambleTheme
import com.dam.ahorcado.viewmodel.SettingsUiState
import com.dam.ahorcado.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(settingsViewModel: SettingsViewModel) {
    val settingsUiState by settingsViewModel.uiState.collectAsState()

    SettingsScreenContent(
        settingsUiState = settingsUiState,
        onDarkThemeChanged = { settingsViewModel.setDarkTheme(it) },
        onTotalWordsChanged = { settingsViewModel.setTotalWords(it) },
        onHintsEnabledChanged = { settingsViewModel.setHintsEnabled(it) },
        onShowCategoryChanged = { settingsViewModel.setShowCategory(it) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreenContent(
    settingsUiState: SettingsUiState,
    onDarkThemeChanged: (Boolean) -> Unit,
    onTotalWordsChanged: (Int) -> Unit,
    onHintsEnabledChanged: (Boolean) -> Unit,
    onShowCategoryChanged: (Boolean) -> Unit
) {
    val mediumPadding = dimensionResource(R.dimen.padding_medium)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.settings))
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(mediumPadding),
            verticalArrangement = Arrangement.spacedBy(mediumPadding)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.dark_theme))

                Switch(
                    checked = settingsUiState.darkTheme,
                    onCheckedChange = onDarkThemeChanged
                )
            }
            Text(
                text = stringResource(R.string.words_per_game),
                style = MaterialTheme.typography.titleMedium
            )
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = settingsUiState.totalWords == 5,
                    onClick = { onTotalWordsChanged(5) }
                )
                Text("5")
                RadioButton(
                    selected = settingsUiState.totalWords == 10,
                    onClick = { onTotalWordsChanged(10) }
                )
                Text("10")
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.enable_hints))
                Switch(
                    checked = settingsUiState.hintsEnabled,
                    onCheckedChange = onHintsEnabledChanged
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.show_category))
                Checkbox(
                    checked = settingsUiState.showCategory,
                    onCheckedChange = onShowCategoryChanged
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    UnscrambleTheme(darkTheme = true) {
        SettingsScreenContent(
            settingsUiState = SettingsUiState(darkTheme = true),
            onDarkThemeChanged = {},
            onTotalWordsChanged = {},
            onHintsEnabledChanged = {},
            onShowCategoryChanged = {}
        )
    }
}