package com.velune.app.ui
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.lerp
import androidx.compose.material.icons.rounded.Podcasts
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Swipe

import com.velune.app.ui.components.VeluneMediaTitle
import com.velune.app.ui.components.VelunePlayingIndicator
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.translate
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.material3.toShape
import com.velune.app.ui.shapes.MaterialShapes
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import com.velune.app.ui.theme.VeluneCyan
import com.velune.app.ui.theme.VeluneIsDefaultSkin
import com.velune.app.ui.components.VeluneCardCaption
import com.velune.app.ui.components.VelunePressScale
import com.velune.app.ui.components.carouselDepthEnabled
import com.velune.app.ui.components.veluneExpressiveCorner
import com.velune.app.ui.components.velunePressable
import com.velune.app.ui.components.veluneCarouselDepth
import com.velune.app.domain.Track
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.Alignment
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Column
import com.velune.app.ui.theme.VeluneType
import com.velune.app.ui.theme.VeluneText
import androidx.compose.foundation.border
import com.velune.app.domain.ExploreZone
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.draw.clip
import androidx.compose.material3.MaterialTheme
import com.velune.app.ui.player.horizontalFadeEdges
import androidx.compose.material3.Text
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import com.velune.app.ui.theme.VeluneBlack
import com.velune.app.ui.theme.VeluneCardDesign
import com.velune.app.ui.theme.VeluneHomeDesign
import kotlin.math.min
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.carousel.CarouselItemScope
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.shape.CircleShape

internal val LocalHomeCompactDensity = staticCompositionLocalOf { false }

internal val LocalHomeListState = staticCompositionLocalOf<androidx.compose.foundation.lazy.LazyListState?> { null }

@Composable
internal fun homeHeaderContentGap(): Dp =
    VeluneHomeDesign.headerContentGap(LocalHomeCompactDensity.current)

internal fun homeCanvasColor(isLight: Boolean): Color =
    if (isLight) VeluneHomeDesign.CanvasLight else VeluneBlack

@Composable
internal fun VeluneHomeAtmosphere(
    isLight: Boolean,
    accent: Color,
    modifier: Modifier = Modifier
) {
    if (com.velune.app.ui.theme.VeluneIsPrism) {
        com.velune.app.ui.theme.PrismAtmosphere(modifier)
        return
    }
    if (VeluneIsDefaultSkin) {
        DefaultPageGlow(isLight = isLight, modifier = modifier)
        return
    }
    if (com.velune.app.ui.theme.VeluneIsNocturne) {
        Box(modifier.fillMaxSize().background(VeluneBlack))
        return
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawBehind {
                drawHomeBackdrop(
                    canvas = homeCanvasColor(isLight),
                    isLight = isLight,
                    accent = accent
                )
            }
    )
}

@Composable
private fun DefaultPageGlow(isLight: Boolean, modifier: Modifier) {
    if (isLight) {
        Box(modifier.fillMaxSize().background(homeCanvasColor(true)))
        return
    }
    Box(modifier.fillMaxSize().background(DefaultPageCanvasDark))
}

private val DefaultPageCanvasDark = Color(0xFF131619)

private fun DrawScope.drawHomeBackdrop(
    canvas: Color,
    isLight: Boolean,
    accent: Color
) {
    drawRect(canvas)
    val height = min(size.height, HomeBackdropHeight.toPx())
    if (size.width <= 0f || height <= 0f) return

    val primary = mixHomeBackdropColor(accent, HomeBackdropBlue, 0.18f)
    val secondary = mixHomeBackdropColor(accent, HomeBackdropIndigo, 0.46f)
    val tertiary = mixHomeBackdropColor(accent, Color.White, if (isLight) 0.20f else 0.08f)

    val primaryCenter = Offset(
        x = size.width * 0.18f,
        y = height * 0.02f
    )
    val primaryRadius = maxOf(size.width, height) * 0.92f
    val secondaryCenter = Offset(
        x = size.width * 0.96f,
        y = height * 0.12f
    )
    val secondaryRadius = size.width * 0.72f
    val tertiaryCenter = Offset(
        x = size.width * 0.52f,
        y = height * 0.38f
    )
    val tertiaryRadius = maxOf(size.width, height) * 0.58f

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                primary.copy(alpha = if (isLight) 0.09f else 0.13f),
                primary.copy(alpha = if (isLight) 0.025f else 0.035f),
                Color.Transparent
            ),
            center = primaryCenter,
            radius = primaryRadius
        ),
        center = primaryCenter,
        radius = primaryRadius
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                secondary.copy(alpha = if (isLight) 0.045f else 0.065f),
                Color.Transparent
            ),
            center = secondaryCenter,
            radius = secondaryRadius
        ),
        center = secondaryCenter,
        radius = secondaryRadius
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                tertiary.copy(alpha = if (isLight) 0.028f else 0.04f),
                Color.Transparent
            ),
            center = tertiaryCenter,
            radius = tertiaryRadius
        ),
        center = tertiaryCenter,
        radius = tertiaryRadius
    )
}

