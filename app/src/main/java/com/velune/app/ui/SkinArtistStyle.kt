package com.velune.app.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velune.app.ui.theme.*

internal fun artistHeroNameSize(name: String) = when {
    name.length <= 12 -> 48.sp
    name.length <= 18 -> 40.sp
    name.length <= 28 -> 34.sp
    else -> 28.sp
}

@Composable
internal fun artistHeroNameWeight(): FontWeight? = when {
    VeluneIsTorque -> FontWeight.Bold
    VeluneIsSpotify -> FontWeight.Black
    VeluneIsIvory -> FontWeight.Light
    VeluneIsPrism -> FontWeight.Normal
    VeluneIsNocturne -> FontWeight.Medium
    else -> VeluneType.heroTitle.fontWeight
}

internal fun artistHeroOverlineColor(): Color = when {
    VeluneIsTorque -> Color.White.copy(alpha = 0.85f)
    VeluneIsIvory -> IvoryDesign.rose
    VeluneSkinManagesLayout -> VeluneCyan
    else -> VeluneText.copy(alpha = 0.78f)
}

@Composable
internal fun artistPortraitFrame(): Modifier {
    if (VeluneIsTorque || VeluneIsSpotify || VeluneIsYouTubeMusic || VeluneIsAppleMusic || !VeluneSkinManagesLayout) return Modifier
    if (VeluneIsNocturne) {
        val shape = RoundedCornerShape(Nocturne78Design.artworkCorner)
        return Modifier.statusBarsPadding().padding(start = 20.dp, end = 20.dp, top = 48.dp, bottom = 144.dp)
            .border(1.dp, VeluneActivePalette.outline, shape).padding(8.dp).clip(shape)
    }
    if (VeluneIsIvory) return Modifier.statusBarsPadding().padding(start = 16.dp, end = 16.dp, top = 48.dp, bottom = 134.dp).clip(RoundedCornerShape(40.dp))
    return Modifier.statusBarsPadding().padding(start = 20.dp, end = 20.dp, top = 48.dp, bottom = 134.dp)
        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 28.dp, bottomEnd = 8.dp))
}

internal class ArtistHeroScrim(val color: Color, val middle: Float, val deep: Float, val end: Float)

internal fun artistHeroScrim(): ArtistHeroScrim =
    if (VeluneIsAppleMusic) ArtistHeroScrim(Color.Black, 0.18f, 0.42f, 0.55f)
    else if (VeluneIsYouTubeMusic) ArtistHeroScrim(Color.Black, 0.2f, 0.78f, 1f) else ArtistHeroScrim(VeluneBlack, 0.55f, 0.94f, 1f)

internal fun artistHeroShowsOverline(): Boolean = !VeluneIsSpotify && !VeluneIsAppleMusic && !VeluneIsYouTubeMusic

internal fun artistHeroNameColor(): Color = if (VeluneIsTorque || VeluneIsAppleMusic || VeluneIsYouTubeMusic) Color.White else VeluneText

internal fun artistHeroAudienceColor(): Color = (if (VeluneIsAppleMusic || VeluneIsYouTubeMusic) Color.White else VeluneText).copy(alpha = 0.72f)

@Composable
internal fun artistHeroNameStyle(nameSize: androidx.compose.ui.unit.TextUnit): androidx.compose.ui.text.TextStyle =
    if (VeluneIsAppleMusic) androidx.compose.material3.MaterialTheme.typography.headlineLarge
    else if (VeluneIsYouTubeMusic) androidx.compose.material3.MaterialTheme.typography.displayLarge
    else VeluneType.heroTitle.copy(
        fontSize = nameSize,
        lineHeight = VeluneType.heroLineHeight(nameSize),
        fontWeight = artistHeroNameWeight(),
        letterSpacing = artistHeroNameSpacing()
    )
