package com.velune.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.velune.app.domain.VeluneSkin
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Nocturne78Test {
    @After
    fun restoreDefault() {
        VeluneThemeController.apply(VeluneThemes.VELUNE_AURA)
    }

    @Test
    fun fixedSkinIgnoresArtworkAccentPureBlackAndLightPalette() {
        VeluneThemeController.apply(
            presetId = VeluneThemes.MINIMAL_WHITE,
            coverAccentStart = 0xFFFF0000.toInt(), coverAccentEnd = 0xFF00FF00.toInt(),
            pureBlack = true, accentOverride = 0xFF0000FF.toInt(), skin = VeluneSkin.Nocturne78
        )
        assertEquals(Nocturne78Palette, VeluneActivePalette)
        assertFalse(VeluneActivePalette.isLight)
        assertEquals(Color.Black, VeluneInk)
    }

    @Test
    fun returningToDefaultRestoresTheSelectedPaletteAndAccent() {
        val accent = 0xFF60A5FA.toInt()
        VeluneThemeController.apply(VeluneThemes.FROST, accentOverride = accent)
        val original = VeluneActivePalette
        VeluneThemeController.apply(VeluneThemes.FROST, accentOverride = accent, skin = VeluneSkin.Nocturne78)
        assertTrue(VeluneIsNocturne)
        VeluneThemeController.apply(VeluneThemes.FROST, accentOverride = accent, skin = VeluneSkin.Default)
        assertEquals(original, VeluneActivePalette)
        assertFalse(VeluneIsNocturne)
    }

    @Test
    fun textAndInteractiveColorsMeetContrastOnAllNocturneSurfaces() {
        val p = Nocturne78Palette
        val surfaces = listOf(p.black, p.ink, p.panel, p.panelSoft, Nocturne78Design.variant)
        surfaces.forEach { surface ->
            listOf(p.text, p.muted, p.cyan).forEach { foreground ->
                val contrast = (foreground.luminance() + 0.05f) / (surface.luminance() + 0.05f)
                assertTrue("Contrast $contrast on $surface", contrast >= 4.5f)
            }
        }
        val scheme = veluneColorScheme(p)
        assertTrue((scheme.primary.luminance() + 0.05f) / (scheme.onPrimary.luminance() + 0.05f) >= 4.5f)
    }

    @Test
    fun missingOrUnknownSkinUsesDefault() {
        assertEquals(VeluneSkin.Default, VeluneSkin.from(""))
        assertEquals(VeluneSkin.Default, VeluneSkin.from("future_skin"))
    }
}
