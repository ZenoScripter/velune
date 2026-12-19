package com.velune.app.nexus.playback

enum class VeluneTransitionReason {
    USER_NEXT,
    USER_PREVIOUS,
    USER_SELECT,
    AUTO_ADVANCE,
    REPEAT,
    ERROR_RECOVERY,
    QUEUE_REPLACED
}

data class VelunePlaybackSnapshot(
    val trackId: String,
    val positionMs: Long,
    val durationMs: Long,
    val ended: Boolean = false,
    val timestampMs: Long = System.currentTimeMillis()
) {
    val completionRatio: Double
        get() = if (durationMs <= 0L) 0.0 else positionMs.coerceIn(0L, durationMs).toDouble() / durationMs.toDouble()
}

sealed interface VelunePlaybackSignal {
    val trackId: String

    data class Completed(
        override val trackId: String,
        val completionRatio: Double,
        val reason: VeluneTransitionReason
    ) : VelunePlaybackSignal

    data class Skipped(
        override val trackId: String,
        val completionRatio: Double,
        val reason: VeluneTransitionReason
    ) : VelunePlaybackSignal

    data class Replayed(
        override val trackId: String
    ) : VelunePlaybackSignal

    data class Failed(
        override val trackId: String,
        val completionRatio: Double
    ) : VelunePlaybackSignal

    data class Transitioned(
        override val trackId: String,
        val completionRatio: Double,
        val reason: VeluneTransitionReason
    ) : VelunePlaybackSignal
}

class VelunePlaybackCoordinator(
    private val completionThreshold: Double = 0.82
) {
    init {
        require(completionThreshold in 0.5..1.0)
    }

    fun classify(
        snapshot: VelunePlaybackSnapshot,
        reason: VeluneTransitionReason
    ): VelunePlaybackSignal {
        val ratio = snapshot.completionRatio
        return when (reason) {
            VeluneTransitionReason.AUTO_ADVANCE -> if (snapshot.ended || ratio >= completionThreshold) {
                VelunePlaybackSignal.Completed(
                    trackId = snapshot.trackId,
                    completionRatio = if (snapshot.ended) 1.0 else ratio,
                    reason = reason
                )
            } else {
                VelunePlaybackSignal.Transitioned(snapshot.trackId, ratio, reason)
            }
            VeluneTransitionReason.REPEAT -> VelunePlaybackSignal.Replayed(snapshot.trackId)
            VeluneTransitionReason.ERROR_RECOVERY -> VelunePlaybackSignal.Failed(snapshot.trackId, ratio)
            VeluneTransitionReason.QUEUE_REPLACED -> VelunePlaybackSignal.Transitioned(snapshot.trackId, ratio, reason)
            VeluneTransitionReason.USER_NEXT,
            VeluneTransitionReason.USER_PREVIOUS,
            VeluneTransitionReason.USER_SELECT -> if (snapshot.ended || ratio >= completionThreshold) {
                VelunePlaybackSignal.Completed(snapshot.trackId, if (snapshot.ended) 1.0 else ratio, reason)
            } else {
                VelunePlaybackSignal.Skipped(snapshot.trackId, ratio, reason)
            }
        }
    }
}
