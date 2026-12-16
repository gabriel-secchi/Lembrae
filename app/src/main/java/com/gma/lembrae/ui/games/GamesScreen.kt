package com.gma.lembrae.ui.games

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gma.lembrae.ui.theme.AppTheme
import com.gma.lembrae.ui.theme.LocalDimensions
import com.gma.lembrae.ui.utils.getGridColumnsSize
import com.gma.lembrae.domain.game.SavedGame
import java.io.File

@Composable
fun GamesScreen(
    savedGames: List<SavedGame> = emptyList(),
    imageFile: (gameId: String, fileName: String) -> File = { _, _ ->
        error("Image file resolver is required for saved games.")
    },
    onGameClick: () -> Unit = {},
    onCreateGameClick: () -> Unit = {},
    onSavedGameClick: (SavedGame) -> Unit = {},
    onEditSavedGameClick: (SavedGame) -> Unit = {}
) {
    val dimensions = LocalDimensions.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                horizontal = dimensions.spacingSmall,
                vertical = dimensions.spacingStandard
            )
    ) {
        LazyVerticalGrid(
            columns = getGridColumnsSize(),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                GameListItem(
                    name = "Animais",
                    pairs = 4,
                    preview = "🐶 🐱 🦁 🐸",
                    showEditButton = false,
                    onClick = onGameClick,
                    onEditClick = {}
                )
            }

            items(savedGames, key = { it.id }) { savedGame ->
                val previewImage = savedGame.images.first()
                GameListItem(
                    name = savedGame.name,
                    pairs = savedGame.pairCount,
                    previewImage = imageFile(savedGame.id, previewImage.fileName),
                    previewZoom = previewImage.zoom,
                    previewOffsetX = previewImage.offsetX,
                    previewOffsetY = previewImage.offsetY,
                    onClick = { onSavedGameClick(savedGame) },
                    onEditClick = { onEditSavedGameClick(savedGame) }
                )
            }

            item {
                AddGameCard(onClick = onCreateGameClick)
            }
        }
    }
}

@Preview(
    showBackground = true,
    widthDp = 1024,
    heightDp = 720
)
@Composable
fun GamesScreenPreview() {
    AppTheme {
        GamesScreen()
    }
}