package com.velune.app.ui.i18n

import com.velune.app.domain.ChartsCatalog
import com.velune.app.domain.VeluneContentLocales
import com.velune.app.domain.VeluneLanguageCatalog
import com.velune.app.domain.VeluneMusicRegion
import com.velune.app.domain.MoodEngine
import java.io.File
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BrazilianPortugueseLocalizationTest {
    private val placeholderPattern = Regex("""\{\w+\}|%(\d+\$)?[,.\d]*[sdf]""")
    private val europeanTerms = Regex(
        """(?iu)(?<![\p{L}-])(ecrã|ecrãs|ficheiro|ficheiros|definições|transferir|transferências?|telemóvel|gerir|guardar|guardad[oa]s?|eliminar|utilizador|palavra-passe|a reproduzir|a carregar|a transferir|teu|tua|teus|tuas|leitor|partilhar|controlos?)(?![\p{L}-])"""
    )

    @After
    fun resetRegion() {
        VeluneMusicRegion.apply(VeluneMusicRegion.AUTO)
    }

    @Test
    fun tagVariantsResolveToTheRightPortuguese() {
        listOf("pt-BR", "pt_BR", "pt-rBR", "PT-br", "pt_br").forEach { tag ->
            assertEquals(tag, "pt-BR", VeluneLanguageCatalog.normalize(tag))
        }
        listOf("pt", "pt-PT", "pt_PT", "pt-rPT", "pt-AO").forEach { tag ->
            assertEquals(tag, "pt", VeluneLanguageCatalog.normalize(tag))
        }
        assertEquals("pt", VeluneLanguageCatalog.translationCode("pt-BR"))
        assertEquals("zh-Hant", VeluneLanguageCatalog.normalize("zh-Hant"))
        assertEquals("id", VeluneLanguageCatalog.normalize("in"))
    }

    @Test
    fun catalogListsBothPortugueseVariantsWithFlags() {
        val options = VeluneLanguageCatalog.selectableLanguages.filter { it.code.startsWith("pt") }
        assertEquals(listOf("pt", "pt-BR"), options.map { it.code })
        assertEquals("🇵🇹 Português (Portugal)", VeluneLanguageCatalog.displayName("pt"))
        assertEquals("🇧🇷 Português (Brasil)", VeluneLanguageCatalog.displayName("pt-BR"))
        assertFalse(VeluneLanguageCatalog.languages.any { it.code == "pt-BR" })
        assertFalse(VeluneLanguageCatalog.isRtl("pt-BR"))
    }

    @Test
    fun brazilAndPortugalResolveDifferentContent() {
        val brazil = VeluneContentLocales.forLanguage("pt-BR")
        val portugal = VeluneContentLocales.forLanguage("pt")

        assertEquals("pt-BR", brazil.hl)
        assertEquals("BR", brazil.gl)
        assertEquals("br", brazil.chartRegionId)
        assertEquals("pt-PT", portugal.hl)
        assertEquals("PT", portugal.gl)
        assertEquals("br", ChartsCatalog.defaultRegionForLanguage("pt-BR").id)
        assertEquals("pt", ChartsCatalog.defaultRegionForLanguage("pt").id)
        assertTrue(brazil.homeQueries.all { !it.contains("Portugal") })
        assertTrue(VeluneContentLocales.artistSuggestions("pt-BR").contains("Anitta"))
        assertFalse(VeluneContentLocales.artistSuggestions("pt").contains("Anitta"))
        assertNotEquals(VeluneContentLocales.quickSearches("pt"), VeluneContentLocales.quickSearches("pt-BR"))
        assertEquals("Brasil", MoodEngine().moodsForLanguage("pt-BR").first { it.id == "italia" }.title)
        assertEquals("Portugal", MoodEngine().moodsForLanguage("pt").first { it.id == "italia" }.title)
    }

    @Test
    fun musicRegionIsIndependentFromUiLanguage() {
        val italian = VeluneContentLocales.catalogLocale("it")
        val italianInBrazil = VeluneContentLocales.withMusicRegion(italian, "br")
        assertEquals("it", italianInBrazil.languageCode)
        assertEquals("it", italianInBrazil.hl)
        assertEquals("BR", italianInBrazil.gl)
        assertEquals("pt-BR", italianInBrazil.contentLanguageCode)
        assertEquals(italian.quickSectionTitle, italianInBrazil.quickSectionTitle)
        assertEquals(VeluneContentLocales.catalogLocale("pt-BR").homeQueries, italianInBrazil.homeQueries)

        val english = VeluneContentLocales.withMusicRegion(VeluneContentLocales.catalogLocale("en"), "br")
        assertEquals("en", english.hl)
        assertEquals("BR", english.gl)

        assertEquals(
            VeluneContentLocales.catalogLocale("pt-BR"),
            VeluneContentLocales.withMusicRegion(VeluneContentLocales.catalogLocale("pt-BR"), "br")
        )
        assertEquals(
            VeluneContentLocales.catalogLocale("pt"),
            VeluneContentLocales.withMusicRegion(VeluneContentLocales.catalogLocale("pt"), "pt")
        )
        assertEquals("GB", VeluneContentLocales.withMusicRegion(italian, "gb").gl)
        assertEquals("en", VeluneContentLocales.withMusicRegion(italian, "gb").contentLanguageCode)
        assertEquals("es", VeluneContentLocales.withMusicRegion(italian, "mx").contentLanguageCode)
    }

    @Test
    fun localWaveFollowsTheSelectedMusicRegion() {
        val italianStrings = VeluneStrings.forCode("it")
        fun localWave() = com.velune.app.domain.ExploreCatalog.getZones(italianStrings)
            .first { it.id == com.velune.app.domain.ExploreCatalog.LOCAL_WAVE_ZONE_ID }
        VeluneMusicRegion.apply("br")
        assertEquals("Brasil Wave", localWave().label)
        assertEquals(VeluneContentLocales.catalogLocale("pt-BR").homeQueries.first(), localWave().query)
        VeluneMusicRegion.apply(VeluneMusicRegion.AUTO)
        assertEquals(italianStrings.localWaveName, localWave().label)
    }

    @Test
    fun selectedRegionDrivesContentAndCacheScope() {
        assertEquals("it", VeluneMusicRegion.cacheScope("it"))
        VeluneMusicRegion.apply("br")

        assertEquals("BR", VeluneContentLocales.forLanguage("it").gl)
        assertEquals("it", VeluneContentLocales.forLanguage("it").hl)
        assertEquals("br", ChartsCatalog.defaultRegionForLanguage("it").id)
        assertTrue(VeluneContentLocales.quickSearches("it").contains("Anitta"))
        assertTrue(VeluneContentLocales.artistSuggestions("en").contains("Anitta"))
        assertEquals("it_br", VeluneMusicRegion.cacheScope("it"))
        assertEquals("pt-BR", VeluneMusicRegion.cacheScope("pt-BR"))
        assertEquals("br", ChartsCatalog.startupRegion("", "IT", "it").id)
        assertEquals("Brasil", MoodEngine().moodsForLanguage("it").first { it.id == "italia" }.title)
        assertEquals("Esplora artisti", VeluneContentLocales.artistSuggestionsTitle("it"))

        VeluneMusicRegion.apply("not-a-region")
        assertEquals(VeluneMusicRegion.AUTO, VeluneMusicRegion.selectedId)
    }

    @Test
    fun chartRegionFollowsLanguageOnlyWhileItWasTheLanguageDefault() {
        assertEquals("br", ChartsCatalog.regionAfterLanguageChange("", "pt", "pt", "pt-BR").id)
        assertEquals("it", ChartsCatalog.regionAfterLanguageChange("", "it", "pt", "pt-BR").id)
        assertEquals("pt", ChartsCatalog.regionAfterLanguageChange("pt", "pt", "pt", "pt-BR").id)
    }

    @Test
    fun brazilianBundleKeepsEveryKeyAndPlaceholder() {
        val portugal = VeluneStrings.forCode("pt")
        val brazil = VeluneStrings.forCode("pt-BR")
        assertEquals("pt-BR", brazil.code)
        assertEquals("pt", portugal.code)
        assertEquals(portugal.entryKeys, brazil.entryKeys)
        portugal.entryKeys.forEach { key ->
            assertEquals(
                key,
                placeholderPattern.findAll(portugal.value(key)).map { it.value }.toList().sorted(),
                placeholderPattern.findAll(brazil.value(key)).map { it.value }.toList().sorted()
            )
        }
    }

    @Test
    fun brazilianBundleNeverFallsToEnglishWhereTheBaseIsTranslated() {
        val english = VeluneStrings.forCode("en")
        val portugal = VeluneStrings.forCode("pt")
        val brazil = VeluneStrings.forCode("pt-BR")
        val intentionalLoanwords = setOf("Timer", "Download", "Downloads", "Player", "Backup", "Backups", "Login", "Tags")
        portugal.entryKeys
            .filter { portugal.value(it) != english.value(it) && brazil.value(it) !in intentionalLoanwords }
            .forEach { key -> assertNotEquals(key, english.value(key), brazil.value(key)) }
    }

    @Test
    fun importMessagesNeverRewriteThePlaylistName() {
        val name = "O ecrã a tocar"
        assertTrue(playlistImportSuccessMessage("pt-BR", 3, name).endsWith(name))
        assertTrue(playlistImportSuccessMessage("pt-BR", 2, 3, name).endsWith(name))
    }

    @Test
    fun remainingCopyUsesBrazilianAddressForms() {
        assertEquals(
            "Nocturne 78 controla o aspecto. Mude para Velune Default para personalizá-lo. As escolhas anteriores ficam salvas.",
            VeluneSkinStrings.managedForCode("pt-BR")
        )
        assertTrue(VeluneSkinStrings.managedForCode("pt-BR", "Prism").contains("Prism"))
        assertEquals("Descobertas para você", VeluneBrazilianPortuguese.adapt("Descobertas para si"))
    }

    @Test
    fun brazilianBundleOverridesRegionalTerms() {
        val brazil = VeluneStrings.forCode("pt-BR")
        val leftovers = brazil.entryKeys.mapNotNull { key ->
            europeanTerms.find(brazil.value(key))?.let { "$key: ${brazil.value(key)}" }
        }
        assertEquals(emptyList<String>(), leftovers)
        assertEquals("Configurações", brazil.settings)
        assertEquals("Baixar", brazil.download)
        assertEquals("Salvar", brazil.save)
        assertEquals("Excluir", brazil.delete)
        assertEquals("Eletrônica", brazil.exploreElectronic)
        assertEquals("Eletrónica", VeluneStrings.forCode("pt").exploreElectronic)
        assertEquals("Minha trilha sonora", brazil.value("homeSoundtrackTitle"))
        assertEquals("A minha banda sonora", VeluneStrings.forCode("pt").value("homeSoundtrackTitle"))
        assertEquals("Manter a tela ligada", brazil.keepScreenOn)
        assertEquals("Impede que a tela se desligue automaticamente durante a reprodução de música.", brazil.keepScreenOnSubtitle)
        assertEquals("Salvo para ouvir offline", brazil.offlineSavedForListening)
        assertEquals("Espaço de armazenamento insuficiente. Libere espaço e tente novamente.", brazil.offlineStorageFull)
    }

    @Test
    fun typedCatalogsResolveBrazilianTextWithoutEnglishOrCrashes() {
        assertEquals("Remover esta música dos seus downloads?", VeluneDownloadRemovalStrings.prompt("pt-BR"))
        assertEquals("Compartilhar", VeluneYouTubeMusicSkinStrings.forCode("pt-BR").share)
        assertNotEquals(VeluneSkinStrings.forCode("en").defaultBody, VeluneSkinStrings.forCode("pt-BR").defaultBody)
        assertFalse(europeanTerms.containsMatchIn(VeluneSkinStrings.forCode("pt-BR").defaultBody))
        assertFalse(europeanTerms.containsMatchIn(deviceIntegrationCopy("pt-BR").toString()))
        assertFalse(europeanTerms.containsMatchIn(VeluneOnboardingYoutubeMusicStrings.forCode("pt-BR").toString()))
        assertFalse(europeanTerms.containsMatchIn(VeluneQobuzSkinStrings.forCode("pt-BR").toString()))
        assertNotEquals(discoveryCopy("en").swipeHint, discoveryCopy("pt-BR").swipeHint)
        assertNotEquals(radioLibraryCopy("en").toString(), "")
        assertEquals("pt-BR", VelunePersonalCollectionCatalog.forCode("pt-BR").code)
        assertNotEquals(VeluneLiveRadioCatalog.forCode("en").exploreSubtitle, VeluneLiveRadioCatalog.forCode("pt-BR").exploreSubtitle)
        assertNotEquals(musicRegionCopy("en").title, musicRegionCopy("pt-BR").title)
        assertEquals("Região musical", musicRegionCopy("pt-BR").title)
    }

    @Test
    fun portugalStringsStayEuropean() {
        val portugal = VeluneStrings.forCode("pt")
        assertEquals("Definições", portugal.settings)
        assertEquals("Transferir", portugal.download)
        assertEquals("Guardar", portugal.save)
    }

    @Test
    fun catalogLookupsAlwaysGoThroughTheTranslationKey() {
        val forbidden = listOf(
            Regex("""\w+\[code] \?: \w+\.getValue\("en"\)"""),
            Regex("""when \(code\)"""),
            Regex("""\[VeluneLanguageCatalog\.normalize\(code\)]"""),
            Regex("""getValue\(VeluneLanguageCatalog\.normalize\(code\)\)""")
        )
        val violations = File("src/main/java/com/velune/app/ui/i18n").listFiles().orEmpty()
            .filter { it.extension == "kt" }
            .flatMap { file ->
                file.readLines().mapIndexedNotNull { index, line ->
                    if (forbidden.any { it.containsMatchIn(line) }) "${file.name}:${index + 1}: ${line.trim()}" else null
                }
            }
        assertEquals(emptyList<String>(), violations)
    }

    @Test
    fun imperativeFormsOnlyApplyAtSentenceStart() {
        assertEquals("Adicione músicas", VeluneBrazilianPortuguese.adaptDynamic("Adiciona músicas"))
        assertEquals("Pronto. Abra a fila", VeluneBrazilianPortuguese.adaptDynamic("Pronto. Abra a fila"))
        assertEquals("Pronto. Abra a fila", VeluneBrazilianPortuguese.adaptDynamic("Pronto. Abre a fila"))
        assertEquals("Linha\nToque aqui", VeluneBrazilianPortuguese.adaptDynamic("Linha\nToca aqui"))
        assertEquals("O modo Adiciona faixas", VeluneBrazilianPortuguese.adaptDynamic("O modo Adiciona faixas"))
        assertEquals("Cada lista Usa o Velune", VeluneBrazilianPortuguese.adaptDynamic("Cada lista Usa o Velune"))
        assertEquals("Versão 2.5 Ativa", VeluneBrazilianPortuguese.adaptDynamic("Versão 2.5 Ativa"))
        val brazil = VeluneStrings.forCode("pt-BR")
        assertTrue(brazil.value("restoreBackupSubtitle").startsWith("Verifica "))
        assertTrue(brazil.value("automaticTranslationSubtitle").startsWith("Usa "))
        assertTrue(brazil.value("playerGestureHorizontalSwipeSubtitle").startsWith("Muda "))
        assertFalse(brazil.value("downloadTrackHint").contains("para ouvindo"))
    }

    @Test
    fun brazilianAdaptationOfTheWholeBundleIsCheap() {
        val portugal = VeluneStrings.forCode("pt")
        val values = portugal.entryKeys.map(portugal::value)
        val coldStarted = System.nanoTime()
        values.forEach(VeluneBrazilianPortuguese::adaptDynamic)
        val coldMs = (System.nanoTime() - coldStarted) / 1_000_000
        val started = System.nanoTime()
        values.forEach(VeluneBrazilianPortuguese::adaptDynamic)
        val elapsedMs = (System.nanoTime() - started) / 1_000_000
        println("pt-BR bundle adaptation: ${values.size} strings, first pass ${coldMs}ms, warm ${elapsedMs}ms")
        assertTrue("pt-BR first adaptation took ${coldMs}ms", coldMs < 500)
        assertTrue("pt-BR adaptation took ${elapsedMs}ms", elapsedMs < 250)
    }

    @Test
    fun backupWithoutMusicRegionKeepsTheCurrentRegion() {
        VeluneMusicRegion.apply("br")
        assertEquals("br", com.velune.app.data.backupMusicRegionId(org.json.JSONObject()))
        assertEquals("", com.velune.app.data.backupMusicRegionId(org.json.JSONObject().put("musicRegionId", "")))
        assertEquals("pt", com.velune.app.data.backupMusicRegionId(org.json.JSONObject().put("musicRegionId", "pt")))
        assertEquals("", com.velune.app.data.backupMusicRegionId(org.json.JSONObject().put("musicRegionId", "zz")))
    }

    @Test
    fun homeSnapshotScopeIsFixedByTheRegionCapturedAtScheduling() {
        VeluneMusicRegion.apply("br")
        assertEquals("it", VeluneMusicRegion.cacheScope("it", ""))
        assertEquals("it_br", VeluneMusicRegion.cacheScope("it", "br"))
        val source = File("src/main/java/com/velune/app/viewmodel/HomeFeedController.kt").readText()
        val persist = source.substringAfter("fun persistHomeSnapshot()").substringBefore("@Synchronized")
        assertTrue(persist.contains("val musicRegionId = VeluneMusicRegion.selectedId"))
        assertTrue(persist.contains("VeluneMusicRegion.selectedId != musicRegionId) return"))
        assertTrue(persist.contains("musicRegionId = musicRegionId"))
    }

    @Test
    fun restoreRefreshesTheVisibleMusicRegion() {
        val source = File("src/main/java/com/velune/app/viewmodel/VeluneViewModel.kt").readText()
        val restore = source.substringAfter("private suspend fun refreshAfterRestore()").substringBefore("applyLanguageContent(snapshot.languageCode")
        assertTrue(restore.contains("_musicRegionId.value = snapshot.musicRegionId"))
        assertTrue(restore.contains("NewPipeRuntime.onConfigurationChanged()"))
    }
}
