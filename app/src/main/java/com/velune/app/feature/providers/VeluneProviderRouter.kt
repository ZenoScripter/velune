package com.velune.app.feature.providers

import com.velune.app.data.PlaybackResolver
import com.velune.app.data.YoutubeMusicPlaylistDetail
import com.velune.app.data.YoutubeMusicRepository
import com.velune.app.domain.AlbumDetail
import com.velune.app.domain.AlbumHit
import com.velune.app.domain.SearchResults
import com.velune.app.domain.Track
import com.velune.app.domain.hasVideoPlaybackPayload
import com.velune.app.nexus.identity.MusicIdentityText
import com.velune.app.player.VeluneMediaCache
import com.velune.app.player.fullyCachedPlaybackTrack
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

internal const val DEFAULT_PLAYBACK_PROVIDER_TIMEOUT_MS = 32_000L
internal const val DEFAULT_OFFLINE_PROVIDER_TIMEOUT_MS = 62_000L

interface VeluneCatalogProvider {
    val id: String
    val priority: Int
    suspend fun searchEverything(query: String, languageCode: String): SearchResults
    suspend fun albumDetail(album: AlbumHit, languageCode: String): AlbumDetail?
    suspend fun playlist(playlistId: String, languageCode: String, limit: Int): YoutubeMusicPlaylistDetail?
}

interface VelunePlaybackProvider {
    val id: String
    val priority: Int
    suspend fun resolve(track: Track, videoMode: Boolean): Track
    suspend fun resolveForOffline(track: Track): Track
}

internal class VeluneProviderMissException(message: String) : IOException(message)

data class VeluneProviderHealth(
    val providerId: String,
    val consecutiveFailures: Int,
    val totalSuccesses: Long,
    val totalFailures: Long,
    val averageLatencyMs: Long,
    val circuitOpenUntilMs: Long
)

private class ProviderHealthState {
    val consecutiveFailures = AtomicInteger(0)
    val totalSuccesses = AtomicLong(0L)
    val totalFailures = AtomicLong(0L)
    val latencyTotalMs = AtomicLong(0L)
    val latencySamples = AtomicLong(0L)
    val circuitOpenUntilMs = AtomicLong(0L)
}

class VeluneProviderHealthTracker(
    private val failureThreshold: Int = 3,
    private val cooldownMs: Long = 60_000L
) {
    private val states = ConcurrentHashMap<String, ProviderHealthState>()

    fun available(providerId: String, nowMs: Long = System.currentTimeMillis()): Boolean {
        return state(providerId).circuitOpenUntilMs.get() <= nowMs
    }

    fun recordSuccess(providerId: String, latencyMs: Long) {
        val state = state(providerId)
        state.consecutiveFailures.set(0)
        state.totalSuccesses.incrementAndGet()
        state.latencyTotalMs.addAndGet(latencyMs.coerceAtLeast(0L))
        state.latencySamples.incrementAndGet()
        state.circuitOpenUntilMs.set(0L)
    }

    fun recordFailure(providerId: String) {
        val state = state(providerId)
        state.totalFailures.incrementAndGet()
        val failures = state.consecutiveFailures.incrementAndGet()
        if (failures >= failureThreshold) {
            state.circuitOpenUntilMs.set(System.currentTimeMillis() + cooldownMs)
        }
    }

    fun score(providerId: String, priority: Int): Long {
        val state = state(providerId)
        val samples = state.latencySamples.get()
        val latency = if (samples > 0L) state.latencyTotalMs.get() / samples else 750L
        val failurePenalty = state.consecutiveFailures.get().toLong() * 5_000L
        return priority.toLong() * 100_000L + latency + failurePenalty
    }

    fun snapshot(): List<VeluneProviderHealth> {
        return states.entries.map { (id, state) ->
            val samples = state.latencySamples.get()
            VeluneProviderHealth(
                providerId = id,
                consecutiveFailures = state.consecutiveFailures.get(),
                totalSuccesses = state.totalSuccesses.get(),
                totalFailures = state.totalFailures.get(),
                averageLatencyMs = if (samples > 0L) state.latencyTotalMs.get() / samples else 0L,
                circuitOpenUntilMs = state.circuitOpenUntilMs.get()
            )
        }.sortedBy { it.providerId }
    }

    private fun state(providerId: String): ProviderHealthState = states.getOrPut(providerId) { ProviderHealthState() }
}

