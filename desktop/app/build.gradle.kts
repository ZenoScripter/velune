import java.util.Properties
import org.gradle.language.jvm.tasks.ProcessResources
import org.gradle.api.tasks.Sync
import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.compose.desktop.application.tasks.AbstractJPackageTask

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose)
}

val versionFile = rootProject.file("../gradle.properties")
val veluneDesktopVersion = Properties().apply {
    versionFile.inputStream().use(::load)
}.getProperty("veluneVersionName")?.trim()
    ?: error("veluneVersionName non trovato in gradle.properties")

require(veluneDesktopVersion.matches(Regex("^[0-9]+\\.[0-9]+\\.[0-9]+([-.+][0-9A-Za-z.-]+)?$"))) {
    "Versione Velune Desktop non valida: $veluneDesktopVersion"
}

val generatedVersionResources = layout.buildDirectory.dir("generated/resources/desktopVersion")
val generateDesktopVersionResource = tasks.register("generateDesktopVersionResource") {
    inputs.property("veluneDesktopVersion", veluneDesktopVersion)
    outputs.dir(generatedVersionResources)
    doLast {
        val output = generatedVersionResources.get().file("velune-desktop-version.properties").asFile
        output.parentFile.mkdirs()
        output.writeText("veluneDesktopVersion=$veluneDesktopVersion\n")
    }
}

apply(from = rootProject.file("../gradle/velune-l10n.gradle.kts"))

@Suppress("UNCHECKED_CAST")
val registerVeluneL10nCompile = extra["registerVeluneL10nCompile"] as (
    String,
    String,
    java.io.File,
    org.gradle.api.provider.Provider<org.gradle.api.file.Directory>
) -> org.gradle.api.tasks.TaskProvider<out org.gradle.api.Task>

val generatedAppL10nResources = layout.buildDirectory.dir("generated/resources/veluneL10nApp")
val compileAppL10n = registerVeluneL10nCompile(
    "compileAppL10n",
    "app",
    rootProject.file("../l10n/app"),
    generatedAppL10nResources
)

val generatedDesktopL10nResources = layout.buildDirectory.dir("generated/resources/veluneL10nDesktop")
val compileDesktopL10n = registerVeluneL10nCompile(
    "compileDesktopL10n",
    "desktop",
    rootProject.file("../l10n/desktop"),
    generatedDesktopL10nResources
)

tasks.named<ProcessResources>("processResources") {
    dependsOn(generateDesktopVersionResource, compileAppL10n, compileDesktopL10n)
    from(generatedVersionResources)
    from(generatedAppL10nResources)
    from(generatedDesktopL10nResources)
}

