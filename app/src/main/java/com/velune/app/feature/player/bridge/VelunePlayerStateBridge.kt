package com.velune.app.feature.player.bridge

import com.velune.app.feature.player.domain.PlayerModel
import com.velune.app.viewmodel.VeluneUiState

object VelunePlayerStateBridge {
    fun fromUiState(state: VeluneUiState): PlayerModel = PlayerModel(
        currentTrack = state.currentTrack,
        queue = state.queue,
        isPlaying = state.isPlaying,
        isResolving = state.isResolving,
        isVideoMode = state.isVideoMode,
        repeatMode = state.repeatMode,
        shuffleEnabled = state.shuffleEnabled,
        positionMs = state.positionMs,
        durationMs = state.durationMs,
        errorMessage = state.playerError
    ).normalized()
}
