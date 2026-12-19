package com.velune.app.data

import com.velune.app.domain.VeluneAudioSettings
import com.velune.app.domain.VeluneBackupSettings
import com.velune.app.domain.VeluneDownloadSettings
import com.velune.app.domain.VeluneInterfaceSettings
import org.junit.Assert.assertEquals
import org.junit.Test

class VelunePreferencesJamDisplayNameTest {

    @Test
    fun normalizeJamDisplayNameTrimsAndEnforcesMaxLength() {
        assertEquals("Luca", normalizeJamDisplayName("  Luca  "))
        assertEquals(32, normalizeJamDisplayName("a".repeat(50)).length)
        assertEquals("a".repeat(32), normalizeJamDisplayName("a".repeat(50)))
        assertEquals("", normalizeJamDisplayName("   "))
    }

    @Test
    fun preferencesSnapshotIncludesJamDisplayName() {
        val snapshot = VelunePreferencesSnapshot(
            onboarded = true,
            tastes = emptySet(),
            userName = "TestUser",
            languageCode = "en",
            animationsEnabled = true,
            motionArtworkEnabled = true,
            dynamicColor = true,
            sponsorBlock = true,
            skipSilence = false,
            audioQuality = "Auto",
            dismissedUpdateVersion = "",
            lastTrack = null,
            lastPositionMs = 0L,
            recentSearches = emptyList(),
            personalOrbitTracks = emptyList(),
            audioNormalization = false,
            lyricsTranslationEnabled = false,
            themePreset = "apple_music",
            audioSettings = VeluneAudioSettings(),
            interfaceSettings = VeluneInterfaceSettings(),
            downloadSettings = VeluneDownloadSettings(),
            backupSettings = VeluneBackupSettings(),
            jamDisplayName = "DJ Luca"
        )
        assertEquals("DJ Luca", snapshot.jamDisplayName)
    }
}
