package com.velune.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velune.app.data.ArtworkPalette
import com.velune.app.data.ArtworkPaletteCache
import com.velune.app.domain.*
import com.velune.app.ui.artwork.rememberArtworkPalette
import com.velune.app.ui.preferredPlayerArtworkUrl
import com.materialkolor.hct.Hct

internal const val PrismPaletteId = "velune_prism"
internal const val TorquePaletteId = "velune_torque"
val VeluneIsTorque: Boolean get() = VeluneActivePalette.id == TorquePaletteId
val VeluneIsPrism: Boolean get() = VeluneActivePalette.id == PrismPaletteId || VeluneIsTorque || VeluneIsIvory || VeluneIsSpotify || VeluneIsAppleMusic || VeluneIsYouTubeMusic || VeluneIsQobuz || VeluneIsAtelier || VeluneIsMono
internal val VeluneSkinManagesLayout: Boolean get() = VeluneIsNocturne || VeluneIsPrism
internal val VeluneIsDefaultSkin: Boolean get() = !VeluneSkinManagesLayout
internal val VeluneSkinLabel: String get() = VeluneActivePalette.label
internal var activePrismSettings by mutableStateOf(PrismSettings())
    private set
internal var activeTorqueSettings by mutableStateOf(TorqueSettings())
    private set

internal object PrismDesign {
    val artworkCorner: Dp get() = if (VeluneIsTorque) 0.dp else if (VeluneIsMono) MonoDesign.artCorner else if (VeluneIsAtelier) AtelierDesign.sleeveCorner else if (VeluneIsQobuz) QobuzDesign.playerArtworkCorner else if (VeluneIsYouTubeMusic) YouTubeMusicDesign.playerArtworkCorner else if (VeluneIsAppleMusic) AppleMusicDesign.cornerL else if (VeluneIsSpotify) SpotifyDesign.cornerSmall else if (VeluneIsIvory) IvoryDesign.coverCorner else 18.dp
    val tileCorner: Dp get() = if (VeluneIsTorque) 2.dp else if (VeluneIsMono) MonoDesign.cardCorner else if (VeluneIsAtelier) AtelierDesign.cardCorner else if (VeluneIsQobuz) QobuzDesign.cardCorner else if (VeluneIsYouTubeMusic) YouTubeMusicDesign.cardCorner else if (VeluneIsAppleMusic) AppleMusicDesign.cornerL else if (VeluneIsSpotify) SpotifyDesign.cornerSmall else if (VeluneIsIvory) IvoryDesign.tileCorner else 12.dp
    val surfaceCorner: Dp get() = if (VeluneIsTorque) 2.dp else if (VeluneIsMono) MonoDesign.panelCorner else if (VeluneIsAtelier) AtelierDesign.panelCorner else if (VeluneIsQobuz) QobuzDesign.welcomeCorner else if (VeluneIsYouTubeMusic) YouTubeMusicDesign.tileCorner else if (VeluneIsAppleMusic) AppleMusicDesign.cornerXl else if (VeluneIsSpotify) SpotifyDesign.cornerLarge else if (VeluneIsIvory) IvoryDesign.surfaceCorner else 20.dp
    val controlCorner: Dp get() = if (VeluneIsTorque) 2.dp else if (VeluneIsMono) MonoDesign.pillCorner else if (VeluneIsAtelier) AtelierDesign.capsuleCorner else if (VeluneIsQobuz) QobuzDesign.cardCorner else if (VeluneIsYouTubeMusic) YouTubeMusicDesign.chipCorner else if (VeluneIsAppleMusic) AppleMusicDesign.cornerL else if (VeluneIsSpotify) SpotifyDesign.corner else if (VeluneIsIvory) IvoryDesign.controlCorner else 14.dp
    val gutter = 24.dp
    val rowHeight = 64.dp
    val iconTile = 44.dp
    val hairline = 1.dp
    val seekbarHeight: Dp get() = if (VeluneIsTorque) 3.dp else if (VeluneIsMono) MonoDesign.playerSeek else if (VeluneIsAtelier) AtelierDesign.playerSeek else if (VeluneIsIvory || VeluneIsSpotify || VeluneIsAppleMusic) 4.dp else if (VeluneIsYouTubeMusic) 2.dp else if (VeluneIsQobuz) QobuzDesign.playerSeek else 6.dp

