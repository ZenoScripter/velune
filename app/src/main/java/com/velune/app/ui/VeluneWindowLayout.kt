package com.velune.app.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp

internal val VeluneHorizontalSafeInsets: WindowInsets
    @Composable get() = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)

@Composable
private fun veluneWindowSize(): DpSize {
    val containerSize = LocalWindowInfo.current.containerSize
    return with(LocalDensity.current) {
        DpSize(containerSize.width.toDp(), containerSize.height.toDp())
    }
}

@Composable
internal fun veluneWindowIsCompactLandscape(): Boolean {
    val size = veluneWindowSize()
    return isVeluneCompactLandscape(size.width.value, size.height.value)
}

@Composable
internal fun veluneCompactLandscapeHeight(preferred: Dp, viewportShare: Float, minimum: Dp): Dp {
    val size = veluneWindowSize()
    return veluneCompactLandscapeHeightDp(
        preferredDp = preferred.value,
        widthDp = size.width.value,
        heightDp = size.height.value,
        viewportShare = viewportShare,
        minimumDp = minimum.value
    ).dp
}
