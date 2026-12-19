package com.velune.app.ui.i18n

internal fun settingsFooterLegalInformation(code: String): String =
    VeluneL10n.app(code)["settings_footer_legal_information"]

internal fun settingsFooterLocalizationCodes(): Set<String> = VeluneL10n.appLocales()

internal fun settingsFooterExitApplication(code: String): String =
    VeluneL10n.app(code)["settings_footer_exit_application"]
