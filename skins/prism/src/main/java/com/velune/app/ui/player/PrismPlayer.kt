package com.velune.app.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.velune.app.domain.PrismPlayerLayout
import com.velune.app.domain.RepeatMode
import com.velune.app.domain.Track
import com.velune.app.ui.PrismPlayDisc
import com.velune.app.ui.components.PlayerControlLabels
import com.velune.app.ui.components.formatSeekbarMillis
import com.velune.app.ui.components.veluneSliderFocus
import com.velune.app.ui.i18n.LocalVeluneStrings
import com.velune.app.ui.theme.*

@Composable
internal fun PrismPlayerScene(
    track: Track, slots: PlayerDeckSlots, artworkCap: Dp,
    metadata: @Composable () -> Unit, transport: @Composable () -> Unit, modifier: Modifier = Modifier,
    playing: Boolean = true, progress: Float = 0f, hasCanvas: Boolean = false
) {
    if (VeluneIsAtelier) {
        AtelierPlayerScene(track, slots, playing, progress, hasCanvas, metadata, transport, modifier)
        return
    }
    if (VeluneIsQobuz) {
        QobuzPlayerScene(track, slots, artworkCap, metadata, transport, modifier)
        return
    }
    if (VeluneIsYouTubeMusic) {
        YouTubeMusicPlayerScene(track, slots, artworkCap, playing, metadata, transport, modifier)
        return
    }
    if (VeluneIsAppleMusic) {
        AppleMusicPlayerScene(track, slots, artworkCap, playing, metadata, transport, modifier)
        return
    }
    if (VeluneIsTorque) {
        TorquePlayerScene(track, slots, metadata, transport, modifier)
        return
    }
    if (VeluneIsSpotify) {
        SpotifyPlayerScene(track, slots, artworkCap, metadata, transport, modifier)
        return
    }
    if (VeluneIsIvory) {
        IvoryPlayerScene(track, slots, artworkCap, metadata, transport, modifier)
        return
    }
    val focus = activePrismSettings.playerLayout == PrismPlayerLayout.Focus
    BoxWithConstraints(modifier.statusBarsPadding().navigationBarsPadding()) {
        val artSize = minOf(maxWidth - PrismDesign.gutter * 2, maxHeight * if (focus) 0.5f else 0.44f, artworkCap)
        val viewport = maxHeight
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = PrismDesign.gutter)) {
            Column(Modifier.fillMaxWidth().heightIn(min = viewport), verticalArrangement = Arrangement.SpaceBetween) {
                slots.header()
                Box(Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                    slots.stage(track, Modifier.size(artSize), PrismDesign.artworkCorner)
                }
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(if (focus) 14.dp else 6.dp)) {
                    if (focus) {
                        slots.progress(PlayerProgressStyle.Classic)
                        metadata()
                    } else {
                        metadata()
                        slots.engagement(track)
                        slots.progress(PlayerProgressStyle.Classic)
                    }
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) { transport() }
                Column(Modifier.fillMaxWidth().padding(bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    slots.dock(track)
                    if (focus) slots.engagement(track)
                }
            }
        }
    }
}

@Composable
internal fun PrismTransport(
    playing: Boolean, resolving: Boolean, shuffle: Boolean, repeat: RepeatMode,
    labels: PlayerControlLabels, onShuffle: () -> Unit, onPrevious: () -> Unit,
    onToggle: () -> Unit, onNext: () -> Unit, onRepeat: () -> Unit, modifier: Modifier = Modifier
) {
    if (VeluneIsAtelier) {
        AtelierTransport(playing, resolving, shuffle, repeat, labels, onShuffle, onPrevious, onToggle, onNext, onRepeat, modifier)
        return
    }
    if (VeluneIsMono) {
        MonoTransport(playing, resolving, shuffle, repeat, labels, onShuffle, onPrevious, onToggle, onNext, onRepeat, modifier)
        return
    }
    if (VeluneIsTorque) {
        TorqueTransport(playing, resolving, shuffle, repeat, labels, onShuffle, onPrevious, onToggle, onNext, onRepeat, modifier)
        return
    }
    if (VeluneIsQobuz) {
        QobuzTransport(playing, resolving, shuffle, repeat, labels, onShuffle, onPrevious, onToggle, onNext, onRepeat, modifier)
        return
    }
    if (VeluneIsYouTubeMusic) {
        YouTubeMusicTransport(playing, resolving, shuffle, repeat, labels, onShuffle, onPrevious, onToggle, onNext, onRepeat, modifier)
        return
    }
    if (PlayerAppleMusicStyle) {
        AppleMusicTransport(playing, resolving, shuffle, repeat, labels, onShuffle, onPrevious, onToggle, onNext, onRepeat, modifier)
        return
    }
    if (VeluneIsSpotify) {
        SpotifyTransport(playing, resolving, shuffle, repeat, labels, onShuffle, onPrevious, onToggle, onNext, onRepeat, modifier)
        return
    }
    if (VeluneIsIvory) {
        IvoryTransport(playing, resolving, shuffle, repeat, labels, onShuffle, onPrevious, onToggle, onNext, onRepeat, modifier)
        return
    }
    Row(modifier.fillMaxWidth().heightIn(min = 88.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        PrismModeButton(Icons.Rounded.Shuffle, labels.shuffle, shuffle, onShuffle)
        IconButton(onClick = onPrevious, modifier = Modifier.size(56.dp)) {
            Icon(Icons.Rounded.SkipPrevious, labels.previous, tint = VeluneText, modifier = Modifier.size(38.dp))
        }
        PrismPlayDisc(
            playing, resolving, 76.dp,
            Modifier.clip(CircleShape).clickable(role = Role.Button, onClick = onToggle)
                .semantics { contentDescription = if (playing) labels.pause else labels.play }
        )
        IconButton(onClick = onNext, modifier = Modifier.size(56.dp)) {
            Icon(Icons.Rounded.SkipNext, labels.next, tint = VeluneText, modifier = Modifier.size(38.dp))
        }
        PrismModeButton(if (repeat == RepeatMode.One) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat, labels.repeat, repeat != RepeatMode.Off, onRepeat)
    }
}

@Composable
private fun PrismModeButton(icon: ImageVector, label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(48.dp).clip(CircleShape).toggleable(value = active, role = Role.Switch, onValueChange = { onClick() }),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, label, tint = if (active) VeluneCyan else VeluneMuted, modifier = Modifier.size(24.dp))
        if (active) Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp).size(4.dp).clip(CircleShape).background(VeluneCyan))
    }
}

