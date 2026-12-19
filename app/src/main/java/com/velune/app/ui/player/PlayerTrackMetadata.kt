package com.velune.app.ui.player

import com.velune.app.ui.components.VeluneMarqueeSpec
import com.velune.app.ui.components.VeluneMediaTitle

import com.velune.app.ui.theme.*
import com.velune.app.ui.theme.VeluneIsNocturne

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.outlined.ThumbUp as OutlinedThumbUp
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.draw.clip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velune.app.domain.Track
import com.velune.app.ui.components.PlayerGlassIconButton
import com.velune.app.ui.components.veluneMarquee
import com.velune.app.ui.components.rememberVeluneFavoriteMorphShape
import com.velune.app.ui.theme.VeluneHapticAction
import com.velune.app.ui.theme.VeluneMotion
import com.velune.app.ui.theme.VelunePlayerDesign
import com.velune.app.ui.theme.VeluneTypeRhythm
import com.velune.app.ui.theme.LocalVeluneHaptics

private const val FavoritePopScale = 1.14f

@Composable
internal fun PlayerTrackMetadata(
    track: Track,
    isFavorite: Boolean,
    surfaces: PlayerSurfaceTokens,
    animationsEnabled: Boolean,
    stepDirection: Int,
    compact: Boolean,
    openArtistLabel: String,
    favoritesLabel: String,
    onArtistClick: (Int) -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
    moreLabel: String = "",
    onMore: (() -> Unit)? = null
) {
    val appleMusic = PlayerAppleMusicStyle
    val prism = PlayerPrismStyle
    val titleSize = metadataTitleSize(compact, appleMusic, prism)
    val artistSize = metadataArtistSize(compact, appleMusic)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (com.velune.app.ui.theme.VeluneIsAtelier) Spacer(modifier = Modifier.width(VelunePlayerDesign.MinimumTouchTarget + VelunePlayerDesign.SpaceMd))
        AnimatedContent(
            targetState = track,
            modifier = Modifier.weight(1f),
            transitionSpec = { VeluneMotion.trackChange(animationsEnabled, stepDirection) },
            contentKey = { it.id },
            label = "player-metadata"
        ) { shown ->
            val isCurrent = shown.id == track.id
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = if (com.velune.app.ui.theme.VeluneIsAtelier) Alignment.CenterHorizontally else Alignment.Start
            ) {
                VeluneMediaTitle(
                    text = shown.title,
                    explicit = shown.explicit,
                    color = if (VeluneIsQobuz) QobuzDesign.playerContent else surfaces.content,
                    fontSize = titleSize,
                    lineHeight = VeluneTypeRhythm.lineHeight(titleSize),
                    fontWeight = metadataTitleWeight(appleMusic, prism),
                    letterSpacing = metadataTitleLetterSpacing(appleMusic),
                    maxLines = if (animationsEnabled) 1 else 2,
                    overflow = TextOverflow.Ellipsis,
                    marqueeEnabled = animationsEnabled,
                    iterations = VeluneMarqueeSpec.PlayerIterations,
                    initialDelayMillis = VeluneMarqueeSpec.PlayerInitialDelayMillis,
                    velocity = VeluneMarqueeSpec.PlayerVelocity
                )
                PlayerArtistText(
                    track = shown,
                    color = if (VeluneIsQobuz) QobuzDesign.playerContentSecondary else surfaces.contentMuted,
                    style = TextStyle(
                        fontFamily = MaterialTheme.typography.titleMedium.fontFamily,
                        fontSize = artistSize,
                        lineHeight = VeluneTypeRhythm.lineHeight(artistSize),
                        fontWeight = metadataArtistWeight(appleMusic),
                        letterSpacing = (-0.1).sp
                    ),
                    onClickLabel = openArtistLabel,
                    onArtistClick = onArtistClick,
                    enabled = isCurrent
                )
            }
        }
        Spacer(modifier = Modifier.width(VelunePlayerDesign.SpaceMd))
        PlayerFavoriteButton(
            trackId = track.id,
            isFavorite = isFavorite,
            surfaces = surfaces,
            label = favoritesLabel,
            animated = animationsEnabled,
            onToggle = onToggleFavorite
        )
        if (onMore != null) AppleMusicPlayerMoreButton(moreLabel, onMore)
    }
}

