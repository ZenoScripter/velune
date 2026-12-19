package com.velune.app.ui.jam

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.velune.app.ui.theme.AppleMusicDesign
import com.velune.app.ui.theme.AtelierDesign
import com.velune.app.ui.theme.IvoryDesign
import com.velune.app.ui.theme.VeluneBlack
import com.velune.app.ui.theme.VeluneCyan
import com.velune.app.ui.theme.VeluneGlassBorder
import com.velune.app.ui.theme.VeluneIsAppleMusic
import com.velune.app.ui.theme.VeluneIsAtelier
import com.velune.app.ui.theme.VeluneIsIvory
import com.velune.app.ui.theme.VeluneIsMono
import com.velune.app.ui.theme.VeluneIsNocturne
import com.velune.app.ui.theme.VeluneIsPrism
import com.velune.app.ui.theme.VeluneIsQobuz
import com.velune.app.ui.theme.VeluneIsSpotify
import com.velune.app.ui.theme.VeluneIsTorque
import com.velune.app.ui.theme.VeluneIsYouTubeMusic
import com.velune.app.ui.theme.VeluneMuted
import com.velune.app.ui.theme.VeluneOnAccent
import com.velune.app.ui.theme.VelunePanel
import com.velune.app.ui.theme.VelunePanelSoft
import com.velune.app.ui.theme.VeluneText
import com.velune.app.ui.theme.MonoDesign
import com.velune.app.ui.theme.Nocturne78Design
import com.velune.app.ui.theme.PrismDesign
import com.velune.app.ui.theme.QobuzDesign
import com.velune.app.ui.theme.SpotifyDesign
import com.velune.app.ui.theme.YouTubeMusicDesign

internal class JamLook(
    val skinned: Boolean,
    val background: Color,
    val card: Color,
    val border: Color,
    val cardShape: Shape,
    val rowShape: Shape,
    val selectedRow: Color,
    val accent: Color,
    val onAccent: Color,
    val mark: Color,
    val text: Color,
    val textSecondary: Color,
    val buttonShape: Shape,
    val avatarShape: Shape,
    val titleWeight: FontWeight,
    val displayWeight: FontWeight,
    val uppercaseLabels: Boolean
)

internal val LocalJamLook = staticCompositionLocalOf { DefaultJamLook }

private val DefaultJamLook = JamLook(
    skinned = false, background = Color.Black, card = Color.Black, border = Color.Transparent,
    cardShape = RoundedCornerShape(28.dp), rowShape = RoundedCornerShape(16.dp), selectedRow = Color.Black,
    accent = Color.White, onAccent = Color.Black, mark = Color.White, text = Color.White, textSecondary = Color.White,
    buttonShape = CircleShape, avatarShape = CircleShape, titleWeight = FontWeight.Bold, displayWeight = FontWeight.Black,
    uppercaseLabels = false
)

