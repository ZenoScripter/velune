package com.velune.app.ui.i18n

internal data class AppleArtistInfoCopy(
    val about: String,
    val hometown: String,
    val born: String,
    val formed: String,
    val genre: String,
    val topVideos: String
)

internal fun appleArtistInfoCopy(code: String): AppleArtistInfoCopy =
    VeluneL10n.app(code).memo("apple_artist") { p ->
        AppleArtistInfoCopy(
            about = p["apple_artist_about"],
            hometown = p["apple_artist_hometown"],
            born = p["apple_artist_born"],
            formed = p["apple_artist_formed"],
            genre = p["apple_artist_genre"],
            topVideos = p["apple_artist_top_videos"]
        )
    }

internal fun appleArtistInfoLocalizationCodes(): Set<String> = VeluneL10n.appLocales()
