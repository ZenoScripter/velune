package com.velune.app.data.playlistimport

import com.velune.app.domain.VeluneLanguageCatalog
import com.velune.app.nexus.playlistimport.CandidateKind
import com.velune.app.nexus.playlistimport.ImportEntry
import com.velune.app.nexus.playlistimport.ImportedPlaylistDescriptor
import com.velune.app.nexus.playlistimport.ImportedTrackIdentity
import com.velune.app.nexus.playlistimport.IncompleteReason
import com.velune.app.nexus.playlistimport.MatchCandidate
import com.velune.app.nexus.playlistimport.PlaylistImportCompleteness
import com.velune.app.nexus.playlistimport.PlaylistImportHealer
import com.velune.app.nexus.playlistimport.PlaylistImportReview
import com.velune.app.nexus.playlistimport.PlaylistImportSource
import com.velune.app.nexus.playlistimport.PlaylistMatchEngine
import com.velune.app.nexus.playlistimport.ResolutionPreference
import com.velune.app.ui.i18n.playlistImportHubKeys
import com.velune.app.ui.i18n.playlistImportHubLocalizationCodes
import com.velune.app.ui.i18n.playlistImportHubLocalizationEntries
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaylistImportSessionCodecTest {
    private fun session(): PlaylistImportSession {
        val identity = ImportedTrackIdentity(0, "Blinding Lights", listOf("The Weeknd"), durationMs = 200_000L, isrc = "USUG11904206", explicit = null)
        val candidate = MatchCandidate("abcdefghijk", "Blinding Lights", listOf("The Weeknd"), durationMs = 200_500L, kind = CandidateKind.SONG)
        val resolved = PlaylistImportReview.applyOutcome(ImportEntry(identity), PlaylistMatchEngine.select(identity, listOf(candidate)))
        val pending = ImportEntry(identity.copy(position = 1, title = "Ünïcødé ☕", artists = listOf("Ñandú")))
        return PlaylistImportSession(
            id = "0f8fad5b-d9cb-469f-a165-70867728950e",
            createdAt = 1L,
            updatedAt = 2L,
            inputHash = playlistImportInputHash("https://open.spotify.com/playlist/x"),
            inputLabel = "open.spotify.com/playlist/x",
            descriptor = ImportedPlaylistDescriptor(PlaylistImportSource.SPOTIFY, "x", "Hits", "Spotify", "", "https://i/a", 171),
            completeness = PlaylistImportCompleteness.Incomplete(100, 171, IncompleteReason.PROVIDER_PAGE_LIMIT),
            phase = PlaylistImportPhase.MATCHING,
            preference = ResolutionPreference.PREFER_LOCAL,
            playlistName = "Hits",
            entries = PlaylistImportHealer.heal(listOf(resolved, pending)).entries,
            tracks = emptyMap(),
            committedPlaylistId = "committed-id",
            targetPlaylistId = "target-id",
            targetPlaylistName = "Weekly",
            importDuplicates = true,
            committedEntries = mapOf(0 to setOf("abcdefghijk", "bcdefghijkl"))
        )
    }

    @Test
    fun sessionRoundTripsWithoutLoss() {
        val original = session()
        val decoded = PlaylistImportSessionCodec.decode(org.json.JSONObject(PlaylistImportSessionCodec.encode(original).toString()))
        assertEquals(original, decoded)
    }

    @Test
    fun inputHashIsStableAndTrimmed() {
        assertEquals(playlistImportInputHash("abc"), playlistImportInputHash("  abc \n"))
        assertNotEquals(playlistImportInputHash("abc"), playlistImportInputHash("abd"))
    }

    @Test
    fun importHubCoversEveryCatalogLanguage() {
        val codes = VeluneLanguageCatalog.selectableLanguages.map { it.code }.toSet()
        assertEquals(codes, playlistImportHubLocalizationCodes())
        val english = playlistImportHubLocalizationEntries("en")
        codes.forEach { code ->
            val entries = playlistImportHubLocalizationEntries(code)
            assertEquals(playlistImportHubKeys.toSet(), entries.keys)
            entries.forEach { (key, value) -> assertTrue("$code/$key is blank", value.isNotBlank()) }
            if (code != "en") assertNotEquals("$code falls back to English", english, entries)
            listOf("detected" to "{source}", "importAction" to "{count}", "readyAttention" to "{attention}").forEach { (key, placeholder) ->
                assertTrue("$code/$key lacks $placeholder", entries.getValue(key).contains(placeholder))
            }
        }
    }
}