class YoutubeMusicCatalogProvider(
    private val repository: YoutubeMusicRepository,
    private val generatedMixes: (suspend (String, String, Int) -> YoutubeMusicPlaylistDetail?)? = null
) : VeluneCatalogProvider {
    override val id: String = "youtube_music"
    override val priority: Int = 10

    override suspend fun searchEverything(query: String, languageCode: String): SearchResults {
        return repository.searchEverything(query, languageCode)
    }

    override suspend fun albumDetail(album: AlbumHit, languageCode: String): AlbumDetail? {
        return repository.albumDetail(album, languageCode)
    }

    override suspend fun playlist(playlistId: String, languageCode: String, limit: Int): YoutubeMusicPlaylistDetail? {
        return generatedMixes?.invoke(playlistId, languageCode, limit) ?: repository.playlist(playlistId, languageCode, limit)
    }
}

class MemoryCatalogProvider(
    private val repository: YoutubeMusicRepository
) : VeluneCatalogProvider {
    override val id: String = "memory_catalog"
    override val priority: Int = 90

    override suspend fun searchEverything(query: String, languageCode: String): SearchResults {
        val tokens = normalize(query).split(' ').filter { it.length >= 2 }
        val tracks = repository.cachedTracks()
            .asSequence()
            .map { track -> track to relevance(track, tokens) }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .map { it.first }
            .distinctBy { it.id.ifBlank { "${it.title.lowercase()}|${it.artist.lowercase()}" } }
            .take(36)
            .toList()
        return SearchResults(topTrack = tracks.firstOrNull(), songs = tracks)
    }

    override suspend fun albumDetail(album: AlbumHit, languageCode: String): AlbumDetail? = null

    override suspend fun playlist(playlistId: String, languageCode: String, limit: Int): YoutubeMusicPlaylistDetail? = null

    private fun relevance(track: Track, tokens: List<String>): Int {
        if (tokens.isEmpty()) return 0
        val text = normalize("${track.title} ${track.artist} ${track.album}")
        return tokens.count { token -> text.contains(token) } * 10
    }

    private fun normalize(value: String): String = MusicIdentityText.normalize(value)
}

class CachedPlaybackProvider(
    private val resolver: PlaybackResolver
) : VelunePlaybackProvider {
    override val id: String = "playback_cache"
    override val priority: Int = 0

    @androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
    override suspend fun resolve(track: Track, videoMode: Boolean): Track {
        return resolver.cached(track, videoMode)
            ?: fullyCachedPlaybackTrack(
                cache = VeluneMediaCache.currentOrNull(),
                track = track,
                videoMode = videoMode
            )?.takeUnless { resolver.awaitsHighQualityUpgrade(track, videoMode) }
            ?: throw VeluneProviderMissException("Stream non presente in cache")
    }

    override suspend fun resolveForOffline(track: Track): Track {
        return resolver.cached(track, false)
            ?: throw VeluneProviderMissException("Stream offline non presente in cache")
    }
}

class VeluneNativePlaybackProvider(
    private val resolver: PlaybackResolver
) : VelunePlaybackProvider {
    override val id: String = "velune_native"
    override val priority: Int = 10

    override suspend fun resolve(track: Track, videoMode: Boolean): Track {
        return resolver.resolve(track, videoMode)
    }

    override suspend fun resolveForOffline(track: Track): Track {
        return resolver.resolveForOffline(track)
    }
}

