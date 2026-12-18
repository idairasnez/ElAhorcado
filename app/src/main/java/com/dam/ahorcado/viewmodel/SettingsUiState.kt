package com.dam.ahorcado.viewmodel

import com.dam.ahorcado.data.DEFAULT_DARK_THEME
import com.dam.ahorcado.data.DEFAULT_HINTS_ENABLED
import com.dam.ahorcado.data.DEFAULT_SHOW_CATEGORY
import com.dam.ahorcado.data.DEFAULT_WORDS_PER_GAME

data class SettingsUiState(
    val darkTheme: Boolean = DEFAULT_DARK_THEME,          // Switch: tema oscuro
    val wordsPerGame: Int = DEFAULT_WORDS_PER_GAME,       // RadioButton: 5 o 10 palabras
    val hintsEnabled: Boolean = DEFAULT_HINTS_ENABLED,    // Switch: usar pistas
    val showCategory: Boolean = DEFAULT_SHOW_CATEGORY     // Checkbox: mostrar la categoría en la partida
)
