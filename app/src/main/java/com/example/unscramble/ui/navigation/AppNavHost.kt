package com.example.unscramble.ui.navigation

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.unscramble.ui.screens.GameScreen
import com.example.unscramble.ui.screens.HomeScreen

@Composable
fun AppNavHost() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.Inicio.name
    ) {
        composable(route = AppRoutes.Inicio.name) {
            HomeScreen (
                onPlayClick = {
                    navController.navigate(AppRoutes.Juego.name)
                }
            )
        }

        composable(route = AppRoutes.Juego.name) {
            GameScreen()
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