    fun cut(corner: Dp): Shape =
        if (VeluneIsTorque) CutCornerShape(bottomEnd = 12.dp)
        else if (VeluneIsIvory || VeluneIsSpotify || VeluneIsAppleMusic || VeluneIsYouTubeMusic || VeluneIsQobuz || VeluneIsAtelier || VeluneIsMono) RoundedCornerShape(corner)
        else RoundedCornerShape(topStart = corner, topEnd = corner, bottomEnd = corner / 3, bottomStart = corner)
}

internal object PrismAccent {
    private val nightStart = Color(0xFFF03A62)
    private val nightEnd = Color(0xFFD13FC0)
    private val lightStart = Color(0xFFC41E4C)
    private val lightEnd = Color(0xFF9F2594)

    fun gradient(light: Boolean = VeluneActivePalette.isLight): Brush = when {
        VeluneIsTorque || VeluneIsSpotify || VeluneIsAppleMusic || VeluneIsYouTubeMusic || VeluneIsQobuz || VeluneIsAtelier || VeluneIsMono -> SolidColor(VeluneActivePalette.blue)
        VeluneIsIvory -> SolidColor(IvoryDesign.ink)
        light -> Brush.horizontalGradient(listOf(lightStart, lightEnd))
        else -> Brush.horizontalGradient(listOf(nightStart, nightEnd))
    }

    fun wash(light: Boolean): Color = when {
        VeluneIsTorque || VeluneIsIvory || VeluneIsSpotify || VeluneIsAppleMusic || VeluneIsYouTubeMusic || VeluneIsQobuz || VeluneIsAtelier || VeluneIsMono -> Color.Transparent
        light -> lightStart.copy(alpha = 0.07f)
        else -> nightStart.copy(alpha = 0.16f)
    }

    val Tint: Color get() = VeluneCyan.copy(alpha = if (VeluneActivePalette.isLight) 0.10f else 0.16f)
    val Hairline: Color get() = VeluneText.copy(alpha = if (VeluneActivePalette.isLight) 0.10f else 0.08f)
}

private val PrismRoundShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp), small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(14.dp), large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val TorqueShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp), small = RoundedCornerShape(2.dp),
    medium = RoundedCornerShape(2.dp), large = RoundedCornerShape(4.dp),
    extraLarge = RoundedCornerShape(4.dp)
)

internal val PrismShapes: Shapes get() = if (VeluneIsTorque) TorqueShapes else if (VeluneIsSpotify) SpotifyShapes else if (VeluneIsAppleMusic) AppleMusicShapes else if (VeluneIsYouTubeMusic) YouTubeMusicShapes else if (VeluneIsQobuz) QobuzShapes else if (VeluneIsAtelier) AtelierShapes else if (VeluneIsMono) MonoShapes else if (VeluneIsIvory) IvoryShapes else PrismRoundShapes

internal val PrismTypography = veluneTypographyFor(VeluneFontPreset.Outfit).let { base ->
    base.copy(
        displaySmall = base.displaySmall.copy(fontWeight = FontWeight.Normal, letterSpacing = (-1.2).sp),
        headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.Normal, letterSpacing = (-1.0).sp),
        headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.Normal, letterSpacing = (-0.6).sp),
        headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.Normal, letterSpacing = (-0.4).sp),
        titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Medium, letterSpacing = (-0.3).sp),
        titleMedium = base.titleMedium.copy(fontWeight = FontWeight.Medium),
        titleSmall = base.titleSmall.copy(fontWeight = FontWeight.Medium),
        labelSmall = base.labelSmall.copy(letterSpacing = 0.6.sp)
    )
}

