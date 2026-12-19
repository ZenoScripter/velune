package com.velune.app.ui.library

import com.velune.app.ui.rememberCardTransformSource
import com.velune.app.ui.cardTransformTrigger
import com.velune.app.ui.cardTransformArtwork
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LibraryAddCheck
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.velune.app.domain.playableTrackCount
import com.velune.app.domain.totalDurationMs
import com.velune.app.domain.Playlist
import com.velune.app.domain.Track
import com.velune.app.ui.components.VeluneArtistAvatar
import com.velune.app.ui.components.VeluneRowText
import com.velune.app.ui.components.VeluneWavyProgress
import com.velune.app.ui.components.veluneArtistAccent
import com.velune.app.ui.i18n.LocalVeluneStrings
import com.velune.app.ui.i18n.formatLibraryDuration
import com.velune.app.ui.theme.VeluneCardDesign
import com.velune.app.ui.theme.VeluneCyan
import com.velune.app.ui.theme.VeluneMuted
import com.velune.app.ui.theme.VelunePanelSoft
import com.velune.app.ui.theme.VelunePink
import com.velune.app.ui.theme.VeluneText
import com.velune.app.ui.theme.VeluneType

internal val LibraryRowShape = VeluneCardDesign.EditorialShape
internal val LibraryArtworkShape = VeluneCardDesign.ThumbShape
internal val LibraryCardShape = VeluneCardDesign.SurfaceShape

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun LibraryTrackRow(
    track: Track,
    selected: Boolean,
    selectionActive: Boolean,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isFavorite: Boolean,
    isDownloaded: Boolean,
    downloadProgress: Int?,
    metadata: String? = null,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
    onFavorite: () -> Unit,
    onDownload: () -> Unit,
    onQueue: (() -> Unit)? = null,
    onAddToPlaylist: (() -> Unit)? = null,
    onEditTags: (() -> Unit)? = null,
    onKeepOffline: (() -> Unit)? = null,
    onDeleteDownload: (() -> Unit)? = null,
    onRemoveFromPlaylist: (() -> Unit)? = null,
    onChangeMatch: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (com.velune.app.ui.theme.VeluneIsAtelier) return com.velune.app.ui.media.AtelierLibraryTrackRow(track, selected, selectionActive, isCurrent, isPlaying, isFavorite, isDownloaded, downloadProgress, metadata, onClick, onLongClick, onFavorite, onDownload, onQueue, onAddToPlaylist, onEditTags, onKeepOffline, onDeleteDownload, onRemoveFromPlaylist, onChangeMatch, modifier)
    if (com.velune.app.ui.theme.VeluneIsMono) return com.velune.app.ui.media.MonoLibraryTrackRow(track, selected, selectionActive, isCurrent, isPlaying, isFavorite, isDownloaded, downloadProgress, metadata, onClick, onLongClick, onFavorite, onDownload, onQueue, onAddToPlaylist, onEditTags, onKeepOffline, onDeleteDownload, onRemoveFromPlaylist, onChangeMatch, modifier)
    val strings = LocalVeluneStrings.current
    var menuExpanded by remember { mutableStateOf(false) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(LibraryRowShape)
            .background(if (selected) VeluneCyan.copy(alpha = 0.14f) else Color.Transparent)
            .semantics { this.selected = selected }
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(start = VeluneCardDesign.RowHorizontalPadding, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(contentAlignment = Alignment.Center) {
            LibraryArtwork(
                url = track.largeThumbnailUrl.ifBlank { track.thumbnailUrl },
                fallbackUrl = com.velune.app.domain.VelunePersonalOrbit.youtubeFallbackArtwork(track).orEmpty(),
                title = track.title,
                modifier = Modifier.size(VeluneCardDesign.RowThumb),
                shape = LibraryArtworkShape,
                selected = selected
            )
            if (isPlaying) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(LibraryArtworkShape)
                        .background(Color.Black.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.GraphicEq,
                        contentDescription = strings.playing,
                        tint = VeluneCyan,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        Spacer(Modifier.width(VeluneCardDesign.RowTextGap))
        Column(modifier = Modifier.weight(1f)) {
            VeluneRowText(
                title = track.title,
                explicit = track.explicit,
                subtitle = libraryTrackSubtitle(track, metadata),
                titleColor = if (isCurrent) VeluneCyan else VeluneText,
                downloaded = isDownloaded,
                favorite = isFavorite,
                downloadedLabel = strings.downloaded,
                favoriteLabel = strings.favoritesPlain
            )
            if (downloadProgress != null) {
                VeluneWavyProgress(
                    progress = downloadProgress.coerceIn(0, 100) / 100f,
                    color = VeluneCyan,
                    trackColor = VelunePanelSoft,
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                )
            }
        }
        if (selectionActive) {
            Icon(
                if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (selected) VeluneCyan else VeluneMuted.copy(alpha = 0.35f),
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        } else {
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        Icons.Rounded.MoreVert,
                        contentDescription = strings.songOptions,
                        tint = VeluneMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text(strings.play) },
                        leadingIcon = { Icon(Icons.Rounded.PlayArrow, contentDescription = null) },
                        onClick = {
                            menuExpanded = false
                            onClick()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(if (isFavorite) strings.removeFromFavorites else strings.addToFavorites) },
                        leadingIcon = {
                            Icon(
                                if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = null,
                                tint = if (isFavorite) VelunePink else LocalContentColor.current
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onFavorite()
                        }
                    )
                    if (onQueue != null) {
                        DropdownMenuItem(
                            text = { Text(strings.addToQueue) },
                            leadingIcon = { Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onQueue()
                            }
                        )
                    }
                    if (onAddToPlaylist != null) {
                        DropdownMenuItem(
                            text = { Text(strings.addToPlaylist) },
                            leadingIcon = { Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onAddToPlaylist()
                            }
                        )
                    }
                    if (onEditTags != null) {
                        DropdownMenuItem(
                            text = { Text(strings.localEditTags) },
                            leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onEditTags()
                            }
                        )
                    }
                    if (onKeepOffline != null) {
                        DropdownMenuItem(
                            text = { Text(strings.saveOffline) },
                            leadingIcon = { Icon(Icons.Rounded.DownloadDone, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onKeepOffline()
                            }
                        )
                    }
                    if (onDeleteDownload != null) {
                        DropdownMenuItem(
                            text = { Text(strings.deleteDownload, color = VelunePink) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Delete, contentDescription = null, tint = VelunePink)
                            },
                            onClick = {
                                menuExpanded = false
                                onDeleteDownload()
                            }
                        )
                    } else if (!isDownloaded && downloadProgress == null) {
                        DropdownMenuItem(
                            text = { Text(strings.download) },
                            leadingIcon = { Icon(Icons.Rounded.Download, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onDownload()
                            }
                        )
                    }
                    if (onChangeMatch != null) {
                        DropdownMenuItem(
                            text = { Text(com.velune.app.ui.i18n.playlistImportHubCopy(strings.code)["changeMatch"], color = VeluneText) },
                            leadingIcon = {
                                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = VeluneCyan)
                            },
                            onClick = {
                                menuExpanded = false
                                onChangeMatch()
                            }
                        )
                    }
                    if (onRemoveFromPlaylist != null) {
                        DropdownMenuItem(
                            text = { Text(strings.removeFromPlaylist, color = VelunePink) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Delete, contentDescription = null, tint = VelunePink)
                            },
                            onClick = {
                                menuExpanded = false
                                onRemoveFromPlaylist()
                            }
                        )
                    }
                }
            }
        }
    }
}

