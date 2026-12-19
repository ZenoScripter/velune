package com.velune.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object VeluneCardDesign {
    val ThumbCorner: Dp get() = if (VeluneIsSpotify) 4.dp else if (VeluneIsNocturne) 6.dp else 10.dp
    val ArtworkCorner: Dp get() = if (VeluneIsTorque) 2.dp else if (VeluneIsSpotify) 4.dp else if (VeluneIsPrism) 16.dp else if (VeluneIsNocturne) 6.dp else 12.dp
    val EditorialCorner: Dp get() = if (VeluneIsTorque) 2.dp else if (VeluneIsSpotify) 8.dp else if (VeluneIsPrism) 24.dp else if (VeluneIsNocturne) 10.dp else 20.dp
    val SurfaceCorner: Dp get() = if (VeluneIsSpotify) 8.dp else if (VeluneIsNocturne) 14.dp else 24.dp

    val ThumbShape: Shape get() = RoundedCornerShape(ThumbCorner)
    val ArtworkShape: Shape get() = RoundedCornerShape(ArtworkCorner)
    val EditorialShape: Shape get() = RoundedCornerShape(EditorialCorner)
    val SurfaceShape: Shape get() = RoundedCornerShape(SurfaceCorner)

    val RowThumb: Dp = 56.dp
    val RowHeight: Dp = 72.dp
    val RowTextGap: Dp = 14.dp
    val RowLineGap: Dp = 3.dp
    val RowHorizontalPadding: Dp = 4.dp

    val CaptionTopGap: Dp = 10.dp
    val CaptionLineGap: Dp = 3.dp

    val CardTitleSize = 14.5.sp
    val CardSubtitleSize = 12.5.sp
    val RowTitleSize = 15.5.sp
    val RowSubtitleSize = 13.sp
    val StatusGlyph: Dp = 13.dp
}
