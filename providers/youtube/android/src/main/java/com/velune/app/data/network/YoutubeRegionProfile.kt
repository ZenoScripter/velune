package com.velune.app.data.network

import com.velune.app.domain.VeluneContentLocale
import com.velune.app.domain.VeluneContentLocales

object YoutubeRegionProfile {
    const val US_GL = "US"
    const val US_HL = "en"
    const val US_ACCEPT_LANGUAGE = "en-US,en;q=0.9"

    fun isEnabled(): Boolean {
        return VeluneNetworkConfiguration.current().youtubeRegionProfileEnabled
    }

    fun effectiveLocale(preferredLanguageCode: String): VeluneContentLocale {
        if (isEnabled()) {
            return VeluneContentLocales.catalogLocale("en")
        }
        return VeluneContentLocales.forLanguage(preferredLanguageCode)
    }

    fun cacheScope(languageCode: String): String {
        val locale = effectiveLocale(languageCode)
        return "${locale.hl}-${locale.gl}".lowercase()
    }

    fun effectiveAcceptLanguage(defaultAcceptLanguage: String): String {
        if (isEnabled()) {
            return US_ACCEPT_LANGUAGE
        }
        return defaultAcceptLanguage
    }
}
