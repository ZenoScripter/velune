package com.velune.app.ui.i18n

import com.velune.app.domain.VeluneLanguageCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VisualCraftLocalizationTest {
    @Test
    fun everySupportedLanguageShipsCompleteCopy() {
        val catalogCodes = VeluneLanguageCatalog.selectableLanguages.map { it.code }.toSet()
        assertEquals(catalogCodes, visualCraftLocalizationCodes())
        assertTrue(visualCraftIncompleteLocalizationCodes().toString(), visualCraftIncompleteLocalizationCodes().isEmpty())
    }

    @Test
    fun translatedLanguagesDoNotFallBackToEnglish() {
        val english = VeluneStrings.forCode("en").visualCraftCopy
        VeluneStrings.all().filter { it.code != "en" }.forEach { strings ->
            val copy = strings.visualCraftCopy
            assertNotEquals(strings.code, english[VisualCraftText.ArtworkCropSubtitle], copy[VisualCraftText.ArtworkCropSubtitle])
            assertNotEquals(strings.code, english[VisualCraftText.WallpaperColorsUnavailable], copy[VisualCraftText.WallpaperColorsUnavailable])
        }
    }
}
