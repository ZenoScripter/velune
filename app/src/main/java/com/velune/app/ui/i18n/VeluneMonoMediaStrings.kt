package com.velune.app.ui.i18n

internal data class MonoMediaCopy(
    val explicit: String,
    val aboutShow: String
)

internal object VeluneMonoMediaStrings {
    fun forCode(code: String): MonoMediaCopy =
        VeluneL10n.app(code).memo("mono_media") { p ->
            MonoMediaCopy(
                explicit = p["mono_media_explicit"],
                aboutShow = p["mono_media_about_show"]
            )
        }
}
