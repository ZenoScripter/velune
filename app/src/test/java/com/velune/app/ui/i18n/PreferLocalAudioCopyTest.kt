package com.velune.app.ui.i18n

import com.velune.app.domain.VeluneLanguageCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PreferLocalAudioCopyTest {

    @Test
    fun copyCoversEveryCatalogLanguage() {
        val catalog = VeluneLanguageCatalog.selectableLanguages.map { it.code }.toSet()
        assertEquals(catalog, preferLocalAudioLocalizationCodes())
        catalog.forEach { code ->
            val copy = preferLocalAudioCopy(code)
            listOf(copy.title, copy.subtitle, copy.permissionNeeded).forEach {
                assertTrue("$code has blank copy", it.isNotBlank())
            }
        }
    }
}
