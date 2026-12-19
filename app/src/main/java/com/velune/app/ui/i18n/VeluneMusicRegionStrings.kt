package com.velune.app.ui.i18n

internal data class MusicRegionCopy(val title: String, val automatic: String)

internal fun musicRegionCopy(code: String): MusicRegionCopy =
    VeluneL10n.app(code).memo("music_region") { p ->
        MusicRegionCopy(
            title = p["music_region_title"],
            automatic = p["music_region_automatic"]
        )
    }
