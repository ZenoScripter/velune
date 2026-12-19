package com.velune.app.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QueuePrefetchPolicyTest {

    @Test
    fun `next track preload stays enabled by default`() {
        assertTrue(VeluneAudioSettings().preloadNextTrack)
        assertTrue(queuePrefetchAllowed(VeluneAudioSettings()))
    }

    @Test
    fun `disabling preload blocks the optional queue prefetch`() {
        assertFalse(queuePrefetchAllowed(VeluneAudioSettings(preloadNextTrack = false)))
    }

    @Test
    fun `preload stays independent from gapless`() {
        assertTrue(queuePrefetchAllowed(VeluneAudioSettings(gaplessEnabled = false)))
        assertFalse(queuePrefetchAllowed(VeluneAudioSettings(gaplessEnabled = true, preloadNextTrack = false)))
    }
}
