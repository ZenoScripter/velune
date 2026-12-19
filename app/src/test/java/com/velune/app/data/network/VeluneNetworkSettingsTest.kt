package com.velune.app.data.network

import com.velune.app.domain.VeluneDnsMode
import com.velune.app.domain.VeluneNetworkSettings
import com.velune.app.domain.VeluneNetworkSettingsError
import com.velune.app.domain.VeluneNetworkSettingsValidator
import com.velune.app.domain.VeluneProxyMode
import java.net.Proxy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VeluneNetworkSettingsTest {

    @Test
    fun defaultsUseSystemDnsAndNoProxy() {
        val settings = VeluneNetworkSettings()

        assertTrue(VeluneNetworkSettingsValidator.validate(settings, false).isEmpty())
        assertNull(VeluneDnsCatalog.endpointFor(settings))
        assertNull(VeluneNetworkConfiguration.proxyFor(settings))
    }

    @Test
    fun normalizationTrimsTextWithoutHidingInvalidPorts() {
        val normalized = VeluneNetworkSettings(
            proxyMode = VeluneProxyMode.Http,
            proxyHost = "  proxy.example.com  ",
            proxyPort = 0,
            proxyUsername = "  user  "
        ).normalized()

        assertEquals("proxy.example.com", normalized.proxyHost)
        assertEquals("user", normalized.proxyUsername)
        assertEquals(0, normalized.proxyPort)
        assertTrue(
            VeluneNetworkSettingsValidator.validate(normalized, false)
                .contains(VeluneNetworkSettingsError.ProxyPortOutOfRange)
        )
    }

    @Test
    fun malformedProxyHostsAreRejected() {
        listOf(
            "https://proxy.example",
            "example..com",
            "-proxy.example",
            "bad_name",
            "proxy/path",
            "::::",
            "a".repeat(VeluneNetworkSettings.MAX_HOST_LENGTH + 1)
        ).forEach { host ->
            val errors = VeluneNetworkSettingsValidator.validate(
                VeluneNetworkSettings(proxyMode = VeluneProxyMode.Http, proxyHost = host),
                false
            )
            assertTrue("Expected invalid host: $host", errors.contains(VeluneNetworkSettingsError.ProxyHostInvalid))
        }
    }

    @Test
    fun proxyCredentialsAreRequiredOnlyWhenAuthenticationIsEnabled() {
        val settings = VeluneNetworkSettings(
            proxyMode = VeluneProxyMode.Socks,
            proxyHost = "proxy.example.com",
            proxyPort = 1080,
            proxyAuthenticationEnabled = true
        )

        val errors = VeluneNetworkSettingsValidator.validate(settings, false)
        assertTrue(errors.contains(VeluneNetworkSettingsError.ProxyUsernameMissing))
        assertTrue(errors.contains(VeluneNetworkSettingsError.ProxyPasswordMissing))
        assertTrue(
            VeluneNetworkSettingsValidator.validate(settings.copy(proxyAuthenticationEnabled = false), false).isEmpty()
        )
    }

    @Test
    fun customDohRequiresAValidHttpsUrlWithoutUserInfoOrFragment() {
        assertTrue(VeluneNetworkSettingsValidator.validateCustomDohUrl("https://dns.example/dns-query").isEmpty())
        assertEquals(
            listOf(VeluneNetworkSettingsError.CustomDohUrlNotHttps),
            VeluneNetworkSettingsValidator.validateCustomDohUrl("http://dns.example/dns-query")
        )
        listOf(
            "https://user:pass@dns.example/dns-query",
            "https:///dns-query",
            "https://dns.example/dns-query#fragment"
        ).forEach { value ->
            assertEquals(
                listOf(VeluneNetworkSettingsError.CustomDohUrlInvalid),
                VeluneNetworkSettingsValidator.validateCustomDohUrl(value)
            )
        }
    }

    @Test
    fun httpAndSocksProxyTypesAreCreatedWithoutResolvingTheHost() {
        val http = VeluneNetworkConfiguration.proxyFor(
            VeluneNetworkSettings(proxyMode = VeluneProxyMode.Http, proxyHost = "proxy.example.com", proxyPort = 8080)
        )
        val socks = VeluneNetworkConfiguration.proxyFor(
            VeluneNetworkSettings(proxyMode = VeluneProxyMode.Socks, proxyHost = "proxy.example.com", proxyPort = 1080)
        )

        assertNotNull(http)
        assertNotNull(socks)
        assertEquals(Proxy.Type.HTTP, http?.type())
        assertEquals(Proxy.Type.SOCKS, socks?.type())
    }

    @Test
    fun dnsCatalogContainsEveryPreset() {
        val modes = listOf(
            VeluneDnsMode.Cloudflare,
            VeluneDnsMode.Google,
            VeluneDnsMode.AdGuard,
            VeluneDnsMode.Quad9
        )

        modes.forEach { mode ->
            val endpoint = VeluneDnsCatalog.endpointFor(VeluneNetworkSettings(dnsMode = mode))
            assertNotNull(endpoint)
            assertTrue(endpoint!!.url.startsWith("https://"))
            assertTrue(endpoint.bootstrapAddresses.isNotEmpty())
        }
    }
}
