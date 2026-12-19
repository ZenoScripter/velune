package com.velune.app.desktop.app

import org.slf4j.LoggerFactory

internal object DesktopDiagnostics {
    private val logger = LoggerFactory.getLogger("Velune")

    fun background(operation: String, error: Throwable) {
        logger.warn("Background task failed: $operation", error)
    }
}
