package com.velune.app.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Theaters
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import com.velune.app.ui.shapes.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.velune.app.ui.components.veluneUtilityColors
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.velune.app.ui.components.VelunePastelAmber
import com.velune.app.ui.components.VelunePastelLavender
import com.velune.app.ui.components.VelunePastelPeriwinkle
import com.velune.app.ui.components.VelunePastelRose
import com.velune.app.ui.components.VeluneUtilitySeed
import com.velune.app.ui.i18n.HOME_SUBTITLE_ALBUMS
import com.velune.app.ui.i18n.HOME_SUBTITLE_CHART_MARKET
import com.velune.app.ui.i18n.HOME_SUBTITLE_COLLECTIONS
import com.velune.app.ui.i18n.HOME_SUBTITLE_CURATED_PLAYLISTS
import com.velune.app.ui.i18n.HOME_SUBTITLE_DAILY_DISCOVER
import com.velune.app.ui.i18n.HOME_SUBTITLE_FAVORITE_RADIO
import com.velune.app.ui.i18n.HOME_SUBTITLE_FORGOTTEN_FAVORITES
import com.velune.app.ui.i18n.HOME_SUBTITLE_MORE_MUSIC
import com.velune.app.ui.i18n.HOME_SUBTITLE_NEW_RELEASES
import com.velune.app.ui.i18n.HOME_SUBTITLE_OFFLINE_DOWNLOADS
import com.velune.app.ui.i18n.HOME_SUBTITLE_OFFLINE_FAVORITES
import com.velune.app.ui.i18n.HOME_SUBTITLE_OFFLINE_PLAYLISTS
import com.velune.app.ui.i18n.HOME_SUBTITLE_OFFLINE_RECENT
import com.velune.app.ui.i18n.HOME_SUBTITLE_ORBIT
import com.velune.app.ui.i18n.HOME_SUBTITLE_QUICK_PICKS
import com.velune.app.ui.i18n.HOME_SUBTITLE_RELEASE_RADAR
import com.velune.app.ui.i18n.HOME_SUBTITLE_SIMILAR_ARTISTS
import com.velune.app.ui.i18n.HOME_SUBTITLE_TRENDING_ARTISTS
import com.velune.app.ui.i18n.HOME_SUBTITLE_VIDEOS
import com.velune.app.ui.i18n.HOME_SUBTITLE_YOUR_MUSIC
import com.velune.app.ui.theme.VeluneIsDefaultSkin

@Immutable
internal data class HomeSectionMedallion(val icon: ImageVector, val seed: Color)

internal const val HOME_MEDALLION_NONE = -1
internal const val HOME_MEDALLION_GENRE_HITS = 100
internal const val HOME_MEDALLION_MOST_DISCUSSED = 101
internal const val HOME_MEDALLION_TRENDING_VIDEOS = 102
internal const val HOME_MEDALLION_DISCOVERY = 103

internal fun homeSectionMedallion(key: Int): HomeSectionMedallion? = null

private val homeSectionMedallions: Map<Int, HomeSectionMedallion> by lazy {
    mapOf(
        HOME_SUBTITLE_OFFLINE_DOWNLOADS to HomeSectionMedallion(Icons.Rounded.DownloadDone, VeluneUtilitySeed),
        HOME_SUBTITLE_OFFLINE_PLAYLISTS to HomeSectionMedallion(Icons.AutoMirrored.Rounded.QueueMusic, VelunePastelLavender),
        HOME_SUBTITLE_OFFLINE_FAVORITES to HomeSectionMedallion(Icons.Rounded.Favorite, VelunePastelRose),
        HOME_SUBTITLE_OFFLINE_RECENT to HomeSectionMedallion(Icons.Rounded.History, VelunePastelPeriwinkle),
        HOME_SUBTITLE_ORBIT to HomeSectionMedallion(Icons.Rounded.TrackChanges, VelunePastelLavender),
        HOME_SUBTITLE_QUICK_PICKS to HomeSectionMedallion(Icons.Rounded.Bolt, VelunePastelAmber),
        HOME_SUBTITLE_FORGOTTEN_FAVORITES to HomeSectionMedallion(Icons.Rounded.Restore, VelunePastelRose),
        HOME_SUBTITLE_ALBUMS to HomeSectionMedallion(Icons.Rounded.Album, VelunePastelPeriwinkle),
        HOME_SUBTITLE_TRENDING_ARTISTS to HomeSectionMedallion(Icons.AutoMirrored.Rounded.TrendingUp, VelunePastelRose),
        HOME_SUBTITLE_NEW_RELEASES to HomeSectionMedallion(Icons.Rounded.NewReleases, VelunePastelAmber),
        HOME_SUBTITLE_VIDEOS to HomeSectionMedallion(Icons.Rounded.SmartDisplay, VeluneUtilitySeed),
        HOME_SUBTITLE_RELEASE_RADAR to HomeSectionMedallion(Icons.Rounded.Radar, VelunePastelLavender),
        HOME_SUBTITLE_SIMILAR_ARTISTS to HomeSectionMedallion(Icons.Rounded.Group, VelunePastelPeriwinkle),
        HOME_SUBTITLE_MORE_MUSIC to HomeSectionMedallion(Icons.Rounded.LibraryMusic, VeluneUtilitySeed),
        HOME_SUBTITLE_CURATED_PLAYLISTS to HomeSectionMedallion(Icons.Rounded.AutoAwesome, VelunePastelLavender),
        HOME_SUBTITLE_COLLECTIONS to HomeSectionMedallion(Icons.Rounded.CollectionsBookmark, VelunePastelAmber),
        HOME_SUBTITLE_DAILY_DISCOVER to HomeSectionMedallion(Icons.Rounded.Explore, VeluneUtilitySeed),
        HOME_SUBTITLE_FAVORITE_RADIO to HomeSectionMedallion(Icons.Rounded.Radio, VelunePastelRose),
        HOME_SUBTITLE_CHART_MARKET to HomeSectionMedallion(Icons.Rounded.Leaderboard, VelunePastelAmber),
        HOME_SUBTITLE_YOUR_MUSIC to HomeSectionMedallion(Icons.Rounded.LibraryMusic, VelunePastelPeriwinkle),
        HOME_MEDALLION_GENRE_HITS to HomeSectionMedallion(Icons.Rounded.Leaderboard, VelunePastelPeriwinkle),
        HOME_MEDALLION_MOST_DISCUSSED to HomeSectionMedallion(Icons.Rounded.Forum, VelunePastelRose),
        HOME_MEDALLION_TRENDING_VIDEOS to HomeSectionMedallion(Icons.Rounded.Theaters, VeluneUtilitySeed),
        HOME_MEDALLION_DISCOVERY to HomeSectionMedallion(Icons.Rounded.Style, VelunePastelRose)
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun HomeSectionMedallionBadge(medallion: HomeSectionMedallion, modifier: Modifier = Modifier) {
    val tone = veluneUtilityColors(medallion.seed)
    Box(
        modifier.size(if (VeluneIsDefaultSkin) 32.dp else 40.dp).clip(MaterialShapes.Cookie9Sided.toShape()).background(tone.accent),
        contentAlignment = Alignment.Center
    ) {
        Icon(medallion.icon, contentDescription = null, tint = tone.onAccent, modifier = Modifier.size(if (VeluneIsDefaultSkin) 16.dp else 20.dp))
    }
}
