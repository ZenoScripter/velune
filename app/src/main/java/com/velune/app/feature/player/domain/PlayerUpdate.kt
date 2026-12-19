package com.velune.app.feature.player.domain

import com.velune.app.architecture.mobius.VeluneNext
import com.velune.app.architecture.mobius.VeluneUpdate
import com.velune.app.domain.RepeatMode
import com.velune.app.domain.Track

object PlayerUpdate : VeluneUpdate<PlayerModel, PlayerEvent, PlayerEffect> {
    override fun update(model: PlayerModel, event: PlayerEvent): VeluneNext<PlayerModel, PlayerEffect> {
        val safeModel = model.normalized()
        return when (event) {
            is PlayerEvent.TrackRequested -> onTrackRequested(safeModel, event)
            PlayerEvent.PlayClicked -> onPlayClicked(safeModel)
            PlayerEvent.PauseClicked -> onPauseClicked(safeModel)
            PlayerEvent.TogglePlayClicked -> if (safeModel.isPlaying) onPauseClicked(safeModel) else onPlayClicked(safeModel)
            PlayerEvent.StopClicked -> VeluneNext.dispatch(safeModel.copy(isPlaying = false, isResolving = false, positionMs = 0L, pendingSeekMs = null), PlayerEffect.StopPlayback)
            PlayerEvent.NextClicked -> VeluneNext.dispatch(safeModel.copy(errorMessage = null), PlayerEffect.SelectNextTrack)
            PlayerEvent.PreviousClicked -> VeluneNext.dispatch(safeModel.copy(errorMessage = null), PlayerEffect.SelectPreviousTrack)
            is PlayerEvent.SeekRequested -> onSeekRequested(safeModel, event)
            is PlayerEvent.ProgressChanged -> VeluneNext.next(safeModel.copy(positionMs = event.positionMs.coerceAtLeast(0L), durationMs = event.durationMs.coerceAtLeast(0L)))
            PlayerEvent.ResolveStarted -> VeluneNext.next(safeModel.copy(isResolving = true, errorMessage = null))
            is PlayerEvent.ResolveSucceeded -> onResolveSucceeded(safeModel, event.track)
            is PlayerEvent.ResolveFailed -> onResolveFailed(safeModel, event.message)
            PlayerEvent.PlaybackStarted -> VeluneNext.next(safeModel.copy(isPlaying = true, isResolving = false, errorMessage = null))
            PlayerEvent.PlaybackPaused -> VeluneNext.dispatch(safeModel.copy(isPlaying = false), PlayerEffect.PersistSnapshot(safeModel.currentTrack, safeModel.safePositionMs, false))
            PlayerEvent.PlaybackCompleted -> onPlaybackCompleted(safeModel)
            is PlayerEvent.QueueChanged -> VeluneNext.next(safeModel.copy(queue = event.queue).normalized())
            is PlayerEvent.VideoModeChanged -> onVideoModeChanged(safeModel, event.enabled)
            is PlayerEvent.RepeatModeChanged -> VeluneNext.next(safeModel.copy(repeatMode = event.repeatMode))
            is PlayerEvent.ShuffleChanged -> VeluneNext.next(safeModel.copy(shuffleEnabled = event.enabled))
            PlayerEvent.ErrorConsumed -> VeluneNext.next(safeModel.copy(errorMessage = null))
        }
    }

    private fun onTrackRequested(model: PlayerModel, event: PlayerEvent.TrackRequested): VeluneNext<PlayerModel, PlayerEffect> {
        val queue = event.queue.ifEmpty { model.queue }
        val nextModel = model.copy(
            currentTrack = event.track,
            queue = queue,
            isPlaying = event.startPlaying,
            isResolving = event.startPlaying,
            positionMs = 0L,
            durationMs = event.track.durationMs.coerceAtLeast(0L),
            errorMessage = null,
            pendingSeekMs = null
        ).normalized()
        return if (event.startPlaying) {
            VeluneNext.dispatch(nextModel, PlayerEffect.ResolveTrack(event.track, nextModel.isVideoMode), PlayerEffect.LoadLyrics(event.track))
        } else {
            VeluneNext.dispatch(nextModel, PlayerEffect.LoadLyrics(event.track), PlayerEffect.PersistSnapshot(event.track, 0L, false))
        }
    }

