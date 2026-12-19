package com.velune.app.ui.i18n

import com.velune.app.domain.VeluneAppIcon
import com.velune.app.domain.VeluneAppIconFamily

enum class IconStudioText {
    Title, Intro, Back, Preview, InUse, Apply, Applying, Applied, Failed, Selected,
    Signature, SignatureHint, Minimal, MinimalHint, Tones, TonesHint, LauncherNote, ThemedNote,
    NameAurora, NameMidnight, NameDaylight, NameOnyx, NamePorcelain, NameGraphite,
    NameOcean, NameForest, NameEmber, NameRose, NameViolet, NameGold
}

class IconStudioCopy internal constructor(private val texts: Map<IconStudioText, String>) {

    operator fun get(key: IconStudioText): String = texts.getValue(key)

    fun name(icon: VeluneAppIcon): String = get(
        when (icon) {
            VeluneAppIcon.Aurora -> IconStudioText.NameAurora
            VeluneAppIcon.Midnight -> IconStudioText.NameMidnight
            VeluneAppIcon.Daylight -> IconStudioText.NameDaylight
            VeluneAppIcon.Onyx -> IconStudioText.NameOnyx
            VeluneAppIcon.Porcelain -> IconStudioText.NamePorcelain
            VeluneAppIcon.Graphite -> IconStudioText.NameGraphite
            VeluneAppIcon.Ocean -> IconStudioText.NameOcean
            VeluneAppIcon.Forest -> IconStudioText.NameForest
            VeluneAppIcon.Ember -> IconStudioText.NameEmber
            VeluneAppIcon.Rose -> IconStudioText.NameRose
            VeluneAppIcon.Violet -> IconStudioText.NameViolet
            VeluneAppIcon.Gold -> IconStudioText.NameGold
        }
    )

    fun family(family: VeluneAppIconFamily): String = get(
        when (family) {
            VeluneAppIconFamily.Signature -> IconStudioText.Signature
            VeluneAppIconFamily.Minimal -> IconStudioText.Minimal
            VeluneAppIconFamily.Tones -> IconStudioText.Tones
        }
    )

    fun familyHint(family: VeluneAppIconFamily): String = get(
        when (family) {
            VeluneAppIconFamily.Signature -> IconStudioText.SignatureHint
            VeluneAppIconFamily.Minimal -> IconStudioText.MinimalHint
            VeluneAppIconFamily.Tones -> IconStudioText.TonesHint
        }
    )
}

internal val VeluneStrings.iconStudioCopy: IconStudioCopy
    get() = VeluneL10n.app(code).memo("icon_studio") { p ->
        IconStudioCopy(IconStudioText.entries.associateWith { p[VeluneL10n.camelToXmlKey("icon_studio", it.name)] })
    }
