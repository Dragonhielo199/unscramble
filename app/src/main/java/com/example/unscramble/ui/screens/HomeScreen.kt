package com.example.unscramble.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.unscramble.R
import com.example.unscramble.data.model.Category
import com.example.unscramble.data.model.Difficulty
import com.example.unscramble.ui.theme.UnscrambleTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onPlayClick: (String, Category, Difficulty) -> Unit, onSettingsClick: () -> Unit = {})  {
    var playerName by rememberSaveable { mutableStateOf("") }
    var isNameError by rememberSaveable { mutableStateOf(false) }
    var selectedCategory by rememberSaveable { mutableStateOf(Category.ANIMALES)}
    var selectedDifficulty by rememberSaveable { mutableStateOf(Difficulty.NORMAL)}
    var expanded by remember { mutableStateOf(false) }

    val mediumPadding = dimensionResource(R.dimen.padding_medium)
    val categories = listOf(
        Category.ANIMALES,
        Category.INFORMATICA,
        Category.DEPORTES
    )
    val difficulties = listOf(
        Difficulty.FACIL,
        Difficulty.NORMAL,
        Difficulty.DIFICIL
    )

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
                    onPlayClick(playerName.trim(), selectedCategory, selectedDifficulty)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.play))
        }
        Text(
            text = stringResource(R.string.select_category),
            style = MaterialTheme.typography.titleMedium
        )
        categories.forEach { category ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category}
                )
                Text(
                    text = when (category) {
                        Category.ANIMALES -> stringResource(R.string.animals)
                        Category.INFORMATICA -> stringResource(R.string.computer_science)
                        Category.DEPORTES -> stringResource(R.string.sports)
                    }
                )
            }
        }
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = {expanded = !expanded}
        ) {
            OutlinedTextField(
                value = when (selectedDifficulty) {
                    Difficulty.FACIL -> stringResource(R.string.easy)
                    Difficulty.NORMAL -> stringResource(R.string.normal)
                    Difficulty.DIFICIL -> stringResource(R.string.hard)
                },
                onValueChange ={},
                readOnly = true,
                label = {Text(stringResource(R.string.select_difficulty))},
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = {expanded = false}
            ) {
                difficulties.forEach { difficulty ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = when (difficulty) {
                                    Difficulty.FACIL -> stringResource(R.string.easy)
                                    Difficulty.NORMAL -> stringResource(R.string.normal)
                                    Difficulty.DIFICIL -> stringResource(R.string.hard)
                                }
                            )
                        },
                        onClick = {
                            selectedDifficulty = difficulty
                            expanded = false
                        }
                    )
                }
            }
        }
        OutlinedButton(
            onClick = onSettingsClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.settings))
        }
    }
}

@Preview
@Composable
fun HomeScreenPreview() {
    UnscrambleTheme {
        HomeScreen(onPlayClick = { playerName, category, difficulty -> })
    }
}