internal fun prismPalette(settings: PrismSettings = PrismSettings(), systemDark: Boolean = true): VelunePalette {
    val light = settings.appearance == PrismAppearance.Light ||
        settings.appearance == PrismAppearance.Automatic && !systemDark
    return VeluneThemes.cosmic.copy(
        id = PrismPaletteId, label = "Prism", emoji = "◈", isLight = light,
        followsCover = false, followsMood = false,
        black = prismColor(light, 0xFFF7F6F8, 0xFF000000),
        ink = prismColor(light, 0xFFFFFFFF, 0xFF0B0B0D),
        panel = prismColor(light, 0xFFFFFFFF, 0xFF131316),
        panelSoft = prismColor(light, 0xFFEEECF0, 0xFF1C1C20),
        cyan = prismColor(light, 0xFFC2185E, 0xFFF2367F),
        blue = prismColor(light, 0xFFC41E4C, 0xFFF03A62),
        violet = prismColor(light, 0xFF9F2594, 0xFFD13FC0),
        pink = prismColor(light, 0xFFB0246E, 0xFFF76AA6),
        orange = prismColor(light, 0xFF9F2594, 0xFFD13FC0),
        text = prismColor(light, 0xFF151418, 0xFFF6F5F7),
        muted = prismColor(light, 0xFF5D5963, 0xFFA7A4AC),
        outline = prismColor(light, 0xFFDAD7DE, 0xFF2B2B31)
    )
}

private fun prismColor(light: Boolean, day: Long, night: Long): Color = Color(if (light) day else night)

internal const val TorqueRed = 0xFFE8322D.toInt()

internal fun torquePalette(settings: TorqueSettings = TorqueSettings(), coverSeed: Int? = null): VelunePalette {
    val seed = if (settings.accent == TorqueAccent.Cover) coverSeed ?: TorqueRed else TorqueRed
    val source = Hct.fromInt(seed)
    val chroma = if (seed == TorqueRed) source.chroma else source.chroma.coerceAtLeast(36.0)
    fun tone(value: Double, maxChroma: Double) = Color(Hct.from(source.hue, chroma.coerceAtMost(maxChroma), value).toInt())
    val band = if (seed == TorqueRed) Color(TorqueRed) else tone(46.0, 64.0)
    return VeluneThemes.cosmic.copy(
        id = TorquePaletteId, label = "Torque", emoji = "◢", isLight = false,
        followsCover = false, followsMood = false,
        black = Color(0xFF111111), ink = Color(0xFF161616),
        panel = Color(0xFF1D1D1D), panelSoft = Color(0xFF272727),
        cyan = tone(66.0, 72.0), blue = band, violet = tone(34.0, 56.0),
        pink = tone(74.0, 60.0), orange = band,
        text = Color(0xFFF4F4F4), muted = Color(0xFFA9A9A9), outline = Color(0xFF333333)
    )
}

@Composable
internal fun PrismThemeEffect(settings: VeluneInterfaceSettings) {
    val prism = settings.prism
    val systemDark = isSystemInDarkTheme()
    val palette = remember(prism, systemDark) { prismPalette(prism, systemDark) }
    SideEffect {
        activePrismSettings = prism
        VeluneThemeController.applyPrism(palette)
    }
}

@Composable
internal fun TorqueThemeEffect(settings: VeluneInterfaceSettings, track: Track?) {
    val torque = settings.torque
    val key = remember(track?.id, track?.thumbnailUrl, track?.largeThumbnailUrl) {
        track?.let { ArtworkPaletteCache.key(it.id, it.thumbnailUrl, it.largeThumbnailUrl) }.orEmpty()
    }
    val fallback = remember { ArtworkPalette(TorqueRed, TorqueRed) }
    val cover by rememberArtworkPalette(
        paletteKey = if (torque.accent == TorqueAccent.Cover) key else "",
        artworkUrl = track?.let(::preferredPlayerArtworkUrl).orEmpty(),
        fallback = fallback,
        retainPreviousUntilLoaded = true
    )
    val palette = remember(torque, cover) { torquePalette(torque, cover.start.takeIf { it != TorqueRed }) }
    SideEffect {
        activeTorqueSettings = torque
        VeluneThemeController.applyPrism(palette)
    }
}

internal fun prismMiniSettings(saved: VeluneMiniPlayerStudioSettings): VeluneMiniPlayerStudioSettings {
    if (VeluneIsSpotify) return spotifyMiniSettings(saved)
    if (VeluneIsAppleMusic) return appleMusicMiniSettings(saved)
    if (VeluneIsYouTubeMusic) return youTubeMusicMiniSettings(saved)
    if (VeluneIsQobuz) return qobuzMiniSettings(saved)
    if (VeluneIsAtelier) return atelierMiniSettings(saved)
    if (VeluneIsMono) return monoMiniSettings(saved)
    val torque = VeluneIsTorque
    val tuning = VeluneMiniPlayerStudioSettings.spec(MiniPlayerStyle.Floating).defaults.copy(
        cornerDp = if (torque) 2 else if (VeluneIsIvory) 26 else 20, heightDp = 64, artworkDp = 46, shadow = 0, glow = 0,
        artworkShape = if (torque) MiniArtworkShape.Square else MiniArtworkShape.Rounded, progress = MiniProgressStyle.Line,
        buttons = if (torque) MiniButtonStyle.Outlined else MiniButtonStyle.Filled, colorMode = MiniColorMode.Theme,
        background = MiniBackground.Solid, motion = MiniMotion.Normal,
        controls = saved.activeTuning().controls, showClose = saved.activeTuning().showClose
    )
    return saved.copy(style = MiniPlayerStyle.Floating, tunings = saved.tunings + (MiniPlayerStyle.Floating to tuning))
}

