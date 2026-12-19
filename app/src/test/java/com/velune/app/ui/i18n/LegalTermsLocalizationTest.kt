package com.velune.app.ui.i18n

import com.velune.app.domain.VeluneLanguageCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LegalTermsLocalizationTest {
    @Test
    fun termsAreRequiredUntilTheCurrentVersionIsAccepted() {
        assertTrue(legalTermsRequired(0))
        assertTrue(legalTermsRequired(LEGAL_TERMS_VERSION - 1))
        assertFalse(legalTermsRequired(LEGAL_TERMS_VERSION))
        assertFalse(legalTermsRequired(LEGAL_TERMS_VERSION + 1))
    }

    @Test
    fun everySelectableLanguageShipsTheCompleteTermsCopy() {
        val english = VeluneLegalTermsStrings.forCode("en")
        VeluneLanguageCatalog.selectableLanguages.forEach { language ->
            val copy = VeluneLegalTermsStrings.forCode(language.code)
            assertEquals(language.code, english.sections.size, copy.sections.size)
            listOf(copy.title, copy.subtitle, copy.summary, copy.acceptCheck, copy.acceptButton, copy.declineButton, copy.fullNotice)
                .forEach { assertTrue(language.code, it.isNotBlank()) }
            copy.sections.forEach { section ->
                assertTrue(language.code, section.title.isNotBlank())
                assertTrue(language.code, section.body.isNotBlank())
            }
        }
    }
}
