package com.dam.ahorcado.ui.navigation

import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.dam.ahorcado.R
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.ui.screens.GameScreen
import com.dam.ahorcado.ui.screens.HomeScreen
import com.dam.ahorcado.ui.screens.ResultScreen
import com.dam.ahorcado.ui.screens.SettingsScreen
import com.dam.ahorcado.viewmodel.GameViewModel
import com.dam.ahorcado.viewmodel.SettingsViewModel

/**
 * Estructura de la app: Scaffold con TopAppBar, NavigationBar inferior y NavHost.
 * Basado en CupcakeApp (Tema 6): rememberNavController, currentBackStackEntryAsState,
 * NavHost con composable(route) y navigate()/popBackStack().
 *
 * GameViewModel se crea AQUÍ, a nivel del NavHost, para que Juego y Resultado
 * compartan el mismo (Resultado lee la lista de palabras jugadas sin recibirla como argumento).
 */
@Composable
fun AppNavHost(
    settingsViewModel: SettingsViewModel,
    gameViewModel: GameViewModel = viewModel(),
    navController: NavHostController = rememberNavController()
) {
    val settingsUiState by settingsViewModel.uiState.collectAsState()

    // Pantalla actual, para el título de la barra y la sección marcada (como en Cupcake).
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val currentScreen = AhorcadoScreen.entries.find { it.route == currentRoute } ?: AhorcadoScreen.Home

    // ¿Se está mostrando el diálogo de abandonar? rememberSaveable: sigue abierto al girar la pantalla.
    var showAbandonDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            AhorcadoTopAppBar(
                currentScreen = currentScreen,
                onAbandonClick = { showAbandonDialog = true }
            )
        },
        bottomBar = {
            AhorcadoBottomBar(
                isPlaySelected = currentScreen != AhorcadoScreen.Settings,
                onPlayClick = {
                    // Solo cambia de sección si venimos de Ajustes (si ya estás jugando, no hace nada).
                    if (currentScreen == AhorcadoScreen.Settings) {
                        navigateToSection(navController, AhorcadoScreen.Home.route)
                    }
                },
                onSettingsClick = {
                    if (currentScreen != AhorcadoScreen.Settings) {
                        navigateToSection(navController, AhorcadoScreen.Settings.route)
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AhorcadoScreen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // ---------------- Inicio ----------------
            composable(route = AhorcadoScreen.Home.route) {
                HomeScreen(
                    onStartGame = { player, category, difficulty ->
                        // Como en Cupcake: primero se avisa al ViewModel y luego se navega.
                        gameViewModel.startGame(
                            playerName = player,
                            category = category,
                            difficulty = difficulty,
                            wordsPerGame = settingsUiState.wordsPerGame
                        )
                        // Uri.encode: por si el nombre tiene espacios u otros símbolos (NO está en los apuntes).
                        navController.navigate("juego/${Uri.encode(player)}/${category.name}/${difficulty.name}")
                    }
                )
            }

            // ---------------- Juego (con argumentos) ----------------
            composable(
                route = AhorcadoScreen.Game.route,
                arguments = listOf(
                    navArgument(ARG_PLAYER) { type = NavType.StringType },
                    navArgument(ARG_CATEGORY) { type = NavType.StringType },
                    navArgument(ARG_DIFFICULTY) { type = NavType.StringType }
                )
            ) { entry ->
                // Leemos los argumentos de la ruta.
                val player = entry.arguments?.getString(ARG_PLAYER) ?: ""
                val category = Category.valueOf(entry.arguments?.getString(ARG_CATEGORY) ?: Category.ANIMALES.name)
                val difficulty = Difficulty.valueOf(entry.arguments?.getString(ARG_DIFFICULTY) ?: Difficulty.NORMAL.name)

                GameScreen(
                    playerName = player,
                    category = category,
                    difficulty = difficulty,
                    showCategory = settingsUiState.showCategory,
                    hintsEnabled = settingsUiState.hintsEnabled,
                    gameViewModel = gameViewModel,
                    onGameOver = { score ->
                        // Quitamos Juego de la pila (popBackStack, como en Cupcake) y vamos a Resultado
                        // con el jugador y la puntuación como argumentos.
                        navController.popBackStack(AhorcadoScreen.Home.route, inclusive = false)
                        navController.navigate("resultado/${Uri.encode(player)}/$score")
                    }
                )
            }

            // ---------------- Resultado (con argumentos) ----------------
            composable(
                route = AhorcadoScreen.Result.route,
                arguments = listOf(
                    navArgument(ARG_PLAYER) { type = NavType.StringType },
                    navArgument(ARG_SCORE) { type = NavType.IntType }
                )
            ) { entry ->
                ResultScreen(
                    playerName = entry.arguments?.getString(ARG_PLAYER) ?: "",
                    score = entry.arguments?.getInt(ARG_SCORE) ?: 0,
                    gameViewModel = gameViewModel,
                    onPlayAgain = { backToHome(gameViewModel, navController) }
                )
            }

            // ---------------- Ajustes ----------------
            composable(route = AhorcadoScreen.Settings.route) {
                SettingsScreen(settingsViewModel = settingsViewModel)
            }
        }

        // AlertDialog para confirmar el abandono (como el FinalScoreDialog de Unscramble, Tema 6).
        if (showAbandonDialog) {
            AbandonGameDialog(
                onConfirm = {
                    showAbandonDialog = false
                    backToHome(gameViewModel, navController)
                },
                onDismiss = { showAbandonDialog = false }
            )
        }
    }
}

/**
 * Vuelve a Inicio y borra la partida.
 * Igual que cancelOrderAndNavigateToStart() de Cupcake (Tema 6).
 */
private fun backToHome(gameViewModel: GameViewModel, navController: NavHostController) {
    gameViewModel.resetGame()
    navController.popBackStack(AhorcadoScreen.Home.route, inclusive = false)
}

/**
 * Cambia de sección con la barra inferior.
 * NO está en los apuntes: es la forma que recomienda la documentación de Android para una
 * barra inferior. saveState/restoreState guardan la pantalla en la que estabas en cada sección:
 * si vas a Ajustes en mitad de una partida y vuelves a Jugar, sigues en la partida.
 */
private fun navigateToSection(navController: NavHostController, route: String) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AhorcadoTopAppBar(
    currentScreen: AhorcadoScreen,
    onAbandonClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = { Text(stringResource(currentScreen.title)) },
        actions = {
            if (currentScreen == AhorcadoScreen.Game) {
                TextButton(onClick = onAbandonClick) {
                    Text(stringResource(R.string.abandon))
                }
            }
        },
        modifier = modifier
    )
}

@Composable
fun AhorcadoBottomBar(
    isPlaySelected: Boolean,
    onPlayClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(modifier = modifier) {
        NavigationBarItem(
            selected = isPlaySelected,
            onClick = onPlayClick,
            icon = { Icon(painterResource(R.drawable.ic_play), contentDescription = null) },
            label = { Text(stringResource(R.string.nav_play)) }
        )
        NavigationBarItem(
            selected = !isPlaySelected,
            onClick = onSettingsClick,
            icon = { Icon(painterResource(R.drawable.ic_settings), contentDescription = null) },
            label = { Text(stringResource(R.string.nav_settings)) }
        )
    }
}

/** Diálogo de confirmación para abandonar la partida (AlertDialog, Tema 6). */
@Composable
fun AbandonGameDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.abandon_title)) },
        text = { Text(stringResource(R.string.abandon_text)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.abandon_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.abandon_cancel))
            }
        },
        modifier = modifier
    )
}
