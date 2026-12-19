package com.velune.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.velune.app.ui.theme.VeluneHomeDesign
import com.velune.app.ui.theme.VeluneCardDesign
import com.velune.app.ui.components.VeluneCardCaption
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.velune.app.domain.ExploreZone
import com.velune.app.ui.components.VelunePressScale
import com.velune.app.ui.components.velunePressable
import com.velune.app.ui.theme.VeluneMuted
import com.velune.app.ui.theme.VeluneText
import com.velune.app.ui.theme.VeluneType
import androidx.compose.ui.unit.Dp

private val HomeGenreChartCardWidth: Dp get() = if (com.velune.app.ui.theme.VeluneIsDefaultSkin) com.velune.app.ui.theme.VeluneHomeDesign.ArtworkCardWidth else 168.dp

@Composable
internal fun HomeGenreChartCarousel(
    zones: List<ExploreZone>,
    kicker: String,
    contentPadding: PaddingValues,
    onOpen: (ExploreZone) -> Unit,
    modifier: Modifier = Modifier
) {
    if (zones.isEmpty()) return
    val listState = rememberLazyListState()
    val motion = defaultRailMotionEnabled()
    LazyRow(
        state = listState,
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(if (com.velune.app.ui.theme.VeluneIsDefaultSkin) com.velune.app.ui.theme.VeluneHomeDesign.ShelfItemGap else 14.dp),
        modifier = modifier
    ) {
        items(items = zones, key = { zone -> "home-genre-chart-${zone.id}" }, contentType = { "HomeGenreCharts-zones" }) { zone ->
            val cover = rememberGenreChartCover(zone)
            val transformSource = rememberCardTransformSource(cover.artworkUrl, GenreChartCoverCorner)
            Column(
                modifier = Modifier
                    .width(HomeGenreChartCardWidth)
                    .cardTransformTrigger(transformSource)
                    .defaultRailItemMotion(motion, listState, "home-genre-chart-${zone.id}")
                    .velunePressable(
                        onClick = { onOpen(zone) },
                        role = Role.Button,
                        pressedScale = VelunePressScale.Tile,
                        onClickLabel = "$kicker ${zone.label}"
                    )
            ) {
                if (com.velune.app.ui.theme.VeluneIsDefaultSkin) {
                    DefaultGenreChartCard(
                        title = zone.label,
                        subtitle = remember(kicker, cover.artists) { (listOf(kicker) + cover.artists.take(3)).joinToString(" · ") },
                        accent = genreChartCoverTone(zone),
                        artworkUrl = cover.artworkUrl,
                        artworkModifier = Modifier.fillMaxWidth().cardTransformArtwork(transformSource)
                    )
                } else {
                    GenreChartCover(
                        genreKey = zone.id,
                        genreTitle = zone.label,
                        accent = genreChartCoverTone(zone),
                        artworkUrl = cover.artworkUrl,
                        kicker = kicker,
                        modifier = Modifier.fillMaxWidth().cardTransformArtwork(transformSource)
                    )
                }
                if (!com.velune.app.ui.theme.VeluneIsDefaultSkin) {
                    Text(
                        text = cover.artists.joinToString(", "),
                        style = VeluneType.caption,
                        color = VeluneMuted,
                        minLines = 2,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DefaultGenreChartCard(
    title: String,
    subtitle: String,
    accent: Color,
    artworkUrl: String?,
    artworkModifier: Modifier
) {
    Box(
        modifier = artworkModifier
            .aspectRatio(1f)
            .clip(VeluneHomeDesign.ArtworkShape)
            .background(lerp(accent, Color.Black, 0.62f))
    ) {
        artworkUrl?.trim()?.takeIf(String::isNotEmpty)?.let { photo ->
            AsyncImage(model = photo, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
    }
    VeluneCardCaption(
        title = title,
        subtitle = subtitle,
        marqueeTitle = false,
        titleLines = 1,
        modifier = Modifier.padding(top = VeluneCardDesign.CaptionTopGap)
    )
}
