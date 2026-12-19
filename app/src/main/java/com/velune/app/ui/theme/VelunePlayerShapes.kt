package com.velune.app.ui.theme

import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal fun nonNegativeCornerRadius(radius: Dp): Dp = radius.coerceAtLeast(0.dp)

enum class VeluneSegment {
    Leading,
    Middle,
    Trailing,
    Single
}

object VelunePlayerShapes {

    private val Round = CornerSize(percent = 50)

    fun artworkCorner(artworkSize: Dp): Dp =
        (artworkSize * VelunePlayerDesign.ArtworkCornerRatio)
            .coerceIn(VelunePlayerDesign.ArtworkCornerMin, VelunePlayerDesign.ArtworkCornerMax)

    fun segment(position: VeluneSegment, innerCorner: Dp): Shape {
        if (VeluneIsPrism) return RoundedCornerShape(PrismDesign.controlCorner)
        if (VeluneIsNocturne) return RoundedCornerShape(Nocturne78Design.controlCorner)
        val inner = CornerSize(nonNegativeCornerRadius(innerCorner))
        return when (position) {
            VeluneSegment.Leading -> RoundedCornerShape(
                topStart = Round,
                topEnd = inner,
                bottomEnd = inner,
                bottomStart = Round
            )
            VeluneSegment.Middle -> RoundedCornerShape(inner)
            VeluneSegment.Trailing -> RoundedCornerShape(
                topStart = inner,
                topEnd = Round,
                bottomEnd = Round,
                bottomStart = inner
            )
            VeluneSegment.Single -> RoundedCornerShape(Round)
        }
    }
}
