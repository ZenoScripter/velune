package com.velune.app.domain

import java.util.Locale

data class VeluneLanguageOption(
    val code: String,
    val flag: String,
    val englishName: String,
    val nativeName: String
)

object VeluneLanguageCatalog {
    val languages = listOf(
        VeluneLanguageOption("en", "🇬🇧", "English", "English"),
        VeluneLanguageOption("it", "🇮🇹", "Italian", "Italiano"),
        VeluneLanguageOption("es", "🇪🇸", "Spanish", "Español"),
        VeluneLanguageOption("fr", "🇫🇷", "French", "Français"),
        VeluneLanguageOption("de", "🇩🇪", "German", "Deutsch"),
        VeluneLanguageOption("pt", "🇵🇹", "Portuguese (Portugal)", "Português (Portugal)"),
        VeluneLanguageOption("nl", "🇳🇱", "Dutch", "Nederlands"),
        VeluneLanguageOption("pl", "🇵🇱", "Polish", "Polski"),
        VeluneLanguageOption("ro", "🇷🇴", "Romanian", "Română"),
        VeluneLanguageOption("el", "🇬🇷", "Greek", "Ελληνικά"),
        VeluneLanguageOption("sv", "🇸🇪", "Swedish", "Svenska"),
        VeluneLanguageOption("da", "🇩🇰", "Danish", "Dansk"),
        VeluneLanguageOption("cs", "🇨🇿", "Czech", "Čeština"),
        VeluneLanguageOption("sk", "🇸🇰", "Slovak", "Slovenčina"),
        VeluneLanguageOption("hr", "🇭🇷", "Croatian", "Hrvatski"),
        VeluneLanguageOption("sr", "🇷🇸", "Serbian", "Српски"),
        VeluneLanguageOption("sq", "🇦🇱", "Albanian", "Shqip"),
        VeluneLanguageOption("bg", "🇧🇬", "Bulgarian", "Български"),
        VeluneLanguageOption("hu", "🇭🇺", "Hungarian", "Magyar"),
        VeluneLanguageOption("fi", "🇫🇮", "Finnish", "Suomi"),
        VeluneLanguageOption("et", "🇪🇪", "Estonian", "Eesti"),
        VeluneLanguageOption("nb", "🇳🇴", "Norwegian Bokmål", "Norsk bokmål"),
        VeluneLanguageOption("ca", "🇪🇸", "Catalan", "Català"),
        VeluneLanguageOption("uk", "🇺🇦", "Ukrainian", "Українська"),
        VeluneLanguageOption("ru", "🇷🇺", "Russian", "Русский"),
        VeluneLanguageOption("kk", "🇰🇿", "Kazakh", "Қазақша"),
        VeluneLanguageOption("tr", "🇹🇷", "Turkish", "Türkçe"),
        VeluneLanguageOption("ar", "🇸🇦", "Arabic", "العربية"),
        VeluneLanguageOption("fa", "🇮🇷", "Persian", "فارسی"),
        VeluneLanguageOption("zh", "🇨🇳", "Chinese (Simplified)", "简体中文"),
        VeluneLanguageOption("zh-Hant", "🇹🇼", "Chinese (Traditional)", "繁體中文"),
        VeluneLanguageOption("ja", "🇯🇵", "Japanese", "日本語"),
        VeluneLanguageOption("ko", "🇰🇷", "Korean", "한국어"),
        VeluneLanguageOption("hi", "🇮🇳", "Hindi", "हिन्दी"),
        VeluneLanguageOption("bn", "🇧🇩", "Bengali", "বাংলা"),
        VeluneLanguageOption("ur", "🇵🇰", "Urdu", "اردو"),
        VeluneLanguageOption("ta", "🇮🇳", "Tamil", "தமிழ்"),
        VeluneLanguageOption("te", "🇮🇳", "Telugu", "తెలుగు"),
        VeluneLanguageOption("mr", "🇮🇳", "Marathi", "मराठी"),
        VeluneLanguageOption("gu", "🇮🇳", "Gujarati", "ગુજરાતી"),
        VeluneLanguageOption("id", "🇮🇩", "Indonesian", "Bahasa Indonesia"),
        VeluneLanguageOption("ms", "🇲🇾", "Malay", "Bahasa Melayu"),
        VeluneLanguageOption("vi", "🇻🇳", "Vietnamese", "Tiếng Việt"),
        VeluneLanguageOption("th", "🇹🇭", "Thai", "ไทย"),
        VeluneLanguageOption("fil", "🇵🇭", "Filipino", "Filipino"),
        VeluneLanguageOption("he", "🇮🇱", "Hebrew", "עברית")
    )

    const val BRAZILIAN_PORTUGUESE = "pt-BR"

    val selectableLanguages: List<VeluneLanguageOption> = languages.flatMap { language ->
        if (language.code == "pt") {
            listOf(language, VeluneLanguageOption(BRAZILIAN_PORTUGUESE, "🇧🇷", "Portuguese (Brazil)", "Português (Brasil)"))
        } else {
            listOf(language)
        }
    }

    private val supportedCodes = selectableLanguages.map { it.code }.toSet()
    private val androidRegionQualifier = Regex("^([A-Za-z]{2,3})-r([A-Za-z]{2})$")
    private val rtlCodes = setOf("ar", "fa", "he", "ur")
    private val traditionalChineseRegions = setOf("TW", "HK", "MO")

    fun normalize(code: String): String {
        if (code in supportedCodes) return code
        val rawTag = androidRegionQualifier.replace(code.trim().replace('_', '-'), "$1-$2")
        if (rawTag.isBlank()) return "en"
        val locale = Locale.forLanguageTag(rawTag)
        val language = when (locale.language.lowercase(Locale.ROOT)) {
            "in" -> "id"
            "tl" -> "fil"
            "iw" -> "he"
            else -> locale.language.lowercase(Locale.ROOT)
        }
        val canonical = when {
            language == "zh" && (
                locale.script.equals("Hant", ignoreCase = true) ||
                    locale.country.uppercase(Locale.ROOT) in traditionalChineseRegions
            ) -> "zh-Hant"
            language == "zh" -> "zh"
            language == "pt" && locale.country.equals("BR", ignoreCase = true) -> BRAZILIAN_PORTUGUESE
            else -> language
        }
        return if (canonical in supportedCodes) canonical else "en"
    }

    fun translationCode(code: String): String {
        val normalized = normalize(code)
        return if (normalized == BRAZILIAN_PORTUGUESE) "pt" else normalized
    }

    fun deviceDefault(): String = normalize(Locale.getDefault().toLanguageTag())

    fun displayName(code: String): String {
        val language = selectableLanguages.firstOrNull { it.code == normalize(code) }
        return language?.let { "${it.flag} ${it.nativeName}" } ?: "🇬🇧 English"
    }

    fun isRtl(code: String): Boolean = normalize(code) in rtlCodes
}
