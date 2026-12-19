package com.velune.app.ui.theme

import com.velune.app.domain.*
import com.velune.app.ui.playerContrastRatio
import com.velune.app.ui.player.playerSheetColor
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.materialkolor.hct.Hct
import org.junit.After
import org.junit.Assert.*
import org.junit.Test

class PrismThemeTest {
    @After fun restore() { VeluneThemeController.apply(VeluneThemes.VELUNE_AURA) }

    @Test fun appearancesHaveReadableContent() {
        listOf(PrismAppearance.Night, PrismAppearance.Light).forEach { appearance ->
            val p = prismPalette(PrismSettings(appearance = appearance))
            listOf(p.black, p.ink, p.panel, p.panelSoft).forEach { surface ->
                assertTrue("Text $appearance", playerContrastRatio(p.text, surface) >= 4.5f)
                assertTrue("Secondary $appearance", playerContrastRatio(p.muted, surface) >= 4.5f)
                assertTrue("Accent $appearance", playerContrastRatio(p.cyan, surface) >= 3f)
            }
            val scheme = veluneColorScheme(p)
            assertTrue(playerContrastRatio(scheme.primary, scheme.onPrimary) >= 4.5f)
        }
    }

    @Test fun nightIsDeepBlackWithFixedRaspberryAccentAndNoBlue() {
        val night = prismPalette()
        assertEquals(Color.Black, night.black)
        listOf(PrismAppearance.Night, PrismAppearance.Light).forEach { appearance ->
            val p = prismPalette(PrismSettings(appearance = appearance))
            listOf(p.cyan, p.blue, p.violet, p.pink, p.orange).forEach { accent ->
                val hue = Hct.fromInt(accent.toArgb()).hue
                assertTrue("Accent hue $hue $appearance", hue !in 180.0..300.0)
            }
            assertEquals(p, prismPalette(PrismSettings(appearance = appearance)))
        }
    }

    @Test fun torqueBandAndAccentStayReadableForAnyCover() {
        val covers = listOf(0xFFFFFF00, 0xFF0000FF, 0xFF00FF00, 0xFF222222, 0xFFFFFFFF, 0xFF8B5A2B, 0xFFFF0000)
        covers.forEach { cover ->
            val p = torquePalette(TorqueSettings(TorqueAccent.Cover), cover.toInt())
            assertTrue("Band $cover", playerContrastRatio(Color.White, p.blue) >= 3f)
            listOf(p.black, p.ink, p.panel, p.panelSoft).forEach { surface ->
                assertTrue("Accent $cover", playerContrastRatio(p.cyan, surface) >= 3f)
                assertTrue("Text $cover", playerContrastRatio(p.text, surface) >= 4.5f)
                assertTrue("Muted $cover", playerContrastRatio(p.muted, surface) >= 4.5f)
            }
        }
    }

    @Test fun torqueFallsBackToRedAndRedIgnoresCover() {
        assertEquals(Color(TorqueRed), torquePalette().blue)
        assertEquals(torquePalette(TorqueSettings(TorqueAccent.Red), 0xFF00FF00.toInt()), torquePalette(TorqueSettings(TorqueAccent.Red)))
        VeluneThemeController.apply(VeluneThemes.FROST, skin = VeluneSkin.Torque)
        assertTrue(VeluneIsTorque)
        assertTrue(VeluneIsPrism)
        assertTrue(VeluneSkinManagesLayout)
    }

    @Test fun ivoryDefaultsToLightAndKeepsInkReadableInBothAppearances() {
        assertTrue(ivoryPalette().isLight)
        assertFalse(ivoryPalette(IvorySettings(IvoryAppearance.Dark)).isLight)
        assertTrue(ivoryPalette(IvorySettings(IvoryAppearance.Automatic), systemDark = false).isLight)
        assertFalse(ivoryPalette(IvorySettings(IvoryAppearance.Automatic), systemDark = true).isLight)
        IvoryAppearance.entries.forEach { appearance ->
            val p = ivoryPalette(IvorySettings(appearance), systemDark = true)
            assertTrue(playerContrastRatio(p.text, p.black) >= 7f)
            assertTrue(playerContrastRatio(p.muted, p.black) >= 4.5f)
            assertTrue(playerContrastRatio(p.black, p.blue) >= 7f)
        }
        VeluneThemeController.apply(VeluneThemes.FROST, skin = VeluneSkin.Ivory)
        assertTrue(VeluneIsIvory)
        assertTrue(VeluneIsPrism)
        assertFalse(VeluneIsTorque)
        assertTrue(VeluneSkinManagesLayout)
    }

