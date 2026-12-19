package com.velune.app.ui.i18n

import com.velune.app.domain.VeluneLanguageCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VeluneHomeVideoStringsTest {

    @Test
    fun `every supported language has its own video shelf title`() {
        val english = VeluneStrings.forCode("en").homeVideoShelfTitle
        VeluneLanguageCatalog.selectableLanguages.forEach { language ->
            val title = VeluneStrings.forCode(language.code).homeVideoShelfTitle
            assertTrue(language.code, title.isNotBlank())
            if (language.code != "en") assertTrue(language.code, title != english || language.code in sharedWithEnglish)
        }
    }

    @Test
    fun `english and italian describe the shelf plainly`() {
        assertEquals("New music videos", VeluneStrings.forCode("en").homeVideoShelfTitle)
        assertEquals("Nuovi video musicali", VeluneStrings.forCode("it").homeVideoShelfTitle)
    }

    private val sharedWithEnglish = emptySet<String>()
}
