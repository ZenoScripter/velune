package com.velune.app.nexus.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VelunePlaybackCoordinatorTest {
    private val coordinator = VelunePlaybackCoordinator()

    @Test
    fun naturalEndIsAlwaysCompletionEvenWithStalePosition() {
        val signal = coordinator.classify(
            VelunePlaybackSnapshot("track", positionMs = 70_000L, durationMs = 100_000L, ended = true),
            VeluneTransitionReason.AUTO_ADVANCE
        )
        assertTrue(signal is VelunePlaybackSignal.Completed)
        assertEquals(1.0, (signal as VelunePlaybackSignal.Completed).completionRatio, 0.0)
    }

    @Test
    fun manualEarlyTransitionIsSkip() {
        val signal = coordinator.classify(
            VelunePlaybackSnapshot("track", positionMs = 10_000L, durationMs = 100_000L),
            VeluneTransitionReason.USER_NEXT
        )
        assertTrue(signal is VelunePlaybackSignal.Skipped)
    }

    @Test
    fun incompleteAutomaticTransitionIsNeutral() {
        val signal = coordinator.classify(
            VelunePlaybackSnapshot("track", positionMs = 20_000L, durationMs = 100_000L),
            VeluneTransitionReason.AUTO_ADVANCE
        )
        assertTrue(signal is VelunePlaybackSignal.Transitioned)
    }

    @Test
    fun repeatIsNotLearnedAsSkip() {
        val signal = coordinator.classify(
            VelunePlaybackSnapshot("track", positionMs = 100_000L, durationMs = 100_000L),
            VeluneTransitionReason.REPEAT
        )
        assertTrue(signal is VelunePlaybackSignal.Replayed)
    }
}
