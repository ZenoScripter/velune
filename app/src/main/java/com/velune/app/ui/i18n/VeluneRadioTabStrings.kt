package com.velune.app.ui.i18n

internal data class RadioTabCopy(
    val tab: String,
    val forYou: String,
    val forYouSubtitle: String,
    val podcastsSubtitle: String
)

internal fun radioTabCopy(code: String): RadioTabCopy =
    VeluneL10n.app(code).memo("radio_tab") { p ->
        RadioTabCopy(
            tab = p["radio_tab_tab"],
            forYou = p["radio_tab_for_you"],
            forYouSubtitle = p["radio_tab_for_you_subtitle"],
            podcastsSubtitle = p["radio_tab_podcasts_subtitle"]
        )
    }

internal fun radioTabLocalizationCodes(): Set<String> = VeluneL10n.appLocales()
