package com.velune.app.ui.i18n

internal fun volumeNormalizationTitle(code: String): String = VeluneL10n.app(code)["volume_normalization_title"]

internal fun volumeNormalizationSubtitle(code: String): String = VeluneL10n.app(code)["volume_normalization_subtitle"]

internal fun volumeNormalizationLocalizationCodes(): Set<String> = VeluneL10n.appLocales()
