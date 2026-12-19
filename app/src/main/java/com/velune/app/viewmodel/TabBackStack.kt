package com.velune.app.viewmodel

import com.velune.app.domain.VeluneTab

internal sealed interface TabBackAction {
    data object ClearSearch : TabBackAction
    data class ShowTab(val tab: VeluneTab) : TabBackAction
}

internal class TabBackStack {
    private val tabs = ArrayDeque<VeluneTab>()

    fun rememberTransition(current: VeluneTab, target: VeluneTab) {
        if (current == target) return
        tabs.remove(target)
        tabs.remove(current)
        if (current != VeluneTab.Player) tabs.addLast(current)
        while (tabs.size > 8) tabs.removeFirst()
    }

    fun back(current: VeluneTab, query: String): TabBackAction {
        if (current == VeluneTab.Search && query.isNotBlank()) return TabBackAction.ClearSearch
        return TabBackAction.ShowTab(pop(current))
    }

    fun pop(current: VeluneTab): VeluneTab {
        while (tabs.isNotEmpty()) {
            val candidate = tabs.removeLast()
            if (candidate != current) return candidate
        }
        return VeluneTab.Home
    }
}
