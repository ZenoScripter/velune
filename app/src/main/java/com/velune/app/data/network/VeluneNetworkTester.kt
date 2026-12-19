package com.velune.app.data.network

import com.velune.app.domain.VeluneNetworkSettings
import com.velune.app.domain.VeluneNetworkSettingsValidator
import com.velune.app.domain.VeluneNetworkTestOutcome
import java.io.InterruptedIOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.Proxy
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

object VeluneNetworkTester {
    private const val PROBE_URL = "https://www.youtube.com/generate_204"
    private const val PROBE_TIMEOUT_SECONDS = 10L
    private const val PROXY_AUTH_REQUIRED = 407

    suspend fun test(
        settings: VeluneNetworkSettings,
        proxyPassword: String
    ): VeluneNetworkTestOutcome = withContext(Dispatchers.IO) {
        if (VeluneNetworkSettingsValidator.validate(settings, proxyPassword.isNotEmpty()).isNotEmpty()) {
            return@withContext VeluneNetworkTestOutcome.InvalidConfiguration
        }
        val normalized = settings.normalized()
        val client = OkHttpClient.Builder()
            .connectTimeout(PROBE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(PROBE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .callTimeout(PROBE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .retryOnConnectionFailure(false)
            .dns(VeluneNetworkConfiguration.buildDns(normalized, proxyPassword))
            .apply {
                val configuredProxy = VeluneNetworkConfiguration.proxyFor(normalized)
                if (configuredProxy != null) {
                    proxy(configuredProxy)
                    VeluneNetworkConfiguration.proxyAuthenticatorFor(normalized, proxyPassword)
                        ?.let(::proxyAuthenticator)
                } else {
                    proxy(Proxy.NO_PROXY)
                }
            }
            .build()
        try {
            val request = Request.Builder().url(PROBE_URL).head().build()
            client.newCall(request).execute().use { response ->
                when {
                    response.code == PROXY_AUTH_REQUIRED -> VeluneNetworkTestOutcome.ProxyAuthenticationFailed
                    response.isSuccessful || response.isRedirect -> VeluneNetworkTestOutcome.Success
                    else -> VeluneNetworkTestOutcome.UnknownError
                }
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Throwable) {
            classify(error)
        } finally {
            runCatching { client.connectionPool.evictAll() }
            runCatching { client.dispatcher.executorService.shutdown() }
        }
    }

    internal fun classify(error: Throwable): VeluneNetworkTestOutcome {
        var current: Throwable? = error
        var depth = 0
        while (current != null && depth < MAX_CAUSE_DEPTH) {
            when (current) {
                is UnknownHostException -> return VeluneNetworkTestOutcome.DnsResolutionFailed
                is SSLException -> return VeluneNetworkTestOutcome.TlsFailure
                is SocketTimeoutException -> return VeluneNetworkTestOutcome.Timeout
                is ConnectException,
                is NoRouteToHostException -> return VeluneNetworkTestOutcome.ConnectionRefused
                is InterruptedIOException -> return VeluneNetworkTestOutcome.Timeout
            }
            if (isProxyAuthenticationFailure(current)) return VeluneNetworkTestOutcome.ProxyAuthenticationFailed
            val next = current.cause
            current = if (next === current) null else next
            depth++
        }
        return VeluneNetworkTestOutcome.UnknownError
    }

    private fun isProxyAuthenticationFailure(error: Throwable): Boolean {
        val message = error.message ?: return false
        return message.contains("Failed to authenticate with proxy", ignoreCase = true)
    }

    private const val MAX_CAUSE_DEPTH = 8
}
