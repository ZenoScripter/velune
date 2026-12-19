package com.velune.app.data

import com.velune.app.domain.VeluneAudioSettings
import com.velune.app.domain.PlaybackBufferMode
import com.velune.app.domain.PlaybackBufferSettings
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

class PlaybackBufferBackupTest {
    @Test
    fun customBufferRoundTripsThroughBackup() {
        val configured = PlaybackBufferSettings(
            mode = PlaybackBufferMode.CUSTOM,
            minBufferSeconds = 8f,
            maxBufferSeconds = 32f,
            playbackBufferSeconds = 0.7f,
            rebufferSeconds = 1.6f
        )

        val restored = backupAudioSettingsFromJson(
            backupAudioSettingsToJson(VeluneAudioSettings(playbackBuffer = configured))
        )

        assertEquals(configured, restored.playbackBuffer)
    }

    @Test
    fun legacyBackupDefaultsToAutomatic() {
        assertEquals(
            PlaybackBufferMode.AUTOMATIC,
            backupAudioSettingsFromJson(JSONObject()).playbackBuffer.mode
        )
    }
}