class VeluneProviderRouter(
    catalogProviders: List<VeluneCatalogProvider>,
    playbackProviders: List<VelunePlaybackProvider>,
    private val healthTracker: VeluneProviderHealthTracker = VeluneProviderHealthTracker(),
    private val catalogTimeoutMs: Long = 18_000L,
    private val playbackTimeoutMs: Long = DEFAULT_PLAYBACK_PROVIDER_TIMEOUT_MS,
    private val offlinePlaybackTimeoutMs: Long = DEFAULT_OFFLINE_PROVIDER_TIMEOUT_MS
) {
    private val catalogProviders = catalogProviders.distinctBy { it.id }
    private val playbackProviders = playbackProviders.distinctBy { it.id }

    suspend fun searchEverything(query: String, languageCode: String): SearchResults {
        return executeCatalog("search") { it.searchEverything(query, languageCode) }
    }

    suspend fun albumDetail(album: AlbumHit, languageCode: String): AlbumDetail? {
        var lastError: Throwable? = null
        for (provider in orderedCatalogProviders()) {
            val startedAt = System.nanoTime()
            try {
                val result = withTimeout(catalogTimeoutMs) { provider.albumDetail(album, languageCode) }
                if (result != null && result.tracks.isNotEmpty()) {
                    healthTracker.recordSuccess(provider.id, elapsedMs(startedAt))
                    return result
                }
                healthTracker.recordFailure(provider.id)
            } catch (error: Throwable) {
                if (error is CancellationException && error !is TimeoutCancellationException) throw error
                lastError = error
                healthTracker.recordFailure(provider.id)
            }
        }
        if (lastError is TimeoutCancellationException) throw IOException("Provider album lento", lastError)
        return null
    }

    suspend fun playlist(playlistId: String, languageCode: String, limit: Int = 150): YoutubeMusicPlaylistDetail? {
        var lastError: Throwable? = null
        for (provider in orderedCatalogProviders()) {
            val startedAt = System.nanoTime()
            try {
                val result = withTimeout(catalogTimeoutMs) { provider.playlist(playlistId, languageCode, limit) }
                if (result != null && result.tracks.isNotEmpty()) {
                    healthTracker.recordSuccess(provider.id, elapsedMs(startedAt))
                    return result
                }
                healthTracker.recordFailure(provider.id)
            } catch (error: Throwable) {
                if (error is CancellationException && error !is TimeoutCancellationException) throw error
                lastError = error
                healthTracker.recordFailure(provider.id)
            }
        }
        if (lastError is TimeoutCancellationException) throw IOException("Provider playlist lento", lastError)
        return null
    }

    suspend fun resolve(track: Track, videoMode: Boolean = false): Track {
        return executePlayback("playback", playbackTimeoutMs) { provider ->
            val result = provider.resolve(track, videoMode)
            if (videoMode && !result.hasVideoPlaybackPayload()) {
                throw VeluneProviderMissException("Provider ${provider.id} privo di una traccia video")
            }
            result
        }
    }

    suspend fun resolveForOffline(track: Track): Track {
        return executePlayback("offline", offlinePlaybackTimeoutMs) { it.resolveForOffline(track) }
    }

    fun health(): List<VeluneProviderHealth> = healthTracker.snapshot()

    fun diagnostics(): String {
        return health().joinToString(" | ") { item ->
            val circuit = if (item.circuitOpenUntilMs > System.currentTimeMillis()) "open" else "closed"
            "${item.providerId}:ok=${item.totalSuccesses},fail=${item.totalFailures},lat=${item.averageLatencyMs}ms,circuit=$circuit"
        }
    }

    private suspend fun executeCatalog(operation: String, block: suspend (VeluneCatalogProvider) -> SearchResults): SearchResults {
        var lastError: Throwable? = null
        var emptyResult: SearchResults? = null
        for (provider in orderedCatalogProviders()) {
            val startedAt = System.nanoTime()
            try {
                val result = withTimeout(catalogTimeoutMs) { block(provider) }
                healthTracker.recordSuccess(provider.id, elapsedMs(startedAt))
                if (!result.isEmpty) return result
                if (emptyResult == null) emptyResult = result
            } catch (error: Throwable) {
                if (error is CancellationException && error !is TimeoutCancellationException) throw error
                lastError = error
                healthTracker.recordFailure(provider.id)
            }
        }
        emptyResult?.let { return it }
        throw IOException("Nessun provider disponibile per $operation", lastError)
    }

    private suspend fun executePlayback(
        operation: String,
        timeoutMs: Long,
        block: suspend (VelunePlaybackProvider) -> Track
    ): Track {
        var lastError: Throwable? = null
        for (provider in orderedPlaybackProviders()) {
            val startedAt = System.nanoTime()
            try {
                val result = withTimeout(timeoutMs) { block(provider) }
                if (result.streamUrl.isNotBlank()) {
                    healthTracker.recordSuccess(provider.id, elapsedMs(startedAt))
                    return result
                }
            } catch (error: VeluneProviderMissException) {
                continue
            } catch (error: Throwable) {
                if (error is CancellationException && error !is TimeoutCancellationException) throw error
                lastError = error
                healthTracker.recordFailure(provider.id)
            }
        }
        throw IOException("Nessun provider disponibile per $operation", lastError)
    }

    private fun orderedCatalogProviders(): List<VeluneCatalogProvider> {
        val available = catalogProviders.filter { healthTracker.available(it.id) }
        val source = available.ifEmpty { catalogProviders }
        return source.sortedBy { healthTracker.score(it.id, it.priority) }
    }

    private fun orderedPlaybackProviders(): List<VelunePlaybackProvider> {
        val (available, coolingDown) = playbackProviders.partition { healthTracker.available(it.id) }
        return available.sortedBy { healthTracker.score(it.id, it.priority) } +
            coolingDown.sortedBy { healthTracker.score(it.id, it.priority) }
    }

    private fun elapsedMs(startedAt: Long): Long = (System.nanoTime() - startedAt).coerceAtLeast(0L) / 1_000_000L
}