kotlin {
    sourceSets.named("main") {
        val sharedAndroidSources = objects.sourceDirectorySet(
            "sharedAndroidSources",
            "Android sources shared with Velune Desktop"
        ).apply {
            srcDir(rootProject.file("../app/src/main/java"))
            listOf("apple", "jiosaavn", "lastfm", "qobuz", "spotify", "tidal", "youtube").forEach {
                srcDir(rootProject.file("../providers/$it/android/src/main/java"))
            }
            include("com/velune/app/ui/i18n/**/*.kt")
            include("com/velune/app/data/playlistimport/PlaylistImportResolver.kt")
            include("com/velune/app/data/playlistimport/PlaylistImportSessionStore.kt")
            include("com/velune/app/data/playlistimport/PlaylistImportBatch.kt")
            include("com/velune/app/ui/playlistimport/SpotifyLibraryDialog.kt")
            include("com/velune/app/data/donation/DonationGoal.kt")
            include("com/velune/app/ui/support/DonationGoalVisuals.kt")
            include("com/velune/app/ui/update/VeluneReleaseContent.kt")
            include("com/velune/app/ui/theme/VeluneTypeRhythm.kt")
            include("com/velune/app/update/AppUpdateProgress.kt")
            include("com/velune/app/update/ReleaseHighlights.kt")
            include("com/velune/app/domain/VeluneAudio.kt")
            include("com/velune/app/domain/VeluneAppIcon.kt")
            include("com/velune/app/domain/SouthAsianMusic.kt")
            include("com/velune/app/ui/HomeSoundtrackPortraits.kt")
            include("com/velune/app/ui/CityLandmarks.kt")
            include("com/velune/app/ui/CityLandmarksWorld.kt")
            include("com/velune/app/ui/ChartVinyl.kt")
            include("com/velune/app/domain/ParametricEqualizer.kt")
            include("com/velune/app/domain/OrbitEqualizer.kt")
            include("com/velune/app/domain/PlaylistImportFailureKind.kt")
            include("com/velune/app/domain/DownloadQualityChoice.kt")
            include("com/velune/app/domain/NightListening.kt")
            include("com/velune/app/domain/SmartAudioProfiles.kt")
            include("com/velune/app/domain/SmartResume.kt")
            include("com/velune/app/domain/AdaptiveListening.kt")
            include("com/velune/app/domain/LyricsProviderPriority.kt")
            include("com/velune/app/domain/GoogleArtworkUrl.kt")
            include("com/velune/app/data/ArtworkResolution.kt")
            include("com/velune/app/data/ArtworkFetchStrategy.kt")
            include("com/velune/app/data/YoutubeAvatarFallbackInterceptor.kt")
            include("com/velune/app/data/editorial/EditorialPicks.kt")
            include("com/velune/app/feature/radio/RadioCategory.kt")
            include("com/velune/app/feature/radio/RadioFavoriteSort.kt")
            include("com/velune/app/domain/Models.kt")
            include("com/velune/app/domain/ArtistIdentity.kt")
            include("com/velune/app/domain/PlaybackManifest.kt")
            include("com/velune/app/domain/VideoQuality.kt")
            include("com/velune/app/domain/VeluneContentLocales.kt")
            include("com/velune/app/domain/VeluneMusicRegion.kt")
            include("com/velune/app/domain/SmartOffline.kt")
            include("com/velune/app/domain/PlaylistOrganization.kt")
            include("com/velune/app/domain/PlaylistAlbums.kt")
            include("com/velune/app/viewmodel/PlaybackTitleKey.kt")
            include("com/velune/app/feature/discovery/BubbleOrbit.kt")
            include("com/velune/app/feature/discovery/DiscoveryModels.kt")
            include("com/velune/app/feature/discovery/DiscoveryDeck.kt")
            include("com/velune/app/feature/discovery/DiscoveryEngine.kt")
            include("com/velune/app/feature/discovery/DiscoveryRanker.kt")
            include("com/velune/app/feature/discovery/DiscoveryFilmScores.kt")
            include("com/velune/app/feature/discovery/DiscoveryInteractionCodec.kt")
            include("com/velune/app/feature/discovery/MusicBrainzScout.kt")
            include("com/velune/app/data/lore/ArtistLoreRepository.kt")
            include("com/velune/app/data/ArtistBiographyRules.kt")
            include("com/velune/app/data/apple/AppleArtistPage.kt")
            include("com/velune/app/data/apple/AppleDeveloperTokenProvider.kt")
            include("com/velune/app/data/apple/AppleExploreCatalog.kt")
            include("com/velune/app/data/apple/AppleMatchScoring.kt")
            include("com/velune/app/data/apple/AppleMusicCatalogPage.kt")
            include("com/velune/app/data/apple/AppleMusicEditorialRepository.kt")
            include("com/velune/app/data/apple/AppleMusicHomeShelves.kt")
            include("com/velune/app/data/apple/AppleTitleMatcher.kt")
            include("com/velune/app/data/apple/AppleTrackMetadata.kt")
            include("com/velune/app/data/apple/AppleSongDetails.kt")
            include("com/velune/app/data/local/ArtistLoreEntity.kt")
            exclude("com/velune/app/ui/i18n/VelunePersonalizedSearchStrings.kt")
            exclude("com/velune/app/ui/i18n/VelunePersonalCollectionStrings.kt")
            exclude("com/velune/app/ui/i18n/VeluneSmartOfflineCount.kt")
            exclude("com/velune/app/ui/i18n/VeluneRadioLibraryStrings.kt")
            exclude("com/velune/app/ui/i18n/VeluneHomeCompositionStrings.kt")
            exclude("com/velune/app/ui/i18n/VeluneMoodStyleStrings.kt")
            exclude("com/velune/app/ui/i18n/VeluneFreshDiscoveryStrings.kt")
        }
        kotlin.source(sharedAndroidSources)
    }
}

