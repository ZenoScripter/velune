package com.velune.app

import android.app.Application
import android.content.ComponentCallbacks2
import android.os.Trace
import com.velune.app.data.AutomaticBackupScheduler
import com.velune.app.data.FollowedArtistsStore
import com.velune.app.data.VeluneArtworkCache
import com.velune.app.data.VeluneArtworkStartupMetrics
import com.velune.app.data.VelunePreferences
import com.velune.app.domain.VeluneMusicRegion
import com.velune.app.data.NewPipeRuntime
import com.velune.app.data.PlaybackResolver
import com.velune.app.data.spotify.SpotifyYouTubeMatchCache
import com.velune.app.data.ReleaseRadarWorker
import com.velune.app.data.SmartOfflineScheduler
import com.velune.app.data.YoutubeLocalDecoder
import com.velune.app.data.preloadVelunePreferences
import com.velune.app.data.network.VeluneNetworkController
import com.velune.app.feature.cast.CastRuntimeInitializer
import com.velune.app.player.offline.OfflineAudioMaintenance
import com.velune.app.player.PlaybackNetworkStack
import com.velune.app.player.waveseek.WaveSeekRuntime
import com.velune.app.runtime.RuntimeHooks
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import timber.log.Timber

class VeluneApplication : Application() {
    private val startupScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        com.velune.app.diagnostics.CrashReporting.install(this)
        if (com.velune.app.diagnostics.CrashReporting.isDiagnosticsProcess(this)) return
        startupSection("Velune.cast") { CastRuntimeInitializer.initialize(this) }
        startupSection("Velune.runtimeHooks") { RuntimeHooks.start(this) }
        if (BuildConfig.DEBUG) Timber.plant(Timber.DebugTree())
        startupSection("Velune.preferences") {
            preloadVelunePreferences(this)
            val preferences = VelunePreferences(this)
            com.velune.app.data.locallibrary.LocalModePolicy.initialize(this)
            VeluneMusicRegion.apply(preferences.musicRegionId())
            val startupLanguage = preferences.languageCode()
            startupScope.launch(Dispatchers.IO) {
                com.velune.app.ui.i18n.VeluneStrings.preload(startupLanguage)
                if (startupLanguage != "en") {
                    com.velune.app.ui.i18n.VeluneStrings.preload("en")
                }
            }
        }
        VeluneArtworkStartupMetrics.beginSession()
        startupSection("Velune.network") {
            runCatching { VeluneNetworkController.applyStoredConfiguration(this) }
                .onFailure { Timber.w(it, "Network configuration bootstrap failed") }
        }
        startupSection("Velune.artworkCache") { VeluneArtworkCache.configure(this) }
        startupScope.launch(Dispatchers.IO) {
            try {
                com.velune.app.launcher.LauncherIconSwitcher.current(this@VeluneApplication)
            } catch (error: RuntimeException) {
                Timber.w(error, "Launcher icon state unavailable")
            }
        }
        startupScope.launch(Dispatchers.IO) {
            SpotifyYouTubeMatchCache.init(this@VeluneApplication)
        }
        startupSection("Velune.decoder") { YoutubeLocalDecoder.install(this) }
        startupSection("Velune.playbackNetwork") { PlaybackNetworkStack.initialize(this) }
        startupSection("Velune.waveSeek") { WaveSeekRuntime.start(this) }
        startupSection("Velune.extractor") {
            runCatching { NewPipeRuntime.ensure(this) }
                .onFailure { Timber.w(it, "Extractor initialization failed") }
        }
        startupSection("Velune.warmPlayback") {
            if (!com.velune.app.data.locallibrary.LocalModePolicy.isEnabled()) {
                warmPlaybackPipeline()
            }
        }
        startupScope.launch {
            delay(1800L)
            runDeferredStartupWork()
        }
    }

    private suspend fun runDeferredStartupWork() {
        val localMode = com.velune.app.data.locallibrary.LocalModePolicy.isEnabled()
        scheduleReleaseRadar(localMode)
        runCatching {
            AutomaticBackupScheduler.schedule(
                this@VeluneApplication,
                VelunePreferences(this@VeluneApplication).backupSettings()
            )
        }.onFailure { Timber.w(it, "Automatic backup scheduling failed") }
        runCatching {
            if (localMode) {
                SmartOfflineScheduler.cancel(this@VeluneApplication)
            } else {
                SmartOfflineScheduler.schedule(
                    this@VeluneApplication,
                    VelunePreferences(this@VeluneApplication).smartOfflineSettings()
                )
            }
        }.onFailure { Timber.w(it, "Smart Offline scheduling failed") }
        runCatching {
            val prefs = VelunePreferences(this@VeluneApplication)
            com.velune.app.player.MotionGestureController.inspectCapability(this@VeluneApplication)
            com.velune.app.player.GentleWakeScheduler.apply(this@VeluneApplication, prefs.gentleWakeSettings())
            com.velune.app.player.GentleWakeScheduler.scheduleMorningResumePrompt(
                this@VeluneApplication,
                prefs.morningResumeSnapshot()
            )
        }.onFailure { Timber.w(it, "Smart listening scheduling failed") }
        try {
            if (!localMode && com.velune.app.data.local.VeluneDatabase.get(this@VeluneApplication).pendingScrobblesDao().count() > 0) {
                com.velune.app.feature.scrobbling.ScrobbleQueueScheduler.schedule(this@VeluneApplication)
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            Timber.w(error, "Scrobble queue scheduling failed")
        }
        try {
            OfflineAudioMaintenance.run(this@VeluneApplication)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            Timber.w(error, "Offline audio maintenance failed")
        }
    }

    private suspend fun scheduleReleaseRadar(localMode: Boolean) {
        try {
            val releaseNotificationsEnabled = !localMode && VelunePreferences(this@VeluneApplication)
                .interfaceSettings()
                .releaseNotificationsEnabled
            if (!releaseNotificationsEnabled) {
                ReleaseRadarWorker.cancel(this@VeluneApplication)
            } else {
                when (val followedArtists = FollowedArtistsStore(this@VeluneApplication).loadOrNull()) {
                    null -> Timber.w("Release radar state unavailable; preserving existing schedule")
                    emptyList<com.velune.app.domain.FollowedArtist>() ->
                        ReleaseRadarWorker.cancel(this@VeluneApplication)
                    else -> ReleaseRadarWorker.schedule(this@VeluneApplication)
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            Timber.w(error, "Release radar scheduling failed")
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (shouldReleaseMemory(level)) YoutubeLocalDecoder.trimMemory()
    }

    private fun shouldReleaseMemory(level: Int): Boolean =
        level == RUNNING_LOW_LEVEL ||
            level == RUNNING_CRITICAL_LEVEL ||
            level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND

    private companion object {
        const val RUNNING_LOW_LEVEL = 10
        const val RUNNING_CRITICAL_LEVEL = 15
    }

    private fun warmPlaybackPipeline() {
        startupScope.launch {
            runCatching { PlaybackResolver.getInstance(this@VeluneApplication).warmNetwork() }
                .onFailure { Timber.w(it, "Network warmup failed") }
        }
        startupScope.launch {
            delay(2500L)
            runCatching { YoutubeLocalDecoder.prewarm() }
                .onFailure { Timber.w(it, "Local decoder prewarm failed") }
        }
    }
}

private inline fun <T> startupSection(name: String, block: () -> T): T {
    Trace.beginSection(name)
    try {
        return block()
    } finally {
        Trace.endSection()
    }
}
