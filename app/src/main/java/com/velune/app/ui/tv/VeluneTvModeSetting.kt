package com.velune.app.ui.tv

import android.content.pm.PackageManager
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Tv
import com.velune.app.domain.VeluneInterfaceSettings
import com.velune.app.domain.VeluneTvMode
import com.velune.app.ui.SettingsChoiceRow
import com.velune.app.ui.i18n.VeluneL10n
import com.velune.app.ui.i18n.VeluneStrings

@Composable
internal fun tvModeSettingAvailable(interfaceSettings: VeluneInterfaceSettings): Boolean {
    val context = LocalContext.current
    val touchscreen = remember(context) { context.packageManager.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN) }
    return LocalVeluneTvMode.current || interfaceSettings.tvMode != VeluneTvMode.Auto || !touchscreen
}

internal fun LazyListScope.tvModeSettingItem(
    strings: VeluneStrings,
    interfaceSettings: VeluneInterfaceSettings,
    available: Boolean,
    onInterfaceSettings: (VeluneInterfaceSettings) -> Unit
) {
    if (!available) return
    item {
        val text = VeluneL10n.app(strings.code)
        SettingsChoiceRow(
            icon = Icons.Rounded.Tv,
            title = text["tv_mode_title"],
            subtitle = text["tv_mode_subtitle"],
            options = VeluneTvMode.entries.map { it.storageId to text["tv_mode_${it.storageId}"] },
            selected = interfaceSettings.tvMode.storageId,
            onSelect = { value -> onInterfaceSettings(interfaceSettings.copy(tvMode = VeluneTvMode.from(value))) }
        )
    }
}
