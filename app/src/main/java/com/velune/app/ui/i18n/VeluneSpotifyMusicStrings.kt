package com.velune.app.ui.i18n

internal fun spotifyNewReleasesForYou(code: String): String = VeluneL10n.app(code)["spotify_new_releases_for_you"]

internal fun spotifyNewReleasesLocalizationCodes(): Set<String> = VeluneL10n.appLocales()
