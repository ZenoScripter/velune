package com.velune.app.ui.i18n

internal val jamQrKeys = setOf(
    "jamScanQr",
    "jamScanToJoin",
    "jamCopyInvite",
    "jamInviteCopied",
    "jamScannerUnavailable",
    "jamQrUnavailable"
)

internal val VeluneStrings.jamScanQr: String get() = value("jamScanQr")
internal val VeluneStrings.jamScanToJoin: String get() = value("jamScanToJoin")
internal val VeluneStrings.jamCopyInvite: String get() = value("jamCopyInvite")
internal val VeluneStrings.jamInviteCopied: String get() = value("jamInviteCopied")
internal val VeluneStrings.jamScannerUnavailable: String get() = value("jamScannerUnavailable")
internal val VeluneStrings.jamQrUnavailable: String get() = value("jamQrUnavailable")

internal fun jamQrLocalizationEntries(code: String): Map<String, String> = coreOverlayEntries(code, jamQrKeys)
