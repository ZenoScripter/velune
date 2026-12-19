package com.velune.app.ui

enum class VeluneLayoutMode {
    Compact,
    Medium,
    Expanded
}

enum class VelunePlayerPane {
    Stacked,
    SideBySide
}

const val VeluneMediumWidthDp: Float = 600f
const val VeluneExpandedWidthDp: Float = 840f
const val VeluneCompactLandscapeMaxHeightDp: Float = 480f

fun isVeluneCompactLandscape(widthDp: Float, heightDp: Float): Boolean =
    heightDp > 0f && heightDp < VeluneCompactLandscapeMaxHeightDp && widthDp > heightDp

fun veluneCompactLandscapeVideoPaneWeight(widthDp: Float): Float =
    if (widthDp >= 760f) 1.5f else 1f

fun veluneCompactLandscapeHeightDp(
    preferredDp: Float,
    widthDp: Float,
    heightDp: Float,
    viewportShare: Float,
    minimumDp: Float
): Float {
    if (!isVeluneCompactLandscape(widthDp, heightDp)) return preferredDp
    val floor = minOf(minimumDp, preferredDp)
    return (heightDp * viewportShare).coerceIn(floor, preferredDp)
}

fun resolveVeluneLayoutMode(widthDp: Float, heightDp: Float): VeluneLayoutMode {
    val safeWidth = widthDp.coerceAtLeast(0f)
    val safeHeight = heightDp.coerceAtLeast(0f)
    return when {
        safeWidth >= VeluneExpandedWidthDp -> VeluneLayoutMode.Expanded
        safeWidth >= VeluneMediumWidthDp -> VeluneLayoutMode.Medium
        safeHeight > 0f && safeHeight < 400f && safeWidth >= 480f -> VeluneLayoutMode.Medium
        else -> VeluneLayoutMode.Compact
    }
}

fun resolvePlayerPane(widthDp: Float, heightDp: Float): VelunePlayerPane {
    val landscape = widthDp > heightDp
    val wideEnough = widthDp >= VeluneExpandedWidthDp || (landscape && widthDp >= VeluneMediumWidthDp)
    val tallEnough = heightDp >= 320f
    return if (wideEnough && tallEnough) VelunePlayerPane.SideBySide else VelunePlayerPane.Stacked
}

fun resolveNowPlayingPane(widthDp: Float, heightDp: Float, isVideoMode: Boolean): VelunePlayerPane =
    if (isVideoMode && !isVeluneCompactLandscape(widthDp, heightDp)) {
        VelunePlayerPane.Stacked
    } else {
        resolvePlayerPane(widthDp, heightDp)
    }

fun veluneContentMaxWidthDp(mode: VeluneLayoutMode): Float = when (mode) {
    VeluneLayoutMode.Compact -> 560f
    VeluneLayoutMode.Medium -> 720f
    VeluneLayoutMode.Expanded -> 1080f
}

fun velunePlayerArtworkMaxWidthDp(pane: VelunePlayerPane, mode: VeluneLayoutMode): Float = when {
    pane == VelunePlayerPane.SideBySide -> 460f
    mode == VeluneLayoutMode.Compact -> 520f
    else -> 560f
}

fun veluneMiniPlayerMaxWidthDp(mode: VeluneLayoutMode): Float = when (mode) {
    VeluneLayoutMode.Compact -> Float.POSITIVE_INFINITY
    VeluneLayoutMode.Medium -> 640f
    VeluneLayoutMode.Expanded -> 760f
}

fun veluneFoldAwareGutterDp(mode: VeluneLayoutMode, compactPlayer: Boolean): Float = when {
    mode == VeluneLayoutMode.Expanded -> 34f
    mode == VeluneLayoutMode.Medium -> 28f
    compactPlayer -> 18f
    else -> 22f
}
