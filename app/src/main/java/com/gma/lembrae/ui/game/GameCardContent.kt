package com.gma.lembrae.ui.game

import java.io.File

sealed interface GameCardContent {
    val id: String

    data class Emoji(
        override val id: String,
        val emoji: String
    ) : GameCardContent

    data class Photo(
        override val id: String,
        val file: File,
        val zoom: Float,
        val offsetX: Float,
        val offsetY: Float
    ) : GameCardContent
}
