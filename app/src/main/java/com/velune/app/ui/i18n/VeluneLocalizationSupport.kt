package com.velune.app.ui.i18n

import com.velune.app.domain.VeluneLanguageCatalog

internal fun translationKey(code: String, regional: Boolean = false): String =
    if (regional) VeluneLanguageCatalog.normalize(code) else VeluneLanguageCatalog.translationCode(code)

internal fun isBrazilianPortuguese(code: String): Boolean =
    VeluneLanguageCatalog.normalize(code) == VeluneLanguageCatalog.BRAZILIAN_PORTUGUESE

internal inline fun <T> T.forBrazil(code: String, override: T.() -> T): T =
    if (isBrazilianPortuguese(code)) override() else this

internal fun <T> localizedValueOrEnglish(
    values: Map<String, T>,
    code: String
): T {
    values[code]?.let { return it }
    values[translationKey(code, regional = true)]?.let { return it }
    val translated = values[translationKey(code)] ?: return values.getValue("en")
    return if (isBrazilianPortuguese(code)) VeluneBrazilianPortuguese.adaptValue(translated) else translated
}

internal fun localizedBundleOrEnglish(
    bundles: Map<String, Map<String, String>>,
    code: String
): Map<String, String> = localizedValueOrEnglish(bundles, code)

internal fun supportedLocalizationCodes(): Set<String> =
    VeluneLanguageCatalog.selectableLanguages.map { it.code }.toSet()

internal fun coreOverlayEntries(code: String, keys: Iterable<String>): Map<String, String> {
    val pack = VeluneL10n.app(code)
    return buildMap {
        for (key in keys) {
            put(key, pack[VeluneL10n.camelToXmlKey("core", key)])
        }
    }
}
