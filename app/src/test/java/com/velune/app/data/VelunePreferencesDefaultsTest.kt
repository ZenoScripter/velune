package com.velune.app.data

import com.velune.app.domain.VeluneAudioSettings
import com.velune.app.domain.VeluneCanvasQuality
import com.velune.app.domain.VeluneCanvasSource
import com.velune.app.domain.VeluneInterfaceSettings
import com.velune.app.domain.VeluneVisualPerformance
import com.velune.app.domain.PlayerBackgroundMode
import com.velune.app.domain.PlayerColorMode
import com.velune.app.domain.PlayerDoubleTapAction
import com.velune.app.domain.PlayerLongPressAction
import com.velune.app.domain.PlayerVerticalSwipeAction
import com.velune.app.domain.PlayerVisualMode
import com.velune.app.domain.ReactiveAuraPreset
import com.velune.app.viewmodel.VeluneUiState
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VelunePreferencesDefaultsTest {
    @Test
    fun prismBackupPreservesVariantsAndOldBackupsUseSafeDefaults() {
        val prism = com.velune.app.domain.PrismSettings(
            appearance = com.velune.app.domain.PrismAppearance.Automatic,
            playerLayout = com.velune.app.domain.PrismPlayerLayout.Focus,
            translucency = com.velune.app.domain.PrismTranslucency.Reduced
        )
        val original = VeluneInterfaceSettings(skin = com.velune.app.domain.VeluneSkin.Torque, prism = prism, torque = com.velune.app.domain.TorqueSettings(com.velune.app.domain.TorqueAccent.Red), ivory = com.velune.app.domain.IvorySettings(com.velune.app.domain.IvoryAppearance.Dark))
        assertEquals(original, backupInterfaceSettingsFromJson(backupInterfaceSettingsToJson(original)))
        val spotify = VeluneInterfaceSettings(skin = com.velune.app.domain.VeluneSkin.SpotifyStyle)
        assertEquals(spotify, backupInterfaceSettingsFromJson(backupInterfaceSettingsToJson(spotify)))
        assertEquals(com.velune.app.domain.PrismSettings(), backupInterfaceSettingsFromJson(JSONObject()).prism)
        assertEquals(com.velune.app.domain.PrismSettings(), backupInterfaceSettingsFromJson(JSONObject().put("prismAppearance", "unknown")).prism)
    }

    @Test
    fun skinBackupIsBackwardCompatibleAndPreservesPersonalSettings() {
        val original = VeluneInterfaceSettings(
            skin = com.velune.app.domain.VeluneSkin.Nocturne78,
            pureBlack = true,
            startupAnimation = false,
            listEntrance = com.velune.app.domain.ListEntranceStyle.FromRight,
            listEntranceOnlyFirst = true,
            tvMode = com.velune.app.domain.VeluneTvMode.Always,
            playerColorMode = PlayerColorMode.Custom,
            playerColorAccent = 0xFF1256AB.toInt()
        )
        assertEquals(original, backupInterfaceSettingsFromJson(backupInterfaceSettingsToJson(original)))
        assertEquals(com.velune.app.domain.ListEntranceStyle.Default, backupInterfaceSettingsFromJson(JSONObject()).listEntrance)
        assertFalse(backupInterfaceSettingsFromJson(JSONObject()).listEntranceOnlyFirst)
        assertEquals(com.velune.app.domain.VeluneTvMode.Auto, backupInterfaceSettingsFromJson(JSONObject()).tvMode)
        assertEquals(com.velune.app.domain.VeluneTvMode.Auto, VeluneInterfaceSettings().tvMode)
        assertEquals(com.velune.app.domain.ListEntranceStyle.Default, VeluneInterfaceSettings().listEntrance)
        assertEquals(com.velune.app.domain.VeluneSkin.Default, backupInterfaceSettingsFromJson(JSONObject()).skin)
        assertEquals(com.velune.app.domain.VeluneSkin.Default, VeluneInterfaceSettings().skin)
        assertTrue(backupInterfaceSettingsFromJson(JSONObject()).startupAnimation)
        assertTrue(VeluneInterfaceSettings().startupAnimation)
    }

    @Test
    fun sponsorBlockIsEnabledByDefault() {
        assertTrue(DEFAULT_SPONSORBLOCK_ENABLED)
        assertTrue(VeluneUiState().sponsorBlockEnabled)
    }

    @Test
    fun liquidGlassDefaultsToEnabledEverywhere() {
        assertTrue(VeluneInterfaceSettings().liquidGlassEnabled)
        assertTrue(VeluneUiState().interfaceSettings.liquidGlassEnabled)
        assertTrue(backupInterfaceSettingsFromJson(JSONObject()).liquidGlassEnabled)
        assertTrue(backupInterfaceSettingsFromJson(null).liquidGlassEnabled)
    }

    @Test
    fun backupRoundTripPreservesLiquidGlassChoice() {
        listOf(true, false).forEach { enabled ->
            assertEquals(
                enabled,
                backupInterfaceSettingsFromJson(
                    backupInterfaceSettingsToJson(VeluneInterfaceSettings(liquidGlassEnabled = enabled))
                ).liquidGlassEnabled
            )
        }
    }

    @Test
    fun expressiveGlassStyleDefaultsAndBackupRoundTrip() {
        val defaults = backupInterfaceSettingsFromJson(JSONObject())
        assertEquals(VeluneInterfaceSettings.DEFAULT_GLASS_LEVEL, defaults.glassBlur)
        assertEquals(VeluneInterfaceSettings.DEFAULT_GLASS_LEVEL, defaults.glassTransparency)
        assertEquals(VeluneInterfaceSettings.DEFAULT_GLASS_LEVEL, defaults.glassTint)
        assertEquals(VeluneInterfaceSettings.DEFAULT_GLASS_LEVEL, defaults.glassLook)
        assertTrue(defaults.glassRefraction)

        val custom = VeluneInterfaceSettings(
            glassBlur = 80,
            glassTransparency = 20,
            glassTint = 65,
            glassLook = 15,
            glassRefraction = false
        )
        val restored = backupInterfaceSettingsFromJson(backupInterfaceSettingsToJson(custom))
        assertEquals(80, restored.glassBlur)
        assertEquals(20, restored.glassTransparency)
        assertEquals(65, restored.glassTint)
        assertEquals(15, restored.glassLook)
        assertFalse(restored.glassRefraction)
        assertEquals(100, VeluneInterfaceSettings(glassBlur = 140).normalized().glassBlur)
        assertEquals(0, VeluneInterfaceSettings(glassLook = -5).normalized().glassLook)
        assertEquals(VeluneInterfaceSettings.DEFAULT_GLASS_LEVEL, VeluneInterfaceSettings().glassLook)
    }

    @Test
    fun backupRoundTripPreservesPreampAndLimiterSettings() {
        val restored = backupAudioSettingsFromJson(
            backupAudioSettingsToJson(
                VeluneAudioSettings(preampDb = -4.5f, limiterEnabled = false)
            )
        )

        assertEquals(-4.5f, restored.preampDb, 0f)
        assertFalse(restored.limiterEnabled)
    }

    @Test
    fun legacyBackupKeepsPreampAndLimiterDefaults() {
        val restored = backupAudioSettingsFromJson(JSONObject())

        assertEquals(0f, restored.preampDb, 0f)
        assertTrue(restored.limiterEnabled)
    }

    @Test
    fun visualPerformanceDefaultsToFullEverywhere() {
        assertEquals(VeluneVisualPerformance.Full, VeluneInterfaceSettings().visualPerformance)
        assertEquals(VeluneVisualPerformance.Full, VeluneUiState().interfaceSettings.visualPerformance)
        assertEquals(VeluneVisualPerformance.Full, VeluneVisualPerformance.from(""))
        assertEquals(VeluneVisualPerformance.Full, VeluneVisualPerformance.from("unknown"))
        assertEquals(VeluneVisualPerformance.Full, backupInterfaceSettingsFromJson(JSONObject()).visualPerformance)
        assertEquals(VeluneVisualPerformance.Full, backupInterfaceSettingsFromJson(null).visualPerformance)
    }

    @Test
    fun backupRoundTripPreservesVisualPerformance() {
        VeluneVisualPerformance.entries.forEach { mode ->
            val restored = backupInterfaceSettingsFromJson(
                backupInterfaceSettingsToJson(VeluneInterfaceSettings(visualPerformance = mode))
            )
            assertEquals(mode, restored.visualPerformance)
        }
    }

    @Test
    fun legacyBackupPreservesCanvasPreferenceWhenVisualModeMissing() {
        val restoredWithCanvas = backupInterfaceSettingsFromJson(
            JSONObject(),
            legacyVisualMode = PlayerVisualMode.CanvasImmersive
        )
        assertEquals(PlayerVisualMode.CanvasImmersive, restoredWithCanvas.playerVisualMode)

        val restoredWithoutCanvas = backupInterfaceSettingsFromJson(
            JSONObject(),
            legacyVisualMode = PlayerVisualMode.Artwork
        )
        assertEquals(PlayerVisualMode.Artwork, restoredWithoutCanvas.playerVisualMode)
    }

    @Test
    fun backupRoundTripPreservesPlayerVisualAndCanvasSettings() {
        val original = VeluneInterfaceSettings(
            releaseNotificationsEnabled = true,
            canvasQuality = VeluneCanvasQuality.High,
            canvasSource = VeluneCanvasSource.Tidal,
            motionArtworkWifiOnly = true,
            enhanceVideoMetadata = true,
            keepScreenOnWhilePlaying = true,
            playerVisualMode = PlayerVisualMode.Cinema,
            playerBackground = PlayerBackgroundMode.Blur
        )
        val restored = backupInterfaceSettingsFromJson(
            backupInterfaceSettingsToJson(original),
            legacyVisualMode = PlayerVisualMode.Artwork
        )

        assertEquals(VeluneCanvasQuality.High, restored.canvasQuality)
        assertEquals(VeluneCanvasSource.Tidal, restored.canvasSource)
        assertTrue(restored.motionArtworkWifiOnly)
        assertTrue(restored.enhanceVideoMetadata)
        assertTrue(restored.keepScreenOnWhilePlaying)
        assertFalse(backupInterfaceSettingsFromJson(JSONObject()).keepScreenOnWhilePlaying)
        assertTrue(restored.releaseNotificationsEnabled)
        assertEquals(PlayerVisualMode.Cinema, restored.playerVisualMode)
        assertEquals(PlayerBackgroundMode.Blur, restored.playerBackground)
    }

    @Test
    fun backupRoundTripPreservesPlayerGestureActions() {
        val original = VeluneInterfaceSettings(
            swipeTrackChangeEnabled = false,
            doubleTapAction = PlayerDoubleTapAction.Favorite,
            longPressAction = PlayerLongPressAction.Lyrics,
            verticalSwipeAction = PlayerVerticalSwipeAction.Volume
        )

        val restored = backupInterfaceSettingsFromJson(backupInterfaceSettingsToJson(original))

        assertFalse(restored.swipeTrackChangeEnabled)
        assertEquals(PlayerDoubleTapAction.Favorite, restored.doubleTapAction)
        assertEquals(PlayerLongPressAction.Lyrics, restored.longPressAction)
        assertEquals(PlayerVerticalSwipeAction.Volume, restored.verticalSwipeAction)
    }

    @Test
    fun legacyBackupKeepsProfessionalGestureDefaults() {
        val restored = backupInterfaceSettingsFromJson(JSONObject())

        assertTrue(restored.swipeTrackChangeEnabled)
        assertEquals(PlayerDoubleTapAction.Seek, restored.doubleTapAction)
        assertEquals(PlayerLongPressAction.Speed, restored.longPressAction)
        assertEquals(PlayerVerticalSwipeAction.BrightnessAndVolume, restored.verticalSwipeAction)
    }

    @Test
    fun legacyPureBlackMapsToPureBlackBackgroundWhenUnset() {
        val restored = backupInterfaceSettingsFromJson(JSONObject().put("pureBlack", true))
        assertEquals(PlayerBackgroundMode.PureBlack, restored.playerBackground)
    }

    @Test
    fun backupRoundTripPreservesReactiveAuraSettings() {
        val original = VeluneInterfaceSettings(
            playerBackground = PlayerBackgroundMode.ReactiveAura,
            reactiveAuraPreset = ReactiveAuraPreset.Pulse,
            reactiveAuraIntensity = 75
        )

        val restored = backupInterfaceSettingsFromJson(backupInterfaceSettingsToJson(original))

        assertEquals(PlayerBackgroundMode.ReactiveAura, restored.playerBackground)
        assertEquals(ReactiveAuraPreset.Pulse, restored.reactiveAuraPreset)
        assertEquals(75, restored.reactiveAuraIntensity)
    }

    @Test
    fun defaultReactiveAuraSettingsAreFlowAnd50() {
        val defaults = backupInterfaceSettingsFromJson(JSONObject())
        assertEquals(ReactiveAuraPreset.Flow, defaults.reactiveAuraPreset)
        assertEquals(50, defaults.reactiveAuraIntensity)
    }

    @Test
    fun volumeBarStaysVisibleForOldBackupsAndRoundTripsWhenHidden() {
        assertTrue(VeluneInterfaceSettings().playerVolumeBar)
        assertTrue(backupInterfaceSettingsFromJson(JSONObject()).playerVolumeBar)

        val hidden = VeluneInterfaceSettings(playerVolumeBar = false)
        assertFalse(backupInterfaceSettingsFromJson(backupInterfaceSettingsToJson(hidden)).playerVolumeBar)
    }

    @Test
    fun defaultPlayerVisualModeIsFlow() {
        assertEquals(PlayerVisualMode.Flow, VeluneInterfaceSettings().playerVisualMode)
        assertFalse(VeluneInterfaceSettings().motionArtworkWifiOnly)
    }

    @Test
    fun legacyBackupWithoutMotionArtworkWifiOnlyDefaultsToFalse() {
        assertFalse(backupInterfaceSettingsFromJson(JSONObject()).motionArtworkWifiOnly)
        assertFalse(backupInterfaceSettingsFromJson(JSONObject()).releaseNotificationsEnabled)
    }

    @Test
    fun legacyBackupWithoutVisualModeDefaultsToCinema() {
        assertEquals(PlayerVisualMode.Cinema, backupInterfaceSettingsFromJson(JSONObject()).playerVisualMode)
    }

    @Test
    fun playerColorsDefaultToDynamicAndRoundTripThroughBackup() {
        assertEquals(PlayerColorMode.Dynamic, VeluneInterfaceSettings().playerColorMode)
        assertEquals(PlayerColorMode.Dynamic, backupInterfaceSettingsFromJson(JSONObject()).playerColorMode)
        assertEquals(PlayerColorMode.Dynamic, PlayerColorMode.from("unknown"))
        val original = VeluneInterfaceSettings(playerColorMode = PlayerColorMode.Custom, playerColorAccent = 0x0033AAFF)
        val restored = backupInterfaceSettingsFromJson(backupInterfaceSettingsToJson(original))
        assertEquals(PlayerColorMode.Custom, restored.playerColorMode)
        assertEquals(0xFF33AAFF.toInt(), restored.playerColorAccent)
        val theme = backupInterfaceSettingsFromJson(backupInterfaceSettingsToJson(VeluneInterfaceSettings(playerColorMode = PlayerColorMode.Theme)))
        assertEquals(PlayerColorMode.Theme, theme.playerColorMode)
    }
}
