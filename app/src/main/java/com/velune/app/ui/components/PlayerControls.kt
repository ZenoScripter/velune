package com.velune.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.velune.app.ui.LocalGlassBackdrop
import com.velune.app.ui.LocalVeluneGlassStyle
import com.velune.app.ui.playerMix
import com.velune.app.ui.theme.VelunePlayerDesign
import com.velune.app.ui.theme.VeluneIsNocturne
import com.velune.app.ui.theme.Nocturne78Icons

data class PlayerControlLabels(
    val shuffle: String,
    val previous: String,
    val play: String,
    val pause: String,
    val next: String,
    val repeat: String
)

private val DensePlayerHorizontalTouchTarget = 40.dp

private fun ioniconForPlayer(icon: ImageVector): ImageVector? {
    return when (icon.name.substringAfterLast('.')) {
        "PlayArrow" -> VeluneIonicons.Play
        "Pause" -> VeluneIonicons.Pause
        "SkipPrevious" -> VeluneIonicons.SkipPrevious
        "SkipNext" -> VeluneIonicons.SkipNext
        "Shuffle" -> VeluneIonicons.Shuffle
        "Repeat" -> VeluneIonicons.Repeat
        "RepeatOne" -> VeluneIonicons.RepeatOne
        "KeyboardArrowDown" -> VeluneIonicons.ChevronDown
        "MoreVert" -> VeluneIonicons.MoreVertical
        "Favorite" -> VeluneIonicons.Heart
        "FavoriteBorder" -> VeluneIonicons.HeartOutline
        "Download", "FileDownload" -> VeluneIonicons.Download
        "QueueMusic", "PlaylistPlay" -> VeluneIonicons.Queue
        "Subject", "TextFields" -> VeluneIonicons.Lyrics
        "Schedule", "Timer" -> VeluneIonicons.Timer
        "Equalizer", "GraphicEq", "Tune" -> VeluneIonicons.Equalizer
        "PhoneAndroid", "Devices" -> VeluneIonicons.Device
        "Settings" -> VeluneIonicons.Settings
        "Share" -> VeluneIonicons.Share
        else -> null
    }
}

@Composable
internal fun PlayerIcon(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val nocturne = VeluneIsNocturne
    val resolved = remember(icon, nocturne) { if (nocturne) Nocturne78Icons.resolve(icon) else ioniconForPlayer(icon) ?: icon }
    Icon(
        imageVector = resolved,
        contentDescription = null,
        tint = tint,
        modifier = modifier
    )
}

fun Modifier.playerGlass(
    shape: Shape,
    fill: Color = VelunePlayerDesign.GlassFill,
    borderTop: Color = VelunePlayerDesign.GlassBorderTop,
    borderBottom: Color = VelunePlayerDesign.GlassBorderBottom,
    gradientBorder: Boolean = false
): Modifier = composed {
    val fallbackBorder = borderTop.playerMix(borderBottom, 0.5f)
    if (!LocalVeluneLiquidGlassEnabled.current) {
        return@composed this
            .background(fill, shape)
            .then(
                if (gradientBorder) {
                    Modifier.border(
                        BorderStroke(
                            VelunePlayerDesign.Hairline,
                            Brush.verticalGradient(listOf(borderTop, borderBottom))
                        ),
                        shape
                    )
                } else {
                    Modifier.border(VelunePlayerDesign.Hairline, fallbackBorder, shape)
                }
            )
    }

    this.resolvedVeluneGlass(
        backdrop = LocalGlassBackdrop.current,
        shape = shape,
        baseTint = fill.copy(alpha = 1f),
        fallbackBorderColor = fallbackBorder,
        intensity = VeluneGlassIntensity.Standard,
        artworkTint = null,
        borderWidth = VelunePlayerDesign.Hairline,
        style = LocalVeluneGlassStyle.current
    )
}

@Composable
fun PlayerGlassIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = VelunePlayerDesign.HeaderButton,
    iconSize: Dp = 21.dp,
    tint: Color = VelunePlayerDesign.TextPrimary,
    fill: Color = VelunePlayerDesign.GlassFill,
    borderTop: Color = VelunePlayerDesign.GlassBorderTop,
    borderBottom: Color = VelunePlayerDesign.GlassBorderBottom,
    gradientBorder: Boolean = false,
    shape: Shape = CircleShape,
    enabled: Boolean = true
) {
    SpringIconButton(
        onClick = onClick,
        modifier = modifier.sizeIn(
            // Dense player rows keep the full 48dp vertical target without reserving an
            // invisible 48dp column around every 36–40dp circular control.
            minWidth = maxOf(size, DensePlayerHorizontalTouchTarget),
            minHeight = VelunePlayerDesign.MinimumTouchTarget
        ),
        enabled = enabled,
        pressedScale = 0.94f,
        contentDescription = contentDescription
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .playerGlass(
                    shape = shape,
                    fill = fill,
                    borderTop = borderTop,
                    borderBottom = borderBottom,
                    gradientBorder = gradientBorder
                ),
            contentAlignment = Alignment.Center
        ) {
            PlayerIcon(
                icon = icon,
                tint = tint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}
