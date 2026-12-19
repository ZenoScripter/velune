package com.velune.app.ui.i18n

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VeluneLyricsFontStringsTest {
    @Test
    fun everySupportedLanguageHasItsOwnFontLibraryCopy() {
        val supportedCodes = VeluneStrings.all().map { it.code }.toSet()
        assertEquals(supportedCodes, lyricsFontLocalizationCodes())
        val english = lyricsFontLocalizationEntries("en")
        supportedCodes.forEach { code ->
            val entries = lyricsFontLocalizationEntries(code)
            assertEquals("Incomplete bundle for $code", lyricsFontKeys, entries.keys)
            assertTrue(entries.values.all { it.isNotBlank() })
            if (code != "en") assertNotEquals("English fallback for $code", english["lyricsFontsHint"], entries["lyricsFontsHint"])
        }
    }

    @Test
    fun stringsAreExposedThroughVeluneStrings() {
        assertEquals("I miei font", VeluneStrings.forCode("it").lyricsFontsTitle)
        assertEquals("我的字型", VeluneStrings.forCode("zh-Hant").lyricsFontsTitle)
        assertEquals("Huge", VeluneStrings.forCode("en").lyricsStudioSizeHuge)
    }
}
