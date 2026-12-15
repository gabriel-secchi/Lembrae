package com.gma.lembrae.domain.game

data class SavedGameImage(
    val fileName: String,
    val zoom: Float = 1f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f
) {
    init {
        require(fileName.matches(Regex("[A-Za-z0-9_-][A-Za-z0-9._-]{0,127}")))
        require(fileName != "." && fileName != "..")
        require(zoom.isFinite() && zoom in 1f..4f)
        require(offsetX.isFinite() && offsetX in -1f..1f)
        require(offsetY.isFinite() && offsetY in -1f..1f)
    }
}

data class SavedGame(
    val id: String,
    val name: String,
    val pairCount: Int,
    val images: List<SavedGameImage>
) {
    init {
        require(id.matches(Regex("[A-Za-z0-9_-]{1,80}")))
        require(name.isNotBlank())
        require(pairCount in 4..8)
        require(images.size == pairCount)
        require(images.map { it.fileName }.distinct().size == images.size)
    }
}
