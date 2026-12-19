package com.velune.app.ui

import com.velune.app.ui.i18n.VeluneStrings
import com.velune.app.ui.i18n.relayKeys
import com.velune.app.ui.i18n.relayLocalizationEntries
import com.velune.app.ui.i18n.relayText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RelayLocalizationTest {
    @Test
    fun everyLanguageResolvesRelayStringsWithAnIntentionalEnglishFallback() {
        VeluneStrings.all().forEach { strings ->
            assertTrue(strings.entryKeys.containsAll(relayKeys))
            relayKeys.forEach { assertTrue(strings.value(it).isNotBlank()) }
        }
        assertEquals(relayLocalizationEntries("en"), relayLocalizationEntries("unknown"))
    }

    @Test
    fun placeholdersSurviveTranslation() {
        VeluneStrings.all().forEach { strings ->
            assertTrue(strings.value("relayPlayingOn").contains("{device}"))
            assertTrue(strings.value("relayNoticeSkipped").contains("{count}"))
        }
        assertEquals("Playing on Desk", relayText(relayLocalizationEntries("en").getValue("relayPlayingOn"), device = "Desk"))
    }
}
