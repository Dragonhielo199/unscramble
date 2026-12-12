/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.example.unscramble.ui.screens

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.unscramble.R
import com.example.unscramble.data.model.Category
import com.example.unscramble.viewmodel.GameViewModel
import com.example.unscramble.ui.theme.UnscrambleTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    gameViewModel: GameViewModel = viewModel(),
    onAbandon: () -> Unit,
    onGameFinished: (String, Int) -> Unit = {_,_ -> },
    hintsEnabled: Boolean = true,
    showCategory: Boolean = true
) {
    val gameUiState by gameViewModel.uiState.collectAsState()
    LaunchedEffect(gameUiState.isGameOver) {
        if (gameUiState.isGameOver) {
            onGameFinished(
                gameUiState.playerName,
                gameUiState.score
            )
        }
    }
    val mediumPadding = dimensionResource(R.dimen.padding_medium)
    val categoryName = when (gameUiState.category) {
        Category.ANIMALES -> stringResource(R.string.animals)
        Category.INFORMATICA -> stringResource(R.string.computer_science)
        Category.DEPORTES -> stringResource(R.string.sports)
    }
    var showAbandonDialog by rememberSaveable() { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {Text(stringResource(R.string.app_name))},
                actions = {
                    TextButton(onClick = {showAbandonDialog = true}) {
                        Text(stringResource(R.string.abandon))
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(mediumPadding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = stringResource(R.string.app_name),
                style = typography.titleLarge,
            )
            Text(
                text = stringResource(R.string.current_player, gameUiState.playerName),
                style = typography.titleMedium
            )
            if (showCategory) {
                Text(
                    text = stringResource(R.string.current_category, categoryName),
                    style = typography.bodyLarge
                )
            }
            GameLayout(
                hiddenWord = gameUiState.hiddenWord,
                wordCount = gameUiState.currentWordCount,
                totalWords = gameUiState.totalWords,
                remainingAttempts = gameUiState.remainingAttempts,
                maxAttempts = gameUiState.maxAttempts,
                usedLetters = gameUiState.usedLetters,
                isWordOver = gameUiState.isWordOver,
                userGuess = gameViewModel.userGuess,
                isGuessWrong = gameUiState.isRepeatedLetter,
                failedAttempts = gameUiState.failedAttempts,
                isWordGuessed = gameUiState.playedWords.lastOrNull()?.guessed == true,
                onKeyboardDone = { gameViewModel.checkUserGuess() },
                onUserGuessChanged = {
                    if (it.length <= 1 && (it.isEmpty() || it[0].isLetter())) {
                        gameViewModel.updateUserGuess(it)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .padding(mediumPadding)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(mediumPadding),
                verticalArrangement = Arrangement.spacedBy(mediumPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !gameUiState.isWordOver && gameViewModel.userGuess.isNotEmpty(),
                    onClick = { gameViewModel.checkUserGuess() }
                ) {
                    Text(
                        text = stringResource(R.string.try_letter),
                        style = typography.bodyLarge
                    )
                }
                if (hintsEnabled) {
                    Button(
                        onClick = { gameViewModel.useHint() },
                        enabled = !gameUiState.isWordOver && !gameUiState.isGameOver && gameUiState.remainingAttempts > 0,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.hint),
                            fontSize = 16.sp
                        )
                    }
                }
                OutlinedButton(
                    onClick = { gameViewModel.skipWord() },
                    enabled = gameUiState.isWordOver && !gameUiState.isGameOver,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.next_word),
                        fontSize = 16.sp
                    )
                }
            }

            GameStatus(score = gameUiState.score, modifier = Modifier.padding(20.dp))
        }
    }

    if (showAbandonDialog) {
        AbandonGameDialog(
            onConfirm = {
                showAbandonDialog = false
                onAbandon()
            },
            onCancel = {
                showAbandonDialog = false
            }
        )
    }
}

@Composable
fun GameStatus(score: Int, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
    ) {
        Text(
            text = stringResource(R.string.score, score),
            style = typography.headlineMedium,
            modifier = Modifier.padding(8.dp)
        )

    }
}

