package com.gma.lembrae.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.gma.lembrae.R
import com.gma.lembrae.data.games.GameStore
import com.gma.lembrae.domain.game.SavedGame
import com.gma.lembrae.ui.games.GamesScreen
import com.gma.lembrae.ui.settings.SettingsScreen
import com.gma.lembrae.ui.theme.AppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun Home(
    gamesRefreshKey: Int = 0,
    onPlayAnimals: () -> Unit = {},
    onPlaySavedGame: (String) -> Unit = {},
    onCreateGame: () -> Unit = {},
    onEditSavedGame: (String) -> Unit = {}
) {
    val pagerState = rememberPagerState(pageCount = { 2 })
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val gameStore = remember(context) { GameStore(context.applicationContext) }
    var savedGames by remember { mutableStateOf(emptyList<SavedGame>()) }

    LaunchedEffect(gameStore, gamesRefreshKey) {
        savedGames = withContext(Dispatchers.IO) { gameStore.loadGames() }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = R.drawable.game_background),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        Column(modifier = Modifier.fillMaxSize()) {
            HomeHeader(modifier = Modifier.align(Alignment.CenterHorizontally))

            ScreenTitle(page = pagerState.currentPage)

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                when (page) {
                    0 -> GamesScreen(
                        savedGames = savedGames,
                        imageFile = gameStore::imageFile,
                        onGameClick = onPlayAnimals,
                        onCreateGameClick = onCreateGame,
                        onSavedGameClick = { game ->
                            onPlaySavedGame(game.id)
                        },
                        onEditSavedGameClick = { game ->
                            onEditSavedGame(game.id)
                        }
                    )

                    1 -> SettingsScreen()
                }
            }

            HomeFooter(
                selectedPage = pagerState.currentPage,
                onPageSelected = { page ->
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(page)
                    }
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Preview(
    //showBackground = true,
    widthDp = 1080,
    heightDp = 2320
)
@Composable
fun GamesScreenPreview() {
    AppTheme {
        Home()
    }
}