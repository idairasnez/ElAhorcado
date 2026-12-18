package com.dam.ahorcado.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dam.ahorcado.R
import com.dam.ahorcado.ui.theme.ElAhorcadoTheme
import com.dam.ahorcado.viewmodel.SettingsUiState
import com.dam.ahorcado.viewmodel.SettingsViewModel


@Composable
fun SettingsScreen(
    settingsViewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val settingsUiState by settingsViewModel.uiState.collectAsState()

    SettingsLayout(
        settingsUiState = settingsUiState,
        onDarkThemeChange = { settingsViewModel.setDarkTheme(it) },
        onWordsPerGameChange = { settingsViewModel.setWordsPerGame(it) },
        onHintsChange = { settingsViewModel.setHintsEnabled(it) },
        onShowCategoryChange = { settingsViewModel.setShowCategory(it) },
        modifier = modifier
    )
}

@Composable
fun SettingsLayout(
    settingsUiState: SettingsUiState,
    onDarkThemeChange: (Boolean) -> Unit,
    onWordsPerGameChange: (Int) -> Unit,
    onHintsChange: (Boolean) -> Unit,
    onShowCategoryChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SwitchRow(
            text = stringResource(R.string.setting_dark_theme),
            checked = settingsUiState.darkTheme,
            onCheckedChange = onDarkThemeChange
        )
        WordsPerGameSelector(
            selected = settingsUiState.wordsPerGame,
            onSelected = onWordsPerGameChange
        )
        SwitchRow(
            text = stringResource(R.string.setting_hints),
            checked = settingsUiState.hintsEnabled,
            onCheckedChange = onHintsChange
        )
        CheckboxRow(
            text = stringResource(R.string.setting_show_category),
            checked = settingsUiState.showCategory,
            onCheckedChange = onShowCategoryChange
        )
    }
}


@Composable
fun SwitchRow(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = text, modifier = Modifier.weight(1f))
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
fun CheckboxRow(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = text, modifier = Modifier.weight(1f))
            Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
fun WordsPerGameSelector(
    selected: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.setting_words_per_game),
                style = MaterialTheme.typography.titleMedium
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                listOf(5, 10).forEach { option ->
                    RadioButton(
                        selected = option == selected,
                        onClick = { onSelected(option) }
                    )
                    Text(text = option.toString())
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    ElAhorcadoTheme {
        SettingsLayout(
            settingsUiState = SettingsUiState(),
            onDarkThemeChange = {},
            onWordsPerGameChange = {},
            onHintsChange = {},
            onShowCategoryChange = {}
        )
    }
}
