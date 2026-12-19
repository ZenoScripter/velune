package com.velune.app.ui.i18n

import com.velune.app.domain.VeluneLanguageCatalog
import org.junit.Assert.*
import org.junit.Test

class RewindHealthLocalizationTest {
    @Test fun everySupportedLanguageHasEveryTextAndMatchingCoveragePlaceholder() {
        VeluneLanguageCatalog.selectableLanguages.map { it.code }.forEach { code ->
            val strings = VeluneStrings.forCode(code)
            MusicExperienceText.entries.forEach { text ->
                assertTrue("$code ${text.name}", strings.musicExperience(text).isNotBlank())
            }
            assertEquals(code, 1, strings.musicExperience(MusicExperienceText.Coverage).windowed(2).count { it == "%s" })
        }
    }
}
