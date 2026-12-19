package com.velune.app.ui.i18n

enum class WidgetStudioText {
    Title, Subtitle, Intro, YourWidgets, YourWidgetsHint, NoWidgets, OriginalName, OriginalDesc, AddWidgets,
    AddWidgetsHint, AddToHome, AddUnsupported, Edit, Style, StyleHint, Colors, ColorsHint, Artwork, Controls,
    ControlsHint, Restore, Done, LiveHint, Selected, Locked,
    StyleExpressive, StyleMinimal, StyleArtworkFocus, StyleArtworkControls, StyleVinyl, StyleImmersive,
    PaletteArtwork, PaletteMaterialYou, PaletteVelune, PaletteLight, PaletteDark, PaletteCustom, MaterialYouUnavailable,
    ArtworkNormal, ArtworkLarge, ArtworkFullBleed, ArtworkCircular,
    ControlLike, ControlPrevious, ControlShuffle, ControlRepeat, ControlProgress, ControlLyrics, ControlQueue,
    ControlFlow, ControlDownloads, Back, Custom,
    DescMini, DescSlim, DescExpressive, DescHero, DescImmersive, DescVinyl, DescQuick,
    ProgressRefresh, ProgressRefreshHint, RefreshSaver, RefreshBalanced, RefreshSmooth
}

class WidgetStudioCopy internal constructor(private val texts: Map<WidgetStudioText, String>) {

    operator fun get(key: WidgetStudioText): String = texts.getValue(key)

}

internal val VeluneStrings.widgetStudioCopy: WidgetStudioCopy
    get() = VeluneL10n.app(code).memo("widget_studio") { p ->
        WidgetStudioCopy(WidgetStudioText.entries.associateWith { p[VeluneL10n.camelToXmlKey("widget_studio", it.name)] })
    }

internal fun widgetStudioIncompleteLocalizationCodes(): Set<String> = emptySet()

internal fun widgetStudioLocalizationCodes(): Set<String> = VeluneL10n.appLocales()
