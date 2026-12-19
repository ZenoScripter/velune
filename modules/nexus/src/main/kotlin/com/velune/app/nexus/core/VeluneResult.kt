package com.velune.app.nexus.core

enum class VeluneDataSource {
    NETWORK,
    CACHE,
    FALLBACK,
    LOCAL
}

enum class VeluneFreshness {
    LIVE,
    FRESH,
    STALE
}

enum class VeluneFailureType {
    NETWORK,
    TIMEOUT,
    RATE_LIMITED,
    ACCESS_DENIED,
    NOT_FOUND,
    INVALID_DATA,
    CANCELLED,
    SECURITY,
    UNSUPPORTED,
    UNKNOWN
}

sealed interface VeluneResult<out T> {
    data class Success<T>(
        val value: T,
        val source: VeluneDataSource = VeluneDataSource.NETWORK,
        val freshness: VeluneFreshness = VeluneFreshness.LIVE,
        val metadata: Map<String, String> = emptyMap()
    ) : VeluneResult<T>

    data class Failure(
        val type: VeluneFailureType,
        val retryable: Boolean,
        val message: String = "",
        val cause: Throwable? = null,
        val metadata: Map<String, String> = emptyMap()
    ) : VeluneResult<Nothing>
}

inline fun <T, R> VeluneResult<T>.map(transform: (T) -> R): VeluneResult<R> = when (this) {
    is VeluneResult.Success -> VeluneResult.Success(
        value = transform(value),
        source = source,
        freshness = freshness,
        metadata = metadata
    )
    is VeluneResult.Failure -> this
}

inline fun <T, R> VeluneResult<T>.fold(
    onSuccess: (VeluneResult.Success<T>) -> R,
    onFailure: (VeluneResult.Failure) -> R
): R = when (this) {
    is VeluneResult.Success -> onSuccess(this)
    is VeluneResult.Failure -> onFailure(this)
}