@Composable
fun GameLayout(
    hiddenWord: String,
    wordCount: Int,
    totalWords: Int,
    remainingAttempts: Int,
    maxAttempts: Int,
    usedLetters: Set<Char>,
    isWordOver: Boolean,
    isGuessWrong: Boolean,
    userGuess: String,
    onUserGuessChanged: (String) -> Unit,
    onKeyboardDone: () -> Unit,
    modifier: Modifier = Modifier,
    failedAttempts: Int,
    isWordGuessed: Boolean,
) {
    val mediumPadding = dimensionResource(R.dimen.padding_medium)

    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(mediumPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(mediumPadding)
        ) {
            Text(
                modifier = Modifier
                    .clip(shapes.medium)
                    .background(colorScheme.surfaceTint)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .align(alignment = Alignment.End),
                text = stringResource(R.string.word_progress, wordCount, totalWords),
                style = typography.titleMedium,
                color = colorScheme.onPrimary
            )
            HangmanImage(failedAttempts = failedAttempts, maxAttempts = maxAttempts)
            Text(
                text = hiddenWord,
                style = typography.displayMedium
            )
            Text(
                text = stringResource(R.string.remaining_attempts, remainingAttempts, maxAttempts),
                style = typography.titleMedium
            )
            LinearProgressIndicator(
                progress = {remainingAttempts.toFloat() / maxAttempts},
                modifier = Modifier.fillMaxWidth(),
                drawStopIndicator = {}
            )
            Text(
                text = stringResource(R.string.used_letters, usedLetters.toString()),
                style = typography.bodyLarge
            )
            if (isWordOver) {
                if (isWordGuessed) {
                    Text(
                        text = stringResource(R.string.word_guessed),
                        style = typography.titleMedium
                    )
                } else {
                    Text(
                        text = stringResource(R.string.word_not_guessed),
                        style = typography.titleMedium,
                        color = colorScheme.error
                    )
                }
            }
            OutlinedTextField(
                value = userGuess,
                singleLine = true,
                enabled = !isWordOver,
                shape = shapes.large,
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = colorScheme.surface,
                    unfocusedContainerColor = colorScheme.surface,
                    disabledContainerColor = colorScheme.surface,
                ),
                onValueChange = onUserGuessChanged,
                label = {
                    if (isGuessWrong) {
                        Text(stringResource(R.string.repeated_letter))
                    } else {
                        Text(stringResource(R.string.enter_letter))
                    }
                },
                isError = isGuessWrong,
                keyboardOptions = KeyboardOptions.Default.copy(
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { onKeyboardDone() }
                )
            )
        }
    }
}

@Composable
fun HangmanImage(failedAttempts: Int, maxAttempts: Int) {
    val imageIndex = when (maxAttempts) {
        4 -> listOf(0, 2, 4, 6, 8)[failedAttempts]
        6 -> listOf(0, 1, 2, 3, 4, 6, 8)[failedAttempts]
        else -> failedAttempts
    }
    val imageResource = when (imageIndex) {
        0 -> R.drawable.hangman_0
        1 -> R.drawable.hangman_1
        2 -> R.drawable.hangman_2
        3 -> R.drawable.hangman_3
        4 -> R.drawable.hangman_4
        5 -> R.drawable.hangman_5
        6 -> R.drawable.hangman_6
        7 -> R.drawable.hangman_7
        else -> R.drawable.hangman_8
    }

    Image(
        painter = painterResource(imageResource),
        contentDescription = null,
        modifier = Modifier.size(150.dp)
    )
}

/*
 * Creates and shows an AlertDialog with final score.
 */
@Composable
private fun AbandonGameDialog(
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = {Text(stringResource(R.string.abandon_game))},
        text = {Text(stringResource(R.string.abandon_message))},
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text(stringResource(R.string.cancel))
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.abandon))
            }
        }
    )
}

@Composable
private fun FinalScoreDialog(
    score: Int,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activity = (LocalContext.current as Activity)

    AlertDialog(
        onDismissRequest = {
            // Dismiss the dialog when the user clicks outside the dialog or on the back
            // button. If you want to disable that functionality, simply use an empty
            // onCloseRequest.
        },
        title = { Text(text = stringResource(R.string.congratulations)) },
        text = { Text(text = stringResource(R.string.you_scored, score)) },
        modifier = modifier,
        dismissButton = {
            TextButton(
                onClick = {
                    activity.finish()
                }
            ) {
                Text(text = stringResource(R.string.exit))
            }
        },
        confirmButton = {
            TextButton(onClick = onPlayAgain) {
                Text(text = stringResource(R.string.play_again))
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun GameScreenPreview() {
    UnscrambleTheme {
        GameScreen(onAbandon = {})
    }
}
