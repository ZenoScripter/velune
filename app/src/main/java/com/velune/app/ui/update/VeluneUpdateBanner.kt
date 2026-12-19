package com.velune.app.ui.update

import com.velune.app.ui.theme.VeluneOnAccent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velune.app.domain.AppUpdateInfo
import com.velune.app.ui.i18n.VeluneStrings
import com.velune.app.ui.i18n.updateReleaseCopy
import com.velune.app.ui.i18n.updateReleaseHighlights
import com.velune.app.ui.theme.VeluneCyan
import com.velune.app.ui.theme.VeluneGlassBorder
import com.velune.app.ui.theme.VeluneMuted
import com.velune.app.ui.theme.VelunePanel
import com.velune.app.ui.theme.VelunePanelSoft
import com.velune.app.ui.theme.VeluneText
import com.velune.app.ui.theme.VeluneViolet
import com.velune.app.update.formatUpdateDuration
import com.velune.app.update.formatUpdateTransferLine
import com.velune.app.update.updateUnitsFor
import com.velune.app.update.updateProgressPercent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import com.velune.app.ui.shapes.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape

sealed interface VeluneUpdatePhase {
    data object Idle : VeluneUpdatePhase

    data class Available(val update: AppUpdateInfo) : VeluneUpdatePhase

    data class Preparing(val versionName: String) : VeluneUpdatePhase

    data class Downloading(
        val versionName: String,
        val downloadedBytes: Long,
        val totalBytes: Long?,
        val bytesPerSecond: Double?,
        val elapsedMs: Long
    ) : VeluneUpdatePhase

    data class Ready(val versionName: String) : VeluneUpdatePhase

    data class Installing(val versionName: String) : VeluneUpdatePhase

    data class PermissionRequired(val versionName: String) : VeluneUpdatePhase

    data class Failed(val versionName: String) : VeluneUpdatePhase
}

@Composable
fun VeluneUpdateBanner(
    phase: VeluneUpdatePhase,
    strings: VeluneStrings,
    onUpdate: () -> Unit,
    onCancel: () -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (phase is VeluneUpdatePhase.Idle) return
    var notesExpanded by rememberSaveable(phaseIdentity(phase)) { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 10.dp, shape = BannerShape)
            .clip(BannerShape)
            .background(VelunePanel)
            .background(
                Brush.linearGradient(
                    listOf(
                        VeluneCyan.copy(alpha = if (phase is VeluneUpdatePhase.Available) 0.16f else 0.10f),
                        VeluneViolet.copy(alpha = 0.10f),
                        Color.Transparent
                    )
                )
            )
            .border(width = 1.dp, color = VeluneGlassBorder, shape = BannerShape)
    ) {
        Column(modifier = Modifier.padding(start = 18.dp, end = 10.dp, top = 16.dp, bottom = 12.dp)) {
            BannerHeader(
                phase = phase,
                title = phaseTitle(phase, strings),
                version = phaseVersion(phase),
                dismissLabel = strings.close,
                onDismiss = onDismiss.takeIf { isDismissible(phase) }
            )
            BannerBody(phase = phase, strings = strings, notesExpanded = notesExpanded)
            BannerActions(
                phase = phase,
                strings = strings,
                notesExpanded = notesExpanded,
                onToggleNotes = { notesExpanded = !notesExpanded },
                onUpdate = onUpdate,
                onCancel = onCancel,
                onRetry = onRetry
            )
        }
    }
}

