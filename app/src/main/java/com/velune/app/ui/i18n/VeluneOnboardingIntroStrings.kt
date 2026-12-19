package com.velune.app.ui.i18n

internal data class OnboardingIntroDiscoveryCopy(val title: String, val body: String)

internal object VeluneOnboardingIntroStrings {
    fun forCode(code: String): OnboardingIntroDiscoveryCopy =
        VeluneL10n.app(code).memo("onboarding_intro") { p ->
            OnboardingIntroDiscoveryCopy(
                title = p["onboarding_intro_title"],
                body = p["onboarding_intro_body"]
            )
        }
}
