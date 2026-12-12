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

package com.example.unscramble.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.unscramble.data.BONUS_PER_REMAINING_ATTEMPT
import com.example.unscramble.data.SCORE_INCREASE
import com.example.unscramble.data.model.Category
import com.example.unscramble.data.model.Difficulty
import com.example.unscramble.data.model.WordResult
import com.example.unscramble.data.words.animalWords
import com.example.unscramble.data.words.computerWords
import com.example.unscramble.data.words.sportWords
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * ViewModel containing the app data and methods to process the data
 */
class GameViewModel : ViewModel() {

    // Game UI state
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    var userGuess by mutableStateOf("")
        private set

    // Set of words used in the game
    private var usedWords: MutableSet<String> = mutableSetOf()
    private lateinit var currentWord: String

    init {
        resetGame()
    }

    /*
     * Re-initializes the game data to restart the game.
     */
    fun resetGame(
        playerName: String = _uiState.value.playerName,
        category: Category = _uiState.value.category,
        difficulty: Difficulty = _uiState.value.difficulty,
        totalWords: Int = _uiState.value.totalWords
    ) {
        usedWords.clear()

        pickRandomWord(category)

        _uiState.value = GameUiState(
            playerName = playerName,
            category = category,
            difficulty = difficulty,
            totalWords = totalWords,
            hiddenWord = hideWord(currentWord, setOf())
        )

        updateUserGuess("")
    }

    /*
     * Update the user's guess
     */
    fun updateUserGuess(guessedWord: String) {
        userGuess = guessedWord
    }

    /*
     * Checks if the user's guess is correct.
     * Increases the score accordingly.
     */
    fun checkUserGuess() {
        val currentState = _uiState.value

        if (currentState.isWordOver || currentState.isGameOver) {
            return
        }
        if (userGuess.length != 1 || !userGuess[0].isLetter()) {
            return
        }

        val letter = userGuess.lowercase()[0]

        if (currentState.usedLetters.contains(letter)) {
            _uiState.update { state ->
                state.copy(
                    isRepeatedLetter = true,
                    isGuessedWordWrong = true
                )
            }
        } else {

            val updatedLetters = currentState.usedLetters + letter

            var failedAttempts = currentState.failedAttempts
            var remainingAttempts = currentState.remainingAttempts

            if (!currentWord.lowercase().contains(letter)) {
                failedAttempts++
                remainingAttempts--
            }

            var hiddenWord = hideWord(
                currentWord.lowercase(),
                updatedLetters
            )

            var isWordOver = false

            if (!hiddenWord.contains('_')) {
                isWordOver = true
            } else if (remainingAttempts == 0) {
                isWordOver = true
                hiddenWord = currentWord
            }

            _uiState.update { state ->
                state.copy(
                    usedLetters = updatedLetters,
                    failedAttempts = failedAttempts,
                    remainingAttempts = remainingAttempts,
                    hiddenWord = hiddenWord,
                    isRepeatedLetter = false,
                    isGuessedWordWrong = false,
                    isWordOver = isWordOver
                )
            }

            if (isWordOver) {
                finishWord(remainingAttempts > 0)
            }
        }

        updateUserGuess("")
    }

    fun useHint() {
        val currentState = _uiState.value

        if (currentState.isWordOver || currentState.isGameOver || currentState.remainingAttempts <= 0) { return }

        val availableLetters = mutableSetOf<Char>()

        for (letter in currentWord.lowercase()) {
            if (!currentState.usedLetters.contains(letter)) { availableLetters.add(letter) }
        }

        if (availableLetters.isEmpty()) { return }

        val letter = availableLetters.random()
        val updatedLetters = currentState.usedLetters + letter
        val remainingAttempts = currentState.remainingAttempts - 1
        val failedAttempts = currentState.failedAttempts + 1

        var hiddenWord = hideWord(currentWord.lowercase(), updatedLetters)

        val guessed = !hiddenWord.contains('_')
        val isWordOver = guessed || remainingAttempts == 0

        if (!guessed && remainingAttempts == 0) { hiddenWord = currentWord }

        _uiState.update { state ->
            state.copy(
                usedLetters = updatedLetters,
                remainingAttempts = remainingAttempts,
                failedAttempts = failedAttempts,
                hiddenWord = hiddenWord,
                isWordOver = isWordOver,
                isRepeatedLetter = false,
                isGuessedWordWrong = false
            )
        }

        if (isWordOver) {finishWord(guessed && remainingAttempts > 0) }

        updateUserGuess("")
    }

    /*
     * Skip to next word
     */
    fun skipWord() {
        if (_uiState.value.isWordOver && !_uiState.value.isGameOver) {
            updateGameState()
            updateUserGuess("")
        }
    }

    /*
     * Picks a new currentWord and currentScrambledWord and updates UiState according to
     * current game state.
     */
    private fun updateGameState() {
        val currentState = _uiState.value

        if (currentState.currentWordCount >= currentState.totalWords) {
            _uiState.update { state ->
                state.copy(
                    isGameOver = true
                )
            }
        } else {
            val category = currentState.category
            pickRandomWord(category)

            _uiState.update { state ->
                state.copy(
                    hiddenWord = hideWord(currentWord, setOf()),
                    currentWordCount = state.currentWordCount.inc(),
                    usedLetters = setOf(),
                    failedAttempts = 0,
                    remainingAttempts = state.maxAttempts,
                    isRepeatedLetter = false,
                    isGuessedWordWrong = false,
                    isWordOver = false
                )
            }
        }
    }

    private fun pickRandomWord(category: Category) {
        // Continue picking up a new random word until you get one that hasn't been used before
        val words: Set<String>

        if (category == Category.ANIMALES) {
            words = animalWords
        } else if (category == Category.INFORMATICA) {
            words = computerWords
        } else {
            words = sportWords
        }

        currentWord = words.random()

        while (usedWords.contains(currentWord)) {
            currentWord = words.random()
        }

        usedWords.add(currentWord)
    }

    private fun hideWord(word: String, usedLetters: Set<Char>): String {
        var hiddenWord = ""

        for (letter in word) {
            if (usedLetters.contains(letter)) {
                hiddenWord += letter + " "
            } else {
                hiddenWord += "_ "
            }
        }

        return hiddenWord.trim()
    }

    private fun finishWord(guessed: Boolean) {
        val currentState = _uiState.value
        var updatedScore = currentState.score

        if (guessed) {
            updatedScore += SCORE_INCREASE + (currentState.remainingAttempts * BONUS_PER_REMAINING_ATTEMPT)
        }

        val wordResult = WordResult(currentWord, guessed)

        _uiState.update { state ->
            state.copy(
                score = updatedScore,
                playedWords = state.playedWords + wordResult
            )
        }
    }
}