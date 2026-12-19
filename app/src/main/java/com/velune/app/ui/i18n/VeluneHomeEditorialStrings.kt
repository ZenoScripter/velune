package com.velune.app.ui.i18n

private val overlayKeys = setOf(
    "veluneSelection",
    "releasedToday",
    "justReleased",
    "chartTrending",
    "selectedForYou",
    "availableToday",
    "releasedThisWeek",
    "popularInCharts",
    "collectionsTitle",
    "collectionsSubtitle",
    "collectionFresh",
    "collectionLocal",
    "collectionWorkout",
    "collectionChill",
    "collectionFocus",
    "collectionParty",
    "collectionRap",
    "collectionPop",
    "collectionDiscovery",
    "collectionUpdatedToday",
    "collectionEditorial",
    "collectionCharts",
    "collectionRepeat",
    "collectionThrowback",
    "collectionGems"
)

internal fun homeEditorialLocalizationEntries(code: String): Map<String, String> = coreOverlayEntries(code, overlayKeys)