val generatedComposeResources = layout.buildDirectory.dir("generated/composeResources/main")
val prepareComposeResources = tasks.register<Sync>("prepareComposeResources") {
    from(layout.projectDirectory.file("src/main/resources/icons/velune.png"))
    from(layout.projectDirectory.file("src/main/resources/icons/velune_mark.png"))
    from(layout.projectDirectory.dir("src/main/launcher-icons"))
    from(layout.projectDirectory.file("../../app/src/main/res/drawable/velune_logo.png"))
    from(layout.projectDirectory.file("../../app/src/main/res/drawable-nodpi/onboarding_velune_brand.webp"))
    into(generatedComposeResources.map { it.dir("drawable") })
}

dependencies {
    implementation(project(":core"))
    implementation(project(":player"))

    implementation(compose.desktop.currentOs)
    implementation(libs.compose.material3)
    implementation(libs.compose.foundation)
    implementation(libs.compose.ui)
    implementation(libs.compose.resources)

    implementation(libs.kotlinx.coroutines.swing)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.json)
    implementation(libs.okhttp)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.okio)
    implementation(libs.jna)
    implementation(libs.jna.platform)
    implementation(libs.dbus.core)
    runtimeOnly(libs.dbus.unixsocket)

    implementation(libs.slf4j.api)
    compileOnly(libs.room.common)

    runtimeOnly(libs.slf4j.simple)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.velune.app.desktop.app.generated.resources"
    customDirectory("main", prepareComposeResources.map { generatedComposeResources.get() })
}

tasks.withType<AbstractJPackageTask>().configureEach {
    if (name.endsWith("Rpm")) {
        freeArgs.addAll(
            "--linux-package-deps",
            "\"libvlc.so.5()(64bit), (vlc-plugins-base if vlc-libs), (vlc-plugins-extra if vlc-libs), " +
                "(vlc-plugin-ffmpeg if vlc-libs), (vlc-plugin-pulseaudio if vlc-libs)\"",
        )
    }
}

compose.desktop {
    application {
        mainClass = "com.velune.app.desktop.app.MainKt"

        buildTypes.release.proguard {
            isEnabled.set(false)
        }

        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Exe, TargetFormat.Deb, TargetFormat.Rpm)
            packageName = "Velune"
            packageVersion = veluneDesktopVersion.substringBefore('-').substringBefore('+')
            description = "Velune Desktop"
            copyright = "Copyright (c) LUC4N3X"
            vendor = "ZenoScripter"
            licenseFile.set(rootProject.file("packaging/windows/TERMS.txt"))
            includeAllModules = true
            appResourcesRootDir.set(project.layout.projectDirectory.dir("resources"))

            linux {
                iconFile.set(layout.projectDirectory.file("src/main/resources/icons/velune.png"))
                packageName = "velune"
                shortcut = true
                menuGroup = "AudioVideo"
                appCategory = "AudioVideo"
                debMaintainer = "ZenoScripter"
                rpmLicenseType = "GPL-3.0-only"
            }

            windows {
                iconFile.set(rootProject.file("packaging/windows/velune.ico"))
                menu = true
                menuGroup = "Velune"
                shortcut = true
                dirChooser = true
                perUserInstall = true
                upgradeUuid = "0f3f2d8c-2f1e-4a7b-9a51-6d9c2a1f5b74"
            }
        }
    }
}
