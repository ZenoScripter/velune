package com.velune.app.ui

import com.velune.app.ui.i18n.VeluneStrings
import com.velune.app.ui.i18n.jamQrKeys
import com.velune.app.ui.i18n.jamQrLocalizationEntries
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JamQrLocalizationTest {
    @Test
    fun everyLanguageResolvesQrActionsWithAnIntentionalEnglishFallback() {
        VeluneStrings.all().forEach { strings ->
            assertTrue(strings.entryKeys.containsAll(jamQrKeys))
            jamQrKeys.forEach { assertTrue(strings.value(it).isNotBlank()) }
        }
        assertEquals(jamQrLocalizationEntries("en"), jamQrLocalizationEntries("unknown"))
    }
}
