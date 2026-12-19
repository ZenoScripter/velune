package com.velune.app.widget

object VeluneWidgetBridge {
    @Volatile
    var onToggle: (() -> Unit)? = null

    @Volatile
    var onNext: (() -> Unit)? = null

    @Volatile
    var onPrevious: (() -> Unit)? = null

    @Volatile
    var onTrackCompleted: (() -> Unit)? = null

    fun clear() {
        onToggle = null
        onNext = null
        onPrevious = null
        onTrackCompleted = null
    }
}
