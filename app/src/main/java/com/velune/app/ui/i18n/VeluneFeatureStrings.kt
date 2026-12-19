package com.velune.app.ui.i18n

import com.velune.app.domain.VeluneAudioPresets

data class PlaylistImportCopy(
    val title: String,
    val subtitle: String,
    val action: String,
    val body: String,
    val placeholder: String,
    val note: String,
    val cancel: String
)

fun VeluneStrings.playlistImportCopy(): PlaylistImportCopy =
    VeluneL10n.app(code).memo("playlist_import_copy") { p ->
        PlaylistImportCopy(
            title = p["playlist_import_copy_title"],
            subtitle = p["playlist_import_copy_subtitle"],
            action = p["playlist_import_copy_action"],
            body = p["playlist_import_copy_body"],
            placeholder = p["playlist_import_copy_placeholder"],
            note = p["playlist_import_copy_note"],
            cancel = p["playlist_import_copy_cancel"]
        )
    }

fun VeluneStrings.localizedAudioPresetLabel(presetId: String, fallback: String): String {
    val labels = VeluneL10n.app(code)
    val deviceTune = { labels["audio_preset_device_tune"] }
    return when (presetId) {
        VeluneAudioPresets.ROCK -> labels["audio_preset_rock"]
        VeluneAudioPresets.POP -> labels["audio_preset_pop"]
        VeluneAudioPresets.ELECTRONIC -> labels["audio_preset_electronic"]
        VeluneAudioPresets.JAZZ -> labels["audio_preset_jazz"]
        VeluneAudioPresets.ACOUSTIC -> labels["audio_preset_acoustic"]
        VeluneAudioPresets.CLASSICAL -> labels["audio_preset_classical"]
        VeluneAudioPresets.AIRPODS_PRO -> "AirPods Pro · ${deviceTune()}"
        VeluneAudioPresets.SONY_XM4 -> "Sony WH-1000XM4 · ${deviceTune()}"
        VeluneAudioPresets.SONY_XM5 -> "Sony WH-1000XM5 · ${deviceTune()}"
        VeluneAudioPresets.SENNHEISER_HD600 -> "Sennheiser HD600 · ${deviceTune()}"
        else -> fallback
    }
}
