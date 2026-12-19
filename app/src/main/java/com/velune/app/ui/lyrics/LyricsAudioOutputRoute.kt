package com.velune.app.ui.lyrics

import androidx.compose.runtime.Composable
import com.velune.app.feature.audio.VeluneAudioOutputRoute
import com.velune.app.feature.audio.rememberVeluneAudioOutputState
import com.velune.app.feature.audio.resolveVelunePreTiramisuAudioOutputRoute
import com.velune.app.feature.audio.selectVeluneAudioOutputRoute
import com.velune.app.feature.audio.stableVeluneAudioRouteKey

typealias LyricsAudioOutputRoute = VeluneAudioOutputRoute

internal fun selectLyricsAudioOutputRoute(
    routes: List<LyricsAudioOutputRoute>,
    systemOrdered: Boolean
): LyricsAudioOutputRoute? = selectVeluneAudioOutputRoute(routes, systemOrdered)

internal fun stableLyricsAudioRouteKey(type: Int, address: String?): String? =
    stableVeluneAudioRouteKey(type, address)

@Composable
fun rememberLyricsAudioOutputRoute(): LyricsAudioOutputRoute? =
    rememberVeluneAudioOutputState().active

internal fun resolvePreTiramisuAudioOutputRoute(
    routes: List<LyricsAudioOutputRoute>,
    selectedRouteName: String?,
    selectedDeviceType: Int
): LyricsAudioOutputRoute? =
    resolveVelunePreTiramisuAudioOutputRoute(routes, selectedRouteName, selectedDeviceType)
