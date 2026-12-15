package com.gma.lembrae.domain.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SavedGameTest {
    @Test
    fun acceptsValidGameAndNormalizedImageAdjustment() {
        val image = SavedGameImage(
            fileName = "photo_1.jpg",
            zoom = 2.5f,
            offsetX = -1f,
            offsetY = 1f
        )
        val game = SavedGame(
            id = "family-game_1",
            name = "Família",
            pairCount = 4,
            images = listOf(image, image.copy(fileName = "photo_2.jpg"),
                image.copy(fileName = "photo_3.jpg"), image.copy(fileName = "photo_4.jpg"))
        )

        assertEquals(4, game.images.size)
        assertTrue(game.images.all { it.offsetX in -1f..1f && it.offsetY in -1f..1f })
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsPairCountOutsideSupportedRange() {
        SavedGame(
            id = "invalid",
            name = "Invalid",
            pairCount = 3,
            images = emptyList()
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsImageCountThatDoesNotMatchPairCount() {
        SavedGame(
            id = "invalid",
            name = "Invalid",
            pairCount = 4,
            images = listOf(SavedGameImage("one.jpg"))
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsImagePathTraversal() {
        SavedGameImage("../outside.jpg")
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsUnnormalizedImageAdjustment() {
        SavedGameImage(
            fileName = "photo.jpg",
            zoom = 5f,
            offsetX = 0f,
            offsetY = 0f
        )
    }
}
