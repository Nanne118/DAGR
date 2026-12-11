package org.dagr.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HeadingMathTest {
    // Rotation matrices are row-major, rows = world East/North/Up, columns = device X/Y/Z.

    @Test
    fun flatPhoneTopPointingNorthIsZero() {
        val identity = floatArrayOf(1f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 1f)
        assertEquals(0f, headingFromRotationMatrix(identity)!!, 0.01f)
    }

    @Test
    fun flatPhoneTopPointingEastIsNinety() {
        // device X = south, Y = east, Z = up
        val matrix = floatArrayOf(0f, 1f, 0f, -1f, 0f, 0f, 0f, 0f, 1f)
        assertEquals(90f, headingFromRotationMatrix(matrix)!!, 0.01f)
    }

    @Test
    fun uprightPhoneUsesDirectionOfBackCamera() {
        // facing north, screen towards user: X = east, Y = up, Z = south
        val facingNorth = floatArrayOf(1f, 0f, 0f, 0f, 0f, -1f, 0f, 1f, 0f)
        assertEquals(0f, headingFromRotationMatrix(facingNorth)!!, 0.01f)
        // facing east: X = south, Y = up, Z = west
        val facingEast = floatArrayOf(0f, 0f, -1f, -1f, 0f, 0f, 0f, 1f, 0f)
        assertEquals(90f, headingFromRotationMatrix(facingEast)!!, 0.01f)
    }

    @Test
    fun undefinedDirectionReturnsNull() {
        // screen-up and screen-normal axes share the same horizontal part, which cancels out
        val matrix = floatArrayOf(1f, 0f, 0f, 0f, 0.5f, 0.5f, 0f, -0.866f, 0.866f)
        assertNull(headingFromRotationMatrix(matrix))
    }

    @Test
    fun smootherAveragesAcrossNorthWithoutJumpingToSouth() {
        val smoother = HeadingSmoother(0.5f)
        smoother.update(358f)
        val result = smoother.update(2f)
        assertTrue("expected near 0 but was $result", result > 355f || result < 5f)
    }

    @Test
    fun smootherConvergesOnSteadyHeading() {
        val smoother = HeadingSmoother(0.2f)
        smoother.update(0f)
        var result = 0f
        repeat(60) { result = smoother.update(90f) }
        assertEquals(90f, result, 0.5f)
    }
}
