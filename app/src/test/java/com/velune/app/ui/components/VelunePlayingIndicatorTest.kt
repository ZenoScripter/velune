package com.velune.app.ui.components

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VelunePlayingIndicatorTest {

    @Test
    fun `indicator animates only during active playback with motion enabled`() {
        assertTrue(playingIndicatorAnimates(playing = true, animationsEnabled = true))
        assertFalse(playingIndicatorAnimates(playing = false, animationsEnabled = true))
        assertFalse(playingIndicatorAnimates(playing = true, animationsEnabled = false))
    }
}
