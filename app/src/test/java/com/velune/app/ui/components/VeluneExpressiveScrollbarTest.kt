package com.velune.app.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VeluneExpressiveScrollbarTest {

    @Test
    fun `progress spans the scrollable range and stays bounded`() {
        assertEquals(0f, veluneScrollbarProgress(0, 0f, 100, 10f), 0.0001f)
        assertEquals(0.5f, veluneScrollbarProgress(45, 0f, 100, 10f), 0.0001f)
        assertEquals(1f, veluneScrollbarProgress(90, 0f, 100, 10f), 0.0001f)
        assertEquals(1f, veluneScrollbarProgress(99, 0.9f, 100, 10f), 0.0001f)
        assertTrue(veluneScrollbarProgress(10, 0.5f, 100, 10f) > veluneScrollbarProgress(10, 0f, 100, 10f))
    }

    @Test
    fun `empty or fully visible lists never report progress`() {
        assertEquals(0f, veluneScrollbarProgress(0, 0f, 0, 0f), 0.0001f)
        assertEquals(0f, veluneScrollbarProgress(0, 0f, 8, 12f), 0.0001f)
    }

    @Test
    fun `drag target maps the full track to the full list`() {
        assertEquals(0, veluneScrollbarTargetIndex(0f, 100, 10f))
        assertEquals(45, veluneScrollbarTargetIndex(0.5f, 100, 10f))
        assertEquals(90, veluneScrollbarTargetIndex(1f, 100, 10f))
        assertEquals(90, veluneScrollbarTargetIndex(4f, 100, 10f))
        assertEquals(0, veluneScrollbarTargetIndex(-1f, 100, 10f))
        assertEquals(0, veluneScrollbarTargetIndex(0.7f, 1, 1f))
        assertEquals(0, veluneScrollbarTargetIndex(0.7f, 0, 0f))
    }

    @Test
    fun `drag target round trips through progress`() {
        listOf(0, 7, 33, 61, 90).forEach { index ->
            val progress = veluneScrollbarProgress(index, 0f, 100, 10f)
            assertEquals(index, veluneScrollbarTargetIndex(progress, 100, 10f))
        }
    }

    @Test
    fun `scrollbar appears only for genuinely long content`() {
        assertFalse(veluneScrollbarWorthShowing(0, 0f))
        assertFalse(veluneScrollbarWorthShowing(12, 10f))
        assertFalse(veluneScrollbarWorthShowing(24, 10f))
        assertTrue(veluneScrollbarWorthShowing(25, 10f))
        assertTrue(veluneScrollbarWorthShowing(500, 9.5f))
        assertFalse(veluneScrollbarWorthShowing(500, 0f))
    }

    @Test
    fun `glyph uses the first letter or a hash for numbers`() {
        assertEquals("B", veluneScrollbarGlyph("beatles"))
        assertEquals("Ä", veluneScrollbarGlyph("  äänet"))
        assertEquals("#", veluneScrollbarGlyph("2Pac"))
        assertEquals("M", veluneScrollbarGlyph("(…) Mina"))
        assertNull(veluneScrollbarGlyph("   "))
        assertNull(veluneScrollbarGlyph(null))
    }
}
