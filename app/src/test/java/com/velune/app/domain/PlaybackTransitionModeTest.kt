package com.velune.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackTransitionModeTest {
    @Test
    fun defaultsReadAsGaplessWithAutoMixOff() {
        val settings = VeluneAudioSettings()
        assertEquals(PlaybackTransitionMode.GAPLESS, settings.transitionMode)
        assertFalse(settings.autoMixEnabled)
    }

    @Test
    fun existingCrossfadeUsersKeepTheirMode() {
        assertEquals(PlaybackTransitionMode.CROSSFADE, VeluneAudioSettings(crossfadeSeconds = 8).transitionMode)
        assertEquals(PlaybackTransitionMode.OFF, VeluneAudioSettings(gaplessEnabled = false, crossfadeSeconds = 8).transitionMode)
    }

    @Test
    fun everyModeRoundTrips() {
        PlaybackTransitionMode.entries.forEach { mode ->
            assertEquals(mode, VeluneAudioSettings(crossfadeSeconds = 4).withTransitionMode(mode).transitionMode)
            assertEquals(mode, VeluneAudioSettings().withTransitionMode(mode).transitionMode)
        }
    }

    @Test
    fun crossfadeKeepsChosenLengthAndAutoMixKeepsFallbackSettings() {
        assertEquals(9, VeluneAudioSettings(crossfadeSeconds = 9).withTransitionMode(PlaybackTransitionMode.CROSSFADE).crossfadeSeconds)
        assertEquals(6, VeluneAudioSettings().withTransitionMode(PlaybackTransitionMode.CROSSFADE).crossfadeSeconds)
        val autoMix = VeluneAudioSettings(crossfadeSeconds = 9, djSoftMode = true).withTransitionMode(PlaybackTransitionMode.AUTOMIX)
        assertTrue(autoMix.autoMixEnabled)
        assertEquals(9, autoMix.crossfadeSeconds)
        assertTrue(autoMix.djSoftMode)
        assertEquals(PlaybackTransitionMode.CROSSFADE, autoMix.withTransitionMode(PlaybackTransitionMode.CROSSFADE).transitionMode)
    }
}
