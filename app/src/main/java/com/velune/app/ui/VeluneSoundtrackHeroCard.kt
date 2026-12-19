package com.velune.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.velune.app.ui.i18n.LocalVeluneStrings

@Composable
internal fun VeluneSoundtrackHeroCard(hero: StudioHero) {
    val strings = LocalVeluneStrings.current
    val playing = hero.isCurrent && hero.isPlaying
    DefaultSoundtrackCard(
        header = null,
        compactStage = false,
        backdropBleed = 0.dp,
        artworkUrl = hero.artistArtworkUrl,
        overline = if (hero.isCurrent) strings.nowPlaying else strings.homeSoundtrackRadio,
        overlineHighlight = null,
        title = strings.homeSoundtrackTodayTitle,
        lead = hero.lead,
        leadEmphasis = emptyList(),
        companionArtworkUrls = hero.companionArtworkUrls,
        playing = playing,
        resolving = hero.isCurrent && hero.isResolving,
        playLabel = if (playing) strings.pause else strings.playNow,
        onOpen = hero.onOpen
    )
}
