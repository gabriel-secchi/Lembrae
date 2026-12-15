package com.gma.lembrae.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun AdjustedGameImage(
    file: File,
    zoom: Float,
    offsetX: Float,
    offsetY: Float,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    val imageState = produceState<GameImageLoadState>(
        initialValue = GameImageLoadState.Loading,
        file
    ) {
        value = withContext(Dispatchers.IO) {
            decodeGameImage(file)?.let(GameImageLoadState::Loaded)
                ?: GameImageLoadState.Unavailable
        }
    }.value

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        when (val state = imageState) {
            GameImageLoadState.Loading -> CircularProgressIndicator(
                modifier = Modifier.size(24.dp)
            )

            GameImageLoadState.Unavailable -> Text(
                text = "Imagem indisponível",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelSmall
            )

            is GameImageLoadState.Loaded -> Image(
                bitmap = state.bitmap.asImageBitmap(),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val boundedZoom = zoom.coerceIn(1f, 4f)
                        scaleX = boundedZoom
                        scaleY = boundedZoom
                        translationX = offsetX.coerceIn(-1f, 1f) *
                            (boundedZoom - 1f) * size.width / 2f
                        translationY = offsetY.coerceIn(-1f, 1f) *
                            (boundedZoom - 1f) * size.height / 2f
                    }
            )
        }
    }
}

private sealed interface GameImageLoadState {
    data object Loading : GameImageLoadState
    data object Unavailable : GameImageLoadState
    data class Loaded(val bitmap: Bitmap) : GameImageLoadState
}

private fun decodeGameImage(file: File): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    var sampleSize = 1
    while (maxOf(bounds.outWidth / sampleSize, bounds.outHeight / sampleSize) > 1024) {
        sampleSize *= 2
    }
    return BitmapFactory.decodeFile(
        file.absolutePath,
        BitmapFactory.Options().apply { inSampleSize = sampleSize }
    )
}
