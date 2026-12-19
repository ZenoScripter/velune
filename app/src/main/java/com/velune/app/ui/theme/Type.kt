package com.velune.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.velune.app.R
import com.velune.app.domain.VeluneFontPreset

private val googleFontsProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

private fun googleFontFamily(name: String): FontFamily = FontFamily(
    Font(googleFont = GoogleFont(name), fontProvider = googleFontsProvider)
)

val OutfitFont: FontFamily = googleFontFamily("Outfit")
private val InterFont: FontFamily = googleFontFamily("Inter")
private val ManropeFont: FontFamily = googleFontFamily("Manrope")
private val PoppinsFont: FontFamily = googleFontFamily("Poppins")
private val MontserratFont: FontFamily = googleFontFamily("Montserrat")
private val NunitoFont: FontFamily = googleFontFamily("Nunito")
private val RobotoFont: FontFamily = googleFontFamily("Roboto")

internal val SpotifyFont: FontFamily = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.Bold, FontWeight.Black).map { weight ->
        Font(googleFont = GoogleFont("Figtree"), fontProvider = googleFontsProvider, weight = weight)
    }
)

internal val AppleMusicFont: FontFamily = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map { weight ->
        Font(googleFont = GoogleFont("Inter"), fontProvider = googleFontsProvider, weight = weight)
    }
)

internal val AtelierFont: FontFamily = FontFamily(
    listOf(FontWeight.Light, FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold).map { weight ->
        Font(googleFont = GoogleFont("Sora"), fontProvider = googleFontsProvider, weight = weight)
    }
)

internal val MonoFont: FontFamily = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map { weight ->
        Font(googleFont = GoogleFont("Geist"), fontProvider = googleFontsProvider, weight = weight)
    }
)

internal val MonoCodeFont: FontFamily = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium).map { weight ->
        Font(googleFont = GoogleFont("Geist Mono"), fontProvider = googleFontsProvider, weight = weight)
    }
)

internal val QobuzFont: FontFamily = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map { weight ->
        Font(googleFont = GoogleFont("Albert Sans"), fontProvider = googleFontsProvider, weight = weight)
    }
)

private val defaultTypography = Typography()

private val VeluneLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

private val VelunePlatformTextStyle = PlatformTextStyle(includeFontPadding = false)

private fun TextStyle.veluneRhythm(
    fontFamily: FontFamily,
    fontWeight: FontWeight? = null,
    letterSpacing: androidx.compose.ui.unit.TextUnit = this.letterSpacing,
    retuneLineHeight: Boolean = true
): TextStyle = copy(
    fontFamily = fontFamily,
    fontWeight = fontWeight ?: this.fontWeight,
    letterSpacing = letterSpacing,
    lineHeight = if (retuneLineHeight && fontSize.isSp) {
        VeluneTypeRhythm.lineHeight(fontSize)
    } else {
        lineHeight
    },
    lineHeightStyle = VeluneLineHeightStyle,
    platformStyle = VelunePlatformTextStyle
)

internal fun typographyForFamily(fontFamily: FontFamily): Typography = Typography(
    displayLarge = defaultTypography.displayLarge.veluneRhythm(fontFamily, FontWeight.Bold, (-0.25).sp, retuneLineHeight = false),
    displayMedium = defaultTypography.displayMedium.veluneRhythm(fontFamily, FontWeight.Bold, (-0.2).sp, retuneLineHeight = false),
    displaySmall = defaultTypography.displaySmall.veluneRhythm(fontFamily, FontWeight.Bold, (-0.15).sp, retuneLineHeight = false),
    headlineLarge = defaultTypography.headlineLarge.veluneRhythm(fontFamily, FontWeight.Bold, (-0.15).sp, retuneLineHeight = false),
    headlineMedium = defaultTypography.headlineMedium.veluneRhythm(fontFamily, FontWeight.Bold, (-0.1).sp, retuneLineHeight = false),
    headlineSmall = defaultTypography.headlineSmall.veluneRhythm(fontFamily, FontWeight.SemiBold, 0.sp, retuneLineHeight = false),
    titleLarge = defaultTypography.titleLarge.veluneRhythm(fontFamily, FontWeight.SemiBold, 0.sp),
    titleMedium = defaultTypography.titleMedium.veluneRhythm(fontFamily, FontWeight.SemiBold),
    titleSmall = defaultTypography.titleSmall.veluneRhythm(fontFamily, FontWeight.SemiBold),
    bodyLarge = defaultTypography.bodyLarge.veluneRhythm(fontFamily),
    bodyMedium = defaultTypography.bodyMedium.veluneRhythm(fontFamily),
    bodySmall = defaultTypography.bodySmall.veluneRhythm(fontFamily),
    labelLarge = defaultTypography.labelLarge.veluneRhythm(fontFamily),
    labelMedium = defaultTypography.labelMedium.veluneRhythm(fontFamily),
    labelSmall = defaultTypography.labelSmall.veluneRhythm(fontFamily)
)

private val typographyByPreset: Map<VeluneFontPreset, Typography> = mapOf(
    VeluneFontPreset.Outfit to typographyForFamily(OutfitFont),
    VeluneFontPreset.Inter to typographyForFamily(InterFont),
    VeluneFontPreset.Manrope to typographyForFamily(ManropeFont),
    VeluneFontPreset.Poppins to typographyForFamily(PoppinsFont),
    VeluneFontPreset.Montserrat to typographyForFamily(MontserratFont),
    VeluneFontPreset.Nunito to typographyForFamily(NunitoFont),
    VeluneFontPreset.Roboto to typographyForFamily(RobotoFont),
    VeluneFontPreset.System to typographyForFamily(FontFamily.Default)
)

val VeluneTypography: Typography = typographyByPreset.getValue(VeluneFontPreset.Outfit)

internal fun veluneTypographyFor(preset: VeluneFontPreset): Typography =
    typographyByPreset[preset] ?: VeluneTypography

internal fun veluneFontFamilyFor(preset: VeluneFontPreset): FontFamily = when (preset) {
    VeluneFontPreset.Outfit -> OutfitFont
    VeluneFontPreset.Inter -> InterFont
    VeluneFontPreset.Manrope -> ManropeFont
    VeluneFontPreset.Poppins -> PoppinsFont
    VeluneFontPreset.Montserrat -> MontserratFont
    VeluneFontPreset.Nunito -> NunitoFont
    VeluneFontPreset.Roboto -> RobotoFont
    VeluneFontPreset.System -> FontFamily.Default
}
