package com.velune.app.ui.i18n

object HeadphoneAudioStrings {
    fun title(languageCode: String): String = VeluneL10n.app(languageCode)["headphone_audio_title"]

    fun subtitle(languageCode: String): String = VeluneL10n.app(languageCode)["headphone_audio_subtitle"]

    fun localizationCodes(): Set<String> = VeluneL10n.appLocales()
}
