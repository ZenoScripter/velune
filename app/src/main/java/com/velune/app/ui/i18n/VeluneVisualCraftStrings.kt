package com.velune.app.ui.i18n

enum class VisualCraftText {
    ArtworkCrop, ArtworkCropSubtitle, CropCenter, CropSmart, CropSmartNoZoom,
    ShareStory, StoryTitle, StoryPreview, StoryEyebrow,
    TemplateAura, TemplateVinyl, TemplatePoster, TemplateGlass,
    ToneArtwork, ToneMidnight, ShowProgress, ShowBrand,
    ShareImage, SaveImage, Saved, Preparing, Failed,
    WallpaperColorsUnavailable,
    StartupAnimation, StartupAnimationSubtitle,
    ListAnimation, ListAnimationSubtitle, ListAnimationDefault, ListAnimationNone, ListAnimationScale,
    ListAnimationFade, ListAnimationRise, ListAnimationFromLeft, ListAnimationFromRight, ListAnimationReverseScale,
    ListAnimationOnlyFirst, ListAnimationOnlyFirstSubtitle
}

class VisualCraftCopy internal constructor(private val texts: Map<VisualCraftText, String>) {

    operator fun get(key: VisualCraftText): String = texts.getValue(key)

}

internal val VeluneStrings.visualCraftCopy: VisualCraftCopy
    get() = VeluneL10n.app(code).memo("visual_craft") { p ->
        VisualCraftCopy(VisualCraftText.entries.associateWith { p[VeluneL10n.camelToXmlKey("visual_craft", it.name)] })
    }

internal fun visualCraftIncompleteLocalizationCodes(): Set<String> = emptySet()

internal fun visualCraftLocalizationCodes(): Set<String> = VeluneL10n.appLocales()
