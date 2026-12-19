package com.velune.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.velune.app.data.news.MusicNewsStory
import com.velune.app.ui.components.VeluneFilterPill
import com.velune.app.ui.components.VelunePastelAmber
import com.velune.app.ui.components.VelunePastelLavender
import com.velune.app.ui.components.VelunePastelPeriwinkle
import com.velune.app.ui.components.VelunePastelRose
import com.velune.app.ui.components.VelunePressScale
import com.velune.app.ui.components.VeluneUtilitySeed
import com.velune.app.ui.components.veluneExpressiveCorner
import com.velune.app.ui.components.velunePressable
import com.velune.app.ui.components.veluneUtilityColors
import com.velune.app.ui.i18n.HomeSubtitle
import com.velune.app.ui.i18n.LocalVeluneStrings
import com.velune.app.ui.theme.VeluneCardDesign
import com.velune.app.ui.theme.VeluneHomeDesign
import com.velune.app.ui.theme.VeluneMuted
import com.velune.app.ui.theme.VeluneText
import com.velune.app.ui.theme.VeluneType

private const val DefaultNewsLeadAspect = 16f / 10f
private val DefaultNewsMaxWidth = 680.dp
private val DefaultNewsCorner = Top100CoverCorner
private val DefaultNewsPressedCorner = 14.dp
private val DefaultNewsInset = 6.dp
private val DefaultNewsLeadTextPadding = 10.dp
private val DefaultNewsLeadLineGap = 12.dp
private val DefaultNewsSourcePillPadding = 10.dp
private val DefaultNewsSourcePillHeight = 4.dp
private val DefaultNewsPillGap = 8.dp
private val DefaultNewsRowGap = 3.dp
private val DefaultNewsRowInnerCorner = 6.dp
private val DefaultNewsRowPadding = 10.dp
private val DefaultNewsSourceSeeds = listOf(
    VelunePastelLavender,
    VelunePastelRose,
    VelunePastelPeriwinkle,
    VelunePastelAmber,
    VeluneUtilitySeed
)

private fun defaultNewsSourceSeed(source: String): Color =
    DefaultNewsSourceSeeds[Math.floorMod(source.trim().lowercase().hashCode(), DefaultNewsSourceSeeds.size)]

private fun defaultNewsRowShape(last: Boolean): RoundedCornerShape {
    val bottom = if (last) DefaultNewsCorner else DefaultNewsRowInnerCorner
    return RoundedCornerShape(
        topStart = DefaultNewsRowInnerCorner,
        topEnd = DefaultNewsRowInnerCorner,
        bottomStart = bottom,
        bottomEnd = bottom
    )
}

@Composable
private fun Modifier.defaultNewsSurface(
    shape: Shape,
    interaction: MutableInteractionSource?,
    pressedScale: Float,
    actionLabel: String,
    onClick: () -> Unit
): Modifier = this
    .clip(shape)
    .velunePressable(
        onClick = onClick,
        onClickLabel = actionLabel,
        role = Role.Button,
        pressedScale = pressedScale,
        interactionSource = interaction
    )
    .background(MaterialTheme.colorScheme.surfaceContainer, shape)
    .semantics(mergeDescendants = true) { }

