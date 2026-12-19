package com.velune.app.diagnostics

import com.velune.app.data.backupInterfaceSettingsFromJson
import com.velune.app.data.backupInterfaceSettingsToJson
import com.velune.app.domain.FloatingNavSide
import com.velune.app.domain.VeluneFloatingNavSettings
import com.velune.app.domain.VeluneInterfaceSettings
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FloatingNavSettingsTest {
    @Test fun defaultsAreOffOnTheRightAtTheDefaultAnchor() {
        val defaults = VeluneInterfaceSettings().floatingNav
        assertFalse(defaults.enabled)
        assertEquals(FloatingNavSide.Right, defaults.side)
        assertEquals(0.42f, defaults.anchor, 0f)
        assertFalse(defaults.hideBottomBar)
    }

    @Test fun normalizedClampsAnchorAndReplacesNonFiniteValues() {
        assertEquals(1f, VeluneFloatingNavSettings(anchor = 1.7f).normalized().anchor, 0f)
        assertEquals(0f, VeluneFloatingNavSettings(anchor = -0.3f).normalized().anchor, 0f)
        assertEquals(VeluneFloatingNavSettings.DEFAULT_ANCHOR, VeluneFloatingNavSettings(anchor = Float.NaN).normalized().anchor, 0f)
        assertEquals(
            1f,
            VeluneInterfaceSettings(floatingNav = VeluneFloatingNavSettings(anchor = 1.7f)).normalized().floatingNav.anchor,
            0f
        )
    }

    @Test fun sideParsesStorageIdsAndFallsBackToRight() {
        assertEquals(FloatingNavSide.Left, FloatingNavSide.from("left"))
        assertEquals(FloatingNavSide.Right, FloatingNavSide.from("right"))
        assertEquals(FloatingNavSide.Right, FloatingNavSide.from("middle"))
        assertEquals(FloatingNavSide.Right, FloatingNavSide.from(null))
    }

    @Test fun backupRoundTripKeepsFloatingNavAndLegacyBackupsUseDefaults() {
        val original = VeluneInterfaceSettings(
            floatingNav = VeluneFloatingNavSettings(enabled = true, side = FloatingNavSide.Left, anchor = 0.8f, hideBottomBar = true)
        )
        val restored = backupInterfaceSettingsFromJson(backupInterfaceSettingsToJson(original)).floatingNav
        assertTrue(restored.enabled)
        assertEquals(FloatingNavSide.Left, restored.side)
        assertEquals(0.8f, restored.anchor, 0.0001f)
        assertTrue(restored.hideBottomBar)
        assertEquals(VeluneFloatingNavSettings(), backupInterfaceSettingsFromJson(JSONObject()).floatingNav)
    }
}
