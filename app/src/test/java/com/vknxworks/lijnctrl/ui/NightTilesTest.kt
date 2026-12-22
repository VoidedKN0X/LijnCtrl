package com.vknxworks.lijnctrl.ui

import com.vknxworks.lijnctrl.ui.components.NightTiles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NightTilesTest {
    private fun r(c: Int) = (c shr 16) and 0xFF
    private fun g(c: Int) = (c shr 8) and 0xFF
    private fun b(c: Int) = c and 0xFF
    private fun lum(c: Int) = 0.2126 * r(c) + 0.7152 * g(c) + 0.0722 * b(c)

    @Test fun `white and black swap`() {
        assertEquals(0x000000, NightTiles.apply(0xFFFFFF))
        assertEquals(0xFFFFFF, NightTiles.apply(0x000000))
    }

    @Test fun `greys stay grey`() {
        val c = NightTiles.apply(0x404040)
        assertTrue(kotlin.math.abs(r(c) - g(c)) <= 1 && kotlin.math.abs(g(c) - b(c)) <= 1)
        assertTrue(r(c) in 0xBD..0xC1)
    }

    @Test fun `water stays blue and turns dark`() {
        val c = NightTiles.apply(0xAAD3DF) // OpenStreetMap's water
        assertTrue("blue is still the strongest channel", b(c) > g(c) && g(c) > r(c))
        assertTrue("dark", lum(c) < 70)
    }

    @Test fun `woods stay green and turn dark`() {
        val c = NightTiles.apply(0xADD19E) // OpenStreetMap's forest
        assertTrue("green is still the strongest channel", g(c) > r(c) && g(c) > b(c))
        assertTrue("dark", lum(c) < 70)
    }

    @Test fun `land turns nearly black and labels turn light`() {
        assertTrue(lum(NightTiles.apply(0xF2EFE9)) < 25)
        assertTrue(lum(NightTiles.apply(0x222222)) > 200)
    }

    @Test fun `alpha is untouched`() {
        assertEquals(listOf(0f, 0f, 0f, 1f, 0f), NightTiles.MATRIX.toList().subList(15, 20))
    }
}
