package com.dam.ahorcado.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dam.ahorcado.R
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.ui.theme.ElAhorcadoTheme

@Composable
fun HomeScreen(
    onStartGame: (String, Category, Difficulty) -> Unit,
    modifier: Modifier = Modifier
) {
    var playerName by rememberSaveable { mutableStateOf("") }
    var showNameError by rememberSaveable { mutableStateOf(false) }
    var category by rememberSaveable { mutableStateOf(Category.ANIMALES) }
    var difficulty by rememberSaveable { mutableStateOf(Difficulty.NORMAL) }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.home_welcome),
            style = MaterialTheme.typography.headlineSmall
        )
        PlayerNameField(
            playerName = playerName,
            isError = showNameError,
            onPlayerNameChange = {
                playerName = it
                showNameError = false
            }
        )
        CategorySelector(
            selectedCategory = category,
            onCategorySelected = { category = it }
        )
        DifficultySelector(
            selectedDifficulty = difficulty,
            onDifficultySelected = { difficulty = it }
        )
        Button(
            onClick = {
                // Validación de campo vacío: si no hay nombre, se marca el error y no se empieza.
                if (playerName.isBlank()) {
                    showNameError = true
                } else {
                    onStartGame(playerName.trim(), category, difficulty)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.start_game))
        }
    }
}

@Composable
fun PlayerNameField(
    playerName: String,
    isError: Boolean,
    onPlayerNameChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = playerName,
        onValueChange = onPlayerNameChange,
        singleLine = true,
        label = {
            if (isError) {
                Text(stringResource(R.string.name_error))
            } else {
                Text(stringResource(R.string.player_name))
            }
        },
        isError = isError,
        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun CategorySelector(
    selectedCategory: Category,
    onCategorySelected: (Category) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.choose_category),
            style = MaterialTheme.typography.titleMedium
        )
        // Category.entries: la lista con todos los valores del enum.
        Category.entries.forEach { category ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = category == selectedCategory,
                    onClick = { onCategorySelected(category) }
                )
                Text(stringResource(category.title))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DifficultySelector(
    selectedDifficulty: Difficulty,
    onDifficultySelected: (Difficulty) -> Unit,
    modifier: Modifier = Modifier
) {
    // remember (Tema 4): si el menú está abierto. Es estado solo de la interfaz.
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = stringResource(selectedDifficulty.title),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.choose_difficulty)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            Difficulty.entries.forEach { difficulty ->
                DropdownMenuItem(
                    text = {
                        Text(stringResource(R.string.difficulty_option, stringResource(difficulty.title), difficulty.attempts))
                    },
                    onClick = {
                        onDifficultySelected(difficulty)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    ElAhorcadoTheme {
        HomeScreen(onStartGame = { _, _, _ -> })
    }
}
