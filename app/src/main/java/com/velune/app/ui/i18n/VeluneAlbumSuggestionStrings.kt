package com.velune.app.ui.i18n

fun VeluneStrings.moreByArtist(artist: String): String = moreByArtist(code, artist)

fun moreByArtist(code: String, artist: String): String =
    VeluneL10n.app(code).withText("album_suggestion_more_by_artist", artist.trim())
