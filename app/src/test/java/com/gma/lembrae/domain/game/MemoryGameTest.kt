package com.gma.lembrae.domain.game

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class MemoryGameTest {
    @Test
    fun createBuildsFourToEightPairsAndAllowsDeterministicShuffle() {
        for (pairCount in 4..8) {
            val contents = (1..pairCount).map { "content-$it" }
            val first = MemoryGame.create(contents, Random(seed = 42))
            val second = MemoryGame.create(contents, Random(seed = 42))

            assertEquals(2 * pairCount, first.cards.size)
            assertEquals(first.cards, second.cards)
            assertEquals((0 until 2 * pairCount).toSet(), first.cards.map { it.id }.toSet())
            contents.forEach { content ->
                assertEquals(2, first.cards.count { it.content == content })
            }
            assertTrue(first.cards.all { !it.isFaceUp && !it.isMatched })
        }
    }

    @Test
    fun createRejectsPairCountsOutsideSupportedRange() {
        assertIllegalArgument { MemoryGame.create(listOf("a", "b", "c")) }
        assertIllegalArgument { MemoryGame.create((1..9).map { "content-$it" }) }
    }

    @Test
    fun createRejectsDuplicateOrBlankPairContents() {
        assertIllegalArgument { MemoryGame.create(listOf("a", "b", "c", "a")) }
        assertIllegalArgument { MemoryGame.create(listOf("a", "b", "c", " ")) }
    }

    @Test
    fun matchingCardsStayFaceUpAndAreMarkedMatched() {
        val game = newGame()
        val matchingCards = game.cards.filter { it.content == "a" }

        val afterFirstTap = game.tapCard(matchingCards[0].id)
        assertEquals(TurnState.AWAITING_SECOND_CARD, afterFirstTap.turnState)

        val afterMatch = afterFirstTap.tapCard(matchingCards[1].id)
        assertEquals(TurnState.AWAITING_FIRST_CARD, afterMatch.turnState)
        assertTrue(afterMatch.cards.filter { it.content == "a" }.all {
            it.isFaceUp && it.isMatched
        })
        assertFalse(afterMatch.isComplete)

        val afterMatchedCardTap = afterMatch.tapCard(matchingCards[0].id)
        assertSame(afterMatch, afterMatchedCardTap)
    }

    @Test
    fun mismatchedCardsAreEvaluatedAndThenTurnBackDown() {
        val game = newGame()
        val firstCard = game.cards.first { it.content == "a" }
        val secondCard = game.cards.first { it.content == "b" }

        val afterFirstTap = game.tapCard(firstCard.id)
        assertTrue(afterFirstTap.cards.first { it.id == firstCard.id }.isFaceUp)
        assertEquals(TurnState.AWAITING_SECOND_CARD, afterFirstTap.turnState)

        val evaluating = afterFirstTap.tapCard(secondCard.id)
        assertEquals(TurnState.EVALUATING, evaluating.turnState)
        assertTrue(evaluating.cards.first { it.id == firstCard.id }.isFaceUp)
        assertTrue(evaluating.cards.first { it.id == secondCard.id }.isFaceUp)

        val afterIgnoredTap = evaluating.tapCard(
            evaluating.cards.first { it.content == "c" }.id
        )
        assertSame(evaluating, afterIgnoredTap)

        val readyForNextTurn = evaluating.finishEvaluation()
        assertEquals(TurnState.AWAITING_FIRST_CARD, readyForNextTurn.turnState)
        assertFalse(readyForNextTurn.cards.first { it.id == firstCard.id }.isFaceUp)
        assertFalse(readyForNextTurn.cards.first { it.id == secondCard.id }.isFaceUp)
        assertTrue(readyForNextTurn.cards.all { !it.isMatched })
    }

    @Test
    fun tappingSameCardTwiceDoesNotAdvanceTurn() {
        val game = newGame()
        val firstCard = game.cards.first()

        val afterFirstTap = game.tapCard(firstCard.id)
        val afterSecondTap = afterFirstTap.tapCard(firstCard.id)

        assertSame(afterFirstTap, afterSecondTap)
        assertEquals(TurnState.AWAITING_SECOND_CARD, afterSecondTap.turnState)
        assertEquals(1, afterSecondTap.cards.count { it.isFaceUp })
    }

    private fun newGame(): MemoryGame =
        MemoryGame.create(listOf("a", "b", "c", "d"), Random(seed = 7))

    private fun assertIllegalArgument(block: () -> Unit) {
        try {
            block()
        } catch (_: IllegalArgumentException) {
            return
        }
        throw AssertionError("Expected IllegalArgumentException")
    }
}
