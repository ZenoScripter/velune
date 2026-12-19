package com.velune.app.ui

import com.velune.app.domain.VeluneLanguageCatalog
import com.velune.app.domain.VeluneTab
import com.velune.app.domain.NavDestinations
import com.velune.app.ui.i18n.radioTabCopy
import com.velune.app.ui.i18n.radioTabLocalizationCodes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RadioTabNavigationTest {
    @Test
    fun radioReplacesSearchAndSitsLast() {
        assertEquals(
            listOf(VeluneTab.Home, VeluneTab.Explore, VeluneTab.Library, VeluneTab.Radio),
            veluneBarTabs(NavDestinations.defaultOrder, radioReplacesSearch = true)
        )
    }

    @Test
    fun otherSkinsKeepTheirOrder() {
        assertEquals(NavDestinations.defaultOrder, veluneBarTabs(NavDestinations.defaultOrder, radioReplacesSearch = false))
    }

    @Test
    fun customOrderAndHiddenTabsAreRespected() {
        val custom = listOf(VeluneTab.Library, VeluneTab.Search, VeluneTab.Home)
        assertEquals(listOf(VeluneTab.Library, VeluneTab.Home, VeluneTab.Radio), veluneBarTabs(custom, radioReplacesSearch = true))
    }

    @Test
    fun studioReorderKeepsSearchSlotForOtherSkins() {
        val full = listOf(VeluneTab.Home, VeluneTab.Search, VeluneTab.Explore, VeluneTab.Library)
        val rows = navStudioRows(full, radioReplacesSearch = true)
        assertEquals(listOf(VeluneTab.Home, VeluneTab.Explore, VeluneTab.Library), rows)
        val moved = listOf(VeluneTab.Library, VeluneTab.Home, VeluneTab.Explore)
        assertEquals(
            listOf(VeluneTab.Library, VeluneTab.Search, VeluneTab.Home, VeluneTab.Explore),
            navStudioOrder(full, moved, radioReplacesSearch = true)
        )
        assertEquals(moved, navStudioOrder(full, moved, radioReplacesSearch = false))
        assertEquals(full, navStudioRows(full, radioReplacesSearch = false))
    }

    @Test
    fun radioOrdinalFollowsLibraryForForwardTransitions() {
        assertTrue(VeluneTab.Radio.ordinal > VeluneTab.Library.ordinal)
        assertTrue(VeluneTab.Radio.ordinal < VeluneTab.Player.ordinal)
    }

    @Test
    fun everySelectableLanguageShipsRadioTabCopy() {
        val selectable = VeluneLanguageCatalog.selectableLanguages.map { it.code }.toSet()
        assertEquals(selectable, radioTabLocalizationCodes())
        val english = radioTabCopy("en")
        selectable.forEach { code ->
            val copy = radioTabCopy(code)
            assertTrue(code, listOf(copy.tab, copy.forYou, copy.forYouSubtitle, copy.podcastsSubtitle).all(String::isNotBlank))
            if (code != "en") assertNotEquals(code, english.forYouSubtitle, copy.forYouSubtitle)
        }
    }
}
