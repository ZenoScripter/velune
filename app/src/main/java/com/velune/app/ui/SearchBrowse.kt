package com.velune.app.ui

import com.velune.app.ui.components.VeluneMediaTitle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.rounded.Podcasts
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.Alignment
import androidx.compose.material3.toShape
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.HorizontalUncontainedCarousel
import com.velune.app.ui.shapes.MaterialShapes
import androidx.compose.material3.Icon
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.velune.app.domain.ExploreCatalog
import com.velune.app.domain.ExploreCategory
import com.velune.app.domain.ExploreZone
import com.velune.app.domain.Track
import com.velune.app.ui.components.VelunePressScale
import com.velune.app.ui.components.VeluneSectionHeader
import com.velune.app.ui.components.velunePressable
import com.velune.app.ui.i18n.VeluneStrings
import com.velune.app.ui.i18n.LocalVeluneStrings
import com.velune.app.ui.i18n.SearchBrowseCopy
import com.velune.app.ui.i18n.searchBrowseCopy
import com.velune.app.ui.theme.VeluneIsDefaultSkin
import com.velune.app.ui.theme.VeluneMuted
import com.velune.app.ui.theme.VeluneText
import com.velune.app.viewmodel.VeluneUiState
import com.velune.app.viewmodel.SearchViewModel
import java.util.Locale

private val SearchBrowseTileHeight = 100.dp
private val SearchBrowseDefaultTileHeight = 76.dp
private val SearchBrowseGap = 10.dp
private val SearchBrowseDefaultGap = 12.dp
private const val SearchBrowseMaxFontGrowth = 1.6f
private val SearchRecentPreferredWidth = 132.dp
private val SearchRecentCarouselHeight = 140.dp
private val SearchSampleWidth = 128.dp
private val SearchSampleHeight = 196.dp
private val SearchRecentGap = 12.dp
private const val SearchRecentTextFadeStart = 0.85f

internal sealed interface VeluneSearchBrowseTile {
    val key: String

    class Zone(val zone: ExploreZone) : VeluneSearchBrowseTile {
        override val key: String = "zone-${zone.id}"
    }

    data object Podcasts : VeluneSearchBrowseTile {
        override val key: String = "podcasts"
    }

    class Category(val category: ExploreCategory) : VeluneSearchBrowseTile {
        override val key: String = "category-${category.params}"
    }
}

internal enum class VeluneSearchBrowseSectionKind {
    Moods,
    Genres,
    Mixed,
    Picks
}

internal class VeluneSearchBrowseSection(
    val key: String,
    val kind: VeluneSearchBrowseSectionKind,
    val providerTitle: String,
    val tiles: List<VeluneSearchBrowseTile>
)

internal fun veluneSearchBrowseSections(
    zones: List<ExploreZone>,
    categories: List<ExploreCategory>
): List<VeluneSearchBrowseSection> {
    val featuredIds = listOf(ExploreCatalog.NEW_RELEASES_ZONE_ID, ExploreCatalog.LOCAL_WAVE_ZONE_ID)
    val featured = featuredIds.mapNotNull { id -> zones.firstOrNull { zone -> zone.id == id } }
    val providerSections = buildExploreCategorySections(categories)
    val providerTitles = providerSections.asSequence()
        .flatMap { section -> section.categories.asSequence() }
        .mapTo(HashSet()) { category -> category.title.lowercase(Locale.ROOT) }
    val picks = zones.asSequence()
        .filter { zone -> zone.id !in featuredIds && zone.label.trim().lowercase(Locale.ROOT) !in providerTitles }
        .distinctBy { zone -> zone.id }
        .toList()
    val sections = buildList {
        providerSections.forEach { section ->
            val kind = when (section.presentation) {
                ExploreCategoryPresentation.Atmospheric -> VeluneSearchBrowseSectionKind.Moods
                ExploreCategoryPresentation.Structured -> VeluneSearchBrowseSectionKind.Genres
                ExploreCategoryPresentation.Mixed -> VeluneSearchBrowseSectionKind.Mixed
            }
            add(VeluneSearchBrowseSection(section.key, kind, section.providerTitle, section.categories.map(VeluneSearchBrowseTile::Category)))
        }
        if (picks.isNotEmpty()) {
            add(VeluneSearchBrowseSection("picks", VeluneSearchBrowseSectionKind.Picks, "", picks.map(VeluneSearchBrowseTile::Zone)))
        }
    }
    val leading = featured.map(VeluneSearchBrowseTile::Zone)
    val first = sections.firstOrNull()
        ?: return if (leading.isEmpty()) emptyList() else listOf(VeluneSearchBrowseSection("picks", VeluneSearchBrowseSectionKind.Picks, "", leading))
    return listOf(VeluneSearchBrowseSection(first.key, first.kind, first.providerTitle, leading + first.tiles)) + sections.drop(1)
}

