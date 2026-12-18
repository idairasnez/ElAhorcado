package com.dam.ahorcado.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dam.ahorcado.R
import com.dam.ahorcado.data.model.PlayedWord
import com.dam.ahorcado.ui.theme.ElAhorcadoTheme
import com.dam.ahorcado.viewmodel.GameViewModel

@Composable
fun ResultScreen(
    playerName: String,
    score: Int,
    gameViewModel: GameViewModel,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gameUiState by gameViewModel.uiState.collectAsState()
    // LocalContext.current: el Context que necesita startActivity (como en Cupcake, Tema 6).
    val context = LocalContext.current
    val subject = stringResource(R.string.share_subject)
    val shareText = stringResource(R.string.share_text, playerName, score)

    ResultLayout(
        playerName = playerName,
        score = score,
        playedWords = gameUiState.playedWords,
        onShare = { shareResult(context, subject, shareText) },
        onPlayAgain = onPlayAgain,
        modifier = modifier
    )
}

@Composable
fun ResultLayout(
    playerName: String,
    score: Int,
    playedWords: List<PlayedWord>,
    onShare: () -> Unit,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.final_score, playerName, score),
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = stringResource(R.string.played_words),
            style = MaterialTheme.typography.titleMedium
        )
        // LazyColumn (Tema 5, Affirmations): lista que solo dibuja los elementos visibles.
        // weight(1f): ocupa el espacio que sobra y deja sitio a los botones de abajo.
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(playedWords) { playedWord ->
                PlayedWordCard(playedWord = playedWord)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onShare, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.share))
            }
            Button(onClick = onPlayAgain, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.play_again))
            }
        }
    }
}

@Composable
fun PlayedWordCard(playedWord: PlayedWord, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = playedWord.word.uppercase(),
                style = MaterialTheme.typography.titleMedium
            )
            if (playedWord.guessed) {
                Text(
                    text = stringResource(R.string.word_status_guessed),
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Text(
                    text = stringResource(R.string.word_status_lost),
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

private fun shareResult(context: Context, subject: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(
        Intent.createChooser(intent, context.getString(R.string.share_chooser))
    )
}

private val previewWords = listOf(
    PlayedWord("perro", guessed = true),
    PlayedWord("jirafa", guessed = false),
    PlayedWord("gato", guessed = true)
)

@Preview(showBackground = true)
@Composable
fun ResultScreenPreview() {
    ElAhorcadoTheme {
        ResultLayout(playerName = "Idaira", score = 95, playedWords = previewWords, onShare = {}, onPlayAgain = {})
    }
}

@Preview(showBackground = true)
@Composable
fun ResultScreenDarkPreview() {
    ElAhorcadoTheme(darkTheme = true) {
        ResultLayout(playerName = "Idaira", score = 95, playedWords = previewWords, onShare = {}, onPlayAgain = {})
    }
}
