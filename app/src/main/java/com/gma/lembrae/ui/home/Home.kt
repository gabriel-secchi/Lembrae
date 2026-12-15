package com.gma.lembrae.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.gma.lembrae.R
import com.gma.lembrae.ui.games.GamesScreen
import com.gma.lembrae.ui.settings.SettingsScreen
import com.gma.lembrae.ui.theme.AppTheme
import kotlinx.coroutines.launch

@Composable
fun Home() {
    val pagerState = rememberPagerState(pageCount = { 2 })
    val coroutineScope = rememberCoroutineScope()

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

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                when (page) {
                    0 -> GamesScreen(
                        onGameClick = {
                            // TODO: Open the selected game in the memory-game screen.
                        },
                        onCreateGameClick = {
                            // TODO: Open the game editor.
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
                }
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