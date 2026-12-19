package com.velune.app.ui.i18n

import com.velune.app.domain.PlaylistTrackSort

fun PlaylistTrackSort.label(strings: VeluneStrings): String = when (this) {
    PlaylistTrackSort.Custom -> strings.librarySortCustomOrder
    PlaylistTrackSort.TitleAscending -> strings.librarySortAscending
    PlaylistTrackSort.TitleDescending -> strings.librarySortDescending
    PlaylistTrackSort.NewestFirst -> strings.librarySortNewestFirst
    PlaylistTrackSort.OldestFirst -> strings.librarySortOldestFirst
    PlaylistTrackSort.ShortestFirst -> strings.librarySortShortestFirst
    PlaylistTrackSort.LongestFirst -> strings.librarySortLongestFirst
}
