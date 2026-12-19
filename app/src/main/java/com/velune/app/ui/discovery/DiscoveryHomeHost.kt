package com.velune.app.ui.discovery

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.velune.app.domain.HomeStyle
import com.velune.app.ui.CuratedPlaylistsHost
import com.velune.app.ui.theme.VeluneSkinManagesLayout
import com.velune.app.viewmodel.DiscoveryViewModel

@Composable
internal fun DiscoveryHomeHost(
    factory: ViewModelProvider.Factory,
    open: Boolean,
    onOpenChange: (Boolean) -> Unit,
    backEnabled: Boolean,
    style: HomeStyle,
    animationsEnabled: Boolean,
    skinComposesDiscovery: Boolean,
    bottomInset: Dp,
    content: @Composable () -> Unit
) {
    val skinHidesDiscovery = VeluneSkinManagesLayout && !skinComposesDiscovery && !com.velune.app.ui.theme.VeluneIsMono && !com.velune.app.ui.theme.VeluneIsAtelier && !com.velune.app.ui.theme.VeluneIsTorque && !com.velune.app.ui.theme.VeluneIsIvory && com.velune.app.ui.theme.VeluneActivePalette.id != com.velune.app.ui.theme.PrismPaletteId &&
        !com.velune.app.ui.theme.VeluneIsYouTubeMusic && !com.velune.app.ui.theme.VeluneIsSpotify &&
        !com.velune.app.ui.theme.VeluneIsAppleMusic && !com.velune.app.ui.theme.VeluneIsQobuz
    val homeContent: @Composable () -> Unit = { CuratedPlaylistsHost(factory, bottomInset, backEnabled, content) }
    if (skinHidesDiscovery && !skinShowsDailyDiscovery()) {
        homeContent()
        return
    }
    val discovery: DiscoveryViewModel = viewModel(key = "velune-discovery", factory = factory)
    val openChange by rememberUpdatedState(onOpenChange)
    val handle = remember(discovery) {
        DiscoveryHomeHandle(
            state = discovery.state,
            onWarm = discovery::warm,
            onOpen = { openChange(true) },
            onRetry = discovery::retry,
            onOpenBubble = { level ->
                discovery.setLevel(level)
                openChange(true)
            },
            onPlayDaily = discovery::playDaily
        )
    }
    if (skinShowsDailyDiscovery()) LaunchedEffect(discovery) { discovery.warmDaily() }
    if (skinHidesDiscovery) {
        CompositionLocalProvider(LocalDailyDiscovery provides handle, content = homeContent)
        return
    }
    CompositionLocalProvider(LocalHomeDiscovery provides handle, LocalDailyDiscovery provides handle, content = homeContent)
    if (open) {
        DiscoveryScreen(
            viewModel = discovery,
            style = style,
            animationsEnabled = animationsEnabled,
            bottomInset = bottomInset,
            backEnabled = backEnabled,
            onDismiss = { openChange(false) },
            onOpenSaved = {
                openChange(false)
                discovery.openSavedPlaylist()
            }
        )
    }
}
