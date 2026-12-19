package com.velune.app.viewmodel

import com.velune.app.domain.PlayerBackgroundMode
import com.velune.app.domain.PlayerVisualMode
import com.velune.app.domain.ReactiveAuraPreset

fun VeluneViewModel.setPlayerVisualMode(mode: PlayerVisualMode) {
    val current = state.value.interfaceSettings
    if (current.playerVisualMode == mode) return
    setInterfaceSettings(current.copy(playerVisualMode = mode))
}

fun VeluneViewModel.setPlayerBackground(mode: PlayerBackgroundMode) {
    val current = state.value.interfaceSettings
    if (current.playerBackground == mode) return
    setInterfaceSettings(current.copy(playerBackground = mode))
}

fun VeluneViewModel.setReactiveAuraPreset(preset: ReactiveAuraPreset) {
    val current = state.value.interfaceSettings
    if (current.reactiveAuraPreset == preset) return
    setInterfaceSettings(current.copy(reactiveAuraPreset = preset))
}

fun VeluneViewModel.setReactiveAuraIntensity(intensity: Int) {
    val current = state.value.interfaceSettings
    val coerced = intensity.coerceIn(0, 100)
    if (current.reactiveAuraIntensity == coerced) return
    setInterfaceSettings(current.copy(reactiveAuraIntensity = coerced))
}

fun VeluneViewModel.setPlayerVolumeBar(visible: Boolean) {
    val current = state.value.interfaceSettings
    if (current.playerVolumeBar == visible) return
    setInterfaceSettings(current.copy(playerVolumeBar = visible))
}
