package com.dam.ahorcado.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SettingsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun setDarkTheme(enabled: Boolean) {
        _uiState.update { it.copy(darkTheme = enabled) }
    }

    fun setWordsPerGame(words: Int) {
        _uiState.update { it.copy(wordsPerGame = words) }
    }

    fun setHintsEnabled(enabled: Boolean) {
        _uiState.update { it.copy(hintsEnabled = enabled) }
    }

    fun setShowCategory(show: Boolean) {
        _uiState.update { it.copy(showCategory = show) }
    }
}
