package com.velune.app.viewmodel

import com.velune.app.domain.VeluneTab
import org.junit.Assert.assertEquals
import org.junit.Test

class TabBackStackTest {
    private val history = TabBackStack()

    @Test
    fun `back from empty search after collapsing player returns to the previous tab`() {
        history.rememberTransition(VeluneTab.Home, VeluneTab.Search)
        history.rememberTransition(VeluneTab.Search, VeluneTab.Player)
        history.rememberTransition(VeluneTab.Player, VeluneTab.Search)

        assertEquals(VeluneTab.Home, history.pop(VeluneTab.Search))
    }

    @Test
    fun `collapsing player preserves the earlier navigation order`() {
        history.rememberTransition(VeluneTab.Home, VeluneTab.Explore)
        history.rememberTransition(VeluneTab.Explore, VeluneTab.Search)
        history.rememberTransition(VeluneTab.Search, VeluneTab.Player)
        history.rememberTransition(VeluneTab.Player, VeluneTab.Search)

        assertEquals(VeluneTab.Explore, history.pop(VeluneTab.Search))
        assertEquals(VeluneTab.Home, history.pop(VeluneTab.Explore))
    }

    @Test
    fun `repeated player expansions never reinsert the player on back`() {
        history.rememberTransition(VeluneTab.Home, VeluneTab.Search)
        repeat(20) {
            history.rememberTransition(VeluneTab.Search, VeluneTab.Player)
            history.rememberTransition(VeluneTab.Player, VeluneTab.Search)
        }

        assertEquals(VeluneTab.Home, history.pop(VeluneTab.Search))
        assertEquals(VeluneTab.Home, history.pop(VeluneTab.Home))
    }

    @Test
    fun `switching from player to another tab returns to its original tab`() {
        history.rememberTransition(VeluneTab.Home, VeluneTab.Search)
        history.rememberTransition(VeluneTab.Search, VeluneTab.Player)
        history.rememberTransition(VeluneTab.Player, VeluneTab.Library)

        assertEquals(VeluneTab.Search, history.pop(VeluneTab.Library))
        assertEquals(VeluneTab.Home, history.pop(VeluneTab.Search))
    }

    @Test
    fun `system back from player still returns to the tab underneath`() {
        history.rememberTransition(VeluneTab.Home, VeluneTab.Search)
        history.rememberTransition(VeluneTab.Search, VeluneTab.Player)

        assertEquals(VeluneTab.Search, history.pop(VeluneTab.Player))
        assertEquals(VeluneTab.Home, history.pop(VeluneTab.Search))
    }

    @Test
    fun `reselecting current tab preserves back history`() {
        history.rememberTransition(VeluneTab.Home, VeluneTab.Search)
        history.rememberTransition(VeluneTab.Search, VeluneTab.Search)

        assertEquals(VeluneTab.Home, history.pop(VeluneTab.Search))
    }

    @Test
    fun `back from search results returns to search start before leaving the tab`() {
        history.rememberTransition(VeluneTab.Home, VeluneTab.Search)
        history.rememberTransition(VeluneTab.Search, VeluneTab.Player)
        history.rememberTransition(VeluneTab.Player, VeluneTab.Search)

        assertEquals(TabBackAction.ClearSearch, history.back(VeluneTab.Search, "da dio"))
        assertEquals(TabBackAction.ShowTab(VeluneTab.Home), history.back(VeluneTab.Search, ""))
    }

    @Test
    fun `returning to search start preserves the previous browsing screen`() {
        history.rememberTransition(VeluneTab.Home, VeluneTab.Explore)
        history.rememberTransition(VeluneTab.Explore, VeluneTab.Search)

        assertEquals(TabBackAction.ClearSearch, history.back(VeluneTab.Search, "da dio"))
        assertEquals(TabBackAction.ShowTab(VeluneTab.Explore), history.back(VeluneTab.Search, ""))
    }

    @Test
    fun `back from player preserves the search results underneath`() {
        history.rememberTransition(VeluneTab.Home, VeluneTab.Search)
        history.rememberTransition(VeluneTab.Search, VeluneTab.Player)

        assertEquals(TabBackAction.ShowTab(VeluneTab.Search), history.back(VeluneTab.Player, "da dio"))
        assertEquals(TabBackAction.ClearSearch, history.back(VeluneTab.Search, "da dio"))
        assertEquals(TabBackAction.ShowTab(VeluneTab.Home), history.back(VeluneTab.Search, ""))
    }

    @Test
    fun `saved search query does not intercept back from another tab`() {
        history.rememberTransition(VeluneTab.Home, VeluneTab.Search)
        history.rememberTransition(VeluneTab.Search, VeluneTab.Library)

        assertEquals(TabBackAction.ShowTab(VeluneTab.Search), history.back(VeluneTab.Library, "da dio"))
    }

    @Test
    fun `blank search returns to the previous tab without another clear step`() {
        history.rememberTransition(VeluneTab.Home, VeluneTab.Explore)
        history.rememberTransition(VeluneTab.Explore, VeluneTab.Search)

        assertEquals(TabBackAction.ShowTab(VeluneTab.Explore), history.back(VeluneTab.Search, "  "))
    }

    @Test
    fun `ordinary tab navigation keeps the most recent distinct destinations`() {
        history.rememberTransition(VeluneTab.Home, VeluneTab.Search)
        history.rememberTransition(VeluneTab.Search, VeluneTab.Explore)
        history.rememberTransition(VeluneTab.Explore, VeluneTab.Search)

        assertEquals(VeluneTab.Explore, history.pop(VeluneTab.Search))
        assertEquals(VeluneTab.Home, history.pop(VeluneTab.Explore))
    }
}