@Composable
internal fun DefaultExploreNewsFront(stories: List<MusicNewsStory>, onOpen: (MusicNewsStory) -> Unit) {
    val copy = rememberEditorialCopy()
    val strings = LocalVeluneStrings.current
    val sources = remember(stories) { exploreNewsSources(stories) }
    var selectedSource by rememberSaveable { mutableStateOf("") }
    val source = selectedSource.takeIf { it in sources }
    val edition = remember(stories, source) { exploreNewsEdition(stories, source) } ?: return
    val nowMs = remember(stories) { System.currentTimeMillis() }
    Column(
        modifier = Modifier.widthIn(max = DefaultNewsMaxWidth).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(VeluneHomeDesign.SectionGap)
    ) {
        ExploreEditorialHeader(
            title = copy.newsTitle,
            overline = exploreOverline(HomeSubtitle.TrendingVideos),
            leadingIcon = Icons.Rounded.Newspaper,
            leadingSeed = VelunePastelLavender
        )
        if (sources.size > 1) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = VeluneHomeDesign.HorizontalInset),
                horizontalArrangement = Arrangement.spacedBy(DefaultNewsPillGap)
            ) {
                item(key = "explore-news-source-all") {
                    VeluneFilterPill(label = strings.all, selected = source == null, onClick = { selectedSource = "" })
                }
                items(sources, key = { name -> "explore-news-source-$name" }, contentType = { "DefaultExploreNews-sources" }) { name ->
                    VeluneFilterPill(label = name, selected = name == source, onClick = { selectedSource = name })
                }
            }
        }
        Column(
            modifier = Modifier.padding(horizontal = VeluneHomeDesign.HorizontalInset),
            verticalArrangement = Arrangement.spacedBy(DefaultNewsRowGap)
        ) {
            key(edition.lead.url) {
                DefaultNewsLead(
                    story = edition.lead,
                    age = exploreNewsAgeLabel(copy, nowMs, edition.lead.publishedAtMs),
                    actionLabel = copy.readStory,
                    joined = edition.secondary.isNotEmpty(),
                    onClick = { onOpen(edition.lead) }
                )
            }
            edition.secondary.forEachIndexed { index, story ->
                key(story.url) {
                    DefaultNewsRow(
                        story = story,
                        age = exploreNewsAgeLabel(copy, nowMs, story.publishedAtMs),
                        actionLabel = copy.readStory,
                        shape = defaultNewsRowShape(last = index == edition.secondary.lastIndex),
                        onClick = { onOpen(story) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DefaultNewsLead(
    story: MusicNewsStory,
    age: String?,
    actionLabel: String,
    joined: Boolean,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val corner = veluneExpressiveCorner(
        interactionSource = interaction,
        rest = DefaultNewsCorner,
        pressed = DefaultNewsPressedCorner,
        label = "news-lead-corner"
    )
    val bottom = if (joined) DefaultNewsRowInnerCorner else corner
    val shape = RoundedCornerShape(topStart = corner, topEnd = corner, bottomStart = bottom, bottomEnd = bottom)
    Column(
        Modifier
            .fillMaxWidth()
            .defaultNewsSurface(shape, interaction, VelunePressScale.Tile, actionLabel, onClick)
            .padding(DefaultNewsInset)
    ) {
        ExploreStoryArtwork(
            story = story,
            shape = RoundedCornerShape(corner - DefaultNewsInset),
            glyphStyle = MaterialTheme.typography.displayLarge,
            modifier = Modifier.fillMaxWidth().aspectRatio(DefaultNewsLeadAspect)
        )
        Column(
            Modifier.padding(
                start = DefaultNewsLeadTextPadding,
                end = DefaultNewsLeadTextPadding,
                top = DefaultNewsLeadTextPadding + DefaultNewsInset,
                bottom = DefaultNewsLeadTextPadding
            ),
            verticalArrangement = Arrangement.spacedBy(DefaultNewsLeadLineGap)
        ) {
            DefaultNewsSourcePill(story.source, age)
            Text(
                text = story.title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = VeluneText,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DefaultNewsSourcePill(source: String, age: String?) {
    val name = source.trim()
    if (name.isEmpty() && age == null) return
    val palette = veluneUtilityColors(defaultNewsSourceSeed(name))
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DefaultNewsPillGap)
    ) {
        if (name.isNotEmpty()) {
            Box(
                Modifier
                    .background(palette.container, CircleShape)
                    .padding(horizontal = DefaultNewsSourcePillPadding, vertical = DefaultNewsSourcePillHeight)
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.onContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (age != null) {
            Text(
                text = age,
                style = MaterialTheme.typography.labelLarge,
                color = VeluneMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DefaultNewsKicker(source: String, age: String?) {
    val name = source.trim()
    if (name.isEmpty() && age == null) return
    val accent = veluneUtilityColors(defaultNewsSourceSeed(name)).accent
    val muted = VeluneMuted
    val text = remember(name, age, accent, muted) {
        buildAnnotatedString {
            withStyle(SpanStyle(color = accent, fontWeight = FontWeight.Bold)) { append(name) }
            if (age != null) {
                withStyle(SpanStyle(color = muted)) {
                    if (name.isNotEmpty()) append(" · ")
                    append(age)
                }
            }
        }
    }
    Text(text = text, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

@Composable
private fun DefaultNewsRow(
    story: MusicNewsStory,
    age: String?,
    actionLabel: String,
    shape: RoundedCornerShape,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultNewsSurface(shape, null, VelunePressScale.Row, actionLabel, onClick)
            .padding(DefaultNewsRowPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VeluneCardDesign.RowTextGap)
    ) {
        ExploreStoryArtwork(
            story = story,
            shape = VeluneCardDesign.ThumbShape,
            glyphStyle = MaterialTheme.typography.titleLarge,
            modifier = Modifier.size(VeluneCardDesign.RowThumb)
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(VeluneCardDesign.RowLineGap)) {
            DefaultNewsKicker(story.source, age)
            Text(
                text = story.title,
                style = VeluneType.cardTitle.copy(fontSize = VeluneCardDesign.RowTitleSize),
                color = VeluneText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
