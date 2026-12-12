package com.example.unscramble.viewmodel

import com.example.unscramble.data.MAX_NO_OF_WORDS

data class SettingsUiState(
    val darkTheme: Boolean = false,
    val totalWords: Int = MAX_NO_OF_WORDS,
    val hintsEnabled: Boolean = true,
    val showCategory: Boolean = true
)