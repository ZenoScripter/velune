package com.velune.app.ui.i18n

import com.velune.app.domain.VeluneLanguageCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsSearchLocalizationTest {
    @Test
    fun everyCatalogLanguageShipsSettingsSearchCopy() {
        val codes = VeluneLanguageCatalog.selectableLanguages.map { it.code }.toSet()
        assertEquals(codes, settingsSearchLocalizationCodes())
        VeluneStrings.all().forEach { strings ->
            assertTrue(strings.code, strings.settingsSearchPlaceholder.isNotBlank())
            assertTrue(strings.code, strings.settingsSearchEmpty.isNotBlank())
        }
    }

    @Test
    fun nonEnglishLanguagesDoNotFallBackToEnglish() {
        val english = VeluneStrings.forCode("en")
        VeluneStrings.all().filterNot { it.code == "en" }.forEach { strings ->
            assertNotEquals(strings.code, english.settingsSearchPlaceholder, strings.settingsSearchPlaceholder)
            assertNotEquals(strings.code, english.settingsSearchEmpty, strings.settingsSearchEmpty)
        }
    }

    @Test
    fun englishAndItalianCopyMatchTheProductWording() {
        assertEquals("Search settings", VeluneStrings.forCode("en").settingsSearchPlaceholder)
        assertEquals("No settings found", VeluneStrings.forCode("en").settingsSearchEmpty)
        assertEquals("Cerca nelle impostazioni", VeluneStrings.forCode("it").settingsSearchPlaceholder)
        assertEquals("Nessuna impostazione trovata", VeluneStrings.forCode("it").settingsSearchEmpty)
    }
}
