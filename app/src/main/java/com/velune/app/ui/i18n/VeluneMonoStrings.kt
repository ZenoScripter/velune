package com.velune.app.ui.i18n

internal data class MonoCopy(
    val skinBody: String
)

internal object VeluneMonoStrings {
    fun forCode(code: String): MonoCopy =
        VeluneL10n.app(code).memo("mono") { p ->
            MonoCopy(
                skinBody = p["mono_skin_body"]
            )
        }
}
