package com.velune.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VeluneExperienceSettingsTest {
    @Test
    fun interfaceSettingsClampGestureValues() {
        val normalized = VeluneInterfaceSettings(
            doubleTapSeekSeconds = 120,
            longPressSpeed = 8f
        ).normalized()

        assertEquals(30, normalized.doubleTapSeekSeconds)
        assertEquals(3f, normalized.longPressSpeed)
    }

    @Test
    fun gestureActionsRestoreCaseInsensitivelyAndRejectUnknownValuesSafely() {
        assertEquals(PlayerDoubleTapAction.PlayPause, PlayerDoubleTapAction.from("playpause"))
        assertEquals(PlayerLongPressAction.Queue, PlayerLongPressAction.from("QUEUE"))
        assertEquals(PlayerVerticalSwipeAction.Volume, PlayerVerticalSwipeAction.from("volume"))
        assertEquals(PlayerDoubleTapAction.Seek, PlayerDoubleTapAction.from("unknown"))
        assertEquals(PlayerLongPressAction.Speed, PlayerLongPressAction.from("unknown"))
        assertEquals(PlayerVerticalSwipeAction.BrightnessAndVolume, PlayerVerticalSwipeAction.from("unknown"))
    }

    @Test
    fun downloadSettingsClampConcurrency() {
        assertEquals(1, VeluneDownloadSettings(maxConcurrentDownloads = 0).normalized().maxConcurrentDownloads)
        assertEquals(4, VeluneDownloadSettings(maxConcurrentDownloads = 12).normalized().maxConcurrentDownloads)
    }

    @Test
    fun downloadSettingsNormalizeDestinationTreeUri() {
        val normalized = VeluneDownloadSettings(
            destinationTreeUri = "  content://com.android.externalstorage.documents/tree/1234-5678%3AMusic  "
        ).normalized()

        assertEquals(
            "content://com.android.externalstorage.documents/tree/1234-5678%3AMusic",
            normalized.destinationTreeUri
        )
        assertEquals("", VeluneDownloadSettings().normalized().destinationTreeUri)
    }

    @Test
    fun downloadPresetsSelectIndependentOfflineQuality() {
        assertEquals("High", VeluneDownloadSettings(preset = VeluneDownloadPreset.HighQuality).resolverAudioQuality)
        assertEquals("Low", VeluneDownloadSettings(preset = VeluneDownloadPreset.DataSaver).resolverAudioQuality)
        assertEquals(null, VeluneDownloadSettings(preset = VeluneDownloadPreset.Automatic).resolverAudioQuality)
    }

    @Test
    fun downloadProfilesPersistPresetAndRequestedQuality() {
        val automatic = VeluneDownloadSettings(preset = VeluneDownloadPreset.Automatic)
        val high = VeluneDownloadSettings(preset = VeluneDownloadPreset.HighQuality)
        val saver = VeluneDownloadSettings(preset = VeluneDownloadPreset.DataSaver)

        assertEquals("Automatic", automatic.storedPresetKey)
        assertEquals("Medium", automatic.storedQualityKey("Medium"))
        assertEquals("Auto", automatic.storedQualityKey())
        assertEquals("HighQuality", high.storedPresetKey)
        assertEquals("High", high.storedQualityKey("Medium"))
        assertEquals("DataSaver", saver.storedPresetKey)
        assertEquals("Low", saver.storedQualityKey("Medium"))
    }

    @Test
    fun duplicatePolicyHonorsSkipExistingSetting() {
        val downloaded = setOf("track-1")

        assertTrue(VeluneDownloadSettings(skipExisting = true).shouldSkipExistingDownload("track-1", downloaded))
        assertFalse(VeluneDownloadSettings(skipExisting = false).shouldSkipExistingDownload("track-1", downloaded))
        assertFalse(VeluneDownloadSettings(skipExisting = true).shouldSkipExistingDownload("", downloaded))
        assertFalse(VeluneDownloadSettings(skipExisting = true).shouldSkipExistingDownload("track-2", downloaded))
    }

    @Test
    fun downloadSettingsNormalizeRateAndParallelism() {
        val invalid = VeluneDownloadSettings(maxRateKbps = 777).normalized()
        val dataSaver = VeluneDownloadSettings(preset = VeluneDownloadPreset.DataSaver).normalized()
        val highQuality = VeluneDownloadSettings(preset = VeluneDownloadPreset.HighQuality, maxRateKbps = 4096).normalized()

        assertEquals(0, invalid.maxRateKbps)
        assertEquals(0, dataSaver.effectiveRateKbps)
        assertEquals(16, dataSaver.maxParallelFragments)
        assertEquals(4096, highQuality.effectiveRateKbps)
        assertEquals(24, highQuality.maxParallelFragments)
    }
}
