package com.velune.app.domain

import com.velune.app.ui.i18n.VeluneStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VeluneContentLocalesTest {
    @Test
    fun everySupportedLanguageHasDistinctArtistSuggestions() {
        VeluneLanguageCatalog.languages.forEach { language ->
            val suggestions = VeluneContentLocales.artistSuggestions(language.code)
            assertTrue(suggestions.size >= 10)
            assertEquals(suggestions.size, suggestions.map(::artistIdentityKey).distinct().size)
            assertTrue(suggestions.all { it.isNotBlank() })
        }
    }

    @Test
    fun nonItalianLanguagesDoNotReuseItalianSuggestions() {
        val italian = VeluneContentLocales.artistSuggestions("it").map(::artistIdentityKey).toSet()
        VeluneLanguageCatalog.languages
            .filterNot { it.code == "it" }
            .forEach { language ->
                val localized = VeluneContentLocales.artistSuggestions(language.code).map(::artistIdentityKey).toSet()
                assertTrue(italian.intersect(localized).isEmpty())
            }
    }

    @Test
    fun everySupportedLanguageResolvesToAnExplicitChartRegion() {
        val regionIds = ChartsCatalog.regions.map { it.id }.toSet()
        VeluneLanguageCatalog.languages.forEach { language ->
            val locale = VeluneContentLocales.forLanguage(language.code)
            assertTrue("Missing chart region for ${language.code}: ${locale.chartRegionId}", locale.chartRegionId in regionIds)
            assertEquals(locale.chartRegionId, ChartsCatalog.defaultRegionForLanguage(language.code).id)
        }
    }

    @Test
    fun initialChartRegionFollowsUiLanguage() {
        assertEquals("it", ChartsCatalog.defaultRegionForLanguage("it").id)
        assertEquals("it", ChartsCatalog.defaultRegionForLanguage("it-IT").id)
        assertEquals("pt", ChartsCatalog.defaultRegionForLanguage("pt").id)
        assertEquals(VeluneContentLocales.forLanguage("ja").chartRegionId, ChartsCatalog.defaultRegionForLanguage("ja").id)
    }

    @Test
    fun animeJpopExploreZoneDoesNotReusePartyQuery() {
        listOf("en", "ja", "zh", "ko").forEach { code ->
            val strings = VeluneStrings.forCode(code)
            val locale = VeluneContentLocales.forLanguage(code)
            val zone = ExploreCatalog.getZones(strings).first { it.id == "anime-jpop" }
            assertFalse("Anime/J-pop should not reuse party query for $code", zone.query == locale.queryForTaste("party"))
            assertTrue("Anime/J-pop query should remain explicit for $code", zone.query.contains("J-POP", ignoreCase = true))
        }
    }

    @Test
    fun exploreMoodCatalogHasCompletePairsForEverySupportedLanguage() {
        VeluneLanguageCatalog.languages.forEach { language ->
            val strings = VeluneStrings.forCode(language.code)
            val moods = ExploreCatalog.getZones(strings)
                .filterNot { it.id == ExploreCatalog.NEW_RELEASES_ZONE_ID }

            assertEquals("Uneven mood grid for ${language.code}", 0, moods.size % 2)
            assertEquals("Duplicate mood for ${language.code}", moods.size, moods.map { it.id }.distinct().size)
            assertEquals(
                "Afrobeats label for ${language.code}",
                strings.exploreAfrobeats,
                moods.single { it.id == "afrobeats" }.label
            )
            assertTrue("Empty Afrobeats label for ${language.code}", strings.exploreAfrobeats.isNotBlank())
        }
    }

    @Test
    fun majorAsianLanguagesUseLocalizedDiscoveryData() {
        assertEquals("jp", VeluneContentLocales.forLanguage("ja-JP").chartRegionId)
        assertEquals("kr", VeluneContentLocales.forLanguage("ko-KR").chartRegionId)
        assertEquals("in", VeluneContentLocales.forLanguage("hi-IN").chartRegionId)
        assertEquals("id", VeluneContentLocales.forLanguage("in-ID").chartRegionId)
        assertEquals("vn", VeluneContentLocales.forLanguage("vi-VN").chartRegionId)
        assertEquals("th", VeluneContentLocales.forLanguage("th-TH").chartRegionId)
        assertEquals("ph", VeluneContentLocales.forLanguage("fil-PH").chartRegionId)
        assertEquals("ph", VeluneContentLocales.forLanguage("tl-PH").chartRegionId)
        assertEquals("il", VeluneContentLocales.forLanguage("he-IL").chartRegionId)
        assertEquals("il", VeluneContentLocales.forLanguage("iw-IL").chartRegionId)
        assertTrue(VeluneContentLocales.artistSuggestions("ja").contains("YOASOBI"))
        assertTrue(VeluneContentLocales.artistSuggestions("ko").contains("BTS"))
        assertTrue(VeluneContentLocales.artistSuggestions("vi").contains("Sơn Tùng M-TP"))
        assertTrue(VeluneContentLocales.artistSuggestions("fil").contains("Cup of Joe"))
        assertTrue(VeluneContentLocales.artistSuggestions("he").contains("נועה קירל"))
    }

    @Test
    fun artistSuggestionMatchingUsesNormalizedLanguageAndPrimaryArtist() {
        assertTrue(VeluneContentLocales.isArtistSuggestionForLanguage("Bad Bunny feat. Feid", "es-MX"))
        assertTrue(VeluneContentLocales.isArtistSuggestionForLanguage("周杰伦", "zh-CN"))
        assertTrue(VeluneContentLocales.isArtistSuggestionForLanguage("MiyaGi & Andy Panda", "ru-RU"))
        assertFalse(VeluneContentLocales.isArtistSuggestionForLanguage("Sfera Ebbasta", "fr-FR"))
    }
}
