package com.velune.app.ui.i18n

internal data class VeluneUpdateReleaseCopy(
    val releaseReady: String,
    val releaseFrom: String,
    val releaseTo: String,
    val releaseHighlights: String,
    val releaseProtection: String,
    val releaseProtectionDetail: String
)

private fun updateReleaseCopy(
    ready: String,
    from: String,
    to: String,
    highlights: String,
    protection: String,
    protectionDetail: String
) = VeluneUpdateReleaseCopy(
    releaseReady = ready,
    releaseFrom = from,
    releaseTo = to,
    releaseHighlights = highlights,
    releaseProtection = protection,
    releaseProtectionDetail = protectionDetail
)

internal fun VeluneStrings.updateReleaseCopy(): VeluneUpdateReleaseCopy =
    VeluneL10n.app(code).memo("update_release") { p ->
        VeluneUpdateReleaseCopy(
            releaseReady = p["update_release_release_ready"],
            releaseFrom = p["update_release_release_from"],
            releaseTo = p["update_release_release_to"],
            releaseHighlights = p["update_release_release_highlights"],
            releaseProtection = p["update_release_release_protection"],
            releaseProtectionDetail = p["update_release_release_protection_detail"]
        )
    }

internal fun updateReleaseLocalizationCodes(): Set<String> = VeluneL10n.appLocales()
