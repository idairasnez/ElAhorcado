 package com.dam.ahorcado.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dam.ahorcado.R
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.ui.theme.ElAhorcadoTheme
import com.dam.ahorcado.viewmodel.GameUiState
import com.dam.ahorcado.viewmodel.GameViewModel


@Composable
fun GameScreen(
    playerName: String,
    category: Category,
    difficulty: Difficulty,
    showCategory: Boolean,
    hintsEnabled: Boolean,
    onGameOver: (Int) -> Unit,
    modifier: Modifier = Modifier,
    gameViewModel: GameViewModel = viewModel()
) {
    // Cada vez que el ViewModel emite un estado nuevo, esta pantalla se recompone (Tema 6).
    val gameUiState by gameViewModel.uiState.collectAsState()

    GameLayout(
        playerName = playerName,
        category = category,
        difficulty = difficulty,
        showCategory = showCategory,
        hintsEnabled = hintsEnabled,
        gameUiState = gameUiState,
        userGuess = gameViewModel.userGuess,
        onUserGuessChanged = { gameViewModel.updateUserGuess(it) },
        onCheckLetter = { gameViewModel.checkLetter() },
        onHint = { gameViewModel.useHint() },
        onNextWord = {
            gameViewModel.nextWord()
            // Si era la última palabra, el ViewModel pone isGameOver = true y navegamos a Resultado.
            if (gameViewModel.uiState.value.isGameOver) {
                onGameOver(gameViewModel.uiState.value.score)
            }
        },
        modifier = modifier
    )
}


@Composable
fun GameLayout(
    playerName: String,
    category: Category,
    difficulty: Difficulty,
    showCategory: Boolean,
    hintsEnabled: Boolean,
    gameUiState: GameUiState,
    userGuess: String,
    onUserGuessChanged: (String) -> Unit,
    onCheckLetter: () -> Unit,
    onHint: () -> Unit,
    onNextWord: () -> Unit,
    modifier: Modifier = Modifier
) {
    // verticalScroll (Tema 4, Tip Time): en horizontal la pantalla no cabe y así se puede desplazar.
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GameHeader(
            playerName = playerName,
            categoryName = stringResource(category.title),
            difficultyName = stringResource(difficulty.title),
            showCategory = showCategory,
            wordCount = gameUiState.currentWordCount,
            wordsPerGame = gameUiState.wordsPerGame,
            score = gameUiState.score
        )

        // Card (Tema 5): agrupa el dibujo, los intentos y la palabra.
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HangmanImage(stage = gameUiState.hangmanStage, failures = gameUiState.failures)
                AttemptsIndicator(
                    remainingAttempts = gameUiState.remainingAttempts,
                    maxAttempts = gameUiState.maxAttempts
                )
                HiddenWord(hiddenWord = gameUiState.hiddenWord)
            }
        }

        if (!gameUiState.isWordFinished) {
            // La palabra sigue en juego: campo para probar letras, letras usadas y pista.
            LetterInput(
                userGuess = userGuess,
                isLetterRepeated = gameUiState.isLetterRepeated,
                onUserGuessChanged = onUserGuessChanged,
                onCheckLetter = onCheckLetter
            )
            UsedLetters(usedLetters = gameUiState.usedLetters)
            if (hintsEnabled) {
                HintButton(
                    enabled = gameUiState.remainingAttempts > 1,
                    onHint = onHint
                )
            }
        } else {
            // La palabra ha terminado (acertada o perdida).
            WordFinished(
                isWordGuessed = gameUiState.isWordGuessed,
                solution = gameUiState.solution,
                isLastWord = gameUiState.currentWordCount >= gameUiState.wordsPerGame,
                onNextWord = onNextWord
            )
        }
    }
}

@Composable
fun GameHeader(
    playerName: String,
    categoryName: String,
    difficultyName: String,
    showCategory: Boolean,
    wordCount: Int,
    wordsPerGame: Int,
    score: Int,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.player_label, playerName),
            style = MaterialTheme.typography.titleMedium
        )
        if (showCategory) {
            Text(text = stringResource(R.string.category_label, categoryName))
        }
        Text(text = stringResource(R.string.difficulty_label, difficultyName))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Igual que el contador de palabras de Unscramble: stringResource con argumentos.
            Text(text = stringResource(R.string.word_count, wordCount, wordsPerGame))
            Text(text = stringResource(R.string.score, score))
        }
    }
}

@Composable
fun HangmanImage(stage: Int, failures: Int, modifier: Modifier = Modifier) {
    val imageResource = when (stage) {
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
        contentDescription = stringResource(R.string.hangman_description, failures),
        modifier = modifier.size(180.dp)
    )
}


@Composable
fun AttemptsIndicator(remainingAttempts: Int, maxAttempts: Int, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(text = stringResource(R.string.attempts_left, remainingAttempts, maxAttempts))
        LinearProgressIndicator(
            progress = { remainingAttempts.toFloat() / maxAttempts },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun HiddenWord(hiddenWord: String, modifier: Modifier = Modifier) {
    Text(
        text = hiddenWord,
        style = MaterialTheme.typography.displaySmall, // definido en ui/theme/Type.kt
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}

@Composable
fun LetterInput(
    userGuess: String,
    isLetterRepeated: Boolean,
    onUserGuessChanged: (String) -> Unit,
    onCheckLetter: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = userGuess,
            singleLine = true,
            onValueChange = onUserGuessChanged,
            label = {
                if (isLetterRepeated) {
                    Text(stringResource(R.string.letter_repeated))
                } else {
                    Text(stringResource(R.string.enter_letter))
                }
            },
            isError = isLetterRepeated,
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onCheckLetter() }),
            modifier = Modifier.weight(1f)
        )
        Button(onClick = onCheckLetter) {
            Text(stringResource(R.string.try_letter))
        }
    }
}
 @Composable
fun UsedLetters(usedLetters: List<Char>, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(
            R.string.used_letters,
            usedLetters.joinToString(", ").uppercase()
        ),
        modifier = modifier.fillMaxWidth()
    )
}
 @Composable
fun HintButton(enabled: Boolean, onHint: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onHint,
        enabled = enabled,
        modifier = modifier.fillMaxWidth()
    ) {
        Text(stringResource(R.string.hint_button))
    }
}
 @Composable
fun WordFinished(
    isWordGuessed: Boolean,
    solution: String,
    isLastWord: Boolean,
    onNextWord: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isWordGuessed) {
            Text(
                text = stringResource(R.string.word_guessed),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        } else {
            Text(
                text = stringResource(R.string.word_lost, solution),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
        }
        Button(onClick = onNextWord, modifier = Modifier.fillMaxWidth()) {
            if (isLastWord) {
                Text(stringResource(R.string.see_result))
            } else {
                Text(stringResource(R.string.next_word))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GameScreenPreview() {
    ElAhorcadoTheme {
        GameLayout(
            playerName = "Idaira",
            category = Category.ANIMALES,
            difficulty = Difficulty.NORMAL,
            showCategory = true,
            hintsEnabled = true,
            gameUiState = GameUiState(
                hiddenWord = "P _ R R _",
                usedLetters = listOf('p', 'r', 'x', 'z'),
                failures = 2,
                remainingAttempts = 4,
                maxAttempts = 6,
                hangmanStage = 2,
                score = 40,
                currentWordCount = 2
            ),
            userGuess = "",
            onUserGuessChanged = {},
            onCheckLetter = {},
            onHint = {},
            onNextWord = {}
        )
    }
}
