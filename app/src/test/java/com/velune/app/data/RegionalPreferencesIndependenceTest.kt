package com.velune.app.data

import com.velune.app.domain.ChartsCatalog
import com.velune.app.domain.VeluneContentLocales
import com.velune.app.domain.VeluneLanguageCatalog
import com.velune.app.domain.VeluneMusicRegion
import com.velune.app.ui.i18n.VeluneRegionalStrings
import com.velune.app.ui.regional.preferredAudioLanguageOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RegionalPreferencesIndependenceTest {
    @Test
    fun blankAndAutomaticAliasesNormalizeToAutomatic() {
        listOf(null, "", "   ", "auto", "AUTO", "original", "Default", "-", "_").forEach { value ->
            assertEquals("", AudioLanguageIntelligence.normalizeLanguage(value))
        }
    }

    @Test
    fun languageCodesNormalizeToLowercaseCanonicalTags() {
        assertEquals("it", AudioLanguageIntelligence.normalizeLanguage(" IT "))
        assertEquals("pt-br", AudioLanguageIntelligence.normalizeLanguage("pt_BR"))
        assertEquals("zh-hant", AudioLanguageIntelligence.normalizeLanguage("zh-Hant"))
        assertEquals("he", AudioLanguageIntelligence.normalizeLanguage("iw"))
        assertEquals("id", AudioLanguageIntelligence.normalizeLanguage("in"))
        assertEquals("fil", AudioLanguageIntelligence.normalizeLanguage("tl"))
    }

    @Test
    fun everySelectableAudioLanguageRoundTripsThroughStoredValue() {
        VeluneLanguageCatalog.selectableLanguages.forEach { language ->
            val stored = AudioLanguageIntelligence.normalizeLanguage(language.code)

            assertEquals(stored, AudioLanguageIntelligence.normalizeLanguage(stored))
            assertEquals(language, preferredAudioLanguageOption(stored))
        }
    }

    @Test
    fun audioLanguageOptionKeepsAutomaticAndUnknownValuesDistinct() {
        assertNull(preferredAudioLanguageOption(""))
        assertNull(preferredAudioLanguageOption("xx"))
        assertEquals("en", preferredAudioLanguageOption("en-US")?.code)
    }

    @Test
    fun explicitRegionKeepsCountryWhileInterfaceLanguageChanges() {
        val russian = VeluneContentLocales.catalogLocale("ru")
        val inItaly = VeluneContentLocales.withMusicRegion(russian, "it")

        assertEquals(russian.hl, inItaly.hl)
        assertEquals("IT", inItaly.gl)
        assertEquals("it", inItaly.chartRegionId)
        assertEquals("it", ChartsCatalog.regionAfterLanguageChange("it", "it", "en", "ru").id)
    }

    @Test
    fun changingTheUiLanguageResetsTheTop50CountryEvenAfterManualSelection() {
        assertEquals("us", ChartsCatalog.regionAfterLanguageChange("it", "it", "it", "en", followNewLanguage = true).id)
        assertEquals("br", ChartsCatalog.regionAfterLanguageChange("it", "it", "en", "pt-BR", followNewLanguage = true).id)
    }

    @Test
    fun automaticRegionFollowsLanguage() {
        val russian = VeluneContentLocales.catalogLocale("ru")

        assertEquals(russian, VeluneContentLocales.withMusicRegion(russian, VeluneMusicRegion.AUTO))
        assertEquals(
            ChartsCatalog.defaultRegionForLanguage("ru").id,
            ChartsCatalog.regionAfterLanguageChange(
                storedRegionId = VeluneMusicRegion.AUTO,
                currentRegionId = ChartsCatalog.defaultRegionForLanguage("en").id,
                previousLanguageCode = "en",
                languageCode = "ru"
            ).id
        )
    }

    @Test
    fun regionalCopyIsTranslatedForEverySelectableLanguage() {
        val english = VeluneRegionalStrings.forCode("en")

        assertEquals(
            VeluneLanguageCatalog.selectableLanguages.map { it.code }.toSet(),
            VeluneRegionalStrings.localizedCodes
        )
        VeluneLanguageCatalog.selectableLanguages
            .filter { it.code != "en" }
            .forEach { language ->
                val copy = VeluneRegionalStrings.forCode(language.code)

                assertNotEquals(language.code, english.audioLanguageTitle, copy.audioLanguageTitle)
                assertNotEquals(language.code, english.fallbackNote, copy.fallbackNote)
                assertTrue(language.code, copy.automaticBody.isNotBlank())
            }
    }
}
