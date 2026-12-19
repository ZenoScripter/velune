package com.velune.app.ui.recap

import com.velune.app.ui.components.VeluneMediaTitle
import com.velune.app.ui.overlayScreenBottomPadding
import com.velune.app.ui.components.VeluneBackButton
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.velune.app.domain.recap.Daypart
import com.velune.app.domain.recap.ListeningPulsePoint
import com.velune.app.domain.recap.ListeningRecapPeriod
import com.velune.app.domain.recap.ListeningRecapSummary
import com.velune.app.domain.recap.RecapHighlightStat
import com.velune.app.domain.recap.TopAlbumStat
import com.velune.app.domain.recap.TopArtistStat
import com.velune.app.domain.recap.TopTrackStat
import com.velune.app.ui.components.VeluneArtistAvatar
import com.velune.app.ui.components.VeluneConnectedDefaults
import com.velune.app.ui.components.VeluneConnectedPosition
import com.velune.app.ui.components.VeluneConnectedStyle
import com.velune.app.ui.components.VelunePressScale
import com.velune.app.ui.components.VeluneSkeletonBlock
import com.velune.app.ui.components.veluneArtistAccent
import com.velune.app.ui.components.veluneConnectedRowSurface
import com.velune.app.ui.components.veluneConnectedSurface
import com.velune.app.ui.components.velunePressable
import com.velune.app.ui.i18n.VeluneStrings
import com.velune.app.ui.i18n.LocalVeluneStrings
import com.velune.app.ui.theme.VeluneBlack
import com.velune.app.ui.theme.VeluneCyan
import com.velune.app.ui.theme.VeluneInk
import com.velune.app.ui.theme.VeluneMuted
import com.velune.app.ui.theme.VeluneOrange
import com.velune.app.ui.theme.VelunePanel
import com.velune.app.ui.theme.VelunePink
import com.velune.app.ui.theme.VeluneText
import com.velune.app.ui.theme.VeluneTypeRhythm
import com.velune.app.ui.theme.VeluneViolet
import java.text.NumberFormat
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import java.time.format.TextStyle as DayTextStyle

private val RecapPeriods = listOf(
    ListeningRecapPeriod.Days7,
    ListeningRecapPeriod.Days30,
    ListeningRecapPeriod.Days365,
    ListeningRecapPeriod.AllTime
)