    @Test fun spotifyStyleIsDarkWithOneGreenAccentAndReadableSurfaces() {
        val p = spotifyPalette()
        assertFalse(p.isLight)
        assertEquals(SpotifyDesign.green, p.cyan)
        listOf(p.black, p.ink, p.panel, p.panelSoft).forEach { surface ->
            assertTrue(playerContrastRatio(p.text, surface) >= 7f)
            assertTrue(playerContrastRatio(p.muted, surface) >= 4.5f)
        }
        val scheme = veluneColorScheme(p)
        assertTrue(playerContrastRatio(scheme.primary, scheme.onPrimary) >= 7f)
        listOf(Color(0xFFFFE4E1), Color(0xFF101010), Color(0xFF1ED760), Color(0xFF3050F0)).forEach { cover ->
            listOf(SpotifyDesign.miniSurface(cover), SpotifyDesign.heroSurface(cover)).forEach { surface ->
                assertTrue(playerContrastRatio(Color.White, surface) >= 4.5f)
            }
            val lyrics = SpotifyDesign.lyricsSurface(cover)
            assertTrue(playerContrastRatio(Color.White, lyrics) >= 3f)
            assertTrue(playerContrastRatio(Color.Black, lyrics) >= 3f)
        }
        VeluneThemeController.apply(VeluneThemes.FROST, skin = VeluneSkin.SpotifyStyle)
        assertTrue(VeluneIsSpotify)
        assertTrue(VeluneIsPrism)
        assertFalse(VeluneIsIvory)
        assertTrue(VeluneSkinManagesLayout)
        assertEquals(VeluneSkin.SpotifyStyle, VeluneSkin.from(VeluneSkin.SpotifyStyle.name))
    }

    @Test fun playerSheetsKeepReadableContentInBothAppearances() {
        listOf(PrismAppearance.Light, PrismAppearance.Night).forEach { appearance ->
            val settings = PrismSettings(appearance = appearance)
            VeluneThemeController.apply(VeluneThemes.COSMIC, skin = VeluneSkin.Prism, prism = settings)
            val surfaces = prismPlayerSurfaces(VeluneActivePalette)
            assertTrue(playerContrastRatio(surfaces.content, playerSheetColor(surfaces)) >= 4.5f)
            assertTrue(playerContrastRatio(surfaces.contentMuted, playerSheetColor(surfaces)) >= 4.5f)
        }
    }

    @Test fun automaticFollowsSystemAndNightDoesNot() {
        assertTrue(prismPalette(PrismSettings(appearance = PrismAppearance.Automatic), systemDark = false).isLight)
        assertFalse(prismPalette(PrismSettings(appearance = PrismAppearance.Automatic), systemDark = true).isLight)
        assertFalse(prismPalette(systemDark = false).isLight)
    }

    @Test fun switchingSkinsRestoresDefaultAndNocturneExactly() {
        VeluneThemeController.apply(VeluneThemes.FROST, accentOverride = 0xFF3355AA.toInt())
        val saved = VeluneActivePalette
        VeluneThemeController.apply(VeluneThemes.FROST, skin = VeluneSkin.Prism)
        assertTrue(VeluneSkinManagesLayout)
        assertTrue(VeluneIsPrism)
        VeluneThemeController.apply(VeluneThemes.FROST, skin = VeluneSkin.Nocturne78)
        assertEquals(Nocturne78Palette, VeluneActivePalette)
        assertFalse(VeluneIsPrism)
        VeluneThemeController.apply(VeluneThemes.FROST, accentOverride = 0xFF3355AA.toInt())
        assertEquals(saved, VeluneActivePalette)
        assertFalse(VeluneSkinManagesLayout)
    }

    @Test fun projectedDockSettingsKeepSavedCustomizationIntact() {
        val mini = VeluneMiniPlayerStudioSettings()
        val nav = VeluneNavigationStudioSettings()
        assertEquals(mini.activeTuning().controls, prismMiniSettings(mini).activeTuning().controls)
        assertEquals(nav.activeTuning().order, prismNavSettings(nav).activeTuning().order)
        assertEquals(nav.activeTuning().hidden, prismNavSettings(nav).activeTuning().hidden)
        assertEquals(VeluneMiniPlayerStudioSettings(), mini)
        assertEquals(VeluneNavigationStudioSettings(), nav)
    }

    @Test fun switchingSkinsUpdatesMiniPlayerCornerAfterDesignerNormalization() {
        val saved = VeluneMiniPlayerStudioSettings()
        VeluneThemeController.apply(VeluneThemes.COSMIC, skin = VeluneSkin.Prism)
        assertEquals(20, skinMiniPlayerCorner(prismMiniSettings(saved).activeTuning()).value.toInt())
        VeluneThemeController.apply(VeluneThemes.COSMIC, skin = VeluneSkin.Torque)
        assertEquals(2, skinMiniPlayerCorner(prismMiniSettings(saved).activeTuning()).value.toInt())
        VeluneThemeController.apply(VeluneThemes.COSMIC, skin = VeluneSkin.Prism)
        assertEquals(20, skinMiniPlayerCorner(prismMiniSettings(saved).activeTuning()).value.toInt())
        VeluneThemeController.apply(VeluneThemes.COSMIC, skin = VeluneSkin.Nocturne78)
        val nocturneTuning = nocturneMiniSettings(saved).activeTuning()
        assertEquals(10, skinMiniPlayerCorner(nocturneTuning).value.toInt())
        VeluneThemeController.apply(VeluneThemes.COSMIC, skin = VeluneSkin.Default)
        assertEquals(saved.activeTuning().cornerDp, skinMiniPlayerCorner(saved.activeTuning()).value.toInt())
        assertEquals(VeluneMiniPlayerStudioSettings(), saved)
    }
}
