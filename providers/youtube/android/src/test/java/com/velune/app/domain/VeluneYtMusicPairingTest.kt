package com.velune.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class VeluneYtMusicPairingTest {

    @Test
    fun choosingYtMusicBarAlsoPicksItsMiniPlayer() {
        assertEquals(
            MiniPlayerStyle.YtMusic,
            VeluneYtMusicPairing.miniStyleFor(NavStyle.Original, NavStyle.YtMusic, MiniPlayerStyle.Floating)
        )
        assertEquals(
            NavStyle.YtMusic,
            VeluneYtMusicPairing.navStyleFor(MiniPlayerStyle.Original, MiniPlayerStyle.YtMusic, NavStyle.Minimal)
        )
    }

    @Test
    fun leavingYtMusicRestoresTheOriginalPartner() {
        assertEquals(
            MiniPlayerStyle.Original,
            VeluneYtMusicPairing.miniStyleFor(NavStyle.YtMusic, NavStyle.Minimal, MiniPlayerStyle.YtMusic)
        )
        assertEquals(
            NavStyle.Original,
            VeluneYtMusicPairing.navStyleFor(MiniPlayerStyle.YtMusic, MiniPlayerStyle.Floating, NavStyle.YtMusic)
        )
    }

    @Test
    fun otherStyleChangesLeaveThePartnerAlone() {
        assertEquals(
            MiniPlayerStyle.Floating,
            VeluneYtMusicPairing.miniStyleFor(NavStyle.Original, NavStyle.Minimal, MiniPlayerStyle.Floating)
        )
        assertEquals(
            NavStyle.LiquidGlass,
            VeluneYtMusicPairing.navStyleFor(MiniPlayerStyle.Original, MiniPlayerStyle.Floating, NavStyle.LiquidGlass)
        )
    }

    @Test
    fun connectedDockPairsWithItsMiniPlayerBothWays() {
        assertEquals(
            MiniPlayerStyle.Connected,
            VeluneYtMusicPairing.miniStyleFor(NavStyle.FloatingDock, NavStyle.ConnectedDock, MiniPlayerStyle.Floating)
        )
        assertEquals(
            NavStyle.ConnectedDock,
            VeluneYtMusicPairing.navStyleFor(MiniPlayerStyle.Floating, MiniPlayerStyle.Connected, NavStyle.SplitDock)
        )
        assertEquals(
            MiniPlayerStyle.Original,
            VeluneYtMusicPairing.miniStyleFor(NavStyle.ConnectedDock, NavStyle.SplitDock, MiniPlayerStyle.Connected)
        )
        assertEquals(
            NavStyle.Original,
            VeluneYtMusicPairing.navStyleFor(MiniPlayerStyle.Connected, MiniPlayerStyle.Floating, NavStyle.ConnectedDock)
        )
    }

    @Test
    fun switchingBetweenPairedStylesSwapsThePartnerDirectly() {
        assertEquals(
            MiniPlayerStyle.Connected,
            VeluneYtMusicPairing.miniStyleFor(NavStyle.YtMusic, NavStyle.ConnectedDock, MiniPlayerStyle.YtMusic)
        )
        assertEquals(
            NavStyle.YtMusic,
            VeluneYtMusicPairing.navStyleFor(MiniPlayerStyle.Connected, MiniPlayerStyle.YtMusic, NavStyle.ConnectedDock)
        )
    }

    @Test
    fun splitDockLeavesTheMiniPlayerAlone() {
        assertEquals(
            MiniPlayerStyle.LiquidGlass,
            VeluneYtMusicPairing.miniStyleFor(NavStyle.Original, NavStyle.SplitDock, MiniPlayerStyle.LiquidGlass)
        )
    }

    @Test
    fun newDockStylesRoundTripAndFloat() {
        listOf(NavStyle.SplitDock, NavStyle.ConnectedDock).forEach { style ->
            assertEquals(true, style.floating)
            val settings = VeluneNavigationStudioSettings()
                .withStyle(style)
                .updateTuning(style) { it.copy(cornerDp = 24, heightDp = 60) }
            assertEquals(settings, VeluneNavigationStudioSettings.decode(settings.encode()))
            assertEquals(24, settings.activeTuning().cornerDp)
        }
        val mini = VeluneMiniPlayerStudioSettings().withStyle(MiniPlayerStyle.Connected)
        assertEquals(mini, VeluneMiniPlayerStudioSettings.decode(mini.encode()))
        assertEquals(16, mini.activeTuning().insetDp)
        assertEquals(MiniProgressStyle.Line, mini.activeTuning().progress)
    }

    @Test
    fun ytMusicDefaultsAreFlatAndIndicatorFree() {
        val nav = VeluneNavigationStudioSettings.spec(NavStyle.YtMusic).defaults
        assertEquals(NavIndicator.None, nav.indicator)
        assertEquals(0, nav.cornerDp)
        assertEquals(NavLabelMode.Always, nav.labels)
        val mini = VeluneMiniPlayerStudioSettings.spec(MiniPlayerStyle.YtMusic).defaults
        assertEquals(0, mini.cornerDp)
        assertEquals(0, mini.insetDp)
        assertEquals(MiniControlSet.Full, mini.controls)
        assertEquals(MiniButtonStyle.Plain, mini.buttons)
        val settings = VeluneNavigationStudioSettings().withStyle(NavStyle.YtMusic)
        assertEquals(settings, VeluneNavigationStudioSettings.decode(settings.encode()))
        val miniSettings = VeluneMiniPlayerStudioSettings().withStyle(MiniPlayerStyle.YtMusic)
        assertEquals(miniSettings, VeluneMiniPlayerStudioSettings.decode(miniSettings.encode()))
    }
}
