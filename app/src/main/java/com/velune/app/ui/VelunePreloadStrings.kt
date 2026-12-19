package com.velune.app.ui

import com.velune.app.ui.i18n.VeluneStrings

internal val VeluneStrings.preloadNextTrack: String
    get() = if (code == "it") "Precarica il brano successivo" else "Preload next track"

internal val VeluneStrings.preloadNextTrackSubtitle: String
    get() = if (code == "it") {
        "Prepara in anticipo il brano successivo per passaggi più rapidi. " +
            "Disattiva per ridurre l'attività di rete in background."
    } else {
        "Prepare the next track in advance for faster transitions. " +
            "Disable to reduce background network activity."
    }
