package com.velune.app.viewmodel

import com.velune.app.data.PlaybackSourceIdentity
import com.velune.app.data.SPOTIFY_CLIP_ID_PREFIX
import com.velune.app.data.isYoutubeShortTrack
import com.velune.app.domain.Track

internal fun VeluneUiState.withPublishedSamples(
    tracks: List<Track>,
    loading: Boolean = false,
    failed: Boolean = false
): VeluneUiState = copy(
    exploreSamples = tracks,
    isSamplesLoading = loading,
    samplesLoadFailed = failed
)

internal fun selectYoutubeShortSample(list: List<Track>, requested: Track): Track? {
    if (list.isEmpty()) return null
    val selected = list.firstOrNull { candidate -> sameYoutubeShortSample(candidate, requested) }
        ?: requested
    return selected.takeIf(::isYoutubeShortTrack)
}

internal fun sameYoutubeShortSample(left: Track, right: Track): Boolean {
    if (left.id.startsWith(SPOTIFY_CLIP_ID_PREFIX) || right.id.startsWith(SPOTIFY_CLIP_ID_PREFIX)) {
        return left.id == right.id
    }
    val videoId = PlaybackSourceIdentity.sourceVideoId(left)
    return videoId.isNotBlank() && videoId == PlaybackSourceIdentity.sourceVideoId(right)
}

internal fun samplePlaybackVideoMode(track: Track): Boolean = !track.id.startsWith(SPOTIFY_CLIP_ID_PREFIX)
