package com.velune.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VeluneHomeCompositionSettingsTest {
    private val studio = VeluneHomeStudioSettings()
    private val speedDial = HomeBlock.Section(HomeSectionId.SpeedDial)
    private val spotlight = HomeBlock.Section(HomeSectionId.Spotlight)
    private val genreChips = HomeBlock.Section(HomeSectionId.GenreChips)

    @Test
    fun everySkinDefaultsToOriginalWithoutComposedBlocks() {
        val settings = VeluneHomeCompositionSettings()

        VeluneSkin.entries.forEach { skin ->
            assertEquals(HomeCompositionMode.Original, settings.modeFor(skin))
            assertNull(settings.resolvedBlocks(skin, studio))
        }
    }

    @Test
    fun blankOrMalformedStorageDecodesToDefaults() {
        listOf(null, "", "   ", "not json", "[]", "{", """{"skins":5}""", """{"skins":{"Default":3}}""").forEach { raw ->
            assertEquals(VeluneHomeCompositionSettings(), VeluneHomeCompositionSettings.decode(raw))
        }
    }

    @Test
    fun encodeDecodeRoundTripsModesAndBlocks() {
        val settings = VeluneHomeCompositionSettings()
            .withCustomBlocks(VeluneSkin.Default, listOf(spotlight, speedDial))
            .withMode(VeluneSkin.Prism, HomeCompositionMode.Velune)
            .withCustomBlocks(VeluneSkin.AppleMusicStyle, listOf(HomeBlock.SkinFeed, speedDial))

        assertEquals(settings, VeluneHomeCompositionSettings.decode(settings.encode()))
    }

    @Test
    fun unknownSkinsAndBlockIdsAreIgnored() {
        val decoded = VeluneHomeCompositionSettings.decode(
            """{"skins":{"Gone":{"mode":"custom","blocks":["speed_dial"]},"Default":{"mode":"custom","blocks":["missing","speed_dial"]}}}"""
        )

        assertEquals(setOf(VeluneSkin.Default), decoded.skins.keys)
        assertEquals(listOf<HomeBlock>(speedDial), decoded.forSkin(VeluneSkin.Default).customBlocks)
    }

    @Test
    fun unknownModeFallsBackToOriginal() {
        val decoded = VeluneHomeCompositionSettings.decode("""{"skins":{"Default":{"mode":"future"}}}""")

        assertEquals(HomeCompositionMode.Original, decoded.modeFor(VeluneSkin.Default))
        assertTrue(decoded.skins.isEmpty())
    }

    @Test
    fun duplicateBlocksAreRemovedKeepingFirstPosition() {
        val settings = VeluneHomeCompositionSettings()
            .withCustomBlocks(VeluneSkin.Default, listOf(spotlight, speedDial, spotlight))
        val decoded = VeluneHomeCompositionSettings.decode(
            """{"skins":{"Default":{"mode":"custom","blocks":["spotlight","speed_dial","spotlight"]}}}"""
        )

        assertEquals(listOf<HomeBlock>(spotlight, speedDial), settings.forSkin(VeluneSkin.Default).customBlocks)
        assertEquals(listOf<HomeBlock>(spotlight, speedDial), decoded.forSkin(VeluneSkin.Default).customBlocks)
    }

    @Test
    fun skinsAreIndependent() {
        val settings = VeluneHomeCompositionSettings()
            .withMode(VeluneSkin.Default, HomeCompositionMode.Velune)
            .withCustomBlocks(VeluneSkin.Prism, listOf(speedDial))

        assertEquals(HomeCompositionMode.Velune, settings.modeFor(VeluneSkin.Default))
        assertEquals(HomeCompositionMode.Custom, settings.modeFor(VeluneSkin.Prism))
        assertEquals(HomeCompositionMode.Original, settings.modeFor(VeluneSkin.Torque))
    }

    @Test
    fun resetAffectsOnlyTheRequestedSkin() {
        val settings = VeluneHomeCompositionSettings()
            .withCustomBlocks(VeluneSkin.Default, listOf(speedDial))
            .withCustomBlocks(VeluneSkin.Prism, listOf(spotlight))
            .reset(VeluneSkin.Default)

        assertEquals(HomeCompositionMode.Original, settings.modeFor(VeluneSkin.Default))
        assertNull(settings.forSkin(VeluneSkin.Default).customBlocks)
        assertEquals(listOf<HomeBlock>(spotlight), settings.forSkin(VeluneSkin.Prism).customBlocks)
    }

    @Test
    fun existingUsersStayOnOriginalAndCustomStartsFromTheirCurrentLayout() {
        val customizedStudio = VeluneHomeStudioSettings()
            .updateLayout(HomeStyle.Original) { it.withVisibility(HomeSectionId.PersonalOrbit, false) }
        val existingUser = VeluneHomeCompositionSettings.decode(null)

        assertNull(existingUser.resolvedBlocks(VeluneSkin.Default, customizedStudio))
        val firstCustom = existingUser
            .withMode(VeluneSkin.Default, HomeCompositionMode.Custom)
            .resolvedBlocks(VeluneSkin.Default, customizedStudio)
            .orEmpty()
        assertEquals(VeluneHomeCatalog.originalBlocks(VeluneSkin.Default, customizedStudio), firstCustom)
        assertFalse(HomeBlock.Section(HomeSectionId.PersonalOrbit) in firstCustom)
    }

    @Test
    fun veluneBlocksExcludeGenreChipsOnlyForSpotifyStyle() {
        VeluneSkin.entries.forEach { skin ->
            assertEquals(skin != VeluneSkin.SpotifyStyle, genreChips in VeluneHomeCatalog.veluneBlocks(skin))
        }
    }

    @Test
    fun customBlocksSurviveSwitchingToOtherModesAndBack() {
        val blocks = listOf<HomeBlock>(spotlight, speedDial)
        val settings = VeluneHomeCompositionSettings()
            .withCustomBlocks(VeluneSkin.Default, blocks)
            .withMode(VeluneSkin.Default, HomeCompositionMode.Velune)

        assertEquals(VeluneHomeCatalog.veluneBlocks(VeluneSkin.Default), settings.resolvedBlocks(VeluneSkin.Default, studio))
        val original = settings.withMode(VeluneSkin.Default, HomeCompositionMode.Original)
        assertNull(original.resolvedBlocks(VeluneSkin.Default, studio))
        val restored = VeluneHomeCompositionSettings.decode(original.encode())
            .withMode(VeluneSkin.Default, HomeCompositionMode.Custom)
        assertEquals(blocks, restored.resolvedBlocks(VeluneSkin.Default, studio))
    }

    @Test
    fun skinFeedIsRejectedForSkinsWithoutTheirOwnFeed() {
        VeluneSkin.entries.forEach { skin ->
            val blocks = VeluneHomeCompositionSettings()
                .withCustomBlocks(skin, listOf(HomeBlock.SkinFeed, speedDial))
                .forSkin(skin)
                .customBlocks
                .orEmpty()
            val expected = if (VeluneHomeCatalog.hasOwnFeed(skin)) listOf(HomeBlock.SkinFeed, speedDial) else listOf(speedDial)

            assertEquals(expected, blocks)
        }
    }

    @Test
    fun storedSkinFeedIsDroppedOnDecodeForSkinsWithoutTheirOwnFeed() {
        val decoded = VeluneHomeCompositionSettings.decode(
            """{"skins":{"Default":{"mode":"custom","blocks":["skin_feed","speed_dial"]},"Atelier":{"mode":"custom","blocks":["skin_feed"]}}}"""
        )

        assertEquals(listOf<HomeBlock>(speedDial), decoded.forSkin(VeluneSkin.Default).customBlocks)
        assertEquals(listOf<HomeBlock>(HomeBlock.SkinFeed), decoded.forSkin(VeluneSkin.Atelier).customBlocks)
    }

    @Test
    fun genreChipsCannotBeAddedToSpotifyStyleCustomLayouts() {
        val blocks = VeluneHomeCompositionSettings()
            .withCustomBlocks(VeluneSkin.SpotifyStyle, listOf(genreChips, speedDial))
            .forSkin(VeluneSkin.SpotifyStyle)
            .customBlocks

        assertEquals(listOf<HomeBlock>(speedDial), blocks)
    }

    @Test
    fun originalBlocksOfSkinsWithOwnFeedAreTheFeedAlone() {
        assertEquals(
            listOf<HomeBlock>(HomeBlock.SkinFeed),
            VeluneHomeCatalog.originalBlocks(VeluneSkin.AppleMusicStyle, studio)
        )
    }
}