private fun libraryTrackSubtitle(track: Track, metadata: String?): String {
    val identity = listOf(track.artist, track.album).filter(String::isNotBlank).joinToString(" · ")
    val extra = metadata?.trim().orEmpty()
    return listOf(identity, extra).filter(String::isNotBlank).joinToString(" · ")
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun LibraryPlaylistRow(
    playlist: Playlist,
    selected: Boolean,
    selectionActive: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onPlay: () -> Unit
) {
    val strings = LocalVeluneStrings.current
    Surface(
        color = if (selected) VeluneCyan.copy(alpha = 0.14f) else Color.Transparent,
        shape = LibraryRowShape,
        border = if (selected) BorderStroke(1.dp, VeluneCyan.copy(alpha = 0.55f)) else null,
        modifier = Modifier
            .fillMaxWidth()
            .clip(LibraryRowShape)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            LibraryArtwork(playlist.coverUrl, playlist.name, Modifier.size(64.dp), LibraryArtworkShape, selected)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    playlist.name,
                    color = VeluneText,
                    style = VeluneType.contentTitle,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${strings.formatTrackCount(playlist.playableTrackCount)} · ${strings.formatLibraryDuration(playlist.totalDurationMs)}",
                    color = VeluneMuted,
                    style = VeluneType.caption
                )
            }
            if (selectionActive) {
                Icon(
                    if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (selected) VeluneCyan else VeluneMuted.copy(alpha = 0.35f)
                )
            } else {
                IconButton(onClick = onPlay, enabled = playlist.tracks.isNotEmpty()) {
                    Icon(
                        Icons.AutoMirrored.Rounded.PlaylistPlay,
                        contentDescription = "${strings.play}, ${playlist.name}",
                        tint = if (playlist.tracks.isNotEmpty()) VeluneCyan else VeluneMuted.copy(alpha = 0.35f)
                    )
                }
            }
        }
    }
}

