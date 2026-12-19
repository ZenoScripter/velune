package com.velune.app.ui.i18n

internal data class QueueSectionCopy(
    val played: String,
    val upNext: String
)

internal fun VeluneStrings.queueSectionCopy(): QueueSectionCopy =
    VeluneL10n.app(code).memo("queue_section") { p ->
        QueueSectionCopy(
            played = p["queue_section_played"],
            upNext = p["queue_section_up_next"]
        )
    }

internal fun VeluneStrings.localLibraryRecentFilterLabel(): String = VeluneL10n.app(code)["local_library_recent_filter_label"]
