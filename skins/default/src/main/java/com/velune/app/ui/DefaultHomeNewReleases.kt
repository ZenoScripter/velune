package com.velune.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.velune.app.domain.AlbumHit
import com.velune.app.ui.i18n.VeluneMonoHomeStrings
import com.velune.app.ui.theme.VeluneIsAppleMusic
import com.velune.app.ui.theme.VeluneIsAtelier
import com.velune.app.ui.theme.VeluneIsDefaultSkin
import com.velune.app.ui.theme.VeluneIsIvory
import com.velune.app.ui.theme.VeluneIsMono
import com.velune.app.ui.theme.VeluneIsQobuz
import com.velune.app.ui.theme.VeluneIsSpotify
import com.velune.app.ui.theme.VeluneIsTorque
import com.velune.app.ui.theme.VeluneIsYouTubeMusic
import com.velune.app.viewmodel.HomeViewModel

internal data class DefaultHomeAlbumShelf(val albums: List<AlbumHit>, val title: String)

@Composable
internal fun rememberDefaultHomeAlbumShelf(
    viewModel: HomeViewModel,
    enabled: Boolean,
    selectedChartId: String?,
    languageCode: String,
    personalAlbums: List<AlbumHit>,
    personalTitle: String
): DefaultHomeAlbumShelf {
    if (!homeAlbumsUseNewReleases(enabled)) {
        return remember(personalAlbums, personalTitle) { DefaultHomeAlbumShelf(personalAlbums, personalTitle) }
    }
    val newThisWeek by viewModel.appleNewThisWeek.collectAsStateWithLifecycle()
    LifecycleResumeEffect(selectedChartId, languageCode) {
        viewModel.ensureAppleNewThisWeek()
        onPauseOrDispose { }
    }
    return remember(newThisWeek.albums, personalAlbums, personalTitle, languageCode) {
        val releases = newThisWeek.albums.distinctBy(::atelierAlbumKey)
        if (releases.isEmpty()) DefaultHomeAlbumShelf(personalAlbums, personalTitle)
        else DefaultHomeAlbumShelf(releases, VeluneMonoHomeStrings.forCode(languageCode).newAlbums)
    }
}

internal fun homeAlbumsUseNewReleases(enabled: Boolean): Boolean = defaultHomeUsesNewReleases(enabled) || (enabled && VeluneIsSpotify)

internal fun defaultHomeUsesNewReleases(enabled: Boolean): Boolean =
    enabled && VeluneIsDefaultSkin && !VeluneIsTorque && !VeluneIsIvory &&
        !VeluneIsMono && !VeluneIsAtelier && !VeluneIsQobuz && !VeluneIsAppleMusic && !VeluneIsYouTubeMusic && !VeluneIsSpotify

@Composable
internal fun rememberDefaultHomePullRefresh(viewModel: HomeViewModel, enabled: Boolean, onPullRefresh: () -> Unit): () -> Unit {
    val active = homeAlbumsUseNewReleases(enabled)
    val latestRefresh by rememberUpdatedState(onPullRefresh)
    return remember(viewModel, active) {
        {
            latestRefresh()
            if (active) viewModel.ensureAppleNewThisWeek(force = true)
        }
    }
}
