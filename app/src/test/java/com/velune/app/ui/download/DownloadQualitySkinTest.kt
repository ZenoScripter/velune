package com.velune.app.ui.download

import com.velune.app.domain.VeluneLanguageCatalog
import com.velune.app.domain.VeluneSkin
import com.velune.app.ui.i18n.VeluneDownloadQualityStrings
import com.velune.app.ui.theme.VeluneThemeController
import com.velune.app.ui.theme.VeluneThemes
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DownloadQualitySkinTest {
    @After
    fun restoreDefault() {
        VeluneThemeController.apply(VeluneThemes.VELUNE_AURA)
    }

    @Test
    fun everySkinHasAnExpectedPickerPresentation() {
        val expected = mapOf(
            VeluneSkin.Default to DownloadQualitySkin.Expressive,
            VeluneSkin.Nocturne78 to DownloadQualitySkin.Nocturne,
            VeluneSkin.Prism to DownloadQualitySkin.Prism,
            VeluneSkin.Torque to DownloadQualitySkin.Torque,
            VeluneSkin.Ivory to DownloadQualitySkin.Ivory,
            VeluneSkin.SpotifyStyle to DownloadQualitySkin.Spotify,
            VeluneSkin.AppleMusicStyle to DownloadQualitySkin.Apple,
            VeluneSkin.YouTubeMusicStyle to DownloadQualitySkin.YouTube,
            VeluneSkin.QobuzStyle to DownloadQualitySkin.Prism,
            VeluneSkin.Atelier to DownloadQualitySkin.Prism,
            VeluneSkin.Mono to DownloadQualitySkin.Prism
        )
        assertEquals(VeluneSkin.entries.toSet(), expected.keys)
        expected.forEach { (skin, presentation) ->
            VeluneThemeController.apply(VeluneThemes.VELUNE_AURA, skin = skin)
            assertEquals(skin.name, presentation, activeDownloadQualitySkin())
        }
    }

    @Test
    fun everyLanguageHasCompletePickerCopy() {
        VeluneLanguageCatalog.languages.forEach { language ->
            val copy = VeluneDownloadQualityStrings.forCode(language.code)
            listOf(
                copy.title, copy.checking, copy.checkingMore, copy.hiResLossless, copy.lossless, copy.high,
                copy.standard, copy.compact, copy.compressed, copy.best, copy.unavailableTitle, copy.unavailableBody,
                copy.errorTitle, copy.errorBody, copy.retry, copy.qualityLost
            ).forEach { assertTrue(language.code, it.isNotBlank()) }
        }
    }
}
