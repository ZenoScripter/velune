package com.velune.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.velune.app.ui.GlassBackdropState
import com.velune.app.ui.VeluneGlassStyle
import com.velune.app.ui.LocalGlassBackdrop
import com.velune.app.ui.LocalVeluneGlassStyle
import com.velune.app.ui.glassSurface
import com.velune.app.ui.playerMix
import com.velune.app.ui.theme.VelunePlayerDesign

val LocalVeluneLiquidGlassEnabled = staticCompositionLocalOf { false }

private const val GlassSheenShare = 0.5f

enum class VeluneGlassIntensity {
    Subtle,
    Standard,
    Strong
}

@Immutable
data class VeluneGlassTokens(
    val blurRadius: Dp,
    val tintAlpha: Float,
    val fallbackTintAlpha: Float,
    val borderAlpha: Float,
    val highlightAlpha: Float
)

object VeluneGlassDefaults {
    val Subtle = VeluneGlassTokens(
        blurRadius = 18.dp,
        tintAlpha = 0.16f,
        fallbackTintAlpha = 0.24f,
        borderAlpha = 0.26f,
        highlightAlpha = 0.10f
    )
    val Standard = VeluneGlassTokens(
        blurRadius = 24.dp,
        tintAlpha = 0.20f,
        fallbackTintAlpha = 0.30f,
        borderAlpha = 0.34f,
        highlightAlpha = 0.14f
    )
    val Strong = VeluneGlassTokens(
        blurRadius = 30.dp,
        tintAlpha = 0.26f,
        fallbackTintAlpha = 0.38f,
        borderAlpha = 0.42f,
        highlightAlpha = 0.18f
    )

    fun tokens(intensity: VeluneGlassIntensity): VeluneGlassTokens = when (intensity) {
        VeluneGlassIntensity.Subtle -> Subtle
        VeluneGlassIntensity.Standard -> Standard
        VeluneGlassIntensity.Strong -> Strong
    }
}

fun Modifier.veluneGlass(
    shape: Shape,
    baseTint: Color,
    fallbackColor: Color,
    fallbackBorderColor: Color,
    intensity: VeluneGlassIntensity = VeluneGlassIntensity.Standard,
    artworkTint: Color? = null,
    borderWidth: Dp = VelunePlayerDesign.Hairline
): Modifier = composed {
    if (!LocalVeluneLiquidGlassEnabled.current) {
        return@composed this
            .background(fallbackColor, shape)
            .border(borderWidth, fallbackBorderColor, shape)
    }
    this.resolvedVeluneGlass(
        backdrop = LocalGlassBackdrop.current,
        shape = shape,
        baseTint = baseTint,
        fallbackBorderColor = fallbackBorderColor,
        intensity = intensity,
        artworkTint = artworkTint,
        borderWidth = borderWidth,
        style = LocalVeluneGlassStyle.current
    )
}

internal fun Modifier.resolvedVeluneGlass(
    backdrop: GlassBackdropState?,
    shape: Shape,
    baseTint: Color,
    fallbackBorderColor: Color,
    intensity: VeluneGlassIntensity,
    artworkTint: Color?,
    borderWidth: Dp,
    style: VeluneGlassStyle = VeluneGlassStyle()
): Modifier {
    val tokens = VeluneGlassDefaults.tokens(intensity)
    val harmonizedTint = artworkTint
        ?.let { baseTint.playerMix(it, style.tintMix) }
        ?: baseTint
    val glassTint = harmonizedTint.copy(alpha = (tokens.tintAlpha * style.tintAlphaScale).coerceIn(0.06f, 0.6f))
    val lightweightFallback = harmonizedTint.copy(alpha = tokens.fallbackTintAlpha)
    val highlight = Color.White.copy(alpha = tokens.highlightAlpha)
    val border = fallbackBorderColor.playerMix(highlight, 0.45f)

    return if (backdrop?.enabled == true && backdrop.layer != null) {
        this.glassSurface(
            state = backdrop,
            shape = shape,
            tint = glassTint,
            fallbackColor = lightweightFallback,
            borderColor = border.copy(alpha = tokens.borderAlpha.coerceAtLeast(border.alpha)),
            blurRadius = tokens.blurRadius,
            borderWidth = borderWidth,
            highlightAlpha = tokens.highlightAlpha * GlassSheenShare,
            refraction = true,
            followsLook = true
        )
    } else {
        this
            .background(lightweightFallback, shape)
            .border(borderWidth, border, shape)
    }
}

@Composable
fun VeluneGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape,
    baseTint: Color,
    fallbackColor: Color,
    fallbackBorderColor: Color,
    intensity: VeluneGlassIntensity = VeluneGlassIntensity.Standard,
    artworkTint: Color? = null,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.veluneGlass(
            shape = shape,
            baseTint = baseTint,
            fallbackColor = fallbackColor,
            fallbackBorderColor = fallbackBorderColor,
            intensity = intensity,
            artworkTint = artworkTint
        ),
        contentAlignment = contentAlignment,
        content = content
    )
}

@Composable
fun VeluneGlassIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = VelunePlayerDesign.HeaderButton,
    iconSize: Dp = 21.dp,
    tint: Color = VelunePlayerDesign.TextPrimary,
    baseTint: Color = VelunePlayerDesign.GlassFill,
    fallbackColor: Color = VelunePlayerDesign.GlassFill,
    fallbackBorderColor: Color = VelunePlayerDesign.GlassBorderTop
        .playerMix(VelunePlayerDesign.GlassBorderBottom, 0.5f),
    artworkTint: Color? = null,
    intensity: VeluneGlassIntensity = VeluneGlassIntensity.Strong,
    shape: Shape = CircleShape,
    enabled: Boolean = true
) {
    SpringIconButton(
        onClick = onClick,
        modifier = modifier.sizeIn(
            minWidth = maxOf(size, 40.dp),
            minHeight = VelunePlayerDesign.MinimumTouchTarget
        ),
        enabled = enabled,
        pressedScale = 0.94f,
        contentDescription = contentDescription
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .veluneGlass(
                    shape = shape,
                    baseTint = baseTint,
                    fallbackColor = fallbackColor,
                    fallbackBorderColor = fallbackBorderColor,
                    intensity = intensity,
                    artworkTint = artworkTint
                ),
            contentAlignment = Alignment.Center
        ) {
            PlayerIcon(icon = icon, tint = tint, modifier = Modifier.size(iconSize))
        }
    }
}

@Composable
fun VeluneGlassPill(
    modifier: Modifier = Modifier,
    shape: Shape,
    baseTint: Color,
    fallbackColor: Color,
    fallbackBorderColor: Color,
    artworkTint: Color? = null,
    intensity: VeluneGlassIntensity = VeluneGlassIntensity.Standard,
    content: @Composable BoxScope.() -> Unit
) {
    VeluneGlassSurface(
        modifier = modifier,
        shape = shape,
        baseTint = baseTint,
        fallbackColor = fallbackColor,
        fallbackBorderColor = fallbackBorderColor,
        intensity = intensity,
        artworkTint = artworkTint,
        contentAlignment = Alignment.Center,
        content = content
    )
}
