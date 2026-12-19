package com.velune.app.ui

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.LooksOne
import com.velune.app.domain.VeluneInterfaceSettings
import com.velune.app.domain.ListEntranceStyle
import com.velune.app.ui.i18n.VeluneStrings
import com.velune.app.ui.i18n.VisualCraftCopy
import com.velune.app.ui.i18n.VisualCraftText
import com.velune.app.ui.i18n.visualCraftCopy

internal fun LazyListScope.listEntranceSettingItems(
    strings: VeluneStrings,
    interfaceSettings: VeluneInterfaceSettings,
    onInterfaceSettings: (VeluneInterfaceSettings) -> Unit
) {
    item {
        val craft = strings.visualCraftCopy
        SettingsChoiceRow(
            icon = Icons.AutoMirrored.Rounded.FormatListBulleted,
            title = craft[VisualCraftText.ListAnimation],
            subtitle = craft[VisualCraftText.ListAnimationSubtitle],
            options = ListEntranceStyle.entries.map { it.storageValue to listEntranceLabel(it, craft) },
            selected = interfaceSettings.listEntrance.storageValue,
            onSelect = { value ->
                onInterfaceSettings(interfaceSettings.copy(listEntrance = ListEntranceStyle.fromStorage(value)))
            }
        )
    }
    if (interfaceSettings.listEntrance.custom) {
        item {
            val craft = strings.visualCraftCopy
            SettingsToggle(
                icon = Icons.Rounded.LooksOne,
                title = craft[VisualCraftText.ListAnimationOnlyFirst],
                subtitle = craft[VisualCraftText.ListAnimationOnlyFirstSubtitle],
                checked = interfaceSettings.listEntranceOnlyFirst,
                onCheckedChange = { onInterfaceSettings(interfaceSettings.copy(listEntranceOnlyFirst = it)) }
            )
        }
    }
}

internal fun listEntranceLabel(style: ListEntranceStyle, craft: VisualCraftCopy): String = craft[
    when (style) {
        ListEntranceStyle.Default -> VisualCraftText.ListAnimationDefault
        ListEntranceStyle.None -> VisualCraftText.ListAnimationNone
        ListEntranceStyle.Scale -> VisualCraftText.ListAnimationScale
        ListEntranceStyle.Fade -> VisualCraftText.ListAnimationFade
        ListEntranceStyle.Rise -> VisualCraftText.ListAnimationRise
        ListEntranceStyle.FromLeft -> VisualCraftText.ListAnimationFromLeft
        ListEntranceStyle.FromRight -> VisualCraftText.ListAnimationFromRight
        ListEntranceStyle.ReverseScale -> VisualCraftText.ListAnimationReverseScale
    }
]
