package com.velune.app.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VeluneThemeStudioTest {

    @Test
    fun curatedPresetsLeadTheCatalogWithoutLosingLegacyThemes() {
        val ids = VeluneThemes.presets.map { it.id }

        assertEquals(
            listOf(
                VeluneThemes.VELUNE_AURA,
                VeluneThemes.COVER_FLOW,
                VeluneThemes.AMOLED,
                VeluneThemes.FROST,
                VeluneThemes.OCEAN,
                VeluneThemes.EMBER
            ),
            ids.take(6)
        )
        listOf(
            VeluneThemes.COSMIC,
            VeluneThemes.NEON_CYAN,
            VeluneThemes.PURPLE_GLASS,
            VeluneThemes.MINIMAL_WHITE,
            VeluneThemes.MOOD_FLOW
        ).forEach { legacy ->
            assertTrue("Missing legacy preset $legacy", legacy in ids)
        }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun storedPresetIdsStillResolveAfterTheCatalogGrew() {
        VeluneThemes.presets.forEach { preset ->
            assertEquals(preset.id, VeluneThemes.byId(preset.id).id)
            assertEquals(preset.id, VeluneThemes.normalize(preset.id))
        }
        assertEquals(VeluneThemes.VELUNE_AURA, VeluneThemes.byId("apple_music").id)
        assertEquals(VeluneThemes.VELUNE_AURA, VeluneThemes.byId("").id)
        assertEquals(VeluneThemes.VELUNE_AURA, VeluneThemes.byId("removed_theme").id)
    }

    @Test
    fun newPresetsKeepReadableForegroundAndDistinctSurfaces() {
        listOf(VeluneThemes.frost, VeluneThemes.ocean, VeluneThemes.ember).forEach { palette ->
            assertNotEquals(palette.black, palette.panel)
            assertNotEquals(palette.panel, palette.panelSoft)
            assertTrue(
                "Insufficient text contrast in ${palette.id}",
                luminanceGap(palette.text, palette.black) > 0.4f
            )
            assertTrue(
                "Muted text too close to the surface in ${palette.id}",
                luminanceGap(palette.muted, palette.panel) > 0.1f
            )
        }
        assertTrue(VeluneThemes.frost.isLight)
        assertFalse(VeluneThemes.ocean.isLight)
        assertFalse(VeluneThemes.ember.isLight)
    }

    @Test
    fun accentOverrideOnlyRetintsAccentRoles() {
        val base = VeluneThemes.ocean
        val accent = Color(0xFFFF375F)
        val tinted = VeluneThemeController.withAccent(base, accent)

        assertEquals(base.black, tinted.black)
        assertEquals(base.panel, tinted.panel)
        assertEquals(base.text, tinted.text)
        assertEquals(base.muted, tinted.muted)
        assertEquals(accent, tinted.blue)
        assertEquals(accent, tinted.pink)
        assertNotEquals(base.cyan, tinted.cyan)
    }

    @Test
    fun accentOverrideStaysReadableOnLightAndDarkPresets() {
        val accent = Color(0xFF64D2FF)
        val onDark = VeluneThemeController.withAccent(VeluneThemes.ocean, accent)
        val onLight = VeluneThemeController.withAccent(VeluneThemes.frost, accent)

        assertTrue(luminance(onDark.cyan) > luminance(accent))
        assertTrue(luminance(onLight.cyan) < luminance(accent))
    }

    @Test
    fun pureBlackOnlyDarkensDarkPresets() {
        val dark = VeluneThemeController.asPureBlack(VeluneThemes.ember)
        assertEquals(Color.Black, dark.black)
        assertEquals(Color.Black, dark.ink)
        assertEquals(VeluneThemes.ember.text, dark.text)

        val light = VeluneThemeController.asPureBlack(VeluneThemes.frost)
        assertEquals(VeluneThemes.frost, light)
    }

    @Test
    fun studioPreviewMirrorsTheResolvedPalette() {
        val plain = themeStudioPaletteFor(VeluneThemes.OCEAN, accent = 0, pureBlack = false)
        assertEquals(VeluneThemes.ocean.black, plain.background)
        assertEquals(VeluneThemes.ocean.panel, plain.surface)
        assertEquals(VeluneThemes.ocean.cyan, plain.accent)
        assertEquals(VeluneThemes.ocean.black, plain.onAccent)

        val accentValue = 0xFFBF5AF2.toInt()
        val accented = themeStudioPaletteFor(VeluneThemes.OCEAN, accentValue, pureBlack = false)
        assertNotEquals(plain.accent, accented.accent)
        assertEquals(plain.background, accented.background)

        val blackened = themeStudioPaletteFor(VeluneThemes.OCEAN, accent = 0, pureBlack = true)
        assertEquals(Color.Black, blackened.background)

        val light = themeStudioPaletteFor(VeluneThemes.FROST, accent = 0, pureBlack = true)
        assertEquals(VeluneThemes.frost.black, light.background)
        assertEquals(Color.White, light.onAccent)
    }

    @Test
    fun accentPaletteIsBoundedAndOpaque() {
        assertEquals(VeluneThemeAccents.size, VeluneThemeAccents.toSet().size)
        assertTrue(VeluneThemeAccents.size <= 12)
        VeluneThemeAccents.forEach { value ->
            assertEquals(1f, Color(value).alpha, 0.0001f)
            assertTrue(value != 0)
        }
    }

    private fun luminance(color: Color): Float =
        0.2126f * color.red + 0.7152f * color.green + 0.0722f * color.blue

    private fun luminanceGap(first: Color, second: Color): Float =
        kotlin.math.abs(luminance(first) - luminance(second))
}