@Composable
private fun AppleMusicPlayerMoreButton(label: String, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(VelunePlayerDesign.MinimumTouchTarget)) {
        Box(
            Modifier.size(30.dp).clip(androidx.compose.foundation.shape.CircleShape).background(AppleMusicVibrant.quaternary),
            contentAlignment = Alignment.Center
        ) {
            Icon(PlayerIcons.more, label, tint = AppleMusicVibrant.primary, modifier = Modifier.size(19.dp))
        }
    }
}

private fun metadataTitleSize(compact: Boolean, appleMusic: Boolean, prism: Boolean): TextUnit = when {
    VeluneIsQobuz -> 18.sp
    com.velune.app.ui.theme.VeluneIsMono -> 24.sp
    com.velune.app.ui.theme.VeluneIsAtelier -> 20.sp
    VeluneIsYouTubeMusic -> 24.sp
    VeluneIsSpotify -> 22.sp
    appleMusic -> 20.sp
    prism -> 23.sp
    VeluneIsNocturne -> if (compact) 22.sp else 25.sp
    compact -> 23.sp
    else -> 27.sp
}

private fun metadataArtistSize(compact: Boolean, appleMusic: Boolean): TextUnit = when {
    VeluneIsQobuz -> 16.sp
    com.velune.app.ui.theme.VeluneIsMono -> 15.sp
    com.velune.app.ui.theme.VeluneIsAtelier -> 13.sp
    VeluneIsYouTubeMusic -> 16.sp
    VeluneIsSpotify -> 16.sp
    appleMusic -> 20.sp
    compact -> 15.sp
    else -> 16.5.sp
}

private fun metadataTitleWeight(appleMusic: Boolean, prism: Boolean): FontWeight = when {
    VeluneIsQobuz -> FontWeight.Bold
    com.velune.app.ui.theme.VeluneIsMono -> FontWeight.Bold
    com.velune.app.ui.theme.VeluneIsAtelier -> FontWeight.Medium
    VeluneIsYouTubeMusic -> FontWeight.Bold
    VeluneIsSpotify -> FontWeight.Bold
    appleMusic -> FontWeight.Medium
    VeluneIsNocturne || prism -> FontWeight.Medium
    else -> FontWeight.ExtraBold
}

private fun metadataTitleLetterSpacing(appleMusic: Boolean): TextUnit =
    if (VeluneIsQobuz) 0.sp else if (VeluneIsSpotify) (-0.4).sp else if (VeluneIsYouTubeMusic) (-0.2).sp else if (appleMusic) (-0.3).sp else (-0.8).sp

private fun metadataArtistWeight(appleMusic: Boolean): FontWeight =
    if (VeluneIsSpotify || appleMusic || VeluneIsYouTubeMusic || VeluneIsQobuz) FontWeight.Normal else FontWeight.Medium

@Composable
internal fun PlayerFavoriteButton(
    trackId: String,
    isFavorite: Boolean,
    surfaces: PlayerSurfaceTokens,
    label: String,
    animated: Boolean,
    onToggle: () -> Unit
) {
    val haptics = LocalVeluneHaptics.current
    val pop = rememberFavoritePop(trackId, isFavorite, animated)
    val handleToggle = {
        haptics.perform(VeluneHapticAction.Favorite)
        onToggle()
    }
    when {
        VeluneIsSpotify -> SpotifyPlayerFavoriteButton(isFavorite, label, pop.value, handleToggle)
        VeluneIsYouTubeMusic -> YouTubeMusicPlayerFavoriteButton(isFavorite, label, pop.value, handleToggle)
        VeluneIsQobuz -> QobuzPlayerFavoriteButton(isFavorite, label, handleToggle)
        com.velune.app.ui.theme.VeluneIsMono -> MonoPlayerFavoriteButton(isFavorite, label, pop.value, handleToggle)
        PlayerAppleMusicStyle -> AppleMusicPlayerFavoriteButton(isFavorite, label, pop.value, handleToggle)
        else -> DefaultPlayerFavoriteButton(isFavorite, surfaces, label, animated, pop.value, handleToggle)
    }
}

