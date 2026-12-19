package com.velune.app.ui.i18n

internal data class DailyTop100Copy(
    val title: String,
    val subtitle: String,
    val global: String,
    val failed: String,
    val retry: String
)

internal fun dailyTop100Copy(code: String): DailyTop100Copy =
    VeluneL10n.app(code).memo("daily_top100") { p ->
        DailyTop100Copy(
            title = p["daily_top100_title"],
            subtitle = p["daily_top100_subtitle"],
            global = p["daily_top100_global"],
            failed = p["daily_top100_failed"],
            retry = p["daily_top100_retry"]
        )
    }

internal fun dailyTop100LocalizationCodes(): Set<String> = VeluneL10n.appLocales()

internal fun dailyTop100Mark(code: String): String = VeluneL10n.app(code)["daily_top100_mark"]
