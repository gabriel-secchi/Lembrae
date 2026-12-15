package com.gma.lembrae.domain.game

import kotlin.random.Random

data class MemoryCard(
    val id: Int,
    val content: String,
    val isFaceUp: Boolean = false,
    val isMatched: Boolean = false
)

enum class TurnState {
    AWAITING_FIRST_CARD,
    AWAITING_SECOND_CARD,
    EVALUATING
}

class MemoryGame private constructor(
    val cards: List<MemoryCard>,
    val turnState: TurnState,
    private val firstCardId: Int?,
    private val secondCardId: Int?
) {
    val isComplete: Boolean
        get() = cards.all { it.isMatched }

    fun tapCard(cardId: Int): MemoryGame {
        if (turnState == TurnState.EVALUATING) return this

        val card = cards.firstOrNull { it.id == cardId } ?: return this
        if (card.isFaceUp || card.isMatched) return this

        val updatedCards = cards.map {
            if (it.id == cardId) it.copy(isFaceUp = true) else it
        }

        return when (turnState) {
            TurnState.AWAITING_FIRST_CARD -> MemoryGame(
                cards = updatedCards,
                turnState = TurnState.AWAITING_SECOND_CARD,
                firstCardId = cardId,
                secondCardId = null
            )

            TurnState.AWAITING_SECOND_CARD -> {
                val firstCard = cards.first { it.id == firstCardId }
                if (firstCard.content == card.content) {
                    MemoryGame(
                        cards = updatedCards.map {
                            if (it.id == firstCardId || it.id == cardId) {
                                it.copy(isMatched = true)
                            } else {
                                it
                            }
                        },
                        turnState = TurnState.AWAITING_FIRST_CARD,
                        firstCardId = null,
                        secondCardId = null
                    )
                } else {
                    MemoryGame(
                        cards = updatedCards,
                        turnState = TurnState.EVALUATING,
                        firstCardId = firstCardId,
                        secondCardId = cardId
                    )
                }
            }

            TurnState.EVALUATING -> this
        }
    }

    fun finishEvaluation(): MemoryGame {
        if (turnState != TurnState.EVALUATING) return this

        return MemoryGame(
            cards = cards.map {
                if (it.id == firstCardId || it.id == secondCardId) {
                    it.copy(isFaceUp = false)
                } else {
                    it
                }
            },
            turnState = TurnState.AWAITING_FIRST_CARD,
            firstCardId = null,
            secondCardId = null
        )
    }

    companion object {
        fun create(contents: List<String>, random: Random = Random.Default): MemoryGame {
            require(contents.size in 4..8) { "A game must have between 4 and 8 pairs." }
            require(contents.all { it.isNotBlank() }) { "Card contents cannot be blank." }
            require(contents.distinct().size == contents.size) {
                "Each pair must have unique content."
            }

            val cards = contents
                .flatMap { content -> listOf(content, content) }
                .shuffled(random)
                .mapIndexed { index, content -> MemoryCard(id = index, content = content) }

            return MemoryGame(
                cards = cards,
                turnState = TurnState.AWAITING_FIRST_CARD,
                firstCardId = null,
                secondCardId = null
            )
        }
    }
}