private fun spotifyMiniSettings(saved: VeluneMiniPlayerStudioSettings): VeluneMiniPlayerStudioSettings {
    val tuning = VeluneMiniPlayerStudioSettings.spec(MiniPlayerStyle.Floating).defaults.copy(
        cornerDp = 8, heightDp = 56, insetDp = 8, artworkDp = 40, shadow = 0, glow = 0,
        artworkShape = MiniArtworkShape.Rounded, progress = MiniProgressStyle.Line,
        buttons = MiniButtonStyle.Plain, colorMode = MiniColorMode.Artwork,
        background = MiniBackground.Solid, motion = MiniMotion.Normal,
        controls = saved.activeTuning().controls, showClose = saved.activeTuning().showClose
    )
    return saved.copy(style = MiniPlayerStyle.Floating, tunings = saved.tunings + (MiniPlayerStyle.Floating to tuning))
}

private fun appleMusicMiniSettings(saved: VeluneMiniPlayerStudioSettings): VeluneMiniPlayerStudioSettings {
    val tuning = VeluneMiniPlayerStudioSettings.spec(MiniPlayerStyle.Floating).defaults.copy(
        cornerDp = 24, heightDp = 48, insetDp = 20, artworkDp = 30, shadow = 0, glow = 0,
        artworkShape = MiniArtworkShape.Rounded, progress = MiniProgressStyle.Hidden,
        buttons = MiniButtonStyle.Plain, colorMode = MiniColorMode.Theme,
        background = MiniBackground.Solid, motion = MiniMotion.Normal,
        controls = saved.activeTuning().controls, showClose = saved.activeTuning().showClose
    )
    return saved.copy(style = MiniPlayerStyle.Floating, tunings = saved.tunings + (MiniPlayerStyle.Floating to tuning))
}

private fun qobuzMiniSettings(saved: VeluneMiniPlayerStudioSettings): VeluneMiniPlayerStudioSettings {
    val tuning = VeluneMiniPlayerStudioSettings.spec(MiniPlayerStyle.Floating).defaults.copy(
        cornerDp = QobuzDesign.miniCorner.value.toInt(), heightDp = QobuzDesign.miniHeight.value.toInt(),
        insetDp = QobuzDesign.miniMargin.value.toInt(), artworkDp = QobuzDesign.miniArtwork.value.toInt(), shadow = 0, glow = 0,
        artworkShape = MiniArtworkShape.Rounded, progress = MiniProgressStyle.Line,
        buttons = MiniButtonStyle.Plain, colorMode = MiniColorMode.Theme,
        background = MiniBackground.Solid, motion = MiniMotion.Normal,
        controls = saved.activeTuning().controls, showClose = false
    )
    return saved.copy(style = MiniPlayerStyle.Floating, tunings = saved.tunings + (MiniPlayerStyle.Floating to tuning))
}

private fun atelierMiniSettings(saved: VeluneMiniPlayerStudioSettings): VeluneMiniPlayerStudioSettings {
    val tuning = VeluneMiniPlayerStudioSettings.spec(MiniPlayerStyle.Floating).defaults.copy(
        cornerDp = 18, heightDp = AtelierDesign.miniHeight.value.toInt(), shadow = 0, glow = 0,
        insetDp = AtelierDesign.miniMargin.value.toInt(), artworkDp = AtelierDesign.miniArtwork.value.toInt(),
        artworkShape = MiniArtworkShape.Rounded, progress = MiniProgressStyle.Line,
        buttons = MiniButtonStyle.Plain, colorMode = MiniColorMode.Theme,
        background = MiniBackground.Solid, motion = MiniMotion.Normal,
        controls = saved.activeTuning().controls, showClose = false
    )
    return saved.copy(style = MiniPlayerStyle.Floating, tunings = saved.tunings + (MiniPlayerStyle.Floating to tuning))
}

