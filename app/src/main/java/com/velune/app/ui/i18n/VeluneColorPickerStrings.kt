package com.velune.app.ui.i18n

enum class ColorPickerText {
    OpenPicker,
    Title,
    Subtitle,
    PaletteLabel,
    HueLabel,
    SaturationLabel,
    BrightnessLabel,
    PresetsLabel,
    HexLabel,
    HexInvalid,
    SavedColor,
    SelectedColor,
    FineTune,
    Apply,
    Cancel
}

class ColorPickerCopy internal constructor(private val texts: Map<ColorPickerText, String>) {
    operator fun get(key: ColorPickerText): String = texts.getValue(key)
}

internal val VeluneStrings.colorPickerCopy: ColorPickerCopy
    get() = VeluneL10n.app(code).memo("color_picker") { p ->
        ColorPickerCopy(ColorPickerText.entries.associateWith { p[VeluneL10n.camelToXmlKey("color_picker", it.name)] })
    }

internal fun colorPickerLocalizationCodes(): Set<String> = VeluneL10n.appLocales()

internal fun colorPickerCompleteLocalizationCodes(): Set<String> = VeluneL10n.appLocales()