@Composable
private fun BannerHeader(
    phase: VeluneUpdatePhase,
    title: String,
    version: String?,
    dismissLabel: String,
    onDismiss: (() -> Unit)?
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(updateBadgeShape())
                .background(if (phase is VeluneUpdatePhase.Failed) VeluneGlassBorder else VeluneCyan),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.SystemUpdateAlt,
                contentDescription = null,
                tint = if (phase is VeluneUpdatePhase.Failed) VeluneMuted else VeluneOnAccent,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = VeluneText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!version.isNullOrBlank()) {
                Text(
                    text = version,
                    color = VeluneCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .clip(CircleShape)
                        .background(VeluneCyan.copy(alpha = 0.14f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
        if (onDismiss != null) {
            IconButton(onClick = onDismiss, modifier = Modifier.size(44.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = dismissLabel,
                    tint = VeluneMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        } else {
            Spacer(modifier = Modifier.width(10.dp))
        }
    }
}

@Composable
private fun BannerBody(
    phase: VeluneUpdatePhase,
    strings: VeluneStrings,
    notesExpanded: Boolean
) {
    when (phase) {
        is VeluneUpdatePhase.Available -> {
            val notes = remember(strings.code, phase.update.latestVersionName) {
                strings.updateReleaseHighlights(phase.update.latestVersionName)
                    .joinToString(separator = "\n")
            }
            if (notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = notes,
                    color = VeluneMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    maxLines = if (notesExpanded) Int.MAX_VALUE else 2,
                    overflow = if (notesExpanded) TextOverflow.Clip else TextOverflow.Ellipsis,
                    modifier = if (notesExpanded) {
                        Modifier
                            .heightIn(max = 176.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(end = 10.dp)
                    } else {
                        Modifier.padding(end = 10.dp)
                    }
                )
            }
            val protection = strings.updateReleaseCopy()
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 10.dp)
            ) {
                Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = VeluneCyan,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = protection.releaseProtection,
                    color = VeluneMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        is VeluneUpdatePhase.Downloading -> {
            val percent = updateProgressPercent(phase.downloadedBytes, phase.totalBytes)
            Spacer(modifier = Modifier.height(10.dp))
            if (percent != null) DeterminateTrack(fraction = percent / 100f) else IndeterminateTrack()
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatUpdateTransferLine(
                        downloadedBytes = phase.downloadedBytes,
                        totalBytes = phase.totalBytes,
                        bytesPerSecond = phase.bytesPerSecond,
                        units = updateUnitsFor(strings.code)
                    ),
                    color = VeluneMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                val trailing = percent?.let { "$it%" } ?: formatUpdateDuration(phase.elapsedMs, updateUnitsFor(strings.code))
                if (trailing != null) {
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = trailing,
                        color = VeluneText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }

        is VeluneUpdatePhase.PermissionRequired -> {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = strings.updateAllowInstalls,
                color = VeluneMuted,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                modifier = Modifier.padding(end = 10.dp)
            )
        }

        is VeluneUpdatePhase.Preparing,
        is VeluneUpdatePhase.Installing,
        is VeluneUpdatePhase.Ready -> {
            Spacer(modifier = Modifier.height(10.dp))
            IndeterminateTrack()
        }

        is VeluneUpdatePhase.Failed,
        VeluneUpdatePhase.Idle -> Unit
    }
}

@Composable
private fun BannerActions(
    phase: VeluneUpdatePhase,
    strings: VeluneStrings,
    notesExpanded: Boolean,
    onToggleNotes: () -> Unit,
    onUpdate: () -> Unit,
    onCancel: () -> Unit,
    onRetry: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (phase) {
            is VeluneUpdatePhase.Available -> {
                QuietAction(
                    label = if (notesExpanded) strings.close else strings.whatsNew,
                    onClick = onToggleNotes
                )
                PrimaryAction(label = strings.update, onClick = onUpdate)
            }

            is VeluneUpdatePhase.Preparing,
            is VeluneUpdatePhase.Downloading -> QuietAction(label = strings.cancel, onClick = onCancel)

            is VeluneUpdatePhase.PermissionRequired -> PrimaryAction(label = strings.update, onClick = onRetry)

            is VeluneUpdatePhase.Failed -> PrimaryAction(label = strings.updateRetry, onClick = onRetry)

            is VeluneUpdatePhase.Ready,
            is VeluneUpdatePhase.Installing,
            VeluneUpdatePhase.Idle -> Unit
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun QuietAction(label: String, onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = VelunePanelSoft,
            contentColor = VeluneText
        ),
        shapes = ButtonDefaults.shapes()
    ) {
        Text(text = label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PrimaryAction(label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = VeluneCyan, contentColor = VeluneOnAccent),
        shapes = ButtonDefaults.shapes()
    ) {
        Text(text = label, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DeterminateTrack(fraction: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = 10.dp)
            .height(6.dp)
            .clip(TrackShape)
            .background(VeluneText.copy(alpha = 0.12f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .height(6.dp)
                .clip(TrackShape)
                .background(Brush.horizontalGradient(listOf(VeluneCyan, VeluneViolet)))
        )
    }
}

@Composable
private fun IndeterminateTrack() {
    val transition = rememberInfiniteTransition(label = "velune-update-track")
    val offset by transition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_150, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "velune-update-sweep"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = 10.dp)
            .height(6.dp)
            .clip(TrackShape)
            .background(VeluneText.copy(alpha = 0.12f))
    ) {
        Layout(
            content = {
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .clip(TrackShape)
                        .background(Brush.horizontalGradient(listOf(VeluneCyan, VeluneViolet)))
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) { measurables, constraints ->
            val trackWidth = constraints.maxWidth
            val segmentWidth = (trackWidth * 0.35f).toInt().coerceAtLeast(1)
            val placeable = measurables.first().measure(
                constraints.copy(minWidth = segmentWidth, maxWidth = segmentWidth)
            )
            layout(trackWidth, placeable.height) {
                placeable.placeRelative(x = (trackWidth * offset).toInt(), y = 0)
            }
        }
    }
}

internal fun veluneUpdateNoteLines(notes: String, version: String): List<String> {
    val versionKey = version.trim().lowercase()
    return notes
        .lineSequence()
        .map { it.trim() }
        .map { raw ->
            raw
                .replace(Regex("^#{1,6}\\s*"), "")
                .replace(Regex("^[-*•]+\\s*"), "")
                .replace(Regex("\\*\\*([^*]+)\\*\\*")) { match -> match.groupValues[1] }
                .replace(Regex("`([^`]+)`")) { match -> match.groupValues[1] }
                .replace(Regex("\\[([^\\]]+)]\\(([^)]+)\\)")) { match -> match.groupValues[1] }
                .replace("__", "")
                .replace("**", "")
                .trim()
        }
        .filter { line -> line.isNotBlank() && line != "---" && line.any { it.isLetterOrDigit() } }
        .filterNot { line ->
            val lower = line.lowercase()
            lower == "novità" ||
                lower == "changelog" ||
                lower.startsWith("velune v$versionKey") ||
                lower.startsWith("velune $versionKey") ||
                lower.startsWith("versione $versionKey")
        }
        .distinct()
        .take(12)
        .toList()
}

private val BannerShape = RoundedCornerShape(28.dp)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun updateBadgeShape(): Shape = MaterialShapes.Cookie9Sided.toShape()
private val TrackShape = RoundedCornerShape(2.dp)

private fun phaseIdentity(phase: VeluneUpdatePhase): String = when (phase) {
    VeluneUpdatePhase.Idle -> "idle"
    is VeluneUpdatePhase.Available -> "available:${phase.update.latestVersionName}"
    is VeluneUpdatePhase.Preparing -> "preparing:${phase.versionName}"
    is VeluneUpdatePhase.Downloading -> "downloading:${phase.versionName}"
    is VeluneUpdatePhase.Ready -> "ready:${phase.versionName}"
    is VeluneUpdatePhase.Installing -> "installing:${phase.versionName}"
    is VeluneUpdatePhase.PermissionRequired -> "permission:${phase.versionName}"
    is VeluneUpdatePhase.Failed -> "failed:${phase.versionName}"
}

private fun phaseTitle(phase: VeluneUpdatePhase, strings: VeluneStrings): String = when (phase) {
    VeluneUpdatePhase.Idle -> ""
    is VeluneUpdatePhase.Available -> strings.newUpdate
    is VeluneUpdatePhase.Preparing -> strings.updatePreparing
    is VeluneUpdatePhase.Downloading -> strings.updateDownloading
    is VeluneUpdatePhase.Ready -> strings.updateReadyToInstall
    is VeluneUpdatePhase.Installing -> strings.updateInstalling
    is VeluneUpdatePhase.PermissionRequired -> strings.updateReadyToInstall
    is VeluneUpdatePhase.Failed -> strings.updateFailed
}

private fun phaseVersion(phase: VeluneUpdatePhase): String? = when (phase) {
    VeluneUpdatePhase.Idle -> null
    is VeluneUpdatePhase.Available -> phase.update.latestVersionName
    is VeluneUpdatePhase.Preparing -> phase.versionName
    is VeluneUpdatePhase.Downloading -> phase.versionName
    is VeluneUpdatePhase.Ready -> phase.versionName
    is VeluneUpdatePhase.Installing -> phase.versionName
    is VeluneUpdatePhase.PermissionRequired -> phase.versionName
    is VeluneUpdatePhase.Failed -> phase.versionName
}?.takeIf { it.isNotBlank() }

private fun isDismissible(phase: VeluneUpdatePhase): Boolean = when (phase) {
    is VeluneUpdatePhase.Available,
    is VeluneUpdatePhase.Failed,
    is VeluneUpdatePhase.PermissionRequired -> true
    else -> false
}
