package com.velune.app.ui.i18n

import com.velune.app.domain.VeluneLanguageCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetStudioLocalizationTest {
    @Test
    fun everySupportedLanguageShipsCompleteWidgetStudioCopy() {
        val catalogCodes = VeluneLanguageCatalog.selectableLanguages.map { it.code }.toSet()
        assertEquals(catalogCodes, widgetStudioLocalizationCodes())
        assertTrue(widgetStudioIncompleteLocalizationCodes().toString(), widgetStudioIncompleteLocalizationCodes().isEmpty())
    }

    @Test
    fun translatedLanguagesDoNotFallBackToEnglish() {
        val english = VeluneStrings.forCode("en").widgetStudioCopy
        VeluneStrings.all().filter { it.code != "en" }.forEach { strings ->
            val copy = strings.widgetStudioCopy
            assertNotEquals(strings.code, english[WidgetStudioText.Intro], copy[WidgetStudioText.Intro])
            assertNotEquals(strings.code, english[WidgetStudioText.ProgressRefreshHint], copy[WidgetStudioText.ProgressRefreshHint])
        }
    }
}
