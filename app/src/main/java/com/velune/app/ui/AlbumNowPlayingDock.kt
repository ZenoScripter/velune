package com.velune.app.ui

import com.velune.app.ui.components.VeluneMediaTitle
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.velune.app.domain.Track
import com.velune.app.feature.radio.isLiveRadio
import com.velune.app.ui.components.VeluneDockProgress
import com.velune.app.ui.components.VeluneRowText
import com.velune.app.ui.components.veluneDockSurface
import com.velune.app.ui.theme.VeluneCardDesign
import com.velune.app.ui.theme.VeluneCyan
import com.velune.app.ui.theme.VeluneIsSpotify
import com.velune.app.ui.theme.VeluneMuted
import com.velune.app.ui.theme.VeluneText
import com.velune.app.ui.i18n.LocalVeluneStrings

@Composable
internal fun AlbumNowPlayingDock(
    track: Track,
    isPlaying: Boolean,
    isResolving: Boolean,
    progress: Float,
    animated: Boolean,
    onToggle: () -> Unit,
    onOpenPlayer: () -> Unit,
    modifier: Modifier = Modifier,
    onNext: (() -> Unit)? = null,
    nextEnabled: Boolean = true,
    nextLabel: String = ""
) {
    if (VeluneIsSpotify) {
        SpotifyNowPlayingBar(track, isPlaying, isResolving, progress, onToggle, onOpenPlayer, modifier, onNext, nextEnabled, nextLabel)
        return
    }
    if (YouTubeMusicDetailDock(track, isPlaying, isResolving, progress, onToggle, onOpenPlayer, modifier, onNext, nextEnabled, nextLabel)) return
    Column(
        modifier = modifier
            .fillMaxWidth()
            .veluneDockSurface()
            .clickable(onClick = onOpenPlayer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(start = 10.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(VeluneCardDesign.ThumbShape)
            ) {
                CoverImage(track, Modifier.fillMaxSize())
            }
            VeluneRowText(
                title = track.title,
                subtitle = track.artist,
                modifier = Modifier.weight(1f), explicit = track.explicit)
            MiniPlayerToggleButton(
                isPlaying = isPlaying,
                isResolving = isResolving,
                liveRadio = track.isLiveRadio(),
                progress = { progress },
                accent = VeluneCyan,
                animated = animated,
                onToggle = onToggle
            )
            if (onNext != null) {
                IconButton(onClick = onNext, enabled = nextEnabled) {
                    Icon(
                        Icons.Rounded.SkipNext,
                        contentDescription = nextLabel.ifBlank { LocalVeluneStrings.current.next },
                        tint = if (nextEnabled) VeluneText else VeluneMuted.copy(alpha = 0.4f)
                    )
                }
            }
        }
        VeluneDockProgress(progress = progress)
    }
}
