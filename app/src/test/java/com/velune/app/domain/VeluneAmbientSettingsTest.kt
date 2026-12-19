package com.velune.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VeluneAmbientSettingsTest {

    @Test
    fun defaultsKeepTheStandbyScreenReadableAndSafe() {
        val settings = VeluneAmbientSettings()

        assertEquals(VeluneAmbientMode.Artwork, settings.mode)
        assertTrue(settings.showClock)
        assertTrue(settings.showTitle)
        assertTrue(settings.showProgress)
        assertTrue(settings.amoledBlack)
        assertTrue(settings.pixelShift)
    }

    @Test
    fun normalizationClampsBrightnessAndAutoDimWindow() {
        val tooDark = VeluneAmbientSettings(brightness = -2f, autoDimAfterSeconds = 1).normalized()
        val tooBright = VeluneAmbientSettings(brightness = 9f, autoDimAfterSeconds = 9_999).normalized()

        assertEquals(VeluneAmbientSettings.MIN_BRIGHTNESS, tooDark.brightness, 0.0001f)
        assertEquals(VeluneAmbientSettings.MIN_AUTO_DIM_SECONDS, tooDark.autoDimAfterSeconds)
        assertEquals(VeluneAmbientSettings.MAX_BRIGHTNESS, tooBright.brightness, 0.0001f)
        assertEquals(VeluneAmbientSettings.MAX_AUTO_DIM_SECONDS, tooBright.autoDimAfterSeconds)
        assertEquals(
            VeluneAmbientSettings.MAX_AUTO_DIM_SECONDS * 1_000L,
            tooBright.autoDimAfterMs
        )
    }

    @Test
    fun unknownStoredModeFallsBackToArtwork() {
        assertEquals(VeluneAmbientMode.Artwork, VeluneAmbientMode.from(null))
        assertEquals(VeluneAmbientMode.Artwork, VeluneAmbientMode.from("not-a-mode"))
        assertEquals(VeluneAmbientMode.Lyrics, VeluneAmbientMode.from("lyrics"))
        assertEquals(VeluneAmbientMode.Spotlight, VeluneAmbientMode.from("  SPOTLIGHT "))
        assertEquals(VeluneAmbientMode.Minimal, VeluneAmbientMode.from("minimal"))
    }

    @Test
    fun storedModeIdsStayStableForPersistence() {
        assertEquals(
            listOf("minimal", "artwork", "spotlight", "lyrics"),
            VeluneAmbientMode.entries.map { it.id }
        )
    }

    @Test
    fun artworkAndLyricUsageFollowTheSelectedMode() {
        val minimal = VeluneAmbientSettings(mode = VeluneAmbientMode.Minimal)
        val artwork = VeluneAmbientSettings(mode = VeluneAmbientMode.Artwork)
        val spotlight = VeluneAmbientSettings(mode = VeluneAmbientMode.Spotlight)
        val lyrics = VeluneAmbientSettings(mode = VeluneAmbientMode.Lyrics)

        assertFalse(minimal.usesArtwork)
        assertTrue(artwork.usesArtwork)
        assertTrue(spotlight.usesArtwork)
        assertFalse(lyrics.usesArtwork)

        assertFalse(minimal.usesLyricLine)
        assertTrue(artwork.usesLyricLine)
        assertTrue(lyrics.usesLyricLine)
        assertFalse(lyrics.copy(showLyrics = false).usesLyricLine)
    }

    @Test
    fun pixelShiftWalksABoundedPatternAndReturnsToTheOrigin() {
        val offsets = (0 until 12).map { ambientPixelShiftOffset(it) }

        offsets.forEach { (x, y) ->
            assertTrue(kotlin.math.abs(x) <= VeluneAmbientSettings.PIXEL_SHIFT_RANGE_DP)
            assertTrue(kotlin.math.abs(y) <= VeluneAmbientSettings.PIXEL_SHIFT_RANGE_DP)
        }
        assertEquals(0f to 0f, ambientPixelShiftOffset(0))
        assertEquals(offsets[0], offsets[6])
        assertNotEquals(offsets[0], offsets[1])
        assertEquals(0f to 0f, ambientPixelShiftOffset(-5))
        assertEquals(0f to 0f, ambientPixelShiftOffset(3, rangeDp = 0f))
    }
}
