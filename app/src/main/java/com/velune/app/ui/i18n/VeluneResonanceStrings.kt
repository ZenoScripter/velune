package com.velune.app.ui.i18n

internal val resonanceKeys: Set<String> = linkedSetOf(
    "commentsLabel",
    "mostCommentedTracks",
    "tapToOpenComments",
    "noCommentsAvailable",
    "commentsDisabled",
    "monthlyListeners",
    "commentsOverline"
)

internal fun resonanceLocalizationEntries(code: String): Map<String, String> =
    coreOverlayEntries(code, resonanceKeys)

internal fun resonanceLocalizationCodes(): Set<String> = supportedLocalizationCodes()