internal fun searchBrowseZoneCovers(localFresh: List<Track>, worldFresh: List<Track>): Map<String, String> {
    fun covers(scope: ExploreFreshScope): List<String> = exploreFreshFeed(scope, localFresh, worldFresh).spotlight
        .map { track -> exploreCoverArtworkTrack(track).let { cover -> cover.largeThumbnailUrl.ifBlank { cover.thumbnailUrl }.trim() } }
        .filter(String::isNotBlank)
    val local = covers(ExploreFreshScope.Local)
    val world = if (worldFresh.isEmpty()) emptyList() else covers(ExploreFreshScope.World)
    val newReleases = world.firstOrNull() ?: local.firstOrNull().orEmpty()
    val localWave = local.firstOrNull { cover -> cover != newReleases }.orEmpty()
    return buildMap {
        if (newReleases.isNotBlank()) put(ExploreCatalog.NEW_RELEASES_ZONE_ID, newReleases)
        if (localWave.isNotBlank()) put(ExploreCatalog.LOCAL_WAVE_ZONE_ID, localWave)
    }
}

@Immutable
internal class VeluneSearchBrowse(
    val strings: VeluneStrings,
    val copy: SearchBrowseCopy,
    val sections: List<VeluneSearchBrowseSection>,
    val categoryArtwork: Map<String, String>,
    val zoneCovers: Map<String, String>,
    val requestCategoryArtwork: (String) -> Unit
)

@Composable
internal fun rememberVeluneSearchBrowse(state: VeluneUiState, viewModel: SearchViewModel): VeluneSearchBrowse {
    val strings = LocalVeluneStrings.current
    LaunchedEffect(strings) {
        viewModel.ensureExplore(strings)
        viewModel.ensureExploreSamples()
    }
    return rememberVeluneBrowse(state, viewModel::ensureExploreCategoryArtwork)
}

@Composable
internal fun rememberVeluneBrowse(state: VeluneUiState, requestCategoryArtwork: (String) -> Unit): VeluneSearchBrowse {
    val strings = LocalVeluneStrings.current
    val latestRequest by androidx.compose.runtime.rememberUpdatedState(requestCategoryArtwork)
    val zones = remember(strings) { ExploreCatalog.getZones(strings) }
    val categories = rememberCategoriesWithDecades(state.exploreCategories, strings.code)
    val sections = remember(zones, categories) { veluneSearchBrowseSections(zones, categories) }
    val categoryArtwork = state.exploreCategoryArtwork
    val localFresh = state.exploreFreshTracks
    val worldFresh = state.exploreWorldFreshTracks
    val zoneCovers = remember(localFresh, worldFresh) { searchBrowseZoneCovers(localFresh, worldFresh) }
    return remember(strings, sections, categoryArtwork, zoneCovers) {
        VeluneSearchBrowse(
            strings = strings,
            copy = searchBrowseCopy(strings.code),
            sections = sections,
            categoryArtwork = categoryArtwork,
            zoneCovers = zoneCovers,
            requestCategoryArtwork = { params -> latestRequest(params) }
        )
    }
}

