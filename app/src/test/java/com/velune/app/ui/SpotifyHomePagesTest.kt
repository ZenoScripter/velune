package com.velune.app.ui

import com.velune.app.domain.Track
import com.velune.app.ui.i18n.VeluneSpotifyHomeStrings
import com.velune.app.viewmodel.VeluneUiState
import com.velune.app.viewmodel.searchProjection
import org.junit.Assert.*
import org.junit.Test

class SpotifyHomePagesTest {
    @Test
    fun musicTabRemainsAvailableWithoutSavedStations() {
        assertTrue(SpotifyHomeFilter.Music in SpotifyHomeFilter.available(emptyList()))
    }

    @Test
    fun nativeVideoModeInvalidatesSearchPreviewProjection() {
        val state = VeluneUiState()
        assertNotEquals(searchProjection(state), searchProjection(state.copy(isVideoMode = true)))
    }

    @Test
    fun homePromptsHaveCopyForEverySupportedLanguage() {
        val codes = listOf("en", "it", "es", "fr", "de", "pt", "nl", "pl", "ru", "uk", "ja", "ko", "zh", "zh-Hant", "ar", "ro", "sq", "bg", "el", "sv", "da", "cs", "sk", "bn", "kk", "sr", "hr", "hu", "fi", "et", "nb", "ca", "tr", "fa", "hi", "id", "ms", "vi", "th", "fil", "he")
        codes.forEach { code ->
            val copy = VeluneSpotifyHomeStrings.forCode(code)
            assertTrue(code, listOf(copy.popularRadio, copy.popularAlbums, copy.popularArtists, copy.latestReleases, copy.betterRecommendations, copy.chooseDescription, copy.chooseArtists).all(String::isNotBlank))
        }
    }
}
