package com.velune.app.data.network

import com.velune.app.domain.VeluneNetworkTestOutcome
import java.io.IOException
import java.io.InterruptedIOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException
import org.junit.Assert.assertEquals
import org.junit.Test

class VeluneNetworkTesterTest {

    @Test
    fun classifiesDirectAndNestedNetworkFailures() {
        assertEquals(
            VeluneNetworkTestOutcome.DnsResolutionFailed,
            VeluneNetworkTester.classify(UnknownHostException("dns"))
        )
        assertEquals(
            VeluneNetworkTestOutcome.Timeout,
            VeluneNetworkTester.classify(IOException("outer", SocketTimeoutException("timeout")))
        )
        assertEquals(
            VeluneNetworkTestOutcome.Timeout,
            VeluneNetworkTester.classify(InterruptedIOException("interrupted"))
        )
        assertEquals(
            VeluneNetworkTestOutcome.ConnectionRefused,
            VeluneNetworkTester.classify(ConnectException("refused"))
        )
        assertEquals(
            VeluneNetworkTestOutcome.TlsFailure,
            VeluneNetworkTester.classify(SSLHandshakeException("tls"))
        )
        assertEquals(
            VeluneNetworkTestOutcome.ProxyAuthenticationFailed,
            VeluneNetworkTester.classify(IOException("Failed to authenticate with proxy"))
        )
        assertEquals(
            VeluneNetworkTestOutcome.UnknownError,
            VeluneNetworkTester.classify(IllegalStateException("other"))
        )
    }
}
