package com.velune.app.data.locallibrary

import com.velune.app.domain.AlbumHit
import com.velune.app.domain.VeluneTab
import com.velune.app.domain.Playlist
import com.velune.app.domain.PlaylistAlbumEntry
import com.velune.app.domain.Track
import com.velune.app.ui.veluneBarTabs
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalModePolicyTest {

    @After
    fun tearDown() {
        LocalModePolicy.resetForTest(false)
    }

    @Test
    fun localModeDefaultsOffAndPreservesStandardNavigation() {
        LocalModePolicy.resetForTest(false)
        assertFalse(LocalModePolicy.isEnabled())
        assertEquals(VeluneTab.Explore, coerceTabForLocalMode(VeluneTab.Explore, localMode = false))
        assertEquals(VeluneTab.Radio, coerceTabForLocalMode(VeluneTab.Radio, localMode = false))
        assertEquals(
            listOf(VeluneTab.Home, VeluneTab.Search, VeluneTab.Explore, VeluneTab.Library),
            veluneBarTabs(
                listOf(VeluneTab.Home, VeluneTab.Search, VeluneTab.Explore, VeluneTab.Library),
                radioReplacesSearch = false,
                localMode = false
            )
        )
    }

    @Test
    fun localModeHidesExploreAndRadioAcrossAllSkinNavigationOrders() {
        val standardOrder = listOf(VeluneTab.Home, VeluneTab.Search, VeluneTab.Explore, VeluneTab.Library)
        assertEquals(
            listOf(VeluneTab.Home, VeluneTab.Search, VeluneTab.Library),
            veluneBarTabs(standardOrder, radioReplacesSearch = true, localMode = true)
        )
        assertEquals(
            listOf(VeluneTab.Library, VeluneTab.Home, VeluneTab.Search),
            localModeBarTabs(listOf(VeluneTab.Library, VeluneTab.Explore, VeluneTab.Home))
        )
        assertEquals(VeluneTab.Home, coerceTabForLocalMode(VeluneTab.Explore, localMode = true))
        assertEquals(VeluneTab.Home, coerceTabForLocalMode(VeluneTab.Radio, localMode = true))
        assertEquals(VeluneTab.Search, coerceTabForLocalMode(VeluneTab.Search, localMode = true))
        assertEquals(VeluneTab.Library, coerceTabForLocalMode(VeluneTab.Library, localMode = true))
    }

    @Test
    fun playableTrackFilterAllowsOnlyLocalAndDownloadedAudio() {
        val localDeviceTrack = sampleTrack(
            id = "local:external:10",
            streamUrl = "content://media/external/audio/media/10",
            source = LOCAL_MEDIA_SOURCE
        )
        val fileUriTrack = sampleTrack(
            id = "file-1",
            streamUrl = "file:///storage/emulated/0/Music/song.flac",
            source = ""
        )
        val offlineDownloadedTrack = sampleTrack(
            id = "yt-downloaded",
            streamUrl = "",
            source = "YouTube"
        )
        val remoteOnlyTrack = sampleTrack(
            id = "yt-remote-1",
            streamUrl = "https://example.invalid/stream.m4a",
            source = "YouTube"
        )
        val liveRadioTrack = sampleTrack(
            id = "live-radio:station-1",
            streamUrl = "https://radio.example.invalid/live",
            source = "Live Radio"
        )

        val downloadedIds = setOf("yt-downloaded")
        assertTrue(isLocalModePlayableTrack(localDeviceTrack, downloadedIds))
        assertTrue(isLocalModePlayableTrack(fileUriTrack, downloadedIds))
        assertTrue(isLocalModePlayableTrack(offlineDownloadedTrack, downloadedIds))
        assertFalse(isLocalModePlayableTrack(remoteOnlyTrack, downloadedIds))
        assertFalse(isLocalModePlayableTrack(liveRadioTrack, downloadedIds))
    }

    @Test
    fun playlistFilteringKeepsLocalTracksAndEmptyPlaylistsWhileHidingRemoteOnlyPlaylists() {
        val localTrack = sampleTrack(
            id = "local:external:20",
            streamUrl = "content://media/external/audio/media/20",
            source = LOCAL_MEDIA_SOURCE
        )
        val remoteTrack = sampleTrack(
            id = "yt-only",
            streamUrl = "",
            source = "YouTube"
        )
        val mixed = Playlist(
            id = "pl-mixed",
            name = "Mixed",
            coverUrl = "",
            tracks = listOf(localTrack, remoteTrack),
            createdAt = 1L,
            updatedAt = 1L
        )
        val remoteOnly = Playlist(
            id = "pl-remote",
            name = "Remote",
            coverUrl = "",
            tracks = listOf(remoteTrack),
            createdAt = 1L,
            updatedAt = 1L
        )
        val newlyCreatedEmpty = Playlist(
            id = "pl-empty",
            name = "New Local",
            coverUrl = "",
            tracks = emptyList(),
            createdAt = 1L,
            updatedAt = 1L
        )

        val filteredMixed = filterLocalModePlaylist(mixed)
        assertNotNull(filteredMixed)
        assertEquals(listOf(localTrack), filteredMixed!!.tracks)
        assertNull(filterLocalModePlaylist(remoteOnly))
        assertNotNull(filterLocalModePlaylist(newlyCreatedEmpty))

        val visible = filterLocalModePlaylists(listOf(mixed, remoteOnly, newlyCreatedEmpty))
        assertEquals(listOf("pl-mixed", "pl-empty"), visible.map { it.id })
    }

    @Test
    fun playlistFilteringKeepsDownloadedAlbumSongsAndReanchorsAlbums() {
        val remoteTrack = sampleTrack(id = "yt-only", streamUrl = "", source = "YouTube")
        val downloadedSong = sampleTrack(id = "album-1", streamUrl = "", source = "YouTube")
        val missingSong = sampleTrack(id = "album-2", streamUrl = "", source = "YouTube")
        val album = PlaylistAlbumEntry(
            entryId = "entry",
            album = AlbumHit(title = "Album", artist = "Artist", year = "", thumbnailUrl = "", query = ""),
            tracks = listOf(downloadedSong, missingSong),
            trackOffset = 1,
            addedAt = 1L
        )
        val playlist = Playlist(
            id = "pl-album",
            name = "Albums",
            coverUrl = "",
            tracks = listOf(remoteTrack),
            createdAt = 1L,
            updatedAt = 1L,
            albums = listOf(album)
        )

        val filtered = filterLocalModePlaylist(playlist, downloadedTrackIds = setOf("album-1"))

        assertNotNull(filtered)
        assertTrue(filtered!!.tracks.isEmpty())
        assertEquals(listOf(album.copy(tracks = listOf(downloadedSong), trackOffset = 0)), filtered.albums)
        assertNull(filterLocalModePlaylist(playlist))
    }

    @Test
    fun settingsCategoryFilterHidesOnlineCategoriesAndKeepsLocalOnes() {
        assertTrue(isLocalModeSettingsCategoryAllowed("skins"))
        assertTrue(isLocalModeSettingsCategoryAllowed("design"))
        assertTrue(isLocalModeSettingsCategoryAllowed("player"))
        assertTrue(isLocalModeSettingsCategoryAllowed("audio"))
        assertTrue(isLocalModeSettingsCategoryAllowed("backup"))
        assertTrue(isLocalModeSettingsCategoryAllowed("system"))
        assertTrue(isLocalModeSettingsCategoryAllowed("app"))

        assertFalse(isLocalModeSettingsCategoryAllowed("home"))
        assertFalse(isLocalModeSettingsCategoryAllowed("content"))
        assertFalse(isLocalModeSettingsCategoryAllowed("downloads"))
        assertFalse(isLocalModeSettingsCategoryAllowed("youtube_music"))
        assertFalse(isLocalModeSettingsCategoryAllowed("integrations"))
        assertFalse(isLocalModeSettingsCategoryAllowed("network"))
    }

    private fun sampleTrack(
        id: String,
        streamUrl: String,
        source: String
    ): Track = Track(
        id = id,
        title = "Title",
        artist = "Artist",
        album = "Album",
        durationMs = 180_000L,
        streamUrl = streamUrl,
        videoUrl = "",
        thumbnailUrl = "",
        largeThumbnailUrl = "",
        source = source,
        moodTags = emptySet(),
        energy = 0,
        vocal = 0,
        replayScore = 0,
        cacheScore = 0,
        accentStart = 0,
        accentEnd = 0
    )
}
