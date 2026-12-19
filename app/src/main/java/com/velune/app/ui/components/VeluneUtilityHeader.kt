package com.velune.app.ui.components

import androidx.compose.foundation.lazy.LazyListState
import com.velune.app.ui.theme.veluneTonalRole
import com.velune.app.ui.theme.veluneOnSoftAccent
import com.velune.app.ui.theme.veluneSoftAccent
import androidx.compose.ui.graphics.luminance
import androidx.compose.runtime.remember
import androidx.compose.runtime.Immutable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import com.velune.app.ui.shapes.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.velune.app.ui.theme.VeluneCyan
import com.velune.app.ui.theme.VeluneSoftAccentsActive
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

internal val VeluneUtilitySeed = Color(0xFF8ECAE6)
internal val VelunePastelLavender = Color(0xFFB9A2F5)
internal val VelunePastelRose = Color(0xFFF2A4C4)
internal val VelunePastelPeriwinkle = Color(0xFF9FB2FF)
internal val VelunePastelAmber = Color(0xFFF4C27A)

@Immutable
internal data class VeluneUtilityColors(
    val accent: Color,
    val onAccent: Color,
    val container: Color,
    val onContainer: Color,
    val softContainer: Color
)

@Composable
internal fun veluneUtilityColors(seed: Color = VeluneCyan): VeluneUtilityColors {
    val light = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val source = if (VeluneSoftAccentsActive) seed else VeluneCyan
    return remember(source, light) {
        val accent = veluneSoftAccent(source, light)
        val role = veluneTonalRole(source, light, VeluneUtilityContainerChroma)
        VeluneUtilityColors(
            accent = accent,
            onAccent = veluneOnSoftAccent(source, light),
            container = role.container,
            onContainer = role.onContainer,
            softContainer = accent.copy(alpha = VeluneUtilitySoftAlpha)
        )
    }
}

private const val VeluneUtilityContainerChroma = 24.0
private const val VeluneUtilitySoftAlpha = 0.16f

internal val VeluneUtilityStyleActive: Boolean
    get() = !(VeluneIsAtelier || VeluneIsMono || VeluneIsAppleMusic || VeluneIsYouTubeMusic || VeluneIsQobuz || VeluneIsSpotify ||
        VeluneIsTorque || VeluneIsIvory || VeluneIsNocturne || VeluneIsPrism)

@Composable
internal fun VeluneUtilityBackdrop(
    modifier: Modifier = Modifier,
    accent: Color = VeluneCyan,
    strength: Float = 0.5f,
    listState: LazyListState? = null
) {
    val isLight = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val surface = MaterialTheme.colorScheme.surface
    val tint = remember(accent, isLight, surface) { lerp(veluneSoftAccent(accent, isLight), surface, VeluneBackdropMute) }
    val peak = (if (isLight) VeluneBackdropLightPeak else VeluneBackdropDarkPeak) * strength
    val density = LocalDensity.current
    val fadeDistance = with(density) { VeluneBackdropFadeDistance.toPx() }
    val washHeight = with(density) { VeluneBackdropWashHeight.toPx() }
    val fade = remember(listState, fadeDistance) { listState?.let { VeluneBackdropScrollFade(it, fadeDistance) } }
    Box(
        modifier = modifier
            .fillMaxSize()
            .clearAndSetSemantics { }
            .graphicsLayer {
                compositingStrategy = CompositingStrategy.Offscreen
                alpha = fade?.visibility() ?: 1f
            }
            .drawWithCache {
                val wash = Brush.verticalGradient(
                    colorStops = veluneBackdropEasedStops(tint, peak * VeluneBackdropWashShare),
                    endY = washHeight
                )
                val glowCenter = Offset(
                    if (layoutDirection == LayoutDirection.Rtl) size.width * 1.08f else size.width * -0.08f,
                    -size.width * 0.06f
                )
                val glow = Brush.radialGradient(
                    colorStops = veluneBackdropEasedStops(tint, peak),
                    center = glowCenter,
                    radius = size.width * VeluneBackdropGlowReach
                )
                onDrawBehind {
                    drawRect(wash, size = size.copy(height = washHeight))
                    drawRect(glow)
                }
            }
    )
}

private fun veluneBackdropEasedStops(tint: Color, peak: Float): Array<Pair<Float, Color>> =
    Array(VeluneBackdropWashSteps + 1) { step ->
        val t = step / VeluneBackdropWashSteps.toFloat()
        val eased = 1f - t * t * (3f - 2f * t)
        t to tint.copy(alpha = peak * eased)
    }

private const val VeluneBackdropMute = 0.22f
private const val VeluneBackdropDarkPeak = 0.40f
private const val VeluneBackdropLightPeak = 0.26f
private const val VeluneBackdropWashShare = 0.22f
private const val VeluneBackdropGlowReach = 1.12f
private const val VeluneBackdropWashSteps = 8
private val VeluneBackdropWashHeight = 520.dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun VeluneUtilityHeader(
    title: String,
    subtitle: String,
    icon: ImageVector?,
    onBack: () -> Unit,
    backDescription: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    medallionColor: Color = veluneUtilityColors().softContainer,
    medallionContentColor: Color = veluneUtilityColors().accent,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            VeluneBackButton(
                onClick = onBack,
                contentDescription = backDescription,
                size = 48.dp,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = scheme.onSurface
                )
            )
            Row(verticalAlignment = Alignment.CenterVertically) { actions() }
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(if (compact) VeluneUtilityCompactMedallionSize else VeluneUtilityMedallionSize)
                        .background(medallionColor, MaterialShapes.Cookie9Sided.toShape())
                        .clearAndSetSemantics { },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = medallionContentColor, modifier = Modifier.size(if (compact) 28.dp else 34.dp))
                }
            }
        }
        Spacer(Modifier.height(if (compact) 12.dp else 20.dp))
        Text(
            title,
            color = scheme.onBackground,
            style = if (compact) MaterialTheme.typography.headlineLargeEmphasized else MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() }
        )
        if (subtitle.isNotBlank()) {
            Text(
                subtitle,
                color = scheme.onSurfaceVariant,
                style = if (compact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodyLarge
            )
        }
    }
}

private val VeluneUtilityMedallionSize = 76.dp

private class VeluneBackdropScrollFade(private val state: LazyListState, private val distance: Float) {
    private val leadingSizes = IntArray(VeluneBackdropTrackedItems)

    fun visibility(): Float {
        state.layoutInfo.visibleItemsInfo.forEach { item ->
            if (item.index < leadingSizes.size) leadingSizes[item.index] = item.size
        }
        val index = state.firstVisibleItemIndex
        if (index >= leadingSizes.size) return 0f
        var scrolled = state.firstVisibleItemScrollOffset.toFloat()
        for (i in 0 until index) {
            if (leadingSizes[i] == 0) return 0f
            scrolled += leadingSizes[i]
        }
        val progress = (scrolled / distance.coerceAtLeast(1f)).coerceIn(0f, 1f)
        return 1f - progress * progress * (3f - 2f * progress)
    }
}

private const val VeluneBackdropTrackedItems = 12
private val VeluneBackdropFadeDistance = 420.dp
private val VeluneUtilityCompactMedallionSize = 60.dp