@Composable
private fun SpotifyPlayerFavoriteButton(
    isFavorite: Boolean,
    label: String,
    scale: Float,
    onToggle: () -> Unit
) {
    IconButton(
        onClick = onToggle,
        modifier = Modifier.size(VelunePlayerDesign.MinimumTouchTarget)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .semantics { toggleableState = ToggleableState(isFavorite) }
    ) {
        Icon(
            if (isFavorite) Icons.Rounded.CheckCircle else Icons.Rounded.AddCircleOutline, label,
            tint = if (isFavorite) SpotifyDesign.green else SpotifyDesign.text, modifier = Modifier.size(28.dp)
        )
    }
}

@Composable
private fun YouTubeMusicPlayerFavoriteButton(
    isFavorite: Boolean,
    label: String,
    scale: Float,
    onToggle: () -> Unit
) {
    IconButton(
        onClick = onToggle,
        modifier = Modifier.size(VelunePlayerDesign.MinimumTouchTarget)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .semantics { toggleableState = ToggleableState(isFavorite) }
    ) {
        Icon(if (isFavorite) Icons.Rounded.ThumbUp else Icons.Outlined.OutlinedThumbUp, label, tint = Color.White, modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun AppleMusicPlayerFavoriteButton(
    isFavorite: Boolean,
    label: String,
    scale: Float,
    onToggle: () -> Unit
) {
    IconButton(
        onClick = onToggle,
        modifier = Modifier.size(VelunePlayerDesign.MinimumTouchTarget)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .semantics { toggleableState = ToggleableState(isFavorite) }
    ) {
        Box(
            Modifier.size(30.dp).clip(androidx.compose.foundation.shape.CircleShape)
                .background(if (isFavorite) AppleMusicVibrant.primary else AppleMusicVibrant.quaternary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                PlayerIcons.favorite(isFavorite), label,
                tint = if (isFavorite) Color.Black.copy(alpha = 0.78f) else AppleMusicVibrant.primary, modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun DefaultPlayerFavoriteButton(
    isFavorite: Boolean,
    surfaces: PlayerSurfaceTokens,
    label: String,
    animated: Boolean,
    scale: Float,
    onToggle: () -> Unit
) {
    val tint by animateColorAsState(
        targetValue = surfaces.tintFor(isFavorite, surfaces.content),
        animationSpec = VelunePlayerDesign.motion(animated, VelunePlayerDesign.standardTween(200)),
        label = "player-favorite-tint"
    )
    val fill by animateColorAsState(
        targetValue = surfaces.fillFor(isFavorite),
        animationSpec = VelunePlayerDesign.motion(animated, VelunePlayerDesign.standardTween(200)),
        label = "player-favorite-fill"
    )
    val outline = surfaces.segmentOutline
    PlayerGlassIconButton(
        icon = PlayerIcons.favorite(isFavorite),
        contentDescription = label,
        size = 44.dp,
        iconSize = 23.dp,
        tint = tint,
        fill = fill,
        borderTop = outline,
        borderBottom = outline,
        shape = if (PlayerPrismStyle) androidx.compose.foundation.shape.CircleShape else rememberVeluneFavoriteMorphShape(favorite = isFavorite, animated = animated),
        modifier = Modifier
            .size(VelunePlayerDesign.MinimumTouchTarget)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics { toggleableState = ToggleableState(isFavorite) },
        onClick = onToggle
    )
}

internal fun shouldTriggerFavoritePop(
    previousTrackId: String?,
    currentTrackId: String,
    wasFavorite: Boolean,
    isFavorite: Boolean,
    animated: Boolean
): Boolean =
    animated && previousTrackId == currentTrackId && !wasFavorite && isFavorite

@Composable
internal fun rememberFavoritePop(
    trackId: String,
    isFavorite: Boolean,
    animated: Boolean
): Animatable<Float, *> {
    val pop = remember(trackId) { Animatable(1f) }
    var wasFavorite by remember(trackId) { mutableStateOf(isFavorite) }

    LaunchedEffect(trackId, isFavorite, animated) {
        val shouldPop = shouldTriggerFavoritePop(
            previousTrackId = trackId,
            currentTrackId = trackId,
            wasFavorite = wasFavorite,
            isFavorite = isFavorite,
            animated = animated
        )
        wasFavorite = isFavorite

        if (!shouldPop) {
            pop.snapTo(1f)
            return@LaunchedEffect
        }
        pop.animateTo(FavoritePopScale, tween(VeluneMotion.Durations.Instant, easing = VeluneMotion.Easings.Decelerate))
        pop.animateTo(1f, VeluneMotion.feedback.spec())
    }
    return pop
}
