package org.dagr.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class SetStyleTest {
    @Test
    fun firstFifteenSetsAllHaveDifferentStyles() {
        val styles = (0 until 15).map(::setStyle)
        assertEquals(15, styles.toSet().size)
    }

    @Test
    fun consecutiveSetsDifferInShapeAndColour() {
        for (index in 0 until 30) {
            val current = setStyle(index)
            val next = setStyle(index + 1)
            assertNotEquals(current.shape, next.shape)
            assertNotEquals(current.color, next.color)
        }
    }

    @Test
    fun firstSetsUseCircleKiteTriangle() {
        assertEquals(
            listOf(MarkerShape.CIRCLE, MarkerShape.KITE, MarkerShape.TRIANGLE),
            (0 until 3).map { setStyle(it).shape }
        )
    }

    @Test
    fun stylesRepeatAfterAllCombinationsAndHandleNegativeIndex() {
        assertEquals(setStyle(0), setStyle(SET_STYLE_COUNT))
        assertEquals(setStyle(SET_STYLE_COUNT - 1), setStyle(-1))
    }
}
