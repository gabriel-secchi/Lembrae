package com.gma.lembrae.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.gma.lembrae.data.games.GameStore
import com.gma.lembrae.domain.game.SavedGame
import com.gma.lembrae.ui.game.GameCardContent
import com.gma.lembrae.ui.game.GameScreen
import com.gma.lembrae.ui.gameEditor.GameEditorScreen
import com.gma.lembrae.ui.home.Home
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val gameStore = remember(context) { GameStore(context.applicationContext) }
    var gamesRefreshKey by remember { mutableIntStateOf(0) }

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            Home(
                gamesRefreshKey = gamesRefreshKey,
                onPlayAnimals = {
                    navController.navigate("game")
                },
                onPlaySavedGame = { gameId ->
                    navController.navigate("saved-game/$gameId")
                },
                onCreateGame = {
                    navController.navigate("editor/new")
                },
                onEditSavedGame = { gameId ->
                    navController.navigate("editor/$gameId")
                }
            )
        }
        composable("game") {
            GameScreen(
                title = "Animais",
                contents = animalContents,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
        composable(
            route = "saved-game/{gameId}",
            arguments = listOf(navArgument("gameId") { type = NavType.StringType })
        ) { backStackEntry ->
            SavedGameDestination(
                gameStore = gameStore,
                gameId = requireNotNull(backStackEntry.arguments?.getString("gameId")),
                onBack = { navController.popBackStack() }
            )
        }
        composable("editor/new") {
            GameEditorScreen(
                gameStore = gameStore,
                gameId = null,
                onBack = { navController.popBackStack() },
                onSaved = {
                    gamesRefreshKey++
                    navController.popBackStack()
                },
                onDeleted = {
                    gamesRefreshKey++
                    navController.popBackStack()
                }
            )
        }
        composable(
            route = "editor/{gameId}",
            arguments = listOf(navArgument("gameId") { type = NavType.StringType })
        ) { backStackEntry ->
            GameEditorScreen(
                gameStore = gameStore,
                gameId = requireNotNull(backStackEntry.arguments?.getString("gameId")),
                onBack = { navController.popBackStack() },
                onSaved = {
                    gamesRefreshKey++
                    navController.popBackStack()
                },
                onDeleted = {
                    gamesRefreshKey++
                    navController.popBackStack()
                }
            )
        }
    }
}

private val animalContents = listOf(
    GameCardContent.Emoji(id = "dog", emoji = "🐶"),
    GameCardContent.Emoji(id = "cat", emoji = "🐱"),
    GameCardContent.Emoji(id = "lion", emoji = "🦁"),
    GameCardContent.Emoji(id = "frog", emoji = "🐸")
)

@Composable
private fun SavedGameDestination(
    gameStore: GameStore,
    gameId: String,
    onBack: () -> Unit
) {
    var savedGame by remember(gameId) { mutableStateOf<SavedGame?>(null) }
    var isLoaded by remember(gameId) { mutableStateOf(false) }

    LaunchedEffect(gameStore, gameId) {
        savedGame = withContext(Dispatchers.IO) { gameStore.loadGame(gameId) }
        isLoaded = true
    }

    when {
        !isLoaded -> Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator()
        }

        savedGame == null -> Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Jogo não encontrado",
                style = MaterialTheme.typography.headlineSmall
            )
            androidx.compose.material3.TextButton(
                onClick = onBack,
                modifier = Modifier.padding(top = 12.dp)
            ) {
                Text("Voltar")
            }
        }

        else -> {
            val game = requireNotNull(savedGame)
            GameScreen(
                title = game.name,
                contents = game.images.mapIndexed { index, image ->
                    GameCardContent.Photo(
                        id = "image-$index",
                        file = gameStore.imageFile(game.id, image.fileName),
                        zoom = image.zoom,
                        offsetX = image.offsetX,
                        offsetY = image.offsetY
                    )
                },
                onBack = onBack
            )
        }
    }
}