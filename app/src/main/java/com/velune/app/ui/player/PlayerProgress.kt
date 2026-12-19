@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
package com.velune.app.ui.player

import com.velune.app.ui.theme.*
import com.velune.app.ui.theme.VeluneIsNocturne

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.velune.app.player.PlaybackService
import com.velune.app.player.waveseek.WaveSeekStore
import com.velune.app.ui.components.PremiumSeekbar
import com.velune.app.ui.components.SeekbarThumbShape
import com.velune.app.ui.components.VeluneWavySeekbar
import com.velune.app.ui.components.formatSeekbarMillis
import com.velune.app.ui.theme.VelunePlayerDesign

internal enum class PlayerProgressStyle {
    Classic,
    Wavy,
    Expressive,
    Bars,
    Cinema
}

@Composable
internal fun PlayerProgress(
    positionMs: Long,
    bufferedPositionMs: Long,
    durationMs: Long,
    activeColor: Color,
    secondaryColor: Color,
    surfaces: PlayerSurfaceTokens,
    isPlaying: Boolean,
    playbackSpeed: Float,
    animationsEnabled: Boolean,
    motionActive: Boolean,
    compact: Boolean,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
    style: PlayerProgressStyle = PlayerProgressStyle.Classic
) {
    if (PlayerPrismStyle) {
        PrismSeekbar(positionMs, bufferedPositionMs, durationMs, onSeek, modifier, isPlaying)
        return
    }
    val context = LocalContext.current.applicationContext
    val activePlayer by PlaybackService.activePlayerFlow.collectAsStateWithLifecycle()
    val revision by WaveSeekStore.revision.collectAsStateWithLifecycle()
    val mediaId = activePlayer?.currentMediaItem?.mediaId.orEmpty()
    val waveform = remember(context, mediaId, durationMs, compact, revision) {
        WaveSeekStore.load(context, mediaId, durationMs)
            ?.bars(if (compact) 72 else 96)
    }

    val appearance = remember(style, activeColor, secondaryColor, motionActive, waveform, VeluneIsNocturne) {
        playerProgressAppearance(style, activeColor, secondaryColor, motionActive, waveform)
    }
    Column(modifier = modifier.fillMaxWidth()) {
        if (style == PlayerProgressStyle.Bars) {
            val bars = remember(waveform, mediaId) { emberSeekBars(waveform, mediaId) }
            EmberWaveSeek(
                bars = bars,
                positionMs = positionMs,
                durationMs = durationMs,
                activeColor = activeColor,
                interactionKey = mediaId,
                onSeek = onSeek
            )
        } else if (appearance.wavy) {
            VeluneWavySeekbar(
                positionMs = positionMs,
                durationMs = durationMs,
                isPlaying = isPlaying,
                animated = animationsEnabled && motionActive,
                activeColor = activeColor,
                inactiveColor = VelunePlayerDesign.TrackInactive,
                onSeek = onSeek,
                interactionKey = mediaId
            )
        } else {
            PremiumSeekbar(
                positionMs = positionMs,
                durationMs = durationMs,
                bufferedPositionMs = bufferedPositionMs,
                isPlaying = isPlaying,
                playbackSpeed = playbackSpeed,
                onSeekTo = { seekMs ->
                    if (durationMs > 0L) {
                        onSeek((seekMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f))
                    }
                },
                activeColor = activeColor,
                trailingColor = appearance.trailing,
                thumbColor = appearance.thumb,
                inactiveColor = VelunePlayerDesign.TrackInactive,
                animated = animationsEnabled,
                motionActive = appearance.motion,
                waveform = appearance.waveform,
                interactionKey = mediaId,
                thumbShape = appearance.thumbShape,
                flat = appearance.flat
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = -VelunePlayerDesign.SpaceXs)
                .padding(horizontal = VelunePlayerDesign.SpaceXxs),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PlayerTimeLabel(formatSeekbarMillis(positionMs), surfaces.contentMuted, compact)
            PlayerTimeLabel(
                if (durationMs > 0L) formatSeekbarMillis(durationMs) else "--:--",
                surfaces.contentFaint,
                compact
            )
        }
    }
}

private val TabularTimeStyle = TextStyle(fontFeatureSettings = "tnum")

@Composable
private fun PlayerTimeLabel(text: String, color: Color, compact: Boolean) {
    Text(
        text = text,
        color = color,
        fontSize = if (compact) 11.sp else 12.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.2.sp,
        style = TabularTimeStyle
    )
}

private class PlayerProgressAppearance(
    val wavy: Boolean, val trailing: Color, val thumb: Color, val motion: Boolean,
    val waveform: FloatArray?, val thumbShape: SeekbarThumbShape, val flat: Boolean = false
)

private fun playerProgressAppearance(style: PlayerProgressStyle, active: Color, secondary: Color, motion: Boolean, waveform: FloatArray?): PlayerProgressAppearance {
    val thumb = if (style == PlayerProgressStyle.Expressive) SeekbarThumbShape.Notched else SeekbarThumbShape.Round
    if (VeluneIsNocturne) return PlayerProgressAppearance(false, active, active, false, null, thumb)
    if (style == PlayerProgressStyle.Cinema) return PlayerProgressAppearance(false, Color.White.copy(alpha = 0.32f), Color.White, false, null, thumb, flat = true)
    return PlayerProgressAppearance(style == PlayerProgressStyle.Wavy, secondary, Color.White, motion, waveform, thumb)
}