private fun mixHomeBackdropColor(first: Color, second: Color, amount: Float): Color {
    val ratio = amount.coerceIn(0f, 1f)
    return Color(
        red = first.red + (second.red - first.red) * ratio,
        green = first.green + (second.green - first.green) * ratio,
        blue = first.blue + (second.blue - first.blue) * ratio,
        alpha = 1f
    )
}

private val HomeBackdropHeight = 420.dp
private val HomeChipVisualHeight = 40.dp
private val HomeChipRestCorner = 20.dp
private val HomeChipPressedCorner = 12.dp
private val HomeBackdropBlue = Color(0xFF0A84FF)
private val HomeBackdropIndigo = Color(0xFF5E5CE6)

internal fun homeChipZones(strings: com.velune.app.ui.i18n.VeluneStrings): List<ExploreZone> {
    val zones = com.velune.app.domain.ExploreCatalog.getZones(strings)
    val podcasts = ExploreZone(
        com.velune.app.domain.EXPLORE_PODCASTS_REQUEST,
        com.velune.app.ui.i18n.podcastCopy(strings.code).title,
        "🎙",
        "",
        0xFF7C4DFF.toInt(),
        0xFF00B0FF.toInt()
    )
    return zones.take(1) + podcasts + zones.drop(1)
}

internal const val DEFAULT_MOODS_CHIP = "default:moods"
private const val DEFAULT_MOOD_JOURNEY_CHIP = "default:mood-journey"
private const val DEFAULT_SAMPLES_CHIP = com.velune.app.domain.EXPLORE_SAMPLES_REQUEST + "0"

internal fun defaultHomeChipZones(strings: com.velune.app.ui.i18n.VeluneStrings): List<ExploreZone> = listOf(
    ExploreZone(com.velune.app.domain.EXPLORE_PODCASTS_REQUEST, com.velune.app.ui.i18n.podcastCopy(strings.code).title, "", "", 0, 0),
    ExploreZone(DEFAULT_MOODS_CHIP, strings.exploreMoods, "", "", 0, 0),
    ExploreZone(
        DEFAULT_MOOD_JOURNEY_CHIP,
        com.velune.app.ui.i18n.smartMusicCopy(strings.code)[com.velune.app.ui.i18n.SmartMusicText.MoodTitle],
        "",
        "",
        0,
        0
    ),
    ExploreZone(DEFAULT_SAMPLES_CHIP, strings.exploreSamples, "", "", 0, 0)
)

internal fun com.velune.app.viewmodel.HomeViewModel.openHomeChip(zone: ExploreZone) {
    when (zone.id) {
        com.velune.app.domain.EXPLORE_PODCASTS_REQUEST -> openExplorePodcasts()
        DEFAULT_SAMPLES_CHIP -> openExploreSamples(0)
        DEFAULT_MOOD_JOURNEY_CHIP -> openMoodJourney()
        else -> openExploreZone(zone)
    }
}

@Composable
internal fun HomeGenreChips(
    zones: List<ExploreZone>,
    contentPadding: PaddingValues,
    onSelect: (ExploreZone) -> Unit,
    modifier: Modifier = Modifier,
    compactPills: Boolean = false,
    state: LazyListState = rememberLazyListState()
) {
    if (com.velune.app.ui.theme.VeluneIsSpotify) {
        LazyRow(state = state, modifier = modifier.fillMaxWidth(), contentPadding = contentPadding, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(zones, key = { zone -> "home-chip-${zone.id}" }, contentType = { "HomeExperience-zones" }) { zone ->
                com.velune.app.ui.components.VeluneFilterPill(label = zone.label, selected = false, onClick = { onSelect(zone) }, role = Role.Button)
            }
        }
        return
    }
    val edges = if (compactPills) {
        Modifier.horizontalFadeEdges(state.canScrollBackward, state.canScrollForward, 12.dp)
    } else Modifier
    LazyRow(
        state = state,
        modifier = modifier.fillMaxWidth().then(edges),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(zones, key = { zone -> "home-chip-${zone.id}" }, contentType = { "HomeExperience-zones" }) { zone ->
            HomeGenreChip(
                label = zone.label,
                compact = compactPills,
                icon = null,
                onClick = { onSelect(zone) }
            )
        }
    }
}