@Composable
internal fun LibrarySavedPlaylistRow(
    saved: com.velune.app.domain.SavedPlaylist,
    removeLabel: String,
    onOpen: () -> Unit,
    onRemove: () -> Unit
) {
    val subtitle = listOf(saved.hit.author, saved.hit.trackCountLabel).filter(String::isNotBlank).joinToString(" · ")
    Surface(
        color = Color.Transparent,
        shape = LibraryRowShape,
        modifier = Modifier
            .fillMaxWidth()
            .clip(LibraryRowShape)
            .clickable(onClickLabel = saved.hit.title, onClick = onOpen)
    ) {
        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            LibraryArtwork(saved.hit.thumbnailUrl, saved.hit.title, Modifier.size(64.dp), LibraryArtworkShape, false)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    saved.hit.title,
                    color = VeluneText,
                    style = VeluneType.contentTitle,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle.isNotBlank()) {
                    Text(subtitle, color = VeluneMuted, style = VeluneType.caption, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            IconButton(onClick = onRemove) {
                Icon(
                    Icons.Rounded.LibraryAddCheck,
                    contentDescription = "$removeLabel, ${saved.hit.title}",
                    tint = VeluneCyan
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun LibraryAlbumRow(
    album: LibraryAlbum,
    selected: Boolean,
    selectionActive: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onPlay: () -> Unit
) {
    val strings = LocalVeluneStrings.current
    Surface(
        color = if (selected) VeluneCyan.copy(alpha = 0.14f) else Color.Transparent,
        shape = LibraryRowShape,
        border = if (selected) BorderStroke(1.dp, VeluneCyan.copy(alpha = 0.55f)) else null,
        modifier = Modifier
            .fillMaxWidth()
            .clip(LibraryRowShape)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            LibraryArtwork(album.artworkUrl, album.title, Modifier.size(56.dp), LibraryArtworkShape, selected)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    album.title,
                    color = VeluneText,
                    style = VeluneType.contentTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    listOf(album.artist, album.year, strings.formatTrackCount(album.tracks.size))
                        .filter(String::isNotBlank)
                        .joinToString(" · "),
                    color = VeluneMuted,
                    style = VeluneType.caption,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (selectionActive) {
                Icon(
                    if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (selected) VeluneCyan else VeluneMuted.copy(alpha = 0.35f)
                )
            } else {
                IconButton(onClick = onPlay) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = strings.play, tint = VeluneCyan)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun LibraryArtistRow(
    artist: LibraryArtist,
    selected: Boolean,
    selectionActive: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onPlay: () -> Unit
) {
    val strings = LocalVeluneStrings.current
    Surface(
        color = if (selected) VeluneCyan.copy(alpha = 0.14f) else Color.Transparent,
        shape = LibraryRowShape,
        border = if (selected) BorderStroke(1.dp, VeluneCyan.copy(alpha = 0.55f)) else null,
        modifier = Modifier
            .fillMaxWidth()
            .clip(LibraryRowShape)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            LibraryArtistAvatar(artist = artist, size = 56.dp, selected = selected)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    artist.name,
                    color = VeluneText,
                    style = VeluneType.contentTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${strings.formatTrackCount(artist.tracks.size)} · ${strings.libraryTitle}",
                    color = VeluneMuted,
                    fontSize = 11.sp
                )
            }
            if (selectionActive) {
                Icon(
                    if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (selected) VeluneCyan else VeluneMuted.copy(alpha = 0.35f)
                )
            } else if (artist.tracks.isNotEmpty()) {
                IconButton(onClick = onPlay) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = strings.play, tint = VeluneCyan)
                }
            }
        }
    }
}

@Composable
internal fun LibraryPlaylistGridRow(
    playlists: List<Playlist>,
    selectedKeys: Set<String>,
    selectionActive: Boolean,
    onOpen: (Playlist) -> Unit,
    onSelect: (Playlist) -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        playlists.forEach { playlist ->
            LibraryPlaylistGridCard(
                playlist = playlist,
                selected = "playlist:${playlist.id}" in selectedKeys,
                selectionActive = selectionActive,
                onClick = { onOpen(playlist) },
                onLongClick = { onSelect(playlist) },
                modifier = Modifier.weight(1f)
            )
        }
        if (playlists.size == 1) Spacer(Modifier.weight(1f))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LibraryPlaylistGridCard(
    playlist: Playlist,
    selected: Boolean,
    selectionActive: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier
) {
    val strings = LocalVeluneStrings.current
    val transformSource = rememberCardTransformSource(playlist.coverUrl, VeluneCardDesign.SurfaceCorner)
    Column(modifier = modifier.cardTransformTrigger(transformSource).combinedClickable(onClick = onClick, onLongClick = onLongClick)) {
        Box(Modifier.cardTransformArtwork(transformSource)) {
            LibraryArtwork(
                playlist.coverUrl,
                playlist.name,
                Modifier.fillMaxWidth().aspectRatio(1f),
                LibraryCardShape,
                selected
            )
            if (selectionActive) {
                Icon(
                    if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (selected) VeluneCyan else Color.White.copy(alpha = 0.55f),
                    modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            playlist.name,
            color = VeluneText,
            style = VeluneType.cardTitle,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(strings.formatTrackCount(playlist.playableTrackCount), color = VeluneMuted, style = VeluneType.caption)
    }
}

@Composable
internal fun LibraryAlbumGridRows(
    albums: List<LibraryAlbum>,
    selectedKeys: Set<String>,
    selectionActive: Boolean,
    onOpen: (LibraryAlbum) -> Unit,
    onSelect: (LibraryAlbum) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        albums.chunked(2).forEach { rowItems ->
            LibraryAlbumGridRow(
                albums = rowItems,
                selectedKeys = selectedKeys,
                selectionActive = selectionActive,
                onOpen = onOpen,
                onSelect = onSelect
            )
        }
    }
}

@Composable
internal fun LibraryAlbumGridRow(
    albums: List<LibraryAlbum>,
    selectedKeys: Set<String>,
    selectionActive: Boolean,
    onOpen: (LibraryAlbum) -> Unit,
    onSelect: (LibraryAlbum) -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        albums.forEach { album ->
            LibraryAlbumGridCard(
                album = album,
                selected = "album:${album.key}" in selectedKeys,
                selectionActive = selectionActive,
                onClick = { onOpen(album) },
                onLongClick = { onSelect(album) },
                modifier = Modifier.weight(1f)
            )
        }
        if (albums.size == 1) Spacer(Modifier.weight(1f))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LibraryAlbumGridCard(
    album: LibraryAlbum,
    selected: Boolean,
    selectionActive: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier
) {
    val transformSource = rememberCardTransformSource(album.artworkUrl, VeluneCardDesign.SurfaceCorner)
    Column(modifier = modifier.cardTransformTrigger(transformSource).combinedClickable(onClick = onClick, onLongClick = onLongClick)) {
        Box(Modifier.cardTransformArtwork(transformSource)) {
            LibraryArtwork(
                album.artworkUrl,
                album.title,
                Modifier.fillMaxWidth().aspectRatio(1f),
                LibraryCardShape,
                selected
            )
            if (selectionActive) {
                Icon(
                    if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (selected) VeluneCyan else Color.White.copy(alpha = 0.55f),
                    modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            album.title,
            color = VeluneText,
            style = VeluneType.cardTitle,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            listOf(album.artist, album.year).filter(String::isNotBlank).joinToString(" · "),
            color = VeluneMuted,
            style = VeluneType.caption,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun LibraryArtistGridRow(
    artists: List<LibraryArtist>,
    selectedKeys: Set<String>,
    selectionActive: Boolean,
    onOpen: (LibraryArtist) -> Unit,
    onSelect: (LibraryArtist) -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        artists.forEach { artist ->
            LibraryArtistGridCard(
                artist = artist,
                selected = "artist:${artist.key}" in selectedKeys,
                selectionActive = selectionActive,
                onClick = { onOpen(artist) },
                onLongClick = { onSelect(artist) },
                modifier = Modifier.weight(1f)
            )
        }
        if (artists.size == 1) Spacer(Modifier.weight(1f))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LibraryArtistGridCard(
    artist: LibraryArtist,
    selected: Boolean,
    selectionActive: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier
) {
    val strings = LocalVeluneStrings.current
    Column(
        modifier = modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            LibraryArtistAvatar(artist = artist, size = 152.dp, selected = selected)
            if (selectionActive) {
                Icon(
                    if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (selected) VeluneCyan else Color.White.copy(alpha = 0.55f),
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            artist.name,
            color = VeluneText,
            style = VeluneType.cardTitle,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(strings.formatTrackCount(artist.tracks.size), color = VeluneMuted, style = VeluneType.caption)
    }
}

@Composable
internal fun LibraryArtistAvatar(
    artist: LibraryArtist,
    size: Dp,
    selected: Boolean
) {
    val accent = veluneArtistAccent(artist.browseId.ifBlank { artist.key })
    VeluneArtistAvatar(
        name = artist.name,
        thumbnailUrl = artist.artworkUrl,
        accentStart = accent.first,
        accentEnd = accent.second,
        size = size,
        ringOverride = if (selected) VeluneCyan else null
    )
}

@Composable
internal fun LibraryArtwork(
    url: String,
    title: String,
    modifier: Modifier,
    shape: androidx.compose.ui.graphics.Shape,
    selected: Boolean,
    fallbackUrl: String = ""
) {
    var failed by remember(url, fallbackUrl) { mutableStateOf(false) }
    var usingFallback by remember(url, fallbackUrl) { mutableStateOf(url.isBlank()) }
    val model = if (usingFallback) fallbackUrl else url
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .clip(shape)
            .background(colors.surfaceContainerHigh)
            .then(if (selected) Modifier.border(2.dp, VeluneCyan, shape) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (model.isNotBlank() && !failed) {
            AsyncImage(
                model = model,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                onError = {
                    if (!usingFallback && fallbackUrl.isNotBlank() && fallbackUrl != url) usingFallback = true else failed = true
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                Icons.Rounded.LibraryMusic,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}
