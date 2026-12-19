package com.velune.app.data.network

import com.velune.app.domain.VeluneContentLocales
import com.velune.app.domain.VeluneNetworkSettings
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class YoutubeRegionProfileTest {

    @Before
    @After
    fun resetSettings() {
        VeluneNetworkConfiguration.apply(VeluneNetworkSettings(), "")
    }

    @Test
    fun reflectsEnabledStateFromConfiguration() {
        assertFalse(YoutubeRegionProfile.isEnabled())

        VeluneNetworkConfiguration.apply(VeluneNetworkSettings(youtubeRegionProfileEnabled = true), "")
        assertTrue(YoutubeRegionProfile.isEnabled())

        VeluneNetworkConfiguration.apply(VeluneNetworkSettings(youtubeRegionProfileEnabled = false), "")
        assertFalse(YoutubeRegionProfile.isEnabled())
    }

    @Test
    fun effectiveLocaleResolvesCorrectly() {
        VeluneNetworkConfiguration.apply(VeluneNetworkSettings(youtubeRegionProfileEnabled = false), "")
        val italian = YoutubeRegionProfile.effectiveLocale("it")
        val russian = YoutubeRegionProfile.effectiveLocale("ru")
        assertEquals(VeluneContentLocales.forLanguage("it"), italian)
        assertEquals(VeluneContentLocales.forLanguage("ru"), russian)

        VeluneNetworkConfiguration.apply(VeluneNetworkSettings(youtubeRegionProfileEnabled = true), "")
        val forcedItalian = YoutubeRegionProfile.effectiveLocale("it")
        val forcedRussian = YoutubeRegionProfile.effectiveLocale("ru")
        val forcedJapanese = YoutubeRegionProfile.effectiveLocale("ja")

        assertEquals("en", forcedItalian.hl)
        assertEquals("US", forcedItalian.gl)
        assertEquals("en", forcedRussian.hl)
        assertEquals("US", forcedRussian.gl)
        assertEquals("en", forcedJapanese.hl)
        assertEquals("US", forcedJapanese.gl)
    }

    @Test
    fun effectiveAcceptLanguageResolvesCorrectly() {
        VeluneNetworkConfiguration.apply(VeluneNetworkSettings(youtubeRegionProfileEnabled = false), "")
        assertEquals("*", YoutubeRegionProfile.effectiveAcceptLanguage("*"))
        assertEquals("it-IT,it;q=0.9", YoutubeRegionProfile.effectiveAcceptLanguage("it-IT,it;q=0.9"))

        VeluneNetworkConfiguration.apply(VeluneNetworkSettings(youtubeRegionProfileEnabled = true), "")
        assertEquals("en-US,en;q=0.9", YoutubeRegionProfile.effectiveAcceptLanguage("*"))
        assertEquals("en-US,en;q=0.9", YoutubeRegionProfile.effectiveAcceptLanguage("ru-RU,ru;q=0.9"))
    }

    @Test
    fun interceptorAppliesUsAcceptLanguageOnlyWhenEnabledAndHostIsYoutube() {
        val ytRequest = Request.Builder()
            .url("https://www.youtube.com/youtubei/v1/player")
            .header("X-Youtube-Client-Name", "1")
            .header("X-Youtube-Client-Version", "2.20260630.01.00")
            .build()

        val nonYtRequest = Request.Builder()
            .url("https://api.jiosaavn.com/test")
            .build()

        var interceptedRequest: Request? = null
        val client = okhttp3.OkHttpClient.Builder()
            .addInterceptor(YoutubeClientIdentityInterceptor)
            .addInterceptor { chain ->
                interceptedRequest = chain.request()
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body("{}".toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        VeluneNetworkConfiguration.apply(VeluneNetworkSettings(youtubeRegionProfileEnabled = false), "")
        client.newCall(ytRequest).execute().close()
        assertEquals(null, interceptedRequest?.header("Accept-Language"))

        VeluneNetworkConfiguration.apply(VeluneNetworkSettings(youtubeRegionProfileEnabled = true), "")
        client.newCall(ytRequest).execute().close()
        assertEquals("en-US,en;q=0.9", interceptedRequest?.header("Accept-Language"))

        client.newCall(nonYtRequest).execute().close()
        assertEquals(null, interceptedRequest?.header("Accept-Language"))
    }
}
