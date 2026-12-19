package com.velune.app.ui.i18n

internal val experienceKeys: Set<String> = setOf(
    "veluneMix",
    "mixCreate",
    "mixStartRadio",
    "mixFamiliarLabel",
    "mixDiscoveryLabel",
    "surpriseMe",
    "saveSelection",
    "mixUnavailable",
    "yourSound",
    "yourSoundSubtitle",
    "dnaPeriodWeek",
    "dnaPeriodMonth",
    "dnaPeriodHalfYear",
    "dnaPeriodAll",
    "dnaDiscovery",
    "dnaRhythm",
    "dnaEmpty",
    "discoverMore"
)

internal fun experienceLocalizationEntries(code: String): Map<String, String> = coreOverlayEntries(code, experienceKeys)

internal fun experienceLocalizationCodes(): Set<String> = supportedLocalizationCodes()
