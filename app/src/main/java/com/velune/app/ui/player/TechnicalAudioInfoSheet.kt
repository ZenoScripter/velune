@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package com.velune.app.ui.player

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.velune.app.domain.VeluneAudioSettings
import com.velune.app.domain.PlaybackStreamDescriptor
import com.velune.app.domain.PlaybackStreamKind
import com.velune.app.domain.Track
import com.velune.app.feature.audio.VeluneAudioOutputRoute
import com.velune.app.feature.audio.VeluneAudioOutputState
import com.velune.app.feature.audio.rememberVeluneAudioOutputState
import com.velune.app.feature.cast.RemotePlaybackState
import com.velune.app.player.NativeAudioIntegration
import com.velune.app.player.PlaybackService
import com.velune.app.player.enhanced.EnhancedAudioMetrics
import com.velune.app.ui.i18n.LocalVeluneStrings
import com.velune.app.ui.i18n.PureDirectCopy
import com.velune.app.ui.i18n.pureDirectString
import kotlin.math.roundToInt
import com.velune.app.ui.i18n.TechnicalAudioInfoCopy
import com.velune.app.ui.i18n.systemPlayerCopy
import com.velune.app.ui.i18n.technicalAudioInfoCopy
import com.velune.app.ui.settings.PureDirectRows
import com.velune.app.player.puredirect.PureDirectStatus
import com.velune.app.ui.theme.VeluneCyan
import com.velune.app.ui.theme.VeluneGlassBorder
import com.velune.app.ui.theme.VeluneMuted
import com.velune.app.ui.theme.VelunePanel
import com.velune.app.ui.theme.VeluneText
import java.util.Locale

private val TechnicalAudioCardShape = RoundedCornerShape(18.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TechnicalAudioInfoSheet(
    track: Track,
    audioSettings: VeluneAudioSettings,
    audioNormalization: Boolean,
    onDismiss: () -> Unit
) {
    val strings = LocalVeluneStrings.current
    val copy = strings.technicalAudioInfoCopy()
    val systemCopy = strings.systemPlayerCopy()
    val runtime by rememberPlayerAudioSpec()
    val player by PlaybackService.activePlayerFlow.collectAsStateWithLifecycle()
    val remotePlayback by PlaybackService.remotePlaybackStateFlow.collectAsStateWithLifecycle()
    val output = rememberVeluneAudioOutputState()
    val pureDirect by PlaybackService.pureDirectState.collectAsStateWithLifecycle()
    val effectiveRuntime = remember(runtime, remotePlayback.connected) {
        technicalRuntimeSpec(runtime, remotePlayback.connected)
    }
    val source = remember(track.playbackManifest) { selectedAudioDescriptor(track) }
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )

    val runtimeRows = remember(effectiveRuntime, player?.audioSessionId, copy, remotePlayback.connected) {
        if (remotePlayback.connected) {
            emptyList()
        } else {
            buildList {
                add(copy.codec to effectiveRuntime.codec.ifBlank { copy.unavailable })
                effectiveRuntime.bitrateKbps?.let { add(copy.bitrate to "$it kbps") }
                effectiveRuntime.sampleRateHz?.let { add(copy.sampleRate to formatTechnicalSampleRate(it)) }
                effectiveRuntime.channels?.let { add(copy.channels to formatTechnicalChannels(it)) }
                effectiveRuntime.mimeType.takeIf(String::isNotBlank)?.let { add(copy.mime to it) }
                effectiveRuntime.codecString.takeIf(String::isNotBlank)?.let { add(copy.codecId to it) }
                player?.audioSessionId?.takeIf { it > 0 }?.let { add(copy.audioSession to it.toString()) }
            }
        }
    }

    val sourceRows = remember(track.playbackManifest, track.source, copy) {
        buildSourceRows(track, source, copy)
    }

    val enhancedMetrics by PlaybackService.enhancedAudioMetricsFlow.collectAsStateWithLifecycle()
    val enhancedRows = remember(
        audioSettings.enhancedAudioEnabled,
        enhancedMetrics,
        effectiveRuntime.sampleRateHz,
        copy
    ) {
        buildEnhancedAudioRows(
            enabled = audioSettings.enhancedAudioEnabled,
            metrics = enhancedMetrics,
            sourceSampleRateHz = effectiveRuntime.sampleRateHz ?: source?.sampleRate,
            copy = copy
        )
    }

    val outputRows = remember(
        output,
        audioSettings,
        audioNormalization,
        copy,
        systemCopy,
        remotePlayback
    ) {
        buildTechnicalOutputRows(
            output = output,
            settings = audioSettings,
            audioNormalization = audioNormalization,
            copy = copy,
            systemCopy = systemCopy,
            remotePlayback = remotePlayback
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = VelunePanel
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 18.dp, end = 18.dp, bottom = 28.dp)
        ) {
            Text(
                text = copy.title,
                color = VeluneText,
                fontSize = 23.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = copy.subtitle,
                color = VeluneMuted,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 18.dp)
            )

            TechnicalAudioHero(
                codec = effectiveRuntime.codec.ifBlank { technicalSourceCodec(source).orEmpty().ifBlank { copy.unavailable } },
                quality = effectiveRuntime.bitrateKbps?.let { "$it kbps" }
                    ?: technicalSourceBitrateKbps(source)?.let { "$it kbps" }
                    ?: track.playbackManifest?.alternativeSource?.bitrateKbps?.takeIf { it > 0 }?.let { "$it kbps" }
                    ?: source?.qualityLabel?.takeIf(String::isNotBlank)
                    ?: copy.unavailable,
                sampleRate = effectiveRuntime.sampleRateHz?.let(::formatTechnicalSampleRate)
                    ?: source?.sampleRate?.takeIf { it > 0 }?.let(::formatTechnicalSampleRate)
                    ?: copy.unavailable
            )

            TechnicalAudioSection(copy.runtime, runtimeRows)
            TechnicalAudioSection(copy.source, sourceRows)
            if (pureDirect.status != PureDirectStatus.REQUESTED) {
                TechnicalAudioSection(copy.enhancedAudio, enhancedRows)
                TechnicalAudioSection(copy.outputAndDsp, outputRows)
            }
            if (pureDirect.selected != null && !remotePlayback.connected) {
                TechnicalAudioSection(pureDirectString(PureDirectCopy.TITLE), PureDirectRows(pureDirect))
            }
        }
    }
}

