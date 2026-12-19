package com.velune.app.feature.motion

import com.velune.app.domain.VeluneCanvasQuality

enum class MotionCanvasSurface {
    Card,
    Immersive
}

data class MotionCanvasConditions(
    val unmetered: Boolean,
    val dataSaverActive: Boolean,
    val batterySaverActive: Boolean,
    val lowRamDevice: Boolean
)

data class MotionCanvasProfile(
    val maxDimensionPx: Int,
    val maxBitrateBps: Int,
    val forceHighestSupportedBitrate: Boolean
)

object MotionCanvasQualityPolicy {

    fun profile(
        quality: VeluneCanvasQuality,
        surface: MotionCanvasSurface,
        conditions: MotionCanvasConditions
    ): MotionCanvasProfile {
        val effective = effectiveQuality(quality, conditions)
        return when (effective) {
            VeluneCanvasQuality.DataSaver -> when (surface) {
                MotionCanvasSurface.Card -> MotionCanvasProfile(720, 1_200_000, false)
                MotionCanvasSurface.Immersive -> MotionCanvasProfile(720, 1_800_000, false)
            }
            VeluneCanvasQuality.High -> when (surface) {
                MotionCanvasSurface.Card -> MotionCanvasProfile(1_440, 8_000_000, true)
                MotionCanvasSurface.Immersive -> MotionCanvasProfile(2_160, 20_000_000, true)
            }
            VeluneCanvasQuality.Auto -> when (surface) {
                // Keep the default path identical to main so optional motion artwork
                // cannot become more aggressive than the proven playback baseline.
                MotionCanvasSurface.Card -> MotionCanvasProfile(1_280, 4_000_000, false)
                MotionCanvasSurface.Immersive -> MotionCanvasProfile(1_920, 8_000_000, false)
            }
        }
    }

    internal fun effectiveQuality(
        quality: VeluneCanvasQuality,
        conditions: MotionCanvasConditions
    ): VeluneCanvasQuality {
        if (conditions.batterySaverActive || conditions.lowRamDevice) return VeluneCanvasQuality.DataSaver
        if (conditions.dataSaverActive) return VeluneCanvasQuality.DataSaver
        return when (quality) {
            VeluneCanvasQuality.DataSaver -> VeluneCanvasQuality.DataSaver
            VeluneCanvasQuality.High ->
                if (conditions.unmetered) VeluneCanvasQuality.High else VeluneCanvasQuality.Auto
            VeluneCanvasQuality.Auto ->
                if (conditions.unmetered) VeluneCanvasQuality.Auto else VeluneCanvasQuality.DataSaver
        }
    }
}
