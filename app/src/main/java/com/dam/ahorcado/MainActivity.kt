package com.dam.ahorcado

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dam.ahorcado.ui.navigation.AppNavHost
import com.dam.ahorcado.ui.theme.ElAhorcadoTheme
import com.dam.ahorcado.viewmodel.SettingsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // SettingsViewModel se crea aquí para poder aplicar el tema oscuro a MaterialTheme en vivo:
            // cuando cambia darkTheme, el StateFlow emite, se recompone y cambia el tema (Tema 5: darkTheme).
            val settingsViewModel: SettingsViewModel = viewModel()
            val settingsUiState by settingsViewModel.uiState.collectAsState()

            ElAhorcadoTheme(darkTheme = settingsUiState.darkTheme) {
                AppNavHost(settingsViewModel = settingsViewModel)
            }
        }
    }
}