@Composable
private fun TechnicalAudioHero(codec: String, quality: String, sampleRate: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 18.dp),
        shape = RoundedCornerShape(22.dp),
        color = VeluneCyan.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, VeluneCyan.copy(alpha = 0.22f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TechnicalHeroMetric(codec, Modifier.weight(1f))
            TechnicalHeroMetric(quality, Modifier.weight(1f))
            TechnicalHeroMetric(sampleRate, Modifier.weight(1f))
        }
    }
}

@Composable
private fun TechnicalHeroMetric(value: String, modifier: Modifier = Modifier) {
    Text(
        text = value,
        color = VeluneText,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
private fun TechnicalAudioSection(title: String, rows: List<Pair<String, String>>) {
    if (rows.isEmpty()) return
    Text(
        text = title,
        color = VeluneCyan,
        fontSize = 10.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = 1.25.sp,
        modifier = Modifier.padding(start = 2.dp, bottom = 8.dp)
    )
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 18.dp),
        shape = TechnicalAudioCardShape,
        color = VeluneText.copy(alpha = 0.025f),
        border = BorderStroke(1.dp, VeluneGlassBorder.copy(alpha = 0.7f))
    ) {
        Column {
            rows.forEachIndexed { index, row ->
                TechnicalAudioRow(row.first, row.second)
                if (index != rows.lastIndex) {
                    HorizontalDivider(
                        color = VeluneGlassBorder.copy(alpha = 0.55f),
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TechnicalAudioRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = label,
            color = VeluneMuted,
            fontSize = 12.sp,
            modifier = Modifier.weight(0.42f)
        )
        Text(
            text = value,
            color = VeluneText,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(0.58f)
        )
    }
}

internal fun technicalRuntimeSpec(runtime: PlayerAudioSpec, remoteConnected: Boolean): PlayerAudioSpec =
    if (remoteConnected) PlayerAudioSpec() else runtime

internal fun buildTechnicalOutputRows(
    output: VeluneAudioOutputState,
    settings: VeluneAudioSettings,
    audioNormalization: Boolean,
    copy: TechnicalAudioInfoCopy,
    systemCopy: com.velune.app.ui.i18n.VeluneSystemPlayerCopy,
    remotePlayback: RemotePlaybackState
): List<Pair<String, String>> {
    if (remotePlayback.connected) {
        val device = remotePlayback.deviceName?.trim()?.takeIf(String::isNotBlank) ?: copy.remotePlayback
        return listOf(
            copy.output to device,
            copy.route to copy.remotePlayback,
            copy.engine to "Google Cast",
            copy.processing to copy.receiverManaged
        )
    }

    val route = output.active
    val routeType = technicalRouteLabel(route, systemCopy)
    return listOf(
        copy.output to (route?.displayName?.ifBlank { routeType } ?: routeType),
        copy.route to routeType,
        copy.volume to "${output.volumePercent}%",
        copy.engine to "Media3 · ExoPlayer",
        copy.path to technicalOutputPath(settings, copy),
        copy.processing to buildProcessingLabel(settings, audioNormalization, copy)
    )
}

internal fun selectedAudioDescriptor(track: Track): PlaybackStreamDescriptor? {
    val streams = track.playbackManifest?.streams.orEmpty()
    return streams.firstOrNull { it.selected && it.kind == PlaybackStreamKind.AUDIO }
        ?: streams.firstOrNull { it.selected && it.kind == PlaybackStreamKind.MUXED }
        ?: streams.firstOrNull { it.selected && it.kind == PlaybackStreamKind.HLS }
}

internal fun buildSourceRows(
    track: Track,
    stream: PlaybackStreamDescriptor?,
    copy: TechnicalAudioInfoCopy
): List<Pair<String, String>> {
    val manifest = track.playbackManifest
    val alternative = manifest?.alternativeSource
    return buildList {
        val provider = alternative?.providerId?.takeIf(String::isNotBlank)
            ?: manifest?.provider?.takeIf(String::isNotBlank)
            ?: track.source.takeIf(String::isNotBlank)
        provider?.let { add(copy.provider to it) }
        stream?.deliveryMethod?.name?.let { add(copy.delivery to it) }
        stream?.container?.takeIf(String::isNotBlank)?.uppercase(Locale.ROOT)?.let { add(copy.container to it) }
        technicalSourceCodec(stream)?.let { add(copy.codec to it) }
        technicalSourceBitrateKbps(stream)?.let { add(copy.bitrate to "$it kbps") }
        stream?.sampleRate?.takeIf { it > 0 }?.let { add(copy.sampleRate to formatTechnicalSampleRate(it)) }
        stream?.bitDepth?.takeIf { it > 0 }?.let { add(copy.bitDepth to "$it-bit") }
        stream?.qualityLabel?.takeIf(String::isNotBlank)?.let { add(copy.quality to it) }
        stream?.itag?.takeIf { it >= 0 }?.let { add(copy.streamId to "itag $it") }
        manifest?.loudnessDb?.takeIf { it.isFinite() }?.let {
            add(copy.loudness to String.format(Locale.ROOT, "%+.1f dB", it))
        }
        technicalLosslessState(stream)?.let { isLossless ->
            add(copy.lossless to if (isLossless) copy.yes else copy.no)
        }
        alternative?.let {
            add(copy.verifiedSource to "${it.providerId} · ${it.bitrateKbps} kbps · ${it.verdict.name}")
            add(copy.confidence to "${it.confidence.coerceIn(0, 100)}%")
        }
    }
}

private fun technicalLosslessState(stream: PlaybackStreamDescriptor?): Boolean? {
    val descriptor = stream ?: return null

    val codec = descriptor.codec.trim().lowercase(Locale.ROOT)
    val container = descriptor.container.trim().lowercase(Locale.ROOT)
    val mime = descriptor.mimeType.substringBefore(';').trim().lowercase(Locale.ROOT)
    if (
        codec.contains("flac") || codec.contains("alac") || codec.contains("pcm") ||
        container == "flac" || container == "alac" || container == "wav" ||
        mime == "audio/flac" || mime == "audio/x-flac" || mime == "audio/alac" || mime == "audio/wav"
    ) {
        return true
    }

    val knownLossy = codec.contains("mp4a") || codec.contains("aac") || codec.contains("opus") ||
        codec.contains("vorbis") || codec.contains("mp3") || codec.contains("ac-3") || codec.contains("ec-3") ||
        mime == "audio/mp4" || mime == "audio/mpeg" || mime == "audio/webm" || mime == "audio/aac" ||
        mime == "audio/ogg"
    return if (knownLossy) false else null
}

internal fun buildEnhancedAudioRows(
    enabled: Boolean,
    metrics: EnhancedAudioMetrics,
    sourceSampleRateHz: Int?,
    copy: TechnicalAudioInfoCopy
): List<Pair<String, String>> = buildList {
    if (!enabled) {
        add(copy.status to copy.off)
        return@buildList
    }

    if (metrics.bypassed) {
        add(copy.status to copy.bypassed)
        metrics.bypassReason?.let { reason ->
            add(copy.bypassReason to reason.label)
        }
    } else {
        add(copy.status to copy.active)
        add(copy.engine to "Velune Band Replication")
        val processingRate = sourceSampleRateHz?.takeIf { it > 0 } ?: 44_100
        add(copy.processing to "${formatTechnicalSampleRate(processingRate)} · 32-bit float")
        if (metrics.deficitConfidence > 0f) {
            add(copy.confidence to "${(metrics.deficitConfidence * 100).roundToInt()}%")
        }
    }
}

internal fun buildProcessingLabel(
    settings: VeluneAudioSettings,
    audioNormalization: Boolean,
    copy: TechnicalAudioInfoCopy
): String = buildList {
    val equalizerActive = settings.equalizerEnabled
    val replayGainActive = settings.replayGainActive
    val virtualizerActive = equalizerActive && settings.virtualizer > 0
    val preampActive = equalizerActive && settings.preampDb != 0f
    val limiterActive = settings.limiterEnabled &&
        (equalizerActive || virtualizerActive || replayGainActive || audioNormalization)

    if (audioNormalization) add(copy.normalization)
    if (equalizerActive) add(copy.equalizer)
    if (replayGainActive) add("ReplayGain ${settings.effectiveReplayGainMode.name}")
    if (limiterActive) add(copy.limiter)
    if (virtualizerActive) add("${copy.virtualizer} ${settings.virtualizer}%")
    if (preampActive) {
        add("${copy.preamp} ${String.format(Locale.ROOT, "%+.1f dB", settings.preampDb)}")
    }
}.ifEmpty { listOf(copy.none) }.joinToString(" · ")

internal fun technicalOutputPath(
    settings: VeluneAudioSettings,
    copy: TechnicalAudioInfoCopy,
    nativeSupported: Boolean = NativeAudioIntegration.isAaudioOutputSupported()
): String = when {
    settings.aaudioOutputEnabled && nativeSupported -> "AAudio / Oboe · ${copy.requested}"
    settings.aaudioOutputEnabled -> "AudioTrack · ${copy.fallback}"
    else -> "AudioTrack"
}

private fun technicalRouteLabel(
    route: VeluneAudioOutputRoute?,
    copy: com.velune.app.ui.i18n.VeluneSystemPlayerCopy
): String = when {
    route == null -> copy.systemManaged
    route.bluetooth -> copy.bluetooth
    route.wired -> copy.wired
    route.external -> copy.external
    route.speaker -> copy.speaker
    else -> copy.systemManaged
}

private fun PlaybackStreamDescriptor.effectiveBitrateKbps(): Int? =
    averageBitrate.takeIf { it > 0 }?.div(1_000)
        ?: bitrate.takeIf { it > 0 }?.div(1_000)

internal fun technicalSourceBitrateKbps(stream: PlaybackStreamDescriptor?): Int? =
    stream
        ?.takeUnless { it.kind == PlaybackStreamKind.MUXED || it.kind == PlaybackStreamKind.VIDEO }
        ?.effectiveBitrateKbps()

internal fun technicalSourceCodec(stream: PlaybackStreamDescriptor?): String? {
    val codec = stream?.codec?.trim()?.takeIf(String::isNotBlank) ?: return null
    if (stream.kind != PlaybackStreamKind.MUXED) return codec
    return codec.split(',')
        .asSequence()
        .map(String::trim)
        .firstOrNull { value ->
            val normalized = value.lowercase(Locale.ROOT)
            AUDIO_CODEC_PREFIXES.any { prefix -> normalized.startsWith(prefix) }
        }
}

private val AUDIO_CODEC_PREFIXES = listOf(
    "mp4a",
    "aac",
    "opus",
    "vorbis",
    "flac",
    "alac",
    "ac-3",
    "ec-3",
    "mp3"
)

internal fun formatTechnicalSampleRate(sampleRateHz: Int): String {
    if (sampleRateHz <= 0) return ""
    return if (sampleRateHz % 1_000 == 0) {
        "${sampleRateHz / 1_000} kHz"
    } else {
        String.format(Locale.ROOT, "%.1f kHz", sampleRateHz / 1_000f)
    }
}

internal fun formatTechnicalChannels(channels: Int): String = when (channels) {
    1 -> "1.0"
    2 -> "2.0"
    6 -> "5.1"
    8 -> "7.1"
    else -> "${channels.coerceAtLeast(0)} ch"
}
