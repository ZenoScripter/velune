package com.velune.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VeluneAudioPresetsTest {

    private val addedPresetIds = listOf(
        VeluneAudioPresets.ROCK,
        VeluneAudioPresets.POP,
        VeluneAudioPresets.ELECTRONIC,
        VeluneAudioPresets.JAZZ,
        VeluneAudioPresets.ACOUSTIC,
        VeluneAudioPresets.CLASSICAL,
        VeluneAudioPresets.AIRPODS_PRO,
        VeluneAudioPresets.SONY_XM4,
        VeluneAudioPresets.SONY_XM5,
        VeluneAudioPresets.SENNHEISER_HD600
    )

    @Test
    fun presetIdsAreUnique() {
        val ids = VeluneAudioPresets.presets.map { it.id }

        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun everyPresetKeepsTheTenBandContract() {
        VeluneAudioPresets.presets.forEach { preset ->
            assertEquals(preset.id, VeluneAudioPresets.bandCount, preset.levels.size)
        }
    }

    @Test
    fun addedPresetIdsResolveThroughCatalogHelpers() {
        addedPresetIds.forEach { id ->
            val preset = VeluneAudioPresets.preset(id)

            assertEquals(id, VeluneAudioPresets.normalizePreset(id))
            assertEquals(preset.levels, VeluneAudioPresets.levelsFor(id))
            assertEquals(preset.fallbackLabel, VeluneAudioPresets.labelFor(id))
            assertTrue(VeluneAudioPresets.labelFor(id).isNotBlank())
        }
    }
}
