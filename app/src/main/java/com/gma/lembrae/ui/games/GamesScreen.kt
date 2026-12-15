package com.gma.lembrae.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gma.lembrae.ui.theme.AppTheme
import com.gma.lembrae.ui.theme.LocalDimensions
import com.gma.lembrae.ui.utils.getGridColumnsSize

private data class GamePreviewData(
    val name: String,
    val pairs: Int
)

private val previewGames = listOf(
    GamePreviewData("Animais", 12),
    GamePreviewData("Frutas", 8),
    GamePreviewData("Família", 10),
    GamePreviewData("Países", 15)
)

@Composable
fun GamesScreen() {
    val dimensions = LocalDimensions.current
    val color = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color(0XFFb8dbe3))
    ) {

        Column(
            modifier = Modifier
                .padding(
                    horizontal = dimensions.spacingSmall,
                    vertical = dimensions.spacingStandard
                )
        ) {
            Text(
                text = "Meus jogos",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyVerticalGrid(
                columns = getGridColumnsSize(),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(previewGames) { game ->
                    GameListItem(
                        name = game.name,
                        pairs = game.pairs,
                        onClick = {
                            // Futuramente abrir o jogo
                        },
                        onEditClick = {
                            // Futuramente abrir a edição
                        }
                    )
                }

                item {
                    AddGameCard(
                        onClick = {
                            // Futuramente abrir o editor
                        }
                    )
                }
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