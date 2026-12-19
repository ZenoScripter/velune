package com.velune.app.viewmodel

import com.velune.app.data.VelunePreferences
import com.velune.app.data.VelunePreferencesSnapshot
import com.velune.app.domain.VeluneCustomTheme
import com.velune.app.domain.VeluneCustomThemes
import com.velune.app.domain.VeluneHomeStudioSettings
import com.velune.app.domain.VeluneLyricsStudioSettings
import com.velune.app.domain.VeluneMiniPlayerStudioSettings
import com.velune.app.domain.VeluneNavigationStudioSettings
import com.velune.app.domain.VeluneYtMusicPairing
import com.velune.app.ui.theme.VeluneThemes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class AppearanceSettingsController(
    private val scope: CoroutineScope,
    private val uiState: MutableStateFlow<VeluneUiState>,
    private val preferences: VelunePreferences,
    startupSettings: VelunePreferencesSnapshot
) {
    private var pendingLyricsStudioWrites = 0
    private var lyricsStudioMutationGeneration = 0L
    private var pendingHomeStudioWrites = 0
    private var homeStudioMutationGeneration = 0L
    private var pendingMiniPlayerStudioWrites = 0
    private var miniPlayerStudioMutationGeneration = 0L
    private var pendingNavigationStudioWrites = 0
    private var navigationStudioMutationGeneration = 0L
    private val _miniPlayerStudio = MutableStateFlow(MiniPlayerStudioState(settings = startupSettings.miniPlayerStudioSettings))
    val miniPlayerStudio: StateFlow<MiniPlayerStudioState> = _miniPlayerStudio.asStateFlow()
    private val _navigationStudio = MutableStateFlow(NavigationStudioState(settings = startupSettings.navigationStudioSettings))
    val navigationStudio: StateFlow<NavigationStudioState> = _navigationStudio.asStateFlow()
    private val _customThemes = MutableStateFlow(
        VeluneCustomThemes.normalized(startupSettings.customThemes).also(VeluneThemes::setCustomThemes)
    )
    val customThemes: StateFlow<List<VeluneCustomTheme>> = _customThemes.asStateFlow()

    fun observePreferences() {
        scope.launch {
            preferences.lyricsStudioSettingsFlow.collect { settings ->
                if (pendingLyricsStudioWrites == 0 && settings == preferences.lyricsStudioSettings()) {
                    uiState.update { state -> state.copy(lyricsStudioSettings = settings) }
                }
            }
        }
        scope.launch {
            preferences.customThemesFlow.collect { themes ->
                val normalized = VeluneCustomThemes.normalized(themes)
                if (normalized != _customThemes.value) {
                    VeluneThemes.setCustomThemes(normalized)
                    _customThemes.value = normalized
                }
            }
        }
        scope.launch {
            preferences.homeStudioSettingsFlow.collect { settings ->
                if (pendingHomeStudioWrites == 0 && settings == preferences.homeStudioSettings()) {
                    uiState.update { state -> state.copy(homeStudioSettings = settings) }
                }
            }
        }
        scope.launch {
            preferences.miniPlayerStudioSettingsFlow.collect { settings ->
                if (pendingMiniPlayerStudioWrites == 0 && settings == preferences.miniPlayerStudioSettings()) {
                    _miniPlayerStudio.update { it.copy(settings = settings) }
                }
            }
        }
        scope.launch {
            preferences.navigationStudioSettingsFlow.collect { settings ->
                if (pendingNavigationStudioWrites == 0 && settings == preferences.navigationStudioSettings()) {
                    _navigationStudio.update { it.copy(settings = settings) }
                }
            }
        }
    }

    fun setThemePreset(value: String) {
        val normalized = VeluneThemes.normalize(value)
        preferences.setThemePreset(normalized)
        uiState.update { it.copy(themePreset = normalized) }
    }

    fun setThemeAccent(value: Int) {
        if (uiState.value.themeAccent == value) return
        preferences.setThemeAccent(value)
        uiState.update { it.copy(themeAccent = value) }
    }

    fun saveCustomTheme(theme: VeluneCustomTheme, apply: Boolean) {
        updateCustomThemes(VeluneCustomThemes.upsert(_customThemes.value, theme))
        if (apply) setThemePreset(theme.id)
    }

    fun duplicateCustomTheme(id: String, suffix: String) {
        updateCustomThemes(VeluneCustomThemes.duplicate(_customThemes.value, id, suffix))
    }

    fun deleteCustomTheme(id: String) {
        updateCustomThemes(VeluneCustomThemes.remove(_customThemes.value, id))
        if (uiState.value.themePreset == id) setThemePreset(VeluneThemes.defaultPresetId)
    }

    fun restoreDefaultTheme() {
        setThemeAccent(0)
        setThemePreset(VeluneThemes.defaultPresetId)
    }

    private fun updateCustomThemes(themes: List<VeluneCustomTheme>) {
        val normalized = VeluneCustomThemes.normalized(themes)
        if (normalized == _customThemes.value) return
        VeluneThemes.setCustomThemes(normalized)
        _customThemes.value = normalized
        preferences.setCustomThemes(normalized)
    }

    fun openThemeStudio() {
        uiState.update { it.copy(showThemeStudio = true) }
    }

    fun closeThemeStudio() {
        uiState.update { it.copy(showThemeStudio = false) }
    }

    fun openLyricsStudio() {
        uiState.update { it.copy(showLyricsStudio = true) }
    }

    fun closeLyricsStudio() {
        uiState.update { it.copy(showLyricsStudio = false) }
    }

    fun setLyricsStudioSettings(settings: VeluneLyricsStudioSettings) {
        val normalized = settings.normalized()
        val generation = ++lyricsStudioMutationGeneration
        pendingLyricsStudioWrites += 1
        uiState.update { it.copy(lyricsStudioSettings = normalized) }
        scope.launch(start = kotlinx.coroutines.CoroutineStart.UNDISPATCHED) {
            try {
                val saved = preferences.setLyricsStudioSettings(normalized)
                if (generation == lyricsStudioMutationGeneration) {
                    val resolved = if (saved) normalized else preferences.lyricsStudioSettings()
                    uiState.update { it.copy(lyricsStudioSettings = resolved) }
                }
            } finally {
                pendingLyricsStudioWrites -= 1
            }
        }
    }

    fun resetLyricsStudioSettings() {
        setLyricsStudioSettings(VeluneLyricsStudioSettings())
    }

    fun openHomeStudio() {
        uiState.update { it.copy(showHomeStudio = true) }
    }

    fun closeHomeStudio() {
        uiState.update { it.copy(showHomeStudio = false) }
    }

    fun setHomeStudioSettings(settings: VeluneHomeStudioSettings) {
        val normalized = settings.normalized()
        if (normalized == uiState.value.homeStudioSettings) return
        val generation = ++homeStudioMutationGeneration
        pendingHomeStudioWrites += 1
        uiState.update { it.copy(homeStudioSettings = normalized) }
        scope.launch(start = kotlinx.coroutines.CoroutineStart.UNDISPATCHED) {
            try {
                val saved = preferences.setHomeStudioSettings(normalized)
                if (generation == homeStudioMutationGeneration) {
                    val resolved = if (saved) normalized else preferences.homeStudioSettings()
                    uiState.update { it.copy(homeStudioSettings = resolved) }
                }
            } finally {
                pendingHomeStudioWrites -= 1
            }
        }
    }

    fun openMiniPlayerStudio() {
        _miniPlayerStudio.update { it.copy(visible = true) }
    }

    fun closeMiniPlayerStudio() {
        _miniPlayerStudio.update { it.copy(visible = false) }
    }

    fun setMiniPlayerStudioSettings(settings: VeluneMiniPlayerStudioSettings) {
        val normalized = settings.normalized()
        val previous = _miniPlayerStudio.value.settings
        if (normalized == previous) return
        val generation = ++miniPlayerStudioMutationGeneration
        pendingMiniPlayerStudioWrites += 1
        _miniPlayerStudio.update { it.copy(settings = normalized) }
        val navigation = _navigationStudio.value.settings
        val pairedNav = VeluneYtMusicPairing.navStyleFor(previous.style, normalized.style, navigation.style)
        if (pairedNav != navigation.style) setNavigationStudioSettings(navigation.withStyle(pairedNav))
        scope.launch(start = kotlinx.coroutines.CoroutineStart.UNDISPATCHED) {
            try {
                val saved = preferences.setMiniPlayerStudioSettings(normalized)
                if (generation == miniPlayerStudioMutationGeneration) {
                    val resolved = if (saved) normalized else preferences.miniPlayerStudioSettings()
                    _miniPlayerStudio.update { it.copy(settings = resolved) }
                }
            } finally {
                pendingMiniPlayerStudioWrites -= 1
            }
        }
    }

    fun openNavigationStudio() {
        _navigationStudio.update { it.copy(visible = true) }
    }

    fun closeNavigationStudio() {
        _navigationStudio.update { it.copy(visible = false) }
    }

    fun setNavigationStudioSettings(settings: VeluneNavigationStudioSettings) {
        val normalized = settings.normalized()
        val previous = _navigationStudio.value.settings
        if (normalized == previous) return
        val generation = ++navigationStudioMutationGeneration
        pendingNavigationStudioWrites += 1
        _navigationStudio.update { it.copy(settings = normalized) }
        val miniPlayer = _miniPlayerStudio.value.settings
        val pairedMini = VeluneYtMusicPairing.miniStyleFor(previous.style, normalized.style, miniPlayer.style)
        if (pairedMini != miniPlayer.style) setMiniPlayerStudioSettings(miniPlayer.withStyle(pairedMini))
        scope.launch(start = kotlinx.coroutines.CoroutineStart.UNDISPATCHED) {
            try {
                val saved = preferences.setNavigationStudioSettings(normalized)
                if (generation == navigationStudioMutationGeneration) {
                    val resolved = if (saved) normalized else preferences.navigationStudioSettings()
                    _navigationStudio.update { it.copy(settings = resolved) }
                }
            } finally {
                pendingNavigationStudioWrites -= 1
            }
        }
    }
}
