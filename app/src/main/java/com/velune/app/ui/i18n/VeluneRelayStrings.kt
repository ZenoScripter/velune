package com.velune.app.ui.i18n

internal val relayKeyOrder = listOf(
    "relayTitle",
    "relaySubtitle",
    "relayThisDevice",
    "relayPlayingHere",
    "relayPlayingOn",
    "relayNearby",
    "relaySearching",
    "relayNoDevices",
    "relayOffline",
    "relayConnecting",
    "relayReconnecting",
    "relayConnected",
    "relayControl",
    "relayTransfer",
    "relayTakeHere",
    "relayDisconnect",
    "relayPairingTitle",
    "relayPairingBody",
    "relayPairingCode",
    "relayAllow",
    "relayDeny",
    "relayPairingWaiting",
    "relayPairingWaitingBody",
    "relayVisible",
    "relayVisibleBody",
    "relayDeviceName",
    "relayTrusted",
    "relayRevoke",
    "relayNoTrusted",
    "relayControllers",
    "relayLibrary",
    "relayLibrarySearch",
    "relayLibraryEmpty",
    "relayQueue",
    "relayVolume",
    "relayNothingPlaying",
    "relayNoticeTransferFailed",
    "relayNoticeSkipped",
    "relayNoticeNothing",
    "relayNoticeDenied",
    "relayNoticeBusy",
    "relayNoticeIdentity",
    "relayNoticeRevoked",
    "relayNoticeLost",
    "relayLoadMore",
    "relayPermissionBody",
    "relayPermissionAction"
)

internal val relayKeys: Set<String> = relayKeyOrder.toSet()

internal fun relayLocalizationEntries(code: String): Map<String, String> =
    coreOverlayEntries(code, relayKeyOrder)

internal fun relayText(template: String, device: String = "", count: Int = 0): String =
    template.replace("{device}", device).replace("{count}", count.toString())

internal val VeluneStrings.relayTitle: String get() = value("relayTitle")
internal val VeluneStrings.relaySubtitle: String get() = value("relaySubtitle")
internal val VeluneStrings.relayThisDevice: String get() = value("relayThisDevice")
internal val VeluneStrings.relayPlayingHere: String get() = value("relayPlayingHere")
internal val VeluneStrings.relayPlayingOn: String get() = value("relayPlayingOn")
internal val VeluneStrings.relayNearby: String get() = value("relayNearby")
internal val VeluneStrings.relaySearching: String get() = value("relaySearching")
internal val VeluneStrings.relayNoDevices: String get() = value("relayNoDevices")
internal val VeluneStrings.relayOffline: String get() = value("relayOffline")
internal val VeluneStrings.relayConnecting: String get() = value("relayConnecting")
internal val VeluneStrings.relayReconnecting: String get() = value("relayReconnecting")
internal val VeluneStrings.relayConnected: String get() = value("relayConnected")
internal val VeluneStrings.relayControl: String get() = value("relayControl")
internal val VeluneStrings.relayTransfer: String get() = value("relayTransfer")
internal val VeluneStrings.relayTakeHere: String get() = value("relayTakeHere")
internal val VeluneStrings.relayDisconnect: String get() = value("relayDisconnect")
internal val VeluneStrings.relayPairingTitle: String get() = value("relayPairingTitle")
internal val VeluneStrings.relayPairingBody: String get() = value("relayPairingBody")
internal val VeluneStrings.relayPairingCode: String get() = value("relayPairingCode")
internal val VeluneStrings.relayAllow: String get() = value("relayAllow")
internal val VeluneStrings.relayDeny: String get() = value("relayDeny")
internal val VeluneStrings.relayPairingWaiting: String get() = value("relayPairingWaiting")
internal val VeluneStrings.relayPairingWaitingBody: String get() = value("relayPairingWaitingBody")
internal val VeluneStrings.relayVisible: String get() = value("relayVisible")
internal val VeluneStrings.relayVisibleBody: String get() = value("relayVisibleBody")
internal val VeluneStrings.relayDeviceName: String get() = value("relayDeviceName")
internal val VeluneStrings.relayTrusted: String get() = value("relayTrusted")
internal val VeluneStrings.relayRevoke: String get() = value("relayRevoke")
internal val VeluneStrings.relayNoTrusted: String get() = value("relayNoTrusted")
internal val VeluneStrings.relayControllers: String get() = value("relayControllers")
internal val VeluneStrings.relayLibrary: String get() = value("relayLibrary")
internal val VeluneStrings.relayLibrarySearch: String get() = value("relayLibrarySearch")
internal val VeluneStrings.relayLibraryEmpty: String get() = value("relayLibraryEmpty")
internal val VeluneStrings.relayQueue: String get() = value("relayQueue")
internal val VeluneStrings.relayVolume: String get() = value("relayVolume")
internal val VeluneStrings.relayNothingPlaying: String get() = value("relayNothingPlaying")
internal val VeluneStrings.relayNoticeTransferFailed: String get() = value("relayNoticeTransferFailed")
internal val VeluneStrings.relayNoticeSkipped: String get() = value("relayNoticeSkipped")
internal val VeluneStrings.relayNoticeNothing: String get() = value("relayNoticeNothing")
internal val VeluneStrings.relayNoticeDenied: String get() = value("relayNoticeDenied")
internal val VeluneStrings.relayNoticeBusy: String get() = value("relayNoticeBusy")
internal val VeluneStrings.relayNoticeIdentity: String get() = value("relayNoticeIdentity")
internal val VeluneStrings.relayNoticeRevoked: String get() = value("relayNoticeRevoked")
internal val VeluneStrings.relayNoticeLost: String get() = value("relayNoticeLost")
internal val VeluneStrings.relayLoadMore: String get() = value("relayLoadMore")
internal val VeluneStrings.relayPermissionBody: String get() = value("relayPermissionBody")
internal val VeluneStrings.relayPermissionAction: String get() = value("relayPermissionAction")
