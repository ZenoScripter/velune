package com.velune.app.ui.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.velune.app.data.VelunePreferences
import com.velune.app.ui.SettingsToggle
import com.velune.app.ui.i18n.LocalVeluneStrings
import com.velune.app.ui.i18n.liveRadioSongArtworkCopy

@Composable
internal fun LiveRadioSongArtworkSettingsPanel() {
    val context = LocalContext.current
    val strings = LocalVeluneStrings.current
    val copy = remember(strings.code) { liveRadioSongArtworkCopy(strings.code) }
    val preferences = remember(context) { VelunePreferences(context.applicationContext) }
    var enabled by remember { mutableStateOf(preferences.liveRadioSongArtwork()) }
    SettingsToggle(
        icon = Icons.Rounded.Radio,
        title = copy.title,
        subtitle = copy.subtitle,
        checked = enabled,
        onCheckedChange = { checked ->
            preferences.setLiveRadioSongArtwork(checked)
            com.velune.app.player.PlaybackService.setLiveRadioSongArtworkEnabled(checked)
            enabled = checked
        }
    )
}
