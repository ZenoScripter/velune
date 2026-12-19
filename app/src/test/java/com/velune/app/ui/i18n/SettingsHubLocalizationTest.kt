package com.velune.app.ui.i18n

import com.velune.app.domain.VeluneLanguageCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsHubLocalizationTest {
    @Test
    fun everySupportedLanguageShipsCompleteSettingsHubCopy() {
        val catalogCodes = VeluneLanguageCatalog.selectableLanguages.map { it.code }.toSet()
        assertEquals(catalogCodes, settingsHubLocalizationCodes())
        assertTrue(settingsHubIncompleteLocalizationCodes().toString(), settingsHubIncompleteLocalizationCodes().isEmpty())
    }

    @Test
    fun brazilianPortugueseShipsItsOwnCompleteCopy() {
        val brazil = VeluneStrings.forCode("pt-BR").settingsHubCopy
        val portugal = VeluneStrings.forCode("pt").settingsHubCopy
        assertEquals("Quando baixar", brazil[SettingsHubText.WhenToDownload])
        assertNotEquals(portugal[SettingsHubText.WhenToDownload], brazil[SettingsHubText.WhenToDownload])
    }

    @Test
    fun translatedLanguagesDoNotFallBackToEnglishGroupTitles() {
        val english = VeluneStrings.forCode("en").settingsHubCopy
        VeluneStrings.all().filter { it.code != "en" }.forEach { strings ->
            assertNotEquals(strings.code, english[SettingsHubText.StudiosHint], strings.settingsHubCopy[SettingsHubText.StudiosHint])
        }
    }
}
