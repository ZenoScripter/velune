package com.velune.app.nexus.core

data class VeluneRequestContext(
    val languageCode: String = "en",
    val countryCode: String = "US",
    val offlineAllowed: Boolean = true,
    val deadlineMs: Long = 30_000L,
    val attributes: Map<String, String> = emptyMap()
)

fun interface VeluneCatalogGateway<Q, R> {
    suspend fun execute(query: Q, context: VeluneRequestContext): VeluneResult<R>
}

fun interface VeluneStreamResolver<I, O> {
    suspend fun resolve(input: I, context: VeluneRequestContext): VeluneResult<O>
}

fun interface VeluneLyricsGateway<I, O> {
    suspend fun load(input: I, context: VeluneRequestContext): VeluneResult<O>
}

interface VeluneQueueStore<T> {
    suspend fun load(): VeluneResult<List<T>>
    suspend fun save(items: List<T>): VeluneResult<Unit>
}

fun interface VeluneRecommendationEngine<T, C> {
    suspend fun rank(candidates: List<T>, context: C): VeluneResult<List<T>>
}

fun interface VelunePlaybackHistoryStore<E> {
    suspend fun append(event: E): VeluneResult<Unit>
}

interface VelunePlaybackPort<T> {
    suspend fun prepare(item: T): VeluneResult<Unit>
    suspend fun play(): VeluneResult<Unit>
    suspend fun pause(): VeluneResult<Unit>
    suspend fun seekTo(positionMs: Long): VeluneResult<Unit>
    suspend fun stop(): VeluneResult<Unit>
}
