package com.velune.app.ui.splash

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import com.velune.app.domain.VeluneInterfaceSettings
import com.velune.app.ui.SettingsToggle
import com.velune.app.ui.i18n.VeluneStrings
import com.velune.app.ui.i18n.VisualCraftText
import com.velune.app.ui.i18n.visualCraftCopy

internal fun LazyListScope.startupAnimationSettingItem(
    strings: VeluneStrings,
    interfaceSettings: VeluneInterfaceSettings,
    onInterfaceSettings: (VeluneInterfaceSettings) -> Unit
) {
    item {
        val craft = strings.visualCraftCopy
        SettingsToggle(
            icon = Icons.Rounded.AutoAwesome,
            title = craft[VisualCraftText.StartupAnimation],
            subtitle = craft[VisualCraftText.StartupAnimationSubtitle],
            checked = interfaceSettings.startupAnimation,
            onCheckedChange = { onInterfaceSettings(interfaceSettings.copy(startupAnimation = it)) }
        )
    }
}
