package com.velune.app.feature.motion

import com.velune.app.domain.VeluneCanvasQuality
import com.velune.app.domain.VeluneCanvasSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MotionCanvasQualityPolicyTest {

    private val healthy = MotionCanvasConditions(
        unmetered = true,
        dataSaverActive = false,
        batterySaverActive = false,
        lowRamDevice = false
    )

    @Test
    fun `immersive auto preserves the main playback baseline`() {
        val profile = MotionCanvasQualityPolicy.profile(
            VeluneCanvasQuality.Auto,
            MotionCanvasSurface.Immersive,
            healthy
        )
        assertEquals(1_920, profile.maxDimensionPx)
        assertEquals(8_000_000, profile.maxBitrateBps)
        assertFalse(profile.forceHighestSupportedBitrate)
    }

    @Test
    fun `card auto preserves the main playback baseline`() {
        val profile = MotionCanvasQualityPolicy.profile(
            VeluneCanvasQuality.Auto,
            MotionCanvasSurface.Card,
            healthy
        )
        assertEquals(1_280, profile.maxDimensionPx)
        assertEquals(4_000_000, profile.maxBitrateBps)
        assertFalse(profile.forceHighestSupportedBitrate)
    }

    @Test
    fun `card stays more conservative than immersive at the same quality`() {
        val card = MotionCanvasQualityPolicy.profile(
            VeluneCanvasQuality.Auto,
            MotionCanvasSurface.Card,
            healthy
        )
        val immersive = MotionCanvasQualityPolicy.profile(
            VeluneCanvasQuality.Auto,
            MotionCanvasSurface.Immersive,
            healthy
        )
        assertTrue(card.maxDimensionPx < immersive.maxDimensionPx)
        assertTrue(card.maxBitrateBps < immersive.maxBitrateBps)
    }

    @Test
    fun `high quality raises the immersive ceiling above auto`() {
        val auto = MotionCanvasQualityPolicy.profile(
            VeluneCanvasQuality.Auto,
            MotionCanvasSurface.Immersive,
            healthy
        )
        val high = MotionCanvasQualityPolicy.profile(
            VeluneCanvasQuality.High,
            MotionCanvasSurface.Immersive,
            healthy
        )
        assertTrue(high.maxDimensionPx > auto.maxDimensionPx)
        assertTrue(high.maxBitrateBps > auto.maxBitrateBps)
        assertTrue(high.forceHighestSupportedBitrate)
    }

    @Test
    fun `auto falls back to data saver on a metered network`() {
        val profile = MotionCanvasQualityPolicy.profile(
            VeluneCanvasQuality.Auto,
            MotionCanvasSurface.Immersive,
            healthy.copy(unmetered = false)
        )
        assertEquals(720, profile.maxDimensionPx)
        assertFalse(profile.forceHighestSupportedBitrate)
    }

    @Test
    fun `high is capped to the auto tier on a metered network`() {
        val metered = MotionCanvasQualityPolicy.profile(
            VeluneCanvasQuality.High,
            MotionCanvasSurface.Immersive,
            healthy.copy(unmetered = false)
        )
        val auto = MotionCanvasQualityPolicy.profile(
            VeluneCanvasQuality.Auto,
            MotionCanvasSurface.Immersive,
            healthy
        )
        assertEquals(auto, metered)
    }

    @Test
    fun `battery saver forces the data saver tier even when high is requested`() {
        assertEquals(
            VeluneCanvasQuality.DataSaver,
            MotionCanvasQualityPolicy.effectiveQuality(
                VeluneCanvasQuality.High,
                healthy.copy(batterySaverActive = true)
            )
        )
    }

    @Test
    fun `low ram devices force the data saver tier`() {
        assertEquals(
            VeluneCanvasQuality.DataSaver,
            MotionCanvasQualityPolicy.effectiveQuality(
                VeluneCanvasQuality.High,
                healthy.copy(lowRamDevice = true)
            )
        )
    }

    @Test
    fun `android data saver forces the data saver tier`() {
        assertEquals(
            VeluneCanvasQuality.DataSaver,
            MotionCanvasQualityPolicy.effectiveQuality(
                VeluneCanvasQuality.High,
                healthy.copy(dataSaverActive = true)
            )
        )
    }

    @Test
    fun `unknown stored quality falls back to auto`() {
        assertEquals(VeluneCanvasQuality.Auto, VeluneCanvasQuality.from("ultra"))
        assertEquals(VeluneCanvasQuality.High, VeluneCanvasQuality.from("high"))
    }

    @Test
    fun `auto source keeps the configured provider order`() {
        val order = listOf("community-canvas", "apple-motion", "tidal-video-cover")
        assertEquals(order, motionArtworkProviderOrder(order, VeluneCanvasSource.Auto))
    }

    @Test
    fun `forced source restricts resolution to that provider`() {
        val order = listOf("community-canvas", "apple-motion", "tidal-video-cover")
        assertEquals(listOf("apple-motion"), motionArtworkProviderOrder(order, VeluneCanvasSource.Apple))
        assertEquals(listOf("tidal-video-cover"), motionArtworkProviderOrder(order, VeluneCanvasSource.Tidal))
        assertEquals(listOf("community-canvas"), motionArtworkProviderOrder(order, VeluneCanvasSource.Community))
    }

    @Test
    fun `forced source that is not configured resolves to no provider`() {
        assertEquals(emptyList<String>(), motionArtworkProviderOrder(listOf("community-canvas"), VeluneCanvasSource.Apple))
    }

    @Test
    fun `cache keys are namespaced per forced source`() {
        assertEquals("abc", motionArtworkCacheKey("abc", VeluneCanvasSource.Auto))
        assertEquals("abc#apple", motionArtworkCacheKey("abc", VeluneCanvasSource.Apple))
        assertEquals("abc#tidal", motionArtworkCacheKey("abc", VeluneCanvasSource.Tidal))
    }

    @Test
    fun `unknown stored source falls back to auto`() {
        assertEquals(VeluneCanvasSource.Auto, VeluneCanvasSource.from(""))
        assertEquals(VeluneCanvasSource.Community, VeluneCanvasSource.from("community"))
    }
}
