package com.dam.ahorcado.ui.navigation

import androidx.annotation.StringRes
import com.dam.ahorcado.R

/*
 * Nombres de los argumentos de ruta. Se usan al definir la ruta y al leerla.
 */
const val ARG_PLAYER = "jugador"
const val ARG_CATEGORY = "categoria"
const val ARG_DIFFICULTY = "dificultad"
const val ARG_SCORE = "puntuacion"

enum class AhorcadoScreen(@StringRes val title: Int, val route: String) {
    Home(R.string.title_home, "inicio"),
    Game(R.string.title_game, "juego/{$ARG_PLAYER}/{$ARG_CATEGORY}/{$ARG_DIFFICULTY}"),
    Result(R.string.title_result, "resultado/{$ARG_PLAYER}/{$ARG_SCORE}"),
    Settings(R.string.title_settings, "ajustes")
}
