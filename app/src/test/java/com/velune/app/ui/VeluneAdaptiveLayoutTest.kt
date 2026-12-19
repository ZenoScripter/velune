package com.velune.app.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VeluneAdaptiveLayoutTest {

    @Test
    fun `phones stay compact and tablets become expanded`() {
        assertEquals(VeluneLayoutMode.Compact, resolveVeluneLayoutMode(392f, 850f))
        assertEquals(VeluneLayoutMode.Medium, resolveVeluneLayoutMode(673f, 841f))
        assertEquals(VeluneLayoutMode.Expanded, resolveVeluneLayoutMode(1280f, 800f))
    }

    @Test
    fun `an unfolded inner display crosses into medium`() {
        assertEquals(VeluneLayoutMode.Compact, resolveVeluneLayoutMode(374f, 819f))
        assertEquals(VeluneLayoutMode.Medium, resolveVeluneLayoutMode(674f, 841f))
    }

    @Test
    fun `a short landscape phone is treated as medium`() {
        assertEquals(VeluneLayoutMode.Medium, resolveVeluneLayoutMode(800f, 392f))
        assertEquals(VeluneLayoutMode.Expanded, resolveVeluneLayoutMode(850f, 392f))
    }

    @Test
    fun `the player splits into two panes only when it fits`() {
        assertEquals(VelunePlayerPane.Stacked, resolvePlayerPane(392f, 850f))
        assertEquals(VelunePlayerPane.Stacked, resolvePlayerPane(673f, 841f))
        assertEquals(VelunePlayerPane.SideBySide, resolvePlayerPane(1280f, 800f))
        assertEquals(VelunePlayerPane.SideBySide, resolvePlayerPane(850f, 392f))
    }

    @Test
    fun `a very short window keeps the stacked player`() {
        assertEquals(VelunePlayerPane.Stacked, resolvePlayerPane(900f, 300f))
    }

    @Test
    fun `only a short landscape window counts as compact landscape`() {
        assertTrue(isVeluneCompactLandscape(915f, 412f))
        assertTrue(isVeluneCompactLandscape(640f, 360f))
        assertFalse(isVeluneCompactLandscape(412f, 915f))
        assertFalse(isVeluneCompactLandscape(1280f, 800f))
        assertFalse(isVeluneCompactLandscape(841f, 673f))
        assertFalse(isVeluneCompactLandscape(400f, 400f))
        assertFalse(isVeluneCompactLandscape(915f, 0f))
    }

    @Test
    fun `video splits beside the controls only on a landscape phone`() {
        assertEquals(VelunePlayerPane.Stacked, resolveNowPlayingPane(412f, 915f, isVideoMode = true))
        assertEquals(VelunePlayerPane.SideBySide, resolveNowPlayingPane(915f, 412f, isVideoMode = true))
        assertEquals(VelunePlayerPane.Stacked, resolveNowPlayingPane(1280f, 800f, isVideoMode = true))
        assertEquals(VelunePlayerPane.Stacked, resolveNowPlayingPane(900f, 300f, isVideoMode = true))
    }

    @Test
    fun `audio keeps the existing pane resolution`() {
        listOf(392f to 850f, 673f to 841f, 1280f to 800f, 850f to 392f, 900f to 300f).forEach { (width, height) ->
            assertEquals(resolvePlayerPane(width, height), resolveNowPlayingPane(width, height, isVideoMode = false))
        }
    }

    @Test
    fun `landscape video earns a wider pane only when the controls keep room`() {
        assertEquals(1.5f, veluneCompactLandscapeVideoPaneWeight(915f), 0.0001f)
        assertEquals(1f, veluneCompactLandscapeVideoPaneWeight(640f), 0.0001f)
    }

    @Test
    fun `hero heights are capped by the viewport only in compact landscape`() {
        assertEquals(472f, veluneCompactLandscapeHeightDp(472f, 412f, 915f, 0.62f, 236f), 0.0001f)
        assertEquals(472f, veluneCompactLandscapeHeightDp(472f, 1280f, 800f, 0.62f, 236f), 0.0001f)
        assertEquals(412f * 0.62f, veluneCompactLandscapeHeightDp(472f, 915f, 412f, 0.62f, 236f), 0.0001f)
        assertEquals(236f, veluneCompactLandscapeHeightDp(472f, 600f, 300f, 0.62f, 236f), 0.0001f)
        assertEquals(200f, veluneCompactLandscapeHeightDp(200f, 915f, 412f, 0.62f, 236f), 0.0001f)
    }

    @Test
    fun `content widens with the window without becoming unbounded`() {
        assertEquals(560f, veluneContentMaxWidthDp(VeluneLayoutMode.Compact), 0.0001f)
        assertEquals(720f, veluneContentMaxWidthDp(VeluneLayoutMode.Medium), 0.0001f)
        assertEquals(1080f, veluneContentMaxWidthDp(VeluneLayoutMode.Expanded), 0.0001f)
    }

    @Test
    fun `the two pane artwork stays smaller than the stacked artwork`() {
        val sideBySide = velunePlayerArtworkMaxWidthDp(VelunePlayerPane.SideBySide, VeluneLayoutMode.Expanded)
        val stacked = velunePlayerArtworkMaxWidthDp(VelunePlayerPane.Stacked, VeluneLayoutMode.Expanded)
        assertTrue(sideBySide < stacked)
    }

    @Test
    fun `the mini player is unbounded on phones and capped on large screens`() {
        assertFalse(veluneMiniPlayerMaxWidthDp(VeluneLayoutMode.Compact).isFinite())
        assertEquals(640f, veluneMiniPlayerMaxWidthDp(VeluneLayoutMode.Medium), 0.0001f)
        assertEquals(760f, veluneMiniPlayerMaxWidthDp(VeluneLayoutMode.Expanded), 0.0001f)
    }

    @Test
    fun `gutters grow with the window`() {
        assertEquals(18f, veluneFoldAwareGutterDp(VeluneLayoutMode.Compact, compactPlayer = true), 0.0001f)
        assertEquals(22f, veluneFoldAwareGutterDp(VeluneLayoutMode.Compact, compactPlayer = false), 0.0001f)
        assertEquals(28f, veluneFoldAwareGutterDp(VeluneLayoutMode.Medium, compactPlayer = false), 0.0001f)
        assertEquals(34f, veluneFoldAwareGutterDp(VeluneLayoutMode.Expanded, compactPlayer = true), 0.0001f)
    }
}
