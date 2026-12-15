package com.gma.lembrae.data.games

import android.content.Context
import android.util.AtomicFile
import android.util.Log
import com.gma.lembrae.domain.game.SavedGame
import com.gma.lembrae.domain.game.SavedGameImage
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.FileNotFoundException
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets
import java.util.UUID

class GameStore(context: Context) {
    private val appContext = context.applicationContext
    private val gamesDirectory = File(appContext.filesDir, "jogos")
    private val metadataFile = AtomicFile(File(appContext.filesDir, METADATA_FILE_NAME))

    fun loadGames(): List<SavedGame> = synchronized(storageLock) {
        val root = try {
            metadataFile.openRead().bufferedReader(StandardCharsets.UTF_8).use { reader ->
                JSONArray(reader.readText())
            }
        } catch (_: FileNotFoundException) {
            return@synchronized emptyList()
        } catch (exception: IOException) {
            Log.w(TAG, "Could not read saved games; returning an empty list.", exception)
            return@synchronized emptyList()
        } catch (exception: JSONException) {
            Log.w(TAG, "Saved games metadata is malformed; returning an empty list.", exception)
            return@synchronized emptyList()
        }

        val games = mutableListOf<SavedGame>()
        for (index in 0 until root.length()) {
            try {
                games += parseGame(root.getJSONObject(index))
            } catch (exception: JSONException) {
                Log.w(TAG, "Skipping malformed saved game at index $index.", exception)
            } catch (exception: IllegalArgumentException) {
                Log.w(TAG, "Skipping invalid saved game at index $index.", exception)
            }
        }
        games.distinctBy { it.id }
    }

    fun loadGame(gameId: String): SavedGame? {
        requireValidGameId(gameId)
        return loadGames().firstOrNull { it.id == gameId }
    }

    fun saveGame(game: SavedGame) = synchronized(storageLock) {
        val imageDirectory = imageDirectory(game.id)
        require(game.images.all { File(imageDirectory, it.fileName).isFile }) {
            "All saved-game image files must exist before saving metadata."
        }
        val updatedGames = loadGames()
            .filterNot { it.id == game.id } + game
        writeGames(updatedGames)
    }

    fun imageDirectory(gameId: String): File {
        requireValidGameId(gameId)
        return File(gamesDirectory, gameId)
    }

    fun imageFile(gameId: String, fileName: String): File {
        requireValidFileName(fileName)
        return File(imageDirectory(gameId), fileName)
    }

    fun copyImage(gameId: String, fileName: String, source: InputStream): File =
        synchronized(storageLock) {
            val directory = imageDirectory(gameId)
            if (!directory.exists() && !directory.mkdirs()) {
                throw IOException("Could not create game image directory.")
            }

            val destination = imageFile(gameId, fileName)
            if (destination.exists()) {
                throw IOException("An image with this file name already exists.")
            }

            val temporary = File(directory, ".$fileName.${UUID.randomUUID()}.tmp")
            try {
                FileOutputStream(temporary).use { output ->
                    source.copyTo(output)
                    output.fd.sync()
                }
                if (!temporary.renameTo(destination)) {
                    throw IOException("Could not finalize copied game image.")
                }
                destination
            } finally {
                if (temporary.exists() && !temporary.delete()) {
                    Log.w(TAG, "Could not remove temporary image file: ${temporary.name}")
                }
            }
        }

    fun deleteImage(gameId: String, fileName: String) = synchronized(storageLock) {
        val image = imageFile(gameId, fileName)
        if (image.exists() && !image.delete()) {
            throw IOException("Could not delete game image: ${image.name}")
        }
    }

    fun deleteGame(gameId: String) = synchronized(storageLock) {
        requireValidGameId(gameId)
        writeGames(loadGames().filterNot { it.id == gameId })
        val directory = imageDirectory(gameId)
        if (directory.exists() && !directory.deleteRecursively()) {
            throw IOException("Could not delete image directory for game $gameId.")
        }
    }

    private fun writeGames(games: List<SavedGame>) {
        val json = JSONArray()
        games.forEach { game ->
            val imageArray = JSONArray()
            game.images.forEach { image ->
                imageArray.put(
                    JSONObject()
                        .put("fileName", image.fileName)
                        .put("zoom", image.zoom.toDouble())
                        .put("offsetX", image.offsetX.toDouble())
                        .put("offsetY", image.offsetY.toDouble())
                )
            }
            json.put(
                JSONObject()
                    .put("id", game.id)
                    .put("name", game.name)
                    .put("pairCount", game.pairCount)
                    .put("images", imageArray)
            )
        }

        var output: FileOutputStream? = null
        try {
            val stream = metadataFile.startWrite()
            output = stream
            val writer = OutputStreamWriter(stream, StandardCharsets.UTF_8)
            writer.write(json.toString())
            writer.flush()
            stream.fd.sync()
            metadataFile.finishWrite(stream)
            output = null
        } catch (exception: IOException) {
            output?.let(metadataFile::failWrite)
            throw exception
        } catch (exception: RuntimeException) {
            output?.let(metadataFile::failWrite)
            throw exception
        }
    }

    private fun parseGame(json: JSONObject): SavedGame {
        val imagesJson = json.getJSONArray("images")
        val images = List(imagesJson.length()) { index ->
            val image = imagesJson.getJSONObject(index)
            SavedGameImage(
                fileName = image.getString("fileName"),
                zoom = image.getDouble("zoom").toFloat(),
                offsetX = image.getDouble("offsetX").toFloat(),
                offsetY = image.getDouble("offsetY").toFloat()
            )
        }
        return SavedGame(
            id = json.getString("id"),
            name = json.getString("name"),
            pairCount = json.getInt("pairCount"),
            images = images
        )
    }

    private fun requireValidGameId(gameId: String) {
        require(gameId.matches(Regex("[A-Za-z0-9_-]{1,80}"))) {
            "Invalid game id."
        }
    }

    private fun requireValidFileName(fileName: String) {
        require(fileName.matches(Regex("[A-Za-z0-9_-][A-Za-z0-9._-]{0,127}"))) {
            "Invalid game image file name."
        }
        require(fileName != "." && fileName != "..") { "Invalid game image file name." }
    }

    private companion object {
        const val METADATA_FILE_NAME = "games.json"
        const val TAG = "GameStore"
        val storageLock = Any()
    }
}
