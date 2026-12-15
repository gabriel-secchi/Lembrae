package com.gma.lembrae.ui.gameEditor

import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gma.lembrae.data.games.GameStore
import com.gma.lembrae.data.games.processSelectedImage
import com.gma.lembrae.domain.game.SavedGame
import com.gma.lembrae.domain.game.SavedGameImage
import com.gma.lembrae.ui.components.AdjustedGameImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.UUID

private data class EditorImage(
    val key: String,
    val file: File,
    val savedFileName: String?,
    val zoom: Float,
    val offsetX: Float,
    val offsetY: Float
)

@Composable
fun GameEditorScreen(
    gameStore: GameStore,
    gameId: String?,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    onDeleted: () -> Unit
) {
    val context = LocalContext.current
    val actualGameId = remember(gameId) { gameId ?: UUID.randomUUID().toString().replace("-", "") }
    val draftDirectory = remember(actualGameId) {
        File(context.cacheDir, "game-editor-$actualGameId")
    }
    val scope = rememberCoroutineScope()
    var isLoaded by remember(actualGameId) { mutableStateOf(gameId == null) }
    var name by remember(actualGameId) { mutableStateOf("") }
    var pairCount by remember(actualGameId) { mutableIntStateOf(4) }
    var images by remember(actualGameId) { mutableStateOf(emptyList<EditorImage>()) }
    var adjustmentImage by remember(actualGameId) { mutableStateOf<EditorImage?>(null) }
    var isAddingImage by remember(actualGameId) { mutableStateOf(false) }
    var imageActionIndex by remember(actualGameId) { mutableStateOf<Int?>(null) }
    var showDeleteConfirmation by remember(actualGameId) { mutableStateOf(false) }
    var isSaving by remember(actualGameId) { mutableStateOf(false) }
    var isDeleting by remember(actualGameId) { mutableStateOf(false) }
    var errorMessage by remember(actualGameId) { mutableStateOf<String?>(null) }

    DisposableEffect(draftDirectory) {
        onDispose {
            if (draftDirectory.exists() && !draftDirectory.deleteRecursively()) {
                Log.w(TAG, "Could not remove editor draft directory: ${draftDirectory.name}")
            }
        }
    }

    LaunchedEffect(gameStore, gameId) {
        if (gameId != null) {
            try {
                val savedGame = withContext(Dispatchers.IO) { gameStore.loadGame(gameId) }
                if (savedGame == null) {
                    errorMessage = "Não foi possível encontrar este jogo."
                } else {
                    name = savedGame.name
                    pairCount = savedGame.pairCount
                    images = savedGame.images.mapIndexed { index, image ->
                        EditorImage(
                            key = "saved-$index-${image.fileName}",
                            file = gameStore.imageFile(savedGame.id, image.fileName),
                            savedFileName = image.fileName,
                            zoom = image.zoom,
                            offsetX = image.offsetX,
                            offsetY = image.offsetY
                        )
                    }
                }
            } catch (_: IllegalArgumentException) {
                errorMessage = "Não foi possível abrir este jogo."
            } catch (_: IOException) {
                errorMessage = "Não foi possível ler os dados do jogo."
            } finally {
                isLoaded = true
            }
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val processedImage = withContext(Dispatchers.IO) {
                        processSelectedImage(context.contentResolver, uri, draftDirectory)
                    }
                    adjustmentImage = EditorImage(
                        key = UUID.randomUUID().toString(),
                        file = processedImage,
                        savedFileName = null,
                        zoom = 1f,
                        offsetX = 0f,
                        offsetY = 0f
                    )
                    isAddingImage = true
                    errorMessage = null
                } catch (exception: IOException) {
                    Log.e(TAG, "Could not process selected image.", exception)
                    errorMessage = "Não foi possível carregar esta imagem. Tente outra."
                } catch (exception: SecurityException) {
                    Log.e(TAG, "Access to selected image was denied.", exception)
                    errorMessage = "O acesso à imagem foi interrompido. Tente selecioná-la novamente."
                } catch (exception: IllegalArgumentException) {
                    Log.e(TAG, "Selected image format is not supported.", exception)
                    errorMessage = "Este arquivo de imagem não é compatível."
                }
            }
        }
    }

    if (!isLoaded) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, enabled = !isSaving && !isDeleting) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Voltar"
                )
            }
            Text(
                text = if (gameId == null) "Criar novo jogo" else "Editar jogo",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            if (gameId != null) {
                IconButton(
                    onClick = { showDeleteConfirmation = true },
                    enabled = !isSaving && !isDeleting
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Excluir jogo",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            } else {
                Spacer(modifier = Modifier.size(48.dp))
            }
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            label = { Text("Nome do jogo") },
            singleLine = true,
            enabled = !isSaving && !isDeleting
        )

        Text(
            text = "Quantidade de pares",
            modifier = Modifier.padding(top = 20.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { pairCount-- },
                enabled = pairCount > maxOf(4, images.size) && !isSaving && !isDeleting
            ) {
                Text("−")
            }
            Text(
                text = "$pairCount pares",
                modifier = Modifier.padding(horizontal = 24.dp),
                style = MaterialTheme.typography.titleLarge
            )
            OutlinedButton(
                onClick = { pairCount++ },
                enabled = pairCount < 8 && !isSaving && !isDeleting
            ) {
                Text("+")
            }
        }

        Text(
            text = "${images.size} de $pairCount imagens",
            modifier = Modifier.padding(top = 20.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        images.chunked(2).forEachIndexed { rowIndex, rowImages ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowImages.forEachIndexed { columnIndex, image ->
                    val imageIndex = rowIndex * 2 + columnIndex
                    Card(
                        onClick = { imageActionIndex = imageIndex },
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        AdjustedGameImage(
                            file = image.file,
                            zoom = image.zoom,
                            offsetX = image.offsetX,
                            offsetY = image.offsetY,
                            contentDescription = "Imagem ${imageIndex + 1}",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                if (rowImages.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        if (images.size < pairCount) {
            OutlinedButton(
                onClick = {
                    imagePicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                enabled = !isSaving && !isDeleting
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )
                Text(
                    text = "Adicionar imagem",
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }

        errorMessage?.let { message ->
            Text(
                text = message,
                modifier = Modifier.padding(top = 12.dp),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Button(
            onClick = {
                errorMessage = null
                isSaving = true
                scope.launch {
                    try {
                        val cleanupWarning = withContext(Dispatchers.IO) {
                            saveEditorGame(
                                gameStore = gameStore,
                                gameId = actualGameId,
                                name = name.trim(),
                                pairCount = pairCount,
                                images = images
                            )
                        }
                        if (cleanupWarning != null) {
                            errorMessage = cleanupWarning
                            isSaving = false
                        } else {
                            onSaved()
                        }
                    } catch (_: IOException) {
                        errorMessage = "Não foi possível salvar. Verifique o espaço disponível e tente novamente."
                        isSaving = false
                    } catch (_: IllegalArgumentException) {
                        errorMessage = "Confira o nome e a quantidade de imagens antes de salvar."
                        isSaving = false
                    } catch (_: SecurityException) {
                        errorMessage = "Não foi possível acessar uma das imagens. Selecione-a novamente."
                        isSaving = false
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp, bottom = 24.dp),
            enabled = name.isNotBlank() &&
                images.size == pairCount &&
                !isSaving &&
                !isDeleting &&
                adjustmentImage == null
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Salvar jogo")
            }
        }
    }

    adjustmentImage?.let { image ->
        ImageAdjustmentDialog(
            image = image,
            onCancel = {
                if (isAddingImage) image.file.delete()
                adjustmentImage = null
                isAddingImage = false
            },
            onConfirm = { zoom, offsetX, offsetY ->
                val adjustedImage = image.copy(
                    zoom = zoom,
                    offsetX = offsetX,
                    offsetY = offsetY
                )
                if (isAddingImage) {
                    images = images + adjustedImage
                } else {
                    val index = images.indexOfFirst { it.key == image.key }
                    if (index >= 0) {
                        images = images.toMutableList().also { it[index] = adjustedImage }
                    }
                }
                adjustmentImage = null
                isAddingImage = false
            }
        )
    }

    imageActionIndex?.let { index ->
        val image = images.getOrNull(index)
        if (image != null) {
            AlertDialog(
                onDismissRequest = { imageActionIndex = null },
                title = { Text("Imagem ${index + 1}") },
                text = { Text("O que você quer fazer com esta imagem?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            adjustmentImage = image
                            isAddingImage = false
                            imageActionIndex = null
                        }
                    ) {
                        Text("Reajustar")
                    }
                },
                dismissButton = {
                    Row {
                        TextButton(
                            onClick = {
                                images = images.filterIndexed { imageIndex, _ -> imageIndex != index }
                                if (image.savedFileName == null) image.file.delete()
                                imageActionIndex = null
                            }
                        ) {
                            Text("Remover")
                        }
                        TextButton(onClick = { imageActionIndex = null }) {
                            Text("Cancelar")
                        }
                    }
                }
            )
        }
    }

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Excluir jogo?") },
            text = { Text("O jogo e as imagens salvas serão removidos.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmation = false
                        isDeleting = true
                        scope.launch {
                            try {
                                withContext(Dispatchers.IO) {
                                    gameStore.deleteGame(actualGameId)
                                }
                                onDeleted()
                            } catch (_: IOException) {
                                errorMessage = "Não foi possível excluir o jogo. Tente novamente."
                                isDeleting = false
                            } catch (_: IllegalArgumentException) {
                                errorMessage = "Não foi possível excluir este jogo."
                                isDeleting = false
                            }
                        }
                    }
                ) {
                    Text("Excluir", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmation = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun ImageAdjustmentDialog(
    image: EditorImage,
    onCancel: () -> Unit,
    onConfirm: (zoom: Float, offsetX: Float, offsetY: Float) -> Unit
) {
    var zoom by remember(image.key) { mutableFloatStateOf(image.zoom) }
    var offsetX by remember(image.key) { mutableFloatStateOf(image.offsetX) }
    var offsetY by remember(image.key) { mutableFloatStateOf(image.offsetY) }

    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Ajustar imagem") },
        text = {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.9f)
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoomChange, _ ->
                                zoom = (zoom * zoomChange).coerceIn(1f, 4f)
                                val maxX = size.width * (zoom - 1f) / 2f
                                val maxY = size.height * (zoom - 1f) / 2f
                                if (maxX > 0f) {
                                    offsetX = (offsetX + pan.x / maxX).coerceIn(-1f, 1f)
                                }
                                if (maxY > 0f) {
                                    offsetY = (offsetY + pan.y / maxY).coerceIn(-1f, 1f)
                                }
                            }
                        }
                ) {
                    AdjustedGameImage(
                        file = image.file,
                        zoom = zoom,
                        offsetX = offsetX,
                        offsetY = offsetY,
                        contentDescription = "Prévia do enquadramento na carta",
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Text(
                    text = "Arraste para reposicionar ou use o controle de zoom.",
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodySmall
                )
                Slider(
                    value = zoom,
                    onValueChange = { zoom = it },
                    valueRange = 1f..4f,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(zoom, offsetX, offsetY) }) {
                Text("Confirmar")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text("Cancelar")
            }
        }
    )
}

private fun saveEditorGame(
    gameStore: GameStore,
    gameId: String,
    name: String,
    pairCount: Int,
    images: List<EditorImage>
): String? {
    require(name.isNotBlank() && pairCount in 4..8 && images.size == pairCount)

    val previousGame = gameStore.loadGame(gameId)
    val copiedFileNames = mutableListOf<String>()
    try {
        val savedImages = images.map { image ->
            val fileName = image.savedFileName ?: "image-${UUID.randomUUID()}.jpg"
            if (image.savedFileName == null) {
                image.file.inputStream().use { input ->
                    gameStore.copyImage(gameId, fileName, input)
                }
                copiedFileNames += fileName
            }
            SavedGameImage(
                fileName = fileName,
                zoom = image.zoom,
                offsetX = image.offsetX,
                offsetY = image.offsetY
            )
        }
        gameStore.saveGame(
            SavedGame(
                id = gameId,
                name = name,
                pairCount = pairCount,
                images = savedImages
            )
        )

        val retainedFiles = savedImages.map { it.fileName }.toSet()
        val removedImages = previousGame?.images.orEmpty().filterNot { it.fileName in retainedFiles }
        for (image in removedImages) {
            try {
                gameStore.deleteImage(gameId, image.fileName)
            } catch (_: IOException) {
                return "O jogo foi salvo, mas uma imagem removida não pôde ser apagada."
            }
        }
        return null
    } catch (exception: IOException) {
        removeCopiedImages(gameStore, gameId, copiedFileNames, exception)
        throw exception
    } catch (exception: RuntimeException) {
        removeCopiedImages(gameStore, gameId, copiedFileNames, exception)
        throw exception
    }
}

private fun removeCopiedImages(
    gameStore: GameStore,
    gameId: String,
    copiedFileNames: List<String>,
    cause: Exception
) {
    copiedFileNames.forEach { fileName ->
        try {
            gameStore.deleteImage(gameId, fileName)
        } catch (_: IOException) {
            cause.addSuppressed(IOException("Could not remove incomplete saved image."))
        }
    }
}

private const val TAG = "GameEditorScreen"
