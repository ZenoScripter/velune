package com.velune.app.viewmodel

import com.velune.app.domain.VeluneAudioSettings

internal class AudioSettingsPersistenceCoordinator(
    private val write: (VeluneAudioSettings) -> Unit
) {
    private val lock = Any()
    private var pending: VeluneAudioSettings? = null

    fun schedule(value: VeluneAudioSettings) {
        synchronized(lock) { pending = value }
    }

    fun persist(value: VeluneAudioSettings) {
        synchronized(lock) {
            if (pending != value) return
            write(value)
            pending = null
        }
    }

    fun flush() {
        synchronized(lock) {
            pending?.let(write)
            pending = null
        }
    }
}
