package com.velune.app.ui.i18n

internal data class SearchBrowseCopy(
    val browseTitle: String,
    val newReleasesDetail: String,
    val moodsAndGenres: String,
    val velunePicks: String
)

internal fun searchBrowseCopy(code: String): SearchBrowseCopy =
    VeluneL10n.app(code).memo("search_browse") { p ->
        SearchBrowseCopy(
            browseTitle = p["search_browse_browse_title"],
            newReleasesDetail = p["search_browse_new_releases_detail"],
            moodsAndGenres = p["search_browse_moods_and_genres"],
            velunePicks = p["search_browse_velune_picks"]
        )
    }

internal fun searchBrowseLocalizationCodes(): Set<String> = VeluneL10n.appLocales()