@Composable
internal fun PrismSeekbar(positionMs: Long, bufferedMs: Long, durationMs: Long, onSeek: (Float) -> Unit, modifier: Modifier = Modifier, playing: Boolean = true) {
    if (VeluneIsAtelier) {
        AtelierSeekbar(positionMs, durationMs, onSeek, modifier, playing)
        return
    }
    if (VeluneIsMono) {
        MonoSeekbar(positionMs, durationMs, onSeek, modifier, playing)
        return
    }
    if (VeluneIsTorque) {
        TorqueStrip(positionMs, durationMs, onSeek, modifier)
        return
    }
    if (VeluneIsQobuz) {
        QobuzSeekbar(positionMs, durationMs, onSeek, modifier)
        return
    }
    if (VeluneIsYouTubeMusic) {
        YouTubeMusicSeekbar(positionMs, bufferedMs, durationMs, onSeek, modifier)
        return
    }
    if (PlayerAppleMusicStyle) {
        AppleMusicSeekbar(positionMs, bufferedMs, durationMs, onSeek, modifier)
        return
    }
    if (VeluneIsSpotify) {
        SpotifySeekbar(positionMs, bufferedMs, durationMs, onSeek, modifier)
        return
    }
    if (VeluneIsIvory) {
        IvorySeekbar(positionMs, bufferedMs, durationMs, onSeek, modifier)
        return
    }
    PrismDefaultSeekbar(positionMs, bufferedMs, durationMs, onSeek, modifier)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PrismDefaultSeekbar(positionMs: Long, bufferedMs: Long, durationMs: Long, onSeek: (Float) -> Unit, modifier: Modifier) {
    var dragging by remember(durationMs) { mutableStateOf<Float?>(null) }
    val fraction = if (durationMs > 0L) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
    val sliderState = rememberSliderState(value = dragging ?: fraction, trackRange = 0f..1f)
    val seekLabel = LocalVeluneStrings.current.gestureActionSeek
    val trackShape = RoundedCornerShape(PrismDesign.seekbarHeight)
    SideEffect { sliderState.value = dragging ?: fraction }
    Column(modifier.fillMaxWidth()) {
        Slider(
            state = sliderState, onValueChange = { dragging = it },
            onValueChangeFinished = { dragging?.let(onSeek); dragging = null },
            enabled = durationMs > 0L, modifier = Modifier.veluneSliderFocus().fillMaxWidth().heightIn(min = 48.dp).semantics { contentDescription = seekLabel },
            thumb = { Box(Modifier.size(if (dragging != null) 18.dp else 12.dp).clip(CircleShape).background(VeluneText)) },
            track = { state ->
                Box(Modifier.fillMaxWidth().height(PrismDesign.seekbarHeight).clip(trackShape).background(PrismAccent.Hairline)) {
                    val buffered = if (durationMs > 0L) (bufferedMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
                    Box(Modifier.fillMaxWidth(buffered).fillMaxHeight().background(VeluneText.copy(alpha = 0.10f)))
                    Box(Modifier.fillMaxWidth(state.value.coerceIn(0f, 1f)).fillMaxHeight().clip(trackShape).background(PrismAccent.gradient()))
                }
            }
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatSeekbarMillis(dragging?.let { (durationMs * it).toLong() } ?: positionMs), style = MaterialTheme.typography.labelMedium, color = VeluneMuted)
            Text(formatSeekbarMillis(durationMs), style = MaterialTheme.typography.labelMedium, color = VeluneMuted)
        }
    }
}
