package com.velune.app.feature.player.domain

import com.velune.app.architecture.mobius.VeluneInit
import com.velune.app.architecture.mobius.VeluneNext

object PlayerInit : VeluneInit<PlayerModel, PlayerEffect> {
    override fun init(model: PlayerModel): VeluneNext<PlayerModel, PlayerEffect> {
        val normalized = model.normalized()
        val track = normalized.currentTrack
        return if (track == null) {
            VeluneNext.next(normalized)
        } else {
            VeluneNext.dispatch(
                normalized,
                PlayerEffect.PersistSnapshot(track, normalized.safePositionMs, normalized.isPlaying),
                PlayerEffect.LoadLyrics(track)
            )
        }
    }
}
