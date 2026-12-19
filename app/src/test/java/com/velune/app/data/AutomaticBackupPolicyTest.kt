package com.velune.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AutomaticBackupPolicyTest {
    @Test
    fun retentionKeepsNewestMatchingArchivesOnly() {
        val result = automaticBackupFilesToDelete(
            listOf(
                "velune-auto-backup-100.velune",
                "notes.txt",
                "velune-auto-backup-300.velune",
                "velune-auto-backup-200.zip",
                "other-archive-500.velune"
            ),
            retentionCount = 2
        )

        assertEquals(listOf("velune-auto-backup-100.velune"), result)
    }

    @Test
    fun retentionAcceptsThreeFiveTen() {
        val files = (1L..12L).map { "velune-auto-backup-${1700000000000L + it}.velune" }
        assertEquals(3, files.size - automaticBackupFilesToDelete(files, 3).size)
        assertEquals(5, files.size - automaticBackupFilesToDelete(files, 5).size)
        assertEquals(10, files.size - automaticBackupFilesToDelete(files, 10).size)
    }

    @Test
    fun automaticBackupNameMatchesVeluneNormalizedAndLegacyZip() {
        assertTrue(isAutomaticBackupName("velune-auto-backup-1700000000000.velune"))
        assertTrue(isAutomaticBackupName("velune-auto-backup-1700000000000.velune.zip"))
        assertTrue(isAutomaticBackupName("velune-auto-backup-1700000000000.zip"))
        assertFalse(isAutomaticBackupName("velune-auto-backup-.velune"))
        assertFalse(isAutomaticBackupName("velune-auto-backup-abc.velune"))
        assertFalse(isAutomaticBackupName("velune-auto-backup-1700000000000.txt"))
        assertFalse(isAutomaticBackupName("Velune_2026-08-30_1255.velune"))
        assertFalse(isAutomaticBackupName("../velune-auto-backup-1.velune"))
    }

    @Test
    fun retentionCoversProviderNormalizedNames() {
        val files = listOf(
            "velune-auto-backup-1700000000010.velune.zip",
            "velune-auto-backup-1700000000020.velune",
            "velune-auto-backup-1700000000030.zip",
            "notes.txt",
            "Velune_2026-08-30_1255.velune"
        )
        val deleted = automaticBackupFilesToDelete(files, retentionCount = 2)
        assertEquals(listOf("velune-auto-backup-1700000000010.velune.zip"), deleted)
    }

    @Test
    fun vaultEntriesRejectTraversalAndUnknownNames() {
        assertTrue(vaultEntryAllowed("manifest.json"))
        assertTrue(vaultEntryAllowed("data/settings.json"))
        assertTrue(vaultEntryAllowed("data/favorites.json"))
        assertTrue(vaultEntryAllowed("data/followed_artists.json"))
        assertTrue(vaultEntryAllowed("data/playlists.json"))
        assertTrue(vaultEntryAllowed("data/history.json"))
        assertTrue(vaultEntryAllowed("data/downloads.json"))
        assertTrue(vaultEntryAllowed("data/queue.json"))
        assertTrue(vaultEntryAllowed("data/library_organization.json"))
        assertTrue(vaultEntryAllowed("payload.json"))
        assertFalse(vaultEntryAllowed("../manifest.json"))
        assertFalse(vaultEntryAllowed("/etc/passwd"))
        assertFalse(vaultEntryAllowed("data/../../secret.json"))
        assertFalse(vaultEntryAllowed("..\\manifest.json"))
        assertFalse(vaultEntryAllowed("data/evil.json"))
        assertFalse(vaultEntryAllowed(""))
    }

    @Test
    fun everyWrittenVaultSectionIsAcceptedOnRead() {
        val written = setOf(
            VeluneBackupManager.MANIFEST_ENTRY,
            VeluneBackupManager.SETTINGS_ENTRY,
            VeluneBackupManager.FAVORITES_ENTRY,
            VeluneBackupManager.FOLLOWED_ARTISTS_ENTRY,
            VeluneBackupManager.PLAYLISTS_ENTRY,
            VeluneBackupManager.ORGANIZATION_ENTRY,
            VeluneBackupManager.HISTORY_ENTRY,
            VeluneBackupManager.DOWNLOADS_ENTRY,
            VeluneBackupManager.QUEUE_ENTRY
        )
        written.forEach { entry ->
            assertTrue("$entry is written but rejected on read", vaultEntryAllowed(entry))
        }
        assertTrue(written.size <= VeluneBackupManager.MAX_ZIP_ENTRIES)
    }

    @Test
    fun optionalVaultSectionsAreNotRequiredForRestore() {
        val legacyEntries = REQUIRED_VAULT_ENTRIES + VeluneBackupManager.MANIFEST_ENTRY
        assertTrue(vaultStructureCompatible(legacyEntries))
        assertFalse(VeluneBackupManager.ORGANIZATION_ENTRY in REQUIRED_VAULT_ENTRIES)
        assertFalse(VeluneBackupManager.DOWNLOADS_ENTRY in REQUIRED_VAULT_ENTRIES)
    }

    @Test
    fun vaultFileNameUsesVelunePrefixAndExtension() {
        val name = veluneVaultFileName(0L)
        assertTrue(name.startsWith("Velune_"))
        assertTrue(name.endsWith(".velune"))
        assertFalse(name.contains(" "))
    }

    @Test
    fun missingRequiredVaultSectionIsRejected() {
        val complete = setOf(
            "manifest.json",
            "data/settings.json",
            "data/favorites.json",
            "data/followed_artists.json",
            "data/playlists.json",
            "data/history.json",
            "data/queue.json"
        )
        assertEquals(emptySet<String>(), missingRequiredVaultSections(complete))
        assertEquals(setOf("data/playlists.json"), missingRequiredVaultSections(complete - "data/playlists.json"))
        assertEquals(
            setOf("data/favorites.json", "data/queue.json"),
            missingRequiredVaultSections(complete - "data/favorites.json" - "data/queue.json")
        )
    }

    @Test
    fun previewStructuralCompatibilityMatchesRequiredSections() {
        val complete = setOf(
            "data/settings.json",
            "data/favorites.json",
            "data/followed_artists.json",
            "data/playlists.json",
            "data/history.json",
            "data/queue.json"
        )
        assertTrue(vaultStructureCompatible(complete))
        assertFalse(vaultStructureCompatible(complete - "data/playlists.json"))
        assertFalse(vaultStructureCompatible(complete - "data/favorites.json" - "data/queue.json"))
    }
}
