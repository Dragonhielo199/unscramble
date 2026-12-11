package com.example.unscramble.ui.navigation

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.unscramble.data.model.Category
import com.example.unscramble.data.model.Difficulty
import com.example.unscramble.ui.screens.GameScreen
import com.example.unscramble.ui.screens.HomeScreen
import com.example.unscramble.ui.screens.ResultScreen
import com.example.unscramble.viewmodel.GameViewModel

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val gameViewModel: GameViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.Inicio.name
    ) {
        composable(route = AppRoutes.Inicio.name) {
            HomeScreen(
                onPlayClick = { playerName, category, difficulty ->

                    gameViewModel.resetGame(
                        playerName,
                        category,
                        difficulty
                    )

                    navController.navigate(
                        "juego/$playerName/${category.name}/${difficulty.name}"
                    )
                }
            )
        }

        composable(route = "juego/{jugador}/{categoria}/{dificultad}") { backStackEntry ->
            val playerName = backStackEntry.arguments?.getString("jugador") ?: ""
            val category = Category.valueOf(backStackEntry.arguments?.getString("categoria") ?: "ANIMALES")
            val difficulty = Difficulty.valueOf(backStackEntry.arguments?.getString("dificultad") ?: "NORMAL")
            GameScreen(
                gameViewModel = gameViewModel,
                onAbandon = { navController.popBackStack() },
                onGameFinished = { playerName, score ->
                    navController.navigate(
                        "resultado/$playerName/$score"
                    ) {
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
            Button(onClick = {
                navController.navigate(AppRoutes.Inicio.name)
            }) {
                Text("Volver a Inicio")
            }
        }
    }
}