internal fun LazyListScope.veluneSearchBrowseItems(
    browse: VeluneSearchBrowse,
    onOpenZone: (ExploreZone) -> Unit,
    onOpenCategory: (ExploreCategory) -> Unit,
    podcastsTitle: String,
    podcastsArtwork: String,
    onOpenPodcasts: () -> Unit
) {
    val tiles = veluneSearchBrowseTiles(browse.sections).let { all ->
        val featured = all.takeWhile { it is VeluneSearchBrowseTile.Zone }
        featured + VeluneSearchBrowseTile.Podcasts + all.drop(featured.size)
    }
    if (tiles.isEmpty()) return
    item(key = "search-browse-header", contentType = "search-browse-header") {
        VeluneSectionHeader(
            title = browse.copy.browseTitle,
            modifier = Modifier.padding(top = 18.dp, bottom = 6.dp),
            leadingIcon = if (VeluneIsDefaultSkin) Icons.Rounded.GridView else null,
            leadingSeed = com.velune.app.ui.components.VelunePastelAmber
        )
    }
    val palettes = searchBrowsePaletteIndices(tiles.map(::searchBrowseTileIdentity), ExploreCategoryPalettes.size)
        .let { indices -> tiles.indices.associate { tiles[it].key to ExploreCategoryPalettes[indices[it]] } }
    val rows = tiles.chunked(2)
    rows.forEach { row ->
        item(key = "search-browse-row-${row.first().key}", contentType = "search-browse-row") {
            val fontScale = LocalDensity.current.fontScale.coerceIn(1f, SearchBrowseMaxFontGrowth)
            val gap = if (VeluneIsDefaultSkin) SearchBrowseDefaultGap else SearchBrowseGap
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = gap - 3.dp),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                val tileHeight = if (VeluneIsDefaultSkin) SearchBrowseDefaultTileHeight else SearchBrowseTileHeight
                val tileModifier = Modifier.weight(1f).height(tileHeight * fontScale)
                row.forEach { tile ->
                    if (tile is VeluneSearchBrowseTile.Podcasts) {
                        SearchBrowseCard(title = podcastsTitle, identity = "podcasts", artworkUrl = podcastsArtwork, modifier = tileModifier, accent = palettes[tile.key], onClick = onOpenPodcasts)
                    } else {
                        SearchBrowseTileCard(tile, browse, tileModifier, palettes[tile.key], onOpenZone, onOpenCategory)
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

internal fun veluneSearchBrowseTiles(sections: List<VeluneSearchBrowseSection>): List<VeluneSearchBrowseTile> {
    val leading = sections.firstOrNull()?.tiles.orEmpty().takeWhile { it is VeluneSearchBrowseTile.Zone }
    val rest = sections.mapIndexed { index, section -> if (index == 0) section.copyTiles(section.tiles.drop(leading.size)) else section }
        .sortedBy { section -> searchBrowseKindOrder(section.kind) }
        .flatMap { section -> section.tiles }
    return (leading + rest).distinctBy { tile -> tile.key }
}

private fun VeluneSearchBrowseSection.copyTiles(tiles: List<VeluneSearchBrowseTile>): VeluneSearchBrowseSection =
    VeluneSearchBrowseSection(key, kind, providerTitle, tiles)

private fun searchBrowseKindOrder(kind: VeluneSearchBrowseSectionKind): Int = when (kind) {
    VeluneSearchBrowseSectionKind.Moods -> 0
    VeluneSearchBrowseSectionKind.Mixed -> 1
    VeluneSearchBrowseSectionKind.Genres -> 2
    VeluneSearchBrowseSectionKind.Picks -> 3
}

@Composable
private fun SearchBrowseTileCard(
    tile: VeluneSearchBrowseTile,
    browse: VeluneSearchBrowse,
    modifier: Modifier,
    accent: Pair<Color, Color>?,
    onOpenZone: (ExploreZone) -> Unit,
    onOpenCategory: (ExploreCategory) -> Unit
) {
    when (tile) {
        is VeluneSearchBrowseTile.Category -> {
            val category = tile.category
            LaunchedEffect(category.params) { browse.requestCategoryArtwork(category.params) }
            SearchBrowseCard(
                title = category.title,
                identity = category.params,
                artworkUrl = browse.categoryArtwork[category.params].orEmpty(),
                modifier = modifier,
                accent = accent,
                onClick = { onOpenCategory(category) }
            )
        }
        VeluneSearchBrowseTile.Podcasts -> Unit
        is VeluneSearchBrowseTile.Zone -> {
            val zone = tile.zone
            val cover = browse.zoneCovers[zone.id].orEmpty()
            SearchBrowseCard(
                title = zone.label,
                identity = if (zone.id == ExploreCatalog.NEW_RELEASES_ZONE_ID) "new-releases" else zone.id,
                artworkUrl = cover.ifBlank { rememberExploreMoodArtworkUrl(zone) },
                modifier = modifier,
                accent = accent,
                onClick = { onOpenZone(zone) }
            )
        }
    }
}

@Composable
private fun SearchBrowseCard(
    title: String,
    identity: String,
    artworkUrl: String,
    modifier: Modifier,
    accent: Pair<Color, Color>?,
    onClick: () -> Unit
) {
    if (com.velune.app.ui.theme.VeluneActivePalette.id == com.velune.app.ui.theme.PrismPaletteId) {
        PrismBrowseCard(title, artworkUrl, modifier, onClick)
        return
    }
    if (com.velune.app.ui.theme.VeluneIsTorque) {
        TorqueBrowseCard(title, artworkUrl, modifier, onClick)
        return
    }
    if (com.velune.app.ui.theme.VeluneIsIvory) {
        IvorySearchBrowseCard(title, artworkUrl, accent ?: exploreCategoryPalette(identity), modifier, onClick)
        return
    }
    if (!VeluneIsDefaultSkin) {
        ExploreDiscoveryCategoryCard(title = title, identity = identity, artworkUrl = artworkUrl, modifier = modifier, accentColors = accent, onClick = onClick)
        return
    }
    DefaultBrowseCard(title, artworkUrl, accent ?: exploreCategoryPalette(identity), modifier, onClick)
}

internal fun searchBrowseTileIdentity(tile: VeluneSearchBrowseTile): String = when (tile) {
    is VeluneSearchBrowseTile.Category -> tile.category.params
    VeluneSearchBrowseTile.Podcasts -> "podcasts"
    is VeluneSearchBrowseTile.Zone -> if (tile.zone.id == ExploreCatalog.NEW_RELEASES_ZONE_ID) "new-releases" else tile.zone.id
}

internal fun searchBrowsePaletteIndices(identities: List<String>, paletteSize: Int, columns: Int = 2): List<Int> {
    val chosen = ArrayList<Int>(identities.size)
    identities.forEachIndexed { index, identity ->
        val blocked = buildSet {
            if (index % columns != 0) add(chosen[index - 1])
            if (index >= columns) add(chosen[index - columns])
        }
        val preferred = (identity.hashCode() and Int.MAX_VALUE) % paletteSize
        chosen += (0 until paletteSize).map { (preferred + it) % paletteSize }.first { it !in blocked }
    }
    return chosen
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun VeluneRecentSearchesRail(
    title: String,
    tracks: List<Track>,
    onTrackClick: (Track) -> Unit,
    menu: @Composable (track: Track, expanded: Boolean, onDismiss: () -> Unit) -> Unit
) {
    if (com.velune.app.ui.theme.VeluneIsTorque) {
        TorqueRecentSearchesRail(title, tracks, onTrackClick, menu)
        return
    }
    if (com.velune.app.ui.theme.VeluneIsIvory) {
        IvoryRecentSearchesRail(title, tracks, onTrackClick, menu)
        return
    }
    if (VeluneIsDefaultSkin) {
        DefaultRecentSearchesRail(title, tracks, onTrackClick, menu)
        return
    }
    val actionsLabel = LocalVeluneStrings.current.actions
    val carouselState = rememberCarouselState { tracks.size }
    Column {
        VeluneSectionHeader(title = title, modifier = Modifier.padding(bottom = 6.dp))
        HorizontalMultiBrowseCarousel(
            state = carouselState,
            preferredItemWidth = SearchRecentPreferredWidth,
            itemSpacing = SearchRecentGap,
            contentPadding = PaddingValues(horizontal = RecentSearchGutter),
            modifier = Modifier.recentSearchesBleed(RecentSearchGutter).fillMaxWidth().height(SearchRecentCarouselHeight)
        ) { index ->
            val track = tracks[index]
            var menuExpanded by remember(track.id) { mutableStateOf(false) }
            val reveal = carouselItemDrawInfo.let { info ->
                if (info.maxSize <= info.minSize) 1f else ((info.size - info.minSize) / (info.maxSize - info.minSize)).coerceIn(0f, 1f)
            }
            val textReveal = ((reveal - SearchRecentTextFadeStart) / (1f - SearchRecentTextFadeStart)).coerceIn(0f, 1f)
            Box(
                Modifier
                    .fillMaxSize()
                    .maskClip(MaterialTheme.shapes.extraLarge)
                    .velunePressable(
                        onClick = { onTrackClick(track) },
                        onLongClick = { menuExpanded = true },
                        onLongClickLabel = actionsLabel,
                        pressedScale = VelunePressScale.Tile,
                        role = Role.Button
                    )
                    .semantics(mergeDescendants = true) { contentDescription = "${track.title}, ${track.artist}" }
            ) {
                CoverImage(
                    track = track,
                    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerHighest)
                )
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = reveal }
                        .background(Brush.verticalGradient(0.45f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.72f)))
                )
                Column(
                    Modifier.align(Alignment.BottomStart).padding(10.dp).graphicsLayer { alpha = textReveal },
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    VeluneMediaTitle(track.title, explicit = track.explicit,  style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(track.artist, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.78f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                menu(track, menuExpanded) { menuExpanded = false }
            }
        }
    }
}

@Composable
internal fun VeluneSearchSamplesRail(
    title: String,
    samples: List<Track>,
    previewEnabled: Boolean,
    onOpen: (Int) -> Unit
) {
    if (com.velune.app.ui.theme.VeluneIsTorque) {
        TorqueSearchSamplesRail(title, samples, previewEnabled, onOpen)
        return
    }
    if (com.velune.app.ui.theme.VeluneIsIvory) {
        IvorySearchSamplesRail(title, samples, previewEnabled, onOpen)
        return
    }
    if (VeluneIsDefaultSkin) {
        DefaultSearchSamplesRail(title, samples, previewEnabled, onOpen)
        return
    }
    Column {
        VeluneSectionHeader(title = title, modifier = Modifier.padding(top = 18.dp, bottom = 6.dp))
        LazyRow(
            modifier = Modifier.recentSearchesBleed(RecentSearchGutter),
            horizontalArrangement = Arrangement.spacedBy(SearchRecentGap),
            contentPadding = PaddingValues(horizontal = RecentSearchGutter)
        ) {
            itemsIndexed(samples, key = { _, track -> "sample-${track.id}" }, contentType = { _, _ -> "search-sample" }) { index, track ->
                val shape = MaterialTheme.shapes.extraLarge
                Box(
                    Modifier
                        .size(width = SearchSampleWidth, height = SearchSampleHeight)
                        .clip(shape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        .velunePressable(onClick = { onOpen(index) }, pressedScale = VelunePressScale.Tile, role = Role.Button)
                        .semantics(mergeDescendants = true) { contentDescription = "${track.title}, ${track.artist}" }
                ) {
                    CoverImage(track, Modifier.fillMaxSize(), highRes = true)
                    if (previewEnabled && index == 0) SpotifySamplePreview(track)
                    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0.55f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.62f))))
                    VeluneMediaTitle(
                        track.title, explicit = track.explicit,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.align(Alignment.BottomStart).padding(start = 12.dp, end = 12.dp, bottom = 14.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun rememberSearchPodcastsArtwork(languageCode: String): String {
    val context = androidx.compose.ui.platform.LocalContext.current
    val factory = remember(context.applicationContext) { com.velune.app.feature.podcast.PodcastLibraryViewModel.factory(context.applicationContext) }
    val podcasts: com.velune.app.feature.podcast.PodcastLibraryViewModel = androidx.lifecycle.viewmodel.compose.viewModel(key = "velune-podcasts", factory = factory)
    LaunchedEffect(languageCode) { podcasts.activate(languageCode) }
    val state by podcasts.state.collectAsStateWithLifecycle()
    return remember(state.discover) {
        searchPodcastsArtwork(state.discover.flatMap { it.episodes })
    }
}

private val SearchPodcastMusicHints = listOf("music", "musica", "música", "musique", "musik", "музык", "song", "album", "hip hop", "rap", "jazz", "rock", "pop", "dj", "playlist")

internal fun searchPodcastsArtwork(episodes: List<Track>): String {
    fun art(track: Track) = track.largeThumbnailUrl.ifBlank { track.thumbnailUrl }.trim()
    val withArt = episodes.filter { art(it).isNotEmpty() }
    val music = withArt.firstOrNull { track ->
        val text = "${track.title} ${track.artist} ${track.album}".lowercase(Locale.ROOT)
        SearchPodcastMusicHints.any { hint -> text.contains(hint) }
    }
    return (music ?: withArt.firstOrNull())?.let(::art).orEmpty()
}

@Composable
private fun PrismBrowseCard(title: String, artworkUrl: String, modifier: Modifier, onClick: () -> Unit) {
    val shape = com.velune.app.ui.theme.PrismDesign.cut(18.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(Color(0xFF0E0C10))
            .velunePressable(onClick = onClick, pressedScale = VelunePressScale.Tile, role = Role.Button)
            .semantics(mergeDescendants = true) { contentDescription = title }
    ) {
        if (artworkUrl.isNotBlank()) {
            coil3.compose.AsyncImage(
                artworkUrl, null, contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clearAndSetSemantics { }
            )
        }
        Box(
            Modifier.fillMaxSize().background(
                Brush.horizontalGradient(0f to Color.Black.copy(alpha = 0.86f), 0.55f to Color.Black.copy(alpha = 0.45f), 1f to Color.Transparent)
            )
        )
        Box(
            Modifier.align(Alignment.BottomStart).padding(start = 14.dp, bottom = 12.dp).width(18.dp).height(3.dp)
                .clip(androidx.compose.foundation.shape.CircleShape).background(com.velune.app.ui.theme.PrismAccent.gradient(false))
        )
        Text(
            title,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.CenterStart).padding(start = 14.dp, end = 56.dp).clearAndSetSemantics { }
        )
    }
}
