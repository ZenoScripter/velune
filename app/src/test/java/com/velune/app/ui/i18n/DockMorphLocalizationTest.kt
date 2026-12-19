package com.velune.app.ui.i18n

import com.velune.app.domain.VeluneLanguageCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DockMorphLocalizationTest {
    @Test
    fun everySupportedLanguageHasItsOwnDockMorphCopy() {
        val codes = VeluneLanguageCatalog.selectableLanguages.map { it.code }.toSet()
        assertEquals(47, codes.size)
        val english = VeluneStrings.forCode("en").dockMorph()
        codes.forEach { code ->
            val copy = VeluneStrings.forCode(code).dockMorph()
            assertTrue(code, listOf(copy.title, copy.subtitle, copy.tide, copy.merge, copy.mergeSubtitle, copy.off).all { it.isNotBlank() })
            if (code != "en") {
                assertNotEquals(code, english.subtitle, copy.subtitle)
                assertNotEquals(code, english.mergeSubtitle, copy.mergeSubtitle)
            }
        }
    }
}
