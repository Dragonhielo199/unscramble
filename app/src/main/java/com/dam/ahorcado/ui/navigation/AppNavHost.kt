package com.dam.ahorcado.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.ui.screens.GameScreen
import com.dam.ahorcado.ui.screens.HomeScreen
import com.dam.ahorcado.ui.screens.ResultScreen
import com.dam.ahorcado.ui.screens.SettingsScreen
import com.dam.ahorcado.viewmodel.GameViewModel
import com.dam.ahorcado.viewmodel.SettingsViewModel

@Composable
fun AppNavHost(
    navController: NavHostController,
    settingsViewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    // Se comparte la misma instancia entre Juego y Resultado para conservar el historial de la partida
    val gameViewModel: GameViewModel = viewModel()
    val settingsUiState by settingsViewModel.uiState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.Inicio.name,
        modifier = modifier
    ) {
        composable(route = AppRoutes.Inicio.name) {
            HomeScreen(
                onPlayClick = { playerName, category, difficulty ->
                    // El número de palabras se establece al iniciar la partida para evitar modificar su duración durante el juego
                    gameViewModel.resetGame(
                        playerName,
                        category,
                        difficulty,
                        totalWords = settingsViewModel.uiState.value.totalWords
                    )
                    navController.navigate(
                         "juego/$playerName/${category.name}/${difficulty.name}"
                    )
                },
            )
        }

        composable(route = "juego/{jugador}/{categoria}/{dificultad}") { backStackEntry ->
            val playerName = backStackEntry.arguments?.getString("jugador") ?: ""
            val category = Category.valueOf(backStackEntry.arguments?.getString("categoria") ?: "ANIMALES")
            val difficulty = Difficulty.valueOf(backStackEntry.arguments?.getString("dificultad") ?: "NORMAL")
            GameScreen(
                gameViewModel = gameViewModel,
                onAbandon = { navController.popBackStack() },
                hintsEnabled = settingsUiState.hintsEnabled,
                showCategory = settingsUiState.showCategory,
                onGameFinished = { playerName, score ->
                    navController.navigate(
                        "resultado/$playerName/$score"
                    ) {
                        // Impide volver a una partida finalizada desde Resultado
                        popUpTo(AppRoutes.Inicio.name) { inclusive = false }
                    }
                }
            )
        }

        composable(route = "resultado/{jugador}/{puntuacion}") { backStackEntry ->
            val playerName = backStackEntry.arguments?.getString("jugador") ?: ""
            val score = backStackEntry.arguments?.getString("puntuacion")?.toInt() ?: 0
            ResultScreen(
                gameViewModel = gameViewModel,
                playerName = playerName,
                score = score,
                onPlayAgain = {
                    navController.popBackStack()
                }
            )
        }

        composable(route = AppRoutes.Ajustes.name) {
            SettingsScreen(settingsViewModel = settingsViewModel)
        }
    }
}