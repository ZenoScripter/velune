package com.velune.app.domain

object VeluneAudioQuality {
    const val AUTO = "Auto"
    const val HIGH = "High"
    const val LOW = "Low"
    const val DEFAULT = HIGH

    fun normalize(value: String?): String = when (value?.trim()?.lowercase()) {
        "auto" -> AUTO
        "high" -> HIGH
        "low" -> LOW
        else -> DEFAULT
    }
}
