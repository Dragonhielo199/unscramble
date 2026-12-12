package com.example.unscramble.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SettingsViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun setDarkTheme(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(darkTheme = enabled)
        }
    }

    fun setTotalWords(totalWords: Int) {
        if (totalWords == 5 || totalWords == 10) {
            _uiState.update { state ->
                state.copy(totalWords = totalWords)
            }
        }
    }

    fun setHintsEnabled(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(hintsEnabled = enabled)
        }
    }

    fun setShowCategory(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(showCategory = enabled)
        }
    }
}