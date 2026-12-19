package com.velune.app.player.automix

import com.velune.app.automix.analysis.BeatActivationModel

object AutoMixNativeRuntime {
    const val available: Boolean = false

    fun open(path: String): BeatActivationModel? = null

    fun close(model: BeatActivationModel) = Unit
}
