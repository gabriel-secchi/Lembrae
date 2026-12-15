package com.gma.lembrae.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gma.lembrae.ui.game.GameScreen
import com.gma.lembrae.ui.home.Home

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            Home(
                onPlayAnimals = {
                    navController.navigate("game")
                }
            )
        }
        composable("game") {
            GameScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}