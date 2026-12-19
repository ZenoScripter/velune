package com.velune.app.data

import com.velune.app.domain.DockScrollEffect
import com.velune.app.domain.VeluneInterfaceSettings
import com.velune.app.domain.VeluneSkin
import com.velune.app.domain.MiniPlayerStyle
import com.velune.app.domain.NavStyle
import com.velune.app.domain.dockMorphActive
import com.velune.app.domain.effectiveDockScrollEffect
import com.velune.app.domain.supportsDockMorph
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DockMorphSettingsTest {
    @Test
    fun liquidCapsuleIsSecondInBothStudios() {
        assertEquals(listOf(MiniPlayerStyle.Original, MiniPlayerStyle.LiquidCapsule), MiniPlayerStyle.studioOrder.take(2))
        assertEquals(MiniPlayerStyle.entries.toSet(), MiniPlayerStyle.studioOrder.toSet())
        assertEquals(MiniPlayerStyle.entries.size, MiniPlayerStyle.studioOrder.size)
        assertEquals(listOf(NavStyle.Original, NavStyle.LiquidCapsule), NavStyle.studioOrder.take(2))
        assertEquals(NavStyle.entries.toSet(), NavStyle.studioOrder.toSet())
        assertEquals(NavStyle.entries.size, NavStyle.studioOrder.size)
    }

    @Test
    fun newInstallsKeepTheTideScrollEffect() {
        val settings = VeluneInterfaceSettings()

        assertEquals(DockScrollEffect.Tide, settings.dockScrollEffect)
        assertFalse(settings.dockMorphActive())
    }

    @Test
    fun unknownStoredValuesFallBackToTide() {
        assertEquals(DockScrollEffect.Tide, DockScrollEffect.from(null))
        assertEquals(DockScrollEffect.Tide, DockScrollEffect.from("classic"))
        DockScrollEffect.entries.forEach { assertEquals(it, DockScrollEffect.from(it.storageId)) }
    }

    @Test
    fun backupRoundTripKeepsEveryScrollEffect() {
        DockScrollEffect.entries.forEach { effect ->
            val restored = backupInterfaceSettingsFromJson(
                backupInterfaceSettingsToJson(VeluneInterfaceSettings(dockScrollEffect = effect))
            )
            assertEquals(effect, restored.dockScrollEffect)
        }
    }

    @Test
    fun legacyBackupRestoresTide() {
        assertEquals(DockScrollEffect.Tide, backupInterfaceSettingsFromJson(JSONObject()).dockScrollEffect)
    }

    @Test
    fun onlyDefaultNocturnePrismTorqueIvoryAndMonoSupportDockEffects() {
        val supported = VeluneSkin.entries.filter { it.supportsDockMorph }.toSet()

        assertEquals(
            setOf(VeluneSkin.Default, VeluneSkin.Nocturne78, VeluneSkin.Prism, VeluneSkin.Torque, VeluneSkin.Ivory, VeluneSkin.Mono),
            supported
        )
    }

    @Test
    fun unsupportedSkinKeepsTheChoiceButBehavesLikeTide() {
        val merge = VeluneInterfaceSettings(dockScrollEffect = DockScrollEffect.Merge)

        assertTrue(merge.dockMorphActive())
        val spotify = merge.copy(skin = VeluneSkin.SpotifyStyle)
        assertEquals(DockScrollEffect.Merge, spotify.dockScrollEffect)
        assertEquals(DockScrollEffect.Tide, spotify.effectiveDockScrollEffect())
        assertFalse(spotify.dockMorphActive())
        assertTrue(spotify.copy(skin = VeluneSkin.Prism).dockMorphActive())
        assertEquals(
            DockScrollEffect.Tide,
            VeluneInterfaceSettings(dockScrollEffect = DockScrollEffect.Off, skin = VeluneSkin.AppleMusicStyle).effectiveDockScrollEffect()
        )
    }

    @Test
    fun liquidCapsuleRunsEclipseAndLeavingRestoresTheSavedEffect() {
        val tide = VeluneInterfaceSettings(dockScrollEffect = DockScrollEffect.Tide)

        assertEquals(DockScrollEffect.Merge, tide.effectiveDockScrollEffect(com.velune.app.domain.NavStyle.LiquidCapsule))
        assertTrue(tide.dockMorphActive(com.velune.app.domain.NavStyle.LiquidCapsule))
        assertEquals(DockScrollEffect.Tide, tide.effectiveDockScrollEffect(com.velune.app.domain.NavStyle.FloatingDock))
        assertEquals(DockScrollEffect.Tide, tide.copy(skin = VeluneSkin.SpotifyStyle).effectiveDockScrollEffect(com.velune.app.domain.NavStyle.LiquidCapsule))
        assertTrue(tide.copy(skin = VeluneSkin.Mono).dockMorphActive(com.velune.app.domain.NavStyle.LiquidCapsule))
    }

    @Test
    fun eclipseRunsOnSplitDockAndFallsBackToTideWhereTheDockCannotMerge() {
        val merge = VeluneInterfaceSettings(dockScrollEffect = DockScrollEffect.Merge)

        assertEquals(DockScrollEffect.Merge, merge.effectiveDockScrollEffect(com.velune.app.domain.NavStyle.SplitDock))
        assertTrue(merge.dockMorphActive(com.velune.app.domain.NavStyle.SplitDock))
        assertEquals(DockScrollEffect.Merge, merge.effectiveDockScrollEffect(com.velune.app.domain.NavStyle.Original))
        assertEquals(DockScrollEffect.Tide, merge.effectiveDockScrollEffect(com.velune.app.domain.NavStyle.FloatingDock))
        assertEquals(DockScrollEffect.Merge, merge.dockScrollEffect)
        assertEquals(DockScrollEffect.Off, merge.copy(dockScrollEffect = DockScrollEffect.Off).effectiveDockScrollEffect(com.velune.app.domain.NavStyle.FloatingDock))
    }
}
