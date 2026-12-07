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

import com.example.unscramble.data.MAX_NO_OF_WORDS
import com.example.unscramble.data.model.Category
import com.example.unscramble.data.model.Difficulty
import com.example.unscramble.data.model.WordResult

/**
 * Data class that represents the game UI state
 */
data class GameUiState(

    val currentWordCount: Int = 1,
    val score: Int = 0,
    val isGameOver: Boolean = false,
    val playerName: String = "",
    val category: Category = Category.ANIMALES,
    val difficulty: Difficulty = Difficulty.NORMAL,
    val hiddenWord: String = "",
    val usedLetters: Set<Char> = setOf(),
    val failedAttempts: Int = 0,
    val maxAttempts: Int = difficulty.intentos,
    val remainingAttempts: Int = maxAttempts,
    val totalWords: Int = MAX_NO_OF_WORDS,
    val isRepeatedLetter: Boolean = false,
    val isWordOver: Boolean = false,
    val playedWords: List<WordResult> = listOf(),
    val isGuessedWordWrong: Boolean = false,
    val currentScrambledWord: String = "",
)
