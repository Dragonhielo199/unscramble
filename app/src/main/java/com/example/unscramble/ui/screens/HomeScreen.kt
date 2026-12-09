package com.example.unscramble.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.unscramble.R
import com.example.unscramble.ui.theme.UnscrambleTheme

@Composable
fun HomeScreen(onPlayClick: (String) -> Unit) {
    var playerName by rememberSaveable { mutableStateOf("") }
    var isNameError by rememberSaveable { mutableStateOf(false) }

    val mediumPadding = dimensionResource(R.dimen.padding_medium)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(mediumPadding),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineLarge
        )

        OutlinedTextField(
            value = playerName,
            onValueChange = {
                playerName = it
                isNameError = false
            },
            label = {Text(stringResource(R.string.player_name))},
            isError = isNameError,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        if (isNameError) {
            Text(
                text = stringResource(R.string.empty_player_name),
                color = MaterialTheme.colorScheme.error
            )
        }
        Button(
            onClick = {
                if (playerName.isBlank()) {
                    isNameError = true
                } else {
                    onPlayClick(playerName.trim())
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.play))
        }
    }
}

@Preview
@Composable
fun HomeScreenPreview() {
    UnscrambleTheme {
        HomeScreen(onPlayClick = {})
    }
}