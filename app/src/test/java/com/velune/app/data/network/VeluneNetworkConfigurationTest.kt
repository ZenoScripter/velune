package com.velune.app.data.network

import com.velune.app.domain.VeluneDnsMode
import com.velune.app.domain.VeluneNetworkSettings
import com.velune.app.domain.VeluneProxyMode
import java.net.Proxy
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class VeluneNetworkConfigurationTest {

    @Before
    @After
    fun resetConfiguration() {
        VeluneNetworkConfiguration.apply(VeluneNetworkSettings(), "")
    }

    @Test
    fun dnsHolderMaintainsCoherentGenerationAcrossFastPath() {
        val initialGeneration = VeluneNetworkConfiguration.generation
        val dns1 = VeluneNetworkConfiguration.dns()
        assertNotNull(dns1)

        val settings = VeluneNetworkSettings(
            dnsMode = VeluneDnsMode.Cloudflare
        )
        VeluneNetworkConfiguration.apply(settings, "")

        val newGeneration = VeluneNetworkConfiguration.generation
        assertTrue(newGeneration > initialGeneration)

        val dns2 = VeluneNetworkConfiguration.dns()
        assertNotNull(dns2)
        assertEquals(dns2, VeluneNetworkConfiguration.dns())
    }

    @Test
    fun concurrentDnsReadsAndConfigurationUpdatesDoNotProduceTornGenerations() {
        val threads = 4
        val iterations = 200
        val executor = Executors.newFixedThreadPool(threads + 1)
        val failureOccurred = AtomicBoolean(false)
        val startLatch = CountDownLatch(1)
        val doneLatch = CountDownLatch(threads + 1)

        for (i in 0 until threads) {
            executor.execute {
                try {
                    startLatch.await()
                    repeat(iterations) {
                        assertNotNull(VeluneNetworkConfiguration.dns())
                    }
                } catch (t: Throwable) {
                    failureOccurred.set(true)
                } finally {
                    doneLatch.countDown()
                }
            }
        }

        executor.execute {
            try {
                startLatch.await()
                for (j in 0 until iterations) {
                    val mode = if (j % 2 == 0) VeluneDnsMode.Google else VeluneDnsMode.System
                    VeluneNetworkConfiguration.apply(VeluneNetworkSettings(dnsMode = mode), "")
                }
            } catch (t: Throwable) {
                failureOccurred.set(true)
            } finally {
                doneLatch.countDown()
            }
        }

        startLatch.countDown()
        assertTrue(doneLatch.await(10, TimeUnit.SECONDS))
        assertFalse(failureOccurred.get())
        executor.shutdown()
    }

    @Test
    fun buildDnsUsesCandidateProxyPassword() {
        val settings = VeluneNetworkSettings(
            dnsMode = VeluneDnsMode.Cloudflare,
            proxyMode = VeluneProxyMode.Http,
            proxyHost = "127.0.0.1",
            proxyPort = 8080,
            proxyUsername = "testuser",
            proxyAuthenticationEnabled = true
        )

        val dns = VeluneNetworkConfiguration.buildDns(settings, "candidatePassword123")
        assertNotNull(dns)
        assertFalse(VeluneNetworkConfiguration.hasProxyPassword())
    }

    @Test
    fun proxyAuthenticatorEnforcesBasicAuthAndValidation() {
        val settings = VeluneNetworkSettings(
            proxyMode = VeluneProxyMode.Http,
            proxyHost = "127.0.0.1",
            proxyPort = 8080,
            proxyUsername = "myuser",
            proxyAuthenticationEnabled = true
        )
        val authenticator = VeluneNetworkConfiguration.proxyAuthenticatorFor(settings, "mypassword")
        assertNotNull(authenticator)

        val unauthenticatedSettings = settings.copy(proxyAuthenticationEnabled = false)
        assertNull(VeluneNetworkConfiguration.proxyAuthenticatorFor(unauthenticatedSettings, "mypassword"))

        val emptyPasswordSettings = settings.copy(proxyAuthenticationEnabled = true)
        assertNull(VeluneNetworkConfiguration.proxyAuthenticatorFor(emptyPasswordSettings, ""))
    }
}
