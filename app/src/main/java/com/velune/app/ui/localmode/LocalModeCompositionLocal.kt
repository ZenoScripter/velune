package com.velune.app.ui.localmode

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf

internal val LocalVeluneLocalMode = compositionLocalOf { false }

internal val LocalVeluneLocalModeToggle = staticCompositionLocalOf<(Boolean) -> Unit> { {} }
