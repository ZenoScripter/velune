package com.velune.app.ui.i18n

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VeluneVaultStringsTest {
    @Test
    fun everySupportedLanguageHasItsOwnVaultCopy() {
        val supportedCodes = VeluneStrings.all().map { it.code }.toSet()
        assertEquals(supportedCodes, vaultLocalizationCodes())
        val english = vaultLocalizationEntries("en")
        supportedCodes.forEach { code ->
            val entries = vaultLocalizationEntries(code)
            assertEquals("Incomplete bundle for $code", vaultKeys, entries.keys)
            assertTrue(entries.values.all { it.isNotBlank() })
            assertTrue("Missing count placeholder for $code", entries.getValue("vaultBackupCopies").contains("%d"))
            if (code != "en") {
                assertNotEquals("English fallback for $code", english["vaultSubtitle"], entries["vaultSubtitle"])
                assertNotEquals("English fallback for $code", english["vaultBackupNowSubtitle"], entries["vaultBackupNowSubtitle"])
            }
        }
    }

    @Test
    fun stringsAreExposedThroughVeluneStrings() {
        val russian = VeluneStrings.forCode("ru")
        assertEquals("Защищает плейлисты, избранное, историю и настройки", russian.vaultSubtitle)
        assertEquals("Копий: 5", russian.backupRetentionLabel(5))
        assertEquals("Каждый месяц", russian.backupFrequencyLabel("Monthly"))
        assertEquals("Backup ora", VeluneStrings.forCode("it").backupNow)
        assertEquals("3 copies", VeluneStrings.forCode("en").backupRetentionLabel(3))
    }
}
