package com.velune.app.viewmodel

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeVideoPlaybackIntentTest {
    @Test
    fun explicitVideoPlaybackModeEnablesVideoAndClearsPendingSwitch() {
        val state = VeluneUiState(isVideoMode = false, pendingVideoMode = false)

        val updated = state.withExplicitPlaybackMode(videoMode = true)

        assertTrue(updated.isVideoMode)
        assertNull(updated.pendingVideoMode)
    }

    @Test
    fun explicitAudioPlaybackModeLeavesVideoAndClearsPendingSwitch() {
        val state = VeluneUiState(isVideoMode = true, pendingVideoMode = true)

        val updated = state.withExplicitPlaybackMode(videoMode = false)

        assertFalse(updated.isVideoMode)
        assertNull(updated.pendingVideoMode)
    }

    @Test
    fun settledPlaybackModeDoesNotPublishANewState() {
        val videoState = VeluneUiState(isVideoMode = true, pendingVideoMode = null)
        val audioState = VeluneUiState(isVideoMode = false, pendingVideoMode = null)

        assertSame(videoState, videoState.withExplicitPlaybackMode(videoMode = true))
        assertSame(audioState, audioState.withExplicitPlaybackMode(videoMode = false))
    }
}
