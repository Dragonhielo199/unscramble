package com.example.unscramble.ui.screens

import android.content.Intent
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.unscramble.viewmodel.GameViewModel
import com.example.unscramble.R
import com.example.unscramble.data.model.WordResult
import com.example.unscramble.ui.theme.UnscrambleTheme

@Composable
fun ResultScreen(
    gameViewModel: GameViewModel,
    playerName: String,
    score: Int,
    onPlayAgain: () -> Unit
) {
    val gameUiState by gameViewModel.uiState.collectAsState()

    ResultScreenContent(
        playerName = playerName,
        score = score,
        playedWords = gameUiState.playedWords,
        onPlayAgain = onPlayAgain
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreenContent(
    playerName: String,
    score: Int,
    playedWords: List<WordResult>,
    onPlayAgain: () -> Unit
) {
    val mediumPadding = dimensionResource(R.dimen.padding_medium)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.result))
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(mediumPadding),
            verticalArrangement = Arrangement.spacedBy(mediumPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ResultSummary(
                playerName = playerName,
                score = score,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = stringResource(R.string.played_words),
                style = MaterialTheme.typography.titleLarge
            )
            WordHistory(
                playedWords = playedWords,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
            ShareScoreButton(
                playerName = playerName,
                score = score,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedButton(
                onClick = onPlayAgain,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.play_again))
            }
        }
    }
}

@Composable
fun ResultSummary(
    playerName: String,
    score: Int,
    modifier: Modifier = Modifier
) {
    val mediumPadding = dimensionResource(R.dimen.padding_medium)

    Card(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(mediumPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(mediumPadding)
        ) {
            Text(
                text = stringResource(R.string.congratulations),
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = stringResource(R.string.current_player, playerName),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = stringResource(R.string.score, score),
                style = MaterialTheme.typography.headlineMedium
            )
        }
    }
}

@Composable
fun WordResultItem(
    wordResult: WordResult,
    modifier: Modifier = Modifier
) {
    val mediumPadding = dimensionResource(R.dimen.padding_medium)

    Card(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(mediumPadding),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = wordResult.word,
                style = MaterialTheme.typography.titleMedium
            )

            if (wordResult.guessed) {
                Text(
                    text = stringResource(R.string.guessed),
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Text(
                    text = stringResource(R.string.not_guessed),
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun WordHistory(
    playedWords: List<WordResult>,
    modifier: Modifier = Modifier
) {
    val mediumPadding = dimensionResource(R.dimen.padding_medium)

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(mediumPadding)
    ) {
        items(playedWords) { wordResult ->
            WordResultItem(
                wordResult = wordResult,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun ShareScoreButton(
    playerName: String,
    score: Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val message = stringResource(R.string.share_message, playerName, score)

    Button(
        onClick = {
            val intent = Intent(Intent.ACTION_SEND)
            intent.type = "text/plain"
            intent.putExtra(Intent.EXTRA_TEXT, message)

            context.startActivity(
                Intent.createChooser(intent, null)
            )
        },
        modifier = modifier
    ) {
        Text(stringResource(R.string.share_score))
    }
}

@Preview(showBackground = true)
@Composable
fun ResultScreenPreview() {
    UnscrambleTheme {
        ResultScreenContent(
            playerName = "Jochi",
            score = 150,
            playedWords = listOf(
                WordResult("Elefante", true),
                WordResult("Tigre", true),
                WordResult("Jirafa", false),
                WordResult("Delfin", true),
                WordResult("Cocodrilo", false)
            ),
            onPlayAgain = {}
        )
    }
}