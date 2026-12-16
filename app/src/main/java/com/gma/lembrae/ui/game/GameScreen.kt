package com.gma.lembrae.ui.game

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.gma.lembrae.R
import com.gma.lembrae.audio.AppAudio
import com.gma.lembrae.audio.SoundEffect
import com.gma.lembrae.ui.components.AdjustedGameImage
import com.gma.lembrae.domain.game.MemoryCard
import com.gma.lembrae.domain.game.MemoryGame
import com.gma.lembrae.domain.game.TurnState
import kotlinx.coroutines.delay

private const val mismatchDelayMillis = 800L

private fun playTapSounds(audio: AppAudio, before: MemoryGame, after: MemoryGame) {
    audio.play(SoundEffect.FLIP)
    when {
        after.isComplete -> audio.play(SoundEffect.CONGRATULATIONS)
        after.turnState == TurnState.EVALUATING -> audio.play(SoundEffect.MISMATCH)
        after.cards.count { it.isMatched } > before.cards.count { it.isMatched } ->
            audio.play(SoundEffect.MATCH)
    }
}

@Composable
fun GameScreen(
    title: String,
    contents: List<GameCardContent>,
    onBack: () -> Unit
) {
    val contentsById = remember(contents) { contents.associateBy { it.id } }
    var game by remember(contents) {
        mutableStateOf(MemoryGame.create(contents.map { it.id }))
    }

    val audio = AppAudio.get(LocalContext.current)

    LaunchedEffect(game.turnState) {
        if (game.turnState == TurnState.EVALUATING) {
            delay(mismatchDelayMillis)
            game = game.finishEvaluation()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.game_background),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        if (game.isComplete) {
            CongratulationsScreen(
                onPlayAgain = { game = MemoryGame.create(contents.map { it.id }) },
                onBack = onBack
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeContentPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Text(
                        text = title,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Box(modifier = Modifier.padding(24.dp))
                }

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 88.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentPadding = PaddingValues(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(game.cards, key = { it.id }) { card ->
                        MemoryCardTile(
                            card = card,
                            faceContent = requireNotNull(contentsById[card.content]),
                            onClick = {
                                val next = game.tapCard(card.id)
                                if (next !== game) {
                                    playTapSounds(audio, game, next)
                                    game = next
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MemoryCardTile(
    card: MemoryCard,
    faceContent: GameCardContent,
    onClick: () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (card.isFaceUp || card.isMatched) 180f else 0f,
        animationSpec = tween(durationMillis = 320),
        label = "card-flip"
    )
    val isShowingFront = rotation > 90f
    val frontColors = listOf(
        Color(0xFFFFF1A8),
        Color(0xFFFFD6E7),
        Color(0xFFD8F4C8),
        Color(0xFFCDEBFF)
    )
    val frontColor = frontColors[Math.floorMod(card.content.hashCode(), frontColors.size)]
    val colors = MaterialTheme.colorScheme

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.9f)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12 * density
            },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isShowingFront) frontColor else colors.primary
        ),
        border = if (card.isMatched) {
            BorderStroke(4.dp, Color(0xFFFFD54F))
        } else {
            null
        },
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (isShowingFront) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationY = 180f },
                    contentAlignment = Alignment.Center
                ) {
                    when (faceContent) {
                        is GameCardContent.Emoji -> Text(
                            text = faceContent.emoji,
                            fontSize = 56.sp,
                            textAlign = TextAlign.Center
                        )

                        is GameCardContent.Photo -> AdjustedGameImage(
                            file = faceContent.file,
                            zoom = faceContent.zoom,
                            offsetX = faceContent.offsetX,
                            offsetY = faceContent.offsetY,
                            contentDescription = "Imagem do jogo"
                        )
                    }
                }
            } else {
                Text(
                    text = "✦",
                    color = colors.onPrimary,
                    fontSize = 42.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun CongratulationsScreen(
    onPlayAgain: () -> Unit,
    onBack: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "celebration")
    val celebrationScale by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "celebration-scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "⭐ 🎉 ⭐",
            modifier = Modifier.graphicsLayer {
                scaleX = celebrationScale
                scaleY = celebrationScale
            },
            fontSize = 40.sp,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Parabéns!",
            modifier = Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onPrimary
        )
        Text(
            text = "Você encontrou todos os animais!",
            modifier = Modifier.padding(top = 8.dp, bottom = 28.dp),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onPrimary
        )
        Button(onClick = onPlayAgain) {
            Text("Jogar de novo")
        }
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text("Voltar")
        }
    }
}
