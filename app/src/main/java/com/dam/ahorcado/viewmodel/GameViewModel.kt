package com.dam.ahorcado.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.dam.ahorcado.data.POINTS_PER_REMAINING_ATTEMPT
import com.dam.ahorcado.data.SCORE_INCREASE
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.data.model.PlayedWord
import com.dam.ahorcado.data.words.animalWords
import com.dam.ahorcado.data.words.computerWords
import com.dam.ahorcado.data.words.sportWords
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val LAST_HANGMAN_STAGE = 8


class GameViewModel : ViewModel() {

    // Propiedad de respaldo (backing property), igual que en Unscramble:
    // _uiState es privado y mutable: solo lo cambia el ViewModel.
    // uiState es público y de solo lectura: la UI lo lee con collectAsState().
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    // Lo que el jugador escribe en el OutlinedTextField.
    // Va aparte, como userGuess en Unscramble: cambia con cada tecla.
    // private set: la UI lo lee, pero solo puede cambiarlo llamando a updateUserGuess().
    var userGuess by mutableStateOf("")
        private set

    // La palabra que hay que adivinar. No va en el UiState para que la UI no la "vea".
    private var currentWord: String = ""

    // Palabras ya usadas en esta partida, para no repetirlas (como usedWords en Unscramble).
    private var usedWords: MutableSet<String> = mutableSetOf()

    // ---------------------------------------------------------------------------------
    // Funciones que llama la UI (eventos)
    // ---------------------------------------------------------------------------------

    fun startGame(
        playerName: String,
        category: Category,
        difficulty: Difficulty,
        wordsPerGame: Int
    ) {
        usedWords.clear()
        userGuess = ""
        currentWord = pickRandomWord(category)
        _uiState.value = GameUiState(
            playerName = playerName,
            category = category,
            difficulty = difficulty,
            wordsPerGame = wordsPerGame,
            hiddenWord = buildHiddenWord(currentWord, emptyList()),
            maxAttempts = difficulty.attempts,
            remainingAttempts = difficulty.attempts
        )
    }

    fun updateUserGuess(guessedLetter: String) {
        // Solo nos quedamos con la primera letra, en minúscula.
        userGuess = guessedLetter.take(1).lowercase()
        // Al escribir otra letra se quita el error de "letra repetida".
        _uiState.update { it.copy(isLetterRepeated = false) }
    }

    fun checkLetter() {
        val state = _uiState.value
        if (userGuess.isEmpty() || state.isWordFinished) return

        val letter = userGuess[0]
        if (!letter.isLetter()) {          // Ni números ni símbolos
            userGuess = ""
            return
        }
        if (letter in state.usedLetters) { // Letra ya probada: se marca el error (isError)
            _uiState.update { it.copy(isLetterRepeated = true) }
            return
        }

        val newUsedLetters = state.usedLetters + letter
        if (letter in currentWord) {
            // Acierto: se revela la letra en todas sus posiciones
            updateWord(newUsedLetters, state.failures)
        } else {
            // Fallo: se suma un fallo (cambia la imagen del ahorcado)
            updateWord(newUsedLetters, state.failures + 1)
        }
        userGuess = "" // Vaciamos el campo, como en Unscramble
    }

    fun useHint() {
        val state = _uiState.value
        if (state.isWordFinished || state.remainingAttempts <= 1) return

        // Letras de la palabra que aún no se han probado
        val missingLetters = currentWord.filter { it !in state.usedLetters }
        if (missingLetters.isEmpty()) return

        val hintLetter = missingLetters.random()
        updateWord(state.usedLetters + hintLetter, state.failures + 1)
    }

    fun nextWord() {
        val state = _uiState.value
        if (state.currentWordCount >= state.wordsPerGame) {
            _uiState.update { it.copy(isGameOver = true) }
        } else {
            currentWord = pickRandomWord(state.category)
            userGuess = ""
            _uiState.update {
                it.copy(
                    hiddenWord = buildHiddenWord(currentWord, emptyList()),
                    usedLetters = emptyList(),
                    failures = 0,
                    remainingAttempts = it.maxAttempts,
                    hangmanStage = 0,
                    isLetterRepeated = false,
                    isWordFinished = false,
                    isWordGuessed = false,
                    solution = "",
                    currentWordCount = it.currentWordCount.inc()
                )
            }
        }
    }

    fun resetGame() {
        usedWords.clear()
        currentWord = ""
        userGuess = ""
        _uiState.value = GameUiState()
    }

    // ---------------------------------------------------------------------------------
    // Funciones privadas (lógica interna)
    // ---------------------------------------------------------------------------------

    private fun updateWord(newUsedLetters: List<Char>, newFailures: Int) {
        val state = _uiState.value
        val remaining = state.maxAttempts - newFailures
        val wordGuessed = currentWord.all { it in newUsedLetters }
        val wordLost = remaining <= 0

        var newScore = state.score
        var newPlayedWords = state.playedWords
        if (wordGuessed) {
            // Regla 5: SCORE_INCREASE + 5 puntos por cada intento que sobra
            newScore += SCORE_INCREASE + POINTS_PER_REMAINING_ATTEMPT * remaining
            newPlayedWords = newPlayedWords + PlayedWord(currentWord, guessed = true)
        } else if (wordLost) {
            // Si se pierde, no se suma nada
            newPlayedWords = newPlayedWords + PlayedWord(currentWord, guessed = false)
        }

        _uiState.update {
            it.copy(
                hiddenWord = buildHiddenWord(currentWord, newUsedLetters),
                usedLetters = newUsedLetters,
                failures = newFailures,
                remainingAttempts = remaining,
                hangmanStage = calculateHangmanStage(newFailures, it.maxAttempts),
                isLetterRepeated = false,
                isWordFinished = wordGuessed || wordLost,
                isWordGuessed = wordGuessed,
                solution = if (wordGuessed || wordLost) currentWord.uppercase() else "",
                score = newScore,
                playedWords = newPlayedWords
            )
        }
    }

    private fun pickRandomWord(category: Category): String {
        val words = when (category) {
            Category.ANIMALES -> animalWords
            Category.INFORMATICA -> computerWords
            Category.DEPORTES -> sportWords
        }
        val word = words.random()
        return if (usedWords.contains(word)) {
            pickRandomWord(category)     // Ya usada: probamos otra (recursivo, como en Unscramble)
        } else {
            usedWords.add(word)
            word
        }
    }

    private fun buildHiddenWord(word: String, usedLetters: List<Char>): String {
        return word.map { letter ->
            if (letter in usedLetters) letter.uppercaseChar() else '_'
        }.joinToString(" ")
    }

    private fun calculateHangmanStage(failures: Int, maxAttempts: Int): Int {
        return failures * LAST_HANGMAN_STAGE / maxAttempts
    }
}
