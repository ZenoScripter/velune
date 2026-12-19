package com.velune.app.ui.i18n

import com.velune.app.domain.VeluneLanguageCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SkinDescriptionLocalizationTest {
    private val skinBodies: List<Pair<String, (String) -> String>> = listOf(
        "Default" to { code -> VeluneSkinStrings.forCode(code).defaultBody },
        "Nocturne" to { code -> VeluneSkinStrings.forCode(code).nocturneBody },
        "Prism" to { code -> VelunePrismStrings.forCode(code).body },
        "Torque" to { code -> VelunePrismStrings.forCode(code).torqueBody },
        "Ivory" to { code -> VelunePrismStrings.forCode(code).ivoryBody },
        "Spotify" to { code -> VelunePrismStrings.forCode(code).spotifyBody },
        "Apple" to { code -> VelunePrismStrings.forCode(code).appleMusicBody },
        "YouTube Music" to { code -> VelunePrismStrings.forCode(code).youTubeMusicBody },
        "Qobuz" to { code -> VeluneQobuzSkinStrings.forCode(code).skinBody },
        "Atelier" to { code -> VeluneAtelierStrings.forCode(code).skinBody },
        "Glacier" to { code -> VeluneMonoStrings.forCode(code).skinBody }
    )

    @Test
    fun everySkinDescriptionIsTranslatedForEverySelectableLanguage() {
        val missing = VeluneLanguageCatalog.selectableLanguages.map { it.code }.filter { it != "en" }.flatMap { code ->
            skinBodies.filter { (_, body) -> body(code) == body("en") }.map { (skin, _) -> "$skin/$code" }
        }
        assertTrue("Untranslated skin descriptions: $missing", missing.isEmpty())
    }

    @Test
    fun traditionalChineseDoesNotFallBackToSimplified() {
        val sameAsSimplified = skinBodies.filter { it.first in setOf("Qobuz", "Atelier", "Glacier") }
            .filter { (_, body) -> body("zh-Hant") == body("zh") }.map { it.first }
        assertTrue("zh-Hant falls back to zh: $sameAsSimplified", sameAsSimplified.isEmpty())
        val traditional = VeluneQobuzSkinStrings.forCode("zh-Hant")
        val simplified = VeluneQobuzSkinStrings.forCode("zh")
        assertNotEquals(simplified.discover, traditional.discover)
        assertNotEquals(simplified.queueTitle, traditional.queueTitle)
    }

    @Test
    fun atelierKeepsItsItalianCopyAndLocalizesRussianDescription() {
        assertTrue(VeluneAtelierStrings.forCode("it").shelf.isNotBlank())
        assertTrue(VeluneAtelierStrings.forCode("ru").skinBody.startsWith("Тёмная комната"))
        assertTrue(VeluneMonoStrings.forCode("ru").skinBody.startsWith("Тёмный минимализм"))
    }
}
