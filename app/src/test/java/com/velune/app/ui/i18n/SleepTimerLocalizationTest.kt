package com.velune.app.ui.i18n

import com.velune.app.domain.VeluneLanguageCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SleepTimerLocalizationTest {
    @Test
    fun everySelectableLanguageShipsItsOwnSleepTimerCopy() {
        val selectable = VeluneLanguageCatalog.selectableLanguages.map { it.code }.toSet()
        assertTrue((selectable - sleepTimerLocalizationCodes()).toString(), sleepTimerLocalizationCodes().containsAll(selectable))
    }

    @Test
    fun sleepSheetUsesTranslatedCopy() {
        val english = VeluneStrings.forCode("en").systemPlayerCopy()
        val russian = VeluneStrings.forCode("ru").systemPlayerCopy()
        assertEquals("Выберите, когда остановить музыку", russian.sleepChooseDuration)
        assertEquals("мин", russian.sleepMinuteUnit)
        assertEquals("+15 мин", russian.sleepAddFifteen)
        assertNotEquals(english.sleepActive, russian.sleepActive)
        assertEquals("Escolha quando a música deve parar", VeluneStrings.forCode("pt-BR").systemPlayerCopy().sleepChooseDuration)
    }
}
