package com.velune.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class VeluneFontPresetTest {

    @Test
    fun parsesPresetNamesIgnoringCaseAndWhitespace() {
        assertEquals(VeluneFontPreset.Manrope, VeluneFontPreset.from("  manROPE "))
        assertEquals(VeluneFontPreset.Montserrat, VeluneFontPreset.from("Montserrat"))
    }

    @Test
    fun unknownPresetFallsBackToOutfit() {
        assertEquals(VeluneFontPreset.Outfit, VeluneFontPreset.from("not-a-font"))
    }

    @Test
    fun systemPresetIsLanguageNeutralAndNeedsNoGoogleFont() {
        assertEquals("System", VeluneFontPreset.System.displayName)
        assertEquals(null, VeluneFontPreset.System.googleFontName)
    }
}
