package com.velune.app.feature.motion

import com.velune.app.domain.VeluneCanvasSource
import com.velune.app.domain.VeluneInterfaceSettings
import com.velune.app.viewmodel.shouldRefreshMotionArtworkOwnership
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MotionArtworkFallbackPolicyTest {
    @Test
    fun appleAndTidalMissesOrFailuresContinueTheAutoChain() {
        assertTrue(shouldContinueMotionArtworkFallback(MotionArtworkProviderResult.NoMatch))
        assertTrue(shouldContinueMotionArtworkFallback(MotionArtworkProviderResult.Failed()))
        assertTrue(shouldContinueMotionArtworkFallback(MotionArtworkProviderResult.Found(emptyList())))
        assertFalse(shouldContinueMotionArtworkFallback(MotionArtworkProviderResult.Found(listOf(candidate()))))
    }

    @Test
    fun wifiOnlyTransitionResetsMotionArtworkOwnershipAndPolicyBlocksPublish() {
        val initial = VeluneInterfaceSettings()

        assertTrue(shouldRefreshMotionArtworkOwnership(initial, initial.copy(motionArtworkWifiOnly = true)))
        assertTrue(shouldRefreshMotionArtworkOwnership(initial, initial.copy(canvasSource = VeluneCanvasSource.Tidal)))
        assertFalse(shouldRefreshMotionArtworkOwnership(initial, initial))
        assertFalse(shouldPublishMotionArtwork(false))
        assertTrue(shouldPublishMotionArtwork(true))
    }

    private fun candidate() = MotionArtworkCandidate(
        provider = "apple-motion",
        scope = MotionArtworkScope.TRACK,
        identity = MotionTrackIdentity(
            title = "Track",
            artists = listOf("Artist"),
            album = "Album",
            durationMs = 180_000L,
            isrc = "",
            upc = "",
            year = "",
            trackId = "track",
            albumId = "album"
        ),
        url = "https://example.invalid/video.mp4",
        mimeType = "video/mp4",
        expiresAtMs = Long.MAX_VALUE
    )
}
