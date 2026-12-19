package com.velune.app.ui.tv

import android.view.View
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito.mock

class VeluneTvFocusStackTest {
    private val stack = VeluneTvFocusStack(mock(View::class.java))

    @Test
    fun aHigherLayerKeepsFocusWhenALowerOneOpensLater() {
        val terms = VeluneTvFocusLayer(100f)
        val onboarding = VeluneTvFocusLayer()
        stack.openBase(VeluneTvFocusLayer(Float.NEGATIVE_INFINITY))
        stack.open(terms)
        stack.open(onboarding)
        assertSame(terms, stack.top)
        stack.close(terms)
        assertSame(onboarding, stack.top)
    }

    @Test
    fun thePlayerShownOverAnOpenAlbumTakesTheFocus() {
        val album = VeluneTvFocusLayer(40f)
        val player = VeluneTvFocusLayer(PlayerAboveDetailZ)
        stack.open(album)
        stack.open(player)
        assertSame(player, stack.top)
        assertFalse(stack.admits(album))
        val queue = VeluneTvFocusLayer(PlayerAboveDetailZ)
        stack.open(queue)
        assertSame(queue, stack.top)
        stack.close(queue)
        assertSame(player, stack.top)
        val lyrics = VeluneTvFocusLayer(PlayerAboveDetailZ)
        val lyricsStudio = VeluneTvFocusLayer(PlayerAboveDetailZ)
        stack.open(lyrics)
        stack.open(lyricsStudio)
        assertSame(lyricsStudio, stack.top)
    }

    @Test
    fun theQueueShortcutFromLyricsStudioOverAnAlbumLandsOnTheQueue() {
        val album = VeluneTvFocusLayer(40f)
        val player = VeluneTvFocusLayer(PlayerAboveDetailZ)
        val lyricsStudio = VeluneTvFocusLayer(PlayerAboveDetailZ)
        stack.open(album)
        stack.open(player)
        stack.open(lyricsStudio)
        assertSame(lyricsStudio, stack.top)
        stack.close(lyricsStudio)
        val queue = VeluneTvFocusLayer(PlayerAboveDetailZ)
        stack.open(queue)
        assertSame(queue, stack.top)
        assertFalse(stack.admits(album))
        assertFalse(stack.admits(lyricsStudio))
    }

    @Test
    fun theLyricsShortcutFromAutoMixStudioOverAnAlbumLandsOnTheLyrics() {
        val album = VeluneTvFocusLayer(40f)
        val player = VeluneTvFocusLayer(PlayerAboveDetailZ)
        val autoMixStudio = VeluneTvFocusLayer(PlayerAboveDetailZ)
        stack.open(album)
        stack.open(player)
        stack.open(autoMixStudio)
        stack.close(autoMixStudio)
        val lyrics = VeluneTvFocusLayer(PlayerAboveDetailZ)
        stack.open(lyrics)
        assertSame(lyrics, stack.top)
        assertFalse(stack.admits(album))
    }

    @Test
    fun layersOnTheSameLevelFollowOpeningOrder() {
        val settings = VeluneTvFocusLayer()
        val lyrics = VeluneTvFocusLayer()
        stack.open(settings)
        stack.open(lyrics)
        assertSame(lyrics, stack.top)
    }

    @Test
    fun theBaseLayerStaysBelowEveryOverlay() {
        val base = VeluneTvFocusLayer(Float.NEGATIVE_INFINITY)
        val queue = VeluneTvFocusLayer()
        stack.open(queue)
        stack.openBase(base)
        assertSame(queue, stack.top)
        stack.close(queue)
        assertSame(base, stack.top)
    }

    @Test
    fun aNestedOverlayAdmitsOnlyTheLayersThatContainIt() {
        val player = VeluneTvFocusLayer()
        val settings = VeluneTvFocusLayer()
        val picker = VeluneTvFocusLayer().apply { parent = settings }
        stack.open(player)
        stack.open(settings)
        assertTrue(stack.admits(settings))
        stack.open(picker)
        assertTrue(stack.admits(picker))
        assertTrue(stack.admits(settings))
        assertFalse(stack.admits(player))
        stack.close(picker)
        assertFalse(stack.admits(picker))
        assertTrue(stack.admits(settings))
    }
}
