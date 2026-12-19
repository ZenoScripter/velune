package com.velune.app.data

import com.velune.app.domain.VeluneAmbientMode
import com.velune.app.domain.VeluneAmbientSettings
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

class BackupAmbientSettingsTest {

    @Test
    fun ambientSettingsRoundTripThroughBackupJson() {
        val settings = VeluneAmbientSettings(
            brightness = 0.72f,
            autoDim = false,
            autoDimAfterSeconds = 45,
            pixelShift = false,
            proximityBlackout = true,
            showLyrics = false,
            showCanvas = false,
            mode = VeluneAmbientMode.Spotlight,
            showClock = false,
            showTitle = false,
            showProgress = false,
            amoledBlack = false
        )

        val restored = backupAmbientSettingsFromJson(backupAmbientSettingsToJson(settings))

        assertEquals(settings, restored)
    }

    @Test
    fun nonFiniteBrightnessFallsBackToDefault() {
        val restored = backupAmbientSettingsFromJson(
            JSONObject().put("brightness", "NaN")
        )

        assertEquals(VeluneAmbientSettings().brightness, restored.brightness)
    }

    @Test
    fun missingAmbientSettingsUseCurrentDefaults() {
        assertEquals(VeluneAmbientSettings(), backupAmbientSettingsFromJson(null))
        assertEquals(VeluneAmbientSettings(), backupAmbientSettingsFromJson(JSONObject()))
    }
}
