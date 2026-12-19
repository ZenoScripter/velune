package com.velune.app.ui.theme

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VeluneThemeControllerTest {

    @Test
    fun amoledPaletteDoesNotImplicitlyEnablePureBlackMode() {
        try {
            VeluneThemeController.apply(VeluneThemes.AMOLED, pureBlack = false)
            assertFalse(VeluneIsPureBlack)

            VeluneThemeController.apply(VeluneThemes.AMOLED, pureBlack = true)
            assertTrue(VeluneIsPureBlack)

            VeluneThemeController.apply(VeluneThemes.MINIMAL_WHITE, pureBlack = true)
            assertFalse(VeluneIsPureBlack)
        } finally {
            VeluneThemeController.apply(VeluneThemes.COSMIC, pureBlack = false)
        }
    }
}
