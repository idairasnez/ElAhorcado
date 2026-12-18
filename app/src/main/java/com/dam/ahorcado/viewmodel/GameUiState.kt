package com.dam.ahorcado.viewmodel

import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.data.model.PlayedWord

data class GameUiState(
    // Datos de la partida
    val playerName: String = "",
    val category: Category = Category.ANIMALES,
    val difficulty: Difficulty = Difficulty.NORMAL,
    val wordsPerGame: Int = 5,

    // Palabra actual
    val hiddenWord: String = "",              // Ejemplo: "P _ R R _". La calcula el ViewModel (requisito RA1.a)
    val usedLetters: List<Char> = emptyList(), // Letras que ya se han probado
    val failures: Int = 0,                    // Fallos en la palabra actual
    val maxAttempts: Int = Difficulty.NORMAL.attempts,
    val remainingAttempts: Int = Difficulty.NORMAL.attempts,
    val hangmanStage: Int = 0,                // Qué imagen del ahorcado se ve (de 0 a 8)
    val isLetterRepeated: Boolean = false,    // Para el isError del OutlinedTextField
    val isWordFinished: Boolean = false,      // La palabra actual se ha acertado o perdido
    val isWordGuessed: Boolean = false,       // true si se ha acertado
    val solution: String = "",               // Solo se rellena al terminar la palabra, para mostrarla

    // Progreso de la partida
    val score: Int = 0,
    val currentWordCount: Int = 1,            // Igual que en Unscramble: número de palabra (1, 2, 3...)
    val playedWords: List<PlayedWord> = emptyList(), // Resumen para Resultado
    val isGameOver: Boolean = false
)
