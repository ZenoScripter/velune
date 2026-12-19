package com.velune.app.desktop.app.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import com.velune.app.domain.VeluneAppIcon
import com.velune.app.desktop.app.generated.resources.Res
import com.velune.app.desktop.app.generated.resources.velune
import com.velune.app.desktop.app.generated.resources.velune_icon_daylight
import com.velune.app.desktop.app.generated.resources.velune_icon_ember
import com.velune.app.desktop.app.generated.resources.velune_icon_forest
import com.velune.app.desktop.app.generated.resources.velune_icon_gold
import com.velune.app.desktop.app.generated.resources.velune_icon_graphite
import com.velune.app.desktop.app.generated.resources.velune_icon_midnight
import com.velune.app.desktop.app.generated.resources.velune_icon_ocean
import com.velune.app.desktop.app.generated.resources.velune_icon_onyx
import com.velune.app.desktop.app.generated.resources.velune_icon_porcelain
import com.velune.app.desktop.app.generated.resources.velune_icon_rose
import com.velune.app.desktop.app.generated.resources.velune_icon_violet
import com.velune.app.desktop.app.generated.resources.velune_logo
import com.velune.app.desktop.app.generated.resources.velune_mark
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.imageResource
import org.jetbrains.compose.resources.painterResource

val LocalVeluneAppIcon = compositionLocalOf { VeluneAppIcon.Default }

@Composable
fun veluneIconPainter(): Painter = veluneAppIconPainter(LocalVeluneAppIcon.current)

@Composable
fun veluneAppIconPainter(icon: VeluneAppIcon): Painter = painterResource(appIconResource(icon))

internal fun appIconResource(icon: VeluneAppIcon): DrawableResource = when (icon) {
    VeluneAppIcon.Aurora -> Res.drawable.velune
    VeluneAppIcon.Midnight -> Res.drawable.velune_icon_midnight
    VeluneAppIcon.Daylight -> Res.drawable.velune_icon_daylight
    VeluneAppIcon.Onyx -> Res.drawable.velune_icon_onyx
    VeluneAppIcon.Porcelain -> Res.drawable.velune_icon_porcelain
    VeluneAppIcon.Graphite -> Res.drawable.velune_icon_graphite
    VeluneAppIcon.Ocean -> Res.drawable.velune_icon_ocean
    VeluneAppIcon.Forest -> Res.drawable.velune_icon_forest
    VeluneAppIcon.Ember -> Res.drawable.velune_icon_ember
    VeluneAppIcon.Rose -> Res.drawable.velune_icon_rose
    VeluneAppIcon.Violet -> Res.drawable.velune_icon_violet
    VeluneAppIcon.Gold -> Res.drawable.velune_icon_gold
}

@Composable
fun veluneLogoPainter(darkSurface: Boolean = MaterialTheme.colorScheme.surface.luminance() < 0.5f): Painter =
    tintedLogo(painterResource(Res.drawable.velune_logo), darkSurface)

@Composable
fun veluneMarkPainter(darkSurface: Boolean = MaterialTheme.colorScheme.surface.luminance() < 0.5f): Painter {
    val image = imageResource(Res.drawable.velune_mark)
    return tintedLogo(remember(image) { BitmapPainter(image, filterQuality = FilterQuality.High) }, darkSurface)
}

@Composable
private fun tintedLogo(base: Painter, darkSurface: Boolean): Painter {
    val (start, end) = LocalVeluneAppIcon.current.tint?.logoColors(darkSurface) ?: return base
    return remember(base, start, end) { TintedLogoPainter(base, Color(start), Color(end)) }
}

private class TintedLogoPainter(private val base: Painter, private val start: Color, private val end: Color) : Painter() {
    override val intrinsicSize: Size get() = base.intrinsicSize

    override fun DrawScope.onDraw() {
        val bounds = Rect(Offset.Zero, size)
        drawContext.canvas.saveLayer(bounds, Paint())
        with(base) { draw(size) }
        drawRect(
            Brush.linearGradient(listOf(start, end), start = Offset(size.width * 0.2f, size.height * 0.2f), end = Offset(size.width * 0.8f, size.height * 0.8f)),
            blendMode = BlendMode.SrcIn
        )
        drawContext.canvas.restore()
    }
}