@Composable
internal fun jamLookForActiveSkin(): JamLook = when {
    VeluneIsAtelier -> JamLook(
        skinned = true, background = AtelierDesign.room, card = AtelierDesign.cabinet, border = AtelierDesign.hairlineStrong,
        cardShape = AtelierDesign.panelShape, rowShape = RoundedCornerShape(10.dp), selectedRow = AtelierDesign.panelRaised,
        accent = AtelierDesign.accent, onAccent = AtelierDesign.onAccent, mark = AtelierDesign.accentBright,
        text = AtelierDesign.text, textSecondary = AtelierDesign.textSecondary, buttonShape = AtelierDesign.capsuleShape,
        avatarShape = CircleShape, titleWeight = FontWeight.Medium, displayWeight = FontWeight.Light, uppercaseLabels = true
    )
    VeluneIsMono -> JamLook(
        skinned = true, background = MonoDesign.base, card = MonoDesign.surface, border = MonoDesign.hairline,
        cardShape = MonoDesign.panelShape, rowShape = MonoDesign.cardShape, selectedRow = MonoDesign.raised,
        accent = MonoDesign.accent, onAccent = MonoDesign.onAccent, mark = MonoDesign.accent,
        text = MonoDesign.text, textSecondary = MonoDesign.textSecondary, buttonShape = MonoDesign.pillShape,
        avatarShape = CircleShape, titleWeight = FontWeight.SemiBold, displayWeight = FontWeight.Bold, uppercaseLabels = true
    )
    VeluneIsAppleMusic -> JamLook(
        skinned = true, background = AppleMusicDesign.background, card = AppleMusicDesign.groupedBackground, border = Color.Transparent,
        cardShape = RoundedCornerShape(12.dp), rowShape = RoundedCornerShape(10.dp), selectedRow = AppleMusicDesign.raised,
        accent = AppleMusicDesign.accent, onAccent = Color.White, mark = AppleMusicDesign.accent,
        text = AppleMusicDesign.label, textSecondary = AppleMusicDesign.secondaryLabel, buttonShape = RoundedCornerShape(12.dp),
        avatarShape = CircleShape, titleWeight = FontWeight.SemiBold, displayWeight = FontWeight.Bold, uppercaseLabels = false
    )
    VeluneIsYouTubeMusic -> JamLook(
        skinned = true, background = YouTubeMusicDesign.background, card = YouTubeMusicDesign.surface, border = Color.Transparent,
        cardShape = RoundedCornerShape(12.dp), rowShape = RoundedCornerShape(8.dp), selectedRow = YouTubeMusicDesign.surfaceHigh,
        accent = YouTubeMusicDesign.text, onAccent = Color.Black, mark = YouTubeMusicDesign.red,
        text = YouTubeMusicDesign.text, textSecondary = YouTubeMusicDesign.textSecondary, buttonShape = CircleShape,
        avatarShape = CircleShape, titleWeight = FontWeight.Bold, displayWeight = FontWeight.Bold, uppercaseLabels = false
    )
    VeluneIsQobuz -> JamLook(
        skinned = true, background = QobuzDesign.surfacePrimary, card = QobuzDesign.surfaceSecondary, border = Color.Transparent,
        cardShape = QobuzDesign.cardShape, rowShape = QobuzDesign.buttonShape, selectedRow = QobuzDesign.surfaceTertiary,
        accent = QobuzDesign.surfaceInvert, onAccent = QobuzDesign.textInvert, mark = QobuzDesign.textAccent,
        text = QobuzDesign.textPrimary, textSecondary = QobuzDesign.textSecondary, buttonShape = QobuzDesign.buttonShape,
        avatarShape = CircleShape, titleWeight = FontWeight.SemiBold, displayWeight = FontWeight.Normal, uppercaseLabels = false
    )
    VeluneIsSpotify -> JamLook(
        skinned = true, background = SpotifyDesign.base, card = SpotifyDesign.elevated, border = Color.Transparent,
        cardShape = RoundedCornerShape(SpotifyDesign.cornerLarge), rowShape = RoundedCornerShape(SpotifyDesign.corner), selectedRow = SpotifyDesign.highlight,
        accent = SpotifyDesign.green, onAccent = Color.Black, mark = SpotifyDesign.green,
        text = SpotifyDesign.text, textSecondary = SpotifyDesign.subdued, buttonShape = CircleShape,
        avatarShape = CircleShape, titleWeight = FontWeight.Bold, displayWeight = FontWeight.Black, uppercaseLabels = false
    )
    VeluneIsTorque -> genericJamLook(RoundedCornerShape(2.dp), RoundedCornerShape(2.dp), RoundedCornerShape(2.dp), RoundedCornerShape(2.dp), uppercase = true)
    VeluneIsIvory -> genericJamLook(RoundedCornerShape(IvoryDesign.surfaceCorner), RoundedCornerShape(IvoryDesign.controlCorner), RoundedCornerShape(IvoryDesign.controlCorner), IvoryDesign.coverShape, uppercase = false)
    VeluneIsNocturne -> genericJamLook(RoundedCornerShape(Nocturne78Design.panelCorner), RoundedCornerShape(Nocturne78Design.controlCorner), RoundedCornerShape(Nocturne78Design.controlCorner), CircleShape, uppercase = true)
    VeluneIsPrism -> genericJamLook(PrismDesign.cut(PrismDesign.surfaceCorner), PrismDesign.cut(12.dp), PrismDesign.cut(12.dp), PrismDesign.cut(10.dp), uppercase = false)
    else -> DefaultJamLook
}

private fun genericJamLook(card: Shape, row: Shape, button: Shape, avatar: Shape, uppercase: Boolean) = JamLook(
    skinned = true, background = VeluneBlack, card = VelunePanel, border = VeluneGlassBorder,
    cardShape = card, rowShape = row, selectedRow = VelunePanelSoft,
    accent = VeluneCyan, onAccent = VeluneOnAccent, mark = VeluneCyan,
    text = VeluneText, textSecondary = VeluneMuted, buttonShape = button,
    avatarShape = avatar, titleWeight = FontWeight.Bold, displayWeight = FontWeight.Bold, uppercaseLabels = uppercase
)