private fun monoMiniSettings(saved: VeluneMiniPlayerStudioSettings): VeluneMiniPlayerStudioSettings {
    val tuning = VeluneMiniPlayerStudioSettings.spec(MiniPlayerStyle.Floating).defaults.copy(
        cornerDp = MonoDesign.panelCorner.value.toInt(), heightDp = MonoDesign.miniHeight.value.toInt(), shadow = 0, glow = 0,
        insetDp = MonoDesign.miniMargin.value.toInt(), artworkDp = MonoDesign.miniArtwork.value.toInt(),
        artworkShape = MiniArtworkShape.Rounded, progress = MiniProgressStyle.Line,
        buttons = MiniButtonStyle.Filled, colorMode = MiniColorMode.Theme,
        background = MiniBackground.Solid, motion = MiniMotion.Normal,
        controls = saved.activeTuning().controls, showClose = false
    )
    return saved.copy(style = MiniPlayerStyle.Floating, tunings = saved.tunings + (MiniPlayerStyle.Floating to tuning))
}

private fun youTubeMusicMiniSettings(saved: VeluneMiniPlayerStudioSettings): VeluneMiniPlayerStudioSettings {
    val tuning = VeluneMiniPlayerStudioSettings.spec(MiniPlayerStyle.YtMusic).defaults.copy(
        cornerDp = 0, heightDp = YouTubeMusicDesign.miniHeight.value.toInt(), insetDp = 0,
        artworkDp = YouTubeMusicDesign.miniThumb.value.toInt(), shadow = 0, glow = 0,
        artworkShape = MiniArtworkShape.Square, progress = MiniProgressStyle.Line,
        buttons = MiniButtonStyle.Plain, colorMode = MiniColorMode.Theme,
        background = MiniBackground.Solid, motion = MiniMotion.Normal,
        controls = MiniControlSet.Essential, showClose = false
    )
    return saved.copy(style = MiniPlayerStyle.YtMusic, tunings = saved.tunings + (MiniPlayerStyle.YtMusic to tuning))
}

internal fun skinMiniPlayerCorner(tuning: MiniPlayerTuning): Dp =
    when {
        VeluneIsYouTubeMusic -> 0.dp
        VeluneIsQobuz -> QobuzDesign.miniCorner
        VeluneIsAtelier -> 18.dp
        VeluneIsMono -> MonoDesign.panelCorner
        VeluneIsTorque -> 2.dp
        VeluneIsIvory -> 26.dp
        VeluneIsSpotify -> SpotifyDesign.cornerLarge
        VeluneIsAppleMusic -> AppleMusicDesign.miniHeight / 2
        VeluneIsNocturne -> 10.dp
        else -> tuning.cornerDp.dp
    }

internal fun prismNavSettings(saved: VeluneNavigationStudioSettings): VeluneNavigationStudioSettings {
    val tuning = saved.activeTuning().copy(
        cornerDp = if (VeluneIsTorque) 0 else 24, heightDp = 64, indicator = NavIndicator.Pill,
        background = NavBackground.Solid, colorSource = NavColorSource.Theme,
        surfaceTone = NavSurfaceTone.Auto, motion = NavMotion.Minimal,
        opacity = 96, inactiveAlpha = 100, labels = NavLabelMode.Always
    )
    val style = if (VeluneIsMono) NavStyle.LiquidCapsule else NavStyle.FloatingDock
    return saved.copy(style = style, tunings = saved.tunings + (style to tuning))
}

internal fun skinNavigationSettings(saved: VeluneNavigationStudioSettings): VeluneNavigationStudioSettings = when {
    VeluneIsNocturne -> nocturneNavSettings(saved)
    VeluneIsPrism -> prismNavSettings(saved)
    else -> saved
}

internal fun skinMiniSettings(saved: VeluneMiniPlayerStudioSettings): VeluneMiniPlayerStudioSettings {
    return when {
        VeluneIsNocturne -> nocturneMiniSettings(saved)
        VeluneIsPrism -> prismMiniSettings(saved)
        else -> saved
    }
}