@Composable
fun VeluneListeningRecapOverlay(
    recap: ListeningRecapSummary,
    period: ListeningRecapPeriod,
    loading: Boolean,
    modifier: Modifier = Modifier,
    onSelectPeriod: (ListeningRecapPeriod) -> Unit,
    onPlayTrack: ((TopTrackStat) -> Unit)? = null,
    onOpenArtist: ((String) -> Unit)? = null,
    onClose: () -> Unit
) {
    val strings = LocalVeluneStrings.current
    val locale = remember(strings.code) { Locale.forLanguageTag(strings.code) }
    val number = remember(locale) { NumberFormat.getIntegerInstance(locale) }
    val isDark = MaterialTheme.colorScheme.background.run { (red * 0.299 + green * 0.587 + blue * 0.114) < 0.5 }
    val bgGradient = if (isDark) {
        Brush.verticalGradient(listOf(VeluneInk, VeluneBlack))
    } else {
        Brush.verticalGradient(listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.background))
    }

    val style = VeluneConnectedDefaults.style(accent = VeluneCyan)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgGradient)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = overlayScreenBottomPadding()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(contentType = "recap-header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VeluneBackButton(onClick = onClose, contentDescription = strings.back)
                    Column(modifier = Modifier.padding(start = 6.dp)) {
                        Text(
                            text = strings.listeningRecap,
                            color = VeluneText,
                            fontSize = 24.sp,
                            lineHeight = VeluneTypeRhythm.lineHeight(24.sp),
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = strings.recapSubtitle,
                            color = VeluneMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            item(contentType = "recap-period-selector") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(style.gap)
                ) {
                    RecapPeriods.forEachIndexed { index, entry ->
                        RecapPeriodChip(
                            label = periodLabel(entry, strings),
                            selected = entry == period,
                            position = VeluneConnectedPosition.of(index, RecapPeriods.size),
                            style = style,
                            accent = VeluneCyan,
                            onClick = { onSelectPeriod(entry) }
                        )
                    }
                }
            }

            if (loading && !recap.hasSignal) {
                item(contentType = "recap-loading") {
                    Column(
                        modifier = Modifier.padding(vertical = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        VeluneSkeletonBlock(width = 240.dp, height = 32.dp, accent = VeluneCyan)
                        VeluneSkeletonBlock(width = 340.dp, height = 110.dp, accent = VeluneCyan)
                        VeluneSkeletonBlock(width = 340.dp, height = 80.dp, accent = VeluneCyan)
                        VeluneSkeletonBlock(width = 340.dp, height = 80.dp, accent = VeluneCyan)
                    }
                }
            } else if (!recap.hasSignal) {
                item(contentType = "recap-empty") {
                    RecapEmptyView(strings = strings)
                }
            } else {
                item(contentType = "recap-hero") {
                    RecapHeroCard(
                        recap = recap,
                        period = period,
                        strings = strings,
                        number = number,
                        isDark = isDark
                    )
                }

                item(contentType = "recap-highlights-title") {
                    RecapSectionTitle(title = strings.highlightsTitle, icon = Icons.Rounded.AutoAwesome, accent = VeluneViolet)
                }
                item(contentType = "recap-highlights") {
                    RecapHighlightsGrid(
                        recap = recap,
                        strings = strings,
                        locale = locale,
                        number = number,
                        isDark = isDark
                    )
                }

                if (recap.topTracks.isNotEmpty()) {
                    item(contentType = "recap-tracks-title") {
                        RecapSectionTitle(title = strings.topTracksTitle, icon = Icons.Rounded.Headphones, accent = VeluneCyan)
                    }
                    itemsIndexed(
                        recap.topTracks,
                        key = { _, track -> "recap-track-${track.trackId}-${track.rank}" },
                        contentType = { _, _ -> "recap-track-row" }
                    ) { index, track ->
                        TopTrackRow(
                            track = track,
                            position = VeluneConnectedPosition.of(index, recap.topTracks.size),
                            style = style,
                            strings = strings,
                            number = number,
                            onPlay = { onPlayTrack?.invoke(track) }
                        )
                    }
                }

                if (recap.topArtists.isNotEmpty()) {
                    item(contentType = "recap-artists-title") {
                        RecapSectionTitle(title = strings.topArtistsTitle, icon = Icons.Rounded.Person, accent = VelunePink)
                    }
                    itemsIndexed(
                        recap.topArtists,
                        key = { _, artist -> "recap-artist-${artist.name}-${artist.rank}" },
                        contentType = { _, _ -> "recap-artist-row" }
                    ) { index, artist ->
                        TopArtistRow(
                            artist = artist,
                            position = VeluneConnectedPosition.of(index, recap.topArtists.size),
                            style = style,
                            strings = strings,
                            number = number,
                            onOpen = { onOpenArtist?.invoke(artist.name) }
                        )
                    }
                }

                if (recap.topAlbums.isNotEmpty()) {
                    item(contentType = "recap-albums-title") {
                        RecapSectionTitle(title = strings.topAlbumsTitle, icon = Icons.Rounded.Album, accent = VeluneOrange)
                    }
                    itemsIndexed(
                        recap.topAlbums,
                        key = { _, album -> "recap-album-${album.title}-${album.rank}" },
                        contentType = { _, _ -> "recap-album-row" }
                    ) { index, album ->
                        TopAlbumRow(
                            album = album,
                            position = VeluneConnectedPosition.of(index, recap.topAlbums.size),
                            style = style,
                            strings = strings,
                            number = number
                        )
                    }
                }

                if (recap.dailyActivity.any { it.listenedMs > 0L }) {
                    item(contentType = "recap-pulse-title") {
                        val chartTitle = if (period == ListeningRecapPeriod.Days365 || period == ListeningRecapPeriod.AllTime) {
                            strings.recapRecentActivity
                        } else {
                            strings.pulseProActivity
                        }
                        val chartSubtitle = if (period == ListeningRecapPeriod.Days365 || period == ListeningRecapPeriod.AllTime) {
                            strings.recapActivityLast30Days
                        } else {
                            null
                        }
                        RecapSectionTitle(
                            title = chartTitle,
                            subtitle = chartSubtitle,
                            icon = Icons.Rounded.CalendarMonth,
                            accent = VeluneCyan
                        )
                    }
                    item(contentType = "recap-pulse-chart") {
                        RecapTimelineChart(
                            points = recap.dailyActivity,
                            locale = locale,
                            strings = strings,
                            isDark = isDark
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.RecapPeriodChip(
    label: String,
    selected: Boolean,
    position: VeluneConnectedPosition,
    style: VeluneConnectedStyle,
    accent: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .veluneConnectedRowSurface(position, style, selected = selected)
            .velunePressable(
                onClick = onClick,
                pressedScale = VelunePressScale.Row,
                role = Role.Tab,
                onClickLabel = label
            )
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) accent else VeluneMuted,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RecapHeroCard(
    recap: ListeningRecapSummary,
    period: ListeningRecapPeriod,
    strings: VeluneStrings,
    number: NumberFormat,
    isDark: Boolean
) {
    val shape = RoundedCornerShape(26.dp)
    val borderColor = if (isDark) Color.White.copy(alpha = 0.09f) else Color.Black.copy(alpha = 0.08f)
    val panelBg = if (isDark) VelunePanel.copy(alpha = 0.95f) else MaterialTheme.colorScheme.surface

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = panelBg,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            VeluneCyan.copy(alpha = if (isDark) 0.12f else 0.08f),
                            VeluneViolet.copy(alpha = if (isDark) 0.08f else 0.04f),
                            Color.Transparent
                        )
                    )
                )
                .padding(22.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(VeluneCyan.copy(alpha = 0.14f))
                        .border(1.dp, VeluneCyan.copy(alpha = 0.28f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = periodLabel(period, strings).uppercase(),
                        color = VeluneCyan,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = formatRecapDuration(recap.totalListenMs, strings, number),
                        color = VeluneText,
                        fontSize = 38.sp,
                        lineHeight = VeluneTypeRhythm.lineHeight(38.sp),
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-1.0).sp
                    )
                    Text(
                        text = strings.pulseMinutes,
                        color = VeluneMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RecapMiniStat(
                        icon = Icons.Rounded.PlayArrow,
                        value = number.format(recap.totalPlays),
                        label = strings.pulsePlays,
                        accent = VeluneCyan,
                        isDark = isDark
                    )
                    RecapMiniStat(
                        icon = Icons.Rounded.MusicNote,
                        value = number.format(recap.uniqueTracks),
                        label = strings.statTracks,
                        accent = VeluneViolet,
                        isDark = isDark
                    )
                    RecapMiniStat(
                        icon = Icons.Rounded.Person,
                        value = number.format(recap.uniqueArtists),
                        label = strings.statArtists,
                        accent = VelunePink,
                        isDark = isDark
                    )
                    if (recap.uniqueAlbums > 0) {
                        RecapMiniStat(
                            icon = Icons.Rounded.Album,
                            value = number.format(recap.uniqueAlbums),
                            label = strings.albumsPlain,
                            accent = VeluneOrange,
                            isDark = isDark
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.RecapMiniStat(
    icon: ImageVector,
    value: String,
    label: String,
    accent: Color,
    isDark: Boolean = true
) {
    val bg = if (isDark) Color.White.copy(alpha = 0.035f) else Color.Black.copy(alpha = 0.03f)
    val border = if (isDark) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.06f)
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(14.dp))
            .padding(horizontal = 6.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(13.dp))
        Text(text = value, color = VeluneText, fontSize = 14.sp, fontWeight = FontWeight.Black, maxLines = 1)
        Text(
            text = label,
            color = VeluneMuted,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RecapHighlightsGrid(
    recap: ListeningRecapSummary,
    strings: VeluneStrings,
    locale: Locale,
    number: NumberFormat,
    isDark: Boolean
) {
    val highlights = recap.highlights
    val timeFormatter = remember(locale) {
        DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale)
    }
    val percentFormat = remember(locale) {
        NumberFormat.getPercentInstance(locale).apply {
            maximumFractionDigits = 0
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RecapHighlightCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.LocalFireDepartment,
                accent = VeluneOrange,
                title = strings.streakHighlight,
                headline = "${number.format(highlights.currentStreakDays)} ${strings.recapUnitDays}",
                subtitle = if (highlights.bestStreakDays > 0) {
                    strings.recapStreakMax.replace("%s", number.format(highlights.bestStreakDays))
                } else "",
                isDark = isDark
            )
            val daypartName = highlights.favoriteDaypart?.let { formatDaypart(it, strings) }.orEmpty()
            val hourText = if (highlights.favoriteHour in 0..23) {
                LocalTime.of(highlights.favoriteHour, 0).format(timeFormatter)
            } else ""
            if (daypartName.isNotBlank()) {
                RecapHighlightCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Schedule,
                    accent = VeluneViolet,
                    title = strings.favoriteTimeHighlight,
                    headline = daypartName,
                    subtitle = if (hourText.isNotBlank()) "${strings.pulseProPeak}: $hourText" else "",
                    isDark = isDark
                )
            } else {
                RecapHighlightCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.CheckCircle,
                    accent = VeluneViolet,
                    title = strings.recapCompletionRate,
                    headline = percentFormat.format(recap.completionRate / 100.0),
                    subtitle = "${number.format(recap.totalPlays)} ${strings.pulsePlays}",
                    isDark = isDark
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val mostActiveText = highlights.mostActiveDayDate?.format(
                DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
            ) ?: ""
            RecapHighlightCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.CalendarMonth,
                accent = VeluneCyan,
                title = strings.mostActiveDayHighlight,
                headline = if (highlights.mostActiveDayMinutes > 0) "${number.format(highlights.mostActiveDayMinutes)} ${strings.recapUnitMinutes}" else "—",
                subtitle = mostActiveText,
                isDark = isDark
            )
            if (highlights.discoveryRate >= 0) {
                RecapHighlightCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Explore,
                    accent = VelunePink,
                    title = strings.discoveryHighlight,
                    headline = percentFormat.format(highlights.discoveryRate / 100.0),
                    subtitle = "${percentFormat.format(highlights.repeatRate / 100.0)} ${strings.recapRepeatLabel}",
                    isDark = isDark
                )
            } else {
                RecapHighlightCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Schedule,
                    accent = VelunePink,
                    title = strings.pulseProAverage,
                    headline = "${number.format(highlights.averageMinutesPerDay)} ${strings.recapUnitMinutes}",
                    subtitle = periodLabel(recap.period, strings),
                    isDark = isDark
                )
            }
        }

        if (highlights.mostReplayedTrack != null) {
            val track = highlights.mostReplayedTrack
            RecapHighlightCard(
                modifier = Modifier.fillMaxWidth(),
                icon = Icons.Rounded.Replay,
                accent = Color(0xFFFFC857),
                title = strings.replayHighlight,
                headline = track.title,
                subtitle = "${track.artist} · ${number.format(track.plays)} ${strings.pulsePlays}",
                isDark = isDark
            )
        }
    }
}

@Composable
private fun RecapHighlightCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    accent: Color,
    title: String,
    headline: String,
    subtitle: String,
    isDark: Boolean
) {
    val cardShape = RoundedCornerShape(18.dp)
    val panelBg = if (isDark) VelunePanel.copy(alpha = 0.85f) else MaterialTheme.colorScheme.surface
    val borderCol = if (isDark) Color.White.copy(alpha = 0.07f) else Color.Black.copy(alpha = 0.06f)

    Surface(
        modifier = modifier,
        shape = cardShape,
        color = panelBg,
        border = BorderStroke(1.dp, borderCol)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
                Text(
                    text = title,
                    color = VeluneMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = headline,
                color = VeluneText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    color = VeluneMuted,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TopTrackRow(
    track: TopTrackStat,
    position: VeluneConnectedPosition,
    style: VeluneConnectedStyle,
    strings: VeluneStrings,
    number: NumberFormat,
    onPlay: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .veluneConnectedSurface(position, style)
            .velunePressable(
                onClick = onPlay,
                pressedScale = VelunePressScale.Row,
                role = Role.Button,
                onClickLabel = track.title
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "#${number.format(track.rank)}",
            color = if (track.rank == 1) VeluneCyan else VeluneMuted,
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.width(28.dp),
            textAlign = TextAlign.Center
        )

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White.copy(alpha = 0.06f)),
            contentAlignment = Alignment.Center
        ) {
            if (track.thumbnailUrl.isNotBlank()) {
                AsyncImage(
                    model = track.thumbnailUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = VeluneMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            VeluneMediaTitle(
                text = track.title,
                color = VeluneText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = track.artist,
                color = VeluneMuted,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = "${number.format(track.plays)} ${strings.pulsePlays}",
                color = VeluneCyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "${number.format(track.totalMinutes)} ${strings.recapUnitMinutes}",
                color = VeluneMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun TopArtistRow(
    artist: TopArtistStat,
    position: VeluneConnectedPosition,
    style: VeluneConnectedStyle,
    strings: VeluneStrings,
    number: NumberFormat,
    onOpen: () -> Unit
) {
    val artistAccents = remember(artist.name) { veluneArtistAccent(artist.name) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .veluneConnectedSurface(position, style)
            .velunePressable(
                onClick = onOpen,
                pressedScale = VelunePressScale.Row,
                role = Role.Button,
                onClickLabel = artist.name
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "#${number.format(artist.rank)}",
            color = if (artist.rank == 1) VelunePink else VeluneMuted,
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.width(28.dp),
            textAlign = TextAlign.Center
        )

        VeluneArtistAvatar(
            name = artist.name,
            thumbnailUrl = artist.thumbnailUrl,
            accentStart = artistAccents.first,
            accentEnd = artistAccents.second,
            size = 44.dp
        )

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = artist.name,
                color = VeluneText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (artist.trackCount > 0) {
                Text(
                    text = strings.formatTrackCount(artist.trackCount),
                    color = VeluneMuted,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = "${number.format(artist.plays)} ${strings.pulsePlays}",
                color = VelunePink,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "${number.format(artist.totalMinutes)} ${strings.recapUnitMinutes}",
                color = VeluneMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun TopAlbumRow(
    album: TopAlbumStat,
    position: VeluneConnectedPosition,
    style: VeluneConnectedStyle,
    strings: VeluneStrings,
    number: NumberFormat
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .veluneConnectedSurface(position, style)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "#${number.format(album.rank)}",
            color = if (album.rank == 1) VeluneOrange else VeluneMuted,
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.width(28.dp),
            textAlign = TextAlign.Center
        )

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(VeluneOrange.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            if (album.thumbnailUrl.isNotBlank()) {
                AsyncImage(
                    model = album.thumbnailUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Album,
                    contentDescription = null,
                    tint = VeluneOrange,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = album.title,
                color = VeluneText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = album.artist,
                color = VeluneMuted,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = "${number.format(album.plays)} ${strings.pulsePlays}",
                color = VeluneOrange,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "${number.format(album.totalMinutes)} ${strings.recapUnitMinutes}",
                color = VeluneMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun RecapTimelineChart(
    points: List<ListeningPulsePoint>,
    locale: Locale,
    strings: VeluneStrings,
    isDark: Boolean
) {
    val peakMs = points.maxOfOrNull { it.listenedMs } ?: 0L
    val panelBg = if (isDark) VelunePanel.copy(alpha = 0.85f) else MaterialTheme.colorScheme.surface
    val borderCol = if (isDark) Color.White.copy(alpha = 0.07f) else Color.Black.copy(alpha = 0.06f)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = panelBg,
        border = BorderStroke(1.dp, borderCol)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                points.forEach { point ->
                    val fraction = if (peakMs > 0L) {
                        (point.listenedMs.toFloat() / peakMs.toFloat()).coerceIn(0.08f, 1f)
                    } else {
                        0.08f
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(fraction)
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(
                                if (point.listenedMs == peakMs && peakMs > 0L) {
                                    VeluneCyan
                                } else if (point.listenedMs > 0L) {
                                    VeluneCyan.copy(alpha = 0.65f)
                                } else {
                                    Color.White.copy(alpha = 0.06f)
                                }
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun RecapSectionTitle(
    title: String,
    icon: ImageVector,
    accent: Color,
    subtitle: String? = null
) {
    Column(modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            Text(
                text = title,
                color = VeluneText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black
            )
        }
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                color = VeluneMuted,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = 24.dp, top = 2.dp)
            )
        }
    }
}

@Composable
private fun RecapEmptyView(strings: VeluneStrings) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(VeluneCyan.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Headphones,
                contentDescription = null,
                tint = VeluneCyan,
                modifier = Modifier.size(28.dp)
            )
        }
        Text(
            text = strings.emptyRecapTitle,
            color = VeluneText,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            text = strings.emptyRecapSubtitle,
            color = VeluneMuted,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}

private fun periodLabel(period: ListeningRecapPeriod, strings: VeluneStrings): String = when (period) {
    ListeningRecapPeriod.Days7 -> strings.recapPeriod7Days
    ListeningRecapPeriod.Days30 -> strings.recapPeriod30Days
    ListeningRecapPeriod.Days365 -> strings.recapPeriod365Days
    ListeningRecapPeriod.AllTime -> strings.recapPeriodAllTime
}

private fun formatRecapDuration(listenedMs: Long, strings: VeluneStrings, number: NumberFormat): String {
    val totalMinutes = listenedMs / 60_000L
    val hours = totalMinutes / 60L
    val remainingMinutes = totalMinutes % 60L
    return when {
        hours > 0 && remainingMinutes > 0 -> "${number.format(hours)} ${strings.recapUnitHours} ${number.format(remainingMinutes)} ${strings.recapUnitMinutes}"
        hours > 0 -> "${number.format(hours)} ${strings.recapUnitHours}"
        else -> "${number.format(totalMinutes)} ${strings.recapUnitMinutes}"
    }
}

private fun formatDaypart(daypart: Daypart, strings: VeluneStrings): String = when (daypart) {
    Daypart.Morning -> strings.daypartMorning
    Daypart.Afternoon -> strings.daypartAfternoon
    Daypart.Evening -> strings.daypartEvening
    Daypart.Night -> strings.daypartNight
}
