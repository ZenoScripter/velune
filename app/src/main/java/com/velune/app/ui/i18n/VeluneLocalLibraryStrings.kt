package com.velune.app.ui.i18n

internal val localLibraryKeys = setOf(
    "localOnDevice",
    "localOnDeviceSubtitle",
    "localFolders",
    "localScanQuick",
    "localScanFull",
    "localRebuildVelune",
    "localScanning",
    "localScanUpToDate",
    "localScanSummary",
    "localEmpty",
    "localPermissionRequired",
    "localGrantPermission",
    "localUnknownArtist",
    "localUnknownAlbum",
    "localHideFolder",
    "localShowFolder",
    "localFileUnavailable",
    "localDuplicatesHidden"
)

internal fun localScanFailedLocalization(code: String): String =
    VeluneL10n.app(code)["core_local_scan_failed"]

internal fun localLibraryLocalizationEntries(code: String): Map<String, String> =
    coreOverlayEntries(code, localLibraryKeys)

internal fun localLibraryLocalizationCodes(): Set<String> = supportedLocalizationCodes()