@Composable
private fun HomeGenreChip(label: String, compact: Boolean, icon: androidx.compose.ui.graphics.vector.ImageVector?, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val corner = if (LocalAnimationsEnabled.current) {
        veluneExpressiveCorner(
            interactionSource = interaction,
            rest = HomeChipRestCorner,
            pressed = HomeChipPressedCorner,
            label = "homeGenreChipCorner"
        )
    } else {
        HomeChipRestCorner
    }
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .velunePressable(
                onClick = onClick,
                interactionSource = interaction,
                pressedScale = VelunePressScale.Control,
                role = Role.Button
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = homeChipSurface(compact, RoundedCornerShape(corner)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (icon != null) {
                androidx.compose.material3.Icon(
                    icon,
                    contentDescription = null,
                    tint = com.velune.app.ui.components.veluneUtilityColors(com.velune.app.ui.components.VeluneUtilitySeed).accent,
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = label,
                color = if (compact) VeluneText.copy(alpha = 0.94f) else MaterialTheme.colorScheme.onSurface,
                style = if (compact) MaterialTheme.typography.labelLarge else VeluneType.cardTitle.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.1).sp),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun homeChipSurface(compact: Boolean, shape: RoundedCornerShape): Modifier {
    if (!compact) {
        return Modifier
            .height(HomeChipVisualHeight)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = 18.dp)
    }
    val fill = if (VeluneIsLight) Color.White.copy(alpha = 0.62f) else Color.Black.copy(alpha = 0.30f)
    return Modifier
        .heightIn(min = 36.dp)
        .clip(shape)
        .background(fill)
        .padding(horizontal = 14.dp, vertical = 6.dp)
}

private const val PODIUM_PARALLAX_ZOOM = 1.06f
private const val PODIUM_PARALLAX_FOLLOW = 0.35f

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun HomeChartPodium(
    tracks: List<Track>,
    currentId: String?,
    isPlaying: Boolean,
    contentPadding: PaddingValues,
    onPlay: (Track) -> Unit,
    modifier: Modifier = Modifier
) {
    if (tracks.isEmpty()) return
    val carouselState = rememberCarouselState { tracks.size }
    val podiumMotion = defaultRailMotionEnabled()
    val podiumTone = com.velune.app.ui.components.veluneUtilityColors(com.velune.app.ui.components.VeluneUtilitySeed)
    val captionHeight = DefaultPodiumCaptionHeight * LocalDensity.current.fontScale.coerceAtLeast(1f)
    HorizontalMultiBrowseCarousel(
        state = carouselState,
        preferredItemWidth = if (VeluneIsDefaultSkin) VeluneHomeDesign.ArtworkCardWidth else PodiumPreferredWidth,
        itemSpacing = 8.dp,
        contentPadding = contentPadding,
        modifier = modifier
            .fillMaxWidth()
            .height(if (VeluneIsDefaultSkin) VeluneHomeDesign.ArtworkCardWidth + captionHeight else PodiumCarouselHeight)
    ) { index ->
        val track = tracks[index]
        val active = track.id == currentId
        if (VeluneIsDefaultSkin) {
            DefaultPodiumItem(track, index, active, isPlaying, podiumMotion, podiumTone.accent, podiumTone.onAccent, captionHeight, onPlay)
        } else {
            ClassicPodiumItem(track, index, active, isPlaying, podiumMotion, onPlay)
        }
    }
}

private fun Modifier.podiumParallax(scope: CarouselItemScope, enabled: Boolean): Modifier =
    if (!enabled) this else graphicsLayer {
        val info = scope.carouselItemDrawInfo
        scaleX = PODIUM_PARALLAX_ZOOM
        scaleY = PODIUM_PARALLAX_ZOOM
        translationX = (info.maskRect.center.x - size.width / 2f) * PODIUM_PARALLAX_FOLLOW
    }

@Composable
private fun CarouselItemScope.DefaultPodiumItem(
    track: Track,
    index: Int,
    active: Boolean,
    isPlaying: Boolean,
    podiumMotion: Boolean,
    accent: Color,
    onAccent: Color,
    captionHeight: Dp,
    onPlay: (Track) -> Unit
) {
    val shape = VeluneHomeDesign.ArtworkShape
    Column(
        Modifier
            .fillMaxSize()
            .velunePressable(onClick = { onPlay(track) }, role = Role.Button, pressedScale = VelunePressScale.Tile)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .graphicsLayer {
                    val mask = carouselItemDrawInfo.maskRect
                    this.shape = MaskedWidthShape(mask.left, mask.width, shape)
                    clip = true
                }
        ) {
            CoverImage(
                track = track,
                modifier = Modifier.fillMaxSize().podiumParallax(this@DefaultPodiumItem, podiumMotion),
                highRes = true
            )
            PodiumRankBadge(
                rank = index + 1,
                active = active,
                isPlaying = isPlaying,
                fill = accent,
                ink = onAccent,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .graphicsLayer { translationX = carouselItemDrawInfo.maskRect.left }
            )
        }
        Column(
            Modifier
                .fillMaxWidth()
                .height(captionHeight)
                .graphicsLayer {
                    val info = carouselItemDrawInfo
                    translationX = info.maskRect.left
                    alpha = ((info.size - info.minSize) / (info.maxSize - info.minSize).coerceAtLeast(1f))
                        .coerceIn(0f, 1f)
                    compositingStrategy = CompositingStrategy.ModulateAlpha
                }
                .padding(start = 4.dp, end = 8.dp, top = 8.dp)
        ) {
            VeluneMediaTitle(
                text = track.title, explicit = track.explicit,
                color = if (active) accent else MaterialTheme.colorScheme.onSurface,
                style = VeluneType.cardTitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = track.artist,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = VeluneType.caption,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CarouselItemScope.ClassicPodiumItem(
    track: Track,
    index: Int,
    active: Boolean,
    isPlaying: Boolean,
    podiumMotion: Boolean,
    onPlay: (Track) -> Unit
) {
    val shape = MaterialTheme.shapes.extraLarge
    Box(
        modifier = Modifier
            .fillMaxSize()
            .maskClip(shape)
            .velunePressable(onClick = { onPlay(track) }, role = Role.Button, pressedScale = VelunePressScale.Tile)
    ) {
        CoverImage(
            track = track,
            modifier = Modifier.fillMaxSize().podiumParallax(this@ClassicPodiumItem, podiumMotion),
            highRes = true
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PodiumScrim)
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .graphicsLayer {
                    val info = carouselItemDrawInfo
                    translationX = info.maskRect.left
                    alpha = ((info.size - info.minSize) / (info.maxSize - info.minSize).coerceAtLeast(1f))
                        .coerceIn(0f, 1f)
                    compositingStrategy = CompositingStrategy.ModulateAlpha
                }
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            VeluneMediaTitle(
                text = track.title, explicit = track.explicit,
                color = if (active) PodiumActiveInk else Color.White,
                style = VeluneType.cardTitle.copy(fontSize = 17.sp, lineHeight = 21.sp, fontWeight = FontWeight.ExtraBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = track.artist,
                color = Color.White.copy(alpha = 0.76f),
                style = VeluneType.caption,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .graphicsLayer { translationX = carouselItemDrawInfo.maskRect.left }
                .padding(10.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.46f))
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (active) {
                VelunePlayingIndicator(
                    playing = isPlaying,
                    color = PodiumActiveInk,
                    size = 12.dp
                )
            }
            Text(
                text = "#${index + 1}",
                color = Color.White,
                style = VeluneType.overline.copy(fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 0.4.sp),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PodiumRankBadge(rank: Int, active: Boolean, isPlaying: Boolean, fill: Color, ink: Color, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .padding(10.dp)
            .clip(CircleShape)
            .background(fill)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (active) VelunePlayingIndicator(playing = isPlaying, color = ink, size = 12.dp)
        Text(
            text = "#$rank",
            color = ink,
            style = VeluneType.overline.copy(fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 0.4.sp),
            maxLines = 1
        )
    }
}

private class MaskedWidthShape(private val left: Float, private val width: Float, private val base: Shape) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val offset = Offset(left, 0f)
        return when (val outline = base.createOutline(Size(width, size.height), layoutDirection, density)) {
            is Outline.Rounded -> Outline.Rounded(outline.roundRect.translate(offset))
            is Outline.Rectangle -> Outline.Rectangle(outline.rect.translate(offset))
            is Outline.Generic -> Outline.Generic(Path().apply { addPath(outline.path, offset) })
        }
    }
}

private val DefaultPodiumCaptionHeight = 52.dp
private val PodiumPreferredWidth = 236.dp
private val PodiumCarouselHeight = 252.dp
private val PodiumActiveInk = Color(0xFF8FE3FF)
private val PodiumScrim = Brush.verticalGradient(
    0.00f to Color.Black.copy(alpha = 0.30f),
    0.24f to Color.Transparent,
    0.55f to Color.Transparent,
    1.00f to Color.Black.copy(alpha = 0.78f)
)
