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
import com.example.unscramble.viewmodel.GameViewModel

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.Inicio.name
    ) {
        composable(route = AppRoutes.Inicio.name) {
            HomeScreen (
                onPlayClick = { playerName, category, difficulty ->
                    navController.navigate("juego/$playerName/${category.name}/${difficulty.name}")
                }
            )
        }

        composable(route = "juego/{jugador}/{categoria}/{dificultad}") { backStackEntry ->
            val playerName = backStackEntry.arguments?.getString("jugador") ?: ""
            val category = Category.valueOf(backStackEntry.arguments?.getString("categoria") ?: "ANIMALES")
            val difficulty = Difficulty.valueOf(backStackEntry.arguments?.getString("dificultad") ?: "NORMAL")
            val gameViewModel: GameViewModel = viewModel()
            LaunchedEffect(playerName, category, difficulty) {
                if (gameViewModel.uiState.value.playerName.isEmpty()) {
                    gameViewModel.resetGame(playerName, category, difficulty)
                }
            }
            GameScreen(
                gameViewModel = gameViewModel,
                onAbandon = {navController.popBackStack()}
            )
        }

        composable(route = AppRoutes.Resultado.name) {
            Button(onClick = {
                navController.navigate(AppRoutes.Ajustes.name)
            }) {
                Text("Ir a Ajustes")
            }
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
