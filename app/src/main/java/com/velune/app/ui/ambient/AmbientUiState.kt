package com.velune.app.ui.ambient

import androidx.compose.runtime.Immutable
import com.velune.app.domain.VeluneAmbientSettings
import com.velune.app.domain.VeluneCanvasQuality
import com.velune.app.feature.motion.MotionArtwork

@Immutable
internal data class AmbientUiState(
    val hasTrack: Boolean = false,
    val title: String = "",
    val artist: String = "",
    val artworkUrl: String = "",
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val lyricLine: String = "",
    val motionArtwork: MotionArtwork? = null,
    val animationsEnabled: Boolean = true,
    val accentStart: Int = 0,
    val accentEnd: Int = 0,
    val canvasQuality: VeluneCanvasQuality = VeluneCanvasQuality.Auto,
    val settings: VeluneAmbientSettings = VeluneAmbientSettings()
) {
    val hasAccent: Boolean get() = accentStart != 0 && accentEnd != 0
}
