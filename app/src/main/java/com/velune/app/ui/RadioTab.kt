package com.velune.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Radio
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Podcasts
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.velune.app.ui.shapes.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velune.app.domain.VeluneTab
import com.velune.app.domain.Track
import com.velune.app.feature.radio.RadioStation
import com.velune.app.feature.radio.isLiveRadio
import com.velune.app.ui.components.VelunePressScale
import com.velune.app.ui.components.velunePressable
import com.velune.app.ui.i18n.LocalVeluneStrings
import com.velune.app.ui.i18n.RadioTabCopy
import com.velune.app.ui.i18n.podcastCopy
import com.velune.app.ui.i18n.radioTabCopy
import com.velune.app.ui.theme.VeluneIsAppleMusic
import com.velune.app.ui.theme.VeluneIsAtelier
import com.velune.app.ui.theme.VeluneIsQobuz
import com.velune.app.ui.theme.VeluneIsSpotify
import com.velune.app.ui.theme.VeluneIsTorque
import com.velune.app.ui.theme.VeluneIsYouTubeMusic
import com.velune.app.ui.theme.VeluneSkinManagesLayout
import com.velune.app.ui.theme.VeluneText
import com.velune.app.ui.theme.VeluneTypeRhythm
import com.velune.app.viewmodel.VeluneUiState
import com.velune.app.viewmodel.VeluneViewModel

internal val VeluneRadioReplacesSearch: Boolean
    get() = VeluneIsAtelier || veluneSearchOwnsBrowse(VeluneIsSpotify, VeluneIsAppleMusic, VeluneIsQobuz || VeluneIsYouTubeMusic)

internal fun veluneBarTabs(
    order: List<VeluneTab>,
    radioReplacesSearch: Boolean,
    localMode: Boolean = false
): List<VeluneTab> = when {
    localMode -> com.velune.app.data.locallibrary.localModeBarTabs(order)
    radioReplacesSearch -> order.filterNot { it == VeluneTab.Search || it == VeluneTab.Radio } + VeluneTab.Radio
    else -> order
}

internal fun navStudioRows(order: List<VeluneTab>, radioReplacesSearch: Boolean): List<VeluneTab> =
    if (radioReplacesSearch) order - VeluneTab.Search else order

internal fun navStudioOrder(full: List<VeluneTab>, rows: List<VeluneTab>, radioReplacesSearch: Boolean): List<VeluneTab> {
    val at = full.indexOf(VeluneTab.Search)
    if (!radioReplacesSearch || at < 0) return rows
    return rows.toMutableList().apply { add(at.coerceAtMost(size), VeluneTab.Search) }
}

@Composable
internal fun rememberVeluneBarEntries(order: List<VeluneTab>): List<VeluneTabEntry> {
    val all = rememberVeluneTabEntries()
    val radio = VeluneRadioReplacesSearch
    val localMode = com.velune.app.ui.localmode.LocalVeluneLocalMode.current
    return remember(all, order, radio, localMode) {
        veluneBarTabs(order, radio, localMode).mapNotNull { tab -> all.firstOrNull { it.tab == tab } }
    }
}

internal fun radioTabEntry(code: String, nocturne: Boolean): VeluneTabEntry =
    VeluneTabEntry(VeluneTab.Radio, if (nocturne) Icons.Outlined.Radio else Icons.Rounded.Radio, Icons.Outlined.Radio, radioTabCopy(code).tab)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun VeluneTopBarSearchAction(onClick: () -> Unit) {
    val label = LocalVeluneStrings.current.search
    if (VeluneSkinManagesLayout) {
        IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) { Icon(Icons.Outlined.Search, label, tint = VeluneText) }
    } else {
        HomeHeaderIconButton(icon = Icons.Rounded.Search, contentDescription = label, polygon = MaterialShapes.Cookie4Sided, onClick = onClick)
    }
}

@Composable
internal fun VeluneTopLevelSearchRow(
    onSearch: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onJam: (() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit
) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        content()
        if (onJam != null) VeluneTopBarJamAction(onJam)
        if (onSearch != null) VeluneTopBarSearchAction(onSearch)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun VeluneTopBarJamAction(onClick: () -> Unit) {
    val label = LocalVeluneStrings.current.jamTitle
    if (VeluneSkinManagesLayout) {
        IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) { Icon(Icons.Rounded.Groups, label, tint = VeluneText) }
    } else {
        HomeHeaderIconButton(icon = Icons.Rounded.Groups, contentDescription = label, polygon = MaterialShapes.Cookie4Sided, onClick = onClick)
    }
}

@Composable
internal fun RadioTabScreen(viewModel: VeluneViewModel, state: VeluneUiState, backEnabled: Boolean) {
    val code = LocalVeluneStrings.current.code
    val copy = remember(code) { radioTabCopy(code) }
    val currentStationId = state.currentTrack?.takeIf { it.isLiveRadio() }?.id?.removePrefix("live-radio:")
    val onSearch = { viewModel.selectTab(VeluneTab.Search) }
    val togglePlay: (RadioStation) -> Unit = { station ->
        if (state.isPlaying && state.liveRadioStation?.uuid == station.uuid) viewModel.togglePlay() else viewModel.playLiveRadio(station)
    }
    when {
        com.velune.app.ui.theme.VeluneActivePalette.id == com.velune.app.ui.theme.PrismPaletteId ->
            PrismRadioScreen(state.languageCode, currentStationId, state.isPlaying, copy.tab, togglePlay, onSearch)
        com.velune.app.ui.theme.VeluneIsIvory -> IvoryRadioScreen(state.languageCode, currentStationId, state.isPlaying, copy.tab, togglePlay, onSearch)
        VeluneIsTorque -> TorqueRadioScreen(state.languageCode, currentStationId, state.isPlaying, copy.tab, togglePlay, onSearch)
        VeluneIsAtelier -> AtelierRadioScreen(state.languageCode, currentStationId, state.isPlaying, copy.tab, togglePlay, onSearch)
        com.velune.app.ui.theme.VeluneIsDefaultSkin -> DefaultRadioScreen(state.languageCode, currentStationId, state.isPlaying, copy.tab, togglePlay)
        else -> Box(Modifier.fillMaxSize()) {
            LiveRadioScreen(
                languageCode = state.languageCode,
                currentStationId = currentStationId,
                isPlaying = state.isPlaying,
                backEnabled = false,
                onBack = {},
                onPlay = viewModel::playLiveRadio,
                tabTitle = copy.tab,
                onSearch = onSearch
            )
        }
    }
}
