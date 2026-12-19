package com.velune.app.ui.i18n

import com.velune.app.domain.VeluneLanguageCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class SpectrumLocalizationTest {
    @Test
    fun everyCatalogLanguageHasCompleteSpectrumCopy() {
        val catalog = VeluneLanguageCatalog.selectableLanguages.map { it.code }.toSet()
        assertEquals(catalog, spectrumCompleteLocalizationCodes())
        assertEquals(spectrumLocalizationCodes(), spectrumCompleteLocalizationCodes())
    }

    @Test
    fun localizedCopyIsUsedInsteadOfEnglish() {
        val english = VeluneStrings.forCode("en").spectrumCopy
        val italian = VeluneStrings.forCode("it").spectrumCopy
        val russian = VeluneStrings.forCode("ru").spectrumCopy
        assertEquals("Visualizer", english[SpectrumText.Title])
        assertEquals("Visualizzatore", italian[SpectrumText.Title])
        assertEquals("Визуализатор", russian[SpectrumText.Title])
        assertNotEquals(english[SpectrumText.LatencyDesc], italian[SpectrumText.LatencyDesc])
    }
}