    private fun onPlayClicked(model: PlayerModel): VeluneNext<PlayerModel, PlayerEffect> {
        val track = model.currentTrack ?: return VeluneNext.next(model)
        return when {
            model.isResolving -> VeluneNext.next(model.copy(isPlaying = true, errorMessage = null))
            track.playableUrlFor(model.isVideoMode).isBlank() -> {
                val unresolvedTrack = track.clearResolvedStreams()
                VeluneNext.dispatch(
                    model.copy(
                        currentTrack = unresolvedTrack,
                        isPlaying = true,
                        isResolving = true,
                        errorMessage = null
                    ),
                    PlayerEffect.ResolveTrack(unresolvedTrack, model.isVideoMode)
                )
            }
            else -> VeluneNext.dispatch(model.copy(isPlaying = true, isResolving = false, errorMessage = null), PlayerEffect.StartPlayback(track))
        }
    }

    private fun onPauseClicked(model: PlayerModel): VeluneNext<PlayerModel, PlayerEffect> =
        VeluneNext.dispatch(model.copy(isPlaying = false), PlayerEffect.PausePlayback, PlayerEffect.PersistSnapshot(model.currentTrack, model.safePositionMs, false))

    private fun onSeekRequested(model: PlayerModel, event: PlayerEvent.SeekRequested): VeluneNext<PlayerModel, PlayerEffect> {
        val position = event.positionMs.coerceAtLeast(0L)
        return if (model.currentTrack == null) {
            VeluneNext.next(model.copy(positionMs = position, pendingSeekMs = position))
        } else {
            VeluneNext.dispatch(model.copy(positionMs = position, pendingSeekMs = position), PlayerEffect.SeekTo(position), PlayerEffect.PersistSnapshot(model.currentTrack, position, model.isPlaying))
        }
    }

    private fun onResolveSucceeded(model: PlayerModel, track: Track): VeluneNext<PlayerModel, PlayerEffect> {
        val updated = model.copy(currentTrack = track, isResolving = false, durationMs = track.durationMs.coerceAtLeast(0L), errorMessage = null)
        val effects = buildSet {
            if (model.isPlaying) add(PlayerEffect.StartPlayback(track))
            model.pendingSeekMs?.let { add(PlayerEffect.SeekTo(it)) }
            add(PlayerEffect.PersistSnapshot(track, updated.safePositionMs, updated.isPlaying))
        }
        return VeluneNext(updated.copy(pendingSeekMs = null), effects)
    }

    private fun onResolveFailed(model: PlayerModel, message: String): VeluneNext<PlayerModel, PlayerEffect> {
        val clean = message.trim().ifBlank { "Riproduzione non riuscita" }
        return VeluneNext.dispatch(model.copy(isPlaying = false, isResolving = false, errorMessage = clean), PlayerEffect.ReportPlaybackError(clean))
    }

    private fun onPlaybackCompleted(model: PlayerModel): VeluneNext<PlayerModel, PlayerEffect> =
        when {
            model.repeatMode == RepeatMode.One && model.currentTrack != null -> VeluneNext.dispatch(model.copy(positionMs = 0L, isPlaying = true), PlayerEffect.StartPlayback(model.currentTrack))
            model.queue.isNotEmpty() -> VeluneNext.dispatch(model.copy(positionMs = 0L), PlayerEffect.SelectNextTrack)
            else -> VeluneNext.dispatch(model.copy(isPlaying = false, positionMs = model.safeDurationMs), PlayerEffect.PersistSnapshot(model.currentTrack, model.safeDurationMs, false))
        }

    private fun onVideoModeChanged(model: PlayerModel, enabled: Boolean): VeluneNext<PlayerModel, PlayerEffect> {
        if (model.isVideoMode == enabled) {
            return VeluneNext.next(model.copy(errorMessage = null))
        }

        val unresolvedTrack = model.currentTrack?.clearResolvedStreams()
        val updated = model.copy(
            currentTrack = unresolvedTrack,
            isVideoMode = enabled,
            isResolving = unresolvedTrack != null && model.isPlaying,
            errorMessage = null
        )

        return if (unresolvedTrack != null && model.isPlaying) {
            VeluneNext.dispatch(updated, PlayerEffect.ResolveTrack(unresolvedTrack, enabled))
        } else {
            VeluneNext.next(updated)
        }
    }

    private fun Track.clearResolvedStreams(): Track =
        copy(streamUrl = "", videoStreamUrl = "")

    private fun Track.playableUrlFor(isVideoMode: Boolean): String =
        if (isVideoMode) videoStreamUrl else streamUrl
}
